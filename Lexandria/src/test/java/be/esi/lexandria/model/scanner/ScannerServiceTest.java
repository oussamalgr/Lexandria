package be.esi.lexandria.model.scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScannerServiceTest {

    @Mock
    private PropertyChangeListener mockListener;

    @Mock
    private File mockFile;

    @Captor
    private ArgumentCaptor<PropertyChangeEvent> eventCaptor;

    private ScannerService scannerService;

    @BeforeEach
    void setUp() {
        // Create a real instance of the service
        scannerService = new ScannerService();

        // Add the mocked listener
        scannerService.addPropertyChangeListener(mockListener);
    }

    @Test
    @DisplayName("Listeners should be notified when a scan starts")
    void scan_shouldNotifyListenersWhenStarted() {
        // Act - start a scan (but don't wait for completion)
        scannerService.scan(mockFile);

        // Capture and verify events
        verify(mockListener, timeout(1000).atLeastOnce()).propertyChange(eventCaptor.capture());

        // Verify that a SCAN_STARTED event was emitted
        boolean hasStartEvent = eventCaptor.getAllValues().stream()
                .anyMatch(e -> ScannerService.SCAN_STARTED.equals(e.getPropertyName()));

        assertTrue(hasStartEvent, "A SCAN_STARTED event should be emitted");

        // Cleanup - cancel the ongoing scan
        scannerService.cancelScan();
    }

    @Test
    @DisplayName("CancelScan should stop an ongoing scan")
    void cancelScan_shouldStopOngoingScan() {
        // Act - start a scan
        CompletableFuture<ScanResult> future = scannerService.scan(mockFile);

        // Then cancel it immediately
        scannerService.cancelScan();

        // Verify that at least one event is emitted (multiple may be)
        verify(mockListener, timeout(2000).atLeastOnce()).propertyChange(eventCaptor.capture());

        // Get all captured events
        List<PropertyChangeEvent> capturedEvents = eventCaptor.getAllValues();

        // Check if at least one error event indicates cancellation
        boolean hasCancellationError = capturedEvents.stream()
                .filter(e -> ScannerService.SCAN_ERROR.equals(e.getPropertyName()))
                .map(e -> (String)e.getNewValue())
                .anyMatch(msg -> msg.contains("cancel") || msg.contains("interrupt"));

        assertTrue(hasCancellationError || future.isCompletedExceptionally(),
                "The scan should be cancelled with an appropriate error message");
    }

    @Test
    @DisplayName("Adding a listener for a specific event should work")
    void addPropertyChangeListener_forSpecificEvent() {
        // Arrange
        PropertyChangeListener specificListener = mock(PropertyChangeListener.class);

        // Act
        scannerService.addPropertyChangeListener(ScannerService.SCAN_STATUS, specificListener);

        // Start a scan to generate events
        scannerService.scan(mockFile);

        // Check that the listener receives status events
        verify(specificListener, timeout(1000).atLeastOnce()).propertyChange(any());

        // Cleanup
        scannerService.cancelScan();
    }

    @Test
    @DisplayName("Removing a listener should prevent event reception")
    void removePropertyChangeListener_shouldPreventEventReception() {
        // Arrange - remove our mocked listener
        scannerService.removePropertyChangeListener(mockListener);

        // Act - start a scan
        scannerService.scan(mockFile);

        // Wait a bit to give time for events to be emitted
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            // Ignore
        }

        // Verify that our listener received no events
        verify(mockListener, never()).propertyChange(any());

        // Cleanup
        scannerService.cancelScan();
    }
}
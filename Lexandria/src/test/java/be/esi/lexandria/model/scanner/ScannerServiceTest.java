package be.esi.lexandria.model.scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertTrue;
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
        try {
            // Act - Add the listener for a specific event
            scannerService.addPropertyChangeListener(ScannerService.SCAN_STATUS, mockListener);

            // Start a scan to generate events
            CompletableFuture<ScanResult> future = scannerService.scan(mockFile);

            // Check that the listener receives status events
            verify(mockListener, timeout(2000).atLeastOnce()).propertyChange(any());

            // Cleanup
            scannerService.cancelScan();
        } finally {
            // Delete the temporary file
            if (mockFile.exists()) {
                mockFile.delete();
            }
        }
    }

    @Test
    @DisplayName("Removing a listener should prevent event reception")
    void removePropertyChangeListener_shouldPreventEventReception() {
        // Arrange
        scannerService.removePropertyChangeListener(mockListener);

        // Act
        try {
            scannerService.scan(mockFile);
        } catch (Exception e) {
            // Ignore exceptions - we expect the scan to fail
            // We're only testing that the listener doesn't receive events
        }

        // Small delay to give events time to propagate if they were going to
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            // Ignore
        }

        // Verify - our listener should not have received any events
        verify(mockListener, never()).propertyChange(any());
    }

    /**
     * Creates a simple 1x1 pixel test image file
     */
    private File createTestImageFile() throws IOException {
        // Create a temporary file
        File tempFile = File.createTempFile("test_scan_image", ".png");
        tempFile.deleteOnExit(); // Ensure it gets deleted when the JVM exits

        // Create a simple 1x1 pixel image
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, Color.BLACK.getRGB());

        // Write the image to the file
        ImageIO.write(image, "png", tempFile);

        return tempFile;
    }
}
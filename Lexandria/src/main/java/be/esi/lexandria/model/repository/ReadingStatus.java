package be.esi.lexandria.model.repository;


/**
 * Enumeration that represents the different reading statuses a book can have.
 * Each status corresponds to an integer ID.
 * The statuses are:
 *
 * TO_READ (1) - The book is in the user's reading list but has not yet been started.</li>
 * IN_PROGRESS (2) - The user is currently reading the book.</li>
 * FINISHED (3) - The user has finished reading the book.</li>
 * ABANDONED (4) - The user has stopped reading the book before finishing.</li>
 */
public enum ReadingStatus {
    TO_READ(1),      // The book is in the user's reading list but has not yet been started
    IN_PROGRESS(2),  // The user is currently reading the book
    FINISHED(3),     // The user has finished reading the book
    ABANDONED(4);    // The user has stopped reading the book

    private final int id;

    /**
     * Constructor for ReadingStatus enum.
     *
     * @param id the unique ID for each reading status
     */
    ReadingStatus(int id) {
        this.id = id;
    }

    /**
     * Returns the ID associated with this reading status.
     *
     * @return the ID of the status
     */
    int getId() {
        return id;
    }


    /**
     * Converts an integer ID to the corresponding ReadingStatus.
     *
     * @param id the integer ID of the status
     * @return the corresponding ReadingStatus
     * @throws IllegalArgumentException if the provided ID does not correspond to a valid status
     */
    public static ReadingStatus fromId(int id) {
        for (ReadingStatus status : ReadingStatus.values()) {
            if (status.id == id) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid status id: " + id);
    }


}

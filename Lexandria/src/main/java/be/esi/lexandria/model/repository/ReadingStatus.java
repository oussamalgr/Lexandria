package be.esi.lexandria.model.repository;

public enum ReadingStatus {
    TO_READ(1),IN_PROGRESS(2),FINISHED(3),ABANDONED(4);

    private final int id;

    ReadingStatus(int id) {
        this.id = id;
    }

    int getId() {
        return id;
    }
    public static ReadingStatus fromId(int id) {
        for (ReadingStatus status : ReadingStatus.values()) {
            if (status.id == id) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid status id: " + id);
    }



}

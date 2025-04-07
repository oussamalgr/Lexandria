package be.esi.lexandria.model.util;

public enum ReadingStatus {
    TOREAD(1),READING(2), FINISHED(3), ABANDONED(4);
    private final int index;

    ReadingStatus(int index) {
        this.index = index;
    }

    int getIndex() {
        return index;
    }
}

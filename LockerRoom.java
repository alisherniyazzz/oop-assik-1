public class LockerRoom {
    private Locker[] lockers;
    private int count;

    public LockerRoom(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        lockers = new Locker[capacity];
    }

    public void addLocker(int size) {
        if (count == lockers.length) {
            throw new IllegalStateException("the locker room is full");
        }
        lockers[count] = new Locker(count + 1, size);
        count++;
    }

    // Rule 2: the smallest free locker that fits; on a tie, the smaller number
    public Locker put(Student student) {
        if (find(student.getName()) != null) {
            throw new IllegalStateException(student.getName() + " already has a locker");
        }
        Locker best = null;
        for (int i = 0; i < count; i++) {
            Locker locker = lockers[i];
            if (locker.isFree() && locker.getSize() >= student.getBagSize()
                    && (best == null || locker.getSize() < best.getSize())) {
                best = locker;
            }
        }
        if (best == null) {
            throw new IllegalStateException("no free locker for " + student.getName());
        }
        best.put(student);
        return best;
    }

    public Locker take(String name) {
        Locker locker = where(name);
        locker.take();
        return locker;
    }

    public Locker where(String name) {
        Locker locker = find(name);
        if (locker == null) {
            throw new IllegalStateException(name + " has no locker");
        }
        return locker;
    }

    private Locker find(String name) {
        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree() && lockers[i].getOwner().getName().equals(name)) {
                return lockers[i];
            }
        }
        return null;
    }

    public String status() {
        return list(false);
    }

    public String report() {
        int occupied = 0;
        int freeVolume = 0;
        int occupiedVolume = 0;
        int empty = 0;
        for (int i = 0; i < count; i++) {
            if (lockers[i].isFree()) {
                freeVolume += lockers[i].getSize();
            } else {
                occupied++;
                occupiedVolume += lockers[i].getSize();
                empty += lockers[i].getEmptySpace();
            }
        }
        return list(true)
                + "Occupied lockers: " + occupied + " of " + count + "\n"
                + "Free volume: " + freeVolume + " l\n"
                + "Occupied volume: " + occupiedVolume + " l (bags "
                + (occupiedVolume - empty) + " l, empty " + empty + " l)\n";
    }

    private String list(boolean showEmpty) {
        String text = "";
        for (int i = 0; i < count; i++) {
            Locker locker = lockers[i];
            text += "Locker " + locker.getNumber() + " (" + locker.getSize() + " l): ";
            if (locker.isFree()) {
                text += "free";
            } else {
                text += locker.getOwner().getName() + ", bag " + locker.getOwner().getBagSize() + " l";
                if (showEmpty) {
                    text += ", empty " + locker.getEmptySpace() + " l";
                }
            }
            text += "\n";
        }
        return text;
    }
}

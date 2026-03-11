

public class LinearProbingHashTableString {
    private static final String TOMBSTONE = "___TOMBSTONE___";
    private Object[] table;
    private int capacity;
    private int size;
    private int probeCount;

    public LinearProbingHashTableString(int capacity) {
        this.capacity = capacity;
        this.table = new Object[capacity];
        this.size = 0;
        this.probeCount = 0;
    }

    private int hash(String key) {
        return Math.abs(key.hashCode() % capacity);
    }

    public double loadFactor() {
        return (double) size / capacity;
    }

    public int size() {
        return size;
    }

    public int getProbeCount() {
        return probeCount;
    }

    public void resetProbeCount() {
        probeCount = 0;
    }

    public String get(String key) {
        if (key == null) return null;

        int idx = hash(key);

        for (int i = 0; i < capacity; i++) {
            probeCount++;
            int pos = (idx + i) % capacity;

            if (table[pos] == null) {
                return null;
            }

            if (table[pos] != TOMBSTONE && ((StringEntry)table[pos]).key.equals(key)) {
                return ((StringEntry)table[pos]).value;
            }
        }

        return null;
    }

    public boolean contains(String key) {
        return get(key) != null;
    }

    public boolean put(String key, String value) {
        if (key == null) return false;

        if (loadFactor() > 0.7) {
            rehash();
        }

        int idx = hash(key);

        for (int i = 0; i < capacity; i++) {
            probeCount++;
            int pos = (idx + i) % capacity;

            if (table[pos] == null || table[pos] == TOMBSTONE) {
                table[pos] = new StringEntry(key, value);
                size++;
                return true;
            }

            if (((StringEntry)table[pos]).key.equals(key)) {
                ((StringEntry)table[pos]).value = value;
                return true;
            }
        }

        return false;
    }

    private void rehash() {
        Object[] oldTable = table;
        capacity *= 2;
        table = new Object[capacity];
        size = 0;

        for (Object obj : oldTable) {
            if (obj != null && obj != TOMBSTONE) {
                StringEntry entry = (StringEntry) obj;
                put(entry.key, entry.value);
            }
        }
    }

    public boolean remove(String key) {
        if (key == null) return false;

        int idx = hash(key);

        for (int i = 0; i < capacity; i++) {
            probeCount++;
            int pos = (idx + i) % capacity;

            if (table[pos] == null) {
                return false;
            }

            if (table[pos] != TOMBSTONE && ((StringEntry)table[pos]).key.equals(key)) {
                table[pos] = TOMBSTONE;
                size--;
                return true;
            }
        }

        return false;
    }
}

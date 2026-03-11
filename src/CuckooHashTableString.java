
import java.util.Random;

public class CuckooHashTableString {
    private StringEntry[] table1;
    private StringEntry[] table2;
    private int capacity;
    private int size;
    private int maxKicks;
    private long seed1;
    private long seed2;
    private int probeCount;

    public CuckooHashTableString(int capacity) {
        this(capacity, 500);
    }

    public CuckooHashTableString(int capacity, int maxKicks) {
        this.capacity = capacity;
        this.maxKicks = maxKicks;
        this.table1 = new StringEntry[capacity];
        this.table2 = new StringEntry[capacity];
        this.size = 0;
        this.probeCount = 0;

        Random rand = new Random();
        this.seed1 = rand.nextInt(10000) + 1;
        this.seed2 = rand.nextInt(10000) + 10001;
    }

    private int hash1(String key) {
        int h = key.hashCode();
        return Math.abs((int)((h * seed1) % capacity));
    }

    private int hash2(String key) {
        int h = key.hashCode();
        return Math.abs((int)((h * seed2) % capacity));
    }

    public double loadFactor() {
        return (double) size / (2.0 * capacity);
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

        probeCount++;
        int idx1 = hash1(key);
        if (table1[idx1] != null && table1[idx1].key.equals(key)) {
            return table1[idx1].value;
        }

        probeCount++;
        int idx2 = hash2(key);
        if (table2[idx2] != null && table2[idx2].key.equals(key)) {
            return table2[idx2].value;
        }

        return null;
    }

    public boolean contains(String key) {
        return get(key) != null;
    }

    public boolean put(String key, String value) {
        if (key == null) return false;

        if (contains(key)) {
            int idx1 = hash1(key);
            if (table1[idx1] != null && table1[idx1].key.equals(key)) {
                table1[idx1].value = value;
            } else {
                int idx2 = hash2(key);
                table2[idx2].value = value;
            }
            return true;
        }

        StringEntry current = new StringEntry(key, value);

        for (int i = 0; i < maxKicks; i++) {
            int idx1 = hash1(current.key);
            probeCount++;

            if (table1[idx1] == null) {
                table1[idx1] = current;
                size++;
                return true;
            }

            StringEntry temp = table1[idx1];
            table1[idx1] = current;
            current = temp;

            int idx2 = hash2(current.key);
            probeCount++;

            if (table2[idx2] == null) {
                table2[idx2] = current;
                size++;
                return true;
            }

            temp = table2[idx2];
            table2[idx2] = current;
            current = temp;
        }

        rehash();
        return put(key, value);
    }

    private void rehash() {
        StringEntry[] oldTable1 = table1;
        StringEntry[] oldTable2 = table2;

        capacity *= 2;
        table1 = new StringEntry[capacity];
        table2 = new StringEntry[capacity];
        size = 0;

        Random rand = new Random();
        seed1 = rand.nextInt(10000) + 1;
        seed2 = rand.nextInt(10000) + 10001;

        for (StringEntry entry : oldTable1) {
            if (entry != null) {
                put(entry.key, entry.value);
            }
        }

        for (StringEntry entry : oldTable2) {
            if (entry != null) {
                put(entry.key, entry.value);
            }
        }
    }

    public boolean remove(String key) {
        if (key == null) return false;

        int idx1 = hash1(key);
        probeCount++;

        if (table1[idx1] != null && table1[idx1].key.equals(key)) {
            table1[idx1] = null;
            size--;
            return true;
        }

        int idx2 = hash2(key);
        probeCount++;

        if (table2[idx2] != null && table2[idx2].key.equals(key)) {
            table2[idx2] = null;
            size--;
            return true;
        }

        return false;
    }
}

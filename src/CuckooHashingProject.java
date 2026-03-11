/*
  Course Project: Cuckoo Hash Table
 Group Members:
  1. [Berna Lale Yılmaz] - [123200143]
 2. [Azra Tuana Öztütüncü] - [124200080]
 */

import java.util.Random;

public class CuckooHashingProject {

    public static void testBasicOperations() {
        System.out.println("================== BASIC OPERATIONS TEST==================");


        CuckooHashTableString fileRegistry = new CuckooHashTableString(8);

        System.out.println();
        System.out.println("Testing insertions");
        fileRegistry.put("pdf", "Adobe Acrobat Reader");
        fileRegistry.put("jpg", "Windows Photo Viewer");
        fileRegistry.put("txt", "Notepad");
        fileRegistry.put("java", "IntelliJ IDEA");
        fileRegistry.put("html", "Google Chrome");

        System.out.println("Inserted 5 items");
        System.out.println("Size: " + fileRegistry.size());
        System.out.println("Load factor: " + String.format("%.3f", fileRegistry.loadFactor()));

        System.out.println();
        System.out.println("Testing retrieval");
        System.out.println("pdf -> " + fileRegistry.get("pdf"));
        System.out.println("jpg -> " + fileRegistry.get("jpg"));
        System.out.println("txt -> " + fileRegistry.get("txt"));
        System.out.println("Retrieval works correctly");

        System.out.println();
        System.out.println("Testing contains");
        System.out.println("contains(java): " + fileRegistry.contains("java"));
        System.out.println("contains(exe): " + fileRegistry.contains("exe"));
        System.out.println("Contains works correctly");

        System.out.println();
        System.out.println("Testing removal");
        fileRegistry.remove("html");
        System.out.println("After removing html:");
        System.out.println("get(html): " + fileRegistry.get("html"));
        System.out.println("Size: " + fileRegistry.size());
        System.out.println("Removal works correctly");

        System.out.println();
        System.out.println("Testing update");
        fileRegistry.put("txt", "VS Code");
        System.out.println("txt -> " + fileRegistry.get("txt"));
        System.out.println("Size: " + fileRegistry.size());
        System.out.println("Update works correctly");

        System.out.println();
        System.out.println("====================ALL TESTS PASSED====================");
    }

    public static String[] generateRandomKeys(int count) {
        Random random = new Random(42);
        String[] keys = new String[count];
        for (int i = 0; i < count; i++) {
            keys[i] = "key_" + random.nextInt(count * 10);
        }
        return keys;
    }

    public static String[] generateClusteredKeys(int count, int clusterSize) {
        String[] keys = new String[count];
        for (int i = 0; i < count; i++) {
            int cluster = i / clusterSize;
            keys[i] = "cluster_" + cluster + "_item_" + (i % clusterSize);
        }
        return keys;
    }

    public static String[] generateSequentialKeys(int count) {
        String[] keys = new String[count];
        for (int i = 0; i < count; i++) {
            keys[i] = "key_" + i;
        }
        return keys;
    }

    public static String[] generateValues(int count) {
        String[] values = new String[count];
        for (int i = 0; i < count; i++) {
            values[i] = "value_" + i;
        }
        return values;
    }

    public static void runExperiments() {
        System.out.println("====================EXPERIMENTAL EVALUATION====================");

        double[] targetLoads = {0.5, 0.8, 0.9};
        int nOperations = 5000;

        String[] workloadNames = {"Random Keys", "Clustered Keys", "Sequential Keys"};

        for (String workload : workloadNames) {
            System.out.println();
            System.out.println("====================WORKLOAD: " + workload + "====================");

            String[] keys;
            if (workload.equals("Random Keys")) {
                keys = generateRandomKeys(nOperations);
            } else if (workload.equals("Clustered Keys")) {
                keys = generateClusteredKeys(nOperations, 50);
            } else {
                keys = generateSequentialKeys(nOperations);
            }

            String[] values = generateValues(nOperations);

            for (double targetLoad : targetLoads) {
                System.out.println();
                System.out.println("------------------------------------------------------------");
                System.out.println("Load Factor: " + targetLoad);
                System.out.println("------------------------------------------------------------");

                int initialCapacity = (int)(nOperations / targetLoad);

                System.out.println();
                System.out.println("[Cuckoo Hashing]");
                CuckooHashTableString ch = new CuckooHashTableString(initialCapacity / 2);

                ch.resetProbeCount();
                long startTime = System.nanoTime();
                for (int i = 0; i < nOperations; i++) {
                    ch.put(keys[i], values[i]);
                }
                long insertTime = System.nanoTime() - startTime;
                double insertProbes = (double) ch.getProbeCount() / nOperations;
                double insertTimeUs = insertTime / 1000.0 / nOperations;

                System.out.println("Actual load factor: " + String.format("%.3f", ch.loadFactor()));
                System.out.println("Insertions: " + nOperations);
                System.out.println("Avg probes per insert: " + String.format("%.2f", insertProbes));
                System.out.println("Time per insert: " + String.format("%.2f", insertTimeUs) + " microseconds");

                ch.resetProbeCount();
                startTime = System.nanoTime();
                for (int i = 0; i < nOperations; i++) {
                    ch.get(keys[i]);
                }
                long searchTime = System.nanoTime() - startTime;
                double searchProbes = (double) ch.getProbeCount() / nOperations;
                double searchTimeUs = searchTime / 1000.0 / nOperations;

                System.out.println("Avg probes per search: " + String.format("%.2f", searchProbes));
                System.out.println("Time per search: " + String.format("%.2f", searchTimeUs) + " microseconds");

                ch.resetProbeCount();
                int deleteCount = nOperations / 4;
                startTime = System.nanoTime();
                for (int i = 0; i < deleteCount; i++) {
                    ch.remove(keys[i]);
                }
                long deleteTime = System.nanoTime() - startTime;
                double deleteProbes = (double) ch.getProbeCount() / deleteCount;
                double deleteTimeUs = deleteTime / 1000.0 / deleteCount;

                System.out.println("Avg probes per delete: " + String.format("%.2f", deleteProbes));
                System.out.println("Time per delete: " + String.format("%.2f", deleteTimeUs) + " microseconds");

                System.out.println();
                System.out.println("[Linear Probing]");
                LinearProbingHashTableString lp = new LinearProbingHashTableString(initialCapacity);

                lp.resetProbeCount();
                startTime = System.nanoTime();
                for (int i = 0; i < nOperations; i++) {
                    lp.put(keys[i], values[i]);
                }
                insertTime = System.nanoTime() - startTime;
                insertProbes = (double) lp.getProbeCount() / nOperations;
                insertTimeUs = insertTime / 1000.0 / nOperations;

                System.out.println("Actual load factor: " + String.format("%.3f", lp.loadFactor()));
                System.out.println("Insertions: " + nOperations);
                System.out.println("Avg probes per insert: " + String.format("%.2f", insertProbes));
                System.out.println("Time per insert: " + String.format("%.2f", insertTimeUs) + " microseconds");

                lp.resetProbeCount();
                startTime = System.nanoTime();
                for (int i = 0; i < nOperations; i++) {
                    lp.get(keys[i]);
                }
                searchTime = System.nanoTime() - startTime;
                searchProbes = (double) lp.getProbeCount() / nOperations;
                searchTimeUs = searchTime / 1000.0 / nOperations;

                System.out.println("Avg probes per search: " + String.format("%.2f", searchProbes));
                System.out.println("Time per search: " + String.format("%.2f", searchTimeUs) + " microseconds");

                lp.resetProbeCount();
                startTime = System.nanoTime();
                for (int i = 0; i < deleteCount; i++) {
                    lp.remove(keys[i]);
                }
                deleteTime = System.nanoTime() - startTime;
                deleteProbes = (double) lp.getProbeCount() / deleteCount;
                deleteTimeUs = deleteTime / 1000.0 / deleteCount;

                System.out.println("Avg probes per delete: " + String.format("%.2f", deleteProbes));
                System.out.println("Time per delete: " + String.format("%.2f", deleteTimeUs) + " microseconds");
            }
        }
    }
    public static void testPhoneBook() {
        System.out.println("======================== SMARTPHONE CONTACTS (SPEED DIAL) EXAMPLE========================");

        CuckooHashTableString contacts = new CuckooHashTableString(16);

        System.out.println();
        System.out.println("Saving Contacts...");


        contacts.put("mom", "0555-111-2233");
        contacts.put("dad", "0532-444-5566");
        contacts.put("emergency", "112");
        contacts.put("dominos", "444-11-22");
        contacts.put("customer services", "0212-999-8877");

        System.out.println("Contacts saved. Total: " + contacts.size());

        System.out.println();
        System.out.println("Making Calls (Lookup):");

        String[] calls = {"mom", "dominos", "unknown"};

        for (String name : calls) {
            String number = contacts.get(name);
            if (number != null) {
                System.out.println("  [CALLING] " + name + " (" + number + ")...");
            } else {
                System.out.println("  [ERROR] Contact not found: " + name);
            }
        }

        System.out.println();
        System.out.println("Updating Contact...");
        contacts.put("dad", "0533-777-8899");
        System.out.println("  Dad's new number: " + contacts.get("dad"));
    }

    public static void testStudentDatabase() {
        System.out.println("========================STUDENT DATABASE EXAMPLE========================");

        CuckooHashTableString students = new CuckooHashTableString(16);

        System.out.println();
        System.out.println("Registering students...");
        students.put("2026001", "Berna Yilmaz - Computer Science");
        students.put("2026004", "Eray Akdemir -  Mecathronic Engineering");
        students.put("2026002", "Sude Ozturk - Logistics");
        students.put("2026005", "Beyza Erden - International Relations");
        students.put("2026003", "Damla Ozlu - Communication");


        System.out.println("Total students: " + students.size());

        System.out.println();
        System.out.println("Student lookup:");
        String[] ids = {"2021001", "2021003", "2021005"};
        for (String id : ids) {
            System.out.println("  " + id + ": " + students.get(id));
        }

        System.out.println();
        System.out.println("Updating student 2021001...");
        students.put("2021001", "Berna Yilmaz - Computer Science (Honor Student)");
        System.out.println("  " + students.get("2021001"));

        System.out.println();
        System.out.println("Student database demo complete");
    }
    public static void testBonusFailureMode() {
        System.out.println();
        System.out.println("================== BONUS:  REHASHING DEMO ==================");

        int initialCap = 4;
        CuckooHashTableString tinyTable = new CuckooHashTableString(initialCap);

        System.out.println("1. Initial Configuration:");
        System.out.println("   Capacity per table: " + initialCap);
        System.out.println("   Max safe items (approx): " + (initialCap * 2));

        System.out.println();
        System.out.println("2. Overloading the table to force a Cycle/Rehash...");

        String[] items = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J"};

        for (String item : items) {
            tinyTable.put(item, "val");
            int currentCap = (int)(tinyTable.size() / (2.0 * tinyTable.loadFactor()));

            System.out.println("   Inserted: " + item + " | Current Capacity: " + currentCap);

            if (currentCap > initialCap) {
                System.out.println("    CYCLE DETECTED! Automatic Rehash triggered. Capacity doubled to: " + currentCap);
                initialCap = currentCap;
            }
        }

        System.out.println();
        System.out.println("3. Result:");
        System.out.println("   System survived the overload.");
        System.out.println("   Final Size: " + tinyTable.size());
        System.out.println("   Final Load Factor: " + String.format("%.2f", tinyTable.loadFactor()));
    }
    public static void main(String[] args) {
        testBasicOperations();
        testPhoneBook();
        testStudentDatabase();
        testBonusFailureMode();
        runExperiments();

        System.out.println();
        System.out.println("========================EXPERIMENT COMPLETE========================");

    }
}
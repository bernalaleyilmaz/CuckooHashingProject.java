# Cuckoo Hashing vs. Linear Probing: Performance Analysis

This project implements and compares two fundamental hash table collision resolution techniques: **Cuckoo Hashing** and **Linear Probing**. It evaluates their efficiency across different workloads and load factors to understand their performance trade-offs in real-world scenarios.

## 📌 Project Overview
The core of this project is a comparative study of how different hashing strategies handle data insertion, retrieval, and deletion. It features a custom implementation of a Cuckoo Hash Table that utilizes two hash functions and a displacement ("kicking") mechanism to maintain high efficiency.

### Key Components
* **CuckooHashTableString**: A 2-way Cuckoo Hash Table implementation that ensures $O(1)$ worst-case lookup time.
* **LinearProbingHashTableString**: A classic open-addressing hash table used as a performance baseline.
* **Experimental Suite**: A comprehensive test bench that measures average probes and execution time (in microseconds) for various operations.

## 🚀 Features
* **Dynamic Rehashing**: Automatic table expansion and re-seeding when a cycle is detected or the load factor is exceeded.
* **Workload Diversity**: Performance testing using:
    * **Random Keys**: Unpredictable data distribution.
    * **Clustered Keys**: Simulating real-world data "clumps".
    * **Sequential Keys**: Testing the impact of predictable patterns.
* **Practical Examples**:
    * **Smartphone Contacts**: A speed-dial simulation showing fast lookups.
    * **Student Database**: A registry system demonstrating data updates and retrieval.

## 📊 Experimental Evaluation
The project analyzes performance under specific load factors:
* **Low Load ($0.5$):** High memory usage but maximum speed.
* **High Load ($0.8$ - $0.9$):** Testing the limits of Cuckoo Hashing's displacement limit and Linear Probing's clustering issues.

## 🛠️ Setup & Usage
1.  **Clone the Repository**:
    ```bash
    git clone [https://github.com/bernalaleyilmaz/CuckooHashingProject.git](https://github.com/bernalaleyilmaz/CuckooHashingProject.git)
    ```
2.  **Open in IntelliJ IDEA**:
    * Select `File > Open` and navigate to the project folder.
3.  **Run the Tests**:
    * Locate `CuckooHashingProject.java`.
    * Right-click the `main` method and select **Run**.


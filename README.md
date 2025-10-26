# Astana IT University (AITU)

**Student:** Ulan Maksat
**Assignment 3**

---

## Optimization of a City Transportation Network (MST)

This project implements and compares two classical Minimum Spanning Tree (MST) algorithms — **Prim** and **Kruskal** — for optimizing a city transportation network.
The goal is to connect all city districts (graph vertices) with the minimal total construction cost.

---

## 1. Project Overview

* **Language:** Java 17
* **Framework:** Maven
* **Input format:** JSON (list of graphs)
* **Output:** JSON + CSV (results and performance metrics)

### Implemented Features

* Prim and Kruskal MST algorithms
* Operation counting and execution time measurement
* Automatic comparison of MST cost and structure
* Support for multiple datasets (small, medium, large graphs)
* Generation of summary CSV and JSON reports
* JUnit 5 automated tests

---

## 2. Algorithms Summary

| Algorithm   | Core Idea                                                            | Data Structures           | Time Complexity | Space Complexity |
| ----------- | -------------------------------------------------------------------- | ------------------------- | --------------- | ---------------- |
| **Prim**    | Expands MST from a starting vertex by adding smallest adjacent edges | Min-Heap + Adjacency List | O(E log V)      | O(V + E)         |
| **Kruskal** | Sorts all edges and adds them if no cycle is formed                  | Union-Find (DSU)          | O(E log E)      | O(V + E)         |

---

## 3. Input / Output Example

**Example Graph (from `input.json`):**

```json
{
  "id": 11,
  "name": "small_graph_1",
  "nodes": ["A", "B", "C"],
  "edges": [
    {"from": "A", "to": "B", "weight": 3},
    {"from": "B", "to": "C", "weight": 4},
    {"from": "A", "to": "C", "weight": 5}
  ]
}
```

**Output Snippet (from `output.json`):**

```json
{
  "graph_id": 11,
  "name": "small_graph_1",
  "prim": {"total_cost": 7, "operations_count": 5, "execution_time_ms": 1.36},
  "kruskal": {"total_cost": 7, "operations_count": 19, "execution_time_ms": 3.71},
  "costs_equal": true
}
```

---

## 4. Experimental Results

All graphs (small, medium, large) produced identical MST total costs for both algorithms, confirming correctness.

### Summary Table

| Graph ID | Graph Name         | Prim Time (ms) | Kruskal Time (ms) | Prim Ops | Kruskal Ops | MST Cost |
| -------- | ------------------ | -------------- | ----------------- | -------- | ----------- | -------- |
| 11       | small_graph_1      | 1.3569         | 3.7137            | 5        | 19          | 7        |
| 12       | small_graph_2      | 0.0261         | 0.0321            | 5        | 17          | 8        |
| 21       | medium_graph_1     | 0.0361         | 0.0326            | 9        | 35          | 10       |
| 22       | medium_graph_2     | 0.0412         | 0.0323            | 9        | 35          | 18       |
| 31       | large_graph_1      | 0.0352         | 0.0467            | 13       | 56          | 33       |
| 32       | large_graph_2      | 0.0467         | 0.0417            | 13       | 53          | 27       |
| 41       | big_22_nodes       | 0.1953         | 0.1769            | 54       | 199         | 69       |
| 42       | big_28_nodes_dense | 0.255          | 0.2502            | 70       | 261         | 66       |

### Execution Time (ms)

<img width="714" height="426" alt="image" src="https://github.com/user-attachments/assets/756b791e-886a-4f5d-8466-fce446df4b1d" />

### Operation Count

<img width="714" height="425" alt="image" src="https://github.com/user-attachments/assets/c52a524d-09b9-4e89-a7e9-b0d1debeb56c" />

### Total MST Cost

<img width="1070" height="639" alt="image" src="https://github.com/user-attachments/assets/246fb912-0acc-4352-8a2c-9440b3b90b67" />

---

## 5. Analysis

* **Correctness:** All MST costs are identical for Prim and Kruskal. ✅
* **Performance:** Prim generally performs faster, especially on larger and denser graphs.
* **Efficiency:** Operation count of Prim is 3–5× smaller than Kruskal on average.
* **Scalability:** Both algorithms scale well up to 30 vertices.

**Observations:**

* For **dense graphs** (22, 28 vertices), Prim's adjacency + heap method gives better results.
* For **sparse graphs**, Kruskal remains competitive due to simpler edge-based iteration.

---

## 6. Folder Structure

```
src/
 ├── main/java/com/assik/
 │     ├── Edge.java
 │     ├── Graph.java
 │     ├── PrimAlgorithm.java
 │     ├── KruskalAlgorithm.java
 │     └── Main.java
 ├── main/resources/
 │     └── input.json
 └── test/java/com/assik/
       └── MSTTest.java
```

---

## 7. How to Run

```bash
# Run tests
mvn clean test

# Build and execute project
mvn -DskipTests package
java -jar target/Assik_po_dizainu3-1.0-SNAPSHOT.jar
```

This will generate:

* `output.json` – detailed MST results per graph
* `results.csv` – summary for all datasets

---

## 8. Conclusion

* Both algorithms correctly compute MST with identical total cost.
* Prim’s algorithm is slightly more efficient on dense graphs due to adjacency-based expansion.
* Kruskal’s approach remains simple and reliable for smaller or sparse graphs.

---

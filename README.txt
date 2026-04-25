# Custom Data Structures + Word Replacement Engine

This project implements core data structures from scratch — a Binary Search Tree, Red-Black Tree, and Hash Map — and applies them to a real problem: efficient, rule-based word replacement in large text files.

The system processes an input file using a set of replacement rules and allows the user to dynamically choose which data structure backs the operation. This makes it easy to compare performance and understand how different data structures behave in a real workload.

---

## Features

- Custom implementations of:
  - Binary Search Tree (BST)
  - Red-Black Tree (self-balancing)
  - Hash Map with chaining and resizing
- Runtime selection of data structure (`bst`, `rbt`, `hash`)
- Word replacement engine with:
  - Transitive replacement resolution (multi-step mappings)
  - Cycle detection to prevent infinite loops
- Performance comparison across data structures
- ASCII tree visualization for inspecting tree structure

---

## How It Works

The main program (`WordReplacer.java`) takes three arguments:
java WordReplacer <input_file> <replacement_rules> <bst|rbt|hash>

### Example
java WordReplacer sample_input.txt sample_replacements.txt hash

### Process

1. Load replacement rules into the selected data structure
2. Parse the input file word by word
3. Apply replacements, resolving chained mappings (e.g., A → B → C)
4. Detect and prevent cycles in replacement rules
5. Output the transformed text

---

## Example

### Replacement Rules
spider -> wonder
man -> woman
girl -> person

### Input
spiderman

### Output
wonderwoman

---

## Data Structures

### Binary Search Tree (BST)
- Ordered structure with O(log n) average operations
- Simpler implementation but can degrade if unbalanced

### Red-Black Tree (RBT)
- Self-balancing tree ensuring O(log n) performance
- Maintains strict structural properties through rotations

### Hash Map
- Uses hashing with chaining for collision handling
- Provides O(1) average lookup and insertion
- Dynamically resizes to maintain performance

All data structures share a common interface, allowing them to be swapped without changing application logic.

---

## Performance

Timing results from running the same workload across all three implementations:
BSTreeMap: 2.167s
RBTreeMap: 1.522s
MyHashMap: 0.713s

As expected:
- Hash map performs best due to constant-time operations
- Red-black tree outperforms BST due to balancing
- BST is slowest due to potential structural imbalance

---

## Project Structure
/src
├── BSTreeMap.java
├── RBTreeMap.java
├── MyHashMap.java
├── WordReplacer.java
├── Node.java
├── Entry.java
├── Pair.java
├── MyMap.java
└── BinarySearchTreePrinter.java

---

## Example Files

- `sample_input.txt` — input text
- `sample_replacements.txt` — replacement rules
- `sample_output.txt` — expected output
- `warandpeace.txt` — large test dataset

---

## Key Design Decisions

- **Interface-based design** allows all data structures to be interchangeable
- **Cycle detection** prevents invalid replacement rules from breaking execution
- **Transitive resolution** ensures full replacement chains are applied correctly
- **Separation of concerns** between data structures and application logic

---

## What I Learned

This project reinforced how deeply data structure choices impact real system performance. It also required thinking beyond isolated implementations — designing something modular, testable, and extensible while handling real edge cases like cycles and chained transformations.

---

## Future Improvements

- Implement deletion for all data structures consistently
- Add benchmarking tools for larger datasets
- Optimize memory usage
- Extend system into an API or interactive tool

---
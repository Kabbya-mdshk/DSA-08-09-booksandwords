# Report: BooksAndWords (tasks 08 and 09)

I implemented both solutions:

- **Task 08:** `HashTableBook.java`, a hash table.
- **Task 09:** `BSTBook.java`, a binary search tree.

`BookFactory.createBook()` returns `HashTableBook`. To test the BST, change it to `return new BSTBook();`. Both versions pass all 10 tests (`CorrectnessTests` and `PerformanceTests`).

Both use `WordCount.java`, which holds a word and its count, and `Algorithms.fastSort()` (my quicksort from task 04) to make the top-100 list.

![Execution times](performance-graph.png)

`compare.csv` has the hash table times and `compare-bst.csv` has the BST times.

| Book | Words | Unique words | Hash table (ms) | BST (ms) |
|---|---:|---:|---:|---:|
| small.txt | 2 308 | 233 | 4 | 4 |
| MetaMorph.txt | 22 128 | 2 967 | 9 | 10 |
| Species.txt | 174 145 | 8 991 | 43 | 60 |
| Ulysses.txt | 225 598 | 29 127 | 62 | 88 |
| WarPeace.txt | 480 967 | 17 560 | 103 | 142 |
| Bulk.txt | 2 378 668 | 97 115 | 734 | 841 |

## 1. The hash function (hash table)

I wrote my own hash function and did not use `String.hashCode()`. It is the DJB2 idea: start from 5381, and for every character do `hash = hash * 33 + character`. The index in the table is `Math.floorMod(hash, table length)`, so it is never negative.

Collisions are handled with **linear probing**: if the place is taken by another word, I try the next place. The table starts at 1024 places and doubles when it gets half full (load factor 0.5), and then every word is placed again in the bigger table.

For Bulk.txt the table grew 8 times, to 262 144 places, for 97 115 unique words, which is about 37 % full. The longest probing was 45 steps. My collision counter (266 391) counts every lookup where the first place was taken by a different word, including lookups of words that were already in the table.

## 2. How the BST gets the top-100 list

The tree is sorted alphabetically by word, so it can find words quickly but not sort them by count. To get the top 100, I walk through the whole tree in order (left, node, right) and copy every word and its count into an array. Then I sort the array with quicksort by count, biggest first, and take the first 100.

Inserting into the tree is done with a loop, not recursion, so a deep tree cannot cause a stack overflow.

## 3. Correctness

All the correctness tests pass with both implementations, and the word counts and top words match the expected values. I check that the files exist in `setSource()`. An empty book gives an empty list, and asking for a position outside the list returns `null` or `-1`, as `Book.java` requires.

If two words have the same count, the word that appeared first in the book comes first, because `WordCount` stores the order in which each word was first found. This gives the same order every time.

Known limitations:

- Words longer than 100 letters are cut to 100 letters. No real word in the test books is that long, but it could happen in other files.
- `japanese.txt` has no spaces, so whole sentences become one "word". The program follows the rule (only `Character.isLetter`), so this is expected, but it is not what a reader would call a word. Fixing it would need a Japanese dictionary.
- The file is read one `char` at a time, so letters outside the basic Unicode range (surrogate pairs, such as some rare symbols) are not treated as letters. Reading code points instead of chars would fix this.

## 4. Time complexity

- **Reading the book** is O(N) for N characters, because each character is read once.
- **The ignore list** is checked with the given `WordFilter`, which is a linear search, but the list has only 39 words, so it is a constant cost per word.
- **Hash table:** finding or adding a word is O(1) on average, so counting n words is O(n). Doubling the table is O(u) for u unique words, but it happens only about log u times.
- **BST:** finding or adding a word is O(depth). The average is O(log u), so counting is O(n log u). The tree is not balanced: for Bulk.txt it was 56 levels deep, while a perfectly balanced tree would be about 17. In the worst case (words in alphabetical order) it would become a list and be O(u) per word.
- **Top-100 list:** both versions copy all u unique words into an array, O(u), and sort it with quicksort, O(u log u) on average. The middle element is the pivot, which avoids the O(u²) worst case for data that is already sorted. A faster way would be to keep only the best 100 while going through the words, which would be O(u).

The graph shows that both lines grow almost linearly with the size of the book, and the hash table is faster than the BST for every big file, which fits O(n) against O(n log u). Bulk.txt with 2.4 million words takes under a second with both, while the given `BadBookImplementation` is so slow with it that I stopped it after waiting.

## 5. Most difficult things

Understanding why the hash table must be rebuilt when it grows was hard: the index depends on the table length, so every word has to be placed again, not just copied. It was also hard to get the same top-100 order as the tests when many words have the same count, because quicksort does not keep the original order. I solved that by storing the order of first appearance and using it as a tie-breaker in `compareTo`.

## 6. What I learned

I learned how a hash table and a binary search tree work in a real program with millions of items, and how much faster they are than a simple array with linear search. I also learned to measure performance and compare it to time complexity, and to reuse my own code (`Algorithms.fastSort`) from earlier tasks.

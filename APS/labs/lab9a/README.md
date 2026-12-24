# Lab 9a: Word in a network of letters

Given a network of letters and a word, determine whether the word can be formed by traversing consecutive connected letters in the network. Each letter appears only once in the network, and the same letter may be reused multiple times along the path.

**Input:** The first line contains the number of connections between letters, M. The next M lines each contain a pair of letters representing an undirected connection between them. The last line contains the target word to be formed.

**Output:** `true` if the word can be formed, otherwise `false`.

## Example 1

Input:

```
6
A B
A E
B C
E S
S C
B S
SEA
```

Output:

```
true
```

## Example 2

Input:

```
2
A B
D C
ABCD
```

Output:

```
false
```

# Lab 9b

## Task 1: Failing router

There are N routers, numbered 0 to N-1, connected by M undirected links. One router, R, fails. The network then splits into several clusters that are not connected to each other. Print the number of routers in the largest cluster.

**Input:** N, then M, then M lines with a pair of connected routers each, and on the last line the failing router R.

**Output:** one number, the size of the largest cluster.

**Example**

Input:

```
5
4
0 1
1 2
2 3
2 4
1
```

Output:

```
3
```

## Task 2: Hop limit

A network of routers, numbered 0 to N-1, is connected by M undirected links. Packets sent through the network are limited to at most K hops (TTL). A packet sent from a router reaches every other router that is at a distance of at most K hops.

Find the router that reaches the largest number of other routers. If several routers have the same maximum, choose the one with the smallest label.

**Input:** the first line has the number of routers N. The next line has the number of links M. Then M lines follow, each with a pair of connected routers. The last line has the hop limit K.

**Output:** the router that reaches the largest number of other routers.

**Example**

Input:

```
5
4
0 1
1 2
1 3
3 4
1
```

Output:

```
1
```

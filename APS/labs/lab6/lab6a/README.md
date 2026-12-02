# Lab 6A: GPU cluster free VRAM

You are given several GPGPU clusters, each containing a number of graphics processing units (GPUs). Each cluster has a unique hostname, and each GPU has an identifier that is unique within its cluster. Readings report the currently occupied VRAM of individual GPUs. A catalog then provides the total VRAM capacity of every GPU in every cluster. All memory amounts are integers expressed in GB.

Store the latest reading for each GPU and answer M queries from the system administrator. If a query contains only a cluster hostname, print the total free VRAM across all GPUs in that cluster, in the format `cluster totalFreeVram`. If a query contains a cluster hostname and a GPU identifier, print the free VRAM of that GPU only, in the format `cluster gpu freeVram`. Print each answer on a separate line, in query order.

Every cluster and GPU mentioned in the readings and queries exists in the catalog. Every GPU in the catalog has at least one reading, and its occupied memory is in the interval [0, total capacity]. Each GPU within a particular cluster appears exactly once in the catalog.

**Latest reading:** Readings arrive in order and may refer to the same GPU in the same cluster multiple times. A new reading replaces the previous value for that GPU in that cluster; occupied memory is not added across readings. The catalog and queries are given after all readings.

**Free memory:** A GPU's free VRAM is its catalog capacity minus its occupied memory from the latest reading. A cluster's total free memory is the sum of the free memory of all its GPUs.

## Input

- The first line contains the number of readings, N.
- Each of the next N lines contains a reading in the format `cluster gpu occupiedVram`.
- Next comes the number of catalog entries, K, followed by K lines in the format `cluster gpu capacity`.
- Finally, the number of queries, M, is given, followed by M lines, each containing `cluster` or `cluster gpu`.

N, K, and M are positive. Cluster hostnames and GPU identifiers do not contain spaces.

## Output

Print one line for each query.

- For a whole-cluster query, use `cluster totalFreeVram`.
- For a specific-GPU query, use `cluster gpu freeVram`.

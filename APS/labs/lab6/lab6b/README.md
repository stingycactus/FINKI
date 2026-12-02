# Lab 6B: GPU cluster status

You are given **N** GPGPU clusters, each with a unique name and at least four NVIDIA 5080 GPUs. Each GPU has a total VRAM capacity of **16 GB**. Each cluster is described by a sequence of integers giving the currently occupied VRAM of its GPUs, in GB. Each value belongs to the interval **[0, 16]**.

Each cluster has a positive integer **X**, representing the memory in GB required by a task. The task must run on **one GPU**. If at least one GPU has at least X GB of free VRAM, the cluster's status is `AVAILABLE`. If no individual GPU has enough free memory, but the combined free memory of all GPUs is at least X GB, the status is `FRAGMENTED`. If even the combined free memory is less than X GB, the status is `INSUFFICIENT`.

Then **M** queries are given, each containing a cluster name. For each query, print that cluster's status on a separate line, in query order. Each cluster is defined once, every queried cluster exists, and there is at least one query. Queries do not change the cluster states.

**Fragmented memory:** A GPU's free memory is `16 - occupied memory`. Free memory on different GPUs cannot be combined to run the task. Enough total free memory therefore does not guarantee that the task fits on one GPU.

**Example test case explained:** The example test case contains three clusters. For `cuda-0`, occupied memory is `8, 8, 8, 8` GB and `X = 12`. For `gpgpu-1`, the values are `0, 16, 16, 16` GB and `X = 12`.

**Queries and output in the example test case:** The queries are `cuda-0` and `gpgpu-1`. In `cuda-0`, each GPU has `16 - 8 = 8` GB free, for a total of 32 GB. The task requires 12 GB. There is enough free memory in total, but no individual GPU has 12 GB free, so the answer is `FRAGMENTED`. The query for `gpgpu-1` is answered analogously with `AVAILABLE`. The two output lines are `FRAGMENTED` and `AVAILABLE`.

## Input

- The first line contains the number of clusters, N.
- Two lines follow for each cluster. The first contains the cluster name followed by its GPUs' occupied VRAM values, separated by spaces. The second contains that cluster's value of X.
- Next comes M, followed by M lines containing the queried cluster names.

N and M are positive. Cluster names do not contain spaces.

## Output

For each query, print only the appropriate status: `AVAILABLE`, `FRAGMENTED`, `INSUFFICIENT`. Print each answer on a separate line, without the cluster name.

## Example

Input:

```
3
cuda-0 8 8 8 8
12
gpgpu-1 0 16 16 16
12
cuda-1 16 16 0 0
12
2
cuda-0
gpgpu-1
```

Output:

```
FRAGMENTED
AVAILABLE
```

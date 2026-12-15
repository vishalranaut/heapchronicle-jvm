# Contributing

Run `bash verify.sh` before proposing changes. Include a minimal reproducer for each behavioral fix. Update [test/Checks.java](test/Checks.java) and describe the effect on memory use and running time.

Accepts an adjacency matrix in row-list form and shallow byte counts. This educational fixed-point implementation targets small snapshots, not full production heap dumps. Unreachable nodes have parent -1 and zero retained size.

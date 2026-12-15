# Heap analysis

## Goal

Compute retained heap sizes and immediate dominators for a rooted object graph.

## Decision

Start from a designated heap root, exclude unreachable objects and iteratively intersect predecessor dominator sets until convergence. An object contributes bytes to every dominator. The closest strict dominator is the one with the deepest dominator set.

## Constraints

Accepts an adjacency list and shallow byte counts. The fixed-point iteration targets small snapshots. Unreachable nodes have parent -1 and zero retained size.

## Verification

Check retained sizes against reachability after removing each object. Include a cycle, a shared child and an unreachable object. Run [the checks](../test/Checks.java) with `bash verify.sh`. The optional `bash benchmark.sh` measures the full verification cycle, including tool startup and compilation where applicable.

The exhaustive check compares both immediate dominators and retained bytes with a second implementation that removes one vertex at a time. It covers all 4,096 directed graphs on four labeled vertices without self-loops, with each of the four vertices as the root. See [GraphOracle.java](../test/GraphOracle.java).

# heapchronicle-jvm

Compute retained heap sizes and immediate dominators for a rooted object graph.

Start from a designated heap root, exclude unreachable objects and iteratively intersect predecessor dominator sets until convergence. An object contributes bytes to every dominator. The closest strict dominator is the one with the deepest dominator set.

## Run the checks

Use JDK 21. From the repository root run the same checks as CI.

```sh
bash verify.sh
```

## Executable example

[Source](src/Engine.java) · [Example tests](test/Checks.java) · [Design decision](docs/design.md)

Check retained sizes against reachability after removing each object. Include a cycle, a shared child and an unreachable object. The following example is the full contents of `test/Checks.java`.

```java
import java.util.*;

public class Checks {
  public static void main(String[] args) throws Exception {
    var r =
        Engine.analyze(
            0, new int[][] {{1, 2}, {3}, {3}, {4}, {3}, {}}, new long[] {1, 2, 3, 4, 5, 900});
    assert Arrays.equals(r.parent(), new int[] {-1, 0, 0, 0, 3, -1});
    assert Arrays.equals(r.retained(), new long[] {15, 2, 3, 9, 5, 0});
    Random rng = new Random(10);
    for (int k = 0; k < 100; k++) {
      int[][] graph = new int[10][];
      long[] bytes = new long[10];
      Arrays.fill(bytes, 1);
      for (int i = 0; i < 10; i++) graph[i] = new int[] {(i + 1) % 10, rng.nextInt(10)};
      long[] sums = Engine.analyze(0, graph, bytes).retained();
      for (int cut = 0; cut < 10; cut++) {
        var visited = new HashSet<Integer>();
        var queue = new ArrayDeque<Integer>();
        queue.add(0);
        while (!queue.isEmpty()) {
          int x = queue.remove();
          if (x != cut && visited.add(x)) for (int y : graph[x]) queue.add(y);
        }
        assert 10 - visited.size() == sums[cut];
      }
    }
    System.out.println("All assertions passed");
  }
}
```

## Exhaustive checks

The exhaustive check compares both immediate dominators and retained bytes with a second implementation that removes one vertex at a time. It covers all 4,096 directed graphs on four labeled vertices without self-loops, with each of the four vertices as the root. See [GraphOracle.java](test/GraphOracle.java).

## Limits

Accepts an adjacency list and shallow byte counts. The fixed-point iteration targets small snapshots. Unreachable nodes have parent -1 and zero retained size.

## Further work

Group by allocation site. See [contribution notes](CONTRIBUTING.md) and [license](LICENSE).

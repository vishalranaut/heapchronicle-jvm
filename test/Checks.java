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
    // An unreachable predecessor contributes neither bytes nor a path.
    int[][] graph = {{1}, {}, {1, 1}};
    var report = Engine.analyze(2, graph, new long[] {Long.MAX_VALUE, 7, 3});
    assert Arrays.equals(report.retained(), new long[] {0, 7, 10});
    assert Arrays.equals(report.parent(), new int[] {-1, 2, -1});
    try {
      Engine.analyze(0, graph, new long[] {Long.MAX_VALUE, 1, 0});
      throw new AssertionError("retained size wrapped");
    } catch (ArithmeticException expected) {
    }
    System.out.println("All assertions passed");
  }
}

import java.util.Arrays;

/** Independent check by vertex removal for every directed, loop-free four-node graph and root. */
public final class GraphOracle {
  private static int reachable(int[] edges, int root, int cut) {
    if (cut == root) return 0;
    int reached = 1 << root, before;
    do {
      before = reached;
      for (int i = 0; i < edges.length; i++)
        if (i != cut && (reached & (1 << i)) != 0) reached |= edges[i];
      if (cut >= 0) reached &= ~(1 << cut);
    } while (before != reached);
    return reached;
  }

  public static void main(String[] args) {
    long[] sizes = {1L, 3L, 9L, 27L};
    int checked = 0;
    // Twelve directed edges are possible. A mask specifies which edges are present.
    for (int mask = 0; mask < 4096; mask++) {
      int[] edges = new int[4];
      int[][] rows = new int[4][];
      for (int u = 0, k = 0; u < 4; u++) {
        for (int v = 0; v < 4; v++) if (u != v && ((mask >> k++) & 1) == 1) edges[u] |= 1 << v;
        int pos = 0;
        rows[u] = new int[Integer.bitCount(edges[u])];
        for (int v = 0; v < 4; v++) if ((edges[u] & (1 << v)) != 0) rows[u][pos++] = v;
      }
      for (int root = 0; root < 4; root++) {
        int all = reachable(edges, root, -1);
        int[] lost = new int[4], expectedParent = new int[4];
        long[] expectedSize = new long[4];
        Arrays.fill(expectedParent, -1);
        for (int i = 0; i < 4; i++) {
          lost[i] = all & ~reachable(edges, root, i);
          for (int v = 0; v < 4; v++) if ((lost[i] & (1 << v)) != 0) expectedSize[i] += sizes[v];
        }
        for (int v = 0; v < 4; v++) {
          for (int p = 0; p < 4; p++)
            if (p != v && (lost[p] & (1 << v)) != 0) {
              // Strict dominators form a chain. Its deepest node has the smallest dominated
              // subtree.
              int old = expectedParent[v];
              if (old == -1 || Integer.bitCount(lost[p]) < Integer.bitCount(lost[old]))
                expectedParent[v] = p;
            }
        }
        var actual = Engine.analyze(root, rows, sizes);
        if (!Arrays.equals(expectedSize, actual.retained())
            || !Arrays.equals(expectedParent, actual.parent()))
          throw new AssertionError("Mismatch at mask " + mask + " and root " + root);
        checked++;
      }
    }
    System.out.println("Verified " + checked + " rooted graphs by independent vertex removal");
  }
}

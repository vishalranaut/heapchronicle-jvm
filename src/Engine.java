import java.util.*;

public final class Engine {
  public record Report(int[] parent, long[] retained) {}

  public static Report analyze(int root, int[][] edges, long[] sizes) {
    int n = edges.length;
    if (root < 0 || root >= n || n != sizes.length) throw new IllegalArgumentException();
    List<List<Integer>> pred = new ArrayList<>();
    for (int i = 0; i < n; i++) pred.add(new ArrayList<>());
    for (int i = 0; i < n; i++) {
      if (sizes[i] < 0) throw new IllegalArgumentException();
      for (int j : edges[i]) {
        if (j < 0 || j >= n) throw new IllegalArgumentException();
        pred.get(j).add(i);
      }
    }
    BitSet reach = new BitSet();
    var q = new ArrayDeque<Integer>();
    q.add(root);
    while (!q.isEmpty()) {
      int i = q.remove();
      if (reach.get(i)) continue;
      reach.set(i);
      for (int v : edges[i]) q.add(v);
    }
    BitSet[] dom = new BitSet[n];
    for (int i = 0; i < n; i++) dom[i] = (BitSet) reach.clone();
    dom[root].clear();
    dom[root].set(root);
    boolean changed;
    do {
      changed = false;
      for (int i = 0; i < n; i++) {
        if (i == root || !reach.get(i)) continue;
        var b = (BitSet) reach.clone();
        for (int u : pred.get(i)) if (reach.get(u)) b.and(dom[u]);
        b.set(i);
        if (!b.equals(dom[i])) {
          dom[i] = b;
          changed = true;
        }
      }
    } while (changed);
    int[] parent = new int[n];
    Arrays.fill(parent, -1);
    long[] retained = new long[n];
    for (int i = 0; i < n; i++)
      if (reach.get(i))
        for (int d = dom[i].nextSetBit(0); d >= 0; d = dom[i].nextSetBit(d + 1)) {
          retained[d] = Math.addExact(retained[d], sizes[i]);
          if (d != i && (parent[i] < 0 || dom[d].cardinality() > dom[parent[i]].cardinality()))
            parent[i] = d;
        }
    return new Report(parent, retained);
  }
}

import edu.princeton.cs.algs4.*;

public class Main {
    public static void main(String[] args) {
        String[] words = new In("courses.txt").readAllStrings();
        SeparateChainingHashST<String, Integer> ids = new SeparateChainingHashST<>();
        String[] names = new String[words.length];
        int count = 0;

        for (String w : words) {
            if (!ids.contains(w)) {
                names[count] = w;
                ids.put(w, count++);
            }
        }

        Digraph g = new Digraph(count);
        for (int i = 0; i + 1 < words.length; i += 2) {
            g.addEdge(ids.get(words[i]), ids.get(words[i + 1]));
        }

        for (int v = 0; v < g.V(); v++) {
            for (int w : g.adj(v)) {
                StdOut.println(names[v] + " -> " + names[w]);
            }
        }
        int[] in = indegrees(g);
        for (int v = 0; v < g.V(); v++) {
            StdOut.println(names[v] + ": " + in[v]);
        }
        kahn(g, names);
        StdOut.println("--- DFS topological sort ---");
        Topological topological = new Topological(g);
        if (topological.hasOrder()) {
            for (int v : topological.order()) {
                StdOut.println(names[v]);
            }
        } else {
            DirectedCycle finder = new DirectedCycle(g);
            StdOut.println("Courses in the cycle:");
            for (int v : finder.cycle()) {
                StdOut.println(names[v]);
            }
        }

    }
    static int[] indegrees(Digraph g) {
        int[] indegree = new int[g.V()];
        for (int v = 0; v < g.V(); v++) {
            for (int w : g.adj(v)) {
                indegree[w]++;
            }
        }
        return indegree;
    }
    static void kahn(Digraph g, String[] names) {
        int[] in = indegrees(g);
        Queue<Integer> queue = new Queue<>();

        for (int v = 0; v < g.V(); v++) {
            if (in[v] == 0) {
                queue.enqueue(v);
            }
        }
        int taken = 0;
        while (!queue.isEmpty()) {
            // A
            int v = queue.dequeue();
            // B
            StdOut.println(names[v]);
            taken++;
            for (int w : g.adj(v)) {
                // C
                in[w]--;
                // D
                if (in[w] == 0) {
                    queue.enqueue(w);
                }
            }
        }
        if (taken < g.V()) {
            StdOut.println("Cycle detected!");
        }
    }
}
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
        benchmark();
        while (true) {
            StdOut.println("\n1) Show prerequisites  2) Eligible courses  3) Add prerequisite  4) Remove prerequisite  5) Add course  6) Remove course 7) Show order 0) Exit");
            if (StdIn.isEmpty()) break;
            String choice = StdIn.readString();
            if (choice.equals("0")) break;
            if (choice.equals("1")) {
                StdOut.println("Course name:");
                String course = StdIn.readString();
                if (!ids.contains(course)) {
                    StdOut.println("Unknown course!");
                    continue;
                }
                for (int v = 0; v < g.V(); v++) {
                    for (int w : g.adj(v)) {
                        if (w == ids.get(course)) {
                            StdOut.println(names[v]);
                        }
                    }
                }
            }
            if (choice.equals("2")) {
                StdOut.println("Completed courses, then type done:");
                boolean[] done = new boolean[g.V()];
                while (!StdIn.isEmpty()) {
                    String c = StdIn.readString();
                    if (c.equals("done")) break;
                    if (ids.contains(c)) done[ids.get(c)] = true;
                    else StdOut.println("Unknown course: " + c);
                }
                boolean[] blocked = new boolean[g.V()];
                for (int v = 0; v < g.V(); v++) {
                    if (!done[v]) {
                        for (int w : g.adj(v)) blocked[w] = true;
                    }
                }
                StdOut.println("You can take:");
                for (int v = 0; v < g.V(); v++) {
                    if (!done[v] && !blocked[v]) StdOut.println(names[v]);
                }
            }
            if (choice.equals("3")) {
                StdOut.println("Prerequisite and course:");
                String a = StdIn.readString();
                String b = StdIn.readString();
                if (!ids.contains(a) || !ids.contains(b)) {
                    StdOut.println("Unknown course!");
                    continue;
                }
                g.addEdge(ids.get(a), ids.get(b));
                if (new DirectedCycle(g).hasCycle()) {
                    StdOut.println("Warning: this creates a cycle!");
                } else {
                    StdOut.println("Added.");
                }
            }
            if (choice.equals("4")) {
                StdOut.println("Prerequisite and course to remove:");
                String a = StdIn.readString();
                String b = StdIn.readString();
                if (!ids.contains(a) || !ids.contains(b)) {
                    StdOut.println("Unknown course!");
                    continue;
                }
                Digraph copy = new Digraph(g.V());
                for (int v = 0; v < g.V(); v++) {
                    for (int w : g.adj(v)) {
                        if (v != ids.get(a) || w != ids.get(b)) copy.addEdge(v, w);
                    }
                }
                StdOut.println(copy.E() < g.E() ? "Removed." : "No such prerequisite.");
                g = copy;
            }
            if (choice.equals("5")) {
                StdOut.println("New course name:");
                String name = StdIn.readString();
                if (ids.contains(name) || count == names.length) {
                    StdOut.println("Cannot add this course!");
                    continue;
                }
                names[count] = name;
                ids.put(name, count);
                count++;
                Digraph bigger = new Digraph(count);
                for (int v = 0; v < g.V(); v++) {
                    for (int w : g.adj(v)) bigger.addEdge(v, w);
                }
                g = bigger;
                StdOut.println("Course added.");
            }
            if (choice.equals("6")) {
                StdOut.println("Course to remove:");
                String name = StdIn.readString();
                if (!ids.contains(name)) {
                    StdOut.println("Unknown course!");
                    continue;
                }
                int r = ids.get(name);
                ids.delete(name);
                for (int v = r; v < count - 1; v++) {
                    names[v] = names[v + 1];
                    ids.put(names[v], v);
                }
                count--;
                Digraph smaller = new Digraph(count);
                for (int v = 0; v < g.V(); v++) {
                    for (int w : g.adj(v)) {
                        if (v != r && w != r) {
                            smaller.addEdge(v > r ? v - 1 : v, w > r ? w - 1 : w);
                        }
                    }
                }
                g = smaller;
                StdOut.println("Course removed.");
            }
            if (choice.equals("7")) {
                for (int v = 0; v < g.V(); v++) {
                    for (int w : g.adj(v)) StdOut.println(names[v] + " -> " + names[w]);
                }
                StdOut.println("--- Course order (Kahn) ---");
                kahn(g, names);
                DirectedCycle check = new DirectedCycle(g);
                if (check.hasCycle()) {
                    StdOut.println("Courses in the cycle:");
                    for (int v : check.cycle()) StdOut.println(names[v]);
                }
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
    static void kahnSilent(Digraph g) {
        int[] in = indegrees(g);
        Queue<Integer> queue = new Queue<>();
        for (int v = 0; v < g.V(); v++) {
            if (in[v] == 0) queue.enqueue(v);
        }
        while (!queue.isEmpty()) {
            int v = queue.dequeue();
            for (int w : g.adj(v)) {
                in[w]--;
                if (in[w] == 0) queue.enqueue(w);
            }
        }
    }

    static void benchmark() {
        int[] sizes = {1000, 10000, 100000};
        for (int n : sizes) {
            Digraph d = new Digraph(n);
            for (int i = 0; i < 2 * n; i++) {
                int a = StdRandom.uniformInt(n - 1);
                int b = StdRandom.uniformInt(a + 1, n);
                d.addEdge(a, b);
            }
            long t0 = System.nanoTime();
            for (int r = 0; r < 20; r++) kahnSilent(d);
            long t1 = System.nanoTime();
            for (int r = 0; r < 20; r++) new Topological(d);
            long t2 = System.nanoTime();
            StdOut.println("V=" + n + "  Kahn ms: " + (t1 - t0) / 20e6
                    + "  DFS ms: " + (t2 - t1) / 20e6);
        }
    }
}
package scoreme;

import java.util.List;

/**
 * A fully-parsed MSME Credit Pipeline Scheduling instance (Section 5 of the
 * assignment). This is pure data: it does not decide feasibility or run any
 * search — that belongs in your Task 3 algorithm class.
 *
 * The conflict graph is exposed both as the raw edge list (for algorithms
 * that want to iterate edges, e.g. building a penalty term) and as an
 * adjacency list (for algorithms that need fast neighbor lookups, e.g.
 * DSATUR-style saturation degree counting).
 */
public final class Instance {

    private final List<Task> tasks;
    private final List<int[]> conflicts;       // raw (i, j) edges, 0-based task indices
    private final List<List<Integer>> adjacency; // adjacency[i] = neighbors of task i
    private final double[][] slotCapacities;   // capacities[s] = [CPU, RAM, GPU, Network]
    private final int k;                       // number of slots
    private final int d;                       // number of resource dimensions

    public Instance(List<Task> tasks, List<int[]> conflicts, List<List<Integer>> adjacency,
                     double[][] slotCapacities, int k, int d) {
        this.tasks = tasks;
        this.conflicts = conflicts;
        this.adjacency = adjacency;
        this.slotCapacities = slotCapacities;
        this.k = k;
        this.d = d;
    }

    public List<Task> tasks() { return tasks; }
    public List<int[]> conflicts() { return conflicts; }
    public List<List<Integer>> adjacency() { return adjacency; }
    public double[][] slotCapacities() { return slotCapacities; }
    public int k() { return k; }
    public int d() { return d; }
    public int n() { return tasks.size(); }
}

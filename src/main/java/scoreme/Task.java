package scoreme;

/**
 * A single credit-pipeline task from the problem instance.
 *
 * This is a pure data holder (no scheduling logic). Kept immutable so it can be
 * shared safely across whatever search/heuristic structures Task 3's algorithm
 * builds (e.g. copied into multiple candidate assignments without aliasing bugs).
 */
public final class Task {

    private final int index;          // position in the original task list (0-based)
    private final String id;          // e.g. "T0"
    private final double[] resources; // [CPU, RAM, GPU, Network] — length == d
    private final double weight;      // lender priority weight w(t)
    private final int windowLo;       // earliest permitted slot, inclusive
    private final int windowHi;       // latest permitted slot, inclusive

    public Task(int index, String id, double[] resources, double weight, int windowLo, int windowHi) {
        this.index = index;
        this.id = id;
        this.resources = resources;
        this.weight = weight;
        this.windowLo = windowLo;
        this.windowHi = windowHi;
    }

    public int index() { return index; }
    public String id() { return id; }
    public double[] resources() { return resources; }
    public double weight() { return weight; }
    public int windowLo() { return windowLo; }
    public int windowHi() { return windowHi; }

    @Override
    public String toString() {
        return "Task{" + id + ", res=" + java.util.Arrays.toString(resources)
                + ", w=" + weight + ", window=[" + windowLo + "," + windowHi + "]}";
    }
}

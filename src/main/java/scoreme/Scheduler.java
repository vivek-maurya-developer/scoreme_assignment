package scoreme;

/**
 * Contract for your Task 3 algorithm.
 *
 * NOT implemented here on purpose: the assignment's AI Boundary for Task 5
 * explicitly excludes "the scheduling loop, conflict resolution logic,
 * resource repacking, or neighbourhood search" from AI assistance, and the
 * viva (Task 8) requires you to trace this logic by hand on a fresh instance.
 * Wire your own class (e.g. PriorityWeightedDsatur, ResourceAwareAnnealer —
 * whatever you name your algorithm in Task 3) into Main.java in place of
 * the placeholder below.
 */
public interface Scheduler {

    /**
     * Produce a valid assignment (feasible == true) or explain why none was
     * found / detected as infeasible (feasible == false, with a specific
     * violationReason — e.g. which of F1/F2/F3 failed and for which task).
     *
     * Must run in polynomial time per the assignment's requirements and must
     * never claim feasible == true for an assignment that actually violates
     * F1, F2, or F3 — Task 4's feasibility proof is exactly the argument for
     * why that can't happen with your specific algorithm.
     */
    AssignmentResult schedule(Instance instance);
}

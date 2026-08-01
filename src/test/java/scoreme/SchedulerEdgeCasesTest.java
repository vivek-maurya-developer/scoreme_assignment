package scoreme;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Task 5 requires unit tests for these four edge cases. This is a naming
 * skeleton only — the bodies are intentionally left as TODOs. Filling them
 * in requires asserting on YOUR algorithm's specific behavior (e.g. exactly
 * what violation_reason string your infeasibility detection produces),
 * which is exactly the part the AI Boundary reserves for you.
 *
 * Un-disable each test as you implement your Scheduler and wire it in here.
 */
class SchedulerEdgeCasesTest {

    @Test
    @Disabled("TODO: build an instance whose conflict graph is complete (chromatic number > K) "
            + "and assert your scheduler reports feasible=false with a specific reason.")
    void allConflictGraphExceedingChromaticNumberIsDetectedAsInfeasible() {
        // TODO
    }

    @Test
    @Disabled("TODO: build an instance with one slot whose capacity is [0,0,0,0] and assert "
            + "no task requiring positive resources is ever assigned to it.")
    void zeroCapacitySlotIsNeverUsed() {
        // TODO
    }

    @Test
    @Disabled("TODO: build an instance where a task's SLA window is a single slot (lo == hi) "
            + "and assert your scheduler either places it exactly there or reports infeasibility.")
    void tightSlaWindowIsRespectedExactly() {
        // TODO
    }

    @Test
    @Disabled("TODO: build a single-task instance (n=1, no conflicts) and assert your scheduler "
            + "places it validly within its window at minimal penalty.")
    void singleTaskInstanceIsScheduledTrivially() {
        // TODO
    }
}

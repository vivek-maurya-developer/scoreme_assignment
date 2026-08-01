package scoreme;

import com.google.gson.annotations.SerializedName;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Output of a scheduling run, matching the required JSON schema from Task 5:
 *   assignment (task_id -> slot), penalty, runtime_ms, feasible, violation_reason.
 *
 * Pure data holder — filled in by whatever algorithm you implement in
 * Scheduler, never computed here.
 */
public final class AssignmentResult {

    public final Map<String, Integer> assignment; // task id -> slot index
    public final double penalty;
    @SerializedName("runtime_ms")
    public final long runtimeMs;
    public final boolean feasible;
    @SerializedName("violation_reason")
    public final String violationReason; // null when feasible

    private AssignmentResult(Map<String, Integer> assignment, double penalty, long runtimeMs,
                              boolean feasible, String violationReason) {
        this.assignment = assignment;
        this.penalty = penalty;
        this.runtimeMs = runtimeMs;
        this.feasible = feasible;
        this.violationReason = violationReason;
    }

    public static AssignmentResult feasible(Map<String, Integer> assignment, double penalty, long runtimeMs) {
        return new AssignmentResult(new LinkedHashMap<>(assignment), penalty, runtimeMs, true, null);
    }

    public static AssignmentResult infeasible(String reason, long runtimeMs) {
        return new AssignmentResult(new LinkedHashMap<>(), Double.NaN, runtimeMs, false, reason);
    }
}

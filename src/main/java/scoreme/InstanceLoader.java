package scoreme;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads a problem instance from the JSON format produced by the assignment's
 * Python instance generator (Section 5): keys tasks, conflicts, resources,
 * capacities, windows, weights, K.
 *
 * Deliberately permitted under the AI Boundary ("AI may help with JSON
 * parsing, data class definitions") — this class does no scheduling
 * reasoning at all, only structural validation.
 *
 * Security / robustness notes (why each check exists):
 *  - File size is capped before read to avoid unbounded memory use from a
 *    malformed or malicious input file.
 *  - Every array length is cross-checked against `n`/`K`/`d` so a truncated
 *    or tampered JSON file fails fast with a clear message instead of
 *    surfacing as a confusing ArrayIndexOutOfBoundsException deep inside
 *    your Task 3 algorithm.
 *  - Conflict indices are range-checked against `n` before being used to
 *    build the adjacency list, so a bad index can't corrupt the graph.
 *  - Gson is configured without HTML escaping disabled by default and with
 *    no custom type adapters that execute code, so untrusted JSON content
 *    cannot trigger arbitrary deserialization behavior.
 */
public final class InstanceLoader {

    private static final long MAX_FILE_BYTES = 50L * 1024 * 1024; // 50 MB guard
    private final Gson gson = new Gson();

    /** Raw shape of the JSON file — field names must match the Python generator's dict keys. */
    private static final class InstanceJson {
        List<String> tasks;
        List<List<Integer>> conflicts;
        List<List<Double>> resources;
        List<List<Double>> capacities;
        List<List<Integer>> windows;
        List<Double> weights;
        int K;
    }

    public Instance load(Path jsonFile) throws IOException {
        long size = Files.size(jsonFile);
        if (size <= 0) {
            throw new IOException("Instance file is empty: " + jsonFile);
        }
        if (size > MAX_FILE_BYTES) {
            throw new IOException("Instance file exceeds " + MAX_FILE_BYTES + " bytes, refusing to load: " + jsonFile);
        }

        InstanceJson raw;
        try (Reader reader = Files.newBufferedReader(jsonFile, StandardCharsets.UTF_8)) {
            raw = gson.fromJson(reader, InstanceJson.class);
        } catch (JsonSyntaxException e) {
            throw new IOException("Malformed instance JSON in " + jsonFile + ": " + e.getMessage(), e);
        }
        return fromRaw(raw, jsonFile.toString());
    }

    private Instance fromRaw(InstanceJson raw, String sourceLabel) throws IOException {
        if (raw == null) {
            throw new IOException("Instance JSON parsed to null: " + sourceLabel);
        }
        requireNonNull(raw.tasks, "tasks", sourceLabel);
        requireNonNull(raw.conflicts, "conflicts", sourceLabel);
        requireNonNull(raw.resources, "resources", sourceLabel);
        requireNonNull(raw.capacities, "capacities", sourceLabel);
        requireNonNull(raw.windows, "windows", sourceLabel);
        requireNonNull(raw.weights, "weights", sourceLabel);

        int n = raw.tasks.size();
        int k = raw.K;
        if (k <= 0) {
            throw new IOException("K (number of slots) must be positive, got " + k + " in " + sourceLabel);
        }
        if (raw.resources.size() != n || raw.windows.size() != n || raw.weights.size() != n) {
            throw new IOException(String.format(
                    "Length mismatch in %s: tasks=%d resources=%d windows=%d weights=%d (all must be equal)",
                    sourceLabel, n, raw.resources.size(), raw.windows.size(), raw.weights.size()));
        }
        if (raw.capacities.size() != k) {
            throw new IOException(String.format(
                    "capacities has %d rows but K=%d in %s", raw.capacities.size(), k, sourceLabel));
        }

        int d = raw.resources.isEmpty() ? 0 : raw.resources.get(0).size();

        // Build Task objects with per-field validation.
        List<Task> tasks = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            List<Double> resList = raw.resources.get(i);
            if (resList.size() != d) {
                throw new IOException("Task " + i + " has " + resList.size() + " resource dims, expected " + d
                        + " in " + sourceLabel);
            }
            double[] res = toDoubleArray(resList);

            List<Integer> window = raw.windows.get(i);
            if (window.size() != 2) {
                throw new IOException("Task " + i + " window must have exactly 2 entries [lo, hi] in " + sourceLabel);
            }
            int lo = window.get(0);
            int hi = window.get(1);
            if (lo < 0 || hi >= k || lo > hi) {
                throw new IOException(String.format(
                        "Task %d has invalid SLA window [%d, %d] for K=%d in %s", i, lo, hi, k, sourceLabel));
            }

            double weight = raw.weights.get(i);
            if (weight < 0) {
                throw new IOException("Task " + i + " has negative weight " + weight + " in " + sourceLabel);
            }

            String id = (raw.tasks.get(i) != null) ? raw.tasks.get(i) : ("T" + i);
            tasks.add(new Task(i, id, res, weight, lo, hi));
        }

        // Slot capacities.
        double[][] capacities = new double[k][];
        for (int s = 0; s < k; s++) {
            List<Double> capRow = raw.capacities.get(s);
            if (capRow.size() != d) {
                throw new IOException("Slot " + s + " capacity has " + capRow.size() + " dims, expected " + d
                        + " in " + sourceLabel);
            }
            capacities[s] = toDoubleArray(capRow);
        }

        // Conflict edges + adjacency list, with bounds checking on every index.
        List<int[]> conflicts = new ArrayList<>(raw.conflicts.size());
        List<List<Integer>> adjacency = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            adjacency.add(new ArrayList<>());
        }
        for (List<Integer> edge : raw.conflicts) {
            if (edge.size() != 2) {
                throw new IOException("Conflict edge must have exactly 2 entries in " + sourceLabel);
            }
            int a = edge.get(0);
            int b = edge.get(1);
            if (a < 0 || a >= n || b < 0 || b >= n) {
                throw new IOException(String.format(
                        "Conflict edge (%d, %d) out of range for n=%d in %s", a, b, n, sourceLabel));
            }
            conflicts.add(new int[]{a, b});
            adjacency.get(a).add(b);
            adjacency.get(b).add(a);
        }

        return new Instance(tasks, conflicts, adjacency, capacities, k, d);
    }

    private static double[] toDoubleArray(List<Double> values) {
        double[] out = new double[values.size()];
        for (int i = 0; i < values.size(); i++) {
            out[i] = values.get(i);
        }
        return out;
    }

    private static void requireNonNull(Object field, String name, String sourceLabel) throws IOException {
        if (field == null) {
            throw new IOException("Missing required field '" + name + "' in " + sourceLabel);
        }
    }
}

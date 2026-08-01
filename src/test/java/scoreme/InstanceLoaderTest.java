package scoreme;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for InstanceLoader only (permitted boilerplate). These do NOT cover
 * the Task 5 required edge cases (all-conflict graph, zero-capacity slot,
 * tight SLA windows, single-task instance) — those test your Scheduler's
 * behavior, not the loader, and belong in a test class you write yourself
 * once your algorithm exists. See SchedulerEdgeCasesTest for the skeleton.
 */
class InstanceLoaderTest {

    private static Path resource(String name) {
        return Paths.get("src/test/resources", name);
    }

    @Test
    void loadsToyInstanceWithCorrectShape() throws IOException {
        Instance instance = new InstanceLoader().load(resource("toy_instance.json"));

        assertEquals(6, instance.n());
        assertEquals(4, instance.k());
        assertEquals(4, instance.d());
        assertEquals(6, instance.conflicts().size());
        assertEquals("T0", instance.tasks().get(0).id());
        assertArrayEquals(new double[]{8, 32, 4, 1.5}, instance.tasks().get(0).resources());
        assertEquals(0, instance.tasks().get(0).windowLo());
        assertEquals(2, instance.tasks().get(0).windowHi());
    }

    @Test
    void adjacencyListIsSymmetric() throws IOException {
        Instance instance = new InstanceLoader().load(resource("toy_instance.json"));
        // Edge (0,1) in conflicts must appear as a neighbor in both directions.
        assertTrue(instance.adjacency().get(0).contains(1));
        assertTrue(instance.adjacency().get(1).contains(0));
    }

    @Test
    void rejectsOutOfRangeConflictIndex() throws IOException {
        Path tmp = java.nio.file.Files.createTempFile("bad_instance", ".json");
        java.nio.file.Files.writeString(tmp, """
                {"tasks": ["T0"], "conflicts": [[0, 5]], "resources": [[1,1,1,1]],
                 "capacities": [[1,1,1,1]], "windows": [[0,0]], "weights": [1], "K": 1}
                """);
        assertThrows(IOException.class, () -> new InstanceLoader().load(tmp));
        java.nio.file.Files.deleteIfExists(tmp);
    }

    @Test
    void rejectsMismatchedArrayLengths() throws IOException {
        Path tmp = java.nio.file.Files.createTempFile("bad_instance2", ".json");
        java.nio.file.Files.writeString(tmp, """
                {"tasks": ["T0", "T1"], "conflicts": [], "resources": [[1,1,1,1]],
                 "capacities": [[1,1,1,1]], "windows": [[0,0]], "weights": [1], "K": 1}
                """);
        assertThrows(IOException.class, () -> new InstanceLoader().load(tmp));
        java.nio.file.Files.deleteIfExists(tmp);
    }
}

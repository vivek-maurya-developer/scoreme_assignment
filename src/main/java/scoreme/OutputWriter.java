package scoreme;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Serializes an AssignmentResult to the JSON schema required by Task 5.
 * Permitted boilerplate under the AI Boundary — contains no scheduling logic.
 */
public final class OutputWriter {

    private final Gson gson = new GsonBuilder()
            .serializeSpecialFloatingPointValues() // so an infeasible run's NaN penalty round-trips cleanly
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    public void write(AssignmentResult result, Path outFile) throws IOException {
        String json = gson.toJson(result);
        // Write to a temp file then atomically move, so a crash mid-write never
        // leaves a partially-written/corrupt result file behind for the benchmark
        // harness (Task 6) to accidentally read.
        Path tmp = outFile.resolveSibling(outFile.getFileName() + ".tmp");
        Files.writeString(tmp, json, StandardCharsets.UTF_8);
        Files.move(tmp, outFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                java.nio.file.StandardCopyOption.ATOMIC_MOVE);
    }
}

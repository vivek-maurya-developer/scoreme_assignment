package scoreme;

import java.io.IOException;
import java.nio.file.Path;

/**
 * CLI entry point.
 *
 * Usage:
 *   java -jar msme-pipeline-scheduler.jar --instance path/to/instance.json --out path/to/result.json
 *
 * This class only does argument parsing, timing, and I/O wiring — all
 * permitted boilerplate. It deliberately does NOT contain any scheduling
 * logic: replace YOUR_ALGORITHM_HERE below with your own Scheduler
 * implementation from Task 3/5.
 */
public final class Main {

    public static void main(String[] args) {
        String instancePath = null;
        String outPath = null;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--instance":
                    requireValue(args, i);
                    instancePath = args[++i];
                    break;
                case "--out":
                    requireValue(args, i);
                    outPath = args[++i];
                    break;
                default:
                    System.err.println("Unknown argument: " + args[i]);
                    printUsageAndExit();
            }
        }
        if (instancePath == null || outPath == null) {
            printUsageAndExit();
        }

        Path in = Path.of(instancePath).normalize();
        Path out = Path.of(outPath).normalize();

        AssignmentResult result;
        long start = System.nanoTime();
        try {
            Instance instance = new InstanceLoader().load(in);

            // --- Wire in your own Task 3 algorithm here ---
            Scheduler scheduler = new UnimplementedScheduler();
            // Example once you've written your own class:
            //   Scheduler scheduler = new PriorityWeightedDsatur();

            result = scheduler.schedule(instance);

        } catch (IOException e) {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            result = AssignmentResult.infeasible("Failed to load instance: " + e.getMessage(), elapsedMs);
        } catch (RuntimeException e) {
            // Catch-all so a bug in the algorithm still produces a well-formed
            // result file (feasible=false) instead of leaving the benchmark
            // harness (Task 6) with no output at all for that instance.
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            result = AssignmentResult.infeasible("Scheduler threw an exception: " + e, elapsedMs);
        }

        try {
            new OutputWriter().write(result, out);
        } catch (IOException e) {
            System.err.println("Failed to write output to " + out + ": " + e.getMessage());
            System.exit(1);
        }
    }

    private static void requireValue(String[] args, int flagIndex) {
        if (flagIndex + 1 >= args.length) {
            System.err.println("Missing value for " + args[flagIndex]);
            printUsageAndExit();
        }
    }

    private static void printUsageAndExit() {
        System.err.println("Usage: java -jar msme-pipeline-scheduler.jar --instance <in.json> --out <out.json>");
        System.exit(2);
    }

    /** Placeholder so the project compiles and runs end-to-end before you've written Task 3. */
    private static final class UnimplementedScheduler implements Scheduler {
        @Override
        public AssignmentResult schedule(Instance instance) {
            throw new UnsupportedOperationException(
                    "Replace UnimplementedScheduler in Main.java with your own Task 3 algorithm.");
        }
    }
}

package Main;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import planes.Aircraft;

public final class SummaryIO {
    private SummaryIO() {}

    public static void writeSummary(Path file, List<Aircraft> flights) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (Aircraft flight : flights) {
                writer.write(flight.toString());
                writer.newLine();
            }
        }
    }

    public static List<String> readSummary(Path file) throws IOException {
        if (!Files.exists(file)) {
            return List.of();
        }
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            return reader.lines().toList();
        }
    }
}
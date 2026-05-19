package com.moviebooking.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * FileHandler — Central utility class for all file read/write operations.
 *
 * OOP Concepts Applied:
 * - ABSTRACTION   : Callers do not need to know how file I/O works internally.
 *                   They simply call readAllLines(), appendLine(), etc.
 * - ENCAPSULATION : Internal helper methods are private.
 *
 * Supported Operations:
 * - readAllLines()   → Read every record from a file as a List<String>
 * - writeAllLines()  → Overwrite a file with a new List<String>
 * - appendLine()     → Add a new record at the end of a file
 * - updateLine()     → Replace an existing record that starts with a given ID
 * - deleteLine()     → Remove a record that starts with a given ID
 *
 * Data File Paths (all stored in project root /data folder):
 * - data/users.txt
 * - data/movies.txt
 * - data/showtimes.txt
 * - data/bookings.txt
 * - data/payments.txt
 * - data/reviews.txt
 *
 * Auto-creates the data folder and file if they do not already exist.
 */
public class FileHandler {

    // ── Data File Path Constants ───────────────────────────────────
    public static final String DATA_DIR      = "data/";
    public static final String USERS_FILE    = DATA_DIR + "users.txt";
    public static final String MOVIES_FILE   = DATA_DIR + "movies.txt";
    public static final String SHOWTIMES_FILE = DATA_DIR + "showtimes.txt";
    public static final String BOOKINGS_FILE = DATA_DIR + "bookings.txt";
    public static final String PAYMENTS_FILE = DATA_DIR + "payments.txt";
    public static final String REVIEWS_FILE  = DATA_DIR + "reviews.txt";

    // ─────────────────────────────────────────────────────────────────
    //  READ — Returns all non-empty, non-comment lines from the file
    // ─────────────────────────────────────────────────────────────────

    /**
     * Reads every line from the given file and returns them as a List.
     * - Skips blank lines and comment lines (starting with '#').
     * - Returns an empty list if the file does not exist.
     *
     * Uses: File, FileReader, BufferedReader
     *
     * @param filePath  Path to the text file (e.g. FileHandler.USERS_FILE)
     * @return          List of non-empty data lines
     */
    public static List<String> readAllLines(String filePath) {
        List<String> lines = new ArrayList<>();

        File file = new File(filePath);

        // Return empty list if file does not exist yet
        if (!file.exists()) {
            return lines;
        }

        // Use FileReader wrapped in BufferedReader for efficient line-by-line reading
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                // Skip blank lines and comment lines
                if (!line.isEmpty() && !line.startsWith("#")) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("[FileHandler] ERROR reading file: " + filePath);
            System.err.println("  Reason: " + e.getMessage());
        }

        return lines;
    }

    // ─────────────────────────────────────────────────────────────────
    //  WRITE — Overwrites the entire file with a new list of lines
    // ─────────────────────────────────────────────────────────────────

    /**
     * Overwrites the entire file with the given list of lines.
     * Each line is written followed by a newline character.
     * Auto-creates the data directory and file if they do not exist.
     *
     * Uses: FileWriter, BufferedWriter
     *
     * @param filePath  Path to the text file
     * @param lines     List of lines to write (replaces existing content)
     */
    public static void writeAllLines(String filePath, List<String> lines) {
        ensureFileExists(filePath);

        // false = overwrite mode (not append)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[FileHandler] ERROR writing file: " + filePath);
            System.err.println("  Reason: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────
    //  APPEND — Adds a single new line at the end of the file
    // ─────────────────────────────────────────────────────────────────

    /**
     * Appends a single line at the end of the file.
     * Used when creating (inserting) a new record.
     * Auto-creates the data directory and file if they do not exist.
     *
     * Uses: FileWriter (append=true), BufferedWriter
     *
     * @param filePath  Path to the text file
     * @param line      The CSV line to append (e.g. a toString() result)
     */
    public static void appendLine(String filePath, String line) {
        ensureFileExists(filePath);

        // true = append mode
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("[FileHandler] ERROR appending to file: " + filePath);
            System.err.println("  Reason: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────
    //  UPDATE — Replaces the line whose first CSV field matches the ID
    // ─────────────────────────────────────────────────────────────────

    /**
     * Finds the line in the file whose first field (before the first comma)
     * matches the given ID, and replaces it with updatedLine.
     *
     * If no match is found the file remains unchanged.
     *
     * Uses: readAllLines(), writeAllLines()
     *
     * @param filePath     Path to the text file
     * @param id           The record ID to search for (e.g. "U001", "M003")
     * @param updatedLine  The new CSV line that will replace the old one
     * @return             true if a record was found and updated, false otherwise
     */
    public static boolean updateLine(String filePath, String id, String updatedLine) {
        List<String> allLines = readAllLines(filePath);
        boolean updated = false;

        List<String> result = new ArrayList<>();
        for (String line : allLines) {
            // Match by checking if the line starts with "id,"
            if (getIdFromLine(line).equals(id)) {
                result.add(updatedLine);   // replace with new content
                updated = true;
            } else {
                result.add(line);          // keep unchanged
            }
        }

        if (updated) {
            writeAllLines(filePath, result);
        } else {
            System.err.println("[FileHandler] UPDATE: Record with ID '" + id
                    + "' not found in " + filePath);
        }

        return updated;
    }

    // ─────────────────────────────────────────────────────────────────
    //  DELETE — Removes the line whose first CSV field matches the ID
    // ─────────────────────────────────────────────────────────────────

    /**
     * Finds the line in the file whose first field (before the first comma)
     * matches the given ID, and removes it from the file.
     *
     * If no match is found the file remains unchanged.
     *
     * Uses: readAllLines(), writeAllLines()
     *
     * @param filePath  Path to the text file
     * @param id        The record ID to delete (e.g. "B002", "P001")
     * @return          true if a record was found and deleted, false otherwise
     */
    public static boolean deleteLine(String filePath, String id) {
        List<String> allLines = readAllLines(filePath);
        boolean deleted = false;

        List<String> result = new ArrayList<>();
        for (String line : allLines) {
            if (getIdFromLine(line).equals(id)) {
                deleted = true;  // skip this line — effectively deletes it
            } else {
                result.add(line);
            }
        }

        if (deleted) {
            writeAllLines(filePath, result);
        } else {
            System.err.println("[FileHandler] DELETE: Record with ID '" + id
                    + "' not found in " + filePath);
        }

        return deleted;
    }

    // ─────────────────────────────────────────────────────────────────
    //  PRIVATE HELPERS
    // ─────────────────────────────────────────────────────────────────

    /**
     * Ensures that the data directory and the target file both exist.
     * Creates them automatically if they are missing.
     *
     * Uses: File, Files, Paths
     *
     * @param filePath  Path to the file that must exist before writing
     */
    private static void ensureFileExists(String filePath) {
        try {
            // Create the data/ directory if it does not exist
            File dataDir = new File(DATA_DIR);
            if (!dataDir.exists()) {
                dataDir.mkdirs();  // creates data/ and any missing parent folders
            }

            // Create the file itself if it does not exist
            // Using java.nio.file.Files and Paths (as required)
            java.nio.file.Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                Files.createFile(path);
                System.out.println("[FileHandler] Created new file: " + filePath);
            }
        } catch (IOException e) {
            System.err.println("[FileHandler] ERROR creating file: " + filePath);
            System.err.println("  Reason: " + e.getMessage());
        }
    }

    /**
     * Extracts the ID field (first CSV value before the first comma)
     * from a given line.
     *
     * Example:
     *   "U001,John,john@gmail.com,..." → returns "U001"
     *
     * @param line  A CSV line from a data file
     * @return      The ID string (first field), or empty string if malformed
     */
    private static String getIdFromLine(String line) {
        if (line == null || line.isEmpty()) return "";
        int commaIndex = line.indexOf(',');
        if (commaIndex == -1) return line.trim();     // entire line is the ID
        return line.substring(0, commaIndex).trim();
    }
}

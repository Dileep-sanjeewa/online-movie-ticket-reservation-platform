package com.moviebooking.service;

import com.moviebooking.model.Showtime;
import com.moviebooking.util.FileHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * ShowtimeService — Business logic layer for Showtime Management (Component 03).
 *
 * Responsibilities:
 * - Add new showtimes for a movie
 * - Retrieve all showtimes, or filter by movie or ID
 * - Update and delete showtime records
 *
 * Data file : data/showtimes.txt
 * CSV format: showtimeId,movieId,hallName,showDate,showTime,ticketPrice
 *
 * Uses FileHandler for all file read/write operations.
 */
public class ShowtimeService {

    // ── CSV field indices ─────────────────────────────────────────
    private static final int IDX_SHOWTIME_ID = 0;
    private static final int IDX_MOVIE_ID    = 1;
    private static final int IDX_HALL_NAME   = 2;
    private static final int IDX_SHOW_DATE   = 3;
    private static final int IDX_SHOW_TIME   = 4;
    private static final int IDX_PRICE       = 5;

    // ─────────────────────────────────────────────────────────────
    //  CREATE — Add a new showtime
    // ─────────────────────────────────────────────────────────────

    /**
     * Adds a new showtime by appending its record to showtimes.txt.
     *
     * Validation:
     * - showtimeId must not already exist.
     *
     * @param showtime  A Showtime object with all fields set.
     * @return          true if successfully added, false if ID already exists.
     */
    public boolean addShowtime(Showtime showtime) {
        if (searchShowtimeById(showtime.getShowtimeId()) != null) {
            System.err.println("[ShowtimeService] ADD FAILED: showtimeId '"
                    + showtime.getShowtimeId() + "' already exists.");
            return false;
        }

        FileHandler.appendLine(FileHandler.SHOWTIMES_FILE, showtime.toString());
        System.out.println("[ShowtimeService] Added showtime: " + showtime.getShowtimeId()
                + " for movie " + showtime.getMovieId());
        return true;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Get all showtimes
    // ─────────────────────────────────────────────────────────────

    /**
     * Reads every record from showtimes.txt and returns them as List<Showtime>.
     *
     * @return  List of Showtime objects (may be empty if file has no records).
     */
    public List<Showtime> getAllShowtimes() {
        List<String> lines = FileHandler.readAllLines(FileHandler.SHOWTIMES_FILE);
        List<Showtime> showtimes = new ArrayList<>();

        for (String line : lines) {
            Showtime s = parseLine(line);
            if (s != null) {
                showtimes.add(s);
            }
        }

        return showtimes;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Search by showtimeId
    // ─────────────────────────────────────────────────────────────

    /**
     * Searches showtimes.txt for a record whose showtimeId (field 0) matches.
     *
     * @param showtimeId  The ID to search for (e.g. "ST001").
     * @return            The matching Showtime object, or null if not found.
     */
    public Showtime searchShowtimeById(String showtimeId) {
        List<String> lines = FileHandler.readAllLines(FileHandler.SHOWTIMES_FILE);

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_SHOWTIME_ID
                    && parts[IDX_SHOWTIME_ID].trim().equalsIgnoreCase(showtimeId.trim())) {
                return parseLine(line);
            }
        }

        return null;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Get all showtimes for a specific movie
    // ─────────────────────────────────────────────────────────────

    /**
     * Returns all showtimes whose movieId (field 1) matches the given movieId.
     *
     * @param movieId  The movie ID to filter by (e.g. "M001").
     * @return         List of Showtime objects for that movie.
     */
    public List<Showtime> getShowtimesByMovieId(String movieId) {
        List<String> lines = FileHandler.readAllLines(FileHandler.SHOWTIMES_FILE);
        List<Showtime> results = new ArrayList<>();

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_MOVIE_ID
                    && parts[IDX_MOVIE_ID].trim().equalsIgnoreCase(movieId.trim())) {
                Showtime s = parseLine(line);
                if (s != null) {
                    results.add(s);
                }
            }
        }

        return results;
    }

    // ─────────────────────────────────────────────────────────────
    //  UPDATE — Update an existing showtime record
    // ─────────────────────────────────────────────────────────────

    /**
     * Replaces the existing record whose showtimeId matches
     * with the updated CSV from showtime.toString().
     *
     * @param showtime  The updated Showtime object.
     * @return          true if found and updated, false otherwise.
     */
    public boolean updateShowtime(Showtime showtime) {
        boolean updated = FileHandler.updateLine(
                FileHandler.SHOWTIMES_FILE,
                showtime.getShowtimeId(),
                showtime.toString()
        );

        if (updated) {
            System.out.println("[ShowtimeService] Updated showtime: "
                    + showtime.getShowtimeId());
        }

        return updated;
    }

    // ─────────────────────────────────────────────────────────────
    //  DELETE — Remove a showtime record
    // ─────────────────────────────────────────────────────────────

    /**
     * Permanently removes the record with the given showtimeId.
     *
     * @param showtimeId  The ID of the record to remove (e.g. "ST003").
     * @return            true if found and deleted, false otherwise.
     */
    public boolean deleteShowtime(String showtimeId) {
        boolean deleted = FileHandler.deleteLine(FileHandler.SHOWTIMES_FILE, showtimeId);

        if (deleted) {
            System.out.println("[ShowtimeService] Deleted showtime: " + showtimeId);
        }

        return deleted;
    }

    // ─────────────────────────────────────────────────────────────
    //  HELPER — Generate the next available showtimeId
    // ─────────────────────────────────────────────────────────────

    /**
     * Scans existing records to find the highest showtimeId number,
     * then returns the next ID (e.g. "ST009" if "ST008" is the current max).
     *
     * @return  A new unique showtimeId string.
     */
    public String generateShowtimeId() {
        List<String> lines = FileHandler.readAllLines(FileHandler.SHOWTIMES_FILE);
        int maxNumber = 0;

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_SHOWTIME_ID) {
                String id = parts[IDX_SHOWTIME_ID].trim();
                if (id.startsWith("ST")) {
                    try {
                        int num = Integer.parseInt(id.substring(2));
                        if (num > maxNumber) {
                            maxNumber = num;
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }
        }

        return String.format("ST%03d", maxNumber + 1);
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE — Parse a CSV line into a Showtime object
    // ─────────────────────────────────────────────────────────────

    /**
     * Parses a single CSV line from showtimes.txt into a Showtime object.
     * Returns null if the line is malformed (fewer than 6 fields).
     *
     * @param line  A CSV line from showtimes.txt.
     * @return      A Showtime object, or null on error.
     */
    private Showtime parseLine(String line) {
        if (line == null || line.isBlank()) return null;

        String[] parts = line.split(",", 6);
        if (parts.length < 6) return null;

        Showtime s = new Showtime();
        s.setShowtimeId(parts[IDX_SHOWTIME_ID].trim());
        s.setMovieId(parts[IDX_MOVIE_ID].trim());
        s.setHallName(parts[IDX_HALL_NAME].trim());
        s.setShowDate(parts[IDX_SHOW_DATE].trim());
        s.setShowTime(parts[IDX_SHOW_TIME].trim());
        try {
            s.setTicketPrice(Double.parseDouble(parts[IDX_PRICE].trim()));
        } catch (NumberFormatException e) {
            s.setTicketPrice(0.0);
        }

        return s;
    }
}

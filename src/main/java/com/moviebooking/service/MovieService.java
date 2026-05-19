package com.moviebooking.service;

import com.moviebooking.model.Movie;
import com.moviebooking.model.NowShowingMovie;
import com.moviebooking.model.UpcomingMovie;
import com.moviebooking.util.FileHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * MovieService — Business logic layer for Movie Management (Component 02).
 *
 * Responsibilities:
 * - Add new movies (NowShowingMovie or UpcomingMovie)
 * - Retrieve all movies or search by ID / title
 * - Update and delete movie records
 *
 * Data file : data/movies.txt
 * CSV format: movieId,title,genre,language,duration,description,status,extraDate
 *   status = "Now Showing" → extraDate = showStartDate
 *   status = "Upcoming"    → extraDate = releaseDate
 *
 * Uses FileHandler for all file read/write operations.
 */
public class MovieService {

    // ── CSV field indices ─────────────────────────────────────────
    private static final int IDX_MOVIE_ID   = 0;
    private static final int IDX_TITLE      = 1;
    private static final int IDX_GENRE      = 2;
    private static final int IDX_LANGUAGE   = 3;
    private static final int IDX_DURATION   = 4;
    private static final int IDX_DESCRIPTION = 5;
    private static final int IDX_STATUS     = 6;
    private static final int IDX_EXTRA_DATE = 7;   // showStartDate or releaseDate

    // ─────────────────────────────────────────────────────────────
    //  CREATE — Add a new movie
    // ─────────────────────────────────────────────────────────────

    /**
     * Adds a new movie by appending its record to movies.txt.
     *
     * Validation:
     * - movieId must not already exist in the file.
     *
     * @param movie  A NowShowingMovie or UpcomingMovie object.
     * @return       true if successfully added, false if movieId already exists.
     */
    public boolean addMovie(Movie movie) {
        // Guard: reject duplicate movieId
        if (searchMovieById(movie.getMovieId()) != null) {
            System.err.println("[MovieService] ADD FAILED: movieId '"
                    + movie.getMovieId() + "' already exists.");
            return false;
        }

        FileHandler.appendLine(FileHandler.MOVIES_FILE, movie.toString());
        System.out.println("[MovieService] Added: " + movie.displayMovieDetails());
        return true;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Get all movies
    // ─────────────────────────────────────────────────────────────

    /**
     * Reads every record from movies.txt and returns them as a List<Movie>.
     * Each line is parsed into NowShowingMovie or UpcomingMovie
     * based on the status field.
     *
     * @return  List of Movie objects (may be empty if file has no records).
     */
    public List<Movie> getAllMovies() {
        List<String> lines = FileHandler.readAllLines(FileHandler.MOVIES_FILE);
        List<Movie> movies = new ArrayList<>();

        for (String line : lines) {
            Movie movie = parseLine(line);
            if (movie != null) {
                movies.add(movie);
            }
        }

        return movies;
    }

    /**
     * Returns only movies with status "Now Showing".
     *
     * @return  List of NowShowingMovie objects.
     */
    public List<Movie> getNowShowingMovies() {
        List<Movie> all = getAllMovies();
        List<Movie> nowShowing = new ArrayList<>();
        for (Movie m : all) {
            if ("Now Showing".equalsIgnoreCase(m.getStatus())) {
                nowShowing.add(m);
            }
        }
        return nowShowing;
    }

    /**
     * Returns only movies with status "Upcoming".
     *
     * @return  List of UpcomingMovie objects.
     */
    public List<Movie> getUpcomingMovies() {
        List<Movie> all = getAllMovies();
        List<Movie> upcoming = new ArrayList<>();
        for (Movie m : all) {
            if ("Upcoming".equalsIgnoreCase(m.getStatus())) {
                upcoming.add(m);
            }
        }
        return upcoming;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Search by movieId
    // ─────────────────────────────────────────────────────────────

    /**
     * Searches movies.txt for a record whose movieId (field 0) matches.
     *
     * @param movieId  The movieId to search for (e.g. "M001").
     * @return         The matching Movie object, or null if not found.
     */
    public Movie searchMovieById(String movieId) {
        List<String> lines = FileHandler.readAllLines(FileHandler.MOVIES_FILE);

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_MOVIE_ID
                    && parts[IDX_MOVIE_ID].trim().equalsIgnoreCase(movieId.trim())) {
                return parseLine(line);
            }
        }

        return null; // not found
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Search by title (partial, case-insensitive)
    // ─────────────────────────────────────────────────────────────

    /**
     * Searches movies.txt for records whose title (field 1) contains
     * the given keyword (case-insensitive partial match).
     *
     * @param title  The keyword to search for within movie titles.
     * @return       List of matching Movie objects (empty if none found).
     */
    public List<Movie> searchMovieByTitle(String title) {
        List<String> lines = FileHandler.readAllLines(FileHandler.MOVIES_FILE);
        List<Movie> results = new ArrayList<>();

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_TITLE
                    && parts[IDX_TITLE].trim().toLowerCase()
                       .contains(title.trim().toLowerCase())) {
                Movie movie = parseLine(line);
                if (movie != null) {
                    results.add(movie);
                }
            }
        }

        return results;
    }

    // ─────────────────────────────────────────────────────────────
    //  UPDATE — Update an existing movie record
    // ─────────────────────────────────────────────────────────────

    /**
     * Replaces the existing record for movie.getMovieId() with the
     * updated CSV produced by movie.toString().
     *
     * @param movie  The updated Movie object (movieId must already exist).
     * @return       true if the record was found and updated, false otherwise.
     */
    public boolean updateMovie(Movie movie) {
        boolean updated = FileHandler.updateLine(
                FileHandler.MOVIES_FILE,
                movie.getMovieId(),
                movie.toString()
        );

        if (updated) {
            System.out.println("[MovieService] Updated: " + movie.displayMovieDetails());
        }

        return updated;
    }

    // ─────────────────────────────────────────────────────────────
    //  DELETE — Remove a movie record
    // ─────────────────────────────────────────────────────────────

    /**
     * Permanently removes the record with the given movieId from movies.txt.
     *
     * @param movieId  The movieId of the record to remove (e.g. "M003").
     * @return         true if found and deleted, false otherwise.
     */
    public boolean deleteMovie(String movieId) {
        boolean deleted = FileHandler.deleteLine(FileHandler.MOVIES_FILE, movieId);

        if (deleted) {
            System.out.println("[MovieService] Deleted movie: " + movieId);
        }

        return deleted;
    }

    // ─────────────────────────────────────────────────────────────
    //  HELPER — Generate the next available movieId
    // ─────────────────────────────────────────────────────────────

    /**
     * Scans existing records to find the highest movieId number,
     * then returns the next ID in the sequence.
     *
     * Example: if "M004" is the highest, returns "M005".
     *
     * @return  A new unique movieId string (e.g. "M007").
     */
    public String generateMovieId() {
        List<String> lines = FileHandler.readAllLines(FileHandler.MOVIES_FILE);
        int maxNumber = 0;

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_MOVIE_ID) {
                String id = parts[IDX_MOVIE_ID].trim();
                if (id.startsWith("M")) {
                    try {
                        int num = Integer.parseInt(id.substring(1));
                        if (num > maxNumber) {
                            maxNumber = num;
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }
        }

        return String.format("M%03d", maxNumber + 1);
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE — Parse a CSV line into the correct Movie subclass
    // ─────────────────────────────────────────────────────────────

    /**
     * Reads the status field (index 6) to decide which subclass to build:
     *   "Now Showing" → NowShowingMovie
     *   "Upcoming"    → UpcomingMovie
     *
     * Returns null if the line is malformed.
     *
     * @param line  A CSV line from movies.txt.
     * @return      A NowShowingMovie or UpcomingMovie object, or null on error.
     */
    private Movie parseLine(String line) {
        if (line == null || line.isBlank()) return null;

        String[] parts = line.split(",", 8);
        if (parts.length < 7) return null;

        String status    = parts[IDX_STATUS].trim();
        String extraDate = parts.length > IDX_EXTRA_DATE
                ? parts[IDX_EXTRA_DATE].trim() : "";

        int duration = 0;
        try {
            duration = Integer.parseInt(parts[IDX_DURATION].trim());
        } catch (NumberFormatException ignored) {}

        if ("Now Showing".equalsIgnoreCase(status)) {
            NowShowingMovie m = new NowShowingMovie();
            m.setMovieId(parts[IDX_MOVIE_ID].trim());
            m.setTitle(parts[IDX_TITLE].trim());
            m.setGenre(parts[IDX_GENRE].trim());
            m.setLanguage(parts[IDX_LANGUAGE].trim());
            m.setDuration(duration);
            m.setDescription(parts[IDX_DESCRIPTION].trim());
            m.setStatus(status);
            m.setShowStartDate(extraDate);
            return m;

        } else {
            UpcomingMovie m = new UpcomingMovie();
            m.setMovieId(parts[IDX_MOVIE_ID].trim());
            m.setTitle(parts[IDX_TITLE].trim());
            m.setGenre(parts[IDX_GENRE].trim());
            m.setLanguage(parts[IDX_LANGUAGE].trim());
            m.setDuration(duration);
            m.setDescription(parts[IDX_DESCRIPTION].trim());
            m.setStatus("Upcoming");
            m.setReleaseDate(extraDate);
            return m;
        }
    }
}

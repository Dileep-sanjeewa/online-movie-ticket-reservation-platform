package com.moviebooking.model;

/**
 * UpcomingMovie — Extends Movie. Represents a movie not yet released.
 *
 * OOP Concepts Applied:
 * - INHERITANCE : Inherits all fields and methods from Movie.
 * - ENCAPSULATION : Extra field (releaseDate) is private.
 * - POLYMORPHISM : Overrides displayMovieDetails() from Movie.
 *
 * File format (CSV):
 * movieId,title,genre,language,duration,description,status,releaseDate
 */
public class UpcomingMovie extends Movie {

    // Extra field specific to UpcomingMovie
    private String releaseDate; // e.g. "2026-07-10"

    // ── Default Constructor ───────────────────────────────────────
    public UpcomingMovie() {
        super();
    }

    // ── Parameterized Constructor (without releaseDate) ───────────
    public UpcomingMovie(String movieId, String title, String genre, String language,
            int duration, String description) {
        super(movieId, title, genre, language, duration, description, "Upcoming");
        this.releaseDate = "";
    }

    // ── Parameterized Constructor (full) ──────────────────────────
    public UpcomingMovie(String movieId, String title, String genre, String language,
            int duration, String description, String releaseDate) {
        super(movieId, title, genre, language, duration, description, "Upcoming");
        this.releaseDate = releaseDate;
    }

    // ── Polymorphism: overrides abstract method from Movie ────────
    @Override
    public String displayMovieDetails() {
        return "[UPCOMING] " + getTitle()
                + " | Genre: " + getGenre()
                + " | Language: " + getLanguage()
                + " | Duration: " + getDuration() + " min"
                + " | Release Date: " + releaseDate;
    }

    // ── toString() — CSV for file writing ─────────────────────────
    @Override
    public String toString() {
        return super.toString() + "," + releaseDate;
    }

    // ── fromString() — Rebuild UpcomingMovie from a CSV line ──────
    /**
     * Parses a CSV line from movies.txt and returns an UpcomingMovie object.
     * Expected format:
     * movieId,title,genre,language,duration,description,status,releaseDate
     */
    public static UpcomingMovie fromString(String csvLine) {
        String[] parts = csvLine.trim().split(",", 8);
        if (parts.length < 7)
            return null;

        UpcomingMovie m = new UpcomingMovie();
        m.setMovieId(parts[0]);
        m.setTitle(parts[1]);
        m.setGenre(parts[2]);
        m.setLanguage(parts[3]);
        try {
            m.setDuration(Integer.parseInt(parts[4].trim()));
        } catch (NumberFormatException e) {
            m.setDuration(0);
        }
        m.setDescription(parts[5]);
        m.setStatus(parts[6]);
        m.setReleaseDate(parts.length > 7 ? parts[7] : "");
        return m;
    }

    // ── Getter / Setter ───────────────────────────────────────────
    public String getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(String releaseDate) {
        this.releaseDate = releaseDate;
    }
}

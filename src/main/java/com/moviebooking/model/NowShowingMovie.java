package com.moviebooking.model;

/**
 * NowShowingMovie — Extends Movie. Represents a currently screening movie.
 *
 * OOP Concepts Applied:
 * - INHERITANCE : Inherits all fields and methods from Movie.
 * - ENCAPSULATION : Extra field (showStartDate) is private.
 * - POLYMORPHISM : Overrides displayMovieDetails() from Movie.
 *
 * File format (CSV):
 * movieId,title,genre,language,duration,description,status,showStartDate
 */
public class NowShowingMovie extends Movie {

    // Extra field specific to NowShowingMovie
    private String showStartDate; // e.g. "2026-05-01"

    // ── Default Constructor ───────────────────────────────────────
    public NowShowingMovie() {
        super();
    }

    // ── Parameterized Constructor (without showStartDate) ─────────
    public NowShowingMovie(String movieId, String title, String genre, String language,
            int duration, String description) {
        super(movieId, title, genre, language, duration, description, "Now Showing");
        this.showStartDate = "";
    }

    // ── Parameterized Constructor (full) ──────────────────────────
    public NowShowingMovie(String movieId, String title, String genre, String language,
            int duration, String description, String showStartDate) {
        super(movieId, title, genre, language, duration, description, "Now Showing");
        this.showStartDate = showStartDate;
    }

    // ── Polymorphism: overrides abstract method from Movie ────────
    @Override
    public String displayMovieDetails() {
        return "[NOW SHOWING] " + getTitle()
                + " | Genre: " + getGenre()
                + " | Language: " + getLanguage()
                + " | Duration: " + getDuration() + " min"
                + " | Showing since: " + showStartDate;
    }

    // ── toString() — CSV for file writing ─────────────────────────
    @Override
    public String toString() {
        return super.toString() + "," + showStartDate;
    }

    // ── fromString() — Rebuild NowShowingMovie from a CSV line ────
    /**
     * Parses a CSV line from movies.txt and returns a NowShowingMovie object.
     * Expected format:
     * movieId,title,genre,language,duration,description,status,showStartDate
     */
    public static NowShowingMovie fromString(String csvLine) {
        String[] parts = csvLine.trim().split(",", 8);
        if (parts.length < 7)
            return null;

        NowShowingMovie m = new NowShowingMovie();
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
        m.setShowStartDate(parts.length > 7 ? parts[7] : "");
        return m;
    }

    // ── Getter / Setter ───────────────────────────────────────────
    public String getShowStartDate() {
        return showStartDate;
    }

    public void setShowStartDate(String showStartDate) {
        this.showStartDate = showStartDate;
    }
}

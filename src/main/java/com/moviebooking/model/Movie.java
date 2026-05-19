package com.moviebooking.model;

/**
 * Movie — Abstract base class for all movie types.
 *
 * OOP Concepts Applied:
 * - ENCAPSULATION : All fields are private; accessed via public
 * getters/setters.
 * - ABSTRACTION : Abstract class cannot be instantiated directly.
 * - INHERITANCE : NowShowingMovie and UpcomingMovie extend this class.
 *
 * File format (CSV):
 * movieId,title,genre,language,duration,description,status
 */
public abstract class Movie {

    // ── Private fields (Encapsulation) ────────────────────────────
    private String movieId;
    private String title;
    private String genre;
    private String language;
    private int duration; // in minutes
    private String description;
    private String status; // "Now Showing" or "Upcoming"

    // ── Default Constructor ───────────────────────────────────────
    public Movie() {
    }

    // ── Parameterized Constructor ─────────────────────────────────
    public Movie(String movieId, String title, String genre, String language,
            int duration, String description, String status) {
        this.movieId = movieId;
        this.title = title;
        this.genre = genre;
        this.language = language;
        this.duration = duration;
        this.description = description;
        this.status = status;
    }

    // ── Abstract Methods (Polymorphism) ───────────────────────────
    /**
     * Each subclass provides its own display format.
     */
    public abstract String displayMovieDetails();

    // ── toString() — Converts object to CSV string for file writing ──
    @Override
    public String toString() {
        return movieId + "," + title + "," + genre + "," + language + ","
                + duration + "," + description + "," + status;
    }

    // ── parseFields() — Parses a CSV line back into field values ──
    /**
     * Returns the raw fields split from a CSV line.
     * Index: 0=movieId, 1=title, 2=genre, 3=language,
     * 4=duration, 5=description, 6=status
     */
    public static String[] parseFields(String csvLine) {
        return csvLine.trim().split(",", 7);
    }

    // ── Getters ───────────────────────────────────────────────────
    public String getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public String getLanguage() {
        return language;
    }

    public int getDuration() {
        return duration;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    // ── Setters ───────────────────────────────────────────────────
    public void setMovieId(String movieId) {
        this.movieId = movieId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

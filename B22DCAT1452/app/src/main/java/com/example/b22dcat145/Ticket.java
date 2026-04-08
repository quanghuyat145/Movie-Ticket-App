package com.example.b22dcat145;

public class Ticket {
    private String id;
    private String userId;
    private String movieId;
    private String movieTitle;
    private String showtime;
    private int quantity;

    public Ticket() {}

    public Ticket(String id, String userId, String movieId, String movieTitle, String showtime, int quantity) {
        this.id = id;
        this.userId = userId;
        this.movieId = movieId;
        this.movieTitle = movieTitle;
        this.showtime = showtime;
        this.quantity = quantity;
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getMovieId() { return movieId; }
    public String getMovieTitle() { return movieTitle; }
    public String getShowtime() { return showtime; }
    public int getQuantity() { return quantity; }
}
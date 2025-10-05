package sn.niit.book_store.models;

public class CreateBookRequest {
    private String title;
    private String author;
    private String isbn;
    private int year;
    private String genre;
    private String description;
    private String imageUrl;

    public CreateBookRequest(String title, String author, String isbn, int year,
                             String genre, String description, String imageUrl) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.year = year;
        this.genre = genre;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public int getYear() { return year; }
    public String getGenre() { return genre; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
}

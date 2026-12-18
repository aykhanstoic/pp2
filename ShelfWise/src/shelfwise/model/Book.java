package shelfwise.model;

import java.math.BigDecimal;

public class Book {

    private final String isbn;
    private final String title;
    private final String author;
    private final Genre genre;
    private final BigDecimal price;

    public Book(String isbn, String title, String author, Genre genre, BigDecimal price) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.price = price;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public Genre getGenre() {
        return genre;
    }

    public BigDecimal getPrice() {
        return price;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Book otherBook = (Book) other;
        return isbn.equals(otherBook.isbn);
    }

    @Override
    public int hashCode() {
        return isbn.hashCode();
    }

    @Override
    public String toString() {
        return title + " by " + author;
    }
}

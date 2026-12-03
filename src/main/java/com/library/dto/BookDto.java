package com.library.dto;

import com.library.model.Book;

import java.util.List;

/** Sach kem ten danh muc / NXB / tac gia de hien thi (khong them bang moi). */
public class BookDto {
    private Book book;
    private String categoryName;
    private String publisherName;
    private List<String> authorNames;
    private int availableCopies;

    public BookDto() {
    }

    public BookDto(Book book, String categoryName, String publisherName, List<String> authorNames, int availableCopies) {
        this.book = book;
        this.categoryName = categoryName;
        this.publisherName = publisherName;
        this.authorNames = authorNames;
        this.availableCopies = availableCopies;
    }

    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getPublisherName() { return publisherName; }
    public void setPublisherName(String publisherName) { this.publisherName = publisherName; }
    public List<String> getAuthorNames() { return authorNames; }
    public void setAuthorNames(List<String> authorNames) { this.authorNames = authorNames; }
    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    /** Ten tac gia noi bang ", " (tien cho JSP). */
    public String getAuthorNamesJoined() {
        return authorNames == null ? "" : String.join(", ", authorNames);
    }
}

package net.skillspire.library.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

@Entity
public class Publisher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String publisherName;

    private LocalDate contractDate;

    // FetchType.LAZY: Signals that the book isn't immediately needed, though as the
    // non-owning @OneToOne side (without the FK), Hibernate must still check the book table
    // to know if a matching row exists or is null.
    @OneToOne(mappedBy = "publisher", fetch = FetchType.LAZY)
    private Book book;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPublisherName() { return publisherName; }
    public void setPublisherName(String publisherName) { this.publisherName = publisherName; }

    public LocalDate getContractDate() { return contractDate; }
    public void setContractDate(LocalDate contractDate) { this.contractDate = contractDate; }

    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }

}

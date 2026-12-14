package net.skillspire.library.runner;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import net.skillspire.library.entity.Author;
import net.skillspire.library.entity.Book;
import net.skillspire.library.entity.Genre;
import net.skillspire.library.entity.Publisher;
import net.skillspire.library.repository.AuthorRepository;
import net.skillspire.library.repository.BookRepository;
import net.skillspire.library.repository.GenreRepository;

@Component
public class LibraryRunner implements CommandLineRunner {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final GenreRepository genreRepository;

    public LibraryRunner(AuthorRepository authorRepository,
                         BookRepository bookRepository,
                         GenreRepository genreRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
        this.genreRepository = genreRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Genres first: Book does not cascade to Genre, so they must exist before books use them
        Genre fantasy = saveGenre("Fantasy");
        Genre adventure = saveGenre("Adventure");
        Genre mystery = saveGenre("Mystery");

        // Author 1 (saved first: Book.author has no cascade)
        Author author1 = new Author();
        author1.setName("Author One");
        authorRepository.save(author1);

        addBook(author1, "Book A", "Penguin", LocalDate.of(2020, 1, 15), fantasy, adventure);
        addBook(author1, "Book B", "Penguin", LocalDate.of(2021, 3, 10), fantasy);

        // Author 2, with 2 books and genres overlapping with Author 1 (adventure & fantasy)
        Author author2 = new Author();
        author2.setName("Author Two");
        authorRepository.save(author2);

        addBook(author2, "Book C", "HarperCollins", LocalDate.of(2022, 6, 20), mystery, adventure);
        addBook(author2, "Book D", "Simon & Schuster", LocalDate.of(2023, 9, 5), fantasy, mystery);

        // Print each author's books, each book's publisher, and each book's genres
        System.out.println("\n=== LIBRARY CATALOG ===");
        for (Author author : authorRepository.findAll()) {
            System.out.println("Author: " + author.getName());

            for (Book book : author.getBooks()) {
                String genreNames = book.getGenres().stream()
                        .map(Genre::getName)
                        .collect(Collectors.joining(", "));

                System.out.println("  - Book: " + book.getTitle()
                        + " | Publisher: " + book.getPublisher().getPublisherName()
                        + " (Contract: " + book.getPublisher().getContractDate() + ")"
                        + " | Genres: [" + genreNames + "]");
            }
            System.out.println();
        }
    }

    private Genre saveGenre(String name) {
        Genre genre = new Genre();
        genre.setName(name);
        return genreRepository.save(genre);
    }

    private void addBook(Author author, String title, String publisherName,
                         LocalDate contractDate, Genre... genres) {
        Publisher publisher = new Publisher();
        publisher.setPublisherName(publisherName);
        publisher.setContractDate(contractDate);

        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);       // sets the foreign key (the owning side)
        book.setPublisher(publisher); // cascade ALL saves the publisher too
        book.getGenres().addAll(Arrays.asList(genres));
        bookRepository.save(book);

        author.getBooks().add(book);  // keep the in-memory list in sync for printing
    }
}

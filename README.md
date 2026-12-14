# Library System: Modelling Database Relationships with JPA

Spring Boot project with Spring Data JPA and an H2 in-memory database. It has four entities (`Author`, `Book`, `Publisher`, `Genre`) that show the three relationship types.

## Schema diagram (text)

```
 Author 1 ────────< * Book          (one-to-many)
                      │
                      │ 1 ──── 1    (one-to-one)
                      │
                   Publisher

 Book * >────────< * Genre          (many-to-many, through book_genre)
```

Tables:

```
author      (id, name)
publisher   (id, publisher_name, contract_date)
genre       (id, name)
book        (id, title, author_id -> author.id, publisher_id -> publisher.id)
book_genre  (book_id -> book.id, genre_id -> genre.id)
```

## Why each relationship type

**Author and Book: one-to-many.** One author can write many books, but each book in this system has one author. The foreign key (`author_id`) is in the `book` table, because a single cell cannot hold a list of book ids. `Book` owns the relationship with `@ManyToOne` and `@JoinColumn(name = "author_id")`. `Author` has `@OneToMany(mappedBy = "author")`.

**Book and Publisher: one-to-one.** Each book has exactly one publisher record (publisher name and contract date), so the record is a detail that belongs to that book. The `book` table holds the `publisher_id` column, using `@OneToOne` and `@JoinColumn(name = "publisher_id")`. `Publisher` has `@OneToOne(mappedBy = "publisher")`. `Book` uses `cascade = ALL`, so saving a book also saves its publisher.

**Book and Genre: many-to-many.** A book can have several genres, and a genre applies to many books. Neither table can hold a list in one cell, so the database uses a third table, `book_genre`, with one row for each book and genre pair. `Book` owns it with `@ManyToMany` and `@JoinTable(name = "book_genre", joinColumns = book_id, inverseJoinColumns = genre_id)`. `Genre` has `@ManyToMany(mappedBy = "genres")`.

## mappedBy

Each relationship has one owning side, which controls the foreign key or join table, and one non-owning side with `mappedBy`. Without `mappedBy` JPA would create a second foreign key or a second join table for the same relationship.

## Fetch types

All relationships use `LAZY`. `LAZY` means related data is loaded only when the code asks for it (by calling the getter). If an author has 10,000 books, `EAGER` would load all of them even when I only want the author's name. For `@ManyToOne` and `@OneToOne`, JPA's default is `EAGER`, so I set `LAZY` explicitly. On `Publisher.book`, which is the non-owning side of the one-to-one, Hibernate still has to check the book table to know whether a matching row exists, so `LAZY` is only a hint there. The reasons are written as comments above each field in the entity classes.

## Runner

`LibraryRunner` runs at startup and is marked `@Transactional`, so the session stays open and the lazy collections can be read (without it, `LazyInitializationException`). It saves the genres first, because `Book` does not cascade to `Genre`. It saves each author before their books, because `Book.author` does not cascade either. It creates two authors with two books each, a publisher for each book, and overlapping genres, then prints each author's books, each book's publisher and each book's genres. After adding a book to an author with `book.setAuthor(author)`, it also adds the book to `author.getBooks()` so that the in-memory list matches the database.

To avoid infinite recursion, the runner prints titles and names only, never whole `Author` or `Book` objects, and the entities have no `toString()` that prints related entities.


Output:

```
=== LIBRARY CATALOG ===
Author: Author One
  - Book: Book A | Publisher: Penguin (Contract: 2020-01-15) | Genres: [Adventure, Fantasy]
  - Book: Book B | Publisher: Penguin (Contract: 2021-03-10) | Genres: [Fantasy]

Author: Author Two
  - Book: Book C | Publisher: HarperCollins (Contract: 2022-06-20) | Genres: [Mystery, Adventure]
  - Book: Book D | Publisher: Simon & Schuster (Contract: 2023-09-05) | Genres: [Mystery, Fantasy]
```

The genres overlap across the two authors. Fantasy is on Books A, B and D. Adventure is on Books A and C. Mystery is on Books C and D. In `book_genre` the same genre id appears in several rows, with book ids that belong to different authors.

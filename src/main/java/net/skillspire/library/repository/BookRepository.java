package net.skillspire.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import net.skillspire.library.entity.Book;

public interface BookRepository extends JpaRepository<Book, Long> {
}

package net.skillspire.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import net.skillspire.library.entity.Author;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}

package net.skillspire.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import net.skillspire.library.entity.Genre;

public interface GenreRepository extends JpaRepository<Genre, Long> {
}

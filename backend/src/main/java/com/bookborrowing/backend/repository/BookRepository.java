package com.bookborrowing.backend.repository;

import com.bookborrowing.backend.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
}

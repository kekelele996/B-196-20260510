package com.bookborrowing.backend.repository;

import com.bookborrowing.backend.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {
    @Modifying
    @Query("UPDATE Book b SET b.stock = b.stock - 1 WHERE b.id = :bookId AND b.stock > 0")
    int decrementStock(@Param("bookId") Long bookId);

    @Modifying
    @Query("UPDATE Book b SET b.stock = b.stock + 1 WHERE b.id = :bookId")
    int incrementStock(@Param("bookId") Long bookId);
}

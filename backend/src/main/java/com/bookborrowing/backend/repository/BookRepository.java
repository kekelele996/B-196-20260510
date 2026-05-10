package com.bookborrowing.backend.repository;

import com.bookborrowing.backend.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface BookRepository extends JpaRepository<Book, Long> {
    
    @Modifying
    @Transactional
    @Query("UPDATE Book b SET b.stock = b.stock - 1 WHERE b.id = :bookId AND b.stock > 0")
    int decreaseStock(@Param("bookId") Long bookId);
    
    @Modifying
    @Transactional
    @Query("UPDATE Book b SET b.stock = b.stock + 1 WHERE b.id = :bookId")
    int increaseStock(@Param("bookId") Long bookId);
}

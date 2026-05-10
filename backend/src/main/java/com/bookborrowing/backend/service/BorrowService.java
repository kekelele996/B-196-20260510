package com.bookborrowing.backend.service;

import com.bookborrowing.backend.model.*;
import com.bookborrowing.backend.repository.BookRepository;
import com.bookborrowing.backend.repository.BorrowRepository;
import com.bookborrowing.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BorrowService {
    @Autowired
    private BorrowRepository borrowRepository;
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private UserRepository userRepository;

    @Transactional
    public BorrowRecord borrowBook(Long userId, Long bookId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        Book book = bookRepository.findById(bookId).orElseThrow(() -> new RuntimeException("图书不存在"));

        if (book.getStock() <= 0) {
            throw new RuntimeException("库存不足");
        }

        if (borrowRepository.findByUserIdAndBookIdAndStatus(userId, bookId, BorrowStatus.BORROWED).isPresent()) {
            throw new RuntimeException("您已借阅该书且未归还");
        }

        int updatedRows = bookRepository.decreaseStock(bookId);
        if (updatedRows == 0) {
            throw new RuntimeException("库存不足");
        }

        book = bookRepository.findById(bookId).orElseThrow(() -> new RuntimeException("图书不存在"));

        BorrowRecord record = new BorrowRecord();
        record.setUser(user);
        record.setBook(book);
        record.setBorrowDate(LocalDateTime.now());
        record.setStatus(BorrowStatus.BORROWED);
        
        return borrowRepository.save(record);
    }

    @Transactional
    public BorrowRecord returnBook(Long userId, Long borrowId) {
        BorrowRecord record = borrowRepository.findById(borrowId).orElseThrow(() -> new RuntimeException("借阅记录不存在"));
        
        if (!record.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        
        if (record.getStatus() == BorrowStatus.RETURNED) {
            throw new RuntimeException("该书已归还");
        }

        record.setReturnDate(LocalDateTime.now());
        record.setStatus(BorrowStatus.RETURNED);
        
        bookRepository.increaseStock(record.getBook().getId());
        
        return borrowRepository.save(record);
    }

    public List<BorrowRecord> getMyBorrows(Long userId) {
        return borrowRepository.findByUserId(userId);
    }
}

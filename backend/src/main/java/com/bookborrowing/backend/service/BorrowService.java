package com.bookborrowing.backend.service;

import com.bookborrowing.backend.common.BusinessException;
import com.bookborrowing.backend.model.*;
import com.bookborrowing.backend.repository.BookRepository;
import com.bookborrowing.backend.repository.BorrowRepository;
import com.bookborrowing.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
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
        User user = userRepository.findById(userId).orElseThrow(() -> new BusinessException(404, "用户不存在"));
        if (!bookRepository.existsById(bookId)) {
            throw new BusinessException(404, "图书不存在");
        }

        if (borrowRepository.findByUserIdAndBookIdAndStatus(userId, bookId, BorrowStatus.BORROWED).isPresent()) {
            throw new BusinessException(400, "您已借阅该书且未归还");
        }

        int affected = bookRepository.decrementStock(bookId);
        if (affected == 0) {
            throw new BusinessException(409, "库存不足，借阅失败");
        }

        Book book = bookRepository.findById(bookId).orElseThrow(() -> new BusinessException(404, "图书不存在"));

        BorrowRecord record = new BorrowRecord();
        record.setUser(user);
        record.setBook(book);
        record.setBorrowDate(LocalDateTime.now());
        record.setStatus(BorrowStatus.BORROWED);

        return borrowRepository.save(record);
    }

    @Transactional
    public BorrowRecord returnBook(Long userId, Long borrowId) {
        BorrowRecord record = borrowRepository.findById(borrowId).orElseThrow(() -> new BusinessException(404, "借阅记录不存在"));

        if (!record.getUser().getId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }

        if (record.getStatus() == BorrowStatus.RETURNED) {
            throw new BusinessException(400, "该书已归还");
        }

        record.setReturnDate(LocalDateTime.now());
        record.setStatus(BorrowStatus.RETURNED);

        bookRepository.incrementStock(record.getBook().getId());

        return borrowRepository.save(record);
    }

    public List<BorrowRecord> getMyBorrows(Long userId) {
        return borrowRepository.findByUserId(userId);
    }
}

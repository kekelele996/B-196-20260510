package com.bookborrowing.backend.controller;

import com.bookborrowing.backend.common.Result;
import com.bookborrowing.backend.model.BorrowRecord;
import com.bookborrowing.backend.model.User;
import com.bookborrowing.backend.service.BorrowService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrow")
public class BorrowController {
    @Autowired
    private BorrowService borrowService;

    private User getSessionUser(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            throw new RuntimeException("未登录");
        }
        return user;
    }

    @PostMapping("/{bookId}")
    public Result<BorrowRecord> borrowBook(@PathVariable Long bookId, HttpSession session) {
        User user = getSessionUser(session);
        return Result.success(borrowService.borrowBook(user.getId(), bookId));
    }

    @PostMapping("/return/{borrowId}")
    public Result<BorrowRecord> returnBook(@PathVariable Long borrowId, HttpSession session) {
        User user = getSessionUser(session);
        return Result.success(borrowService.returnBook(user.getId(), borrowId));
    }

    @GetMapping("/my")
    public Result<List<BorrowRecord>> getMyBorrows(HttpSession session) {
        User user = getSessionUser(session);
        return Result.success(borrowService.getMyBorrows(user.getId()));
    }
}

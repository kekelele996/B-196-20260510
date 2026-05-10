package com.bookborrowing.backend.controller;

import com.bookborrowing.backend.common.Result;
import com.bookborrowing.backend.model.Book;
import com.bookborrowing.backend.model.Role;
import com.bookborrowing.backend.model.User;
import com.bookborrowing.backend.service.BookService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {
    @Autowired
    private BookService bookService;

    private void checkAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != Role.ADMIN) {
            throw new RuntimeException("无权访问");
        }
    }

    @GetMapping
    public Result<List<Book>> getAllBooks() {
        return Result.success(bookService.getAllBooks());
    }

    @GetMapping("/{id}")
    public Result<Book> getBook(@PathVariable Long id) {
        return Result.success(bookService.getBook(id));
    }

    @PostMapping
    public Result<Book> addBook(@RequestBody Book book, HttpSession session) {
        checkAdmin(session);
        return Result.success(bookService.addBook(book));
    }

    @PutMapping("/{id}")
    public Result<Book> updateBook(@PathVariable Long id, @RequestBody Book book, HttpSession session) {
        checkAdmin(session);
        return Result.success(bookService.updateBook(id, book));
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteBook(@PathVariable Long id, HttpSession session) {
        checkAdmin(session);
        bookService.deleteBook(id);
        return Result.success("删除成功");
    }
}

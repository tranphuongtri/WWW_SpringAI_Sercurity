package com.example.bookstore.controller;

import com.example.bookstore.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import com.example.bookstore.entity.Book;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final BookService bookService;

    @GetMapping("/")
    public String home() {
        return "redirect:/books";
    }

    // Danh sách sách có phân trang
    @GetMapping("/books")
    public String bookList(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "8") int size,
                           Model model) {
        Page<Book> bookPage = bookService.getBooks(page, size);
        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());
        return "books/list";
    }

    // Tìm kiếm sách
    @GetMapping("/books/search")
    public String search(@RequestParam String keyword, Model model) {
        List<Book> results = bookService.searchByTitle(keyword);
        model.addAttribute("books", results);
        model.addAttribute("keyword", keyword);
        return "books/list";
    }
}
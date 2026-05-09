package com.example.bookstore.controller;

import com.example.bookstore.entity.Book;
import com.example.bookstore.service.AiService;
import com.example.bookstore.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;
    private final BookService bookService;

    @GetMapping("/suggest")
    public String suggestPage() {
        return "ai/suggest";
    }

    @PostMapping("/suggest")
    public String suggest(@RequestParam String query, Model model) {
        try {
            Page<Book> page = bookService.getBooks(0, 100);
            List<Book> books = page.getContent();
            String suggestion = aiService.suggestBooks(books, query);
            model.addAttribute("suggestion", suggestion);
        } catch (Exception e) {
            // Hiện lỗi cụ thể ra màn hình thay vì trang trắng
            model.addAttribute("suggestion",
                    "⚠️ Lỗi: " + e.getMessage());
        }
        model.addAttribute("query", query);
        return "ai/suggest";
    }
}
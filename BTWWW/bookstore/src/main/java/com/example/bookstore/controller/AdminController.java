package com.example.bookstore.controller;

import com.example.bookstore.entity.Book;
import com.example.bookstore.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final BookService bookService;

    // Dashboard Admin
    @GetMapping
    public String dashboard(Model model) {
        long totalBooks = bookService.getBooks(0, Integer.MAX_VALUE).getTotalElements();
        model.addAttribute("totalBooks", totalBooks);
        return "admin/dashboard";
    }

    // Danh sách sách (Admin)
    @GetMapping("/books")
    public String bookList(@RequestParam(defaultValue = "0") int page, Model model) {
        var bookPage = bookService.getBooks(page, 10);
        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());
        return "admin/books";
    }

    // Form thêm sách mới
    @GetMapping("/books/new")
    public String newBookForm(Model model) {
        model.addAttribute("book", new Book());
        return "admin/book-form";
    }

    // Form sửa sách
    @GetMapping("/books/edit/{id}")
    public String editBookForm(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.getById(id));
        return "admin/book-form";
    }

    // Lưu sách (thêm mới hoặc cập nhật)
    @PostMapping("/books/save")
    public String saveBook(@ModelAttribute Book book,
                           @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                           RedirectAttributes redirectAttrs) {
        try {
            bookService.save(book, imageFile);
            redirectAttrs.addFlashAttribute("success",
                    book.getId() == null ? "Thêm sách thành công!" : "Cập nhật sách thành công!");
        } catch (IOException e) {
            redirectAttrs.addFlashAttribute("error", "Lỗi upload ảnh: " + e.getMessage());
        }
        return "redirect:/admin/books";
    }

    // Xóa sách
    @PostMapping("/books/delete/{id}")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        bookService.delete(id);
        redirectAttrs.addFlashAttribute("success", "Đã xóa sách!");
        return "redirect:/admin/books";
    }
}
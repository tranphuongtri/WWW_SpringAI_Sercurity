package com.example.bookstore.service;

import com.example.bookstore.entity.Book;
import com.example.bookstore.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/";

    // Lấy tất cả sách với phân trang
    public Page<Book> getBooks(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return bookRepository.findAll(pageable);
    }

    // Tìm kiếm theo tên
    public List<Book> searchByTitle(String keyword) {
        return bookRepository.findByTitleContainingIgnoreCase(keyword);
    }

    // Lấy sách theo ID
    public Book getById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách ID: " + id));
    }

    // Thêm hoặc sửa sách (Admin)
    public Book save(Book book, MultipartFile imageFile) throws IOException {
        if (imageFile != null && !imageFile.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
            Path uploadPath = Paths.get(UPLOAD_DIR);

            // Tạo thư mục nếu chưa có
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Files.copy(imageFile.getInputStream(),
                    uploadPath.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING);

            book.setCoverImage("/uploads/" + fileName);
        }
        return bookRepository.save(book);
    }

    // Xóa sách (Admin)
    public void delete(Long id) {
        bookRepository.deleteById(id);
    }

    // Kiểm tra còn đủ hàng không
    public boolean isAvailable(Long bookId, int requestedQty) {
        Book book = getById(bookId);
        return book.getQuantity() >= requestedQty;
    }
}
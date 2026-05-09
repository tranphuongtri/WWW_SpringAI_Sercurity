package com.example.bookstore.repository;

import com.example.bookstore.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    // Tìm kiếm sách theo tên (không phân biệt hoa thường)
    List<Book> findByTitleContainingIgnoreCase(String title);

    // Tìm kiếm kết hợp với phân trang
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    // Lấy tất cả sách với phân trang
    Page<Book> findAll(Pageable pageable);
}
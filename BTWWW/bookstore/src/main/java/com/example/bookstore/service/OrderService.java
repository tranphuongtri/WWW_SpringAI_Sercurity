package com.example.bookstore.service;

import com.example.bookstore.dto.CartItemDTO;
import com.example.bookstore.entity.*;
import com.example.bookstore.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final UserService userService;

    // =========================================================
    // Tạo đơn hàng từ giỏ hàng
    // @Transactional đảm bảo toàn bộ thao tác DB được rollback
    // nếu có lỗi xảy ra giữa chừng
    // =========================================================
    @Transactional
    public Order placeOrder(String username, Map<Long, Integer> cart) {
        User user = userService.findByUsername(username);

        // Tính tổng tiền và tạo order items
        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        Order order = Order.builder()
                .user(user)
                .status("PENDING")
                .items(items)
                .build();

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Long bookId = entry.getKey();
            Integer qty = entry.getValue();

            Book book = bookRepository.findById(bookId)
                    .orElseThrow(() -> new RuntimeException("Sách không tồn tại"));

            if (book.getQuantity() < qty) {
                throw new RuntimeException("Sách '" + book.getTitle() + "' không đủ số lượng!");
            }

            // Giảm số lượng tồn kho
            book.setQuantity(book.getQuantity() - qty);
            bookRepository.save(book);

            // Tạo order item
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .book(book)
                    .quantity(qty)
                    .price(book.getPrice()) // Lưu giá tại thời điểm mua
                    .build();
            items.add(item);

            total = total.add(book.getPrice().multiply(BigDecimal.valueOf(qty)));
        }

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    // Lịch sử đơn hàng
    public List<Order> getOrderHistory(String username) {
        User user = userService.findByUsername(username);
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }
}
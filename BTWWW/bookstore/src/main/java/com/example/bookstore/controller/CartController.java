package com.example.bookstore.controller;

import com.example.bookstore.dto.CartItemDTO;
import com.example.bookstore.entity.Book;
import com.example.bookstore.service.BookService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final BookService bookService;

    // Lấy giỏ hàng từ Session (Map<bookId, quantity>)
    @SuppressWarnings("unchecked")
    private Map<Long, Integer> getCart(HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    // Thêm sách vào giỏ
    @PostMapping("/add/{bookId}")
    public String addToCart(@PathVariable Long bookId,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session,
                            RedirectAttributes redirectAttrs) {
        Map<Long, Integer> cart = getCart(session);
        cart.merge(bookId, quantity, Integer::sum);
        session.setAttribute("cart", cart);
        redirectAttrs.addFlashAttribute("success", "Đã thêm vào giỏ hàng!");
        return "redirect:/books";
    }

    // Xem giỏ hàng
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        Map<Long, Integer> cart = getCart(session);
        List<CartItemDTO> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Book book = bookService.getById(entry.getKey());
            CartItemDTO item = new CartItemDTO(
                    book.getId(), book.getTitle(), book.getAuthor(),
                    book.getPrice(), entry.getValue(), book.getCoverImage()
            );
            items.add(item);
            total = total.add(item.getSubtotal());
        }

        model.addAttribute("cartItems", items);
        model.addAttribute("total", total);
        return "cart/cart";
    }

    // Xóa 1 sản phẩm khỏi giỏ
    @PostMapping("/remove/{bookId}")
    public String removeFromCart(@PathVariable Long bookId, HttpSession session) {
        Map<Long, Integer> cart = getCart(session);
        cart.remove(bookId);
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    // Xóa toàn bộ giỏ
    @PostMapping("/clear")
    public String clearCart(HttpSession session) {
        session.removeAttribute("cart");
        return "redirect:/cart";
    }
}
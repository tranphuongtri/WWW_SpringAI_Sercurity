package com.example.bookstore.controller;

import com.example.bookstore.entity.Order;
import com.example.bookstore.service.OrderService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // Trang xác nhận đặt hàng
    @GetMapping("/checkout")
    public String checkoutPage() {
        return "order/checkout";
    }

    // Xử lý đặt hàng
    @PostMapping("/place")
    @SuppressWarnings("unchecked")
    public String placeOrder(@AuthenticationPrincipal UserDetails userDetails,
                             HttpSession session,
                             RedirectAttributes redirectAttrs) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            redirectAttrs.addFlashAttribute("error", "Giỏ hàng trống!");
            return "redirect:/cart";
        }

        try {
            orderService.placeOrder(userDetails.getUsername(), cart);
            session.removeAttribute("cart"); // Xóa giỏ sau khi đặt hàng
            redirectAttrs.addFlashAttribute("success", "Đặt hàng thành công! 🎉");
            return "redirect:/order/history";
        } catch (RuntimeException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }

    // Lịch sử đơn hàng
    @GetMapping("/history")
    public String orderHistory(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        List<Order> orders = orderService.getOrderHistory(userDetails.getUsername());
        model.addAttribute("orders", orders);
        return "order/history";
    }
}
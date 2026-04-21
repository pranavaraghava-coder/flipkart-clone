package com.example.miniflipkart.controller;

import com.example.miniflipkart.entity.OrderEntity;
import com.example.miniflipkart.entity.CartItemEntity;
import com.example.miniflipkart.repository.OrderRepository;
import com.example.miniflipkart.repository.CartItemRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepo;
    private final CartItemRepository cartRepo;

    public OrderController(OrderRepository orderRepo,
                           CartItemRepository cartRepo) {
        this.orderRepo = orderRepo;
        this.cartRepo = cartRepo;
    }

    // ✅ PLACE ORDER
    @PostMapping("/place")
    public ResponseEntity<String> placeOrder(HttpServletRequest request) {

        String email = (String) request.getAttribute("email");

        if (email == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        List<CartItemEntity> cartItems = cartRepo.findByUserEmail(email);

        if (cartItems.isEmpty()) {
            return ResponseEntity.badRequest().body("Cart is empty");
        }

        double total = cartItems.stream()
                .mapToDouble(item ->
                        item.getProduct().getPrice() * item.getQuantity())
                .sum();

        OrderEntity order = new OrderEntity();
        order.setUserEmail(email);
        order.setTotalAmount(total);
        order.setStatus("PLACED");

        orderRepo.save(order);

        // ✅ CLEAR CART AFTER ORDER
        cartRepo.deleteAll(cartItems);

        return ResponseEntity.ok("Order placed successfully");
    }

    // ✅ VIEW ORDERS
    @GetMapping
    public ResponseEntity<List<OrderEntity>> getOrders(HttpServletRequest request) {

        String email = (String) request.getAttribute("email");

        if (email == null) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.ok(orderRepo.findByUserEmail(email));
    }
}
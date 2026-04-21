package com.example.miniflipkart.controller;

import com.example.miniflipkart.dto.CartItemDTO;
import com.example.miniflipkart.entity.CartItemEntity;
import com.example.miniflipkart.entity.ProductEntity;
import com.example.miniflipkart.repository.CartItemRepository;
import com.example.miniflipkart.repository.ProductRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartItemRepository cartRepo;
    private final ProductRepository productRepo;

    public CartController(CartItemRepository cartRepo,
                          ProductRepository productRepo) {
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
    }

    // ADD TO CART
    @PostMapping("/add")
    public ResponseEntity<String> addToCart(
            HttpServletRequest request,
            @RequestParam Long productId) {

        String email = (String) request.getAttribute("email");
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        ProductEntity product = productRepo.findById(productId).orElse(null);
        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
        }

        CartItemEntity item = cartRepo
                .findByUserEmailAndProduct_Id(email, productId)
                .orElse(null);

        if (item == null) {
            item = new CartItemEntity();
            item.setUserEmail(email);
            item.setProduct(product);
            item.setQuantity(1);
        } else {
            item.setQuantity(item.getQuantity() + 1);
        }

        cartRepo.save(item);
        return ResponseEntity.status(HttpStatus.CREATED).body("Product added to cart");
    }

    // VIEW CART
    @GetMapping
    public ResponseEntity<List<CartItemDTO>> viewCart(HttpServletRequest request) {

        String email = (String) request.getAttribute("email");
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<CartItemDTO> cart = cartRepo.findByUserEmail(email)
                .stream()
                .map(i -> new CartItemDTO(
                        i.getProduct().getId(),
                        i.getProduct().getName(),
                        i.getProduct().getPrice(),
                        i.getQuantity()
                ))
                .toList();

        return ResponseEntity.ok(cart);
    }

    // REMOVE / DECREASE
    @PutMapping("/remove")
    public ResponseEntity<String> removeFromCart(
            HttpServletRequest request,
            @RequestParam Long productId) {

        String email = (String) request.getAttribute("email");
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        CartItemEntity item = cartRepo
                .findByUserEmailAndProduct_Id(email, productId)
                .orElse(null);

        if (item == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Item not found");
        }

        if (item.getQuantity() > 1) {
            item.setQuantity(item.getQuantity() - 1);
            cartRepo.save(item);
        } else {
            cartRepo.delete(item);
        }

        return ResponseEntity.ok("Cart updated");
    }

    // TOTAL
    @GetMapping("/total")
    public ResponseEntity<Double> getTotal(HttpServletRequest request) {

        String email = (String) request.getAttribute("email");
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        double total = cartRepo.findByUserEmail(email)
                .stream()
                .mapToDouble(i ->
                        i.getProduct().getPrice() * i.getQuantity())
                .sum();

        return ResponseEntity.ok(total);
    }
}

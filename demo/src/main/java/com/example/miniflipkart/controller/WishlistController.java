package com.example.miniflipkart.controller;

import com.example.miniflipkart.entity.ProductEntity;
import com.example.miniflipkart.entity.WishlistEntity;
import com.example.miniflipkart.repository.ProductRepository;
import com.example.miniflipkart.repository.WishlistRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wishlist")
public class WishlistController {

    private final WishlistRepository wishlistRepo;
    private final ProductRepository productRepo;

    public WishlistController(WishlistRepository wishlistRepo,
                              ProductRepository productRepo) {
        this.wishlistRepo = wishlistRepo;
        this.productRepo = productRepo;
    }

    @PostMapping("/add")
    public ResponseEntity<String> addToWishlist(
            @RequestParam String email,
            @RequestParam Long productId) {

        if (wishlistRepo
                .findByUserEmailAndProduct_Id(email, productId)
                .isPresent()) {
            return ResponseEntity.ok("Already in wishlist");
        }

        ProductEntity product = productRepo.findById(productId)
                .orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        WishlistEntity w = new WishlistEntity();
        w.setUserEmail(email);
        w.setProduct(product);
        wishlistRepo.save(w);

        return ResponseEntity.ok("Added to wishlist");
    }

    @GetMapping
    public ResponseEntity<List<WishlistEntity>> view(
            @RequestParam String email) {
        return ResponseEntity.ok(
                wishlistRepo.findByUserEmail(email)
        );
    }

    @DeleteMapping("/remove")
    public ResponseEntity<String> remove(
            @RequestParam String email,
            @RequestParam Long productId) {

        WishlistEntity w = wishlistRepo
                .findByUserEmailAndProduct_Id(email, productId)
                .orElse(null);

        if (w == null) {
            return ResponseEntity.notFound().build();
        }

        wishlistRepo.delete(w);
        return ResponseEntity.ok("Removed from wishlist");
    }
}

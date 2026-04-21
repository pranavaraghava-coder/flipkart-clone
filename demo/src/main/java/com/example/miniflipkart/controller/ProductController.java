package com.example.miniflipkart.controller;

import com.example.miniflipkart.entity.ProductEntity;
import com.example.miniflipkart.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepo;

    public ProductController(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    // ✅ GET ALL PRODUCTS
    @GetMapping
    public ResponseEntity<List<ProductEntity>> getAllProducts() {
        return ResponseEntity.ok(productRepo.findAll());
    }

    // ✅ GET PRODUCT BY ID (🔥 THIS FIXES YOUR BUG)
    @GetMapping("/{id}")
    public ResponseEntity<ProductEntity> getProductById(@PathVariable Long id) {

        ProductEntity product = productRepo.findById(id).orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(product);
    }

    // ✅ ADD PRODUCT (ADMIN)
    @PostMapping("/add")
    public ResponseEntity<String> addProduct(@RequestBody ProductEntity product) {
        productRepo.save(product);
        return ResponseEntity.status(201).body("Product added");
    }

    // ✅ UPDATE PRODUCT
    @PutMapping("/update/{id}")
    public ResponseEntity<String> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductEntity updatedProduct) {

        ProductEntity product = productRepo.findById(id).orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        product.setName(updatedProduct.getName());
        product.setDescription(updatedProduct.getDescription());
        product.setPrice(updatedProduct.getPrice());
        product.setCategory(updatedProduct.getCategory());
        product.setStock(updatedProduct.getStock());
        product.setImageUrl(updatedProduct.getImageUrl());

        productRepo.save(product);
        return ResponseEntity.ok("Product updated");
    }

    // ✅ DELETE PRODUCT
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        productRepo.deleteById(id);
        return ResponseEntity.ok("Product deleted");
    }
}
package com.example.miniflipkart.repository;

import com.example.miniflipkart.entity.WishlistEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<WishlistEntity, Long> {

    List<WishlistEntity> findByUserEmail(String userEmail);

    Optional<WishlistEntity> findByUserEmailAndProduct_Id(String userEmail, Long productId);
}

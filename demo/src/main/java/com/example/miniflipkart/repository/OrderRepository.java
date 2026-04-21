package com.example.miniflipkart.repository;

import com.example.miniflipkart.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    List<OrderEntity> findByUserEmail(String userEmail);
}

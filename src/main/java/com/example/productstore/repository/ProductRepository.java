package com.example.productstore.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.productstore.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long>{
 Page<Product> findAll(Pageable pageable);
}

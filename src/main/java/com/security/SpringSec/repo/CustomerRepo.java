package com.security.SpringSec.repo;


import com.security.SpringSec.model.Customers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepo extends JpaRepository<Customers,Long> {
    Customers findByUsername(String username);
    boolean existsByUsername(String username);
}

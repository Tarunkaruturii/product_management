package com.example.product_management.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.product_management.model.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser,Long>{
	Optional<AppUser> findByUsername(String username);
}

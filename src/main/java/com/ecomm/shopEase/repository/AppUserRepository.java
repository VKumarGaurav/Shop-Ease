package com.ecomm.shopEase.repository;


import com.ecomm.shopEase.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    // Finds a user by username, returns Optional
    Optional<AppUser> findByUsername(String username);
}


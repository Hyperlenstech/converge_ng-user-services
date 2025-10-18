package com.hyperlens.convergeng.repository;

import com.hyperlens.convergeng.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> findByUsernameOrEmail(String username, String email);

    // OAuth2 specific queries
    Optional<User> findByProviderAndProviderId(String provider, String providerId);
    
    Optional<User> findByEmailAndProvider(String email, String provider);
    
    boolean existsByProviderAndProviderId(String provider, String providerId);
}
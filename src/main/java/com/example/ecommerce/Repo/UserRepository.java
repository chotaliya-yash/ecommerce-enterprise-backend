package com.example.ecommerce.Repo;

import com.example.ecommerce.model.User;
import com.example.ecommerce.model.type.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<Object> findByUsername(String username);

    boolean existsByEmail(String email);

    List<User> findByRoleIn(Set<Role> roles);
}
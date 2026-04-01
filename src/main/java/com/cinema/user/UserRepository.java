package com.cinema.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByGoogleId(String googleId);

    Page<User> findByRole(Role role, Pageable pageable);

    List<User> findByRoleIn(List<Role> roles);

    boolean existsByEmail(String email);
}

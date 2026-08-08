package com.bank.frauddetection.repository;

import com.bank.frauddetection.entity.Role;
import com.bank.frauddetection.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findById(Long id);

    boolean existsByEmail(String email);

    long countByRoleIn(Collection<Role> roles);

    List<User> findByRoleInOrderByIdAsc(Collection<Role> roles);

}
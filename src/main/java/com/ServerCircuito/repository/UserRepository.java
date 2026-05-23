package com.ServerCircuito.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ServerCircuito.enums.UserRole;
import com.ServerCircuito.model.User;

@Repository
public interface UserRepository extends JpaRepository<User,Long>{
    Optional<User> findFirstByEmail(String email);

    List<User> findByUserRole(UserRole userRole);
}

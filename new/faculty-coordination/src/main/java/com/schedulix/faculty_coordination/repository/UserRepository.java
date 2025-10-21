package com.schedulix.faculty_coordination.repository;

import com.schedulix.faculty_coordination.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Yeh method username ke aadhar  par database se user ko dhoondhega
    Optional<User> findByUsername(String username);
}

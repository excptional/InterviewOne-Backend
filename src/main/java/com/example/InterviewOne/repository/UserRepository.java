package com.example.InterviewOne.repository;

import com.example.InterviewOne.entity.User;

import java.util.Optional;

public interface UserRepository {

    int save(String name, String email, String role);

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

}

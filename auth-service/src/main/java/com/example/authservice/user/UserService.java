package com.example.authservice.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    private final UserRepository repo;

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    public List<User> list() {
        return repo.findAll();
    }

    @Transactional
    public User create(User user) {
        repo.findByUsername(user.getUsername()).ifPresent(u -> {
            throw new IllegalArgumentException("username already exists");
        });
        return repo.save(user);
    }
}

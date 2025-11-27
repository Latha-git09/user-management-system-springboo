package com.techxyte.service;

import com.techxyte.entity.User;
import java.util.List;
import java.util.Optional;

public interface UserService {
    
    User saveUser(User user);
    
    User updateUser(User user);
    
    void deleteUser(Long id);
    
    Optional<User> getUserById(Long id);
    
    List<User> getAllUsers();
    
    List<User> getAllActiveUsers();
    
    Optional<User> authenticateUser(String username, String password);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    

    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
}



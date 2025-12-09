package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.*;
import com.unicauca.UsersManagement.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService implements IUserService {

    @Autowired
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public List<User> findAllUsers() throws Exception {
        try {
            return userRepository.findAll();
        } catch (Exception e) {
            throw new Exception("Error listing professors: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteAllUsers(){
        userRepository.deleteAll();
    }

}

package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.User;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IUserService {
    @Transactional
    List<User> findAllUsers() throws Exception;
    @Transactional
    void deleteAllUsers();
}

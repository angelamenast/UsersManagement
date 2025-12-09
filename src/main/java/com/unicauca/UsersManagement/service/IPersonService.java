package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.Person;
import org.springframework.transaction.annotation.Transactional;

public interface IPersonService {

    @Transactional
    Person findByUser_Email(String email);


}

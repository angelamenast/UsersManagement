package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.Person;
import com.unicauca.UsersManagement.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PersonService implements IPersonService {

    @Autowired
    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Override
    public Person findByUser_Email(String email) {
        return personRepository.findByUser_Email(email);
    }

}

package com.unicauca.UsersManagement.repository;

import com.unicauca.UsersManagement.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person,Long> {

    Person findByUser_Email(String email);


}

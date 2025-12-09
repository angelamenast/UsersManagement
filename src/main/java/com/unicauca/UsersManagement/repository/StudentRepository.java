package com.unicauca.UsersManagement.repository;

import com.unicauca.UsersManagement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student,Long> {

    Student findByUser_Email(String email);

}

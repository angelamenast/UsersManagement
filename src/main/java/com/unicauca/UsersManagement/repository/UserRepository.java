package com.unicauca.UsersManagement.repository;

import com.unicauca.UsersManagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {

}

package com.unicauca.UsersManagement.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Entity
public class Coordinator extends Person{
    @Getter
    @Setter
    private String coordinationBeginDate;

}

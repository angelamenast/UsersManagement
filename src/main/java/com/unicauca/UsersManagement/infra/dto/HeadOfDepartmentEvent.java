package com.unicauca.UsersManagement.infra.dto;

import lombok.Getter;
import lombok.Setter;

public class HeadOfDepartmentEvent {
    @Getter @Setter
    private Long id;
    @Getter @Setter
    private String name;
    @Getter @Setter
    private String lastName;
    @Getter @Setter
    private String email;
    @Getter @Setter
    private String suputamadre;
}

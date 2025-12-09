package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.Professor;
import com.unicauca.UsersManagement.infra.dto.ProfessorRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IProfessorService {

    @Transactional
    Professor saveProfessor(ProfessorRequest professor) throws Exception;

    @Transactional
    Professor saveProfessor(Professor professor) throws Exception;

    @Transactional
    List<Professor> findAllProfessors() throws Exception;

}

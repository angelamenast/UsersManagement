package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.*;
import com.unicauca.UsersManagement.infra.dto.ProfessorEvent;
import com.unicauca.UsersManagement.infra.dto.ProfessorRequest;
import com.unicauca.UsersManagement.keycloak.KeyCloakService;
import com.unicauca.UsersManagement.repository.ProfessorRepository;
import com.unicauca.UsersManagement.validation.LoginValidation;
import jakarta.transaction.Transactional;
import com.unicauca.UsersManagement.infra.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProfessorService implements IProfessorService {

    private final ProfessorRepository professorRepository;

    private final KeyCloakService keyCloakService = new KeyCloakService();

    private RabbitTemplate rabbitTemplate;

    private LoginValidation loginValidation;

    @Autowired
    public ProfessorService(ProfessorRepository professorRepository,
                            RabbitTemplate rabbitTemplate,
                            LoginValidation loginValidation) {
        this.professorRepository = professorRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.loginValidation = loginValidation;

    }

    @Override
    @Transactional
    public Professor saveProfessor(ProfessorRequest professor) throws Exception {
        try {
            Professor professorSaved = new Professor();
            professorSaved.setName(professor.getName());
            professorSaved.setLastName(professor.getLastName());
            professorSaved.setPhoneNumber(professor.getPhoneNumber());
            professorSaved.setProgram(EnumProgram.valueOf(professor.getProgram()));
            professorSaved.setOffice(professor.getOffice());

            User userSaved = new User();

            String created = keyCloakService.createUser(professor.getUserRequest(), professor.getName(), professor.getLastName());

            System.out.println(created);

            String passwordHash = loginValidation.encryptPassword(professor.getUserRequest().getPassword());

            userSaved.setEmail(professor.getUserRequest().getEmail());
            userSaved.setPassword(passwordHash);

            List<Role> rolesList = new ArrayList<>();

            for(String role : professor.getUserRequest().getRoles()){
                Role roleTemp = new Role();
                roleTemp.setRoleType(Enum.valueOf(EnumRole.class, role));
                rolesList.add(roleTemp);
            }

            userSaved.setRoles(rolesList);
            professorSaved.setUser(userSaved);

            professorSaved = professorRepository.save(professorSaved);

            ProfessorEvent professorSend = new ProfessorEvent();

            professorSend.setId(professorSaved.getId());
            professorSend.setName(professorSaved.getName());
            professorSend.setLastName(professorSaved.getLastName());
            professorSend.setPhoneNumber(professorSaved.getPhoneNumber());
            professorSend.setProgram(String.valueOf(professorSaved.getProgram()));
            professorSend.setUserRequest(professor.getUserRequest());
            professorSend.setOffice(professorSaved.getOffice());

            rabbitTemplate.convertAndSend(RabbitMQConfig.PROFESSOR_QUEUE,professorSend);

            return professorSaved;

        } catch (Exception e) {
            throw new Exception("Error saving professor: " + e.getMessage());
        }
    }

    @Override
    public Professor saveProfessor(Professor professor) throws Exception {
        try {
            String passwordHash = loginValidation.encryptPassword(professor.getUser().getPassword());
            professor.getUser().setPassword(passwordHash);
            return professorRepository.save(professor);
        } catch (Exception e) {
            throw new Exception("Error saving professor: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public List<Professor> findAllProfessors() throws Exception {
        try {
            return professorRepository.findAll();
        } catch (Exception e) {
            throw new Exception("Error listing professors: " + e.getMessage());
        }
    }

}

package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.*;
import com.unicauca.UsersManagement.infra.config.RabbitMQConfig;
import com.unicauca.UsersManagement.infra.dto.HeadOfDepartmentEvent;
import com.unicauca.UsersManagement.infra.dto.HeadOfDepartmentRequest;
import com.unicauca.UsersManagement.keycloak.KeyCloakService;
import com.unicauca.UsersManagement.repository.HeadOfDepartmentRepository;
import com.unicauca.UsersManagement.validation.LoginValidation;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class HeadOfDepartmentService implements IHeadOfDepartmentService {

    private final HeadOfDepartmentRepository headRepository;

    private final KeyCloakService keyCloakService = new KeyCloakService();

    private LoginValidation loginValidation;

    private RabbitTemplate rabbitTemplate;

    @Autowired
    public HeadOfDepartmentService(
            HeadOfDepartmentRepository headRepository,
            LoginValidation loginValidation,
            RabbitTemplate rabbitTemplate
    ) {
        this.headRepository = headRepository;
        this.loginValidation = loginValidation;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    @Transactional
    public HeadOfDepartment saveHead(HeadOfDepartmentRequest head) throws Exception {
        try {
            HeadOfDepartment headSaved = new HeadOfDepartment();

            headSaved.setName(head.getName());
            headSaved.setLastName(head.getLastName());
            headSaved.setPhoneNumber(head.getPhoneNumber());
            headSaved.setProgram(EnumProgram.valueOf(head.getProgram()));
            headSaved.setHeadShipStartDate(head.getSuputamadre());

            User userSaved = new User();

            String created = keyCloakService.createUser(head.getUserRequest(), head.getName(), head.getLastName());

            System.out.println(created);

            String passwordHash = loginValidation.encryptPassword(head.getUserRequest().getPassword());

            userSaved.setEmail(head.getUserRequest().getEmail());
            userSaved.setPassword(passwordHash);

            List<Role> rolesList = new ArrayList<>();

            for(String role : head.getUserRequest().getRoles()){
                Role roleTemp = new Role();
                roleTemp.setRoleType(Enum.valueOf(EnumRole.class, role));
                rolesList.add(roleTemp);
            }

            userSaved.setRoles(rolesList);

            headSaved.setUser(userSaved);

            headSaved = headRepository.save(headSaved);

            HeadOfDepartmentEvent headEvent = new HeadOfDepartmentEvent();
            headEvent.setId(headSaved.getId());
            headEvent.setName(headSaved.getName());
            headEvent.setLastName(headSaved.getLastName());
            headEvent.setEmail(headSaved.getUser().getEmail());
            headEvent.setSuputamadre(headSaved.getHeadShipStartDate());

            rabbitTemplate.convertAndSend(RabbitMQConfig.HEAD_QUEUE, headEvent);
            return headSaved;

        } catch (Exception e) {
            throw new Exception("Error saving head of department: " + e.getMessage());
        }

    }

    @Override
    public HeadOfDepartment saveHead(HeadOfDepartment head) throws Exception {
        try {
            String passwordHash = loginValidation.encryptPassword(head.getUser().getPassword());
            head.getUser().setPassword(passwordHash);
            return  headRepository.save(head);
        } catch (Exception e) {
            throw new Exception("Error saving head of department: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public List<HeadOfDepartment> findAllHeads() throws Exception {
        try{
            return headRepository.findAll();
        }catch(Exception e){
            throw new Exception("Error listing heads: " + e.getMessage());
        }
    }
}

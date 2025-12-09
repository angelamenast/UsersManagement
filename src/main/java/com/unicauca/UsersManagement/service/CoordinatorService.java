package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.*;
import com.unicauca.UsersManagement.infra.config.RabbitMQConfig;
import com.unicauca.UsersManagement.infra.dto.CoordinatorEvent;
import com.unicauca.UsersManagement.infra.dto.CoordinatorRequest;
import com.unicauca.UsersManagement.keycloak.KeyCloakService;
import com.unicauca.UsersManagement.repository.CoordinatorRepository;
import com.unicauca.UsersManagement.validation.LoginValidation;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CoordinatorService implements ICoordinatorService {

    private final CoordinatorRepository coordinatorRepository;

    private final KeyCloakService keyCloakService = new KeyCloakService();

    private LoginValidation loginValidation;

    private RabbitTemplate rabbitTemplate;

    @Autowired
    public CoordinatorService(CoordinatorRepository coordinatorRepository,
                              LoginValidation loginValidation,
                              RabbitTemplate rabbitTemplate) {
        this.coordinatorRepository = coordinatorRepository;
        this.loginValidation = loginValidation;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    @Transactional
    public Coordinator saveCoordinator(CoordinatorRequest coordinator) throws Exception {
        try {
            Coordinator coordinatorSaved = new Coordinator();

            coordinatorSaved.setName(coordinator.getName());
            coordinatorSaved.setLastName(coordinator.getLastName());
            coordinatorSaved.setPhoneNumber(coordinator.getPhoneNumber());
            coordinatorSaved.setProgram(EnumProgram.valueOf(coordinator.getProgram()));
            coordinatorSaved.setCoordinationBeginDate(coordinator.getNombredelperro());

            User userSaved = new User();

            String created = keyCloakService.createUser(coordinator.getUserRequest(), coordinator.getName(), coordinator.getLastName());

            System.out.println(created);

            String passwordHash = loginValidation.encryptPassword(coordinator.getUserRequest().getPassword());

            userSaved.setEmail(coordinator.getUserRequest().getEmail());
            userSaved.setPassword(passwordHash);

            List<Role> rolesList = new ArrayList<>();

            for(String role : coordinator.getUserRequest().getRoles()){
                Role roleTemp = new Role();
                roleTemp.setRoleType(Enum.valueOf(EnumRole.class, role));
                rolesList.add(roleTemp);
            }

            userSaved.setRoles(rolesList);

            coordinatorSaved.setUser(userSaved);
            //mandar a la cola

            coordinatorSaved = coordinatorRepository.save(coordinatorSaved);

            CoordinatorEvent cordEvent = new CoordinatorEvent();
            cordEvent.setId(coordinatorSaved.getId());
            cordEvent.setEmail(coordinatorSaved.getUser().getEmail());
            cordEvent.setName(coordinatorSaved.getName());
            cordEvent.setLastName(coordinatorSaved.getLastName());
            cordEvent.setNombredelperro(coordinatorSaved.getCoordinationBeginDate());

            rabbitTemplate.convertAndSend(RabbitMQConfig.COORDINATOR_QUEUE, cordEvent);


            return coordinatorSaved;
        } catch (Exception e) {
            throw new Exception("Error saving coordinator: " + e.getMessage());
        }
    }

    @Override
    public Coordinator saveCoordinator(Coordinator coordinator) throws Exception {
        try {
            String passwordHash = loginValidation.encryptPassword(coordinator.getUser().getPassword());
            coordinator.getUser().setPassword(passwordHash);
            return coordinatorRepository.save(coordinator);
        } catch (Exception e) {
            throw new Exception("Error saving coordinator: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public List<Coordinator> findAllCoordinators() throws Exception {
        try{
            return coordinatorRepository.findAll();
        }catch(Exception e){
            throw new Exception("Error listing coordinators: " + e.getMessage());
        }
    }

}




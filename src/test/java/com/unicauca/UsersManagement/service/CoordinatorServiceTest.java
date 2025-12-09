package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.*;
import com.unicauca.UsersManagement.infra.config.RabbitMQConfig;
import com.unicauca.UsersManagement.infra.dto.CoordinatorEvent;
import com.unicauca.UsersManagement.infra.dto.CoordinatorRequest;
import com.unicauca.UsersManagement.infra.dto.UserRequest;
import com.unicauca.UsersManagement.repository.CoordinatorRepository;
import com.unicauca.UsersManagement.validation.LoginValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CoordinatorServiceTest {

    @Mock
    private CoordinatorRepository coordinatorRepository;

    @Mock
    private LoginValidation loginValidation;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private CoordinatorService coordinatorService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void saveCoordinator_ShouldSaveAndSendEvent() throws Exception {
        CoordinatorRequest request = new CoordinatorRequest();
        request.setName("Angela");
        request.setLastName("Mendez");
        request.setPhoneNumber("3211234567");
        request.setProgram("Ingenieria_De_Sistemas");
        request.setNombredelperro("Chispa");

        UserRequest userRequest = new UserRequest();
        userRequest.setEmail("angela@unicauca.edu.co");
        userRequest.setPassword("1234");
        List<String> roles = new ArrayList<String>(); roles.add("Coordinador");
        userRequest.setRoles(roles);
        request.setUserRequest(userRequest);

        when(loginValidation.encryptPassword("1234")).thenReturn("hashedPass");

        User fakeUser = new User();
        fakeUser.setEmail("angela@unicauca.edu.co");
        fakeUser.setPassword("hashedPass");

        Coordinator fakeCoordinator = new Coordinator();
        fakeCoordinator.setId(1L);
        fakeCoordinator.setName("Angela");
        fakeCoordinator.setLastName("Mendez");
        fakeCoordinator.setCoordinationBeginDate("Chispa");
        fakeCoordinator.setUser(fakeUser);

        when(coordinatorRepository.save(any(Coordinator.class))).thenReturn(fakeCoordinator);

        Coordinator result = coordinatorService.saveCoordinator(request);

        assertNotNull(result);
        assertEquals("Angela", result.getName());
        verify(coordinatorRepository, times(1)).save(any(Coordinator.class));
        verify(rabbitTemplate, times(1))
                .convertAndSend(eq(RabbitMQConfig.COORDINATOR_QUEUE), any(CoordinatorEvent.class));
    }


    @Test
    void findAllCoordinators_ShouldReturnList() throws Exception {
        when(coordinatorRepository.findAll()).thenReturn(List.of(new Coordinator(), new Coordinator()));
        List<Coordinator> coordinators = coordinatorService.findAllCoordinators();
        assertEquals(2, coordinators.size());
        verify(coordinatorRepository, times(1)).findAll();
    }


    @Test
    void saveCoordinator_ShouldThrowException_WhenRepositoryFails() {
        CoordinatorRequest request = new CoordinatorRequest();
        UserRequest userRequest = new UserRequest();
        userRequest.setEmail("fail@unicauca.edu.co");
        userRequest.setPassword("1234");
        List<String> roles = new ArrayList<>(); roles.add("Coordinador");
        userRequest.setRoles(roles);
        request.setUserRequest(userRequest);
        request.setProgram("Ingenieria_De_Sistemas");

        when(loginValidation.encryptPassword("1234")).thenReturn("hashedPass");
        when(coordinatorRepository.save(any())).thenThrow(new RuntimeException("DB Error"));

        Exception ex = assertThrows(Exception.class, () -> coordinatorService.saveCoordinator(request));
        assertTrue(ex.getMessage().contains("Error saving coordinator"));
    }


    @Test
    void saveCoordinator_ShouldThrowException_WhenEncryptionFails() {
        CoordinatorRequest request = new CoordinatorRequest();
        UserRequest userRequest = new UserRequest();
        userRequest.setEmail("fail@unicauca.edu.co");
        userRequest.setPassword("badPass");
        List<String> roles = new ArrayList<>(); roles.add("Coordinador");
        userRequest.setRoles(roles);
        request.setUserRequest(userRequest);
        request.setProgram("Ingenieria_De_Sistemas");

        when(loginValidation.encryptPassword(any())).thenThrow(new RuntimeException("Encrypt error"));

        Exception ex = assertThrows(Exception.class, () -> coordinatorService.saveCoordinator(request));
        assertTrue(ex.getMessage().contains("Error saving coordinator"));
        verify(coordinatorRepository, never()).save(any());
    }


    @Test
    void saveCoordinator_WithEntity_ShouldHashPasswordAndSave() throws Exception {
        User user = new User();
        user.setEmail("test@unicauca.edu.co");
        user.setPassword("plain");

        Coordinator coordinator = new Coordinator();
        coordinator.setUser(user);
        coordinator.setName("Nelson");

        when(loginValidation.encryptPassword("plain")).thenReturn("hashed");
        when(coordinatorRepository.save(any())).thenReturn(coordinator);

        Coordinator result = coordinatorService.saveCoordinator(coordinator);
        assertEquals("hashed", result.getUser().getPassword());
        verify(coordinatorRepository, times(1)).save(any(Coordinator.class));
    }

    @Test
    void findAllCoordinators_ShouldThrowException_WhenRepositoryFails() {
        when(coordinatorRepository.findAll()).thenThrow(new RuntimeException("DB Error"));
        Exception ex = assertThrows(Exception.class, () -> coordinatorService.findAllCoordinators());
        assertTrue(ex.getMessage().contains("Error listing coordinators"));
    }

    @Test
    void saveCoordinator_ShouldSendCorrectEventData() throws Exception {
        CoordinatorRequest request = new CoordinatorRequest();
        request.setName("Laura");
        request.setLastName("Rojas");
        request.setProgram("Ingenieria_De_Sistemas");
        request.setNombredelperro("Luna");

        UserRequest userRequest = new UserRequest();
        userRequest.setEmail("laura@unicauca.edu.co");
        userRequest.setPassword("1234");
        List<String> roles = new ArrayList<>(); roles.add("Coordinador");


        userRequest.setRoles(roles);
        request.setUserRequest(userRequest);

        when(loginValidation.encryptPassword(any())).thenReturn("hashedPass");

        User fakeUser = new User();
        fakeUser.setEmail("laura@unicauca.edu.co");
        fakeUser.setPassword("hashedPass");

        Coordinator fakeCoordinator = new Coordinator();
        fakeCoordinator.setId(99L);
        fakeCoordinator.setName("Laura");
        fakeCoordinator.setLastName("Rojas");
        fakeCoordinator.setCoordinationBeginDate("Luna");
        fakeCoordinator.setUser(fakeUser);

        when(coordinatorRepository.save(any())).thenReturn(fakeCoordinator);

        coordinatorService.saveCoordinator(request);

        ArgumentCaptor<CoordinatorEvent> captor = ArgumentCaptor.forClass(CoordinatorEvent.class);
        verify(rabbitTemplate).convertAndSend(eq(RabbitMQConfig.COORDINATOR_QUEUE), captor.capture());

        CoordinatorEvent sentEvent = captor.getValue();
        assertEquals("Laura", sentEvent.getName());
        assertEquals("Rojas", sentEvent.getLastName());
        assertEquals("laura@unicauca.edu.co", sentEvent.getEmail());
    }
}

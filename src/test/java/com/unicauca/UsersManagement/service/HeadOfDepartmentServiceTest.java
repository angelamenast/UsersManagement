package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.*;
import com.unicauca.UsersManagement.infra.dto.HeadOfDepartmentRequest;
import com.unicauca.UsersManagement.infra.dto.UserRequest;
import com.unicauca.UsersManagement.repository.HeadOfDepartmentRepository;
import com.unicauca.UsersManagement.validation.LoginValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HeadOfDepartmentServiceTest {

    @Mock
    private HeadOfDepartmentRepository headRepository;

    @Mock
    private LoginValidation loginValidation;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private HeadOfDepartmentService headService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void saveHead_ShouldSaveAndSendEvent() throws Exception {
        HeadOfDepartmentRequest request = new HeadOfDepartmentRequest();
        request.setName("Camila");
        request.setLastName("Lopez");
        request.setPhoneNumber("123456789");
        request.setProgram("Ingenieria_De_Sistemas");
        request.setSuputamadre("Algo");

        //simulamos el usuario que viene desde el request
        UserRequest userRequest = new UserRequest();
        userRequest.setEmail("camila@unicauca.edu.co");
        userRequest.setPassword("1234");
        userRequest.setRoles(List.of("JefeDeDepartamento"));
        request.setUserRequest(userRequest);

        //Simulamos el usuario que se guarda en base de datos
        User fakeUser = new User();
        fakeUser.setId(10L);
        fakeUser.setEmail("camila@unicauca.edu.co");
        fakeUser.setPassword("encrypted123");

        Role role = new Role();
        role.setRoleType(EnumRole.JefeDeDepartamento);
        fakeUser.setRoles(List.of(role));

        // --- Simulamos la entidad completa que devuelve el repositorio ---
        HeadOfDepartment savedEntity = new HeadOfDepartment();
        savedEntity.setId(1L);
        savedEntity.setName(request.getName());
        savedEntity.setLastName(request.getLastName());
        savedEntity.setPhoneNumber(request.getPhoneNumber());
        savedEntity.setProgram(EnumProgram.Ingenieria_De_Sistemas);
        savedEntity.setHeadShipStartDate("Algo");
        savedEntity.setUser(fakeUser);

        when(loginValidation.encryptPassword(anyString())).thenReturn("encrypted123");
        when(headRepository.save(any(HeadOfDepartment.class))).thenReturn(savedEntity);

        HeadOfDepartment result = headService.saveHead(request);

        // 🔹 Assert
        assertNotNull(result);
        assertNotNull(result.getUser());
        assertEquals("camila@unicauca.edu.co", result.getUser().getEmail());
        verify(loginValidation).encryptPassword("1234");
        verify(headRepository).save(any(HeadOfDepartment.class));
    }


    @Test
    void saveHead_ShouldThrowException_WhenRepositoryFails() {
        // Arrange
        HeadOfDepartment head = new HeadOfDepartment();
        User user = new User();
        user.setPassword("1234");
        head.setUser(user);

        when(loginValidation.encryptPassword(anyString())).thenReturn("hashedPass");
        when(headRepository.save(any())).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        Exception ex = assertThrows(Exception.class, () -> headService.saveHead(head));
        assertTrue(ex.getMessage().contains("Error saving head of department"));
    }

    @Test
    void findAllHeads_ShouldReturnList() throws Exception {
        when(headRepository.findAll()).thenReturn(List.of(new HeadOfDepartment()));
        List<HeadOfDepartment> result = headService.findAllHeads();
        assertEquals(1, result.size());
        verify(headRepository, times(1)).findAll();
    }
    @Test
    void findAllHeads_ShouldReturnEmptyList_WhenNoHeadsExist() throws Exception {
        when(headRepository.findAll()).thenReturn(List.of());
        List<HeadOfDepartment> result = headService.findAllHeads();
        assertTrue(result.isEmpty());
        verify(headRepository, times(1)).findAll();
    }




}

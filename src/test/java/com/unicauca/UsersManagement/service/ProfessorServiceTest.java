package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.*;
import com.unicauca.UsersManagement.infra.config.RabbitMQConfig;
import com.unicauca.UsersManagement.infra.dto.ProfessorEvent;
import com.unicauca.UsersManagement.infra.dto.ProfessorRequest;
import com.unicauca.UsersManagement.infra.dto.UserRequest;
import com.unicauca.UsersManagement.repository.ProfessorRepository;
import com.unicauca.UsersManagement.validation.LoginValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProfessorServiceTest {

    @Mock
    private ProfessorRepository professorRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private LoginValidation loginValidation;

    @InjectMocks
    private ProfessorService professorService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // 🔹 Caso 1: Guardar profesor correctamente
    @Test
    void saveProfessor_ShouldSaveAndSendEvent() throws Exception {
        // Arrange
        ProfessorRequest request = new ProfessorRequest();
        request.setName("Carlos");
        request.setLastName("Perez");
        request.setPhoneNumber("3206549870");
        request.setProgram("Ingenieria_De_Sistemas");
        request.setOffice("A-203");

        UserRequest userRequest = new UserRequest();
        userRequest.setEmail("carlos@unicauca.edu.co");
        userRequest.setPassword("1234");
        userRequest.setRoles(List.of("Profesor"));
        request.setUserRequest(userRequest);

        User fakeUser = new User();
        fakeUser.setEmail("carlos@unicauca.edu.co");
        fakeUser.setPassword("hashedPass");

        Professor savedEntity = new Professor();
        savedEntity.setId(1L);
        savedEntity.setName("Carlos");
        savedEntity.setLastName("Perez");
        savedEntity.setPhoneNumber("3206549870");
        savedEntity.setProgram(EnumProgram.Ingenieria_De_Sistemas);
        savedEntity.setOffice("A-203");
        savedEntity.setUser(fakeUser);

        when(loginValidation.encryptPassword(anyString())).thenReturn("hashedPass");
        when(professorRepository.save(any(Professor.class))).thenReturn(savedEntity);

        // Act
        Professor result = professorService.saveProfessor(request);

        // Assert
        assertNotNull(result);
        assertEquals("Carlos", result.getName());
        assertEquals("Perez", result.getLastName());
        verify(loginValidation).encryptPassword("1234");
        verify(professorRepository).save(any(Professor.class));
        verify(rabbitTemplate)
                .convertAndSend(eq(RabbitMQConfig.PROFESSOR_QUEUE), any(ProfessorEvent.class));
    }

    @Test
    void saveProfessorEntity_ShouldEncryptPasswordAndSave() throws Exception {
        Professor professor = new Professor();
        User user = new User();
        user.setPassword("abcd");
        professor.setUser(user);

        when(loginValidation.encryptPassword("abcd")).thenReturn("hashedPass");
        when(professorRepository.save(any(Professor.class))).thenReturn(professor);

        Professor result = professorService.saveProfessor(professor);

        assertNotNull(result);
        verify(loginValidation).encryptPassword("abcd");
        verify(professorRepository).save(any(Professor.class));
    }

    @Test
    void saveProfessor_ShouldThrowException_WhenRepositoryFails() {
        Professor professor = new Professor();
        User user = new User();
        user.setPassword("pass");
        professor.setUser(user);

        when(loginValidation.encryptPassword(anyString())).thenReturn("hashed");
        when(professorRepository.save(any())).thenThrow(new RuntimeException("DB error"));

        Exception ex = assertThrows(Exception.class, () -> professorService.saveProfessor(professor));
        assertTrue(ex.getMessage().contains("Error saving professor"));
    }

    @Test
    void findAllProfessors_ShouldReturnList() throws Exception {
        when(professorRepository.findAll()).thenReturn(List.of(new Professor(), new Professor()));
        List<Professor> result = professorService.findAllProfessors();

        assertEquals(2, result.size());
        verify(professorRepository, times(1)).findAll();
    }
}

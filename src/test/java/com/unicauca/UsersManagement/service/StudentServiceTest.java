package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.*;
import com.unicauca.UsersManagement.infra.config.RabbitMQConfig;
import com.unicauca.UsersManagement.infra.dto.StudentEvent;
import com.unicauca.UsersManagement.infra.dto.StudentRequest;
import com.unicauca.UsersManagement.infra.dto.UserRequest;
import com.unicauca.UsersManagement.repository.StudentRepository;
import com.unicauca.UsersManagement.validation.LoginValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private LoginValidation loginValidation;

    @InjectMocks
    private StudentService studentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // 🔹 Caso 1: Guardar estudiante correctamente
    @Test
    void saveStudent_ShouldSaveAndSendEvent() throws Exception {
        // Arrange
        StudentRequest request = new StudentRequest();
        request.setName("Laura");
        request.setLastName("Gomez");
        request.setPhoneNumber("3114567890");
        request.setProgram("Ingenieria_De_Sistemas");
        request.setStudentCode("20251234");

        UserRequest userRequest = new UserRequest();
        userRequest.setEmail("laura@unicauca.edu.co");
        userRequest.setPassword("abcd");
        userRequest.setRoles(List.of("Estudiante"));
        request.setUserRequest(userRequest);

        User fakeUser = new User();
        fakeUser.setEmail("laura@unicauca.edu.co");
        fakeUser.setPassword("hashed123");

        Student savedEntity = new Student();
        savedEntity.setId(1L);
        savedEntity.setName("Laura");
        savedEntity.setLastName("Gomez");
        savedEntity.setPhoneNumber("3114567890");
        savedEntity.setProgram(EnumProgram.Ingenieria_De_Sistemas);
        savedEntity.setStudentCode("20251234");
        savedEntity.setUser(fakeUser);

        when(loginValidation.encryptPassword(anyString())).thenReturn("hashed123");
        when(studentRepository.save(any(Student.class))).thenReturn(savedEntity);

        // Act
        Student result = studentService.saveStudent(request);

        // Assert
        assertNotNull(result);
        assertEquals("Laura", result.getName());
        assertEquals("Gomez", result.getLastName());
        verify(studentRepository, times(1)).save(any(Student.class));
        verify(rabbitTemplate, times(1))
                .convertAndSend(eq(RabbitMQConfig.STUDENT_QUEUE), any(StudentEvent.class));
    }


    @Test
    void saveStudent_ShouldThrowException_WhenRepositoryFails() {
        // Arrange
        Student student = new Student();
        User user = new User();
        user.setPassword("abcd");
        student.setUser(user);

        when(loginValidation.encryptPassword(anyString())).thenReturn("hashed");
        when(studentRepository.save(any())).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        Exception ex = assertThrows(Exception.class, () -> studentService.saveStudent(student));
        assertTrue(ex.getMessage().contains("Error saving student"));
    }

    // 🔹 Caso 3: Listar todos los estudiantes
    @Test
    void findAllStudents_ShouldReturnList() throws Exception {
        when(studentRepository.findAll()).thenReturn(List.of(new Student(), new Student()));
        List<Student> result = studentService.findAllStudents();
        assertEquals(2, result.size());
        verify(studentRepository, times(1)).findAll();
    }

    // 🔹 Caso 4: Buscar estudiante por email
    @Test
    void getStudentByEmail_ShouldReturnStudent() {
        Student student = new Student();
        student.setId(5L);
        student.setName("Paula");

        when(studentRepository.findByUser_Email("paula@unicauca.edu.co")).thenReturn(student);

        Student result = studentService.getStudentByEmail("paula@unicauca.edu.co");
        assertNotNull(result);
        assertEquals("Paula", result.getName());
        verify(studentRepository).findByUser_Email("paula@unicauca.edu.co");
    }

    @Test
    void saveStudentEntity_ShouldEncryptPasswordAndSave() throws Exception {
        Student student = new Student();
        User user = new User();
        user.setPassword("abcd");
        student.setUser(user);

        when(loginValidation.encryptPassword("abcd")).thenReturn("hashedPass");
        when(studentRepository.save(any(Student.class))).thenReturn(student);

        Student result = studentService.saveStudent(student);

        assertNotNull(result);
        verify(loginValidation).encryptPassword("abcd");
        verify(studentRepository).save(any(Student.class));
    }
}

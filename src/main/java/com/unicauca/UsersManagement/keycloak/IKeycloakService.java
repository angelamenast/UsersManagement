package com.unicauca.UsersManagement.keycloak;

import com.unicauca.UsersManagement.infra.dto.UserRequest;
import org.keycloak.representations.idm.UserRepresentation;

import java.util.List;

public interface IKeycloakService {

    List<UserRepresentation> findAllUsers();
    List<UserRepresentation> searchUserByUsername(String username);
    String createUser(UserRequest userDTO, String firstName, String lastName);
    void deleteUser(String userId);
}
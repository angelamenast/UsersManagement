package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.Coordinator;
import com.unicauca.UsersManagement.infra.dto.CoordinatorRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ICoordinatorService {
    @Transactional
    Coordinator saveCoordinator(CoordinatorRequest coordinator) throws Exception;

    @Transactional
    Coordinator saveCoordinator(Coordinator coordinator) throws Exception;

    @Transactional
    List<Coordinator> findAllCoordinators() throws Exception;
}

package com.unicauca.UsersManagement.service;

import com.unicauca.UsersManagement.entity.HeadOfDepartment;
import com.unicauca.UsersManagement.infra.dto.HeadOfDepartmentRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IHeadOfDepartmentService {
    @Transactional
    HeadOfDepartment saveHead(HeadOfDepartmentRequest head) throws Exception;

    @Transactional
    HeadOfDepartment saveHead(HeadOfDepartment head) throws Exception;

    @Transactional
    List<HeadOfDepartment> findAllHeads() throws Exception;

}

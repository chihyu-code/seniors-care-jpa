package com.ryanshiun.seniorscare.member.service;

import com.ryanshiun.seniorscare.member.dto.EmployeeQueryParams;
import com.ryanshiun.seniorscare.member.dto.EmployeeRequest;
import com.ryanshiun.seniorscare.member.model.Employee;

import java.util.List;

public interface EmployeeService {

    // 查詢員工資料 By empId
    Employee getEmployeeById(int empId);

    // 員工登入驗正
    Employee login(int empId, String password);

    // 增加員工
    Integer addEmployee(EmployeeRequest employeeRequest);

    // 修改員工狀態 By empId
    void toggleEmployeeStatus(int empId);

    // 修改密碼
    Boolean updatePwd (int empId, String newPwd);

    // 更新員工資料，管理權限為 Admin 才可執行
    void updateEmployee(int empId, EmployeeRequest employeeRequest);

    // 條件查詢員工 (根據職等、模糊查詢、停權名單等)
    List<Employee> getEmployees(EmployeeQueryParams empQueryParams);

    // 查詢所有職等
    List<String> getAllRoles();
}

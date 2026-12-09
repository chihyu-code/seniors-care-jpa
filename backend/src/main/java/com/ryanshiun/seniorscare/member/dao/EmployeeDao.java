package com.ryanshiun.seniorscare.member.dao;

import com.ryanshiun.seniorscare.member.dto.EmployeeQueryParams;
import com.ryanshiun.seniorscare.member.dto.EmployeeRequest;
import com.ryanshiun.seniorscare.member.model.Employee;

import java.util.List;

public interface EmployeeDao {
    // 查詢單一員工資料 By empId
    Employee getEmployeeById(int empId);

    // 增加後台員工
    Integer addEmployee(EmployeeRequest employeeRequest);

    // 修改員工狀態 By empId
    void toggleEmployeeStatus(int empId, boolean isActive);

    // 修改密碼
    Boolean updatePwd (int empId, String newPwd);

    // 修改員工資訊 By empId
    void updateEmployee(int empId, EmployeeRequest employeeRequest);

    // 條件查詢員工 (根據職等、模糊查詢、停權名單等)
    List<Employee> getEmployees(EmployeeQueryParams empQueryParams);

    // 查詢所有職等
    List<String> getAllRoles();
}

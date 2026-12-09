package com.ryanshiun.seniorscare.member.controller;

import com.ryanshiun.seniorscare.member.dto.EmployeePwdRequest;
import com.ryanshiun.seniorscare.member.dto.EmployeeQueryParams;
import com.ryanshiun.seniorscare.member.dto.EmployeeRequest;
import com.ryanshiun.seniorscare.member.model.Employee;
import com.ryanshiun.seniorscare.member.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    // 客製化查詢
    @GetMapping("/employees")
    public ResponseEntity<List<Employee>> getEmployees(
            // 查詢條件
            @RequestParam(defaultValue = "true") Boolean isActive,
            @RequestParam(required = false) String empName) {
        // 創建一個 class (dto) 用於接收前端傳來的值
        EmployeeQueryParams empQueryParams = new EmployeeQueryParams();
        empQueryParams.setEmpName(empName);
        empQueryParams.setIsActive(isActive);

        List<Employee> employees = employeeService.getEmployees(empQueryParams);
        return ResponseEntity.status(HttpStatus.OK).body(employees);
    }

    // 查詢職等
    @GetMapping("/roles")
    public ResponseEntity<List<String>> getAllRoles() {
        List<String> roles = employeeService.getAllRoles();
        if (roles != null) {
            return ResponseEntity.status(HttpStatus.OK).body(roles);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // 新增員工
    @PostMapping("/employees")
    public ResponseEntity<Employee> addEmployee(@RequestBody @Valid EmployeeRequest employeeRequest) {
        // 取得新員工的 id
        Integer employeeId = employeeService.addEmployee(employeeRequest);

        // 將新增的員工回傳
        Employee employee = employeeService.getEmployeeById(employeeId);
        return ResponseEntity.status(HttpStatus.CREATED).body(employee);
    }

    // 更新員工資料
    @PutMapping("/employees/{employeeId}")
    public ResponseEntity<Employee> updateEmployee(
            @PathVariable Integer employeeId,
            @RequestBody @Valid EmployeeRequest employeeRequest
    ) {
        // 先檢查該員工使否存在
        Employee employee = employeeService.getEmployeeById(employeeId);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        // 修改員工資料
        employeeService.updateEmployee(employeeId, employeeRequest);

        // 將更新過後商品回傳
        Employee updateEmployee = employeeService.getEmployeeById(employeeId);
        return ResponseEntity.status(HttpStatus.OK).body(updateEmployee);
    }

    // 修改員工狀態
    @PutMapping("/employees/{employeeId}/status")
    public ResponseEntity<Employee> toggleEmployeeStatus(
            @PathVariable Integer employeeId
    ) {
        employeeService.toggleEmployeeStatus(employeeId);

        // 將切換結果回傳
        Employee employee = employeeService.getEmployeeById(employeeId);
        return ResponseEntity.status(HttpStatus.OK).body(employee);
    }

    // 修改密碼
    @PutMapping("/employees/{employeeId}/password")
    public ResponseEntity<Employee> updatePwd(
            @PathVariable Integer employeeId,
            @RequestBody @Valid EmployeePwdRequest employeePwdRequest
    ) {
        String newPwd = employeePwdRequest.getNewPwd();
        employeeService.updatePwd(employeeId, newPwd);

        Employee employee = employeeService.getEmployeeById(employeeId);
        return ResponseEntity.status(HttpStatus.OK).body(employee);
    }
    // 員工登入驗證

    // 忘記密碼重設 (請求 + 驗證)

    // 員工日誌

}

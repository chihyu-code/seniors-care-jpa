package com.ryanshiun.seniorscare.member.service.Impl;

import com.ryanshiun.seniorscare.member.dao.EmployeeDao;
import com.ryanshiun.seniorscare.member.dto.EmployeeQueryParams;
import com.ryanshiun.seniorscare.member.dto.EmployeeRequest;
import com.ryanshiun.seniorscare.member.model.Employee;
import com.ryanshiun.seniorscare.member.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeDao employeeDao;

    // 查詢單一員工資料
    @Override
    public Employee getEmployeeById(int empId) {
        return employeeDao.getEmployeeById(empId);
    }

    // 登入驗證
    @Override
    public Employee login(int empId, String password) {
        Employee employee = employeeDao.getEmployeeById(empId);
        if (employee != null && employee.getPassword().equals(password)) {
            return employee;
        } else {
            return null;
        }
    }

    // 增加員工
    @Override
    public Integer addEmployee(EmployeeRequest employeeRequest) {
        return employeeDao.addEmployee(employeeRequest);
    }

    // 切換員工使用狀態
    @Override
    public void toggleEmployeeStatus(int empId) {
        Employee employee = employeeDao.getEmployeeById(empId);
        boolean newStatus = !employee.isActive();
        employeeDao.toggleEmployeeStatus(empId, newStatus);
    }

    // 更新員工密碼
    @Override
    public Boolean updatePwd(int empId, String newPwd) {
        return employeeDao.updatePwd(empId, newPwd);
    }

    // 修改員工資料
    @Override
    public void updateEmployee(int empId, EmployeeRequest employeeRequest) {
        employeeDao.updateEmployee(empId, employeeRequest);
    }

    // 客製化搜尋
    @Override
    public List<Employee> getEmployees(EmployeeQueryParams empQueryParams) {
        return employeeDao.getEmployees(empQueryParams);
    }

    // 取得所有職等
    @Override
    public List<String> getAllRoles() {
        return employeeDao.getAllRoles();
    }
}

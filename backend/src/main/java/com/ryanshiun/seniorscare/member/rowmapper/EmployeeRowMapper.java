package com.ryanshiun.seniorscare.member.rowmapper;

import com.ryanshiun.seniorscare.member.model.Employee;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class EmployeeRowMapper implements RowMapper<Employee> {

    @Override
    public Employee mapRow(ResultSet rs, int rowNum) throws SQLException {
        Employee employee = new Employee();

        employee.setEmpId(rs.getInt("emp_id"));
        employee.setEmpName(rs.getString("emp_name"));
        employee.setEmail(rs.getString("email"));
        employee.setRole(rs.getString("role"));
        employee.setActive(rs.getBoolean("is_active"));
        employee.setCreatedAt(rs.getTimestamp("createdAt"));
        employee.setUpdatedAt(rs.getTimestamp("updatedAt"));
        return employee;
    }
}

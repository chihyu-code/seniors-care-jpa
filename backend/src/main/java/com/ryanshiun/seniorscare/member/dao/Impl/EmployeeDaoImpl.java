package com.ryanshiun.seniorscare.member.dao.Impl;

import com.ryanshiun.seniorscare.member.dao.EmployeeDao;
import com.ryanshiun.seniorscare.member.dto.EmployeeQueryParams;
import com.ryanshiun.seniorscare.member.dto.EmployeeRequest;
import com.ryanshiun.seniorscare.member.model.Employee;
import com.ryanshiun.seniorscare.member.rowmapper.EmployeeRowMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class EmployeeDaoImpl implements EmployeeDao {

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    // 增加後台員工
    @Override
    public Integer addEmployee(EmployeeRequest employeeRequest) {
        final String sql = "INSERT INTO employee (emp_name, password, email) VALUES (:empName, :password, :email)";
        Map<String, Object> map = new HashMap<>();
        map.put("empName", employeeRequest.getEmpName());
        map.put("password", employeeRequest.getPassword());
        map.put("email", employeeRequest.getEmail());

        // 儲存資料庫自動生成的 productId
        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedParameterJdbcTemplate.update(sql, new MapSqlParameterSource(map), keyHolder);
        // 返回新的員工 id
        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }

    // 修改員工狀態 By empId
    @Override
    public void toggleEmployeeStatus(int empId, boolean isActive) {
        final String sql = "UPDATE employee SET is_active = :isActive, updatedAt = :updatedAt WHERE emp_id = :empId";
        Map<String, Object> map = new HashMap<>();
        map.put("empId", empId);
        map.put("isActive", isActive);

        // 更新 emp 資料修改時間
        Date now = new Date();
        map.put("updatedAt", now);
        namedParameterJdbcTemplate.update(sql, map);
    }

    // 修改密碼 (尚未實作雜湊密碼)
    @Override
    public Boolean updatePwd(int empId, String newPwd) {
        final String sql = "UPDATE employee SET password = :newPwd, updatedAt = :updatedAt WHERE emp_id = :empId";
        Map<String, Object> map = new HashMap<>();
        map.put("empId", empId);
        map.put("newPwd", newPwd);
        Date now = new Date();
        map.put("updatedAt", now);
        int rowsAffected = namedParameterJdbcTemplate.update(sql, map);
        return rowsAffected > 0;
    }

    // 更新員工資訊 By empId
    @Override
    public void updateEmployee(int empId, EmployeeRequest employeeRequest) {
        final String sql = "UPDATE employee SET emp_name = :empName, email = :email, role = :role, updatedAt = :updatedAt WHERE emp_id = :empId";
        Map<String, Object> map = new HashMap<>();
        map.put("empId", empId);
        map.put("empName", employeeRequest.getEmpName());
        map.put("email", employeeRequest.getEmail());
        map.put("role", employeeRequest.getRole());
        Date now = new Date();
        map.put("updatedAt", now);
        namedParameterJdbcTemplate.update(sql, map);
    }

    // 查詢所有職等
    @Override
    public List<String> getAllRoles() {
        final String sql = "SELECT DISTINCT role FROM employee";
        // 傳入空參數 map，再指定回傳型別
        return namedParameterJdbcTemplate.queryForList(sql, Collections.emptyMap(), String.class);
    }

    // 查詢單一員工資料 By empId
    @Override
    public Employee getEmployeeById(int empId) {
        final String sql = "SELECT emp_id, emp_name, email, role, is_active, createdAt, updatedAt" +
                " FROM employee WHERE emp_id = :empId AND is_active = 1";

        // 放入欲查詢的條件
        Map<String, Object> map = new HashMap<>();
        map.put("empId", empId);

        List<Employee> employeeList = namedParameterJdbcTemplate.query(sql, map, new EmployeeRowMapper());

        // 有查到東西就回傳
        if (!employeeList.isEmpty()) {
            return employeeList.get(0);
        } else {
            return null;
        }
    }

    // 客製化查詢員工 (根據職等、模糊查詢、停權名單等)
    @Override
    public List<Employee> getEmployees(EmployeeQueryParams empQueryParams) {
        String sql = "SELECT emp_id, emp_name, email, role, is_active, createdAt, updatedAt " +
                "FROM employee WHERE 1=1";

        // WHERE 1=1 可以在後面加上許多客製化查詢自由拼接在 SQL 語法
        Map<String, Object> map = new HashMap<>();

        // 有輸入模糊查詢
        if (empQueryParams.getEmpName() != null) {
            sql += " AND emp_name LIKE :empName";
            map.put("empName", "%" +  empQueryParams.getEmpName() + "%");
        }

        // 查詢停權名單 (normal / ban)
        if (empQueryParams.getIsActive() != null) {
            sql += " AND is_active = :status";
            int status = empQueryParams.getIsActive()? 1 : 0;
            map.put("status", status);
        }

        // 預設依照時間和職位排序
        sql += " ORDER BY " +
                "  CASE WHEN role = 'Admin' THEN 0 ELSE 1 END, " +
                "  createdAt DESC";

        return namedParameterJdbcTemplate.query(sql, map, new EmployeeRowMapper());
    }
}
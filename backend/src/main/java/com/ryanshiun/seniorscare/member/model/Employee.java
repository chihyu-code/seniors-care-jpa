package com.ryanshiun.seniorscare.member.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Date;

@Data
public class Employee {
    @JsonProperty("emp_id")
    private Integer empId;
    @JsonProperty("emp_name")
    private String empName;
    private String password;
    private String email;
    private String role;
    @JsonProperty("is_active")
    private boolean isActive;
    private Date createdAt;
    private Date updatedAt;
}

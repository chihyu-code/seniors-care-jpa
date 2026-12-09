package com.ryanshiun.seniorscare.member.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NonNull;

@Data
public class EmployeeRequest {
    @NotNull
    private String empName;

    @NotNull
    private  String email;

    private String password;

    private String role;
}

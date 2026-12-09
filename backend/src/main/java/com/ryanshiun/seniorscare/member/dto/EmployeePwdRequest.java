package com.ryanshiun.seniorscare.member.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EmployeePwdRequest {

    @NotBlank
    private String newPwd;
}

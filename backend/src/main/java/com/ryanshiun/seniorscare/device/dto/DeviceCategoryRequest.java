package com.ryanshiun.seniorscare.device.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用於新增／修改分類的請求物件
 */
@Data
public class DeviceCategoryRequest {
    @NotBlank(message = "分類名稱不可空白")
    @Size(max = 50, message = "名稱最多50字")
    private String name;

    @NotNull(message = "排序不可空白")
    @Min(value = 0, message = "排序不能小於0")
    private Integer pos;
}

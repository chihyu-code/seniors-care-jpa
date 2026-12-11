package com.ryanshiun.seniorscare.device.dto;

import com.ryanshiun.seniorscare.device.model.DeviceCategory;
import lombok.Data;

/**
 * 回傳給前端的分類資料物件
 */
@Data
public class DeviceCategoryResponse {
    private Long id;
    private String name;
    private Integer pos;

    public static DeviceCategoryResponse from(DeviceCategory entity) {
        DeviceCategoryResponse res = new DeviceCategoryResponse();
        res.setId(entity.getId());
        res.setName(entity.getName());
        res.setPos(entity.getPos());
        return res;
    }

}

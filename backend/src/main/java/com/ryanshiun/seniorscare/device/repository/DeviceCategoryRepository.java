package com.ryanshiun.seniorscare.device.repository;

import com.ryanshiun.seniorscare.device.model.DeviceCategory;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceCategoryRepository extends JpaRepository<DeviceCategory, Long> {

    // 依排序由小到大
    List<DeviceCategory> findAllByOrderByPosAsc();

    // 檢查名稱是否存在
    boolean existsByName(String name);
    
}

package com.ryanshiun.seniorscare.device.service;

import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ryanshiun.seniorscare.device.dto.DeviceCategoryRequest;
import com.ryanshiun.seniorscare.device.dto.DeviceCategoryResponse;
import com.ryanshiun.seniorscare.device.model.DeviceCategory;
import com.ryanshiun.seniorscare.device.repository.DeviceCategoryRepository;

import jakarta.transaction.Transactional;

@Service
public class DeviceCategoryService {
    private final DeviceCategoryRepository repository;

    public DeviceCategoryService(DeviceCategoryRepository repository) {
        this.repository = repository;
    }

    // 查詢全部
    @Transactional
    public List<DeviceCategoryResponse> findAll() {
        return repository.findAllByOrderByPosAsc().stream()
            .map(DeviceCategoryResponse::from).collect(Collectors.toList());
    }

    // 用 id 查詢
    @Transactional
    public DeviceCategoryResponse findById(Long id) {
        return DeviceCategoryResponse.from(getEntity(id));
    }

    // 新增
    @Transactional
    public DeviceCategoryResponse save(DeviceCategoryRequest req) {
        if(repository.existsByName(req.getName())) {
            throw new IllegalArgumentException("分類名稱已存在，請重新輸入");
        }
        DeviceCategory entity = new DeviceCategory();
        entity.setName(req.getName());
        entity.setPos(req.getPos());
        return DeviceCategoryResponse.from(repository.save(entity));
    }

    // 修改
    @Transactional
    public DeviceCategoryResponse update(Long id, DeviceCategoryRequest req) {
        DeviceCategory entity = getEntity(id);
        entity.setName(req.getName());
        entity.setPos(req.getPos());
        return DeviceCategoryResponse.from(entity);     // 自動 update
    }

    // 刪除
    @Transactional
    public void delete(Long id) {
        DeviceCategory entity = getEntity(id);
        repository.delete(entity);
    }

    // 找 id，沒找到就丟 exception
    private DeviceCategory getEntity(Long id) {
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("找不到此分類"));
    }
}

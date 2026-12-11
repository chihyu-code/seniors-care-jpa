package com.ryanshiun.seniorscare.device.controller;

import java.util.List;

import com.ryanshiun.seniorscare.device.service.DeviceCategoryService;
import com.ryanshiun.seniorscare.device.dto.DeviceCategoryRequest;
import com.ryanshiun.seniorscare.device.dto.DeviceCategoryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/device-category")
public class DeviceCategoryController {
    private final DeviceCategoryService service;
    public DeviceCategoryController(DeviceCategoryService service) {
        this.service = service;
    }

    // 查詢全部
    @GetMapping
    public List<DeviceCategoryResponse> list() {
        return service.findAll();
    }
    
    // 用 id 查詢
    @GetMapping("/{id}")
    public DeviceCategoryResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    // 新增
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)     // 回傳 201
    public DeviceCategoryResponse create(@Valid @RequestBody DeviceCategoryRequest req) {
        return service.save(req);
    }

    // 修改
    @PutMapping("/{id}")
    public DeviceCategoryResponse edit(@PathVariable Long id, @RequestBody DeviceCategoryRequest req) {
        return service.update(id, req);
    }

    // 刪除
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)      // 回傳 204
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}

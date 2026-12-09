package com.ryanshiun.seniorscare.device.controller;

import com.ryanshiun.seniorscare.device.dto.DeviceRequest;
import com.ryanshiun.seniorscare.device.dto.DeviceResponse;
import com.ryanshiun.seniorscare.device.model.Device;
import com.ryanshiun.seniorscare.device.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin
@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    //取得全部商品，或依 categoryId 查詢
    @GetMapping
    public List<DeviceResponse> getDevices(@RequestParam(required = false) Integer categoryId) {
        if (categoryId != null) {
            // Service 已直接回傳 DTO
            return deviceService.getDevicesByCategoryId(categoryId);
        }
        return deviceService.getAllDevices();
    }

    // 取得單一商品
    @GetMapping("/{id}")
    public DeviceResponse getDevice(@PathVariable Integer id) {
        return deviceService.getDeviceById(id);
    }

    // 新增商品
    @PostMapping
    public Integer addDevice(@RequestBody DeviceRequest request) {
        // 前端送來的是 Request DTO，轉成 Entity
        Device device = toEntity(request);
        return deviceService.addDevice(device);
    }

    // 修改商品
    @PutMapping
    public boolean updateDevice(@RequestBody DeviceRequest request, @RequestParam Integer id) {
        Device device = toEntity(request);
        device.setId(id);
        return deviceService.updateDevice(device);
    }

    // 刪除商品
    @DeleteMapping("/{id}")
    public boolean deleteDevice(@PathVariable Integer id) {
        return deviceService.deleteDeviceById(id);
    }

    // 模糊搜尋
    @GetMapping("/search")
    public List<DeviceResponse> search(@RequestParam String keyword) {
        return deviceService.searchDevicesByName(keyword);
    }

    //查詢總數
    @GetMapping("/count")
    public int count() {
        return deviceService.countDevices();
    }

    // 排序查詢
    @GetMapping("/sort")
    public List<DeviceResponse> getSorted(@RequestParam String sortBy) {
        return deviceService.getAllDevicesSorted(sortBy);
    }

    //分頁查詢
    @GetMapping("/page")
    public List<DeviceResponse> getPaged(@RequestParam int offset, @RequestParam int limit) {
        return deviceService.getDevicesPaged(offset, limit);
    }

    //分頁 + 排序查詢
    @GetMapping("/page-sort")
    public List<DeviceResponse> getPagedSorted(@RequestParam int offset,
                                               @RequestParam int limit,
                                               @RequestParam String sortBy) {
        return deviceService.getDevicesPagedAndSorted(offset, limit, sortBy);
    }

    // 匯入 CSV
    @PostMapping("/import")
    public boolean importCsv(@RequestParam("file") MultipartFile file) {
        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            return deviceService.importDevicesFromCsv(content);
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 匯出 CSV
    @GetMapping("/export")
    public String exportDevicesToCsv() {
        return deviceService.exportDevicesToCsv();
    }

    // ─── 此兩個方法只為了處理 RequestDTO ↔ Entity ───
    private Device toEntity(DeviceRequest req) {
        return Device.builder()
                .id(req.getId())
                .name(req.getName())
                .sku(req.getSku())
                .unitPrice(req.getUnitPrice())
                .inventory(req.getInventory())
                .description(req.getDescription())
                .image(req.getImage())
                .isOnline(req.getIsOnline())
                .categoryId(req.getCategoryId())
                .createdByEmpId(req.getCreatedByEmpId())
                .build();
    }

    /**
     * 批次修改多筆輔具
     * @param requests 要更新的 DeviceRequest DTO 列表
     * @return 全部更新成功回 true，否則 false
     */
    @PutMapping("/batch")
    public boolean batchUpdateDevices(@RequestBody List<DeviceRequest> requests) {
        // 使用 stream 轉成 Entity list
        List<Device> devices = requests.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
        return deviceService.updateDevicesBatch(devices);
    }


    /**
     * 批次刪除多筆輔具
     * @param ids 要刪除的商品 ID 列表
     * @return 全部刪除成功回 true，否則 false
     */
    @DeleteMapping("/batch")
    public boolean batchDeleteDevices(@RequestBody List<Integer> ids) {
        return deviceService.deleteDevicesBatch(ids);
    }

}

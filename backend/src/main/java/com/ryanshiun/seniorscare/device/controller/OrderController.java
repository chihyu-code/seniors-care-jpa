
package com.ryanshiun.seniorscare.device.controller;

import com.ryanshiun.seniorscare.device.dto.OrderRequest;
import com.ryanshiun.seniorscare.device.model.Order;
import com.ryanshiun.seniorscare.device.service.OrderService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 前台訂單接口
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService svc;

    /** 1. 建立訂單 */
    @PostMapping
    public ResponseEntity<?> create(@RequestBody OrderRequest req) {
        String message = svc.createOrder(req);
        // 用 equals 比較字符串内容
        if ("購買成功".equals(message)) {
            return ResponseEntity.ok(message);
        } else {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(message);
        }
    }

    /** 2. 列出某會員所有訂單 */
    @GetMapping
    public ResponseEntity<List<Order>> listByMember(@RequestParam Integer memberId) {
        return ResponseEntity.ok(svc.getOrdersByMember(memberId));
    }

    /** 3. 查詢單筆訂單明細 */
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOne(@PathVariable Integer id) {
        Order o = svc.getOrderById(id);
        return o == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(o);
    }
}

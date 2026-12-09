
package com.ryanshiun.seniorscare.device.service.Impl;
import org.springframework.transaction.annotation.Transactional;
import com.ryanshiun.seniorscare.device.dao.OrderDao;
import com.ryanshiun.seniorscare.device.dto.PaymentUpdateRequest;
import com.ryanshiun.seniorscare.device.dto.StatusUpdateRequest;
import com.ryanshiun.seniorscare.device.dto.OrderRequest;
import com.ryanshiun.seniorscare.device.model.Order;
import com.ryanshiun.seniorscare.device.service.OrderService;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderDao dao;

    /**
     * 建立新訂單
     * 自動產生唯一的訂單編號，格式為 ORD+yyyyMMddHHmmss，
     * 並呼叫 DAO 插入訂單資料
     * @param req 包含建立訂單所需的資料（如購物車 ID、地址 ID 等）
     * @return 新訂單的主鍵 ID
     */
    @Override
    @Transactional
    public String createOrder(OrderRequest req) {
        String no = "ORD" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return dao.createOrder(no, req);
    }

    /**
     * 根據訂單 ID 查詢單筆訂單
     *
     * @param id 訂單主鍵 ID
     * @return 封裝訂單及其明細的 Order 物件；若不存在則回傳 null
     */
    @Override
    public Order getOrderById(Integer id) {
        return dao.findById(id);
    }

    /**
     * 查詢指定會員的所有訂單
     *
     * @param memberId 會員主鍵 ID
     * @return 該會員所有訂單清單（依建立時間排序）
     */
    @Override
    public List<Order> getOrdersByMember(Integer memberId) {
        return dao.findByMember(memberId);
    }

    /**
     * 列出所有訂單，並可依狀態篩選
     *
     * @param status 訂單狀態（如 PENDING、SHIPPED 等）；若為 null 或空字串則不篩選
     * @return 符合條件的訂單清單
     */
    @Override
    public List<Order> listAll(String status) {
        return dao.findAll(status);
    }

    /**
     * 更新訂單狀態
     *
     * @param id  訂單主鍵 ID
     * @param req 包含新狀態的請求物件（StatusUpdateRequest）
     */
    @Override
    public void updateStatus(Integer id, StatusUpdateRequest req) {
        dao.updateStatus(id, req.getStatus());
    }

    /**
     * 更新訂單付款資訊
     *
     * @param id  訂單主鍵 ID
     * @param req 包含付款狀態與金流交易編號的請求物件（PaymentUpdateRequest）
     */
    @Override
    public void updatePayment(Integer id, PaymentUpdateRequest req) {
        dao.updatePayment(id, req.getPaymentStatus(), req.getTransactionNo());
    }
}

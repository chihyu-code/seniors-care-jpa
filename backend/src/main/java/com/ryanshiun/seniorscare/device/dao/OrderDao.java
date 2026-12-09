
package com.ryanshiun.seniorscare.device.dao;

import com.ryanshiun.seniorscare.device.dto.OrderRequest;
import com.ryanshiun.seniorscare.device.model.Order;
import com.ryanshiun.seniorscare.device.model.OrderItem;

import java.util.List;

public interface OrderDao {

    //建立一筆新的訂單
    String createOrder(String orderNo, OrderRequest req);

    // 建立金流方法
    //void creditAuthProcess();

    //根據訂單ID編號 查詢訂單
    Order findById(Integer id);

    //查詢指定會員 memberId 的所有訂單
    List<Order> findByMember(Integer memberId);
    /**
     * 查詢所有訂單，並可依狀態篩選
     *
     * @param status 訂單狀態 (如 PENDING, SHIPPED, COMPLETED)
     * @return 符合狀態條件的訂單清單
     */
    List<Order> findAll(String status);
    /**
     * 更新訂單狀態
     *
     * @param id     訂單 ID
     * @param status 新的訂單狀態 (如 CANCELLED, RETURNED)
     */
    void updateStatus(Integer id, String status);
    /**
     * 更新付款狀態及交易編號
     *
     * @param id            訂單 ID
     * @param paymentStatus 付款狀態 (如 PAID, FAILED)
     * @param txnNo         金流交易編號，用於後續對帳
     */
    void updatePayment(Integer id, String paymentStatus, String txnNo);
    /**
     * 查詢指定訂單的所有明細項目
     *
     * @param orderId 訂單 ID
     * @return 該訂單所有 OrderItem 物件的 List
     */
    List<OrderItem> findItems(Integer orderId);
    // 下訂單後扣商品庫存
    void updateInStock(Integer deviceId);
}

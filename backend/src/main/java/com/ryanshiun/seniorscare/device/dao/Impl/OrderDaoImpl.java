
package com.ryanshiun.seniorscare.device.dao.Impl;

import com.ryanshiun.seniorscare.device.dao.CartDao;
import com.ryanshiun.seniorscare.device.dao.OrderDao;
import com.ryanshiun.seniorscare.device.dto.OrderRequest;
import com.ryanshiun.seniorscare.device.model.Cart;
import com.ryanshiun.seniorscare.device.model.CartItem;
import com.ryanshiun.seniorscare.device.model.Order;
import com.ryanshiun.seniorscare.device.model.OrderItem;
import com.ryanshiun.seniorscare.device.service.DeviceService;
import com.ryanshiun.seniorscare.device.dao.Impl.mapper.OrderItemRowMapper;
import com.ryanshiun.seniorscare.device.dao.Impl.mapper.OrderRowMapper;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class OrderDaoImpl implements OrderDao {
    private final NamedParameterJdbcTemplate jdbc;
    private final CartDao cartDao;  // 注入 CartDao 取得購物車資料
    @Autowired
    private DeviceService deviceService;

    /**
     * 建立訂單及其明細
     *
     * @param orderNo 唯一訂單編號
     * @param req     包含購物車 ID、地址及付款方式等資料的請求物件
     * @return 自動生成的訂單 ID
     */
    @Override
    public String createOrder(String orderNo, OrderRequest req) {
        // 1. 插入 orders 表
        String sql = """
            INSERT INTO orders
              (order_no, member_id, address_id, status, total_amount, payment_method, payment_status, created_at)
            VALUES
              (:orderNo, :memberId, :addressId, :status, :totalAmount, :paymentMethod, :paymentStatus, :createdAt)
            """;
        Cart cart = cartDao.getCartById(req.getCartId());       // 取得購物車 Cart
        Integer memberId = cart.getMemberId();              // 取得 member id
        BigDecimal totalAmount = cartDao.calcTotalAmount(cart);    // 計算購物車總金額
        List<CartItem> cartItems = cartDao.getCartItemsByCartId(cart.getCartId());  // 取得購物車明細

        MapSqlParameterSource p = new MapSqlParameterSource()
                .addValue("orderNo", orderNo)
                .addValue("memberId", memberId)
                .addValue("addressId", req.getAddressId())
                .addValue("status", "PENDING") // 訂單狀態預設為 PENDING
                .addValue("totalAmount", totalAmount)
                .addValue("paymentMethod", req.getPaymentMethod())
                .addValue("paymentStatus", "PENDING") // 付款狀態預設為 PENDING
                .addValue("createdAt", LocalDateTime.now());    // 訂單建立時間
        GeneratedKeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(sql, p, kh); // 執行插入並取得自增主鍵
        Integer orderId = kh.getKey().intValue();   // 取得新訂單的 ID

        // 2. 插入 order_item 明细
        String errorMsg = "";
        String itemSql = """
            INSERT INTO order_item
              (order_id, device_id, unit_price, quantity)
            VALUES
              (:orderId, :deviceId, :unitPrice, :quantity)
            """;
        for (CartItem it : cartItems) {
            // 檢查庫存
            boolean inStock = deviceService.checkInStock(it.getDeviceId(), it.getQuantity());
            if (!inStock) {
                errorMsg = "商品 ID " + it.getDeviceId() + " 庫存不足，無法下訂單。";
                // 若無庫存，先刪除已建立的 order 和 order_item
                jdbc.update("DELETE FROM order_item WHERE order_id = :orderId", Map.of("orderId", orderId));
                jdbc.update("DELETE FROM orders WHERE id = :orderId", Map.of("orderId", orderId));
                break;
            }

            BigDecimal unitPrice = jdbc.queryForObject(
                    "SELECT unit_price FROM device WHERE id=:id",
                    Map.of("id", it.getDeviceId()),
                    BigDecimal.class);
            Map<String,Object> m = new HashMap<>();
            m.put("orderId", orderId);
            m.put("deviceId", it.getDeviceId());
            m.put("unitPrice", unitPrice);
            m.put("quantity", it.getQuantity());
            jdbc.update(itemSql, m);
        }
        if(errorMsg != "") {    // 無庫存就直接回傳錯誤訊息
            return errorMsg;
        }

        // 3. 下訂單後扣商品庫存
        this.updateInStock(orderId);

        // 4. 下完訂單後需移除購物車 member_id 關聯，下一次新增購物車才會是新的購物車
        cartDao.removeCartByMemberId(memberId);

        return "購買成功";
    }

    /**
     * 根據訂單 ID 查詢訂單，並填充明細
     // @param @param id 訂單主鍵
     * @return 包含訂單資料及明細的 Order 物件
     */
    @Override
    public Order findById(Integer id) {
        String sql = "SELECT * FROM orders WHERE id=:id";
        Order o = jdbc.queryForObject(sql, Map.of("id", id), new OrderRowMapper());
        // 填充明细
        o.setItems(findItems(id));
        return o;
    }
    /**
     * 查詢指定會員所有訂單，按建立時間降序排列，並填充每筆訂單的明細
     *
     * @param memberId 會員 ID
     * @return 該會員的訂單列表
     */
    @Override
    public List<Order> findByMember(Integer memberId) {
        String sql = """
            SELECT * FROM orders
            WHERE member_id=:m
            ORDER BY created_at DESC
            """;
        List<Order> orders = jdbc.query(sql, Map.of("m", memberId), new OrderRowMapper());
        for (Order o : orders) {
            // 取得每張訂單的商品明細
            List<OrderItem> orderItems = this.findItems(o.getId());
            o.setItems(orderItems);
        }
        return orders;
    }

    /**
     * 查詢所有訂單或指定狀態的訂單
     *
     * @param status 訂單狀態 (null 表示查詢所有)
     * @return 符合條件的訂單清單
     */
    @Override
    public List<Order> findAll(String status) {
        if (status == null) {
            return jdbc.query("SELECT * FROM orders ORDER BY created_at DESC", Map.of(), new OrderRowMapper());
        }
        return jdbc.query("SELECT * FROM orders WHERE status=:s ORDER BY created_at DESC",
                Map.of("s", status), new OrderRowMapper());
    }


    /**
     * 更新訂單狀態
     *
     * @param id     訂單 ID
     * @param status 新狀態
     */
    @Override
    public void updateStatus(Integer id, String status) {
        jdbc.update(
                "UPDATE orders SET status=:s WHERE id=:i",
                Map.of("s", status, "i", id)
        );
    }

    /**
     * 更新付款狀態與交易編號
     * @param id            訂單 ID
     * @param paymentStatus 付款狀態
     * @param txnNo         交易編號
     */
    @Override
    public void updatePayment(Integer id, String paymentStatus, String txnNo) {
        jdbc.update(
                """
                UPDATE orders
                  SET payment_status=:ps, transaction_no=:tn
                WHERE id=:i
                """,
                Map.of("ps", paymentStatus, "tn", txnNo, "i", id)
        );
    }

    /**
     * 查詢指定訂單的所有明細
     * @param orderId 訂單 ID
     * @return 訂單明細列表
     */
    @Override
    public List<OrderItem> findItems(Integer orderId) {
        return jdbc.query(
                "SELECT * FROM order_item WHERE order_id=:o",
                Map.of("o", orderId),
                new OrderItemRowMapper()
        );
    }

    /**
     * 根據訂單 ID 扣除對應商品的庫存
     * @param orderId 要更新庫存的訂單編號
     */
    @Override
    public void updateInStock(Integer orderId) {
        // 1. 取得訂單明細
        String sql = "select * from order_item where order_id = :orderId";
        Map<String, Object> params = Map.of("orderId", orderId);
        List<Map<String, Object>> orderItems = jdbc.queryForList(sql, params);

        // 2. 逐一扣除商品的庫存
        for (Map<String, Object> item : orderItems) {
            // 取得訂單明細中的商品 ID
            Integer deviceId = (Integer) item.get("device_id");
            // 取得訂單明細中的訂購數量
            Integer quantity = (Integer) item.get("quantity");
            // 準備更新庫存的 SQL 語句
            String updateSql = "UPDATE device SET inventory = inventory - :quantity WHERE id = :deviceId";
            Map<String, Object> updateParams = Map.of(
                    "deviceId", deviceId,  // 商品編號參數
                    "quantity", quantity       // 要扣除的數量參數
            );
            // 執行庫存更新
            jdbc.update(updateSql, updateParams);
        }
    }

}

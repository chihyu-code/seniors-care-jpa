
package com.ryanshiun.seniorscare.device.dao.Impl.mapper;

import com.ryanshiun.seniorscare.device.model.Order;
import com.ryanshiun.seniorscare.device.model.OrderItem;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;

/**
 * OrderRowMapper - 將 SQL 查詢結果映射為 Order 物件
 * 使用 RowMapper 接口，逐一讀取 ResultSet 欄位值，並建立 Order 實例。
 * 預設 items 為空列表，後續由 DAO 層補充明細。
 */
public class OrderRowMapper implements RowMapper<Order> {

    /**
     * 將 ResultSet 的一行資料轉換成 Order 物件
     *
     * @param rs     當前行的 ResultSet
     * @param rowNum 行號
     * @return 對應的 Order 物件
     */
    @Override
    public Order mapRow(ResultSet rs, int rowNum) throws SQLException {
        // 依序從 ResultSet 取得各欄位值
        return new Order(
                rs.getInt("id"),   // 訂單主鍵
                rs.getString("order_no"), // 訂單編號
                rs.getInt("member_id"),   // 會員 ID
                rs.getInt("address_id"),   // 地址 ID
                rs.getString("status"),    // 訂單狀態
                rs.getBigDecimal("total_amount"), // 訂單總金額
                rs.getString("payment_method"),  // 付款方式
                rs.getString("payment_status"),  // 付款狀態
                rs.getString("transaction_no"),  // 金流交易編號
                rs.getTimestamp("paid_at") == null  // 付款時間，可為 null
                        ? null
                        : rs.getTimestamp("paid_at").toLocalDateTime(),// 建立時間
                rs.getTimestamp("created_at").toLocalDateTime(),
                // 這裡補上第 12 個參數

                Collections.<OrderItem>emptyList()
        );
    }
}
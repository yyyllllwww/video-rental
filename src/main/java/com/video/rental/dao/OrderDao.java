package com.video.rental.dao;

import com.video.rental.model.RentalOrder;
import com.video.rental.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单数据访问对象：列表、按设备查询、排期冲突查询、插入、取消。
 * PreparedStatement 参数化查询，Connection/Statement/ResultSet 全部关闭。
 */
public class OrderDao {

    private static final String BASE = "SELECT id,equipment_id,equipment_name,user_name,phone,start_date,end_date,total_price,status FROM rental_order";

    public List<RentalOrder> findAll() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<RentalOrder> list = new ArrayList<RentalOrder>();
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(BASE + " ORDER BY id ASC");
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询订单失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    public List<RentalOrder> findByEquipment(long equipmentId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<RentalOrder> list = new ArrayList<RentalOrder>();
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(BASE + " WHERE equipment_id = ? ORDER BY id ASC");
            ps.setLong(1, equipmentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("按设备查询订单失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    /** 排期冲突：同一设备、未取消的订单，新租期与已有租期有重叠即冲突。 */
    public boolean existsConflict(long equipmentId, Date start, Date end) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT COUNT(*) AS c FROM rental_order "
                    + "WHERE equipment_id = ? AND status = '已预订' "
                    + "AND start_date <= ? AND end_date >= ?");
            ps.setLong(1, equipmentId);
            ps.setDate(2, end);
            ps.setDate(3, start);
            rs = ps.executeQuery();
            return rs.next() && rs.getInt("c") > 0;
        } catch (SQLException e) {
            throw new RuntimeException("检查排期冲突失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    public int insert(RentalOrder o) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("INSERT INTO rental_order(id,equipment_id,equipment_name,user_name,phone,"
                    + "start_date,end_date,total_price,status) VALUES (?,?,?,?,?,?,?,?,?)");
            ps.setLong(1, o.getId());
            ps.setLong(2, o.getEquipmentId());
            ps.setString(3, o.getEquipmentName());
            ps.setString(4, o.getUserName());
            ps.setString(5, o.getPhone());
            ps.setDate(6, Date.valueOf(o.getStartDate()));
            ps.setDate(7, Date.valueOf(o.getEndDate()));
            ps.setBigDecimal(8, BigDecimal.valueOf(o.getTotalPrice()));
            ps.setString(9, o.getStatus());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("创建订单失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    public int cancel(long orderId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("UPDATE rental_order SET status = '已取消' WHERE id = ? AND status = '已预订'");
            ps.setLong(1, orderId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("取消订单失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    public long nextId() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT IFNULL(MAX(id),1000)+1 AS next_id FROM rental_order");
            rs = ps.executeQuery();
            return rs.next() ? rs.getLong("next_id") : 1001L;
        } catch (SQLException e) {
            throw new RuntimeException("生成订单编号失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    private RentalOrder map(ResultSet rs) throws SQLException {
        RentalOrder o = new RentalOrder();
        o.setId(rs.getLong("id"));
        o.setEquipmentId(rs.getLong("equipment_id"));
        o.setEquipmentName(rs.getString("equipment_name"));
        o.setUserName(rs.getString("user_name"));
        o.setPhone(rs.getString("phone"));
        o.setStartDate(rs.getDate("start_date").toLocalDate());
        o.setEndDate(rs.getDate("end_date").toLocalDate());
        o.setTotalPrice(rs.getBigDecimal("total_price").doubleValue());
        o.setStatus(rs.getString("status"));
        return o;
    }
}

package com.video.rental.dao;

import com.video.rental.model.Equipment;
import com.video.rental.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 设备数据访问对象：只负责 SQL 与结果集映射。
 * 使用 PreparedStatement 防止 SQL 注入，所有资源在 finally 中关闭。
 */
public class EquipmentDao {

    private static final String BASE = "SELECT id,name,category,brand,daily_price,status,description,image FROM equipment";

    /** 查询列表：支持分类、关键词、仅看可租、价格排序。 */
    public List<Equipment> findAll(String category, String keyword, boolean availableOnly, String sort) {
        StringBuilder sql = new StringBuilder(BASE).append(" WHERE 1=1");
        List<Object> params = new ArrayList<Object>();
        if (category != null && !category.isEmpty()) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (name LIKE ? OR brand LIKE ? OR description LIKE ?)");
            String like = "%" + keyword + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (availableOnly) {
            sql.append(" AND status = '可租'");
        }
        if ("priceAsc".equals(sort)) {
            sql.append(" ORDER BY daily_price ASC, id ASC");
        } else if ("priceDesc".equals(sort)) {
            sql.append(" ORDER BY daily_price DESC, id ASC");
        } else {
            sql.append(" ORDER BY id ASC");
        }

        List<Equipment> list = new ArrayList<Equipment>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询设备列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    public Equipment findById(long id) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(BASE + " WHERE id = ?");
            ps.setLong(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("查询设备失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    public int insert(Equipment e) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("INSERT INTO equipment(id,name,category,brand,daily_price,status,description,image) "
                    + "VALUES (?,?,?,?,?,?,?,?)");
            ps.setLong(1, e.getId());
            ps.setString(2, e.getName());
            ps.setString(3, e.getCategory());
            ps.setString(4, e.getBrand());
            ps.setBigDecimal(5, java.math.BigDecimal.valueOf(e.getDailyPrice()));
            ps.setString(6, e.getStatus());
            ps.setString(7, e.getDescription());
            ps.setString(8, imageFor(e.getCategory()));
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("新增设备失败", ex);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /** 取下一个设备编号：当前最大值 + 1。 */
    public long nextId() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT IFNULL(MAX(id),100)+1 AS next_id FROM equipment");
            rs = ps.executeQuery();
            return rs.next() ? rs.getLong("next_id") : 101L;
        } catch (SQLException e) {
            throw new RuntimeException("生成设备编号失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    private String imageFor(String category) {
        if ("相机".equals(category)) return "camera.jpg";
        if ("镜头".equals(category)) return "lens.jpg";
        if ("灯光".equals(category)) return "light.jpg";
        if ("收音".equals(category)) return "mic.jpg";
        if ("稳定器".equals(category)) return "gimbal.jpg";
        return "drone.jpg";
    }

    private Equipment map(ResultSet rs) throws SQLException {
        Equipment e = new Equipment();
        e.setId(rs.getLong("id"));
        e.setName(rs.getString("name"));
        e.setCategory(rs.getString("category"));
        e.setBrand(rs.getString("brand"));
        e.setDailyPrice(rs.getBigDecimal("daily_price").doubleValue());
        e.setStatus(rs.getString("status"));
        e.setDescription(rs.getString("description"));
        e.setImage(rs.getString("image"));
        return e;
    }
}

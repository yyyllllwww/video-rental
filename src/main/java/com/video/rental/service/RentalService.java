package com.video.rental.service;

import com.video.rental.dao.EquipmentDao;
import com.video.rental.dao.OrderDao;
import com.video.rental.model.Equipment;
import com.video.rental.model.RentalOrder;

import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 租赁业务服务层：集中业务校验，Controller 只负责取参与转发。
 * 业务规则：维修中不可租、结束日期不早于开始、同一设备租期不可冲突、总价=天数×日租金。
 */
public class RentalService {
    private final EquipmentDao equipmentDao = new EquipmentDao();
    private final OrderDao orderDao = new OrderDao();

    public List<Equipment> listEquipments(String category, String keyword, boolean availableOnly, String sort) {
        return equipmentDao.findAll(category, keyword, availableOnly, sort);
    }

    public Equipment getEquipment(long id) {
        return equipmentDao.findById(id);
    }

    /** 新增设备业务校验：名称与分类不能为空，日租金必须大于 0。 */
    public void addEquipment(String name, String category, String brand, double dailyPrice, String description) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("设备名称不能为空");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("设备分类不能为空");
        }
        if (dailyPrice <= 0) {
            throw new IllegalArgumentException("日租金必须大于 0");
        }
        Equipment e = new Equipment();
        e.setId(equipmentDao.nextId());
        e.setName(name.trim());
        e.setCategory(category.trim());
        e.setBrand(brand == null ? "" : brand.trim());
        e.setDailyPrice(dailyPrice);
        e.setStatus("可租");
        e.setDescription(description == null ? "" : description.trim());
        equipmentDao.insert(e);
    }

    public List<RentalOrder> listOrders() {
        return orderDao.findAll();
    }

    public List<RentalOrder> listOrdersByEquipment(long equipmentId) {
        return orderDao.findByEquipment(equipmentId);
    }

    public boolean hasConflict(long equipmentId, LocalDate start, LocalDate end) {
        return orderDao.existsConflict(equipmentId, Date.valueOf(start), Date.valueOf(end));
    }

    /** 创建订单：先做业务校验，再写入数据库。 */
    public RentalOrder createOrder(long equipmentId, String userName, String phone, LocalDate start, LocalDate end) {
        Equipment e = equipmentDao.findById(equipmentId);
        if (e == null) {
            throw new IllegalArgumentException("设备不存在");
        }
        if ("维修中".equals(e.getStatus())) {
            throw new IllegalArgumentException("该设备正在维修，暂不可租");
        }
        if (userName == null || userName.trim().isEmpty()) {
            throw new IllegalArgumentException("租用人姓名不能为空");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("联系电话不能为空");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("结束日期不能早于开始日期");
        }
        if (hasConflict(equipmentId, start, end)) {
            throw new IllegalArgumentException("该时间段已被预订，请换一个时间段");
        }
        long days = ChronoUnit.DAYS.between(start, end) + 1;

        RentalOrder order = new RentalOrder();
        order.setId(orderDao.nextId());
        order.setEquipmentId(equipmentId);
        order.setEquipmentName(e.getName());
        order.setUserName(userName.trim());
        order.setPhone(phone.trim());
        order.setStartDate(start);
        order.setEndDate(end);
        order.setTotalPrice(days * e.getDailyPrice());
        order.setStatus("已预订");
        orderDao.insert(order);
        return order;
    }

    public boolean cancelOrder(long orderId) {
        return orderDao.cancel(orderId) > 0;
    }
}

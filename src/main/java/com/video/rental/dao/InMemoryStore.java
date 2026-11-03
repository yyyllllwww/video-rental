package com.video.rental.dao;

import com.video.rental.model.Equipment;
import com.video.rental.model.RentalOrder;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 演示用内存数据层：课程项目先跑通业务逻辑，换 MySQL 时只需把这里换成 JDBC 实现，
 * 表结构见 src/main/resources/schema.sql，接口（方法名和语义）保持不变。
 */
public class InMemoryStore {
    private static final InMemoryStore INSTANCE = new InMemoryStore();

    private final ConcurrentHashMap<Long, Equipment> equipments = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, RentalOrder> orders = new ConcurrentHashMap<>();
    private final AtomicLong equipmentSeq = new AtomicLong(100);
    private final AtomicLong orderSeq = new AtomicLong(1000);

    private InMemoryStore() {
        addEquipment("索尼 A7M4 微单相机", "相机", "索尼", 280, "可租", "全画幅微单，适合短视频、访谈拍摄");
        addEquipment("大疆 RS3 稳定器", "稳定器", "大疆", 120, "可租", "三轴手持稳定器，适合跟拍、运镜");
        addEquipment("爱图仕 120D 补光灯", "灯光", "爱图仕", 90, "可租", "120W 影视灯，含柔光罩");
        addEquipment("罗德 VideoMic 指向麦", "收音", "罗德", 60, "可租", "机顶指向麦，适合户外收音");
        addEquipment("索尼 24-70mm F2.8 镜头", "镜头", "索尼", 200, "可租", "标准变焦镜头，适合人像与产品拍摄");
        addEquipment("南光 660 LED 面板灯", "灯光", "南光", 70, "维修中", "双色温面板灯，正在维修，暂不可租");
        addEquipment("大疆 Mini 4 Pro 无人机", "配件", "大疆", 180, "可租", "航拍设备，需遵守当地飞行规定");
        addEquipment("神牛 SL60W 摄影灯", "灯光", "神牛", 50, "可租", "入门影视灯，适合小场景补光");
        addEquipment("佳能 EOS R6 Mark II 相机", "相机", "佳能", 320, "可租", "全画幅相机，视频与照片双修");
        addEquipment("大疆 RS 4 稳定器", "稳定器", "大疆", 150, "可租", "新一代三轴稳定器，承重更强");
        addEquipment("罗德 Wireless GO II 无线麦", "收音", "罗德", 80, "可租", "一拖二无线麦，适合双人访谈");
        addEquipment("索尼 FE 85mm F1.8 人像镜头", "镜头", "索尼", 150, "可租", "人像定焦镜头，虚化自然");
    }

    public static InMemoryStore getInstance() {
        return INSTANCE;
    }

    public List<Equipment> listEquipments(String category, String keyword) {
        return listEquipments(category, keyword, null);
    }

    /** sort: priceAsc 价格从低到高 / priceDesc 价格从高到低 / 其他按编号。 */
    public List<Equipment> listEquipments(String category, String keyword, String sort) {
        java.util.Comparator<Equipment> by = (a, b) -> Long.compare(a.getId(), b.getId());
        if ("priceAsc".equals(sort)) {
            by = (a, b) -> Double.compare(a.getDailyPrice(), b.getDailyPrice());
        } else if ("priceDesc".equals(sort)) {
            by = (a, b) -> Double.compare(b.getDailyPrice(), a.getDailyPrice());
        }
        return equipments.values().stream()
                .filter(e -> category == null || category.isEmpty() || e.getCategory().equals(category))
                .filter(e -> keyword == null || keyword.isEmpty()
                        || e.getName().contains(keyword) || e.getBrand().contains(keyword)
                        || e.getDescription().contains(keyword))
                .sorted(by)
                .collect(Collectors.toList());
    }

    public Equipment getEquipment(long id) {
        return equipments.get(id);
    }

    public Equipment addEquipment(String name, String category, String brand,
                                  double dailyPrice, String status, String description) {
        long id = equipmentSeq.incrementAndGet();
        Equipment e = new Equipment(id, name, category, brand, dailyPrice, status, description);
        // 分类代表实物图：同一分类共用一张图，不是每个具体型号的官方图
        String img = switch (category) {
            case "相机" -> "camera.jpg";
            case "镜头" -> "lens.jpg";
            case "灯光" -> "light.jpg";
            case "收音" -> "mic.jpg";
            case "稳定器" -> "gimbal.jpg";
            default -> "drone.jpg";
        };
        e.setImage(img);
        equipments.put(id, e);
        return e;
    }

    public List<RentalOrder> listOrders() {
        return orders.values().stream()
                .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                .collect(Collectors.toList());
    }

    public List<RentalOrder> listOrdersByEquipment(long equipmentId) {
        return listOrders().stream()
                .filter(o -> o.getEquipmentId() == equipmentId)
                .collect(Collectors.toList());
    }

    /**
     * 排期冲突判断：同一设备、未取消的订单，只要时间段有重叠就冲突。
     * 重叠条件：新开始 &lt; 已有结束 且 已有开始 &lt; 新结束（开始、结束均为包含日期）。
     */
    public boolean hasConflict(long equipmentId, LocalDate start, LocalDate end) {
        return listOrdersByEquipment(equipmentId).stream()
                .filter(o -> !"已取消".equals(o.getStatus()))
                .anyMatch(o -> start.isBefore(o.getEndDate().plusDays(1))
                        && o.getStartDate().isBefore(end.plusDays(1)));
    }

    /** 创建订单：先校验日期和冲突，再按 天数 × 日租金 计算总价。 */
    public RentalOrder createOrder(long equipmentId, String userName, String phone,
                                   LocalDate start, LocalDate end) {
        Equipment e = getEquipment(equipmentId);
        if (e == null) {
            throw new IllegalArgumentException("设备不存在");
        }
        if ("维修中".equals(e.getStatus())) {
            throw new IllegalArgumentException("该设备正在维修，暂不可租");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("结束日期不能早于开始日期");
        }
        if (hasConflict(equipmentId, start, end)) {
            throw new IllegalArgumentException("该时间段已被预订，请换一个时间段");
        }
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        RentalOrder order = new RentalOrder();
        order.setId(orderSeq.incrementAndGet());
        order.setEquipmentId(equipmentId);
        order.setEquipmentName(e.getName());
        order.setUserName(userName);
        order.setPhone(phone);
        order.setStartDate(start);
        order.setEndDate(end);
        order.setTotalPrice(days * e.getDailyPrice());
        order.setStatus("已预订");
        orders.put(order.getId(), order);
        return order;
    }

    public boolean cancelOrder(long orderId) {
        RentalOrder order = orders.get(orderId);
        if (order == null) {
            return false;
        }
        order.setStatus("已取消");
        return true;
    }

    /** 供演示的种子订单，方便打开排期页就能看到一条已占用的时间段。 */
    public List<RentalOrder> seedDemoOrderIfEmpty() {
        if (!orders.isEmpty()) {
            return listOrders();
        }
        LocalDate today = LocalDate.now();
        try {
            createOrder(101, "演示用户", "13800000000", today.plusDays(1), today.plusDays(2));
        } catch (IllegalArgumentException ignored) {
            // 种子数据已存在或冲突时忽略，不影响正常使用
        }
        return listOrders();
    }
}

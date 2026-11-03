package com.video.rental.model;

import java.time.LocalDate;

/** 租赁订单，同时就是一条排期记录：某设备在某段时间被谁租走。 */
public class RentalOrder {
    private long id;
    private long equipmentId;
    private String equipmentName;
    private String userName;
    private String phone;
    private LocalDate startDate;
    private LocalDate endDate;
    private double totalPrice;
    /** 已预订 / 已取消 */
    private String status;

    public RentalOrder() {
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getEquipmentId() { return equipmentId; }
    public void setEquipmentId(long equipmentId) { this.equipmentId = equipmentId; }
    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String equipmentName) { this.equipmentName = equipmentName; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

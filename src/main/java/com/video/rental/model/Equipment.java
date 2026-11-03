package com.video.rental.model;

/** 拍摄设备：相机、镜头、灯光、收音、稳定器、配件等。 */
public class Equipment {
    private long id;
    private String name;
    private String category;
    private String brand;
    private double dailyPrice;
    /** 可租 / 维修中 */
    private String status;
    private String description;
    private String image;

    public Equipment() {
    }

    public Equipment(long id, String name, String category, String brand,
                     double dailyPrice, String status, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.brand = brand;
        this.dailyPrice = dailyPrice;
        this.status = status;
        this.description = description;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public double getDailyPrice() { return dailyPrice; }
    public void setDailyPrice(double dailyPrice) { this.dailyPrice = dailyPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
}

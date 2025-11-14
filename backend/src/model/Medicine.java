package model;


public class Medicine {
    private int id;
    private String name;
    private String unit;
    private BigDecimal price;
    private int stock;
    private int min_stock;
    private String expiry_date;
    private String createdAtMillis;
    private String updatedAtMillis;


    public Medicine(int id, String name, String unit, BigDecimal price, int stock, int min_stock, String expiry_date, String createdAtMillis, String updatedAtMillis) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.price = price;
        this.stock = stock;
        this.min_stock = min_stock;
        this.expiry_date = expiry_date;
        this.createdAtMillis = createdAtMillis;
        this.updatedAtMillis = updatedAtMillis;
    }

    // Getter
    public int getId(){
        return id;
    }

    public String getName(){
        return name;
    }

    public String getUnit(){
        return unit;
    }

    public BigDecimal getPrice(){
        return price;
    }

    public int getStock(){
        return stock;
    }

    public int getMin_stock(){
        return min_stock;
    }

    public String getExpiry_date(){
        return expiry_date;
    }

    public String getCreatedAtMillis(){
        return createdAtMillis;
    }

    public String getUpdatedAtMillis(){
        return updatedAtMillis;
    }

    // Setter
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setMin_stock(int min_stock) {
        this.min_stock = min_stock;
    }

    public void setExpiry_date(String expiry_date) {
        this.expiry_date = expiry_date;
    }

    public void setCreatedAtMillis(String createdAtMillis) {
        this.createdAtMillis = createdAtMillis;
    }

    public void setUpdateAtMillis(String updatedAtMillis) {
        this.updatedAtMillis = updatedAtMillis;
    }
}

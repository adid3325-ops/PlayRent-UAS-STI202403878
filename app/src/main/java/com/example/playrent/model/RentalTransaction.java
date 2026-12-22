package com.example.playrent.model;

public class RentalTransaction {
    private int id;
    private String customerName;
    private String unitCode;
    private String psType;
    private String serviceType;
    private int durationHours;
    private long startTimeMillis;
    private long endTimeMillis;
    private int totalCost;
    private String status;

    public RentalTransaction(int id, String customerName, String unitCode, String psType,
                             String serviceType, int durationHours, long startTimeMillis,
                             long endTimeMillis, int totalCost, String status) {
        this.id = id;
        this.customerName = customerName;
        this.unitCode = unitCode;
        this.psType = psType;
        this.serviceType = serviceType;
        this.durationHours = durationHours;
        this.startTimeMillis = startTimeMillis;
        this.endTimeMillis = endTimeMillis;
        this.totalCost = totalCost;
        this.status = status;
    }

    public int getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getUnitCode() { return unitCode; }
    public String getPsType() { return psType; }
    public String getServiceType() { return serviceType; }
    public int getDurationHours() { return durationHours; }
    public long getStartTimeMillis() { return startTimeMillis; }
    public long getEndTimeMillis() { return endTimeMillis; }
    public int getTotalCost() { return totalCost; }
    public String getStatus() { return status; }
}

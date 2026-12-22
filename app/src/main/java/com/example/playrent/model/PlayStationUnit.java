package com.example.playrent.model;

public class PlayStationUnit {
    private int id;
    private String unitCode;
    private String psType;
    private String status;

    public PlayStationUnit(int id, String unitCode, String psType, String status) {
        this.id = id;
        this.unitCode = unitCode;
        this.psType = psType;
        this.status = status;
    }

    public int getId() { return id; }
    public String getUnitCode() { return unitCode; }
    public String getPsType() { return psType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

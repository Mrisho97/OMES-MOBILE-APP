package com.example.omes;

public class Model {
    String meternumber;
    String token;
    String units;
    String status;
    String time;
    String phone;
    String amount;

    public Model(String meternumber, String token, String units, String status, String time, String phone, String amount) {
        this.meternumber = meternumber;
        this.token = token;
        this.units = units;
        this.status = status;
        this.time = time;
        this.phone = phone;
        this.amount = amount;
    }

    public String getMeternumber() {
        return meternumber;
    }

    public void setMeternumber(String meternumber) {
        this.meternumber = meternumber;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUnits() {
        return units;
    }

    public void setUnits(String units) {
        this.units = units;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }
}
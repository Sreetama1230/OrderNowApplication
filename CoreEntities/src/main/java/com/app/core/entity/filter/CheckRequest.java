package com.app.core.entity.filter;

public class CheckRequest {
    private String key;
    private int capacity;
    private  double refillPerSecond;

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public double getRefillPerSecond() {
        return refillPerSecond;
    }

    public void setRefillPerSecond(double refillPerSecond) {
        this.refillPerSecond = refillPerSecond;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public CheckRequest(String key, int capacity, double refillPerSecond) {
        this.key = key;
        this.capacity = capacity;
        this.refillPerSecond = refillPerSecond;
    }

    public CheckRequest() {
    }
}

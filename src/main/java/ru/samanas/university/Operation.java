package ru.samanas.university;


import java.time.LocalDateTime;

public class Operation {
    private int id;
    private int userId;
    private int operationType;
    private double amount;
    private LocalDateTime createdAt;


    public Operation() {}


    public Operation(int id, int userId, int operationType, double amount, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.operationType = operationType;
        this.amount = amount;
        this.createdAt = createdAt;
    }


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getOperationType() { return operationType; }
    public void setOperationType(int operationType) { this.operationType = operationType; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }


    public String getOperationTypeName() {
        return operationType == 1 ? "DEPOSIT" : "WITHDRAW";
    }
}
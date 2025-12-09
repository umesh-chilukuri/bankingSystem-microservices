package com.example.notificationservice.dto;
public class NotificationRequest {

    private String accountNumber;
    private String type;
    private Double amount;
    private String transactionId;

    public NotificationRequest() {}

    public NotificationRequest(String accountNumber, String type, Double amount, String transactionId) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.transactionId = transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
}
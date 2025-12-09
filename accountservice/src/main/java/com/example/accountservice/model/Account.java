package com.example.accountservice.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Document(collection="accounts")
public class Account {

    @Id
    private String id;
    private String accountNumber;
    private String holderName;
    private Double balance;
    private String status;
    private Instant createdAt;
    private List<String> transactions;

    public Account() {
        this.balance = 0.0;
        this.status = "ACTIVE";
        this.createdAt = Instant.now();
        this.transactions = new ArrayList<>();
    }

    public Account(String accountNumber, String holderName) {
        this();//calls default constructor because we want to initiliaze balance ,status,created at and transactions list with defualt values
        this.accountNumber = accountNumber;
        this.holderName = holderName;
    }



    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public List<String> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<String> transactions) {
        this.transactions = transactions;
    }

    @Override
    public boolean equals(Object obj) {
        if(this == obj) {
            return true;
        }
        if((obj== null)|| (!(obj instanceof Account))){
            return false;
        }
        Account otheraccount=(Account) obj;
        return Objects.equals(getAccountNumber(),otheraccount.getAccountNumber());
    }

    //if we use default hashcode then we if we create two objects with same account number, then they will have different hashcodes and they will treeated as different objects in hash-based collections like HashSet or HashMap.
    public int hashCode(){
        return Objects.hash(getAccountNumber());
    }

    @Override
    public String toString() {
        return "Account{" +
                "id='" + id + '\'' +
                ", accountNumber='" + accountNumber + '\'' +
                ", holderName='" + holderName + '\'' +
                ", balance=" + balance +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                ", transactions=" + transactions +
                '}';
    }
}


package com.ascendcorp.exam.model.dto.inquiry.request;

import java.util.Date;

public class InquiryRequest {
    private String transactionId;
    private Date tranDateTime;
    private String channel;
    private String bankCode;
    private String bankNumber;
    private double amount;
    private String reference1;
    private String reference2;

    public InquiryRequest(String transactionId, Date tranDateTime, String channel, String bankCode, String bankNumber, double amount, String reference1, String reference2) {
        this.transactionId = transactionId;
        this.tranDateTime = tranDateTime;
        this.channel = channel;
        this.bankCode = bankCode;
        this.bankNumber = bankNumber;
        this.amount = amount;
        this.reference1 = reference1;
        this.reference2 = reference2;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public Date getTranDateTime() {
        return tranDateTime;
    }

    public void setTranDateTime(Date tranDateTime) {
        this.tranDateTime = tranDateTime;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getBankCode() {
        return bankCode;
    }

    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }

    public String getBankNumber() {
        return bankNumber;
    }

    public void setBankNumber(String bankNumber) {
        this.bankNumber = bankNumber;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getReference1() {
        return reference1;
    }

    public void setReference1(String reference1) {
        this.reference1 = reference1;
    }

    public String getReference2() {
        return reference2;
    }

    public void setReference2(String reference2) {
        this.reference2 = reference2;
    }

}

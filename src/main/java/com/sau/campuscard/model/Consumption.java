package com.sau.campuscard.model;

public class Consumption {
    private Long id;
    private String cardNo;
    private String studentNo;
    private String studentName;
    private String terminalNo;
    private String merchantName;
    private String location;
    private java.math.BigDecimal amount;
    private String createdAt;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCardNo() { return cardNo; }
    public void setCardNo(String cardNo) { this.cardNo = cardNo; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getTerminalNo() { return terminalNo; }
    public void setTerminalNo(String terminalNo) { this.terminalNo = terminalNo; }
    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public java.math.BigDecimal getAmount() { return amount; }
    public void setAmount(java.math.BigDecimal amount) { this.amount = amount; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}

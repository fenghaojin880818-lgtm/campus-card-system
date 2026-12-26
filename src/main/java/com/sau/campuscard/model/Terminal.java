package com.sau.campuscard.model;

public class Terminal {
    private Long id;
    private String terminalNo;
    private String location;
    private Long merchantId;
    private String merchantName;
    private String status;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTerminalNo() { return terminalNo; }
    public void setTerminalNo(String terminalNo) { this.terminalNo = terminalNo; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Long getMerchantId() { return merchantId; }
    public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }
    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

package com.sau.campuscard.model;

public class Merchant {
    private Long id;
    private String name;
    private String location;
    private String contact;
    private Integer terminalCount;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public Integer getTerminalCount() { return terminalCount; }
    public void setTerminalCount(Integer terminalCount) { this.terminalCount = terminalCount; }
}

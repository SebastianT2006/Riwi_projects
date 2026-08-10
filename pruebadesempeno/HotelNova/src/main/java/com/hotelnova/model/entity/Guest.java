package com.hotelnova.model.entity;

public class Guest {

    private int     id;
    private String  documentId;
    private String  firstName;
    private String  lastName;
    private String  email;
    private String  phone;
    private boolean active;

    public Guest() {}

    public Guest(int id, String documentId, String firstName, String lastName,
                 String email, String phone, boolean active) {
        this.id         = id;
        this.documentId = documentId;
        this.firstName  = firstName;
        this.lastName   = lastName;
        this.email      = email;
        this.phone      = phone;
        this.active     = active;
    }

    // ── Getters ──────────────────────────────────────────────────
    public int     getId()         { return id; }
    public String  getDocumentId() { return documentId; }
    public String  getFirstName()  { return firstName; }
    public String  getLastName()   { return lastName; }
    public String  getFullName()   { return firstName + " " + lastName; }
    public String  getEmail()      { return email; }
    public String  getPhone()      { return phone; }
    public boolean isActive()      { return active; }

    // ── Setters ──────────────────────────────────────────────────
    public void setId(int id)                   { this.id         = id; }
    public void setDocumentId(String documentId){ this.documentId = documentId; }
    public void setFirstName(String firstName)  { this.firstName  = firstName; }
    public void setLastName(String lastName)    { this.lastName   = lastName; }
    public void setEmail(String email)          { this.email      = email; }
    public void setPhone(String phone)          { this.phone      = phone; }
    public void setActive(boolean active)       { this.active     = active; }

    @Override
    public String toString() {
        return String.format("Guest{id=%d, doc='%s', name='%s', email='%s', active=%b}",
                id, documentId, getFullName(), email, active);
    }
}

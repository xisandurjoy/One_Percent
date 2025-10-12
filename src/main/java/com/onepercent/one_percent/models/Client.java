package com.onepercent.one_percent.models;

import javafx.beans.property.*;

public class Client {

    // ---------- Core fields ----------
    private final IntegerProperty id        = new SimpleIntegerProperty(this, "id");
    private final StringProperty  name      = new SimpleStringProperty(this, "name", "");
    private final StringProperty  email     = new SimpleStringProperty(this, "email", "");
    private final StringProperty  phone     = new SimpleStringProperty(this, "phone", "");
    private final StringProperty  company   = new SimpleStringProperty(this, "company", "");
    private final StringProperty  address   = new SimpleStringProperty(this, "address", "");
    private final StringProperty  status    = new SimpleStringProperty(this, "status", "Client");

    // Optional: image path for avatar/logo
    private final StringProperty  imagePath = new SimpleStringProperty(this, "imagePath", null);

    // ---------- Summary numbers (for UI badges) ----------
    private final IntegerProperty activeProjects = new SimpleIntegerProperty(this, "activeProjects", 0);
    private final IntegerProperty pending        = new SimpleIntegerProperty(this, "pending", 0);

    // ---------- Constructors ----------
    public Client() {}

    public Client(int id, String name, String email, String phone,
                  String company, String address, String status) {
        setId(id);
        setName(name);
        setEmail(email);
        setPhone(phone);
        setCompany(company);
        setAddress(address);
        setStatus(status);
    }

    // ---------- id ----------
    public int getId() { return id.get(); }
    public void setId(int value) { id.set(value); }
    public IntegerProperty idProperty() { return id; }

    // ---------- name ----------
    public String getName() { return name.get(); }
    public void setName(String value) { name.set(value); }
    public StringProperty nameProperty() { return name; }

    // ---------- email ----------
    public String getEmail() { return email.get(); }
    public void setEmail(String value) { email.set(value); }
    public StringProperty emailProperty() { return email; }

    // ---------- phone ----------
    public String getPhone() { return phone.get(); }
    public void setPhone(String value) { phone.set(value); }
    public StringProperty phoneProperty() { return phone; }

    // ---------- company ----------
    public String getCompany() { return company.get(); }
    public void setCompany(String value) { company.set(value); }
    public StringProperty companyProperty() { return company; }

    // ---------- address ----------
    public String getAddress() { return address.get(); }
    public void setAddress(String value) { address.set(value); }
    public StringProperty addressProperty() { return address; }

    // ---------- status ----------
    public String getStatus() { return status.get(); }
    public void setStatus(String value) { status.set(value == null || value.isBlank() ? "Client" : value); }
    public StringProperty statusProperty() { return status; }

    // ---------- imagePath ----------
    public String getImagePath() { return imagePath.get(); }
    public void setImagePath(String value) { imagePath.set(value); }
    public StringProperty imagePathProperty() { return imagePath; }

    // ---------- activeProjects ----------
    public int getActiveProjects() { return activeProjects.get(); }
    public void setActiveProjects(int value) { activeProjects.set(value); }
    public IntegerProperty activeProjectsProperty() { return activeProjects; }

    // ---------- pending ----------
    public int getPending() { return pending.get(); }
    public void setPending(int value) { pending.set(value); }
    public IntegerProperty pendingProperty() { return pending; }

    // ---------- convenience ----------
    @Override public String toString() {
        return "Client{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", status='" + getStatus() + '\'' +
                '}';
    }
}

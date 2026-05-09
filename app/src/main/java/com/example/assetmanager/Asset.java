package com.example.assetmanager;

public class Asset {


    private int id;
    private String name;
    private String type;        // "mobilier" or "immobilier"
    private String description;
    private String dateCreated;
    private String dateModified;
    private String dateConsulted;
    private String dateDeleted;

    public Asset() {}

    public Asset(int id, String name, String type, String description,
                 String dateCreated, String dateModified,
                 String dateConsulted, String dateDeleted) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.description = description;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.dateConsulted = dateConsulted;
        this.dateDeleted = dateDeleted;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDateCreated() { return dateCreated; }
    public void setDateCreated(String dateCreated) { this.dateCreated = dateCreated; }

    public String getDateModified() { return dateModified; }
    public void setDateModified(String dateModified) { this.dateModified = dateModified; }

    public String getDateConsulted() { return dateConsulted; }
    public void setDateConsulted(String dateConsulted) { this.dateConsulted = dateConsulted; }

    public String getDateDeleted() { return dateDeleted; }
    public void setDateDeleted(String dateDeleted) { this.dateDeleted = dateDeleted; }
}
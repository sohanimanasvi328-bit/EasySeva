package com.easyseva.model;

public class LocalService {
    private String name;
    private String description;
    private String icon;
    private String location;
    private String id;

    public LocalService(String id ,String name, String description, String icon,String Location){
        this.name=name;
        this.description=description;
        this.icon=icon;
        this.location=Location;
        this.id=id;
    }
    public String getName(){
        return name;
    }
    public String getDescription(){
        return description;
    }
    public String getIcon(){
        return icon;
    }
    public String getLocation() {
        return location;
    }

    public String getId() {
        return id;
    }

}

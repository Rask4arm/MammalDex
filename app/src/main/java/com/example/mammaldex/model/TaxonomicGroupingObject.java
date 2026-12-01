package com.example.mammaldex.model;

public class TaxonomicGroupingObject {
    String name;
    int numberSeen;
    int totalNumber;
    public TaxonomicGroupingObject(String name, int numberSeen, int totalNumber){
        this.name = name;
        this.numberSeen = numberSeen;
        this.totalNumber = totalNumber;
    }

    public String getName() {
        return name;
    }

    public int getNumberSeen() {
        return numberSeen;
    }

    public int getTotalNumber() {
        return totalNumber;
    }
}

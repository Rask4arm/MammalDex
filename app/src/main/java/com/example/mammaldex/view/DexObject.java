package com.example.mammaldex.view;

import com.example.mammaldex.model.database.entities.Species;

/**
 * Create a Dex List Object that would get
 */
public class DexObject {

    private final String dexId;
    private final String dexTitle;
    private final int levelInDex;
    private boolean isExpanded;
    private int numberSeen;
    private int totalNumber;

    private Species speciesObject;

    public DexObject(String dexId, String dexTitle, int levelInDex, boolean isExpanded, int numberSeen, int totalNumber){
        this.dexId = dexId;
        this.dexTitle = dexTitle;
        this.levelInDex = levelInDex;
        this.isExpanded = isExpanded;
        this.numberSeen = numberSeen;
        this.totalNumber = totalNumber;
    }

    /**
     * Setter methods
     */
    public void setExpanded(boolean isExpanded){
        this.isExpanded = isExpanded;
    }

    public void setSpecies(Species species){
        speciesObject = species;
    }

    /**
     * Getter Methods
     */
    public String getDexId(){
        return dexId;
    }

    public String getDexTitle(){
        return dexTitle;
    }

    public int getLevel(){
        return levelInDex;
    }

    public boolean isExpanded(){
        return isExpanded;
    }

    public Species getSpecies(){
        return speciesObject;
    }

    public int getNumberSeen(){
        return numberSeen;
    }

    public int getTotalNumber() {
        return totalNumber;
    }
}

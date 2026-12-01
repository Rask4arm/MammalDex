package com.example.mammaldex.model.database.daos;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.mammaldex.model.database.entities.AlternateSpeciesName;

import java.util.List;

@Dao
public interface AlternateSpeciesNameDao {
    /**
     * Method to insert all the alternateSpeciesNames into the database
     * @param alternateSpeciesNames List of all the alternateSpeciesNames to add
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<AlternateSpeciesName> alternateSpeciesNames);

    /**
     * Method that uses SQL to get all the alternateSpeciesNames from the database
     * @return A list of all the alternateSpeciesNames in the database
     */
    @Query("SELECT * FROM alternate_species_name")
    List<AlternateSpeciesName> getAll();
}


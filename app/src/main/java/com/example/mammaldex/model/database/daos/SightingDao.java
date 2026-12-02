package com.example.mammaldex.model.database.daos;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.mammaldex.model.database.entities.Sighting;

import java.util.List;

@Dao
public interface SightingDao {

    /**
     * Method to insert all the sightings into the database
     * @param sightings List of all the sightings to add
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Sighting> sightings);

    /**
     * Method that uses SQL to get all the sightings from the database
     * @return A list of all the sightings in the database
     */
    @Query("SELECT * FROM sighting")
    List<Sighting> getAll();

    @Query("SELECT * FROM sighting WHERE species_id = :speciesID")
    LiveData<List<Sighting>> getSightingBySpecies(Long speciesID);

    @Query("SELECT * FROM sighting WHERE id = :id")
    Sighting getById(long id);

    @Query("SELECT * FROM sighting WHERE species_id = :speciesId")
    Sighting getBySpeciesId(long speciesId);

    @Query("SELECT * FROM sighting WHERE documentId = :documentId")
    Sighting getByDocumentId(String documentId);

    @Query("INSERT INTO sighting (documentId, species_id, longitude, latitude, sync_status, updated_at)" +
            " VALUES (:documentId, :speciesId, :longitude, :latitude, :syncStatus, :updatedAt)")
    void insert(String documentId, Long speciesId, double longitude, double latitude, String syncStatus, String updatedAt);

    @Query("UPDATE sighting" +
            " SET documentId = :documentId," +
            " species_id = :speciesId," +
            " longitude = :longitude," +
            " latitude = :latitude," +
            " sync_status = :syncStatus," +
            " updated_at = :updatedAt"+
            " WHERE species_id = :speciesId")
    void update(Long speciesId, String documentId, double longitude, double latitude, String syncStatus, String updatedAt);

    /**
     * This method prototype deletes all rows in the "sighting" table.
     */
    @Query("DELETE FROM sighting")
    void deleteAll();
}


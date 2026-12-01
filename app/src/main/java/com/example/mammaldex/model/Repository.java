package com.example.mammaldex.model;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.mammaldex.model.database.daos.SightingDao;
import com.example.mammaldex.model.database.daos.SpeciesDao;
import com.example.mammaldex.model.database.entities.Sighting;
import com.example.mammaldex.model.database.entities.Species;
import com.example.mammaldex.model.database.local.AppDatabase;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository is the middleman between the viewModel and the Dao.
 * Gets LiveData from the DAOs that is dynamically updated whenever the user changes the data
 */
public class Repository {
    private final SpeciesDao speciesDao;
    private final SightingDao sightingDao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Context context;
    public Repository(AppDatabase db, Context context){
        this.speciesDao = db.speciesDao();
        this.context = context.getApplicationContext();
        this.sightingDao = db.sightingDao();
    }

    //Getters and setters
    public List<Species> getAllSpecies() {
        return speciesDao.getAll();
    }

    public LiveData<List<Species>> getAllSpeciesByFamily(String family) {
        return speciesDao.getAllSpeciesByFamily(family);
    }

    public LiveData<List<Species>> getAllSpeciesByGenus(String genus) {
        return speciesDao.getAllSpeciesByGenus(genus);
    }

    public LiveData<List<Species>> getAllSpeciesByOrder(String order) {
        return speciesDao.getAllSpeciesByOrder(order);
    }

    public LiveData<List<TaxonomicGroupingObject>> getDistinctFamiliesInfo(String order) {
        return speciesDao.getDistinctFamiliesByOrderInfo(order);
    }

    public LiveData<List<TaxonomicGroupingObject>> getDistinctGeneraInfo(String family) {
        return speciesDao.getDistinctGeneraByFamilyInfo(family);
    }

    public LiveData<List<TaxonomicGroupingObject>> getDistinctOrdersInfo() {
        return speciesDao.getDistinctOrdersInfo();
    }

    public LiveData<List<String>> getDistinctFamilies(String order) {
        return speciesDao.getDistinctFamiliesByOrder(order);
    }

    public LiveData<List<String>> getDistinctGenera(String family) {
        return speciesDao.getDistinctGeneraByFamily(family);
    }

    public LiveData<List<String>> getDistinctOrders() {
        return speciesDao.getDistinctOrders();
    }

    public LiveData<String> getSpeciesAltName(long speciesID, String searchText) {
        return speciesDao.getSpeciesAltName(speciesID, searchText);
    }

    public LiveData<List<String>> getSpeciesAltName(long speciesID) {
        return speciesDao.getSpeciesAltName(speciesID);
    }
    

    public LiveData<List<Species>> getSpeciesNamesWith(String pattern) {
        return speciesDao.getSpeciesNamesWith(pattern);
    }

    public LiveData<List<Species>> getSortedSpeciesNamesWith(String pattern) {
        return speciesDao.getSortedSpeciesNamesWith(pattern);
    }

    public LiveData<List<Species>> getSortedSpeciesByFamilyWhere(String pattern, String family) {
        return speciesDao.getSortedSpeciesByFamilyWhere(pattern, family);
    }

    public LiveData<List<Species>> getSortedSpeciesByGenusWhere(String pattern, String genus) {
        return speciesDao.getSortedSpeciesByGenusWhere(pattern, genus);
    }

    public LiveData<List<Species>> getSortedSpeciesByOrderWhere(String pattern, String order) {
        return speciesDao.getSortedSpeciesByOrderWhere(pattern, order);
    }
    
    public LiveData<Species> getSpeciesBySciName(String name) {
        return speciesDao.getBySciName(name);
    }

    public LiveData<Species> getSpeciesById(long id){
        return speciesDao.getById(id);
    }

    public void setSeenTrue(String name) {
        executorService.execute(() -> speciesDao.updateSeen(name, 1));
    }

    public void setSeenFalse(String name) {
        executorService.execute(() -> speciesDao.updateSeen(name, 0));
    }

    public void insertSighting(List<Sighting> newSighting){
        executorService.execute(() -> sightingDao.insertAll(newSighting));
    }

    public LiveData<List<Sighting>> getSightingsBySpecies(Long speciesId){
        return  sightingDao.getSightingBySpecies(speciesId);
    }

}

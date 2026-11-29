package com.example.mammaldex.model.database.sync;

import static java.security.AccessController.getContext;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.mammaldex.model.database.daos.SightingDao;
import com.example.mammaldex.model.database.daos.SpeciesDao;
import com.example.mammaldex.model.database.entities.Sighting;
import com.example.mammaldex.model.database.entities.Species;
import com.example.mammaldex.viewModels.Constants;
import com.example.mammaldex.viewModels.PreferenceManager;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class SyncLogic {

    SpeciesDao speciesDao;
    SightingDao sightingDao;
    FirebaseFirestore database;
    PreferenceManager preferenceManager;

    public SyncLogic(Context context){
        this.preferenceManager = new PreferenceManager(context);
    }

    public void syncData() {
        syncSpecies();
        syncSightings();
    }

    /**
     * Function that saves local user species data to the cloud
     */
    public void syncSpecies() {
        List<Species> localSpecies = speciesDao.getAll().getValue();

        for (Species local : localSpecies) {
            // create data map of current species
            Map<String, Object> species = new HashMap<>();
            species.put(Constants.KEY_SPECIES_ID, local.getId());
            species.put(Constants.KEY_SEEN, local.getSeen());
            species.put(Constants.KEY_SYNC_STATUS, "Synced");
            local.setSyncStatus("Synced");
            species.put(Constants.KEY_UPDATED_AT, 0);

            // put data to cloud
            database.collection(Constants.KEY_COLLECTION_USERS)
                    .document(preferenceManager.getString(Constants.KEY_USER_ID))
                    .collection(Constants.KEY_COLLECTION_SPECIES)
                    .document(local.getDocumentId())
                    .set(species)
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            Log.d("Firestore", local.getName()+" synced to cloud");
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.d("Firestore", local.getName()+" failed to sync");
                        }
                    });
        }
    }

    /**
     * Function that saves local sighting user data to the cloud
     */
    public void syncSightings() {
        List<Sighting> localSightings = sightingDao.getAll();

        for (Sighting local : localSightings) {
            // create data map of current species
            Map<String, Object> sighting = new HashMap<>();
            sighting.put(Constants.KEY_SPECIES_ID, local.getSpeciesId());
            sighting.put(Constants.KEY_LONGITUDE, local.getLongitude());
            sighting.put(Constants.KEY_LATITUDE, local.getLatitude());
            sighting.put(Constants.KEY_SYNC_STATUS, "Synced");
            local.setSyncStatus("Synced");
            sighting.put(Constants.KEY_UPDATED_AT, 0);

            // put data to cloud
            database.collection(Constants.KEY_COLLECTION_USERS)
                    .document(preferenceManager.getString(Constants.KEY_USER_ID))
                    .collection(Constants.KEY_COLLECTION_SIGHTINGS)
                    .document(local.getDocumentId())
                    .set(sighting)
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            Log.d("Firestore", local.getSpeciesId()+" synced to cloud");
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.d("Firestore", local.getSpeciesId()+" failed to sync");
                        }
                    });
        }
    }


    /**
     * Function that fetches all cloud data to save into the local dao
     */
    public boolean fetchAllSpecies(){
        AtomicBoolean isSuccessful = new AtomicBoolean(true);

        database.collection(Constants.KEY_COLLECTION_USERS)
                .document(preferenceManager.getString(Constants.KEY_USER_ID))
                .collection(Constants.KEY_COLLECTION_SPECIES)
                .get()
                .addOnCompleteListener( task -> {
                    if(task.isSuccessful() && task.getResult() != null && task.getResult().getDocuments().size() > 0){
                        for(DocumentSnapshot documents : task.getResult()){
                            // grab species from dao and set matching values from database
                            Species species;
                            if(documents.getLong(Constants.KEY_SPECIES_ID) != null){
                                species = speciesDao.getById(documents.getLong(Constants.KEY_SPECIES_ID));
                                // set dao values to cloud values
                                species.setDocumentId(documents.getId());
                                species.setUpdatedAt(documents.getLong(Constants.KEY_UPDATED_AT));
                                species.setSyncStatus(documents.getString(Constants.KEY_SYNC_STATUS));
                                species.setSeen(documents.getLong(Constants.KEY_SEEN));
                            }

                        }
                    } else {
                        isSuccessful.set(false);
                        Log.d("Firebase", "fetchAllSpecies method returned failure");
                    }
                });
        Log.d("Firebase", "fetchAllSpecies completed");
        return isSuccessful.get();
    }

    /**
     * Function that fetches all sightings cloud data to save into the local dao
     */
    public boolean fetchAllSightings(){
        AtomicBoolean isSuccessful = new AtomicBoolean(true);

        database.collection(Constants.KEY_COLLECTION_USERS)
                .document(preferenceManager.getString(Constants.KEY_USER_ID))
                .collection(Constants.KEY_COLLECTION_SIGHTINGS)
                .get()
                .addOnCompleteListener(task -> {
                    if(task.isSuccessful() && task.getResult() != null && task.getResult().getDocuments().size() > 0) {
                        for(DocumentSnapshot document : task.getResult()){
                            Sighting sighting;

                            if(document.getLong(Constants.KEY_SPECIES_ID) != null){
                                //sighting = sightingDao.getById(Constants.KEY_DOCUMENT_ID);
                                //sighting.setDocumentId(document.getId());
                                //sighting.setSyncStatus(document.getString(Constants.KEY_SYNC_STATUS));
                                //sighting.setUpdatedAt(document.getLong(Constants.KEY_UPDATED_AT));
                                //sighting.setSpeciesId(document.getLong(Constants.KEY_SPECIES_ID));
                            }

                            // sighting created
                            // Viggo put in dao?
                        }
                    } else {
                        isSuccessful.set(false);
                    }
                });
        Log.d("Firebase", "fetchAllSightings completed");
        return isSuccessful.get();
    }

    /**
     * A function that fetches the user data from firebase
     * @param email given email from the UI
     * @param pass given password from the UI
     */
    public boolean fetchUserProfile(String email, String pass){
        database = FirebaseFirestore.getInstance();
        AtomicBoolean isSuccessful = new AtomicBoolean(true);

        database.collection(Constants.KEY_COLLECTION_USERS)
                .whereEqualTo(Constants.KEY_EMAIL, email)
                .whereEqualTo(Constants.KEY_PASSWORD, pass)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().getDocuments().size() > 0) {
                        DocumentSnapshot documentSnapshot = task.getResult().getDocuments().get(0);
                        preferenceManager.putBoolean(Constants.KEY_IS_SIGNED_IN, true);
                        preferenceManager.putString(Constants.KEY_USER_ID, documentSnapshot.getId());
                        preferenceManager.putString(Constants.KEY_NAME, documentSnapshot.getString(Constants.KEY_NAME));

                        if(!fetchAllSightings()){
                            isSuccessful.set(false);
                            Log.d("Firebase", "fetchAllSightings failed to complete successfully");
                        }
                        if(!fetchAllSpecies()){
                            isSuccessful.set(false);
                            Log.d("Firebase", "fetchAllSpecies failed to complete successfully");
                        }

                    } else {
                        isSuccessful.set(false);
                        Log.d("Firebase", "fetchUserProfile failed to return successfully");
                    }
                });
        Log.d("Firebase", "fetchUserProfile completed");
        return isSuccessful.get();
    }

    // comment for commit to say file change
}

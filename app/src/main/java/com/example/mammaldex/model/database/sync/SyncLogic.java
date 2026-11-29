package com.example.mammaldex.model.database.sync;

import static java.security.AccessController.getContext;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.mammaldex.model.database.daos.SightingDao;
import com.example.mammaldex.model.database.daos.SpeciesDao;
import com.example.mammaldex.model.database.entities.Sighting;
import com.example.mammaldex.model.database.entities.Species;
import com.example.mammaldex.model.database.local.AppDatabase;
import com.example.mammaldex.viewModels.Constants;
import com.example.mammaldex.viewModels.PreferenceManager;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class SyncLogic {

    SpeciesDao speciesDao;
    SightingDao sightingDao;
    FirebaseFirestore database;
    PreferenceManager preferenceManager;
    AppDatabase appDatabase;

    public SyncLogic(Context context){

        this.preferenceManager = new PreferenceManager(context);
        this.appDatabase = AppDatabase.getInstance(context.getApplicationContext());
        speciesDao = appDatabase.speciesDao();
        sightingDao = appDatabase.sightingDao();
    }

    public boolean syncData() {
        return syncSpecies() && syncSightings();
    }

    /**
     * Function that saves local user species data to the cloud
     */
    public boolean syncSpecies() {
        database = FirebaseFirestore.getInstance();
        Log.d("Firestore", "Species sync started");
        List<Species> localSpecies = speciesDao.getBySeen();
        AtomicBoolean isSuccessful = new AtomicBoolean(false);
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        String currentDate = sdf.format(new Date());

        for (Species local : localSpecies) {
            // create data map of current species
            Map<String, Object> species = new HashMap<>();
            species.put(Constants.KEY_SPECIES_ID, local.getId());
            species.put(Constants.KEY_SEEN, local.getSeen());
            species.put(Constants.KEY_SYNC_STATUS, "Synced");
            species.put(Constants.KEY_UPDATED_AT, currentDate);

            if(local.getDocumentId() != null) {
                // put data to cloud
                database.collection(Constants.KEY_COLLECTION_USERS)
                        .document(preferenceManager.getString(Constants.KEY_USER_ID))
                        .collection(Constants.KEY_COLLECTION_SPECIES)
                        .document(local.getDocumentId())
                        .set(species)
                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                Log.d("Firestore", local.getName() + " synced to cloud");
                                isSuccessful.set(true);
                                local.setSyncStatus("Synced");
                                local.setUpdatedAt(currentDate);
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Log.d("Firestore", local.getName() + " failed to sync");
                                isSuccessful.set(false);
                            }
                        });
            } else {
                database.collection(Constants.KEY_COLLECTION_USERS)
                        .document(preferenceManager.getString(Constants.KEY_USER_ID))
                        .collection(Constants.KEY_COLLECTION_SPECIES)
                        .add(species)
                        .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                            @Override
                            public void onSuccess(DocumentReference documentReference) {
                                Log.d("Firestore", local.getName()+" added to cloud");
                                isSuccessful.set(true);
                                local.setDocumentId(documentReference.getId());
                                local.setSyncStatus("Synced");
                                local.setUpdatedAt(currentDate);
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Log.d("Firestore", local.getName()+" failed to add to cloud");
                                isSuccessful.set(false);
                            }
                        });
            }
        }
        return isSuccessful.get();
    }

    /**
     * Function that saves local sighting user data to the cloud
     */
    public boolean syncSightings() {
        database = FirebaseFirestore.getInstance();
        Log.d("Firestore", "Sighting sync started");
        List<Sighting> localSightings = sightingDao.getAll();
        AtomicBoolean isSuccessful = new AtomicBoolean(false);
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        String currentDate = sdf.format(new Date());

        for (Sighting local : localSightings) {
            // create data map of current species
            Map<String, Object> sighting = new HashMap<>();
            sighting.put(Constants.KEY_SPECIES_ID, local.getSpeciesId());
            sighting.put(Constants.KEY_LONGITUDE, local.getLongitude());
            sighting.put(Constants.KEY_LATITUDE, local.getLatitude());
            sighting.put(Constants.KEY_SYNC_STATUS, "Synced");
            sighting.put(Constants.KEY_UPDATED_AT, currentDate);

            if(local.getDocumentId() != null) {
                // put data to cloud
                database.collection(Constants.KEY_COLLECTION_USERS)
                        .document(preferenceManager.getString(Constants.KEY_USER_ID))
                        .collection(Constants.KEY_COLLECTION_SIGHTINGS)
                        .document(local.getDocumentId())
                        .set(sighting)
                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                Log.d("Firestore", local.getSpeciesId() + " synced to cloud");
                                isSuccessful.set(true);
                                local.setSyncStatus("Synced");
                                local.setUpdatedAt(currentDate);
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Log.d("Firestore", local.getSpeciesId() + " failed to sync");
                                isSuccessful.set(false);
                            }
                        });
            } else {
                database.collection(Constants.KEY_COLLECTION_USERS)
                        .document(preferenceManager.getString(Constants.KEY_USER_ID))
                        .collection(Constants.KEY_COLLECTION_SIGHTINGS)
                        .add(sighting)
                        .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                            @Override
                            public void onSuccess(DocumentReference documentReference) {
                                Log.d("Firestore", local.getSpeciesId()+" added to cloud");
                                isSuccessful.set(true);
                                local.setDocumentId(documentReference.getId());
                                local.setSyncStatus("Synced");
                                local.setUpdatedAt(currentDate);
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Log.d("Firestore", local.getSpeciesId() + " failed to add to cloud");
                                isSuccessful.set(false);
                            }
                        });
            }
        }
        return isSuccessful.get();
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
                                species.setUpdatedAt(documents.getString(Constants.KEY_UPDATED_AT));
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
                                //sighting.setUpdatedAt(document.getString(Constants.KEY_UPDATED_AT));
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

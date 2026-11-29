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
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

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

    public interface SyncCallback {
        void onComplete(boolean success);
    }

    /**
     * Function that saves local user species data to the cloud
     */
    // Add an Executor at the class level
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public boolean syncData(){
        AtomicBoolean isSuccessful = new AtomicBoolean(false);

        syncSpecies(new SyncCallback() {
            @Override
            public void onComplete(boolean success) {
                if(success){
                    isSuccessful.set(true);
                }
            }
        });

        return isSuccessful.get();
    }

    public void syncSpecies(SyncCallback callback) {
        database = FirebaseFirestore.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        String currentDate = sdf.format(new Date());
        String userId = preferenceManager.getString(Constants.KEY_USER_ID);

        // 1. Run Room query on a background thread
        executor.execute(() -> {
            List<Species> localSpecies = speciesDao.getBySeen();

            if (localSpecies.isEmpty()) {
                callback.onComplete(true);
                return;
            }

            // Track how many items are left to sync
            AtomicInteger remaining = new AtomicInteger(localSpecies.size());
            AtomicBoolean allSucceeded = new AtomicBoolean(true);

            for (Species local : localSpecies) {
                Map<String, Object> speciesMap = new HashMap<>();
                speciesMap.put(Constants.KEY_SPECIES_ID, local.getId());
                speciesMap.put(Constants.KEY_SEEN, local.getSeen());
                speciesMap.put(Constants.KEY_SYNC_STATUS, "Synced");
                speciesMap.put(Constants.KEY_UPDATED_AT, currentDate);

                // Determine whether to update existing doc or add new one
                Task<Void> uploadTask;
                if (local.getDocumentId() != null) {
                    uploadTask = database.collection(Constants.KEY_COLLECTION_USERS)
                            .document(userId)
                            .collection(Constants.KEY_COLLECTION_SPECIES)
                            .document(local.getDocumentId())
                            .set(speciesMap);
                } else {
                    DocumentReference newDocRef = database.collection(Constants.KEY_COLLECTION_USERS)
                            .document(userId)
                            .collection(Constants.KEY_COLLECTION_SPECIES)
                            .document(); // Generate ID upfront!

                    local.setDocumentId(newDocRef.getId());
                    uploadTask = newDocRef.set(speciesMap);
                }

                uploadTask.addOnSuccessListener(unused -> {
                    // 2. Save updates back to Room on a background thread
                    executor.execute(() -> {
                        local.setSyncStatus("Synced");
                        local.setUpdatedAt(currentDate);
                        speciesDao.update(local.getId(),
                                    local.getDocumentId(),
                                    local.getSeen(),
                                    local.getSyncStatus(),
                                    local.getUpdatedAt()); // <-- Crucial: actually save to Room!

                        if (remaining.decrementAndGet() == 0) {
                            callback.onComplete(allSucceeded.get());
                        }
                    });
                }).addOnFailureListener(e -> {
                    allSucceeded.set(false);
                    if (remaining.decrementAndGet() == 0) {
                        callback.onComplete(false);
                    }
                });
            }
        });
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
                                sightingDao.getById(local.getId()).setSyncStatus("Synced");
                                sightingDao.getById(local.getId()).setUpdatedAt(currentDate);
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
                                sightingDao.getById(local.getId()).setDocumentId(documentReference.getId());
                                sightingDao.getById(local.getId()).setSyncStatus("Synced");
                                sightingDao.getById(local.getId()).setUpdatedAt(currentDate);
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
    public void fetchAllSpecies(SyncCallback callback){
        database = FirebaseFirestore.getInstance();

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
                        callback.onComplete(true);
                    } else {
                        Log.d("Firebase", "fetchAllSpecies method returned failure");
                        callback.onComplete(false);
                    }
                });
        Log.d("Firebase", "fetchAllSpecies completed");
    }

    /**
     * Function that fetches all sightings cloud data to save into the local dao
     */
    public void fetchAllSightings(SyncCallback callback){
        database = FirebaseFirestore.getInstance();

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
                        callback.onComplete(true);
                    } else {
                        callback.onComplete(false);
                    }
                });
        Log.d("Firebase", "fetchAllSightings completed");
    }

    /**
     * A function that fetches the user data from firebase
     * @param email given email from the UI
     * @param pass given password from the UI
     */
    public void fetchUserProfile(String email, String pass, SyncCallback callback){
        database = FirebaseFirestore.getInstance();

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

                        fetchAllSightings(new SyncCallback() {
                            @Override
                            public void onComplete(boolean success) {
                                if (!success){
                                    Log.d("Firebase", "fetchAllSightings failed to complete successfully");
                                    callback.onComplete(false);
                                    preferenceManager.clear();
                                    return;
                                }
                            }
                        });

                        fetchAllSpecies(new SyncCallback() {
                            @Override
                            public void onComplete(boolean success) {
                                if(!success){
                                    Log.d("Firebase", "fetchAllSpecies failed to complete successfully");
                                    callback.onComplete(false);
                                    preferenceManager.clear();
                                    return;
                                }
                            }
                        });

                        callback.onComplete(true);

                    } else {
                        Log.d("Firebase", "fetchUserProfile failed to return successfully");
                        callback.onComplete(false);
                    }
                });
    }

    // comment for commit to say file change
}

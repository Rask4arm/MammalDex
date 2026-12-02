package com.example.mammaldex.model.database.sync;

import static java.security.AccessController.getContext;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.mammaldex.model.database.daos.SightingDao;
import com.example.mammaldex.model.database.daos.SpeciesDao;
import com.example.mammaldex.model.database.entities.Sighting;
import com.example.mammaldex.model.database.entities.Species;
import com.example.mammaldex.model.database.local.AppDatabase;
import com.example.mammaldex.view.activities.MainActivity;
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
        AtomicBoolean isSuccessful = new AtomicBoolean(true);

        syncSpecies(new SyncCallback() {
            @Override
            public void onComplete(boolean success) {
                if(!success){
                    isSuccessful.set(false);
                }
            }
        });

        syncSightings(new SyncCallback() {
            @Override
            public void onComplete(boolean success) {
                if(!success){
                    isSuccessful.set(false);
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
    public void syncSightings(SyncCallback callback) {
        database = FirebaseFirestore.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        String currentDate = sdf.format(new Date());
        String userId = preferenceManager.getString(Constants.KEY_USER_ID);

        // 1. Run Room query on a background thread
        executor.execute(() -> {
            List<Sighting> localSighting = sightingDao.getAll();

            if (localSighting.isEmpty()) {
                callback.onComplete(true);
                return;
            }

            // Track how many items are left to sync
            AtomicInteger remaining = new AtomicInteger(localSighting.size());
            AtomicBoolean allSucceeded = new AtomicBoolean(true);

            for (Sighting local : localSighting) {
                Map<String, Object> sightingMap = new HashMap<>();
                sightingMap.put(Constants.KEY_SPECIES_ID, local.getSpeciesId());
                sightingMap.put(Constants.KEY_LONGITUDE, local.getLongitude());
                sightingMap.put(Constants.KEY_LATITUDE, local.getLatitude());
                sightingMap.put(Constants.KEY_SYNC_STATUS, "Synced");
                sightingMap.put(Constants.KEY_UPDATED_AT, currentDate);

                // Determine whether to update existing doc or add new one
                Task<Void> uploadTask;
                if (local.getDocumentId() != null) {
                    uploadTask = database.collection(Constants.KEY_COLLECTION_USERS)
                            .document(userId)
                            .collection(Constants.KEY_COLLECTION_SIGHTINGS)
                            .document(local.getDocumentId())
                            .set(sightingMap);
                } else {
                    DocumentReference newDocRef = database.collection(Constants.KEY_COLLECTION_USERS)
                            .document(userId)
                            .collection(Constants.KEY_COLLECTION_SIGHTINGS)
                            .document(); // Generate ID upfront!

                    local.setDocumentId(newDocRef.getId());
                    uploadTask = newDocRef.set(sightingMap);
                }

                uploadTask.addOnSuccessListener(unused -> {
                    // 2. Save updates back to Room on a background thread
                    executor.execute(() -> {
                        local.setSyncStatus("Synced");
                        local.setUpdatedAt(currentDate);
                        sightingDao.update(local.getSpeciesId(),
                                local.getDocumentId(),
                                local.getLongitude(),
                                local.getLatitude(),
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
     * Function that fetches all cloud data to save into the local dao
     */
    public void fetchAllSpecies(SyncCallback callback){
        database = FirebaseFirestore.getInstance();

        database.collection(Constants.KEY_COLLECTION_USERS)
                .document(preferenceManager.getString(Constants.KEY_USER_ID))
                .collection(Constants.KEY_COLLECTION_SPECIES)
                .get()
                .addOnCompleteListener( task -> {
                    if(task.isSuccessful() && task.getResult() != null){
                        if(task.getResult().isEmpty()){
                            callback.onComplete(true);
                            return;
                        }

                        executor.execute(() -> {
                            speciesDao.wipeSeen();
                        });
                        for(DocumentSnapshot documents : task.getResult()){
                            executor.execute(() -> {
                                speciesDao.update(documents.getLong(Constants.KEY_SPECIES_ID),
                                        documents.getId(),
                                        documents.getLong(Constants.KEY_SEEN),
                                        documents.getString(Constants.KEY_SYNC_STATUS),
                                        documents.getString(Constants.KEY_UPDATED_AT));
                            });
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
                    if(task.isSuccessful() && task.getResult() != null) {
                        if(task.getResult().isEmpty()){
                            callback.onComplete(true);
                            return;
                        }

                        executor.execute(() -> {
                            sightingDao.deleteAll();
                        });

                        for(DocumentSnapshot documents : task.getResult()){
                            executor.execute(() -> {
                                Sighting sighting = sightingDao.getByDocumentId(documents.getId());
                                if(sighting != null) {
                                        sightingDao.update(documents.getLong(Constants.KEY_SPECIES_ID),
                                                documents.getId(),
                                                documents.getDouble(Constants.KEY_LONGITUDE),
                                                documents.getDouble(Constants.KEY_LATITUDE),
                                                documents.getString(Constants.KEY_SYNC_STATUS),
                                                documents.getString(Constants.KEY_UPDATED_AT));
                                } else {
                                        sightingDao.insert(documents.getId(),
                                                documents.getLong(Constants.KEY_SPECIES_ID),
                                                documents.getDouble(Constants.KEY_LONGITUDE),
                                                documents.getDouble(Constants.KEY_LATITUDE),
                                                documents.getString(Constants.KEY_SYNC_STATUS),
                                                documents.getString(Constants.KEY_UPDATED_AT));
                                }
                            });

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
                                    preferenceManager.clear();
                                    callback.onComplete(false);
                                    return;
                                }
                            }
                        });

                        fetchAllSpecies(new SyncCallback() {
                            @Override
                            public void onComplete(boolean success) {
                                if(!success){
                                    Log.d("Firebase", "fetchAllSpecies failed to complete successfully");
                                    preferenceManager.clear();
                                    callback.onComplete(false);
                                    return;
                                }
                            }
                        });

                        callback.onComplete(true);

                    } else {
                        Log.d("Firebase", "fetchUserProfile failed to return successfully");
                        preferenceManager.clear();
                        callback.onComplete(false);

                    }
                });
    }

    public void createNewAccount(String email, String password, String name, SyncCallback callback){
        //post to firebase
        database = FirebaseFirestore.getInstance();
        HashMap<String,String> user = new HashMap<>();
        user.put(Constants.KEY_NAME, name);
        user.put(Constants.KEY_EMAIL, email);
        user.put(Constants.KEY_PASSWORD, password);

        database.collection(Constants.KEY_COLLECTION_USERS)
                .add(user)
                .addOnSuccessListener(documentReference -> {
                            preferenceManager.putBoolean(Constants.KEY_IS_SIGNED_IN, true);
                            preferenceManager.putString(Constants.KEY_NAME, name);
                            preferenceManager.putString(Constants.KEY_USER_ID, documentReference.getId());

                            callback.onComplete(true);
                }).addOnFailureListener(exception -> {
                    callback.onComplete(false);
                });
    }
}

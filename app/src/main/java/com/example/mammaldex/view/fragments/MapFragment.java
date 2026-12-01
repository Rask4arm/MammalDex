package com.example.mammaldex.view.fragments;

import androidx.fragment.app.Fragment;

import com.example.mammaldex.MammalDexApp;
import com.example.mammaldex.R;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.mammaldex.model.database.entities.Sighting;
import com.example.mammaldex.model.database.local.AppDatabase;
import com.example.mammaldex.viewModels.SpeciesViewModel;
import com.example.mammaldex.viewModels.SpeciesViewModelFactory;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;


public class MapFragment extends Fragment implements OnMapReadyCallback{


    private SpeciesViewModel viewModel;
    private GoogleMap googleMap;

    // Executes database operations on a background thread.
    private final ExecutorService databaseExecutor =
            Executors.newSingleThreadExecutor();

    public MapFragment(){
        super(R.layout.fragment_map);
    }

    /**
     * Initializes the Google Map.
     *
     * @param view the fragment view
     * @param savedInstanceState previously saved fragment state
     */
    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        //Set the view model to connect to the database
        MammalDexApp app = (MammalDexApp) requireActivity().getApplication();
        viewModel = new ViewModelProvider(this, new SpeciesViewModelFactory(app.getRepository())).get(SpeciesViewModel.class);

        // Find the Google Maps fragment declared in fragment_map.xml.
        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager()
                        .findFragmentById(R.id.map);

        // Request the Google Map.
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    /**
     * Called when Google Maps has finished loading.
     *
     * @param map the Google Map that is ready to use
     */
    @Override
    public void onMapReady(@NonNull GoogleMap map) {

        googleMap = map;

        // Retrieve saved sightings from the database.
        loadSightings();
    }

    /**
     * Loads all saved sightings from Room on a background thread.
     */
    private void loadSightings() {

        // Get the context before starting the background operation.
        Context context = requireContext();

        databaseExecutor.execute(() -> {

            AppDatabase database =
                    AppDatabase.getInstance(context);

            List<Sighting> sightings =
                    database.sightingDao().getAll();

            // Return to the main thread to update the map.
            new Handler(Looper.getMainLooper()).post(() -> {

                if (!isAdded() || googleMap == null) {
                    return;
                }

                displaySightings(sightings);
            });
        });
    }

    /**
     * Adds a marker to the map for every saved sighting.
     *
     * @param sightings list of sightings retrieved from Room
     */
    private void displaySightings(List<Sighting> sightings) {

        if (sightings == null || sightings.isEmpty()) {

            Toast.makeText(requireContext(),
                    "No sightings have been saved yet.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        LatLngBounds.Builder boundsBuilder =
                new LatLngBounds.Builder();

        int markerCount = 0;
        LatLng firstLocation = null;

        // Add a marker for each sighting.
        for (Sighting sighting : sightings) {

            double latitude = sighting.latitude;
            double longitude = sighting.longitude;

            // Skip invalid coordinates.
            if (!Double.isFinite(latitude)
                    || !Double.isFinite(longitude)
                    || latitude < -90 || latitude > 90
                    || longitude < -180 || longitude > 180) {
                continue;
            }

            // Convert coordinates into a Google Maps location.
            LatLng location = new LatLng(latitude, longitude);

            viewModel.getSpeciesById(sighting.speciesId).observe(getViewLifecycleOwner(), species -> {
                if (species != null) {
                    googleMap.addMarker(
                            new MarkerOptions()
                                    .position(location)
                                    .title(species.getName())
                    );
                }
            });

            boundsBuilder.include(location);

            if (firstLocation == null) {
                firstLocation = location;
            }

            markerCount++;
        }

        // Adjust the camera to show the saved sightings.
        if (markerCount == 1) {

            googleMap.moveCamera(
                    CameraUpdateFactory.newLatLngZoom(
                            firstLocation, 12f
                    )
            );

        } else if (markerCount > 1) {

            googleMap.animateCamera(
                    CameraUpdateFactory.newLatLngBounds(
                            boundsBuilder.build(), 100
                    )
            );

        } else {

            Toast.makeText(requireContext(),
                    "No valid sighting coordinates found.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        databaseExecutor.shutdown();
    }
}

package com.example.mammaldex.view.fragments;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.mammaldex.MammalDexApp;
import com.example.mammaldex.R;
import com.example.mammaldex.databinding.FragmentSightingPopupBinding;
import com.example.mammaldex.model.database.entities.Sighting;
import com.example.mammaldex.model.database.entities.Species;
import com.example.mammaldex.viewModels.SpeciesViewModel;
import com.example.mammaldex.viewModels.SpeciesViewModelFactory;
import com.example.mammaldex.model.LocationHelper;
import com.example.mammaldex.model.LocationPreferences;
import com.google.android.gms.common.api.ResolvableApiException;
import androidx.activity.result.IntentSenderRequest;

import java.util.ArrayList;
import java.util.List;
public class SeenSpeciesFragment extends Fragment {

    FragmentSightingPopupBinding binding;

    Species currentSpecies;

    SpeciesViewModel viewModel;
    // Handles retrieving the device's current location.
    private LocationHelper locationHelper;

    // Requests location permissions from the user.
    private ActivityResultLauncher<String[]> locationPermissionLauncher;

    // Displays the device's location settings prompt when necessary.
    private ActivityResultLauncher<IntentSenderRequest> locationSettingsLauncher;


    public SeenSpeciesFragment(Species currentSpecies){
        super(R.layout.fragment_sighting_popup);
        this.currentSpecies = currentSpecies;
    }

    /**
     * Registers the activity launchers used for location permissions
     * and device location settings.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Handles the result of the location permission request.
        locationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                permissions -> {

                    boolean fineLocationGranted =
                            Boolean.TRUE.equals(permissions.get(
                                    Manifest.permission.ACCESS_FINE_LOCATION));

                    boolean coarseLocationGranted =
                            Boolean.TRUE.equals(permissions.get(
                                    Manifest.permission.ACCESS_COARSE_LOCATION));

                    if (fineLocationGranted || coarseLocationGranted) {
                        checkLocationSettings();
                    } else {
                        Toast.makeText(requireContext(),
                                "Location permission denied.",
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Handles the result of the device location settings prompt.
        locationSettingsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartIntentSenderForResult(),
                result -> {

                    if (result.getResultCode() == android.app.Activity.RESULT_OK) {
                        retrieveLocation();
                    } else {
                        Toast.makeText(requireContext(),
                                "Location services were not enabled.",
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    /**
     * This method handles all operations needed for when the fragment is being
     * creating, including initializing the binding variable for UI references.
     * @param inflater The LayoutInflater object that can be used to inflate
     * any views in the fragment,
     * @param container If non-null, this is the parent view that the fragment's
     * UI should be attached to.  The fragment should not add the view itself,
     * but this can be used to generate the LayoutParams of the view.
     * @param savedInstanceState If non-null, this fragment is being re-constructed
     * from a previous saved state as given here.
     *
     * @return the top-layer View of the inflated layout (the outermost element of the
     * associated XML file).
     */
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentSightingPopupBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /**
     * This method handles all operations needed for the fragment to function,
     * including setting class fields, UI listeners, configuring the corresponding
     * view's RecyclerView, and observing all species data in the local database.
     * @param view The View returned by onCreateView().
     * @param savedInstanceState If non-null, this fragment is being re-constructed
     * from a previous saved state as given here.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setListeners();

    }

    /**
     * Creates click listeners to the buttons,
     * also binds the viewmodel with the database
     */
    public void setListeners(){

        MammalDexApp app =
                (MammalDexApp) requireActivity().getApplication();

        viewModel = new ViewModelProvider(
                this,
                new SpeciesViewModelFactory(app.getRepository())
        ).get(SpeciesViewModel.class);

        // Initialize the location helper.
        locationHelper = new LocationHelper(requireContext());

        binding.btnCloseSight.setOnClickListener(view -> {
            closePopup();
        });

        binding.btnAddSighting.setOnClickListener(view -> {
            createSighting();
        });

        // Retrieve the user's location when this button is pressed.
        binding.btnGetLocation.setOnClickListener(view -> {
            useMyLocation();
        });

        binding.getRoot().setOnClickListener(view -> closePopup());
    }

    /**
     * Enables location retrieval and checks whether the app
     * has permission to access the device's location.
     */
    private void useMyLocation() {

        // Enable location retrieval because the user requested it.
        LocationPreferences.setLocationEnabled(requireContext(), true);

        boolean fineLocationGranted =
                ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseLocationGranted =
                ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        // Request permissions if neither permission has been granted.
        if (!fineLocationGranted && !coarseLocationGranted) {

            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });

        } else {
            checkLocationSettings();
        }
    }

    /**
     * Checks whether the device's location settings allow
     * the application to retrieve the current location.
     */
    private void checkLocationSettings() {

        locationHelper.checkLocationSettings()
                .addOnSuccessListener(response -> {

                    // Device location settings are enabled.
                    retrieveLocation();

                })
                .addOnFailureListener(exception -> {

                    // Ask the user to enable location services if possible.
                    if (exception instanceof ResolvableApiException) {

                        ResolvableApiException resolvable =
                                (ResolvableApiException) exception;

                        IntentSenderRequest request =
                                new IntentSenderRequest.Builder(
                                        resolvable.getResolution()
                                ).build();

                        locationSettingsLauncher.launch(request);

                    } else {

                        Toast.makeText(requireContext(),
                                "Unable to enable location services.",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
    /**
     * Retrieves the current device location and fills in
     * the latitude and longitude input fields.
     */
    private void retrieveLocation() {

        locationHelper.getCurrentLocation(
                new LocationHelper.LocationCallback() {

                    @Override
                    public void onLocationReceived(
                            double latitude,
                            double longitude) {

                        if (!isAdded() || binding == null) {
                            return;
                        }

                        // Fill in the existing coordinate input fields.
                        binding.inputLatitude.setText(
                                String.valueOf(latitude)
                        );

                        binding.inputLongitude.setText(
                                String.valueOf(longitude)
                        );

                        Toast.makeText(requireContext(),
                                "Location retrieved successfully!",
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onLocationError(String error) {

                        if (!isAdded()) {
                            return;
                        }

                        Toast.makeText(requireContext(),
                                error,
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    /**
     * Creates a new sighting by user inputs and add it to the database
     */
    public void createSighting(){

        //Create a new sighting object variable
        List<Sighting> sightingList = new ArrayList<>();
        Sighting newSighting;

        Long speciesId = currentSpecies.getId();

        String latitudeText = binding.inputLatitude.getText().toString();
        String longitudeText = binding.inputLongitude.getText().toString();
        double latitude, longitude;

        try{
            latitude = latitudeText.isEmpty() ? 0.0 : Double.parseDouble(latitudeText);
            longitude = longitudeText.isEmpty() ? 0.0 : Double.parseDouble(longitudeText);
        }
        catch (Exception e){
            Toast.makeText(getContext(), "Inputs Invalid, must be decimal!", Toast.LENGTH_SHORT).show();
            return;
        }

        newSighting = new Sighting(speciesId, latitude, longitude);
        sightingList.add(newSighting);

        viewModel.setNewSighting(sightingList);
        viewModel.setSpeciesAsSeen(currentSpecies.getSciName());
        closePopup();
    }

    /**
     * This method closes the filter popup and returns the user to the search page.
     */
    private void closePopup() {
        getParentFragmentManager().popBackStack();
    }
}
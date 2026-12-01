package com.example.mammaldex.view.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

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

import java.util.ArrayList;
import java.util.List;

public class SeenSpeciesFragment extends Fragment {

    FragmentSightingPopupBinding binding;

    Species currentSpecies;

    SpeciesViewModel viewModel;


    public SeenSpeciesFragment(Species currentSpecies){
        super(R.layout.fragment_sighting_popup);
        this.currentSpecies = currentSpecies;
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

        MammalDexApp app = (MammalDexApp) requireActivity().getApplication();
        viewModel = new ViewModelProvider(this, new SpeciesViewModelFactory(app.getRepository())).get(SpeciesViewModel.class);

        binding.btnCloseSight.setOnClickListener(view -> {
            closePopup();
        });

        binding.btnAddSighting.setOnClickListener(view -> {
            createSighting();
        });

        binding.getRoot().setOnClickListener(view -> closePopup());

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

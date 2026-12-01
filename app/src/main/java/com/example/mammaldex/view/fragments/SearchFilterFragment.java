package com.example.mammaldex.view.fragments;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.mammaldex.FilterLevel;
import com.example.mammaldex.MammalDexApp;
import com.example.mammaldex.R;
import com.example.mammaldex.databinding.FragmentSearchFilterBinding;
import com.example.mammaldex.viewModels.SpeciesViewModel;
import com.example.mammaldex.viewModels.SpeciesViewModelFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SearchFilterFragment extends Fragment {

    private FragmentSearchFilterBinding binding;
    private SpeciesViewModel viewModel;
    private static final String NONE = "[none]";

    public SearchFilterFragment() {
        super(R.layout.fragment_search_filter);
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
        binding = FragmentSearchFilterBinding.bind(view);
        hideKeyboard();
        setFields();
        viewModel.clearSelections();    // popup allows starts with [none] for its values
        setListeners();
        observeSpinnerData();
        // Disables spinners until previous filter option is selected
        binding.familySpinner.setEnabled(false);
        binding.genusSpinner.setEnabled(false);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    /**
     * This method sets any needed UI listeners during class instantiation.
     */
    private void setListeners() {
        binding.btnApply.setOnClickListener(this::filterResults);
        binding.btnCloseFilter.setOnClickListener(v -> closePopup());
        binding.getRoot().setOnClickListener(v -> closePopup());
        setOrderSpinnerListener();
        setFamilySpinnerListener();
    }

    /**
     * This method sets the listeners for the order spinner when the
     * user selects an option.
     */
    private void setOrderSpinnerListener() {
        binding.orderSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                boolean hasOrder = position != 0;
                viewModel.setSelectedFamily("");   // a new order invalidates the family
                viewModel.setSelectedOrder(hasOrder ? parent.getItemAtPosition(position).toString() : "");
                binding.familySpinner.setEnabled(hasOrder);
                binding.genusSpinner.setEnabled(false);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    /**
     * This method sets the listeners for the family spinner when the
     * user selects an option.
     */
    private void setFamilySpinnerListener() {
        binding.familySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                boolean hasFamily = position != 0;
                viewModel.setSelectedFamily(hasFamily ? parent.getItemAtPosition(position).toString() : "");
                binding.genusSpinner.setEnabled(hasFamily);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    /**
     * This method sets any uninstantiated class fields during class instantiation.
     */
    private void setFields() {
        MammalDexApp app = (MammalDexApp) requireActivity().getApplication();
        viewModel = new ViewModelProvider(requireParentFragment(),
                new SpeciesViewModelFactory(app.getRepository())).get(SpeciesViewModel.class);
    }

    /**
     * This method closes the filter popup and returns the user to the search page.
     */
    private void closePopup() {
        getParentFragmentManager().popBackStack();
    }

    /**
     * This method
     * @param view the View object (Apply Filter button)
     */
    private void filterResults(View view) {
        // Sets the selected filter options
        String order  = binding.orderSpinner.getSelectedItem().toString();
        String family = binding.familySpinner.getSelectedItem().toString();
        String genus  = binding.genusSpinner.getSelectedItem().toString();
        // Filters search results by lowest filter category
        if (order.equals(NONE)) {      // Filters are empty
            viewModel.setFilter("", FilterLevel.NONE);
        }
        // Order must have a non-empty value
        else if (family.equals(NONE)) {
            viewModel.setFilter(order, FilterLevel.ORDER);
        }
        // Family must have a non-empty value
        else if (genus.equals(NONE)) {
            viewModel.setFilter(family, FilterLevel.FAMILY);
        }
        // Genus must have a non-empty value
        else {
            viewModel.setFilter(genus, FilterLevel.GENUS);
        }
        closePopup();
    }

    /**
     * This method hides the device's on-screen keyboard if it is
     * already active.
     */
    private void hideKeyboard() {
        View focused = requireActivity().getCurrentFocus();
        if (focused == null) {
            focused = requireView();
        }
        InputMethodManager imm = (InputMethodManager)
                requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
        focused.clearFocus();
    }

    /**
     * This method observes the data needed for each filter spinners and calls a setter
     * method for populating the spinners with appropriate options based on what filters
     * the user previously selected.
     */
    private void observeSpinnerData() {
        viewModel.getDistinctOrders().observe(getViewLifecycleOwner(),
                orders -> setSpinnerOptions(binding.orderSpinner, orders));
        viewModel.getFamilyOptions().observe(getViewLifecycleOwner(),
                families -> setSpinnerOptions(binding.familySpinner, families));
        viewModel.getGenusOptions().observe(getViewLifecycleOwner(),
                genera -> setSpinnerOptions(binding.genusSpinner, genera));
    }

    /**
     * This method populated a specified filter spinner with options that align with the
     * user's previously selected options.
     * @param spinner the targeted spinner to populate with options
     * @param data a LiveData object containing the appropriate options for the spinner
     *             based on the previously selected filter options
     */
    private void setSpinnerOptions(Spinner spinner, List<String> data) {
        if (data == null) {
            return;
        }
        // A copy of the LiveData so it is not mutated
        List<String> options = new ArrayList<>(data);
        // Alphabetically sorts options and places a reset (none) option as the first item
        options.sort(Comparator.naturalOrder());
        options.add(0, NONE);
        // Configures and sets the spinner's adapter
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

}

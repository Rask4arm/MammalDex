package com.example.mammaldex.view.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.mammaldex.MammalDexApp;
import com.example.mammaldex.R;
import com.example.mammaldex.databinding.FragmentSearchFilterBinding;
import com.example.mammaldex.viewModels.SpeciesViewModel;
import com.example.mammaldex.viewModels.SpeciesViewModelFactory;

import java.util.Comparator;

public class SearchFilterFragment extends Fragment {

    private FragmentSearchFilterBinding binding;
    private String familySelected;
    private String genusSelected;
    private String orderSelected;
    private SpeciesViewModel viewModel;

    public SearchFilterFragment() {
        super(R.layout.fragment_search_filter); // your filter XML's filename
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
        setFields();
        setListeners();
        populateOrderSpinner();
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
        setOrderSpinnerListener();
        setFamilySpinnerListener();
        setGenusSpinnerListener();
    }

    /**
     * This method sets the selection listeners for the family spinner during the
     * fragment's instantiation.
     */
    private void setFamilySpinnerListener() {
        binding.familySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                familySelected = parent.getItemAtPosition(position).toString();
                populateGenusSpinner(familySelected);
                if (position != 0) {
                    binding.genusSpinner.setEnabled(true);
                } else {
                    binding.genusSpinner.setEnabled(false);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });
    }

    /**
     * This method sets the selection listeners for the genus spinner during the
     * fragment's instantiation.
     */
    private void setGenusSpinnerListener() {
        binding.genusSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                genusSelected = parent.getItemAtPosition(position).toString();
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });
    }

    /**
     * This method sets the selection listeners for the order spinner during the
     * fragment's instantiation.
     */
    private void setOrderSpinnerListener() {
        binding.orderSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                orderSelected = parent.getItemAtPosition(position).toString();
                populateFamilySpinner(orderSelected);
                if (position != 0) {
                    binding.familySpinner.setEnabled(true);
                } else {
                    binding.familySpinner.setEnabled(false);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });
    }

    /**
     * This method sets any uninstantiated class fields during class instantiation.
     */
    private void setFields() {
        MammalDexApp app = (MammalDexApp) requireActivity().getApplication();
        viewModel = new ViewModelProvider(this, new SpeciesViewModelFactory(app.getRepository())).get(SpeciesViewModel.class);
    }

    /**
     * This method closes the filter popup and returns the user to the search page.
     */
    private void closePopup() {
        getParentFragmentManager().popBackStack();
    }

    /**
     * 
     */
    private void disableDropdown() {

    }

    /**
     *
     * @param view
     */
    private void filterResults(View view) {
        // Sets the selected filter options
        String orderText = (String) binding.orderSpinner.getSelectedItem();
        String familyText = (String) binding.familySpinner.getSelectedItem();
        String genusText = (String) binding.genusSpinner.getSelectedItem();
        // Filters search results by lowest filter category
        if (orderText.isEmpty()) {      // Filters are empty
            viewModel.setFilter("");
        } else if (familyText.isEmpty()) {      // Order must have a non-empty value
            viewModel.setFilter(orderText);
        } else if (genusText.isEmpty()) {       // Family must have a non-empty value
            viewModel.setFilter(familyText);
        } else {                                // Genus must have a non-empty value
            viewModel.setFilter(genusText);
        }
        closePopup();
    }

    /**
     * This method populates the genus dropdown with all the genera that belong
     * to the selected order. The options are displayed in alphabetical order.
     * @param orderSelected the previously selected order
     */
    private void populateFamilySpinner(String orderSelected) {
        viewModel.getDistinctFamiliesByOrder(orderSelected).observe(getViewLifecycleOwner(), families -> {
            if (families == null) {
                return;
            }
            // Sorts orders alphabetically and configures the spinner's adapter
            families.sort(Comparator.naturalOrder());
            families.add(0, "[none]");
            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    families);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.familySpinner.setAdapter(spinnerAdapter);
        });
    }

    /**
     * This method populates the genus dropdown with all the genera that belong
     * to the selected family. The options are displayed in alphabetical order.
     * @param familySelected the previously selected family
     */
    private void populateGenusSpinner(String familySelected) {
        viewModel.getDistinctGeneraByFamily(familySelected).observe(getViewLifecycleOwner(), genera -> {
            if (genera == null) {
                return;
            }
            // Sorts orders alphabetically and configures the spinner's adapter
            genera.sort(Comparator.naturalOrder());
            genera.add(0, "[none]");
            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    genera);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.genusSpinner.setAdapter(spinnerAdapter);
        });
    }

    /**
     * This method populates the order dropdown with all distinct orders in
     * alphabetical order.
     */
    private void populateOrderSpinner() {
        viewModel.getDistinctOrders().observe(getViewLifecycleOwner(), orders -> {
            if (orders == null) {
                return;
            }
            // Sorts orders alphabetically and configures the spinner's adapter
            orders.sort(Comparator.naturalOrder());
            orders.add(0, "[none]");
            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    orders);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.orderSpinner.setAdapter(spinnerAdapter);
        });
    }

}

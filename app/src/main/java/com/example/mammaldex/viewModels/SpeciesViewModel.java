package com.example.mammaldex.viewModels;

import android.util.Pair;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.mammaldex.FilterLevel;
import com.example.mammaldex.model.Repository;
import com.example.mammaldex.model.TaxonomicGroupingObject;
import com.example.mammaldex.model.database.entities.Sighting;
import com.example.mammaldex.model.database.entities.Species;

import java.util.ArrayList;
import java.util.List;

public class SpeciesViewModel extends ViewModel {
    private final Repository repository;
    private final LiveData<List<Species>> species;
    private FilterLevel filterLevel;
    private final MutableLiveData<String> search = new MutableLiveData<>("");
    private final MediatorLiveData<Pair<String, String>> filteredSearch = new MediatorLiveData<>();
    private final MutableLiveData<String> filterText = new MutableLiveData<>("");
    private final MutableLiveData<String> selectedOrder = new MutableLiveData<>("");
    private final MutableLiveData<String> selectedFamily = new MutableLiveData<>("");
    private final LiveData<List<String>> familyOptions;
    private final LiveData<List<String>> genusOptions;

    private final MediatorLiveData<Pair<String, String>> combinedFilter = new MediatorLiveData<>();

    /**
     * This constructor sets the repository and creates an observer
     * that checks for changes in the search or filters. If it finds a search it
     * gets the species in the MammalDex database that contain
     * the passed string pattern. It checks the available scientific (Latin),
     * common, and other names to ensure a complete search.
     * @param repository The repository for the app
     */
    public SpeciesViewModel(Repository repository){
        this.repository = repository;
        // Sets a listener for the family options in the filter popup
        familyOptions = Transformations.switchMap(selectedOrder, order ->
                (order == null || order.isEmpty())
                        ? new MutableLiveData<>(new ArrayList<>())
                        : repository.getDistinctFamilies(order));
        // Sets a listener for the genus options in the filter popup
        genusOptions = Transformations.switchMap(selectedFamily, family ->
                (family == null || family.isEmpty())
                        ? new MutableLiveData<>(new ArrayList<>())
                        : repository.getDistinctGenera(family));
        // Initializes filtered search criteria before assigning listener
        filteredSearch.setValue(new Pair<>("", ""));
        filteredSearch.addSource(filterText, f ->
                filteredSearch.setValue(new Pair<>(search.getValue(), f)));
        filteredSearch.addSource(search, s ->
                filteredSearch.setValue(new Pair<>(s, filterText.getValue())));
        // Sets the listener for assigning the species field based on the user's selected filter options
        this.species = Transformations.switchMap(
                filteredSearch,
                combined -> {  // If no filter option(s) is selected
                    String searchText = combined.first;
                    String filterText = combined.second;
                    if (filterText == null || filterText.isEmpty()) {
                        if (searchText == null || searchText.trim().isEmpty()) {
                            return repository.getSortedSpeciesNamesWith("");
                        } else {
                            return repository.getSortedSpeciesNamesWith(searchText);
                        }
                    } else {    // at least one filter option is selected
                        if (filterLevel == FilterLevel.ORDER) {
                            if (searchText == null || searchText.trim().isEmpty()) {
                                return repository.getSortedSpeciesByOrderWhere("", filterText);
                            } else {
                                return repository.getSortedSpeciesByOrderWhere(searchText, filterText);
                            }
                        } else if (filterLevel == FilterLevel.FAMILY) {
                            if (searchText == null || searchText.trim().isEmpty()) {
                                return repository.getSortedSpeciesByFamilyWhere("", filterText);
                            } else {
                                return repository.getSortedSpeciesByFamilyWhere(searchText, filterText);
                            }
                        } else if (filterLevel == FilterLevel.GENUS) {
                            if (searchText == null || searchText.trim().isEmpty()) {
                                return repository.getSortedSpeciesByGenusWhere("", filterText);
                            } else {
                                return repository.getSortedSpeciesByGenusWhere(searchText, filterText);
                            }
                        } else {
                            return repository.getSortedSpeciesNamesWith("");
                        }
                    }
                }
        );
    }

    /**
     * This method resets the order and family selections when the
     * filter popup window is created.
     */
    public void clearSelections() {
        selectedOrder.setValue("");
        selectedFamily.setValue("");
    }

    /**
     * This method gets all species of a given genus from the local database through
     * the application's data repository.
     * @param genus a String representing the target genus
     * @return a LiveData object with a list of species of the given genus.
     */
    public LiveData<List<Species>> getAllSpeciesByGenus(String genus) {
        return repository.getAllSpeciesByGenus(genus);
    }

    /**
     * This method gets all the unique family names in the local database from the
     * species table with the given order.
     * @param order the target order for families to belong to.
     * @return a LiveData object with a list of all unique family names as strings
     * with the specified order.
     */
    public LiveData<List<TaxonomicGroupingObject>> getDistinctFamiliesInfo(String order) {
        return repository.getDistinctFamiliesInfo(order);
    }

    /**
     * This method gets all the unique genera names in the local database from the
     * species table with the given family.
     * @param family the target order for families to belong to.
     * @return a LiveData object with a list of all unique family names as strings
     * with the specified family.
     */
    public LiveData<List<TaxonomicGroupingObject>> getDistinctGeneraInfo(String family) {
        return repository.getDistinctGeneraInfo(family);
    }

    /**
     * This method gets all unique orders for the species from the local database
     * through the application's data repository.
     * @return a LiveData object with a list of orders names as strings.
     */
    public LiveData<List<TaxonomicGroupingObject>> getDistinctOrdersInfo() {
        return repository.getDistinctOrdersInfo();
    }

    /**
     * This method gets all unique orders for the species from the local database
     * through the application's data repository.
     * @return a LiveData object with a list of orders names as strings.
     */
    public LiveData<List<String>> getDistinctOrders() {
        return repository.getDistinctOrders();
    }

    /**
     * This method gets the species that should be displayed from
     * the MammalDex database.
     * @return a LiveData list of all the species in the database
     */
    public LiveData<List<Species>> getDisplayedSpecies() {
        return species;
    }

    /**
     * This method gets all Alternate species names in the database by ID
     * @param speciesID the long variable to use to search for all names with the ID
     * @return A LiveData string list of alternate names of the species.
     */
    public LiveData<List<String>> getSpeciesAltName(long speciesID) {
        return repository.getSpeciesAltName(speciesID);
    }

    /**
     * This method gets LiveData sorted list of species with common, scientific, and alternative names
     * that include the passed string pattern. The species are alphabetically sorted within name
     * categories, and are displayed in the order: common, scientific, alternative.
     * @param pattern the substring being searched for
     * @return a LiveData object with a sorted list of Species that have names that match the pattern
     */
    public LiveData<List<Species>> getSortedSpeciesNamesWith(String pattern) {
        return repository.getSortedSpeciesNamesWith(pattern);
    }

    /**
     * This method prototype filters all species that include the user's inputted String
     * in the search bar, such that it may be an exact match or a substring for available
     * mammals. The rows are sorted alphabetically within name categories (tiers 0, 1, 2)
     * and ordered by name, sci_name, alternate_species_names, with all results having
     * the specified family.
     * @param pattern the user's String input in the search bar
     * @param family the selected family as a search filter
     * @return a LiveData container with the results of the search
     */
    public LiveData<List<Species>> getSortedSpeciesNamesByFamilyWhere(String pattern, String family) {
        return repository.getSortedSpeciesByGenusWhere(pattern, family);
    }

    /**
     * This method prototype filters all species that include the user's inputted String
     * in the search bar, such that it may be an exact match or a substring for available
     * mammals. The rows are sorted alphabetically within name categories (tiers 0, 1, 2)
     * and ordered by name, sci_name, alternate_species_names, with all results having
     * the specified genus.
     * @param pattern the user's String input in the search bar
     * @param genus the selected genus as a search filter
     * @return a LiveData container with the results of the search
     */
    public LiveData<List<Species>> getSortedSpeciesNamesByGenusWhere(String pattern, String genus) {
        return repository.getSortedSpeciesByGenusWhere(pattern, genus);
    }

    /**
     * This method prototype filters all species that include the user's inputted String
     * in the search bar, such that it may be an exact match or a substring for available
     * mammals. The rows are sorted alphabetically within name categories (tiers 0, 1, 2)
     * and ordered by name, sci_name, alternate_species_names, with all results having
     * the specified order.
     * @param pattern the user's String input in the search bar
     * @param order the selected order as a search filter
     * @return a LiveData container with the results of the search
     */
    public LiveData<List<Species>> getSortedSpeciesNamesByOrderWhere(String pattern, String order) {
        return repository.getSortedSpeciesByGenusWhere(pattern, order);
    }

    public LiveData<List<String>> getFamilyOptions() {
        return familyOptions;
    }

    public LiveData<List<String>> getGenusOptions() {
        return genusOptions;
    }

    /**
     * This method gets a LiveData of the species that has the scientific name given
     * @param pattern the scientific name being searched for
     * @return a LiveData object with a list of Species that have names that match the pattern
     */
    public LiveData<Species> getSpeciesBySciName(String pattern) {
        return repository.getSpeciesBySciName(pattern);
    }

    /**
     * This method gets a LiveData of the species that has the id given
     * @param id the substring being searched for
     * @return a LiveData object with a list of Species that have names that match the pattern
     */
    public LiveData<Species> getSpeciesById(long id) {
        return repository.getSpeciesById(id);
    }

    public LiveData<List<Sighting>> getSpeciesSightings(Long speciesId){
        return repository.getSightingsBySpecies(speciesId);
    }

    /**
     * Changes the string in the search mutable data so
     * @param searchText the text that you want to search for
     */
    public void setSearchText(String searchText) {
        search.setValue(searchText);
    }

    /**
     * This method sets the information for the current filter in the
     * view model's fields.
     * @param filterText the literal, lowercase text of the applied filter
     * @param filterLevel the level of the filter (NONE, ORDER, FAMILY, GENUS)
     */
    public void setFilter(String filterText, FilterLevel filterLevel) {
        this.filterLevel = filterLevel;
        this.filterText.setValue(filterText);
    }

    public void setSelectedOrder(String order) {
        selectedOrder.setValue(order);
    }

    public void setSelectedFamily(String family) {
        selectedFamily.setValue(family);
    }

    /**
     * This method sets a given species as scene.
     * @param sci_name the species's scientific (Latin) name
     */
    public void setSpeciesAsSeen(String sci_name) {
        repository.setSeenTrue(sci_name);
    }

    /**
     * This method sets a given species as not seen.
     * @param sci_name the species's scientific (Latin) name
     */
    public void setSpeciesAsNotSeen(String sci_name) {
        repository.setSeenFalse(sci_name);
    }

    public void setNewSighting(List<Sighting> newSighting){
        repository.insertSighting(newSighting);
    }

}

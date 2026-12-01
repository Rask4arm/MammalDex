package com.example.mammaldex.view;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mammaldex.databinding.SightedItemBinding;
import com.example.mammaldex.model.database.entities.Sighting;

import java.util.ArrayList;
import java.util.List;

public class SightedViewAdapter extends RecyclerView.Adapter<SightedViewAdapter.SightViewHolder> {

    public List<Sighting> sightingList = new ArrayList<>();

    /**
     * Connects the binding onto the Sighting Item
     * @param parent   The ViewGroup into which the new View will be added after it is bound to
     *                 an adapter position.
     * @param viewType The view type of the new View.
     * @return
     */
    @NonNull
    @Override
    public SightViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        //Create a View binding to the DexItem
        SightedItemBinding binding = SightedItemBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );

        return new SightViewHolder(binding);
    }

    /**
     * Inserts data onto the sighted item for the recycler view
     * @param holder   The ViewHolder which should be updated to represent the contents of the
     *                 item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull SightViewHolder holder, int position) {

        //Get current sighting information
        Sighting currentSighting = sightingList.get(position);

        String numberList = "#" + (position + 1);

        String sightCords = String.valueOf(currentSighting.getLatitude() +" "+ currentSighting.getLongitude());

        holder.binding.sightedNumber.setText(numberList);
        holder.binding.sightedLocation.setText(sightCords);
    }

    @Override
    public int getItemCount() {
        return sightingList.size();
    }

    /**
     * Set the list of sightings so UI elements can be created in the Recycler View
     * @param speciesSightings
     */
    public void setSightings(List<Sighting> speciesSightings){

        sightingList.clear();
        sightingList.addAll(speciesSightings);
        notifyDataSetChanged();

    }

    /**
     * An class object that represents the sighted item. Connect the binding onto the view holder.
     */
    public static class SightViewHolder extends RecyclerView.ViewHolder{

        private final SightedItemBinding binding;

        public SightViewHolder(@NonNull SightedItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }



}

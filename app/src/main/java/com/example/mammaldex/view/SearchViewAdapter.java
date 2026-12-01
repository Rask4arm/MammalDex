package com.example.mammaldex.view;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mammaldex.R;
import com.example.mammaldex.model.database.entities.Species;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * TODO : Add comments clarifying what this class does
 */
public class SearchViewAdapter extends RecyclerView.Adapter<SearchViewAdapter.SpeciesViewHolder> {

    private final List<Species> species = new ArrayList<>();
    private final OnItemClickListener listener;
    private final OnAddButtonClickListener addListener;
    private final OnRemoveButtonClickListener removeListener;

    /**
     * Add a listener to the view adapter to allow fragment switch
     * @param listener The function to activate a Click Listener
     */
    public SearchViewAdapter(OnItemClickListener listener,
                             OnAddButtonClickListener addListener,
                             OnRemoveButtonClickListener removeListener) {
        this.listener = listener;
        this.addListener = addListener;
        this.removeListener = removeListener;
    }

    /**
     * Listener interface for handling clicks on species items.
     */
    public interface OnItemClickListener {
        void onItemClick(Species species);
    }

    public interface OnAddButtonClickListener {
        void onButtonClick(Species species);
    }

    public interface OnRemoveButtonClickListener {
        void onButtonClick(Species species);
    }


    /**
     * TODO : Add Javadoc
     * @param parent   The ViewGroup into which the new View will be added after it is bound to
     *                 an adapter position.
     * @param viewType The view type of the new View.
     * @return
     */
    @NonNull
    @Override
    public SpeciesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.species_item, parent, false);

        return new SpeciesViewHolder(view);
    }

    /**
     * Sets the species info to the species card
     * @param holder   The ViewHolder which should be updated to represent the contents of the
     *                 item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull SpeciesViewHolder holder, int position) {

        //Get species info
        Species currentSpecies = species.get(position);

        //Get the current stoke color for the mammaldex
        int strokeColor = ContextCompat.getColor(holder.mammalCard.getContext(), R.color.black);

        //Bind listeners to the add/remoce icon
        holder.bind(currentSpecies, addListener);
        holder.bind(currentSpecies, removeListener);

        //Set the species name and scientific name
        holder.textViewName.setText(currentSpecies.getName());
        holder.textViewSciName.setText(currentSpecies.getSciName());

        holder.imageViewSightAdd.setVisibility(View.VISIBLE);
        holder.imageViewSightRemove.setVisibility(View.INVISIBLE);
        holder.mammalCard.setStrokeColor(strokeColor);
        holder.mammalCard.setStrokeWidth((int) dpToPx(4f, holder.mammalCard.getContext()));

        if (currentSpecies.getSeen() == 1) {
            //sets stroke outline to green and wider;
            strokeColor = ContextCompat.getColor(holder.mammalCard.getContext(), R.color.highlight_green);
            holder.mammalCard.setStrokeColor(strokeColor);
            holder.mammalCard.setStrokeWidth((int) dpToPx(5f, holder.mammalCard.getContext()));;

            //replaces plus-button with minus-button
            holder.imageViewSightAdd.setVisibility(View.INVISIBLE);
            holder.imageViewSightRemove.setVisibility(View.VISIBLE);
            System.out.println(" ");
        }

        String endUrl = capitalize(currentSpecies.getSciName());
        // Define your Image URL or Resource
        String imageUrl = "file:///android_asset/downloaded_images/" + endUrl + ".jpg";

        //Set the species wikipedia link
        holder.wikiIconImg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try{
                    Intent wikiIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(currentSpecies.getWikiLink()));
                    view.getContext().startActivity(wikiIntent);
                } catch (Exception e) {
                    Toast.makeText(view.getContext(), "Failed to load link", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Load the image with Glide
        Glide.with(holder.itemView.getContext())
                .load(imageUrl)
                .fallback(R.drawable.image_no_mammal)
                .placeholder(R.drawable.image_no_mammal)
                .into(holder.imageViewSpecies);

        //Add a Click Listener to the species Image view to open Species Page
        holder.imageViewSpecies.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try{
                    listener.onItemClick(currentSpecies);

                } catch (Exception e) {
                    Toast.makeText(view.getContext(), "Failed to load species page", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return species.size();
    }

    /**
     * TODO : Add Javadoc
     * @param newSpecies
     */
    public void setSpecies(List<Species> newSpecies) {
        species.clear();
        species.addAll(newSpecies);
        notifyDataSetChanged();
    }

    /**
     * The Object that contains the species info on the Search Page
     */
    static class SpeciesViewHolder extends RecyclerView.ViewHolder {

        MaterialCardView mammalCard;
        ImageView imageViewSpecies;
        ImageView imageViewSightAdd;
        ImageView imageViewSightRemove;
        TextView textViewName;
        TextView textViewSciName;
        ImageView wikiIconImg;

        /**
         * TODO : Add Javadoc
         * @param itemView
         */
        public SpeciesViewHolder(@NonNull View itemView) {
            super(itemView);
            mammalCard = itemView.findViewById(R.id.mammalCard);
            imageViewSpecies = itemView.findViewById(R.id.mammalImageView);
            imageViewSightAdd = itemView.findViewById(R.id.mammalSightAdd);
            imageViewSightRemove = itemView.findViewById(R.id.mammalSightRemove);
            textViewName = itemView.findViewById(R.id.mammalName);
            textViewSciName = itemView.findViewById(R.id.mammalSciName);
            wikiIconImg = itemView.findViewById(R.id.mammalWikiLink);
        }

        public void bind(Species species, OnAddButtonClickListener listener) {

            imageViewSightAdd.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onButtonClick(species);
                }
            });
        }

        public void bind(Species species, OnRemoveButtonClickListener listener) {

            imageViewSightRemove.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onButtonClick(species);
                }
            });
        }
    }

    /**
     * Helper Function to capitalize a string
     * @param input A string that is being capitalized
     * @return The input capitalized
     */
    public static String capitalize(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        return input.substring(0, 1).toUpperCase() + input.substring(1);
    }

    /**
     * Helper function that converts a DP number into pixels
     * @param neededDp A float that represents the target dp
     * @param context the context of the view
     * @return A float of pixels that represents the dp
     */
    public static float dpToPx(Float neededDp, Context context){
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, neededDp,
                context.getResources().getDisplayMetrics());
    }
}

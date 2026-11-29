package com.example.mammaldex.view.fragments;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.mammaldex.R;

import com.example.mammaldex.databinding.FragmentProfileBinding;
import com.example.mammaldex.view.activities.AboutUsActivity;
import com.example.mammaldex.view.activities.AcknowledgementsActivity;
import com.example.mammaldex.view.activities.LoginActivity;
import com.example.mammaldex.viewModels.Constants;
import com.example.mammaldex.viewModels.PreferenceManager;

/**
 * This class handles the logic needed for the Profile page.
 */
public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private PreferenceManager preferenceManager;

    public ProfileFragment(){
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentProfileBinding.bind(view);
        preferenceManager = new PreferenceManager(getContext().getApplicationContext());
        binding.usernameTextView.setText(preferenceManager.getString(Constants.KEY_NAME));
        setListeners();
    }

    /**
     * Releases the binding so the view hierarchy can be garbage collected.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    /**
     *
     */
    private void setListeners() {
       // Listeners for all buttons
       binding.ackBtn.setOnClickListener(v -> openActivity(AcknowledgementsActivity.class));
       binding.aboutUsBtn.setOnClickListener(v -> openActivity(AboutUsActivity.class));
       binding.resyncBtn.setOnClickListener(v -> resyncData());
       binding.logoutBtn.setOnClickListener(v -> {
           preferenceManager.clear();
           Log.d("INFO", "User Logout");
           Toast.makeText(getContext().getApplicationContext(), "Goodbye", Toast.LENGTH_SHORT).show();
           openActivity(LoginActivity.class);
       });
    }


    /**
     *
     * @param destination
     */
    private void openActivity(Class<? extends Activity> destination) {
        startActivity(new Intent(requireContext(), destination));
    }

    /**
     * TODO : Javadoc
     */
    private void resyncData() {
        Log.d("INFO", "Resync Button Pressed");
    }

}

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
import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.ListenableWorker;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.example.mammaldex.R;

import com.example.mammaldex.databinding.FragmentProfileBinding;
import com.example.mammaldex.model.database.sync.SyncScheduler;
import com.example.mammaldex.model.database.sync.SyncWorker;
import com.example.mammaldex.view.activities.AboutUsActivity;
import com.example.mammaldex.view.activities.AcknowledgementsActivity;
import com.example.mammaldex.view.activities.LoginActivity;
import com.example.mammaldex.viewModels.Constants;
import com.example.mammaldex.viewModels.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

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
        //Constraint that sets it so code can only run when connected to network.
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        //One non-repeating request to run SyncWorker when constraint is met.
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(SyncWorker.class)
                .setConstraints(constraints)
                .build();
        Log.d("INFO", "Resync request created");
        //Puts the request in the que with the name "FirebaseSync".
        //If there is already something in que with that name it keeps the original.
        WorkManager workManager = WorkManager.getInstance(getContext().getApplicationContext());
        workManager.enqueueUniqueWork("FirebaseSync", ExistingWorkPolicy.REPLACE, request);
        Log.d("INFO", "Resynce request enqueued");

        workManager.getWorkInfoByIdLiveData(request.getId())
                .observe(getViewLifecycleOwner(), workInfo -> {
                    if (workInfo != null && workInfo.getState().isFinished()) {

                        if (workInfo.getState() == WorkInfo.State.SUCCEEDED) {
                            // Extract the output data
                            String result = workInfo.getOutputData().toString();

                            // Update your UI safely on the main thread
                            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                            String currentDate = sdf.format(new Date());
                            binding.dateSynced.setText(currentDate);
                            Log.d("INFO", "Resync Completed");
                        } else if (workInfo.getState() == WorkInfo.State.FAILED) {
                            binding.dateSynced.setText("Sync Failed");
                            Log.d("INFO", "Resync Failed");
                        }
                    }
                });

    }

}

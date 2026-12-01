package com.example.mammaldex.view.activities;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Patterns;
import android.util.TypedValue;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mammaldex.TriState;
import com.example.mammaldex.databinding.ActivityLoginBinding;
import com.example.mammaldex.model.Repository;
import com.example.mammaldex.model.database.entities.Sighting;
import com.example.mammaldex.model.database.entities.Species;
import com.example.mammaldex.model.database.sync.SyncLogic;
import com.example.mammaldex.model.database.sync.SyncScheduler;
import com.example.mammaldex.viewModels.Constants;
import com.example.mammaldex.viewModels.PreferenceManager;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private PreferenceManager preferenceManager;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        preferenceManager = new PreferenceManager(getApplicationContext());
        if(preferenceManager.getBoolean(Constants.KEY_IS_SIGNED_IN)){
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
        setListeners();
    }

    /**
     * Sets listeners for both the Login button and the create account text
     */
    private void setListeners() {
        binding.textCreateNewAccount.setOnClickListener(v ->
                startActivity(new Intent(getApplicationContext(), CreateAccountActivity.class)));
        binding.buttonLogin.setOnClickListener(v -> {
            if(isValidCredentialsFormat()){
                signIn();
            }
        });
    }

    /**
     * This method highlights the passed EditText field red, green, or its default
     * color depending on the validity of the input.
     * @param inputField the EditText field to be highlighted
     * @param isValid the status of the input's validity (TRUE, FALSE, UNKNOWN)
     */
    private void highlightInputField(EditText inputField, TriState isValid) {
        // Gets the GradientDrawable of the EditText element to change the
        Drawable background = inputField.getBackground();
        if (background instanceof GradientDrawable) {
            GradientDrawable gradient = (GradientDrawable) background.mutate();
            int strokePx = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 2,
                    inputField.getResources().getDisplayMetrics());
            // Colors based on the credential being valid; default is the original border color
            int color = Color.argb(255, 90, 125, 86);
            if (isValid == TriState.TRUE) {
                color = Color.argb(255, 58, 255, 36);
            } else if (isValid == TriState.FALSE) {
                color = Color.argb(255, 255, 117, 117);
            }
            gradient.setStroke(strokePx, color);
        }
    }

    /**
     * This method validates that all the user's inputted credentials are valid
     *      before confirming them with the database's stored credentials.
     * @return a boolean representing if the user's entered credentials have
     *         valid formats
     */
    private boolean isValidCredentialsFormat() {
        String emailTrimmed = binding.inputEmail.getText().toString().trim();
        String passwordTrimmed = binding.inputPassword.getText().toString().trim();
        return isValidEmail(emailTrimmed) && isValidPassword(passwordTrimmed);
    }
  
  
    private void signIn() {
        loading(true);

        SyncLogic logic = new SyncLogic(getApplicationContext());

        logic.fetchUserProfile(binding.inputEmail.getText().toString(), binding.inputPassword.getText().toString(), new SyncLogic.SyncCallback() {
            @Override
            public void onComplete(boolean success) {
                if(success){
                    highlightInputField(binding.inputEmail, TriState.TRUE);
                    highlightInputField(binding.inputPassword, TriState.TRUE);
                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    SyncScheduler.schedulePeriodicSync(getApplicationContext());
                    startActivity(intent);
                } else {
                    loading(false);
                    highlightInputField(binding.inputEmail, TriState.FALSE);
                    highlightInputField(binding.inputPassword, TriState.FALSE);
                    showToast("Unable to sign in. Please check your email and password.");
                }
            }
        });

    }
 

    /**
     * This method validates that the user entered a validly formatted email address.
     * @param emailTrimmed a String to check for a valid format
     * @return a boolean representing if the inputted email is formatted correctly
     */
    private Boolean isValidEmail(String emailTrimmed) {
        if (emailTrimmed.isEmpty()) {
            highlightInputField(binding.inputEmail, TriState.FALSE);
            showToast("Please Enter Your Email");
            return false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(emailTrimmed).matches()) {
            highlightInputField(binding.inputEmail, TriState.FALSE);
            showToast("Please Enter A Valid Email Address");
            return false;
        }
        return true;
    }

    /**
     * This method validates that the user entered a validly formatted email address.
     * @param passwordTrimmed a String to check for a valid format
     * @return a boolean representing if the inputted email is formatted correctly
     */
    private Boolean isValidPassword(String passwordTrimmed) {
        if (passwordTrimmed.isEmpty()) {
            highlightInputField(binding.inputEmail, TriState.UNKNOWN);
            highlightInputField(binding.inputPassword, TriState.FALSE);
            showToast("Please Enter Your Password");
            return false;
        }
        return true;
    }

    /**
     * Changes the view between the login button and a loading bar
     * @param isLoading if the view is loading
     */
    private void loading(Boolean isLoading){
        if(isLoading){
            binding.buttonLogin.setVisibility(View.INVISIBLE);
            binding.progressBar.setVisibility(View.VISIBLE);
        } else {
            binding.progressBar.setVisibility(View.INVISIBLE);
            binding.buttonLogin.setVisibility(View.VISIBLE);
        }
    }


    /**
     * Creates and shows a toast message based on the message given
     * @param message the string message to display
     */
    private void showToast(String message){
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }
}

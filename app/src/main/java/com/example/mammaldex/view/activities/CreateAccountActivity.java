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
import com.example.mammaldex.databinding.ActivityCreateAccountBinding;
import com.example.mammaldex.viewModels.Constants;
import com.example.mammaldex.viewModels.PreferenceManager;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;

public class CreateAccountActivity extends AppCompatActivity {
    private ActivityCreateAccountBinding binding;
    private PreferenceManager preferenceManager;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityCreateAccountBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        preferenceManager = new PreferenceManager(getApplicationContext());
        setListeners();
    }

    /**
     * Sets listeners for both the Sign Up button, the sign in text, and the image view
     */
    private void setListeners() {
        binding.textLogin.setOnClickListener(v -> onBackPressed());
        binding.buttonSignUp.setOnClickListener(v ->{
            if(isValidDetails()){
                signUp();
            }
        });

    }

    /**
     * This method checks for the minimum required amount of lowercase letters
     *      in the user's inputted password.
     * @param password the user's inputted password
     * @return a boolean indicating if the user entered the minimum number of
     *         lowercase letters
     */
    private boolean checkForLowercase(String password) {
        int count = 0;
        // Scans the inputted password for lowercase letters
        for (int i = 0; i < password.length(); i++) {
            if (Character.isLowerCase(password.charAt(i))) {
                count++;
            }
        }
        return count >= 4;
    }

    /**
     * This method checks for the minimum required amount of digits in the user's
     *      inputted password.
     * @param password the user's inputted password
     * @return a boolean indicating if the user entered the minimum number of digits
     */
    private boolean checkForDigit(String password) {
        int count = 0;
        // Scans the inputted password for lowercase letters
        for (int i = 0; i < password.length(); i++) {
            if (Character.isDigit(password.charAt(i))) {
                count++;
            }
        }
        return count >= 2;
    }

    /**
     * This method checks for the minimum required amount of special characters in
     *      the user's inputted password.
     * @param password the user's inputted password
     * @return a boolean indicating if the user entered the minimum number of
     *         special characters
     */
    private boolean checkForSpecialChar(String password) {
        int count = 0;
        // Scans the inputted password for lowercase letters
        for (int i = 0; i < password.length() ; i++) {
            if (!Character.isLetterOrDigit(password.charAt(i))) {
                count++;
            }
        }
        return count >= 2;
    }

    /**
     * This method checks for the minimum required amount of uppercase letters
     *      in the user's inputted password.
     * @param password the user's inputted password
     * @return a boolean indicating if the user entered the minimum number of
     *         uppercase letters
     */
    private boolean checkForUppercase(String password) {
        int count = 0;
        // Scans the inputted password for lowercase letters
        for (int i = 0; i < password.length(); i++) {
            if (Character.isUpperCase(password.charAt(i))) {
                count++;
            }
        }
        return count >= 2;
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
     * This method validates that all the user's inputted account details are valid
     *      before the application attempts to create a new account with them.
     * @return a boolean representing if the user's entered account details have
     *         valid formats
     */
    private Boolean isValidDetails() {
        String nameTrimmed = binding.inputName.getText().toString().trim();
        String emailTrimmed = binding.inputEmail.getText().toString().trim();
        String passwordTrimmed = binding.inputPassword.getText().toString().trim();
        String confirmPasswordTrimmed = binding.inputConfirmPassword.getText().toString().trim();

        // Checks all requirements for account details and returns the result
        return isValidName(nameTrimmed)
                && isValidEmail(emailTrimmed)
                && isValidPassword(passwordTrimmed)
                && isValidPasswordMatch(passwordTrimmed, confirmPasswordTrimmed);
    }

    /**
     * This method validates that the user's inputted first name is validly formatted.
     * @param nameTrimmed a String to check for a valid format
     * @return a boolean representing if the inputted first name is formatted correctly
     */
    private Boolean isValidName(String nameTrimmed) {
        if (nameTrimmed.isEmpty()) {
            highlightInputField(binding.inputName, TriState.FALSE);
            showToast("Please Enter Your Name");
            return false;
        } else if (nameTrimmed.length() > 45) {
            highlightInputField(binding.inputName, TriState.FALSE);
            showToast("Name must not exceed 45 characters");
            return false;
        }
        return true;
    }


    /**
     * This method validates that the user entered a validly formatted email address.
     * @param emailTrimmed the email to check for a valid format
     * @return a boolean representing if the inputted email is formatted correctly
     */
    private Boolean isValidEmail(String emailTrimmed) {
        highlightInputField(binding.inputName, TriState.UNKNOWN);
        if (emailTrimmed.isEmpty()) {
            highlightInputField(binding.inputEmail, TriState.FALSE);
            showToast("Please Enter Your Email");
            return false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(emailTrimmed).matches()) {
            highlightInputField(binding.inputEmail, TriState.FALSE);
            showToast("Please Enter A Valid Email");
            return false;
        } else if (emailTrimmed.length() > 254) {
            highlightInputField(binding.inputEmail, TriState.FALSE);
            showToast("Email must not exceed 254 characters");
            return false;
        }
        return true;
    }

    /**
     * This method validates that the user entered a validly formatted email address.
     * @param passwordTrimmed the email to check for a valid format
     * @return a boolean representing if the inputted email is formatted correctly
     */
    private Boolean isValidPassword(String passwordTrimmed) {
        highlightInputField(binding.inputEmail, TriState.UNKNOWN);
        if (passwordTrimmed.isEmpty()) {
            highlightInputField(binding.inputPassword, TriState.FALSE);
            showToast("Please Enter A Password");
            return false;
        } else if (!checkForUppercase(passwordTrimmed)) {
            highlightInputField(binding.inputPassword, TriState.FALSE);
            showToast("Password needs at least 2 uppercase letters");
            return false;
        } else if (!checkForLowercase(passwordTrimmed)) {
            highlightInputField(binding.inputPassword, TriState.FALSE);
            showToast("Password needs at least 4 lowercase letters");
            return false;
        } else if (!checkForDigit(passwordTrimmed)) {
            highlightInputField(binding.inputPassword, TriState.FALSE);
            showToast("Password needs at least 2 digits");
            return false;
        } else if (!checkForSpecialChar(passwordTrimmed)) {
            highlightInputField(binding.inputPassword, TriState.FALSE);
            showToast("Password needs at least 2 special characters");
            return false;
        } else if (passwordTrimmed.length() > 45) {
            highlightInputField(binding.inputPassword, TriState.FALSE);
            showToast("Password must not exceed 45 characters");
            return false;
        }
        return true;
    }

    /**
     * This method validates that the two passwords the user entered match as part of
     *      confirming the password to be stored in the database.
     * @param passwordTrimmed a String representing the first password inputted
     * @param confirmPasswordTrimmed a String representing the second password inputted
     * @return a boolean representing the status of the passwords matching
     */
    private Boolean isValidPasswordMatch(String passwordTrimmed, String confirmPasswordTrimmed) {
        if (!passwordTrimmed.equals(confirmPasswordTrimmed)) {
            highlightInputField(binding.inputPassword, TriState.FALSE);
            highlightInputField(binding.inputConfirmPassword, TriState.FALSE);
            showToast("Passwords Do Not Match");
            return false;
        }
        return true;
    }

    /**
     * Changes the view between the sign up button and a loading bar
     * @param isLoading if the view is loading
     */
    private void loading(Boolean isLoading){
        if(isLoading){
            binding.buttonSignUp.setVisibility(View.INVISIBLE);
            binding.progressBar.setVisibility(View.VISIBLE);
        } else {
            binding.buttonSignUp.setVisibility(View.VISIBLE);
            binding.progressBar.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * Creates and shows a toast message based on the message given
     * @param message the string message to display
     */
    private void showToast(String message){
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Creates the firebase instance connection and attempts to save the input information to firestore
     */
    private void signUp(){
        // check loading
        loading(true);

        // post to firebase
        FirebaseFirestore database = FirebaseFirestore.getInstance();
        HashMap<String,String> user = new HashMap<>();
        user.put(Constants.KEY_NAME, binding.inputName.getText().toString());
        user.put(Constants.KEY_EMAIL, binding.inputEmail.getText().toString());
        user.put(Constants.KEY_PASSWORD, binding.inputPassword.getText().toString());

        database.collection(Constants.KEY_COLLECTION_USERS)
                .add(user)
                .addOnSuccessListener(
                        documentReference -> {
                            // Highlights input fields with green indicating valid credentials
                            highlightInputField(binding.inputName, TriState.TRUE);
                            highlightInputField(binding.inputEmail, TriState.TRUE);
                            highlightInputField(binding.inputPassword, TriState.TRUE);
                            highlightInputField(binding.inputConfirmPassword, TriState.TRUE);

                            preferenceManager.putBoolean(Constants.KEY_IS_SIGNED_IN, true);
                            preferenceManager.putString(Constants.KEY_NAME, binding.inputName.getText().toString());
                            preferenceManager.putString(Constants.KEY_USER_ID, documentReference.getId());

                            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);

                        }).addOnFailureListener(exception -> {
                    loading(false);
                    showToast(exception.getMessage());
                });
    }
}

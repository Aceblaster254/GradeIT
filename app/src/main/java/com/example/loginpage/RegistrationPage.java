package com.example.loginpage;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;


import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
// Import Android-Image-Cropper classes
import com.canhub.cropper.CropImageContract;
import com.canhub.cropper.CropImageContractOptions;
import com.canhub.cropper.CropImageOptions;
import com.canhub.cropper.CropImageView;

public class RegistrationPage extends AppCompatActivity {

    // Declare UI elements
    EditText editTextFirstName;
    EditText editTextMiddleName;
    EditText editTextLastName;
    EditText editTextIdNumber;
    EditText editTextStaffNumber;
    EditText editTextPassword;
    EditText editTextConfirmPassword;
    ImageView imageViewProfile;
    Button buttonSignUp;
    Button buttonCancel;

    private Uri selectedImageUri; // Will store the URI of the CROPPED image
    private ActivityResultLauncher<String> pickImageLauncher; // For picking an image from gallery
    private ActivityResultLauncher<CropImageContractOptions> cropImageLauncher; // For Android-Image-Cropper

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        // Initialize UI elements
        editTextFirstName = findViewById(R.id.first_name_input);
        editTextMiddleName = findViewById(R.id.middle_name_input);
        editTextLastName = findViewById(R.id.last_name_input);
        editTextIdNumber = findViewById(R.id.id_no_input);
        editTextStaffNumber = findViewById(R.id.staff_no_input);
        editTextPassword = findViewById(R.id.password_input);
        editTextConfirmPassword = findViewById(R.id.confirm_password_input);
        imageViewProfile = findViewById(R.id.image_view);
        buttonSignUp = findViewById(R.id.sign_up_button);
        buttonCancel = findViewById(R.id.cancel_button);

        initializeImagePicker();
        initializeImageCropper(); // Initialize the new cropper launcher
        setupClickListeners();

        // Load a default placeholder if no image is selected yet
        Glide.with(this)
                .load(R.drawable.person_icon) // Your placeholder
                .circleCrop()
                .into(imageViewProfile);
    }

    private void initializeImagePicker() {
        pickImageLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(),
                uri -> {
                    // Handle the returned Uri from GetContent (the original image)
                    if (uri != null) {
                        // Start the cropping activity using Android-Image-Cropper
                        startCropActivity(uri);
                    } else {
                        Toast.makeText(this, getString(R.string.no_image_selected_toast), Toast.LENGTH_SHORT).show();
                        Log.d("RegistrationActivity", "No image selected from picker.");
                    }
                });
    }

    private void initializeImageCropper() {
        cropImageLauncher = registerForActivityResult(new CropImageContract(), result -> {
            if (result.isSuccessful()) {
                selectedImageUri = result.getUriContent(); // This is the URI of the CROPPED image
                if (selectedImageUri != null) {
                    Glide.with(this)
                            .load(selectedImageUri)
                            .circleCrop() // Apply circle crop if needed
                            .into(imageViewProfile);
                    Log.d("RegistrationActivity", "Cropped Image URI: " + selectedImageUri.toString());
                } else {
                    //This case should ideally not happen if result.isSuccessful() is true and getUriContent() is used
                    Toast.makeText(this, getString(R.string.error_cropping_image) + ": URI is null", Toast.LENGTH_SHORT).show();
                    Log.e("RegistrationActivity", "Android-Image-Cropper successful but URI is null.");
                }
            } else {
                // An error occurred during cropping
                Exception error = result.getError();
                Toast.makeText(this, getString(R.string.error_cropping_image) + ": " + (error != null ? error.getMessage() : "Unknown error"), Toast.LENGTH_LONG).show();
                Log.e("RegistrationActivity", "Error cropping image with Android-Image-Cropper", error);
            }
        });
    }


    private void startCropActivity(Uri sourceUri) {
        CropImageOptions cropOptions = new CropImageOptions();
        cropOptions.fixAspectRatio = true;
        cropOptions.aspectRatioX = 1;
        cropOptions.aspectRatioY = 1;
        // cropOptions.outputCompressFormat = Bitmap.CompressFormat.JPEG; // Default is JPEG
        // cropOptions.outputCompressQuality = 70; // Default is 90
        cropOptions.guidelines = CropImageView.Guidelines.ON_TOUCH; // or ON or OFF
        cropOptions.cropShape = CropImageView.CropShape.OVAL; // For circular crop directly if desired (ensure Glide also uses circleCrop or it might show corners)
        cropOptions.activityTitle = getString(R.string.crop_image_title);

        CropImageContractOptions contractOptions = new CropImageContractOptions(sourceUri, cropOptions);
        cropImageLauncher.launch(contractOptions);
    }

    private void setupClickListeners() {
        imageViewProfile.setOnClickListener(v -> openImageChooser());
        buttonSignUp.setOnClickListener(v -> handleRegistration());
        if (buttonCancel != null) {
            buttonCancel.setOnClickListener(v -> {
                Toast.makeText(RegistrationPage.this, getString(R.string.registration_cancelled_toast), Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }

    private void openImageChooser() {
        // Launches the image picker (gallery, etc.)
        pickImageLauncher.launch("image/*");
    }

    private void handleRegistration() {
        String firstName = editTextFirstName.getText().toString().trim();
        String middleName = editTextMiddleName.getText().toString().trim();
        String lastName = editTextLastName.getText().toString().trim();
        String idNumber = editTextIdNumber.getText().toString().trim();
        String staffNumber = editTextStaffNumber.getText().toString().trim();
        String password = editTextPassword.getText().toString();
        String confirmPassword = editTextConfirmPassword.getText().toString();

        if (!validateInput(firstName, middleName, lastName, idNumber, staffNumber, password, confirmPassword)) {
            return;
        }

        if (selectedImageUri == null) {
            Toast.makeText(this, getString(R.string.select_profile_image_prompt), Toast.LENGTH_SHORT).show();
            return;
        }

        String imageUriStringForDb = selectedImageUri.toString();
        Toast.makeText(this, getString(R.string.registration_successful_simulated_toast), Toast.LENGTH_LONG).show();
        Log.d("RegistrationActivity", "User Registered (Simulated): " +
                "Name: " + firstName + " " + lastName +
                ", Staff No: " + staffNumber +
                ", Image URI to be stored: " + imageUriStringForDb);

        Intent intent = new Intent(RegistrationPage.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private boolean validateInput(String firstName, String middleName, String lastName, String idNumber, String staffNumber, String password, String confirmPassword) {
        if (firstName.isEmpty()) {
            editTextFirstName.setError(getString(R.string.error_first_name_required));
            editTextFirstName.requestFocus();
            return false;
        } else {
            editTextFirstName.setError(null);
        }
        if (middleName.isEmpty()) {
            editTextMiddleName.setError(getString(R.string.error_middle_name_required));
            editTextMiddleName.requestFocus();
            return false;
        } else {
            editTextMiddleName.setError(null);
        }
        if (lastName.isEmpty()) {
            editTextLastName.setError(getString(R.string.error_last_name_required));
            editTextLastName.requestFocus();
            return false;
        } else {
            editTextLastName.setError(null);
        }
        if (idNumber.isEmpty()) {
            editTextIdNumber.setError(getString(R.string.error_id_number_required));
            editTextIdNumber.requestFocus();
            return false;
        } else {
            editTextIdNumber.setError(null);
        }
        if (staffNumber.isEmpty()) {
            editTextStaffNumber.setError(getString(R.string.error_staff_number_required));
            editTextStaffNumber.requestFocus();
            return false;
        } else {
            editTextStaffNumber.setError(null);
        }
        if (password.isEmpty()) {
            editTextPassword.setError(getString(R.string.error_password_required));
            editTextPassword.requestFocus();
            return false;
        } else if (password.length() < 6) {
            editTextPassword.setError(getString(R.string.error_password_length));
            editTextPassword.requestFocus();
            return false;
        } else {
            editTextPassword.setError(null);
        }
        if (confirmPassword.isEmpty()) {
            editTextConfirmPassword.setError(getString(R.string.error_confirm_password_required));
            editTextConfirmPassword.requestFocus();
            return false;
        } else if (!password.equals(confirmPassword)) {
            editTextConfirmPassword.setError(getString(R.string.error_passwords_do_not_match));
            editTextConfirmPassword.requestFocus();
            return false;
        } else {
            editTextConfirmPassword.setError(null);
        }
        return true;
    }
}

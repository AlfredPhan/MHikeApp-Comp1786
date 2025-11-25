package com.example.mhikeapp;

import android.Manifest;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import com.example.mhikeapp.database.DatabaseHelper;
import com.example.mhikeapp.model.Hike;
import com.example.mhikeapp.utils.LocationHelper;
import com.example.mhikeapp.utils.SessionManager;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;


public class AddEditHikeActivity extends AppCompatActivity {

    private TextView textViewTitle;
    private ImageView btnBack;
    private EditText editTextName;
    private EditText editTextLocation;
    private EditText editTextDate;
    private EditText editTextLength;
    private RadioGroup radioGroupParking;
    private RadioButton radioParkingYes;
    private RadioGroup radioGroupDifficulty;
    private RadioButton radioDifficultyEasy;
    private RadioButton radioDifficultyModerate;
    private RadioButton radioDifficultyHard;
    private EditText editTextDuration;
    private EditText editTextWeather;
    private EditText editTextDescription;
    private Button btnSave;
    private Button btnCancel;

    // Photo fields
    private ImageView imageViewHikePhoto;
    private LinearLayout layoutNoPhoto;
    private Button btnTakePhoto;
    private Button btnRemovePhoto;
    private String currentPhotoPath = null;

    // GPS fields
    private TextView textViewGpsCoordinates;
    private Button btnGetLocation;
    private Button btnClearLocation;
    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;

    private DatabaseHelper databaseHelper;
    private Calendar selectedDate;
    private boolean isEditMode = false;
    private int hikeId = -1;
    private Hike currentHike;
    private SessionManager sessionManager;
    private LocationHelper locationHelper;

    // Launchers
    private ActivityResultLauncher<String> requestCameraPermissionLauncher;
    private ActivityResultLauncher<String[]> requestLocationPermissionLauncher;
    private ActivityResultLauncher<Uri> takePictureLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_hike);

        databaseHelper = DatabaseHelper.getInstance(this);
        selectedDate = Calendar.getInstance();
        sessionManager = new SessionManager(this);
        locationHelper = new LocationHelper(this);

        initializeLaunchers();
        initializeViews();
        checkEditMode();
        setupClickListeners();
    }

    private void initializeLaunchers() {
        // Camera permission launcher
        requestCameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        openCamera();
                    } else {
                        Toast.makeText(this, "Camera permission is required", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Location permission launcher
        requestLocationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    Boolean fineLocationGranted = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                    Boolean coarseLocationGranted = result.get(Manifest.permission.ACCESS_COARSE_LOCATION);

                    if (fineLocationGranted != null && fineLocationGranted) {
                        getCurrentLocation();
                    } else if (coarseLocationGranted != null && coarseLocationGranted) {
                        getCurrentLocation();
                    } else {
                        Toast.makeText(this, "Location permission is required", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Camera launcher
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                result -> {
                    if (result && currentPhotoPath != null) {
                        displayPhoto(currentPhotoPath);
                        btnRemovePhoto.setEnabled(true);
                        Toast.makeText(this, "Photo saved!", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void initializeViews() {
        textViewTitle = findViewById(R.id.textViewTitle);
        btnBack = findViewById(R.id.btnBack);
        editTextName = findViewById(R.id.editTextName);
        editTextLocation = findViewById(R.id.editTextLocation);
        editTextDate = findViewById(R.id.editTextDate);
        editTextLength = findViewById(R.id.editTextLength);
        radioGroupParking = findViewById(R.id.radioGroupParking);
        radioParkingYes = findViewById(R.id.radioParkingYes);
        radioGroupDifficulty = findViewById(R.id.radioGroupDifficulty);
        radioDifficultyEasy = findViewById(R.id.radioDifficultyEasy);
        radioDifficultyModerate = findViewById(R.id.radioDifficultyModerate);
        radioDifficultyHard = findViewById(R.id.radioDifficultyHard);
        editTextDuration = findViewById(R.id.editTextDuration);
        editTextWeather = findViewById(R.id.editTextWeather);
        editTextDescription = findViewById(R.id.editTextDescription);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Photo views
        imageViewHikePhoto = findViewById(R.id.imageViewHikePhoto);
        layoutNoPhoto = findViewById(R.id.layoutNoPhoto);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
        btnRemovePhoto = findViewById(R.id.btnRemovePhoto);

        // GPS views
        textViewGpsCoordinates = findViewById(R.id.textViewGpsCoordinates);
        btnGetLocation = findViewById(R.id.btnGetLocation);
        btnClearLocation = findViewById(R.id.btnClearLocation);
    }

    private void checkEditMode() {
        if (getIntent().hasExtra("HIKE_ID")) {
            isEditMode = true;
            hikeId = getIntent().getIntExtra("HIKE_ID", -1);
            textViewTitle.setText(getString(R.string.title_edit_hike));
            btnSave.setText(getString(R.string.btn_update));
            loadHikeData();
        }
    }

    private void loadHikeData() {
        currentHike = databaseHelper.getHike(hikeId);
        if (currentHike != null) {
            editTextName.setText(currentHike.getName());
            editTextLocation.setText(currentHike.getLocation());
            editTextDate.setText(currentHike.getDate());
            editTextLength.setText(String.valueOf(currentHike.getLength()));

            if (currentHike.isParkingAvailable()) {
                radioParkingYes.setChecked(true);
            } else {
                findViewById(R.id.radioParkingNo).performClick();
            }

            switch (currentHike.getDifficulty()) {
                case "Easy":
                    radioDifficultyEasy.setChecked(true);
                    break;
                case "Moderate":
                    radioDifficultyModerate.setChecked(true);
                    break;
                case "Hard":
                    radioDifficultyHard.setChecked(true);
                    break;
            }

            editTextDuration.setText(currentHike.getEstimatedDuration());
            editTextWeather.setText(currentHike.getWeatherCondition());
            editTextDescription.setText(currentHike.getDescription());

            // Load photo
            if (currentHike.getImagePath() != null && !currentHike.getImagePath().isEmpty()) {
                currentPhotoPath = currentHike.getImagePath();
                displayPhoto(currentPhotoPath);
                btnRemovePhoto.setEnabled(true);
            }

            // Load GPS coordinates
            if (currentHike.hasGpsCoordinates()) {
                currentLatitude = currentHike.getLatitude();
                currentLongitude = currentHike.getLongitude();
                displayGpsCoordinates();
            }
        }
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        editTextDate.setOnClickListener(v -> showDatePicker());

        btnTakePhoto.setOnClickListener(v -> checkCameraPermissionAndOpenCamera());

        btnRemovePhoto.setOnClickListener(v -> removePhoto());

        // GPS buttons
        btnGetLocation.setOnClickListener(v -> checkLocationPermissionAndGetLocation());

        btnClearLocation.setOnClickListener(v -> clearGpsLocation());

        btnSave.setOnClickListener(v -> {
            if (validateInput()) {
                showConfirmationDialog();
            }
        });

        btnCancel.setOnClickListener(v -> finish());
    }

    // ==================== GPS METHODS ====================

    private void checkLocationPermissionAndGetLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        } else {
            requestLocationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void getCurrentLocation() {
        btnGetLocation.setEnabled(false);
        btnGetLocation.setText("Getting location...");

        locationHelper.getCurrentLocation(new LocationHelper.OnLocationReceivedListener() {
            @Override
            public void onLocationReceived(double latitude, double longitude) {
                currentLatitude = latitude;
                currentLongitude = longitude;
                displayGpsCoordinates();
                btnGetLocation.setEnabled(true);
                btnGetLocation.setText("Get Current Location");
                Toast.makeText(AddEditHikeActivity.this, "Location saved!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onLocationError(String error) {
                btnGetLocation.setEnabled(true);
                btnGetLocation.setText("Get Current Location");
                Toast.makeText(AddEditHikeActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayGpsCoordinates() {
        if (currentLatitude != 0.0 && currentLongitude != 0.0) {
            String coordinates = LocationHelper.formatCoordinates(currentLatitude, currentLongitude);
            textViewGpsCoordinates.setText(coordinates);
            textViewGpsCoordinates.setVisibility(View.VISIBLE);
            btnClearLocation.setEnabled(true);

            // DEBUG: Print to Logcat
            android.util.Log.d("GPS_DEBUG", "Latitude: " + currentLatitude);
            android.util.Log.d("GPS_DEBUG", "Longitude: " + currentLongitude);
            android.util.Log.d("GPS_DEBUG", "Formatted: " + coordinates);
        }
    }

    private void clearGpsLocation() {
        new AlertDialog.Builder(this)
                .setTitle("Clear GPS Location")
                .setMessage("Are you sure you want to remove GPS coordinates?")
                .setPositiveButton("Clear", (dialog, which) -> {
                    currentLatitude = 0.0;
                    currentLongitude = 0.0;
                    textViewGpsCoordinates.setVisibility(View.GONE);
                    btnClearLocation.setEnabled(false);
                    Toast.makeText(this, "GPS location cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ==================== CAMERA METHODS ====================

    private void checkCameraPermissionAndOpenCamera() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        } else {
            openCamera();
        }
    }

    private void openCamera() {
        try {
            File photoFile = createImageFile();
            if (photoFile != null) {
                Uri photoUri = FileProvider.getUriForFile(
                        this,
                        getPackageName() + ".fileprovider",
                        photoFile
                );
                takePictureLauncher.launch(photoUri);
            }
        } catch (IOException e) {
            Toast.makeText(this, "Error creating photo file: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "MHIKE_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void displayPhoto(String photoPath) {
        if (photoPath != null && !photoPath.isEmpty()) {
            File imgFile = new File(photoPath);
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                imageViewHikePhoto.setImageBitmap(bitmap);
                layoutNoPhoto.setVisibility(View.GONE);
                imageViewHikePhoto.setVisibility(View.VISIBLE);
            }
        }
    }

    private void removePhoto() {
        new AlertDialog.Builder(this)
                .setTitle("Remove Photo")
                .setMessage("Are you sure you want to remove this photo?")
                .setPositiveButton("Remove", (dialog, which) -> {
                    currentPhotoPath = null;
                    imageViewHikePhoto.setImageResource(android.R.drawable.ic_menu_gallery);
                    layoutNoPhoto.setVisibility(View.VISIBLE);
                    imageViewHikePhoto.setVisibility(View.GONE);
                    btnRemovePhoto.setEnabled(false);
                    Toast.makeText(this, "Photo removed", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ==================== OTHER METHODS ====================

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    updateDateField();
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void updateDateField() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        editTextDate.setText(sdf.format(selectedDate.getTime()));
    }

    private boolean validateInput() {
        boolean isValid = true;

        editTextName.setError(null);
        editTextLocation.setError(null);
        editTextDate.setError(null);
        editTextLength.setError(null);

        String name = editTextName.getText().toString().trim();
        String location = editTextLocation.getText().toString().trim();
        String date = editTextDate.getText().toString().trim();
        String lengthStr = editTextLength.getText().toString().trim();

        if (name.isEmpty()) {
            editTextName.setError(getString(R.string.error_name_required));
            editTextName.requestFocus();
            isValid = false;
        }

        if (location.isEmpty()) {
            editTextLocation.setError(getString(R.string.error_location_required));
            if (isValid) editTextLocation.requestFocus();
            isValid = false;
        }

        if (date.isEmpty()) {
            editTextDate.setError(getString(R.string.error_date_required));
            if (isValid) editTextDate.requestFocus();
            isValid = false;
        }

        if (lengthStr.isEmpty()) {
            editTextLength.setError(getString(R.string.error_length_required));
            if (isValid) editTextLength.requestFocus();
            isValid = false;
        } else {
            try {
                double length = Double.parseDouble(lengthStr);
                if (length <= 0) {
                    editTextLength.setError(getString(R.string.error_length_invalid));
                    if (isValid) editTextLength.requestFocus();
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                editTextLength.setError(getString(R.string.error_length_invalid));
                if (isValid) editTextLength.requestFocus();
                isValid = false;
            }
        }

        if (radioGroupDifficulty.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, getString(R.string.error_difficulty_required),
                    Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (!isValid) {
            Toast.makeText(this, getString(R.string.error_fix_errors),
                    Toast.LENGTH_SHORT).show();
        }

        return isValid;
    }

    private void showConfirmationDialog() {
        String name = editTextName.getText().toString().trim();
        String location = editTextLocation.getText().toString().trim();
        String date = editTextDate.getText().toString().trim();
        double length = Double.parseDouble(editTextLength.getText().toString().trim());
        boolean parkingAvailable = radioParkingYes.isChecked();
        String difficulty = getSelectedDifficulty();
        String duration = editTextDuration.getText().toString().trim();
        String weather = editTextWeather.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();

        StringBuilder message = new StringBuilder();
        message.append("Name: ").append(name).append("\n");
        message.append("Location: ").append(location).append("\n");
        message.append("Date: ").append(date).append("\n");
        message.append("Length: ").append(length).append(" km\n");
        message.append("Parking: ").append(parkingAvailable ? "Yes" : "No").append("\n");
        message.append("Difficulty: ").append(difficulty).append("\n");

        if (!duration.isEmpty()) {
            message.append("Duration: ").append(duration).append("\n");
        }
        if (!weather.isEmpty()) {
            message.append("Weather: ").append(weather).append("\n");
        }
        if (!description.isEmpty()) {
            message.append("Description: ").append(description).append("\n");
        }
        if (currentLatitude != 0.0 && currentLongitude != 0.0) {
            message.append("GPS: ").append(LocationHelper.formatCoordinates(currentLatitude, currentLongitude));
        }

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_confirm_title))
                .setMessage(message.toString())
                .setPositiveButton(getString(R.string.btn_confirm), (dialog, which) -> {
                    saveHike();
                })
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show();
    }

    private String getSelectedDifficulty() {
        int selectedId = radioGroupDifficulty.getCheckedRadioButtonId();
        if (selectedId == R.id.radioDifficultyEasy) {
            return "Easy";
        } else if (selectedId == R.id.radioDifficultyModerate) {
            return "Moderate";
        } else if (selectedId == R.id.radioDifficultyHard) {
            return "Hard";
        }
        return "Moderate";
    }

    private void saveHike() {
        String name = editTextName.getText().toString().trim();
        String location = editTextLocation.getText().toString().trim();
        String date = editTextDate.getText().toString().trim();
        double length = Double.parseDouble(editTextLength.getText().toString().trim());
        boolean parkingAvailable = radioParkingYes.isChecked();
        String difficulty = getSelectedDifficulty();
        String duration = editTextDuration.getText().toString().trim();
        String weather = editTextWeather.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();

        long userId = sessionManager.getUserId();

        if (isEditMode) {
            currentHike.setUserId(userId);
            currentHike.setName(name);
            currentHike.setLocation(location);
            currentHike.setDate(date);
            currentHike.setLength(length);
            currentHike.setParkingAvailable(parkingAvailable);
            currentHike.setDifficulty(difficulty);
            currentHike.setEstimatedDuration(duration);
            currentHike.setWeatherCondition(weather);
            currentHike.setDescription(description);
            currentHike.setImagePath(currentPhotoPath);
            currentHike.setLatitude(currentLatitude);
            currentHike.setLongitude(currentLongitude);

            databaseHelper.updateHike(currentHike);
            Toast.makeText(this, getString(R.string.toast_hike_updated),
                    Toast.LENGTH_SHORT).show();
        } else {
            Hike newHike = new Hike(userId, name, location, date, parkingAvailable,
                    length, difficulty, description, duration, weather, currentPhotoPath);
            newHike.setLatitude(currentLatitude);
            newHike.setLongitude(currentLongitude);

            long id = databaseHelper.addHike(newHike);

            if (id > 0) {
                Toast.makeText(this, getString(R.string.toast_hike_saved),
                        Toast.LENGTH_SHORT).show();
            }
        }

        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        locationHelper.stopLocationUpdates();
    }
}
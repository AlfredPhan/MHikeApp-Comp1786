package com.example.mhikeapp;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mhikeapp.adapter.ObservationAdapter;
import com.example.mhikeapp.database.DatabaseHelper;
import com.example.mhikeapp.model.Hike;
import com.example.mhikeapp.model.Observation;
import com.example.mhikeapp.utils.LocationHelper;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HikeDetailActivity extends AppCompatActivity {

    private ImageView btnBack;
    private ImageView btnEdit;
    private ImageView btnDelete;
    private TextView textViewHikeName;
    private TextView textViewLocation;
    private TextView textViewDate;
    private TextView textViewLength;
    private TextView textViewDifficulty;
    private TextView textViewParking;
    private TextView textViewDuration;
    private TextView textViewWeather;
    private TextView textViewDescription;
    private LinearLayout layoutDuration;
    private LinearLayout layoutWeather;
    private LinearLayout layoutDescription;

    // GPS views
    private LinearLayout layoutGpsCoordinates;
    private TextView textViewGpsCoordinates;
    private Button btnViewOnMap;

    private Button btnAddObservation;
    private RecyclerView recyclerViewObservations;
    private TextView textViewEmptyObservations;
    private ObservationAdapter observationAdapter;

    private DatabaseHelper databaseHelper;
    private Hike currentHike;
    private int hikeId;

    private androidx.cardview.widget.CardView cardViewPhoto;
    private ImageView imageViewHikePhotoDetail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_detail);

        hikeId = getIntent().getIntExtra("HIKE_ID", -1);
        if (hikeId == -1) {
            Toast.makeText(this, "Error loading hike", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        databaseHelper = DatabaseHelper.getInstance(this);

        initializeViews();
        setupRecyclerView();
        loadHikeData();
        loadObservations();
        setupClickListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikeData();
        loadObservations();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        textViewHikeName = findViewById(R.id.textViewHikeName);
        textViewLocation = findViewById(R.id.textViewLocation);
        textViewDate = findViewById(R.id.textViewDate);
        textViewLength = findViewById(R.id.textViewLength);
        textViewDifficulty = findViewById(R.id.textViewDifficulty);
        textViewParking = findViewById(R.id.textViewParking);
        textViewDuration = findViewById(R.id.textViewDuration);
        textViewWeather = findViewById(R.id.textViewWeather);
        textViewDescription = findViewById(R.id.textViewDescription);
        layoutDuration = findViewById(R.id.layoutDuration);
        layoutWeather = findViewById(R.id.layoutWeather);
        layoutDescription = findViewById(R.id.layoutDescription);

        // GPS views
        layoutGpsCoordinates = findViewById(R.id.layoutGpsCoordinates);
        textViewGpsCoordinates = findViewById(R.id.textViewGpsCoordinates);
        btnViewOnMap = findViewById(R.id.btnViewOnMap);

        btnAddObservation = findViewById(R.id.btnAddObservation);
        recyclerViewObservations = findViewById(R.id.recyclerViewObservations);
        textViewEmptyObservations = findViewById(R.id.textViewEmptyObservations);

        cardViewPhoto = findViewById(R.id.cardViewPhoto);
        imageViewHikePhotoDetail = findViewById(R.id.imageViewHikePhoto);
    }

    private void setupRecyclerView() {
        observationAdapter = new ObservationAdapter(this);
        recyclerViewObservations.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewObservations.setAdapter(observationAdapter);

        observationAdapter.setOnObservationClickListener(new ObservationAdapter.OnObservationClickListener() {
            @Override
            public void onObservationClick(Observation observation) {
                showObservationDetailsDialog(observation);
            }

            @Override
            public void onEditClick(Observation observation) {
                showAddEditObservationDialog(observation);
            }

            @Override
            public void onDeleteClick(Observation observation) {
                showDeleteObservationConfirmation(observation);
            }
        });
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(HikeDetailActivity.this, AddEditHikeActivity.class);
            intent.putExtra("HIKE_ID", hikeId);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> showDeleteHikeConfirmation());

        btnAddObservation.setOnClickListener(v -> showAddEditObservationDialog(null));

        // GPS button
        btnViewOnMap.setOnClickListener(v -> {
            if (currentHike != null && currentHike.hasGpsCoordinates()) {
                Intent intent = new Intent(HikeDetailActivity.this, MapActivity.class);
                intent.putExtra("HIKE_ID", hikeId);
                startActivity(intent);
            } else {
                Toast.makeText(this, "No GPS coordinates available", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadHikeData() {
        currentHike = databaseHelper.getHike(hikeId);
        if (currentHike != null) {
            textViewHikeName.setText(currentHike.getName());
            textViewLocation.setText(currentHike.getLocation());
            textViewDate.setText(currentHike.getDate());
            textViewLength.setText(String.format("%.1f km", currentHike.getLength()));
            textViewDifficulty.setText(currentHike.getDifficulty());
            textViewParking.setText(currentHike.isParkingAvailable() ? "Yes" : "No");

            // Show/hide optional fields
            if (currentHike.getEstimatedDuration() != null && !currentHike.getEstimatedDuration().isEmpty()) {
                layoutDuration.setVisibility(View.VISIBLE);
                textViewDuration.setText(currentHike.getEstimatedDuration());
            } else {
                layoutDuration.setVisibility(View.GONE);
            }

            if (currentHike.getWeatherCondition() != null && !currentHike.getWeatherCondition().isEmpty()) {
                layoutWeather.setVisibility(View.VISIBLE);
                textViewWeather.setText(currentHike.getWeatherCondition());
            } else {
                layoutWeather.setVisibility(View.GONE);
            }

            if (currentHike.getDescription() != null && !currentHike.getDescription().isEmpty()) {
                layoutDescription.setVisibility(View.VISIBLE);
                textViewDescription.setText(currentHike.getDescription());
            } else {
                layoutDescription.setVisibility(View.GONE);
            }

            // Display GPS coordinates
            if (currentHike.hasGpsCoordinates()) {
                layoutGpsCoordinates.setVisibility(View.VISIBLE);
                String coordinates = LocationHelper.formatCoordinates(
                        currentHike.getLatitude(),
                        currentHike.getLongitude()
                );
                textViewGpsCoordinates.setText(coordinates);
            } else {
                layoutGpsCoordinates.setVisibility(View.GONE);
            }

            // Display photo
            if (currentHike.getImagePath() != null && !currentHike.getImagePath().isEmpty()) {
                displayPhoto(currentHike.getImagePath());
            } else {
                cardViewPhoto.setVisibility(View.GONE);
            }
        }
    }

    private void displayPhoto(String photoPath) {
        File imgFile = new File(photoPath);
        if (imgFile.exists()) {
            android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeFile(imgFile.getAbsolutePath());
            imageViewHikePhotoDetail.setImageBitmap(bitmap);
            cardViewPhoto.setVisibility(View.VISIBLE);
        } else {
            cardViewPhoto.setVisibility(View.GONE);
        }
    }

    private void loadObservations() {
        List<Observation> observations = databaseHelper.getObservationsByHikeId(hikeId);
        observationAdapter.setObservations(observations);

        if (observations.isEmpty()) {
            recyclerViewObservations.setVisibility(View.GONE);
            textViewEmptyObservations.setVisibility(View.VISIBLE);
        } else {
            recyclerViewObservations.setVisibility(View.VISIBLE);
            textViewEmptyObservations.setVisibility(View.GONE);
        }
    }

    private void showAddEditObservationDialog(Observation observation) {
        boolean isEditMode = observation != null;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_observation, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        TextView dialogTitle = dialogView.findViewById(R.id.textViewDialogTitle);
        EditText editTextObservation = dialogView.findViewById(R.id.editTextObservation);
        EditText editTextTime = dialogView.findViewById(R.id.editTextTime);
        EditText editTextComment = dialogView.findViewById(R.id.editTextComment);
        Button btnSave = dialogView.findViewById(R.id.btnSaveObservation);
        Button btnCancel = dialogView.findViewById(R.id.btnCancelObservation);

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        editTextTime.setText(sdf.format(calendar.getTime()));

        editTextTime.setOnClickListener(v -> showDateTimePicker(editTextTime, calendar));

        if (isEditMode) {
            dialogTitle.setText("Edit Observation");
            btnSave.setText("Update");
            editTextObservation.setText(observation.getObservation());
            editTextTime.setText(observation.getTime());
            editTextComment.setText(observation.getComment());
        } else {
            dialogTitle.setText("Add Observation");
        }

        btnSave.setOnClickListener(v -> {
            String observationText = editTextObservation.getText().toString().trim();
            String time = editTextTime.getText().toString().trim();
            String comment = editTextComment.getText().toString().trim();

            if (observationText.isEmpty()) {
                editTextObservation.setError(getString(R.string.error_observation_required));
                editTextObservation.requestFocus();
                return;
            }

            if (time.isEmpty()) {
                editTextTime.setError(getString(R.string.error_time_required));
                editTextTime.requestFocus();
                return;
            }

            if (isEditMode) {
                observation.setObservation(observationText);
                observation.setTime(time);
                observation.setComment(comment);
                databaseHelper.updateObservation(observation);
                Toast.makeText(HikeDetailActivity.this, "Observation updated", Toast.LENGTH_SHORT).show();
            } else {
                Observation newObservation = new Observation(hikeId, observationText, time, comment);
                databaseHelper.addObservation(newObservation);
                Toast.makeText(HikeDetailActivity.this,
                        getString(R.string.toast_observation_saved),
                        Toast.LENGTH_SHORT).show();
            }

            loadObservations();
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showDateTimePicker(EditText editText, Calendar calendar) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);

                    TimePickerDialog timePickerDialog = new TimePickerDialog(
                            this,
                            (view1, hourOfDay, minute) -> {
                                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                calendar.set(Calendar.MINUTE, minute);

                                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
                                editText.setText(sdf.format(calendar.getTime()));
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true
                    );
                    timePickerDialog.show();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showObservationDetailsDialog(Observation observation) {
        StringBuilder message = new StringBuilder();
        message.append("Time: ").append(observation.getTime()).append("\n\n");
        message.append("Observation: ").append(observation.getObservation()).append("\n");

        if (observation.getComment() != null && !observation.getComment().isEmpty()) {
            message.append("\nComment: ").append(observation.getComment());
        }

        new AlertDialog.Builder(this)
                .setTitle("Observation Details")
                .setMessage(message.toString())
                .setPositiveButton("OK", null)
                .show();
    }

    private void showDeleteObservationConfirmation(Observation observation) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Observation")
                .setMessage("Are you sure you want to delete this observation?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    databaseHelper.deleteObservation(observation.getId());
                    loadObservations();
                    Toast.makeText(HikeDetailActivity.this,
                            getString(R.string.toast_observation_deleted),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDeleteHikeConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_delete_title))
                .setMessage(getString(R.string.dialog_delete_message))
                .setPositiveButton(getString(R.string.btn_delete), (dialog, which) -> {
                    databaseHelper.deleteHike(hikeId);
                    Toast.makeText(HikeDetailActivity.this,
                            getString(R.string.toast_hike_deleted),
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show();
    }
}
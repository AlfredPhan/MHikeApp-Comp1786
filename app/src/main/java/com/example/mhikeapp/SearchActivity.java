package com.example.mhikeapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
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
import com.example.mhikeapp.adapter.HikeAdapter;
import com.example.mhikeapp.database.DatabaseHelper;
import com.example.mhikeapp.model.Hike;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import com.example.mhikeapp.utils.SessionManager;

public class SearchActivity extends AppCompatActivity {

    private ImageView btnBack;
    private EditText editTextSearchName;
    private Button btnBasicSearch;

    private ImageView btnToggleAdvanced;
    private LinearLayout layoutAdvancedSearch;
    private EditText editTextAdvancedName;
    private EditText editTextAdvancedLocation;
    private EditText editTextAdvancedDate;
    private EditText editTextAdvancedLength;
    private Button btnClearAdvanced;
    private Button btnAdvancedSearch;

    private TextView textViewResultsTitle;
    private RecyclerView recyclerViewSearchResults;
    private LinearLayout emptySearchLayout;
    private TextView textViewEmptyMessage;

    private HikeAdapter searchResultsAdapter;
    private DatabaseHelper databaseHelper;
    private Calendar selectedDate;
    private boolean isAdvancedExpanded = false;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // Initialize database
        databaseHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);
        selectedDate = Calendar.getInstance();

        // Initialize views
        initializeViews();

        // Setup RecyclerView
        setupRecyclerView();

        // Setup click listeners
        setupClickListeners();
    }

    /**
     * Initialize all views
     */
    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        editTextSearchName = findViewById(R.id.editTextSearchName);
        btnBasicSearch = findViewById(R.id.btnBasicSearch);

        btnToggleAdvanced = findViewById(R.id.btnToggleAdvanced);
        layoutAdvancedSearch = findViewById(R.id.layoutAdvancedSearch);
        editTextAdvancedName = findViewById(R.id.editTextAdvancedName);
        editTextAdvancedLocation = findViewById(R.id.editTextAdvancedLocation);
        editTextAdvancedDate = findViewById(R.id.editTextAdvancedDate);
        editTextAdvancedLength = findViewById(R.id.editTextAdvancedLength);
        btnClearAdvanced = findViewById(R.id.btnClearAdvanced);
        btnAdvancedSearch = findViewById(R.id.btnAdvancedSearch);

        textViewResultsTitle = findViewById(R.id.textViewResultsTitle);
        recyclerViewSearchResults = findViewById(R.id.recyclerViewSearchResults);
        emptySearchLayout = findViewById(R.id.emptySearchLayout);
        textViewEmptyMessage = findViewById(R.id.textViewEmptyMessage);
    }

    /**
     * Setup RecyclerView
     */
    private void setupRecyclerView() {
        searchResultsAdapter = new HikeAdapter(this);
        recyclerViewSearchResults.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewSearchResults.setAdapter(searchResultsAdapter);

        searchResultsAdapter.setOnHikeClickListener(new HikeAdapter.OnHikeClickListener() {
            @Override
            public void onHikeClick(Hike hike) {
                Intent intent = new Intent(SearchActivity.this, HikeDetailActivity.class);
                intent.putExtra("HIKE_ID", hike.getId());
                startActivity(intent);
            }

            @Override
            public void onHikeLongClick(Hike hike) {
                // Do nothing in search results
            }
        });
    }

    /**
     * Setup click listeners
     */
    private void setupClickListeners() {
        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Basic search
        btnBasicSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performBasicSearch();
            }
        });

        // Toggle advanced search
        btnToggleAdvanced.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleAdvancedSearch();
            }
        });

        // Date picker for advanced search
        editTextAdvancedDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        // Clear advanced search
        btnClearAdvanced.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearAdvancedSearch();
            }
        });

        // Advanced search
        btnAdvancedSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performAdvancedSearch();
            }
        });
    }

    /**
     * Toggle advanced search visibility
     */
    private void toggleAdvancedSearch() {
        if (isAdvancedExpanded) {
            layoutAdvancedSearch.setVisibility(View.GONE);
            btnToggleAdvanced.setImageResource(android.R.drawable.arrow_down_float);
            isAdvancedExpanded = false;
        } else {
            layoutAdvancedSearch.setVisibility(View.VISIBLE);
            btnToggleAdvanced.setImageResource(android.R.drawable.arrow_up_float);
            isAdvancedExpanded = true;
        }
    }

    /**
     * Show date picker dialog
     */
    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    editTextAdvancedDate.setText(sdf.format(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    /**
     * Clear advanced search fields
     */
    private void clearAdvancedSearch() {
        editTextAdvancedName.setText("");
        editTextAdvancedLocation.setText("");
        editTextAdvancedDate.setText("");
        editTextAdvancedLength.setText("");
    }

    /**
     * Perform basic search by name
     */
    private void performBasicSearch() {
        String searchName = editTextSearchName.getText().toString().trim();

        if (searchName.isEmpty()) {
            Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show();
            return;
        }

        long userId = sessionManager.getUserId();
        List<Hike> results = databaseHelper.searchHikesByName(searchName, userId);
        displaySearchResults(results);
    }

    /**
     * Perform advanced search with multiple criteria
     */
    private void performAdvancedSearch() {
        String name = editTextAdvancedName.getText().toString().trim();
        String location = editTextAdvancedLocation.getText().toString().trim();
        String date = editTextAdvancedDate.getText().toString().trim();
        String lengthStr = editTextAdvancedLength.getText().toString().trim();

        // Check if at least one field is filled
        if (name.isEmpty() && location.isEmpty() && date.isEmpty() && lengthStr.isEmpty()) {
            Toast.makeText(this, "Please enter at least one search criteria",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Parse length
        Double length = null;
        if (!lengthStr.isEmpty()) {
            try {
                length = Double.parseDouble(lengthStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid length format", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Perform search
        long userId = sessionManager.getUserId();
        List<Hike> results = databaseHelper.advancedSearch(
                name.isEmpty() ? null : name,
                location.isEmpty() ? null : location,
                date.isEmpty() ? null : date,
                length,
                userId
        );

        displaySearchResults(results);
    }

    /**
     * Display search results
     */
    private void displaySearchResults(List<Hike> results) {
        if (results.isEmpty()) {
            // Show empty state
            recyclerViewSearchResults.setVisibility(View.GONE);
            emptySearchLayout.setVisibility(View.VISIBLE);
            textViewEmptyMessage.setText(getString(R.string.no_results));
            textViewResultsTitle.setText("Search Results (0)");
        } else {
            // Show results
            recyclerViewSearchResults.setVisibility(View.VISIBLE);
            emptySearchLayout.setVisibility(View.GONE);
            searchResultsAdapter.setHikes(results);
            textViewResultsTitle.setText(String.format("Search Results (%d)", results.size()));
        }
    }
}
package com.example.mhikeapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mhikeapp.adapter.HikeAdapter;
import com.example.mhikeapp.database.DatabaseHelper;
import com.example.mhikeapp.model.Hike;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;
import com.example.mhikeapp.utils.SessionManager;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerViewHikes;
    private HikeAdapter hikeAdapter;
    private FloatingActionButton fabAddHike;
    private LinearLayout emptyStateLayout;
    private TextView textViewHikeCount;
    private TextView textViewTotalDistance;
    private ImageView btnSearch;
    private ImageView btnMenu;
    private SessionManager sessionManager;
    private TextView textViewUsername;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize session manager
        sessionManager = new SessionManager(this);

        // Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            navigateToLoginActivity();
            return;
        }

        // Initialize database
        databaseHelper = DatabaseHelper.getInstance(this);
        DatabaseHelper.keepDatabaseOpenForInspection(this);

        // Initialize views
        initializeViews();

        // Setup RecyclerView
        setupRecyclerView();

        // Load hikes
        loadHikes();

        String username = sessionManager.getUsername();
        textViewUsername.setText("Welcome, " + username);

        // Setup click listeners
        setupClickListeners();
    }

    /**
     * Navigate to LoginActivity
     */
    private void navigateToLoginActivity() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload hikes when returning from other activities
        loadHikes();
    }

    /**
     * Initialize all views
     */
    private void initializeViews() {
        recyclerViewHikes = findViewById(R.id.recyclerViewHikes);
        fabAddHike = findViewById(R.id.fabAddHike);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        textViewHikeCount = findViewById(R.id.textViewHikeCount);
        textViewTotalDistance = findViewById(R.id.textViewTotalDistance);
        btnSearch = findViewById(R.id.btnSearch);
        btnMenu = findViewById(R.id.btnMenu);
        textViewUsername = findViewById(R.id.textViewUsername);
    }

    /**
     * Setup RecyclerView with adapter
     */
    private void setupRecyclerView() {
        hikeAdapter = new HikeAdapter(this);
        recyclerViewHikes.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewHikes.setAdapter(hikeAdapter);

        // Set item click listeners
        hikeAdapter.setOnHikeClickListener(new HikeAdapter.OnHikeClickListener() {
            @Override
            public void onHikeClick(Hike hike) {
                // Open hike details
                Intent intent = new Intent(MainActivity.this, HikeDetailActivity.class);
                intent.putExtra("HIKE_ID", hike.getId());
                startActivity(intent);
            }

            @Override
            public void onHikeLongClick(Hike hike) {
                // Show options menu
                showHikeOptionsDialog(hike);
            }
        });
    }

    /**
     * Setup click listeners for buttons
     */
    private void setupClickListeners() {
        // FAB click - Add new hike
        fabAddHike.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddEditHikeActivity.class);
                startActivity(intent);
            }
        });

        // Search button
        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SearchActivity.class);
                startActivity(intent);
            }
        });

        // Menu button
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMainMenu();
            }
        });
    }

    /**
     * Load all hikes from database
     */
    /**
     * Load all hikes from database (for current user only)
     */
    private void loadHikes() {
        long userId = sessionManager.getUserId();
        List<Hike> hikes = databaseHelper.getAllHikes(userId); // ← THÊM userId
        hikeAdapter.setHikes(hikes);

        // Update UI
        updateStats(hikes);
        updateEmptyState(hikes.isEmpty());
    }

    /**
     * Update statistics
     */
    private void updateStats(List<Hike> hikes) {
        int count = hikes.size();
        double totalDistance = 0;

        for (Hike hike : hikes) {
            totalDistance += hike.getLength();
        }

        textViewHikeCount.setText(String.valueOf(count));
        textViewTotalDistance.setText(String.format("%.1f", totalDistance));
    }

    /**
     * Show/hide empty state
     */
    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            recyclerViewHikes.setVisibility(View.GONE);
            emptyStateLayout.setVisibility(View.VISIBLE);
        } else {
            recyclerViewHikes.setVisibility(View.VISIBLE);
            emptyStateLayout.setVisibility(View.GONE);
        }
    }

    /**
     * Show main menu (PopupMenu)
     */
    /**
     * Show main menu (PopupMenu)
     */
    private void showMainMenu() {
        PopupMenu popupMenu = new PopupMenu(this, btnMenu);
        popupMenu.getMenuInflater().inflate(R.menu.menu_main, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_delete_all) {
                showDeleteAllConfirmation();
                return true;
            } else if (id == R.id.menu_about) {
                showAboutDialog();
                return true;
            } else if (id == R.id.menu_logout) { // ← THÊM CASE NÀY
                showLogoutConfirmation();
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    /**
     * Show logout confirmation
     */
    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logout();
                    Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                    navigateToLoginActivity();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Show hike options dialog
     */
    private void showHikeOptionsDialog(Hike hike) {
        String[] options = {"View Details", "Edit", "Delete"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(hike.getName());
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0: // View Details
                    Intent detailIntent = new Intent(MainActivity.this, HikeDetailActivity.class);
                    detailIntent.putExtra("HIKE_ID", hike.getId());
                    startActivity(detailIntent);
                    break;
                case 1: // Edit
                    Intent editIntent = new Intent(MainActivity.this, AddEditHikeActivity.class);
                    editIntent.putExtra("HIKE_ID", hike.getId());
                    startActivity(editIntent);
                    break;
                case 2: // Delete
                    showDeleteConfirmation(hike);
                    break;
            }
        });
        builder.show();
    }

    /**
     * Show delete confirmation for single hike
     */
    private void showDeleteConfirmation(Hike hike) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_delete_title))
                .setMessage(getString(R.string.dialog_delete_message))
                .setPositiveButton(getString(R.string.btn_delete), (dialog, which) -> {
                    databaseHelper.deleteHike(hike.getId());
                    loadHikes();
                    Toast.makeText(MainActivity.this,
                            getString(R.string.toast_hike_deleted),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show();
    }

    /**
     * Show delete all confirmation
     */
    private void showDeleteAllConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_delete_all_title))
                .setMessage(getString(R.string.dialog_delete_all_message))
                .setPositiveButton(getString(R.string.btn_delete), (dialog, which) -> {
                    databaseHelper.deleteAllHikes();
                    loadHikes();
                    Toast.makeText(MainActivity.this,
                            getString(R.string.toast_all_deleted),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show();
    }

    /**
     * Show about dialog
     */
    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.menu_about))
                .setMessage(getString(R.string.about_text))
                .setPositiveButton("OK", null)
                .show();
    }
}
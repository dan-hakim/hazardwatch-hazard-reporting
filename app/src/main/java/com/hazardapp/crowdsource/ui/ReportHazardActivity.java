package com.hazardapp.crowdsource.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Geocoder;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.hazardapp.crowdsource.HazardApplication;
import com.hazardapp.crowdsource.R;
import com.hazardapp.crowdsource.model.Hazard;
import com.hazardapp.crowdsource.model.HazardRepository;

import java.util.List;
import java.util.Locale;

public class ReportHazardActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 200;

    private AutoCompleteTextView categoryDropdown;
    private TextInputEditText descriptionInput;
    private TextView locationStatusText;
    private CircularProgressIndicator progressBar;
    private com.google.android.material.button.MaterialButton submitButton;

    private FusedLocationProviderClient fusedLocationClient;
    private HazardRepository hazardRepository;

    private Double currentLat = null;
    private Double currentLng = null;
    private String currentAddress = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_hazard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        categoryDropdown = findViewById(R.id.categoryDropdown);
        descriptionInput = findViewById(R.id.editDescription);
        locationStatusText = findViewById(R.id.textLocationStatus);
        progressBar = findViewById(R.id.progressBar);
        submitButton = findViewById(R.id.buttonSubmit);

        String[] categories = getResources().getStringArray(R.array.hazard_categories);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, categories);
        categoryDropdown.setAdapter(adapter);
        categoryDropdown.setText(categories[0], false); // sensible default

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        hazardRepository = new HazardRepository();

        submitButton.setOnClickListener(v -> submitReport());

        fetchCurrentLocation();
    }

    @SuppressLint("MissingPermission")
    private void fetchCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        progressBar.setVisibility(android.view.View.VISIBLE);
        locationStatusText.setText(R.string.locating);
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            progressBar.setVisibility(android.view.View.GONE);
            if (location == null) {
                locationStatusText.setText(R.string.location_unavailable);
                return;
            }
            currentLat = location.getLatitude();
            currentLng = location.getLongitude();
            currentAddress = reverseGeocode(currentLat, currentLng);
            locationStatusText.setText(String.format(Locale.US, "%s · %.5f, %.5f",
                    getString(R.string.location_ready), currentLat, currentLng));
        });
    }

    private String reverseGeocode(double lat, double lng) {
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<android.location.Address> results = geocoder.getFromLocation(lat, lng, 1);
            if (results != null && !results.isEmpty()) {
                return results.get(0).getAddressLine(0);
            }
        } catch (Exception ignored) { }
        return "";
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            fetchCurrentLocation();
        } else {
            locationStatusText.setText(R.string.location_permission_denied);
        }
    }

    private void submitReport() {
        String description = descriptionInput.getText() != null
                ? descriptionInput.getText().toString().trim() : "";

        if (description.isEmpty()) {
            descriptionInput.setError(getString(R.string.error_description_required));
            return;
        }
        if (currentLat == null || currentLng == null) {
            Toast.makeText(this, R.string.error_no_location, Toast.LENGTH_LONG).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences(HazardApplication.PREFS_NAME, MODE_PRIVATE);
        String reporterName = prefs.getString(HazardApplication.KEY_USER_NAME, "Anonymous");
        String category = categoryDropdown.getText().toString();
        String deviceInfo = buildDeviceInfo();

        Hazard hazard = new Hazard(reporterName, category, description,
                currentLat, currentLng, deviceInfo, currentAddress);

        setLoading(true);
        hazardRepository.submitHazard(hazard, new HazardRepository.SubmitListener() {
            @Override
            public void onSuccess() {
                setLoading(false);
                Toast.makeText(ReportHazardActivity.this, R.string.hazard_submitted, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Exception e) {
                setLoading(false);
                Toast.makeText(ReportHazardActivity.this,
                        getString(R.string.error_submit_failed, e.getMessage()), Toast.LENGTH_LONG).show();
            }
        });
    }

    private String buildDeviceInfo() {
        return String.format(Locale.US, "%s %s | Android %s (SDK %d) | HazardApp v1.0",
                Build.MANUFACTURER, Build.MODEL, Build.VERSION.RELEASE, Build.VERSION.SDK_INT);
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? android.view.View.VISIBLE : android.view.View.GONE);
        submitButton.setEnabled(!loading);
    }
}
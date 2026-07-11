package com.hazardapp.crowdsource.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.splashscreen.SplashScreen;
import android.animation.ObjectAnimator;
import android.animation.AnimatorSet;
import android.view.animation.AnticipateInterpolator;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.MarkerOptions;
import com.hazardapp.crowdsource.HazardApplication;
import com.hazardapp.crowdsource.R;
import com.hazardapp.crowdsource.model.Hazard;
import com.hazardapp.crowdsource.model.HazardRepository;
import com.hazardapp.crowdsource.util.BitmapHelper;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Main map screen:
 *  - Shows the user's current location.
 *  - Downloads hazard markers dynamically from Firestore (never hard-coded).
 *  - Different icons per hazard category.
 *  - Tapping a marker shows report details (reporter, time, description).
 *  - FAB opens ReportHazardActivity to crowdsource a new hazard.
 */
public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;

    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    private HazardRepository hazardRepository;
    private ListenerRegistration hazardListener;
    private final Map<String, Marker> markerMap = new HashMap<>();

    // Custom per-category marker icons (rendered once and reused for every marker)
    private BitmapDescriptor roadHazardIcon;
    private BitmapDescriptor environmentalHazardIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);

        splashScreen.setOnExitAnimationListener(splashScreenView -> {
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(
                    splashScreenView.getIconView(), View.SCALE_X, 1f, 0.7f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(
                    splashScreenView.getIconView(), View.SCALE_Y, 1f, 0.7f);
            ObjectAnimator fade = ObjectAnimator.ofFloat(
                    splashScreenView.getView(), View.ALPHA, 1f, 0f);

            AnimatorSet animatorSet = new AnimatorSet();
            animatorSet.playTogether(scaleX, scaleY, fade);
            animatorSet.setDuration(350L);
            animatorSet.setInterpolator(new AnticipateInterpolator());
            animatorSet.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    splashScreenView.remove();
                }
            });
            animatorSet.start();
        });

        setContentView(R.layout.activity_main);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.app_name);
        }

        hazardRepository = new HazardRepository();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        findViewById(R.id.fabReportHazard).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ReportHazardActivity.class));
        });

        ensureUserNameCaptured();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        } else if (id == R.id.action_toggle_theme) {
            toggleNightMode();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void toggleNightMode() {
        SharedPreferences prefs = getSharedPreferences(HazardApplication.PREFS_NAME, MODE_PRIVATE);
        boolean isNight = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        int newMode = isNight ? AppCompatDelegate.MODE_NIGHT_NO : AppCompatDelegate.MODE_NIGHT_YES;
        prefs.edit().putInt(HazardApplication.KEY_NIGHT_MODE, newMode).apply();
        AppCompatDelegate.setDefaultNightMode(newMode);
    }

    /** Ask once for the reporter's display name, used when they submit hazards later. */
    private void ensureUserNameCaptured() {
        SharedPreferences prefs = getSharedPreferences(HazardApplication.PREFS_NAME, MODE_PRIVATE);
        String existing = prefs.getString(HazardApplication.KEY_USER_NAME, null);
        if (existing != null) return;

        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint(R.string.hint_your_name);

        new AlertDialog.Builder(this)
                .setTitle(R.string.welcome_title)
                .setMessage(R.string.welcome_message)
                .setView(input)
                .setCancelable(false)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) name = "Anonymous";
                    prefs.edit().putString(HazardApplication.KEY_USER_NAME, name).apply();
                })
                .show();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        googleMap.getUiSettings().setZoomControlsEnabled(true);

        roadHazardIcon = BitmapHelper.vectorToBitmapDescriptor(this, R.drawable.ic_marker_road);
        environmentalHazardIcon = BitmapHelper.vectorToBitmapDescriptor(this, R.drawable.ic_marker_environmental);

        enableUserLocation();
        subscribeToHazardMarkers();

        googleMap.setOnMarkerClickListener(marker -> {
            marker.showInfoWindow();
            return true;
        });
    }

    @SuppressLint("MissingPermission")
    private void enableUserLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }
        googleMap.setMyLocationEnabled(true);
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                LatLng here = new LatLng(location.getLatitude(), location.getLongitude());
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(here, 15f));
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableUserLocation();
        } else {
            Toast.makeText(this, R.string.location_permission_denied, Toast.LENGTH_LONG).show();
        }
    }

    /** Live updates: markers are pulled from Firestore, never hard-coded in the app. */
    private void subscribeToHazardMarkers() {
        hazardListener = hazardRepository.listenForHazards(new HazardRepository.HazardListListener() {
            @Override
            public void onUpdate(List<Hazard> hazards) {
                renderMarkers(hazards);
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(MainActivity.this,
                        getString(R.string.error_loading_hazards, e.getMessage()),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void renderMarkers(List<Hazard> hazards) {
        if (googleMap == null) return;
        googleMap.clear();
        markerMap.clear();

        SimpleDateFormat fmt = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());

        for (Hazard h : hazards) {
            LatLng position = new LatLng(h.getLatitude(), h.getLongitude());

            BitmapDescriptor icon = Hazard.CATEGORY_ROAD.equals(h.getCategory())
                    ? roadHazardIcon           // custom orange warning-triangle pin
                    : environmentalHazardIcon; // custom blue water-droplet pin

            String when = h.getReportedAt() != null ? fmt.format(h.getReportedAt()) : "";
            String snippet = h.getDescription() + "\nBy: " + h.getReporterName() + "\n" + when;

            Marker marker = googleMap.addMarker(new MarkerOptions()
                    .position(position)
                    .title(h.getCategory())
                    .snippet(snippet)
                    .icon(icon));

            if (marker != null && h.getId() != null) {
                markerMap.put(h.getId(), marker);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (hazardListener != null) hazardListener.remove();
    }
}

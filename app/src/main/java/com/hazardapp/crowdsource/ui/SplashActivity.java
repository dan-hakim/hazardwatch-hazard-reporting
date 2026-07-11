package com.hazardapp.crowdsource.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.hazardapp.crowdsource.R;

public class SplashActivity extends AppCompatActivity {

    private static final long TRANSITION_DELAY_MS = 1500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this); // brief system-level splash, hands off to us instantly
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View iconCard = findViewById(R.id.splashIconCard);
        View appName = findViewById(R.id.splashAppName);
        View tagline = findViewById(R.id.splashTagline);
        View progress = findViewById(R.id.splashProgress);

        // Set starting state for the entrance animation
        iconCard.setScaleX(0.6f);
        iconCard.setScaleY(0.6f);
        iconCard.setAlpha(0f);
        appName.setTranslationY(40f);
        appName.setAlpha(0f);
        tagline.setTranslationY(30f);
        tagline.setAlpha(0f);
        progress.setAlpha(0f);

        iconCard.animate().scaleX(1f).scaleY(1f).alpha(1f)
                .setStartDelay(100).setDuration(450)
                .setInterpolator(new OvershootInterpolator(1.4f)).start();

        appName.animate().translationY(0f).alpha(1f)
                .setStartDelay(400).setDuration(350).start();

        tagline.animate().translationY(0f).alpha(1f)
                .setStartDelay(500).setDuration(350).start();

        progress.animate().alpha(1f)
                .setStartDelay(700).setDuration(300).start();

        new Handler(Looper.getMainLooper()).postDelayed(this::goToMainActivity, TRANSITION_DELAY_MS);
    }

    private void goToMainActivity() {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }
}
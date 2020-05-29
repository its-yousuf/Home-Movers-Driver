package com.fyp.furnituredriverapp.activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.classess.UtilityClass;
import com.fyp.furnituredriverapp.models.DriverModel;
import com.google.gson.Gson;

import java.util.Arrays;

import pl.droidsonroids.gif.GifImageView;


public class SplashScreenActivity extends AppCompatActivity {

    private static final String TAG = "SplashScreenActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // UI controls
    private GifImageView imageGIF;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);
        bindControls();
        if (checkAllPermissions()) {
            checkIfAlreadyLoggedIn();
        }
    }

    @SuppressLint("NewApi")
    private boolean checkAllPermissions() {
        String[] permissionArray = new String[1];
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionArray[permissionArray.length - 1] = Manifest.permission.ACCESS_FINE_LOCATION;
            permissionArray = Arrays.copyOf(permissionArray, permissionArray.length + 1);
        } if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionArray[permissionArray.length - 1] = Manifest.permission.ACCESS_COARSE_LOCATION;
            permissionArray = Arrays.copyOf(permissionArray, permissionArray.length + 1);
        } if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            permissionArray[permissionArray.length - 1] = Manifest.permission.CALL_PHONE;
            permissionArray = Arrays.copyOf(permissionArray, permissionArray.length + 1);
        }

        if (permissionArray.length == 1) {
            return true;
        } else {
            permissionArray = Arrays.copyOf(permissionArray, permissionArray.length - 1);
            requestPermissions(permissionArray, 1);
            return false;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 1) {
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults.length > 0 && grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(activity, "Permissions were not granted, some features will be disabled.", Toast.LENGTH_LONG).show();
                    checkIfAlreadyLoggedIn();
                    return;
                }
            }
            checkIfAlreadyLoggedIn();
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    private void bindControls() {
        activity = SplashScreenActivity.this;
        utilityClass = new UtilityClass(activity);
        // UI controls
        imageGIF = findViewById(R.id.gif);
    }

    private void checkIfAlreadyLoggedIn() {
        String driverJson = utilityClass.getValueFromSharedPreference("driverJson");
        Gson gson = new Gson();
        DriverModel driverModel = gson.fromJson(driverJson, DriverModel.class);
        if (driverModel != null) {
            startActivity(new Intent(activity, MainActivity.class));
        } else {
            openLoginActivity();
        }
    }


    private void openLoginActivity() {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                SplashScreenActivity.this.startActivity(new Intent(activity, LoginActivity.class));
                SplashScreenActivity.this.finish();
            }
        },6000 );
    }
}

package com.fyp.furnituredriverapp.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.ViewPager;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.fragments.HistoryFragment;
import com.fyp.furnituredriverapp.fragments.MapFragment;
import com.gauravk.bubblenavigation.BubbleNavigationLinearView;
import com.gauravk.bubblenavigation.listener.BubbleNavigationChangeListener;

public class MainActivity extends AppCompatActivity implements BubbleNavigationChangeListener {

    private static final String TAG = "MapActivity";
    private Activity activity;
    // UI controls
    private ViewPager fragmentVP;
    // Bubble navigation variables
    public BubbleNavigationLinearView bottomNLV;
    private int previousPosition;
    private Toolbar toolbar;
    private AppCompatTextView toolbarTitleTV;
    //Fragment variables
    private FragmentManager fragmentManager;
    private FragmentTransaction fragmentTransaction;
    private Fragment fragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        bindControls();
        bindListeners();
        setUpToolbar();
        setUpHomePage();
        getValuesFromSharedPreference();
    }

    private void bindControls() {
        activity = MainActivity.this;
        // UI controls
        bottomNLV = findViewById(R.id.bottomNLV);
        toolbar = findViewById(R.id.toolbar);
        toolbarTitleTV = toolbar.findViewById(R.id.toolbarTitleTV);
    }

    private void bindListeners() {
        bottomNLV.setNavigationChangeListener(this);
    }

    private void setUpToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
    }

    private void setUpHomePage() {
        setUpFragment(new MapFragment(), 0, 0);
        toolbarTitleTV.setText("Map");
    }

    private void getValuesFromSharedPreference(){
        SharedPreferences sharedPreferences = getSharedPreferences("driverDetails", MODE_PRIVATE);
        String requestID = sharedPreferences.getString("requestID", null);
        if (requestID != null) {
            bottomNLV.setVisibility(View.GONE);
        }
    }

    private void setUpFragment(Fragment frag, int startAnimation, int endAnimation) {
        fragmentManager = getSupportFragmentManager();
        fragmentTransaction = fragmentManager.beginTransaction();
        fragment = frag;
        fragmentTransaction.setCustomAnimations(startAnimation, endAnimation);
        fragmentTransaction.replace(R.id.fragment_container, fragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commit();

    }

    @Override
    public void onNavigationChanged(View view, int position) {
        if (!(previousPosition == position)) {
            previousPosition = position;
            String title = "";
            int startAnimation = 0, endAnimation = 0;
            if (position == 0) {
                fragment = new MapFragment();
                title = "Map";
                startAnimation = R.anim.slide_in_right;
                endAnimation = R.anim.slide_out_right;
            } else if (position == 1) {
                fragment = new HistoryFragment();
                title = "History";
                startAnimation = R.anim.slide_in_left;
                endAnimation = R.anim.slide_out_left;
            }
            toolbarTitleTV.setText(title);
            setUpFragment(fragment, startAnimation, endAnimation);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.activity_main_toolbar_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_logout) {
            showLogoutDialog();
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(activity, ProfileActivity.class));
        }
        return super.onOptionsItemSelected(item);
    }

    private void showLogoutDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("LOGOUT");
        builder.setMessage("Do you want to logout?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                logoutMethod();
            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void logoutMethod() {
        SharedPreferences.Editor editor = activity.getSharedPreferences("driverDetails", MODE_PRIVATE).edit();
        editor.clear().apply();
        finish();
        startActivity(new Intent(activity, LoginActivity.class));
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
    }

    @Override
    public void onBackPressed() {
        showExitDialog();
    }

    private void showExitDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("EXIT APPLICATION");
        builder.setMessage("Do you wish to exit the application?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finishAffinity();
            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }
}

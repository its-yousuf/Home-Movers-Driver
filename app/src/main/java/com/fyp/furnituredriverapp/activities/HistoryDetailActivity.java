package com.fyp.furnituredriverapp.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatRatingBar;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.FrameLayout;

import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.adapters.FurnitureRVAdapter;
import com.fyp.furnituredriverapp.classess.FetchURL;
import com.fyp.furnituredriverapp.classess.UtilityClass;
import com.fyp.furnituredriverapp.interfaces.TaskLoadedCallback;
import com.fyp.furnituredriverapp.models.HistoryModel;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class HistoryDetailActivity extends AppCompatActivity implements OnMapReadyCallback, TaskLoadedCallback {

    private static final String TAG = "HistoryDetailActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // Google Map
    private GoogleMap mMap;
    private Polyline currentPolyline;
    // UI controls
    private AppCompatTextView dateTimeTV, cargoTypeNameTV, totalFareTV, userNameTV, pickUpTV, dropOffTV, toolbarTitleTV;
    private AppCompatRatingBar ratingRB;
    private FrameLayout mapFL;
    private RecyclerView furnitureRV;
    private HistoryModel historyModel;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_detail);

        bindControls();
        bindListeners();
        setUpToolbar();
        getValuesOnCreate();
        setUpMap();
    }

    private void bindControls() {
        activity = HistoryDetailActivity.this;
        utilityClass = new UtilityClass(activity);
        // UI controls
        dateTimeTV = findViewById(R.id.dateTimeTV);
        cargoTypeNameTV = findViewById(R.id.cargoTypeNameTV);
        totalFareTV = findViewById(R.id.totalFareTV);
        userNameTV = findViewById(R.id.userNameTV);
        pickUpTV = findViewById(R.id.pickUpTV);
        dropOffTV = findViewById(R.id.dropOffTV);
        toolbar = findViewById(R.id.toolbar);
        toolbarTitleTV = toolbar.findViewById(R.id.toolbarTitleTV);
        mapFL = findViewById(R.id.mapFL);
        furnitureRV = findViewById(R.id.furnitureRV);
        ratingRB = findViewById(R.id.ratingRB);
    }

    private void bindListeners() {
    }

    private void setUpToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbarTitleTV.setText("Details");
    }

    private void getValuesOnCreate() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            historyModel = (HistoryModel) bundle.getSerializable("historyModel");
        }
    }

    private void setUpMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setMyLocationEnabled(false);
        mMap.getUiSettings().setAllGesturesEnabled(false);
        mMap.setOnMapClickListener(null);
        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(Marker marker) {
                return true;
            }
        });
        mMap.getUiSettings().setMapToolbarEnabled(false);
        mMap.getUiSettings().setZoomControlsEnabled(false);
        showData();
    }

    private void showData() {
        LatLng pickUpLatLng = new LatLng(historyModel.getPickUpLocation().getLatitude(), historyModel.getPickUpLocation().getLongitude());
        LatLng dropOffLatLng = new LatLng(historyModel.getDropOffLocation().getLatitude(), historyModel.getDropOffLocation().getLongitude());
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        MarkerOptions pickUpOptions = new MarkerOptions()
                .position(pickUpLatLng)
                .draggable(false)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
        Marker pickUpMarker = mMap.addMarker(pickUpOptions);
        builder.include(pickUpMarker.getPosition());

        MarkerOptions dropOffOptions = new MarkerOptions()
                .position(dropOffLatLng)
                .draggable(false)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
        Marker dropOffMarker = mMap.addMarker(dropOffOptions);
        builder.include(dropOffMarker.getPosition());

        LatLngBounds bounds = builder.build();

        int width = mapFL.getWidth();
        Double temp = mapFL.getHeight() / 1.5;
        int height = temp.intValue();
        int padding = (int) (width * 0.10); // offset from edges of the map 10% of screen

        CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, width, height, padding);

        mMap.moveCamera(cu);

        new FetchURL(activity).execute(getUrl(pickUpLatLng, dropOffLatLng, "driving"), "driving");

        dateTimeTV.setText(historyModel.getRequestDateTime());
        totalFareTV.setText("Rs. " + historyModel.getTotalFare());
        ratingRB.setRating(historyModel.getRating());
        cargoTypeNameTV.setText(historyModel.getCargoTypeModel().getCargoName());
        pickUpTV.setText(getAddress(pickUpLatLng));
        dropOffTV.setText(getAddress(dropOffLatLng));
        userNameTV.setText(historyModel.getUserModel().getName());
        FurnitureRVAdapter adapter = new FurnitureRVAdapter(activity, historyModel.getFurnitureModelList());
        furnitureRV.setHasFixedSize(true);
        furnitureRV.setLayoutManager(new LinearLayoutManager(activity));
        furnitureRV.setAdapter(adapter);
    }

    private String getUrl(LatLng origin, LatLng dest, String directionMode) {
        // https://maps.googleapis.com/maps/api/directions/json?origin=24.928723,67.040282&destination=24.946630,67.053458&mode=driving&key=AIzaSyDB2Pj5abCnCtwoMAxvHmdCJC_40suXT64
        // Origin of route
        String str_origin = "origin=" + origin.latitude + "," + origin.longitude;
        // Destination of route
        String str_dest = "destination=" + dest.latitude + "," + dest.longitude;
        // Mode
        String mode = "mode=" + directionMode;
        // Building the parameters to the web service
        String parameters = str_origin + "&" + str_dest + "&" + mode;
        // Output format
        String output = "json";
        // Building the url to the web service
        String url = "https://maps.googleapis.com/maps/api/directions/" + output + "?" + parameters + "&key=" + activity.getString(R.string.google_maps_key);
        return url;
    }

    @Override
    public void onTaskDone(Object... values) {
        if (currentPolyline != null)
            currentPolyline.remove();
        currentPolyline = mMap.addPolyline((PolylineOptions) values[0]);
    }

    private String getAddress(LatLng latLng) {
        try {
            Geocoder geocoder = new Geocoder(activity);
            List<Address> list = new ArrayList<>();
            list = geocoder.getFromLocation(latLng.latitude, latLng.longitude,1);
            if (list.size() > 0) {
                Address address = list.get(0);
                return address.getAddressLine(0);
            } else {
                return "";
            }
        } catch (IOException e) {
            Log.e(TAG, "getAddress: IOException: " + e.getMessage());
            return "";
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
        }
        return super.onOptionsItemSelected(item);
    }
}

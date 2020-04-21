package com.fyp.furnituredriverapp.fragments;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.classess.FetchURL;
import com.fyp.furnituredriverapp.classess.UtilityClass;
import com.fyp.furnituredriverapp.interfaces.TaskLoadedCallback;
import com.fyp.furnituredriverapp.models.DriverModel;
import com.fyp.furnituredriverapp.models.RequestModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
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
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static android.content.Context.MODE_PRIVATE;

public class MapFragment extends Fragment implements OnMapReadyCallback, View.OnClickListener, TaskLoadedCallback {

    private static final String TAG = "MapFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    private Fragment fragment;
    private Iterator<Map.Entry<String, RequestModel>> requestListIterator;
    private Map.Entry<String, RequestModel> request;
    private String requestID, pickUpAdd, dropOffAdd;
    private DriverModel driverModel;
    // UI controls
    private RelativeLayout permissionRL, dashboardRL, userDetailsRL;
    private FloatingActionButton currentLocationFAB, callFAB;
    private AppCompatTextView pickUpTV, dropOffTV, userNameTV;
    private AppCompatButton startRideBN;
    // Google map variables
    private GoogleMap mMap;
    private static final float DEFAULT_ZOOM = 15f;
    private FusedLocationProviderClient mFusedLocationProviderClient;
    private LatLng currentLatLng, pickUpLatLng, dropOffLatLng;
    private Polyline currentPolyline;
    // Dialog UI controls
    private AlertDialog rideRequestDialog;
    private AppCompatButton dialog_rejectBN, dialog_acceptBN;
    private AppCompatTextView dialog_pickUpTV, dialog_dropOffTV, dialog_userNameTV;
    // Firebase variables
    private DatabaseReference firebaseRTDB;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);

        bindControls(view);
        bindListeners();
        getValuesFromSharedPreference();
        if (checkAllPermissions()) {
            setMap();
        } else {
            dashboardRL.setVisibility(View.GONE);
            permissionRL.setVisibility(View.VISIBLE);
        }
        return view;
    }


    private void bindControls(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(activity);
        fragment = this;
        // UI controls
        currentLocationFAB = view.findViewById(R.id.currentLocationFAB);
        permissionRL = view.findViewById(R.id.permissionRL);
        dashboardRL = view.findViewById(R.id.dashboardRL);
        userDetailsRL = view.findViewById(R.id.userDetailsRL);
        userNameTV = view.findViewById(R.id.userNameTV);
        pickUpTV = view.findViewById(R.id.pickUpTV);
        dropOffTV = view.findViewById(R.id.dropOffTV);
        callFAB = view.findViewById(R.id.callFAB);
        startRideBN = view.findViewById(R.id.startRideBN);
        // Firebase variables
        firebaseRTDB = FirebaseDatabase.getInstance().getReference();
    }

    private void bindListeners() {
        currentLocationFAB.setOnClickListener(this);
        callFAB.setOnClickListener(this);
    }

    private void getValuesFromSharedPreference() {
        requestID = utilityClass.getValueFromSharedPreference("requestID");
        String driverJson = utilityClass.getValueFromSharedPreference("driverJson");
        Gson gson = new Gson();
        driverModel = gson.fromJson(driverJson, DriverModel.class);
    }

    @SuppressLint("NewApi")
    private boolean checkAllPermissions() {
        String[] permissionArray = new String[1];
        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionArray[permissionArray.length - 1] = Manifest.permission.ACCESS_FINE_LOCATION;
            permissionArray = Arrays.copyOf(permissionArray, permissionArray.length + 1);
        } if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionArray[permissionArray.length - 1] = Manifest.permission.ACCESS_COARSE_LOCATION;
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
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults.length > 0 && grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(activity, "Some permission were not given, Allow access to use the app.", Toast.LENGTH_LONG).show();
                    dashboardRL.setVisibility(View.GONE);
                    permissionRL.setVisibility(View.VISIBLE);
                    return;
                } if (i == (grantResults.length - 1)) {
                    dashboardRL.setVisibility(View.VISIBLE);
                    permissionRL.setVisibility(View.GONE);
                    setMap();
                }
            }

        }
    }

    private void setMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        getCurrentLocation();
        mMap.setMyLocationEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);
        mMap.setOnCameraMoveListener(new GoogleMap.OnCameraMoveListener() {
            @Override
            public void onCameraMove() {
                currentLocationFAB.setVisibility(View.VISIBLE);
            }
        });

        if (requestID != null) {
            showAcceptedRide(requestID);
        } else {
            firebaseRTDB.child("Request").addValueEventListener(allPendingRequestsListener);
        }
    }

    private void getCurrentLocation() {
        mFusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(activity);
        try {
            final Task location = mFusedLocationProviderClient.getLastLocation();
            location.addOnCompleteListener(new OnCompleteListener() {
                @SuppressLint("RestrictedApi")
                @Override
                public void onComplete(@NonNull Task task) {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "onComplete: found location!");
                        Location currentLocation = (Location) task.getResult();
                        currentLatLng = new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude());
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude()), DEFAULT_ZOOM));
                    } else {
                        Log.d(TAG, "onFailed: current location is null");
                        Toast.makeText(activity, "unable to get current location", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } catch (SecurityException e) {
            Log.e(TAG, "getCurrentLocation: SecurityException: " + e.getMessage());
        }
    }

    private ValueEventListener allPendingRequestsListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
            HashMap<String, RequestModel> requestList = new HashMap<>();
            for (DataSnapshot singleRequest: dataSnapshot.getChildren()) {
                String requestStatus = singleRequest.child("requestStatus").getValue(String.class);
                if (requestStatus.equalsIgnoreCase("pending")) {
                    requestList.put(singleRequest.getKey(), singleRequest.getValue(RequestModel.class));
                }
            }
            showRideRequestDialog(requestList);
        }

        @Override
        public void onCancelled(@NonNull DatabaseError databaseError) {
            Toast.makeText(activity, "" + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e(TAG, "allPendingRequestsListener: onCancelled: " + databaseError);
        }
    };


    private void showRideRequestDialog(HashMap<String, RequestModel> requestList) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_ride_request, null);
        builder.setView(dialogView);

        rideRequestDialog = builder.create();
        rideRequestDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        rideRequestDialog.setCanceledOnTouchOutside(false);
        rideRequestDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        bindDialogControls(dialogView);
        bindDialogListeners();
        getIterableRequestList(requestList);
    }

    private void bindDialogControls(View dialogView) {
        // Dialog UI controls
        dialog_acceptBN = dialogView.findViewById(R.id.dialog_acceptBN);
        dialog_rejectBN = dialogView.findViewById(R.id.dialog_rejectBN);
        dialog_userNameTV = dialogView.findViewById(R.id.dialog_userNameTV);
        dialog_pickUpTV = dialogView.findViewById(R.id.dialog_pickUpTV);
        dialog_dropOffTV = dialogView.findViewById(R.id.dialog_dropOffTV);
    }

    private void bindDialogListeners() {
        dialog_acceptBN.setOnClickListener(this);
        dialog_rejectBN.setOnClickListener(this);
    }

    private void getIterableRequestList(HashMap<String, RequestModel> requestList) {
        if (requestList.size() != 0) {
            requestListIterator = requestList.entrySet().iterator();
            showDialogData();
        }
    }

    private void showDialogData() {
        if (requestListIterator.hasNext()) {
            if (rideRequestDialog.isShowing()) {
                rideRequestDialog.dismiss();
            }
            request = requestListIterator.next();
            dialog_userNameTV.setText(request.getValue().userModel.getName() + request.getKey());
            pickUpLatLng = new LatLng(request.getValue().pickUpLocation.getLatitude(), request.getValue().pickUpLocation.getLongitude());
            pickUpAdd = getAddress(pickUpLatLng);
            dialog_pickUpTV.setText(pickUpAdd);
            dropOffLatLng = new LatLng(request.getValue().dropOffLocation.getLatitude(), request.getValue().dropOffLocation.getLongitude());
            dropOffAdd = getAddress(dropOffLatLng);
            dialog_dropOffTV.setText(dropOffAdd);
            rideRequestDialog.show();
        } else {
            rideRequestDialog.dismiss();
        }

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
    public void onClick(View v) {
        if (v == currentLocationFAB) {
            getCurrentLocation();
            currentLocationFAB.setVisibility(View.GONE);
        } else if (v == dialog_rejectBN) {
            showDialogData();
        } else if (v == dialog_acceptBN) {
            utilityClass.putValueInSharedPreference("requestID", request.getKey());
            firebaseRTDB.child("Request").removeEventListener(allPendingRequestsListener);
            DatabaseReference acceptedRequest = firebaseRTDB.child("Request").child(request.getKey());
            Map<String,Object> values = new HashMap<>();
            values.put("requestStatus", "accepted");
            values.put("driverModel", driverModel);
            acceptedRequest.updateChildren(values);
            activity.findViewById(R.id.bottomNLV).setVisibility(View.GONE);
            rideRequestDialog.dismiss();
            showAcceptedRide(request.getKey());
        }
    }

    private void showAcceptedRide(String key) {
        firebaseRTDB.child("Request").child(key).addListenerForSingleValueEvent(acceptedRequestListener);
    }

    private ValueEventListener acceptedRequestListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
            RequestModel requestModel = dataSnapshot.getValue(RequestModel.class);
            userNameTV.setText(requestModel.userModel.getName());
            pickUpLatLng = new LatLng(requestModel.pickUpLocation.getLatitude(), requestModel.pickUpLocation.getLongitude());
            pickUpAdd = getAddress(pickUpLatLng);
            pickUpTV.setText(pickUpAdd);
            dropOffLatLng = new LatLng(requestModel.dropOffLocation.getLatitude(), requestModel.dropOffLocation.getLongitude());
            dropOffAdd = getAddress(dropOffLatLng);
            dropOffTV.setText(dropOffAdd);
            showAnimatedRL(userDetailsRL, R.anim.relative_layout_bottom_up);
            showCurrentLocationToPickUpLocation();
        }

        @Override
        public void onCancelled(@NonNull DatabaseError databaseError) {
            Toast.makeText(activity, "" + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e(TAG, "onCancelled: " + databaseError);
        }
    };

    private void showAnimatedRL(RelativeLayout view, int animationID) {
        Animation animation = AnimationUtils.loadAnimation(activity, animationID);
        view.startAnimation(animation);
        view.setVisibility(View.VISIBLE);
    }

    private void showCurrentLocationToPickUpLocation() {
        mMap.clear();
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        MarkerOptions pickUpOptions = new MarkerOptions()
                .position(currentLatLng)
                .draggable(false)
                .title("Current Location")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
        Marker pickUpMarker = mMap.addMarker(pickUpOptions);
        builder.include(pickUpMarker.getPosition());

        MarkerOptions dropOffOptions = new MarkerOptions()
                .position(pickUpLatLng)
                .draggable(false)
                .title("Pick up location")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
        Marker dropOffMarker = mMap.addMarker(dropOffOptions);
        builder.include(dropOffMarker.getPosition());

        LatLngBounds bounds = builder.build();

        int width = getResources().getDisplayMetrics().widthPixels;
        Double temp =  getResources().getDisplayMetrics().heightPixels / 3.0;
        int height = temp.intValue();
        int padding = (int) (width * 0.10); // offset from edges of the map 10% of screen

        CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, width, height, padding);

        mMap.animateCamera(cu);

        new FetchURL(fragment).execute(getUrl(currentLatLng, pickUpLatLng, "driving"), "driving");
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
        String url = "https://maps.googleapis.com/maps/api/directions/" + output + "?" + parameters + "&key=" + getString(R.string.google_maps_key);
        return url;
    }

    @Override
    public void onTaskDone(Object... values) {
        if (currentPolyline != null)
            currentPolyline.remove();
        currentPolyline = mMap.addPolyline((PolylineOptions) values[0]);
    }
}

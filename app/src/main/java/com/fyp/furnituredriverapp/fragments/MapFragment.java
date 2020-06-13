package com.fyp.furnituredriverapp.fragments;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatRatingBar;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.adapters.FurnitureRVAdapter;
import com.fyp.furnituredriverapp.classess.FetchURL;
import com.fyp.furnituredriverapp.classess.UtilityClass;
import com.fyp.furnituredriverapp.interfaces.TaskLoadedCallback;
import com.fyp.furnituredriverapp.models.DriverLocation;
import com.fyp.furnituredriverapp.models.DriverModel;
import com.fyp.furnituredriverapp.models.HistoryModel;
import com.fyp.furnituredriverapp.models.RequestModel;
import com.fyp.furnituredriverapp.models.UserModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class MapFragment extends Fragment implements OnMapReadyCallback, View.OnClickListener, TaskLoadedCallback {

    private static final String TAG = "MapFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    private Fragment fragment;
    private List<String> rejectedRequestList;
    private HashMap<String, RequestModel> pendingRequestList;
    private Iterator<Map.Entry<String, RequestModel>> requestListIterator;
    private Map.Entry<String, RequestModel> request;
    private String requestID, pickUpAdd, dropOffAdd, historyDocId, userNumber;
    private DriverModel driverModel;
    private AlertDialog progressDialog;
    // UI controls
    private RelativeLayout permissionRL, dashboardRL, userDetailsRL;
    private LinearLayout viewLL, pickUpLL, dropOffLL;
    private FloatingActionButton currentLocationFAB, callFAB;
    private AppCompatTextView pickUpTV, dropOffTV, userNameTV;
    private AppCompatButton arriveBN, cancelBN;
    private RecyclerView furnitureRV;
    // Google map variables
    private GoogleMap mMap;
    private static final float DEFAULT_ZOOM = 15f;
    private FusedLocationProviderClient mFusedLocationProviderClient;
    private LatLng currentLatLng, pickUpLatLng, dropOffLatLng;
    private Polyline currentPolyline;
    // Dialog UI controls
    private AlertDialog rideRequestDialog, enterAmountDialog, ratingDialog;
    private AppCompatButton dialog_rejectBN, dialog_acceptBN, dialog_enterAmountBN, dialog_doneBN;
    private AppCompatTextView dialog_pickUpTV, dialog_dropOffTV, dialog_userNameTV, dialog_amountTV, dialog_workerTV, dialog_floorTV, dialog_titleTV;
    private AppCompatEditText dialog_amountET;
    private TextInputLayout dialog_amountTIL;
    private AppCompatRatingBar dialog_ratingRB;
    // Firebase variables
    private DatabaseReference firebaseRTDB;
    private DataSnapshot completedDataSnapshot;
    private FirebaseFirestore firebaseDB;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);

        bindControls(view);
        bindListeners();
        setUpProgressBar();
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
        // Firebase variables
        firebaseRTDB = FirebaseDatabase.getInstance().getReference();
        firebaseDB = FirebaseFirestore.getInstance();
        // UI controls
        currentLocationFAB = view.findViewById(R.id.currentLocationFAB);
        permissionRL = view.findViewById(R.id.permissionRL);
        dashboardRL = view.findViewById(R.id.dashboardRL);
        userDetailsRL = view.findViewById(R.id.userDetailsRL);
        userNameTV = view.findViewById(R.id.userNameTV);
        pickUpTV = view.findViewById(R.id.pickUpTV);
        dropOffTV = view.findViewById(R.id.dropOffTV);
        callFAB = view.findViewById(R.id.callFAB);
        arriveBN = view.findViewById(R.id.arriveBN);
        cancelBN = view.findViewById(R.id.cancelBN);
        viewLL = view.findViewById(R.id.viewLL);
        pickUpLL = view.findViewById(R.id.pickUpLL);
        dropOffLL = view.findViewById(R.id.dropOffLL);
        furnitureRV = view.findViewById(R.id.furnitureRV);

    }

    private void bindListeners() {
        currentLocationFAB.setOnClickListener(this);
        cancelBN.setOnClickListener(this);
        arriveBN.setOnClickListener(this);
        callFAB.setOnClickListener(this);
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void getValuesFromSharedPreference() {
        requestID = utilityClass.getValueFromSharedPreference("requestID");
        historyDocId = utilityClass.getValueFromSharedPreference("historyDocId");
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

        if (historyDocId != null) {
            String userName = utilityClass.getValueFromSharedPreference("userName");
            showRatingDialog(userName);
        } else if (requestID != null) {
            firebaseRTDB.child("Request").child(requestID).addValueEventListener(acceptedRequestListener);
        } else {
            rejectedRequestList = new ArrayList<>();
            pendingRequestList = new HashMap<>();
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

    private ValueEventListener acceptedRequestListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
            RequestModel requestModel = dataSnapshot.getValue(RequestModel.class);
            userNumber = requestModel.userModel.getNumber();
            if (requestModel.requestStatus.equalsIgnoreCase("cancelled")) {
                Toast.makeText(activity, "The ride has been cancelled.", Toast.LENGTH_SHORT).show();
                clearRequest();
                onMapReady(mMap);
            } else {
                userNameTV.setText(requestModel.userModel.getName());
                if (requestModel.requestStatus.equalsIgnoreCase("accepted")) {
                    pickUpLatLng = new LatLng(requestModel.pickUpLocation.getLatitude(), requestModel.pickUpLocation.getLongitude());
                    pickUpAdd = getAddress(pickUpLatLng);
                    pickUpTV.setText(pickUpAdd);
                    showAndHideViews(View.GONE, View.VISIBLE, View.GONE, View.GONE);
                    animateUserDetailRL(R.anim.relative_layout_bottom_up, View.VISIBLE, View.GONE, View.VISIBLE);
                    showCurrentLocationToAnotherLocation(pickUpLatLng, R.drawable.ic_pick_up, "Pick Up Location");
                } else if (requestModel.requestStatus.equalsIgnoreCase("arrived")) {
                    FurnitureRVAdapter adapter = new FurnitureRVAdapter(activity, requestModel.furnitureModelList);
                    furnitureRV.setHasFixedSize(true);
                    furnitureRV.setLayoutManager(new LinearLayoutManager(activity));
                    furnitureRV.setAdapter(adapter);
                    arriveBN.setText("Start Ride");
                    showAndHideViews(View.VISIBLE, View.GONE, View.GONE, View.GONE);
                    animateUserDetailRL(R.anim.relative_layout_bottom_up, View.VISIBLE, View.GONE, View.VISIBLE);
                    showCurrentLocationToAnotherLocation(pickUpLatLng, R.drawable.ic_pick_up, "Pick Up Location");
                } else if (requestModel.requestStatus.equalsIgnoreCase("started") || requestModel.requestStatus.equalsIgnoreCase("completed")) {
                    dropOffLatLng = new LatLng(requestModel.dropOffLocation.getLatitude(), requestModel.dropOffLocation.getLongitude());
                    dropOffAdd = getAddress(dropOffLatLng);
                    dropOffTV.setText(dropOffAdd);
                    arriveBN.setText("Complete Ride");
                    showAndHideViews(View.GONE, View.GONE, View.GONE, View.VISIBLE);
                    animateUserDetailRL(R.anim.relative_layout_bottom_up, View.VISIBLE, View.GONE, View.GONE);
                    if (requestModel.requestStatus.equalsIgnoreCase("started"))  {
                        showCurrentLocationToAnotherLocation(dropOffLatLng, R.drawable.ic_drop_off, "Drop Off Location");
                    } else if (requestModel.requestStatus.equalsIgnoreCase("completed")) {
                        completedDataSnapshot = dataSnapshot;
                        showEnterAmountDialog();
                    }
                }
            }
        }

        @Override
        public void onCancelled(@NonNull DatabaseError databaseError) {
            Toast.makeText(activity, "" + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e(TAG, "onCancelled: " + databaseError);
        }
    };

    private void clearRequest() {
        firebaseRTDB.child("Request").child(requestID).removeEventListener(acceptedRequestListener);
        requestID = null;
        utilityClass.putValueInSharedPreference("requestID", requestID);
        arriveBN.setText("Arrived");
        mMap.clear();
        rideRequestDialog = null;
        if (userDetailsRL.getVisibility() == View.VISIBLE) {
            animateUserDetailRL(R.anim.relative_layout_bottom_down, View.GONE, View.VISIBLE, View.GONE);
        }
    }

    private void showAndHideViews(int furnitureRVVisibility, int pickUpLLVisibility, int viewLLVisibility, int dropOffLLVisibility) {
        furnitureRV.setVisibility(furnitureRVVisibility);
        pickUpLL.setVisibility(pickUpLLVisibility);
        viewLL.setVisibility(viewLLVisibility);
        dropOffLL.setVisibility(dropOffLLVisibility);
    }

    private void showEnterAmountDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_amount, null);
        builder.setView(dialogView);

        bindAmountDialogControls(dialogView);
        bindAmountDialogListeners();
        setUpAmountDialogETTextWatcher();

        enterAmountDialog = builder.create();
        enterAmountDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        enterAmountDialog.setCanceledOnTouchOutside(false);
        enterAmountDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        enterAmountDialog.show();
    }

    private void bindAmountDialogControls(View dialogView) {
        dialog_amountET = dialogView.findViewById(R.id.dialog_amountET);
        dialog_amountTIL = dialogView.findViewById(R.id.dialog_amountTIL);
        dialog_enterAmountBN = dialogView.findViewById(R.id.dialog_enterAmountBN);
        dialog_amountTV = dialogView.findViewById(R.id.dialog_amountTV);
        dialog_amountTV.setText("Your ride with " + completedDataSnapshot.child("userModel").child("name").getValue(String.class) + " has been completed. The total amount is Rs. " + completedDataSnapshot.child("totalFare").getValue(Long.class));
    }

    private void bindAmountDialogListeners() {
        dialog_enterAmountBN.setOnClickListener(this);
    }

    private void setUpAmountDialogETTextWatcher() {
        dialog_amountET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String name = dialog_amountET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(name)) {
                    utilityClass.disableEditTextError(dialog_amountTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void animateUserDetailRL(int animationID, int userDetailVisibility, int bottomNLVVisibility, int cancelVisibility) {
        Animation animation = AnimationUtils.loadAnimation(activity, animationID);
        userDetailsRL.startAnimation(animation);
        userDetailsRL.setVisibility(userDetailVisibility);
        cancelBN.setVisibility(cancelVisibility);
        activity.findViewById(R.id.bottomNLV).setVisibility(bottomNLVVisibility);
    }

    private void showCurrentLocationToAnotherLocation(LatLng anotherLatLng, int locationIcon, String title) {
        mMap.clear();
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        MarkerOptions pickUpOptions = new MarkerOptions()
                .position(currentLatLng)
                .draggable(false)
                .title("Current Location")
                .icon(bitmapDescriptorFromVector(activity, R.drawable.ic_car));
        Marker pickUpMarker = mMap.addMarker(pickUpOptions);
        builder.include(pickUpMarker.getPosition());

        MarkerOptions dropOffOptions = new MarkerOptions()
                .position(anotherLatLng)
                .draggable(false)
                .title(title)
                .icon(bitmapDescriptorFromVector(activity, locationIcon));
        Marker dropOffMarker = mMap.addMarker(dropOffOptions);
        builder.include(dropOffMarker.getPosition());

        LatLngBounds bounds = builder.build();

        int width = getResources().getDisplayMetrics().widthPixels;
        Double temp =  getResources().getDisplayMetrics().heightPixels / 3.0;
        int height = temp.intValue();
        int padding = (int) (width * 0.10); // offset from edges of the map 10% of screen

        CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, width, height, padding);

        mMap.animateCamera(cu);

        new FetchURL(fragment).execute(getUrl(currentLatLng, anotherLatLng, "driving"), "driving");
    }

    private BitmapDescriptor bitmapDescriptorFromVector(Activity activity, @DrawableRes int vectorResId) {
        Drawable vectorDrawable = ContextCompat.getDrawable(activity, vectorResId);
        vectorDrawable.setBounds(0, 0, vectorDrawable.getIntrinsicWidth(), vectorDrawable.getIntrinsicHeight());
        Bitmap bitmap = Bitmap.createBitmap(vectorDrawable.getIntrinsicWidth(), vectorDrawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        vectorDrawable.draw(canvas);
        return BitmapDescriptorFactory.fromBitmap(bitmap);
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

    private ValueEventListener allPendingRequestsListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
            for (DataSnapshot singleRequest: dataSnapshot.getChildren()) {
                String requestStatus = singleRequest.child("requestStatus").getValue(String.class);
                if (requestStatus.equalsIgnoreCase("pending") && !pendingRequestList.containsKey(singleRequest.getKey())) {
                    pendingRequestList.put(singleRequest.getKey(), singleRequest.getValue(RequestModel.class));
                } else if (requestStatus.equalsIgnoreCase("cancelled") && pendingRequestList.containsKey(singleRequest.getKey())) {
                    if (request.getKey().equalsIgnoreCase(singleRequest.getKey())) {
                        if (rideRequestDialog != null && rideRequestDialog.isShowing()) {
                            Toast.makeText(activity, "The ride has been cancelled.", Toast.LENGTH_SHORT).show();
                            rideRequestDialog.dismiss();
                        }
                    }
                    pendingRequestList.remove(singleRequest.getKey());
                }
            }
            if (rideRequestDialog == null) {
                showRideRequestDialog(pendingRequestList);
            } else {
                getIterableRequestList(pendingRequestList);
            }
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

        bindRideRequestDialogControls(dialogView);
        bindRideRequestDialogListeners();
        getIterableRequestList(requestList);
    }

    private void bindRideRequestDialogControls(View dialogView) {
        // Dialog UI controls
        dialog_acceptBN = dialogView.findViewById(R.id.dialog_acceptBN);
        dialog_rejectBN = dialogView.findViewById(R.id.dialog_rejectBN);
        dialog_userNameTV = dialogView.findViewById(R.id.dialog_userNameTV);
        dialog_pickUpTV = dialogView.findViewById(R.id.dialog_pickUpTV);
        dialog_dropOffTV = dialogView.findViewById(R.id.dialog_dropOffTV);
        dialog_workerTV = dialogView.findViewById(R.id.dialog_workerTV);
        dialog_floorTV = dialogView.findViewById(R.id.dialog_floorTV);
    }

    private void bindRideRequestDialogListeners() {
        dialog_acceptBN.setOnClickListener(this);
        dialog_rejectBN.setOnClickListener(this);
    }

    private void getIterableRequestList(HashMap<String, RequestModel> requestList) {
        if (requestList.size() != 0) {
            requestListIterator = requestList.entrySet().iterator();
            showRideRequestDialogData();
        }
    }

    private void showRideRequestDialogData() {
        if (rideRequestDialog != null && rideRequestDialog.isShowing()) {
            // do nothing
        } else if (requestListIterator.hasNext()) {
            request = requestListIterator.next();
            if (rejectedRequestList.contains(request.getKey())) {
                showRideRequestDialogData();
            } else {
                dialog_userNameTV.setText(request.getValue().userModel.getName());
                pickUpLatLng = new LatLng(request.getValue().pickUpLocation.getLatitude(), request.getValue().pickUpLocation.getLongitude());
                pickUpAdd = getAddress(pickUpLatLng);
                dialog_pickUpTV.setText(pickUpAdd);
                dropOffLatLng = new LatLng(request.getValue().dropOffLocation.getLatitude(), request.getValue().dropOffLocation.getLongitude());
                dropOffAdd = getAddress(dropOffLatLng);
                dialog_dropOffTV.setText(dropOffAdd);
                dialog_workerTV.setText(request.getValue().workersQty + " workers(s)");
                dialog_floorTV.setText(request.getValue().floorsQty + " floor(s)");
                dialog_dropOffTV.setText(dropOffAdd);
                rideRequestDialog.show();
            }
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
        if (v == callFAB) {
            callMethod();
        } else if (v == currentLocationFAB) {
            getCurrentLocation();
            currentLocationFAB.setVisibility(View.GONE);
        } else if (v == dialog_rejectBN) {
            rejectedRequestList.add(request.getKey());
            rideRequestDialog.dismiss();
            showRideRequestDialogData();
        } else if (v == dialog_acceptBN) {
            acceptRequestMethod();
        } else if (v == cancelBN) {
            showCancelDialog();
        } else if (v == arriveBN) {
            arriveRequestMethod();
        } else if (v == dialog_enterAmountBN) {
            validateAmount();
        } else if (v == dialog_doneBN) {
            saveRating();
        }
    }

    private void callMethod() {
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + userNumber));
        startActivity(callIntent);
    }

    private void acceptRequestMethod() {
        requestID = request.getKey();
        firebaseRTDB.child("Request").child(requestID)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        String requestStatus = dataSnapshot.child("requestStatus").getValue(String.class);
                        if (requestStatus.equalsIgnoreCase("pending")) {
                            firebaseRTDB.child("Request").removeEventListener(allPendingRequestsListener);
                            utilityClass.putValueInSharedPreference("requestID", requestID);
                            DriverLocation driverLocation = new DriverLocation(currentLatLng.latitude, currentLatLng.longitude);
                            DatabaseReference acceptedRequest = firebaseRTDB.child("Request").child(requestID);
                            Map<String,Object> values = new HashMap<>();
                            values.put("requestStatus", "accepted");
                            values.put("driverModel", driverModel);
                            values.put("driverLocation", driverLocation);
                            acceptedRequest.updateChildren(values);
                            rideRequestDialog.dismiss();
                            firebaseRTDB.child("Request").child(requestID).addValueEventListener(acceptedRequestListener);
                        } else {
                           showRideRequestDialogData();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Toast.makeText(activity, "" + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "acceptRequestMethod: onCancelled: " + databaseError);
                    }
                });

    }

    private void arriveRequestMethod() {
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
                    } else {
                        Log.d(TAG, "onFailed: current location is null");
                        Toast.makeText(activity, "unable to get current location", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } catch (SecurityException e) {
            Log.e(TAG, "getCurrentLocation: SecurityException: " + e.getMessage());
        }
        DriverLocation driverLocation = new DriverLocation(currentLatLng.latitude, currentLatLng.longitude);
        DatabaseReference databaseReference = firebaseRTDB.child("Request").child(requestID);
        Map<String,Object> values = new HashMap<>();
        values.put("driverLocation", driverLocation);
        if (arriveBN.getText().toString().equalsIgnoreCase("arrived") || arriveBN.getText().toString().equalsIgnoreCase("start ride")) {
            if (arriveBN.getText().toString().equalsIgnoreCase("arrived")) {
                values.put("requestStatus", "arrived");
            } else if (arriveBN.getText().toString().equalsIgnoreCase("start ride")) {
                values.put("requestStatus", "started");
            }
            databaseReference.updateChildren(values);
        } else if (arriveBN.getText().toString().equalsIgnoreCase("complete ride")) {
            showCompleteDialog();
        }
    }

    private void showCompleteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("ALERT");
        builder.setMessage("Are you sure you want to complete this ride?");
        builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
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
                            } else {
                                Log.d(TAG, "onFailed: current location is null");
                                Toast.makeText(activity, "unable to get current location", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                } catch (SecurityException e) {
                    Log.e(TAG, "getCurrentLocation: SecurityException: " + e.getMessage());
                }
                DriverLocation driverLocation = new DriverLocation(currentLatLng.latitude, currentLatLng.longitude);
                DatabaseReference databaseReference = firebaseRTDB.child("Request").child(requestID);
                Map<String,Object> values = new HashMap<>();
                values.put("driverLocation", driverLocation);
                values.put("requestStatus", "completed");
                databaseReference.updateChildren(values);
            }
        });
        builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {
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

    private void showCancelDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("CANCEL");
        builder.setMessage("Are you sure you want to cancel the ride?");
        builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                firebaseRTDB.child("Request").child(requestID).child("requestStatus").setValue("cancelled");
            }
        });
        builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {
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

    private void validateAmount() {
        Integer enteredAmount = Integer.valueOf(dialog_amountET.getText().toString());
        Integer totalAmount = Integer.valueOf(completedDataSnapshot.child("totalFare").getValue(Long.class).toString());
        if (enteredAmount.intValue() != 0) {
            if (enteredAmount.intValue() != totalAmount.intValue()) {
                if (enteredAmount.intValue() > totalAmount.intValue()) {
                    utilityClass.enableEditTextError(dialog_amountTIL, "Amount can not greater than Rs. '" + totalAmount + "'");
                } else if (enteredAmount.intValue() < totalAmount.intValue()) {
                    utilityClass.enableEditTextError(dialog_amountTIL, "Amount can not less than Rs. '" + totalAmount + "'");
                }
                utilityClass.animateView(dialog_amountTIL);
            } else {
                saveDriverHistory();
            }
        } else {
            utilityClass.enableEditTextError(dialog_amountTIL, "Amount can not be '0'");
            utilityClass.animateView(dialog_amountTIL);
        }
    }

    private void saveDriverHistory() {
        progressDialog.show();
        final RequestModel requestModel = completedDataSnapshot.getValue(RequestModel.class);
        HistoryModel historyModel = new HistoryModel(
                requestModel.pickUpLocation,
                requestModel.dropOffLocation,
                requestModel.furnitureModelList,
                requestModel.cargoTypeModel,
                requestModel.userModel,
                requestModel.workersQty,
                requestModel.floorsQty,
                requestModel.totalFare,
                requestModel.requestDateTime
        );
        firebaseDB.collection("Drivers").document(driverModel.getDocID()).collection("History")
                .add(historyModel)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        clearRequest();
                        historyDocId = documentReference.getId();
                        utilityClass.putValueInSharedPreference("historyDocId", historyDocId);
                        utilityClass.putValueInSharedPreference("userName", requestModel.userModel.getName());
                        enterAmountDialog.dismiss();
                        progressDialog.dismiss();
                        showRatingDialog(requestModel.userModel.getName());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "saveUser: onFailure: " + e);
                        Toast.makeText(activity, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        progressDialog.dismiss();
                    }
                });
    }

    private void showRatingDialog(String name) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_rating, null);
        builder.setView(dialogView);

        bindRatingDialogControls(dialogView, name);
        bindRatingDialogListeners();

        ratingDialog = builder.create();
        ratingDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        ratingDialog.setCanceledOnTouchOutside(false);
        ratingDialog.setCancelable(false);
        ratingDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        ratingDialog.show();
    }

    private void bindRatingDialogControls(View dialogView, String name) {
        dialog_titleTV = dialogView.findViewById(R.id.dialog_titleTV);
        dialog_doneBN = dialogView.findViewById(R.id.dialog_doneBN);
        dialog_ratingRB = dialogView.findViewById(R.id.dialog_ratingRB);
        dialog_titleTV.setText("How was your experience with " + name + "?");
    }

    private void bindRatingDialogListeners() {
        dialog_doneBN.setOnClickListener(this);
    }

    private void saveRating() {
        final Integer rating = Math.round(dialog_ratingRB.getRating());
        if (rating.intValue() == 0) {
            utilityClass.animateDialog(ratingDialog);
            Toast.makeText(activity, "Please rate.", Toast.LENGTH_SHORT).show();
        } else {
            progressDialog.show();
            Map<String, Object> rideData = new HashMap<>();
            rideData.put("rating", rating);
            firebaseDB.collection("Drivers").document(driverModel.getDocID()).collection("History").document(historyDocId)
                    .set(rideData, SetOptions.merge())
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            final Long totalRating = driverModel.getRating() + rating;
                            final Long totalRides = driverModel.getRides() + 1;
                            Map<String, Object> userData = new HashMap<>();
                            userData.put("rating", totalRating);
                            userData.put("rides", totalRides);
                            firebaseDB.collection("Drivers").document(driverModel.getDocID())
                                    .set(userData, SetOptions.merge())
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void aVoid) {
                                            driverModel.setRating(totalRating);
                                            driverModel.setRides(totalRides);
                                            Gson gson = new Gson();
                                            String userJson = gson.toJson(driverModel);
                                            utilityClass.putValueInSharedPreference("userJson", userJson);
                                            historyDocId = null;
                                            utilityClass.putValueInSharedPreference("historyDocId", historyDocId);
                                            utilityClass.putValueInSharedPreference("driverName", null);
                                            progressDialog.dismiss();
                                            ratingDialog.dismiss();
                                            onMapReady(mMap);
                                        }
                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Log.e(TAG, "saveRating: onFailure: " + e);
                                            Toast.makeText(activity, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
                                            progressDialog.dismiss();
                                        }
                                    });

                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.e(TAG, "saveRating: onFailure: " + e);
                            Toast.makeText(activity, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
                            progressDialog.dismiss();
                        }
                    });
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        try {
            if (allPendingRequestsListener != null) {
                firebaseRTDB.child("Request").removeEventListener(allPendingRequestsListener);
            }
            if (acceptedRequestListener != null) {
                firebaseRTDB.child("Request").child(requestID).removeEventListener(acceptedRequestListener);
            }
        } catch (Exception e) {
            Log.e(TAG, "onStop: " + e);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        try {
            firebaseRTDB.child("Request").child(requestID).addValueEventListener(acceptedRequestListener);
        } catch (Exception e){
            Log.e(TAG, "onResume: " + e);
        }
    }
}

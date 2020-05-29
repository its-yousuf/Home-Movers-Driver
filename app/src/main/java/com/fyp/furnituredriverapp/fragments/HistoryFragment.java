package com.fyp.furnituredriverapp.fragments;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.adapters.HistoryRVAdapter;
import com.fyp.furnituredriverapp.classess.UtilityClass;
import com.fyp.furnituredriverapp.models.DriverModel;
import com.fyp.furnituredriverapp.models.HistoryModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HistoryFragment extends Fragment {

    private static final String TAG = "HistoryFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    private AlertDialog progressDialog;
    private DriverModel driverModel;
    private List<HistoryModel> historyModelList;
    // UI controls
    private RecyclerView historyRV;
    private RelativeLayout permissionRL, historyRL;
    private AppCompatButton permissionBN;
    private AppCompatTextView historyTV;
    // Firebase Variables
    private FirebaseFirestore firebaseDB;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);
        bindControls(view);
        setUpProgressBar();
        getValuesFromSharedPreference();
        if (checkAllPermissions()) {
            getDriverHistory();
        }
        return view;
    }

    private void bindControls(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(activity);
        // Firebase variables
        firebaseDB = FirebaseFirestore.getInstance();
        // UI controls
        historyRV = view.findViewById(R.id.historyRV);
        permissionRL = view.findViewById(R.id.permissionRL);
        historyRL = view.findViewById(R.id.historyRL);
        historyTV = view.findViewById(R.id.historyTV);
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void getValuesFromSharedPreference() {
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
        }  if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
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
                    historyRL.setVisibility(View.GONE);
                    permissionRL.setVisibility(View.VISIBLE);
                    return;
                } if (i == (grantResults.length - 1)) {
                    historyRL.setVisibility(View.VISIBLE);
                    permissionRL.setVisibility(View.GONE);
                    getDriverHistory();
                }
            }

        }
    }

    private void getDriverHistory() {
        progressDialog.show();
        firebaseDB.collection("Drivers").document(driverModel.getDocID()).collection("History")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            if (task.getResult().size() == 0) {
                                historyTV.setVisibility(View.VISIBLE);
                                historyRV.setVisibility(View.GONE);
                            } else {
                                historyModelList = new ArrayList<>();
                                for (QueryDocumentSnapshot document : task.getResult()) {
                                    historyModelList.add(document.toObject(HistoryModel.class));
                                }
                                HistoryRVAdapter adapter = new HistoryRVAdapter(activity, historyModelList);
                                historyRV.setHasFixedSize(true);
                                historyRV.setLayoutManager(new LinearLayoutManager(activity));
                                historyRV.setAdapter(adapter);
                            }
                        } else {
                            Toast.makeText(activity, "" + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "getDriverHistory: onComplete: " + task.getException() );
                        }
                        progressDialog.dismiss();
                    }
                });
    }
}

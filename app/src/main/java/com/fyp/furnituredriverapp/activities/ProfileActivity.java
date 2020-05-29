package com.fyp.furnituredriverapp.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatAutoCompleteTextView;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.appcompat.widget.AppCompatTextView;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.classess.UtilityClass;
import com.fyp.furnituredriverapp.models.CargoTypeModel;
import com.fyp.furnituredriverapp.models.DriverModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "ProfileActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    private AlertDialog progressDialog;
    private String number;
    private DriverModel driverModel, newDriverModel;
    private CargoTypeModel cargoTypeModel;
    private List<CargoTypeModel> cargoTypeModelList;
    private List<String> carList;
    private int cargoPosition = -1;
    private List<DriverModel> allDriverModelList;
    // UI controls
    private FloatingActionButton editFAB, backFAB;
    private AppCompatTextView nameTV, numberTV, cnicTV, licenseTV, cargoTypeTV, regNumberTV, ridesTV, ratingTV;
    // Firebase variable
    private FirebaseFirestore firebaseDB;
    // Dialog UI controls
    private AlertDialog editProfileDialog;
    private AppCompatButton dialog_updateBN;
    private AppCompatImageButton dialog_closeIB;
    private TextInputLayout dialog_nameTIL, dialog_numberTIL, dialog_cnicTIL, dialog_licenseTIL, dialog_cargoTIL, dialog_regNumberTIL;
    private AppCompatEditText dialog_nameET, dialog_numberET, dialog_cnicET, dialog_licenseET, dialog_regNumberET;
    private AppCompatAutoCompleteTextView dialog_cargoSP;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        bindControls();
        bindListeners();
        getNumberFromSharedPreference();
        setUpProgressBar();
        showData();
    }

    private void getNumberFromSharedPreference() {
        String driverJson = utilityClass.getValueFromSharedPreference("driverJson");
        Gson gson = new Gson();
        DriverModel driverModel = gson.fromJson(driverJson, DriverModel.class);
        if (driverModel != null) {
            number = driverModel.getNumber();
        }
    }

    private void bindControls() {
        activity = ProfileActivity.this;
        utilityClass= new UtilityClass(activity);
        // Firebase variable
        firebaseDB = FirebaseFirestore.getInstance();
        // UI controls
        editFAB = findViewById(R.id.editFAB);
        backFAB = findViewById(R.id.backFAB);
        nameTV = findViewById(R.id.nameTV);
        numberTV = findViewById(R.id.numberTV);
        cnicTV = findViewById(R.id.cnicTV);
        licenseTV = findViewById(R.id.licenseTV);
        cargoTypeTV = findViewById(R.id.cargoTV);
        regNumberTV = findViewById(R.id.regNumberTV);
        ridesTV = findViewById(R.id.ridesTV);
        ratingTV = findViewById(R.id.ratingTV);
    }

    private void bindListeners() {
        editFAB.setOnClickListener(this);
        backFAB.setOnClickListener(this);
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void showData() {
        progressDialog.show();
        Query driverDoc = firebaseDB.collection("Drivers").whereEqualTo("number", number);
        driverDoc.get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                driverModel = document.toObject(DriverModel.class);
                                DocumentReference cargoDoc = firebaseDB.collection("CargoTypes").document(driverModel.getCargoTypeID());
                                cargoDoc.get()
                                        .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                            @Override
                                            public void onSuccess(DocumentSnapshot documentSnapshot) {
                                                cargoTypeModel = documentSnapshot.toObject(CargoTypeModel.class);
                                                nameTV.setText(driverModel.getName());
                                                numberTV.setText(driverModel.getNumber());
                                                cnicTV.setText(driverModel.getCnic());
                                                licenseTV.setText(driverModel.getLicense());
                                                regNumberTV.setText(driverModel.getRegNumber());
                                                cargoTypeTV.setText(cargoTypeModel.getCargoName());
                                                ridesTV.setText(driverModel.getRides().toString());
                                                ratingTV.setText(driverModel.getRating().toString());
                                                progressDialog.dismiss();

                                            }
                                        })
                                        .addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Toast.makeText(activity, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                Log.e(TAG, "showData: onFailure: " + e);
                                                progressDialog.dismiss();
                                            }
                                        });
                            }
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(activity, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "showData: onFailure: " + e);
                        progressDialog.dismiss();
                    }
                });
    }

    @Override
    public void onClick(View v) {
        if (v == backFAB) {
            onBackPressed();
        } else if (v == editFAB) {
            showEditProfileDialog();
        } else if (v == dialog_closeIB) {
            editProfileDialog.dismiss();
        } else if (v == dialog_updateBN) {
            validateFields();
        }
    }

    private void showEditProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_profile, null);
        builder.setView(dialogView);

        bindDialogControls(dialogView);
        bindDialogListeners();
        setUpDialogETTextWatcher();
        showDialogData();
        getAllDrivers();

        editProfileDialog = builder.create();
        editProfileDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        editProfileDialog.setCanceledOnTouchOutside(true);
        editProfileDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        editProfileDialog.show();
    }

    private void bindDialogControls(View dialogView) {
        // Dialog UI controls
        dialog_updateBN = dialogView.findViewById(R.id.dialog_updateBN);
        dialog_closeIB = dialogView.findViewById(R.id.dialog_closeIB);
        dialog_nameTIL = dialogView.findViewById(R.id.dialog_nameTIL);
        dialog_numberTIL = dialogView.findViewById(R.id.dialog_numberTIL);
        dialog_cnicTIL = dialogView.findViewById(R.id.dialog_cnicTIL);
        dialog_licenseTIL = dialogView.findViewById(R.id.dialog_licenseTIL);
        dialog_cargoTIL = dialogView.findViewById(R.id.dialog_carTIL);
        dialog_regNumberTIL = dialogView.findViewById(R.id.dialog_registrationTIL);
        dialog_nameET = dialogView.findViewById(R.id.dialog_nameET);
        dialog_numberET = dialogView.findViewById(R.id.dialog_numberET);
        dialog_cnicET = dialogView.findViewById(R.id.dialog_cnicET);
        dialog_licenseET = dialogView.findViewById(R.id.dialog_licenseET);
        dialog_cargoSP = dialogView.findViewById(R.id.dialog_carSP);
        dialog_cargoSP.setInputType(InputType.TYPE_NULL);
        dialog_regNumberET = dialogView.findViewById(R.id.dialog_registrationET);
    }

    private void bindDialogListeners() {
        dialog_updateBN.setOnClickListener(this);
        dialog_closeIB.setOnClickListener(this);
        dialog_cargoSP.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                cargoPosition = position;
                utilityClass.disableEditTextError(dialog_cargoTIL);
            }
        });
    }

    private void setUpDialogETTextWatcher() {
        dialog_nameET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String name = dialog_nameET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(name)) {
                    utilityClass.disableEditTextError(dialog_nameTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        dialog_numberET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String number = dialog_numberET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(number)) {
                    utilityClass.disableEditTextError(dialog_numberTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        dialog_cnicET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String cnic = dialog_cnicET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(cnic)) {
                    utilityClass.disableEditTextError(dialog_cnicTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        dialog_regNumberET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String regNumber = dialog_regNumberET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(regNumber)) {
                    utilityClass.disableEditTextError(dialog_regNumberTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        dialog_licenseET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String license = dialog_licenseET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(license)) {
                    utilityClass.disableEditTextError(dialog_licenseTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void showDialogData() {
        dialog_nameET.setHint(driverModel.getName());
        dialog_numberET.setHint(driverModel.getNumber());
        dialog_cnicET.setHint(driverModel.getCnic());
        dialog_licenseET.setHint(driverModel.getLicense());
        dialog_regNumberET.setHint(driverModel.getRegNumber());
        dialog_cargoSP.setHint(cargoTypeModel.getCargoName());

        dialog_nameTIL.setHint("");
        dialog_numberTIL.setHint("");
        dialog_cnicTIL.setHint("");
        dialog_licenseTIL.setHint("");
        dialog_regNumberTIL.setHint("");
        dialog_cargoTIL.setHint("");

        progressDialog.show();
        cargoTypeModelList = new ArrayList<>();
        carList = new ArrayList<>();
        firebaseDB.collection("CargoTypes")
                .orderBy("cargoName", Query.Direction.ASCENDING)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                CargoTypeModel model = document.toObject(CargoTypeModel.class);
                                cargoTypeModelList.add(model);
                                carList.add(model.getCargoName());
                            }
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, carList);
                            dialog_cargoSP.setAdapter(adapter);
                        } else {
                            Toast.makeText(activity, "" + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "Error getting documents: ", task.getException());
                        }
                    }
                });
    }

    private void getAllDrivers() {
        Query firstQuery = firebaseDB.collection("Drivers").whereLessThan("number", number);
        final Query secondQuery = firebaseDB.collection("Drivers").whereGreaterThan("number", number);
        allDriverModelList = new ArrayList<>();
        firstQuery.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    for (DocumentSnapshot document : task.getResult()) {
                        DriverModel userModel = document.toObject(DriverModel.class);
                        allDriverModelList.add(userModel);
                    }

                    secondQuery.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> task) {
                            if (task.isSuccessful()) {
                                for (DocumentSnapshot document : task.getResult()) {
                                    DriverModel userModel = document.toObject(DriverModel.class);
                                    allDriverModelList.add(userModel);
                                }
                            }
                        }
                    });
                }
                progressDialog.dismiss();
            }
        });
    }

    private void validateFields() {
        String name = dialog_nameET.getText().toString().trim();
        String number = dialog_numberET.getText().toString().trim();
        String cnic = dialog_cnicET.getText().toString().trim();
        String license = dialog_licenseET.getText().toString().trim();
        String regNumber = dialog_regNumberET.getText().toString().trim();
        String cargoTypeID;
        try {
            cargoTypeID = cargoTypeModelList.get(cargoPosition).getCargoTypeID();
        } catch (Exception e) {
            cargoTypeID = "";
        }
        if (utilityClass.checkIsNullOrEmpty(name) || utilityClass.checkIsNullOrEmpty(number) || utilityClass.checkIsNullOrEmpty(cnic) ||
            utilityClass.checkIsNullOrEmpty(license) || utilityClass.checkIsNullOrEmpty(regNumber) || utilityClass.checkIsNullOrEmpty(cargoTypeID)) {
            if (utilityClass.checkIsNullOrEmpty(name)) {
                name = driverModel.getName();
            } if (utilityClass.checkIsNullOrEmpty(number)) {
                number = driverModel.getNumber();
            } if (utilityClass.checkIsNullOrEmpty(cnic)) {
                cnic = driverModel.getCnic();
            }  if (utilityClass.checkIsNullOrEmpty(license)) {
                license = driverModel.getLicense();
            } if (utilityClass.checkIsNullOrEmpty(regNumber)) {
                regNumber = driverModel.getRegNumber();
            } if (utilityClass.checkIsNullOrEmpty(cargoTypeID)) {
                cargoTypeID = driverModel.getCargoTypeID();
            }
        } if (name.length() < 3) {
            utilityClass.enableEditTextError(dialog_nameTIL, "Name should contain minimum '3' characters");
            utilityClass.animateView(dialog_nameTIL);
        } if (number.length() < 11) {
            utilityClass.enableEditTextError(dialog_numberTIL, "Number should contain '11' digits");
            utilityClass.animateView(dialog_numberTIL);
        } if (!(number.charAt(0) + "" + number.charAt(1)).equalsIgnoreCase("03")) {
            utilityClass.enableEditTextError(dialog_numberTIL, "Number should start from '03'");
            utilityClass.animateView(dialog_numberTIL);
        } if (cnic.length() < 13) {
            utilityClass.enableEditTextError(dialog_cnicTIL, "CNIC should contain '13' digits");
            utilityClass.animateView(dialog_cnicTIL);
        } if (license.length() < 16) {
            utilityClass.enableEditTextError(dialog_licenseTIL, "Driving License should contain '16' digits");
            utilityClass.animateView(dialog_licenseTIL);
        } if (regNumber.length() < 6) {
            utilityClass.enableEditTextError(dialog_regNumberTIL, "Registration Number should contain '6' characters");
            utilityClass.animateView(dialog_regNumberTIL);
        } if (!dialog_nameTIL.isErrorEnabled() && !dialog_numberTIL.isErrorEnabled() && !dialog_cnicTIL.isErrorEnabled()
                    && !dialog_licenseTIL.isErrorEnabled() &&!dialog_regNumberTIL.isErrorEnabled() && !dialog_cargoTIL.isErrorEnabled()) {
            checkForDuplication(name, number, cnic, license, regNumber, cargoTypeID);
        }
    }

    private void checkForDuplication(String name, String number, String cnic, String license, String regNumber, String cargoTypeID) {
        progressDialog.show();
        for (DriverModel model : allDriverModelList) {
            if (number.equals(model.getNumber())) {
                utilityClass.enableEditTextError(dialog_numberTIL, "Number already in use.");
                utilityClass.animateView(dialog_numberTIL);
            } if (cnic.equals(model.getCnic())) {
                utilityClass.enableEditTextError(dialog_cnicTIL, "CNIC already in use.");
                utilityClass.animateView(dialog_cnicTIL);
            } if (license.equals(model.getLicense())) {
                utilityClass.enableEditTextError(dialog_licenseTIL, "Driving License already in use.");
                utilityClass.animateView(dialog_licenseTIL);
            } if (regNumber.equals(model.getRegNumber())) {
                utilityClass.enableEditTextError(dialog_regNumberTIL, "Registration Number already in use.");
                utilityClass.animateView(dialog_regNumberTIL);
            }
        }
        if (!dialog_numberTIL.isErrorEnabled() && !dialog_cnicTIL.isErrorEnabled() &&
            !dialog_licenseTIL.isErrorEnabled() &&!dialog_regNumberTIL.isErrorEnabled()) {
            if (driverModel.getName().equals(name) && driverModel.getNumber().equals(number) &&
                driverModel.getCnic().equals(cnic) && driverModel.getLicense().equals(license) &&
                driverModel.getRegNumber().equals(regNumber) && driverModel.getCargoTypeID().equals(cargoTypeID)) {
                Toast.makeText(activity, "No new data to update.", Toast.LENGTH_SHORT).show();
            } else {
                newDriverModel = new DriverModel(
                        name,
                        number,
                        cnic,
                        license,
                        regNumber,
                        cargoTypeID,
                        driverModel.getRating(),
                        driverModel.getRides()
                );
                Intent intent = new Intent(activity, OTPActivity.class);
                intent.putExtra("activityName", TAG);
                intent.putExtra("oldNumber", this.number);
                intent.putExtra("driverModel", newDriverModel);
                startActivityForResult(intent, 1);
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                if (!this.number.equals(number)) {
                    Toast.makeText(activity, "Code has been sent to your new number.", Toast.LENGTH_LONG).show();
                }
            }
        }
        progressDialog.dismiss();
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if(resultCode == RESULT_OK) {
                editProfileDialog.dismiss();
                updateNumberInSharedPreference();
            }
        }
    }

    private void updateNumberInSharedPreference() {
        Gson gson = new Gson();
        String driverJson = gson.toJson(newDriverModel);
        utilityClass.putValueInSharedPreference("driverJson", driverJson);
        number = newDriverModel.getNumber();
        showData();
    }
}

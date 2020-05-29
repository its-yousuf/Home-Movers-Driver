package com.fyp.furnituredriverapp.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.classess.UtilityClass;
import com.fyp.furnituredriverapp.fragments.SignupFragmentStep1;
import com.fyp.furnituredriverapp.fragments.SignupFragmentStep2;
import com.fyp.furnituredriverapp.models.DriverModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

public class SignupActivity extends AppCompatActivity implements View.OnClickListener, SignupFragmentStep1.Step_1_Data, SignupFragmentStep2.Step_2_Data {

    private static final String TAG = "SignupActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    private AlertDialog progressDialog;
    // UI controls
    private FloatingActionButton signupFAB, loginFAB;
    private AppCompatImageView driverLogoIV, backgroundIV;
    //Fragment variables
    private FragmentManager fragmentManager;
    private FragmentTransaction fragmentTransaction;
    private Fragment fragment;
    // Step 1 variables
    private String name, number, cnic, license;
    private TextInputLayout nameTIL, numberTIL, cnicTIL, licenseTIL;
    // Step 2 variables
    private String regNumber, cargoTypeID;
    private TextInputLayout regNumberTIL, carTIL;
    // Firebase variable
    private FirebaseFirestore firebaseDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        bindControls();
        bindListeners();
        setUpProgressBar();
        setUpFirstFragment();
    }

    private void bindControls() {
        activity = SignupActivity.this;
        utilityClass = new UtilityClass(activity);
        // Firebase variable
        firebaseDB = FirebaseFirestore.getInstance();
        // UI controls
        loginFAB = findViewById(R.id.loginFAB);
        signupFAB = findViewById(R.id.signupFAB);
//        driverLogoIV = findViewById(R.id.driverLogoIV);
        backgroundIV = findViewById(R.id.backgroundIV);

        Glide.with(activity).load(R.drawable.app_background).into(backgroundIV);
//        driverLogoIV.setClipToOutline(true);

    }

    private void bindListeners() {
        loginFAB.setOnClickListener(this);
        signupFAB.setOnClickListener(this);
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void setUpFirstFragment() {
        setUpFragment(new SignupFragmentStep1(), "Step 1", R.anim.slide_in_right, R.anim.slide_out_right);
    }

    private void setUpFragment(Fragment frag, String tag, int startAnimation, int endAnimation) {
        fragmentManager = getSupportFragmentManager();
        fragmentTransaction = fragmentManager.beginTransaction();
        fragment = frag;
        fragmentTransaction.setCustomAnimations(startAnimation, endAnimation);
        fragmentTransaction.replace(R.id.fragment_container, fragment, tag);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commit();
    }

    @Override
    public void onClick(View v) {
        if (v == loginFAB) {
            finish();
            overridePendingTransition(R.anim.slide_in_down, R.anim.slide_out_down);
        } else if (v == signupFAB) {
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (currentFragment.getTag() == "Step 1") {
                validateFieldsStep1();
            } else if (currentFragment.getTag() == "Step 2") {
                validateFieldsStep2();
            }
        }
    }

    private void validateFieldsStep1() {
        if (utilityClass.checkIsNullOrEmpty(name) || utilityClass.checkIsNullOrEmpty(number) || utilityClass.checkIsNullOrEmpty(cnic) || utilityClass.checkIsNullOrEmpty(license)) {
            if (utilityClass.checkIsNullOrEmpty(name)) {
                utilityClass.enableEditTextError(nameTIL, "Field can not be empty");
                utilityClass.animateView(nameTIL);
            } if (utilityClass.checkIsNullOrEmpty(number)) {
                utilityClass.enableEditTextError(numberTIL, "Field can not be empty");
                utilityClass.animateView(numberTIL);
            } if (utilityClass.checkIsNullOrEmpty(cnic)) {
                utilityClass.enableEditTextError(cnicTIL, "Field can not be empty");
                utilityClass.animateView(cnicTIL);
            }  if (utilityClass.checkIsNullOrEmpty(license)) {
                utilityClass.enableEditTextError(licenseTIL, "Field can not be empty");
                utilityClass.animateView(licenseTIL);
            }
        } else if (name.length() < 3) {
            utilityClass.enableEditTextError(nameTIL, "Name should contain minimum '3' characters");
            utilityClass.animateView(nameTIL);
        } else if (number.length() < 11) {
            utilityClass.enableEditTextError(numberTIL, "Number should contain '11' digits");
            utilityClass.animateView(numberTIL);
        } else if (!(number.charAt(0) + "" + number.charAt(1)).equalsIgnoreCase("03")) {
            utilityClass.enableEditTextError(numberTIL, "Number should start from '03'");
            utilityClass.animateView(numberTIL);
        } else if (cnic.length() < 13) {
            utilityClass.enableEditTextError(cnicTIL, "CNIC should contain '13' digits");
            utilityClass.animateView(cnicTIL);
        } else if (license.length() < 16) {
            utilityClass.enableEditTextError(licenseTIL, "Driving License should contain '16' digits");
            utilityClass.animateView(licenseTIL);
        } else if (!nameTIL.isErrorEnabled() && !numberTIL.isErrorEnabled() && !cnicTIL.isErrorEnabled() && !licenseTIL.isErrorEnabled()) {
            checkForDuplicationStep1();
        }
    }

    private void checkForDuplicationStep1() {
        progressDialog.show();
        final CollectionReference usersRef = firebaseDB.collection("Drivers");
        Query query = usersRef.whereEqualTo("number", number);
        query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if(task.isSuccessful()){
                    for(DocumentSnapshot documentSnapshot : task.getResult()){
                        String fbNumber = documentSnapshot.getString("number");
                        if(fbNumber.equals(number)) {
                            progressDialog.dismiss();
                            Toast.makeText(activity, "Number already in use", Toast.LENGTH_SHORT).show();
                            utilityClass.enableEditTextError(numberTIL, "Number already in use.");
                            utilityClass.animateView(numberTIL);
                        }
                    }
                }

                if(task.getResult().size() == 0 ){
                    Query query = usersRef.whereEqualTo("cnic", cnic);
                    query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> task) {
                            if(task.isSuccessful()){
                                for(DocumentSnapshot documentSnapshot : task.getResult()){
                                    String fbCnic = documentSnapshot.getString("cnic");
                                    if(fbCnic.equals(cnic)) {
                                        progressDialog.dismiss();
                                        Toast.makeText(activity, "CNIC already in use", Toast.LENGTH_SHORT).show();
                                        utilityClass.enableEditTextError(cnicTIL, "CNIC already in use.");
                                        utilityClass.animateView(cnicTIL);
                                    }
                                }
                            }

                            if(task.getResult().size() == 0 ){
                                Query query = usersRef.whereEqualTo("license", license);
                                query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                        if(task.isSuccessful()){
                                            for(DocumentSnapshot documentSnapshot : task.getResult()){
                                                String fbLicense = documentSnapshot.getString("license");
                                                if(fbLicense.equals(license)) {
                                                    progressDialog.dismiss();
                                                    Toast.makeText(activity, "Driving License already in use", Toast.LENGTH_SHORT).show();
                                                    utilityClass.enableEditTextError(licenseTIL, "Driving License already in use.");
                                                    utilityClass.animateView(licenseTIL);
                                                }
                                            }
                                        }

                                        if(task.getResult().size() == 0 ){
                                            progressDialog.dismiss();
                                            setUpFragment(new SignupFragmentStep2(), "Step 2", R.anim.slide_in_left, R.anim.slide_out_left);
                                        }
                                    }
                                });
                            }
                        }
                    });
                }
            }
        });
    }

    private void validateFieldsStep2() {
        if (utilityClass.checkIsNullOrEmpty(regNumber) || utilityClass.checkIsNullOrEmpty(cargoTypeID)) {
            if (utilityClass.checkIsNullOrEmpty(regNumber)) {
                utilityClass.enableEditTextError(regNumberTIL, "Field can not be empty");
                utilityClass.animateView(regNumberTIL);
            } if (utilityClass.checkIsNullOrEmpty(cargoTypeID)) {
                utilityClass.enableEditTextError(carTIL, "Select a Cargo Type");
                utilityClass.animateView(carTIL);
            }
        } else if (regNumber.length() < 6) {
            utilityClass.enableEditTextError(regNumberTIL, "Registration Number should contain '6' characters");
            utilityClass.animateView(regNumberTIL);
        } else if (!regNumberTIL.isErrorEnabled() && !carTIL.isErrorEnabled()) {
            checkForDuplicationStep2();
        }
    }

    private void checkForDuplicationStep2() {
        progressDialog.show();
        final CollectionReference usersRef = firebaseDB.collection("Drivers");
        Query query = usersRef.whereEqualTo("regNumber", regNumber);
        query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    for (DocumentSnapshot documentSnapshot : task.getResult()) {
                        String fbRegNumber = documentSnapshot.getString("regNumber");
                        if (fbRegNumber.equals(regNumber)) {
                            Toast.makeText(activity, "Registration Number already in use", Toast.LENGTH_SHORT).show();
                            utilityClass.enableEditTextError(regNumberTIL, "Registration Number already in use.");
                            utilityClass.animateView(regNumberTIL);
                        }
                    }
                }

                if (task.getResult().size() == 0) {
                    DriverModel driverModel = new DriverModel(
                            name,
                            number,
                            cnic,
                            license,
                            regNumber,
                            cargoTypeID,
                            (long) 0,
                            (long) 0
                    );
                    Intent intent = new Intent(activity, OTPActivity.class);
                    intent.putExtra("activityName", TAG);
                    intent.putExtra("driverModel", driverModel);
                    startActivityForResult(intent, 1);
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                }
                progressDialog.dismiss();
            }
        });
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if(resultCode == RESULT_OK) {
                openLoginActivity();
            }
        }
    }


    @Override
    public void onBackPressed() {
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (currentFragment.getTag() == "Step 1") {
            openLoginActivity();
        } else {
            super.onBackPressed();
        }
    }

    private void openLoginActivity() {
        finish();
        overridePendingTransition(R.anim.slide_in_down, R.anim.slide_out_down);
    }

    @Override
    public void updateDataStep1(String name, String number, String cnic, String license, TextInputLayout nameTIL, TextInputLayout numberTIL, TextInputLayout cnicTIL, TextInputLayout licenseTIL) {
        this.name = name;
        this.number = number;
        this.cnic = cnic;
        this.license = license;
        this.nameTIL = nameTIL;
        this.numberTIL = numberTIL;
        this.cnicTIL = cnicTIL;
        this.licenseTIL = licenseTIL;
    }

    @Override
    public void updateDataStep2(String regNumber, String cargoTypeID, TextInputLayout regNumberTIL, TextInputLayout carTIL) {
        this.regNumber = regNumber;
        this.regNumberTIL = regNumberTIL;
        this.cargoTypeID = cargoTypeID;
        this.carTIL = carTIL;
    }
}

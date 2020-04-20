package com.fyp.furnituredriverapp.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.chaos.view.PinView;
import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.classess.UtilityClass;
import com.fyp.furnituredriverapp.models.DriverModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskExecutors;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.gson.Gson;

import java.util.concurrent.TimeUnit;

public class OTPActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "OTPActivity";
    private static final String LoginTAG = "LoginActivity";
    private static final String SignupTAG = "SignupActivity";
    private static final String ProfileTAG = "ProfileActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    private AlertDialog progressDialog;
    private Snackbar resendCodeSB;
    // UI controls
    private FloatingActionButton backFAB;
    private PinView codePV;
    private RelativeLayout mainRL;
    // Firebase variables
    private FirebaseAuth firebaseAuth;
    private String firebaseVerifId;
    private FirebaseFirestore firebaseDB;
    // Driver info variables
    private String activityName, oldNumber;
    private DriverModel driverModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);

        getValuesOnCreate();
        bindControls();
        bindListeners();
        setUpPVTextWatcher();
        setUpProgressBar();
        sendVerificationCode("+92" + driverModel.getNumber().substring(1));
    }

    private void getValuesOnCreate() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            activityName = bundle.getString("activityName", null);
            driverModel = (DriverModel) bundle.getSerializable("driverModel");
            if (activityName.equalsIgnoreCase(ProfileTAG)) {
                oldNumber = bundle.getString("oldNumber", null);
            }
        }
//        activityName = getIntent().getExtras().getString("activityName", null);
//        number = getIntent().getExtras().getString("number", null);
//        if (activityName.equalsIgnoreCase(SignupTAG) || activityName.equalsIgnoreCase(ProfileTAG)) {
//            driverModel = new DriverModel(
//                    getIntent().getExtras().getString("name", null),
//                    number,
//                    getIntent().getExtras().getString("cnic", null),
//                    getIntent().getExtras().getString("license", null),
//                    getIntent().getExtras().getString("regNumber", null),
//                    getIntent().getExtras().getString("cargoTypeID", null)
//            );
//        } if (activityName.equalsIgnoreCase(ProfileTAG)) {
//            oldNumber = getIntent().getExtras().getString("oldNumber", null);
//        }
    }

    private void bindControls() {
        activity = OTPActivity.this;
        utilityClass = new UtilityClass(activity);
        // Firebase variables
        firebaseDB = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        // UI controls
        backFAB = findViewById(R.id.backFAB);
        codePV = findViewById(R.id.otpCodePV);
        mainRL = findViewById(R.id.mainRL);
    }

    private void bindListeners() {
        backFAB.setOnClickListener(this);
    }

    private void setUpPVTextWatcher() {
        codePV.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(final Editable editable) {
                if (editable.length() == 6) {
                    utilityClass.hideSoftKeyboard();
                    verifyCode(editable.toString());
                }
            }
        });
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void verifyCode(String code){
        try {
            progressDialog.show();
            PhoneAuthCredential credential = PhoneAuthProvider.getCredential(firebaseVerifId, code);
            signInWithCredential(credential);
        } catch (Exception e){
            Log.e(TAG, "verifyCode: " + e);
            Toast.makeText(activity, "Invalid Code", Toast.LENGTH_SHORT).show();
            progressDialog.dismiss();
        }
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            if (activityName.equalsIgnoreCase(LoginTAG)) {
                                Gson gson = new Gson();
                                String driverJson = gson.toJson(driverModel);
                                SharedPreferences.Editor editor = getSharedPreferences("driverDetails", MODE_PRIVATE).edit();
                                editor.putString("driverJson", driverJson);
                                editor.apply();
                                editor.commit();
                                finishAffinity();
                                startActivity(new Intent(activity, MainActivity.class));
                                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                                progressDialog.dismiss();
                            } else if (activityName.equalsIgnoreCase(SignupTAG)) {
                                saveDriver();
                            } else if (activityName.equalsIgnoreCase(ProfileTAG)) {
                                updateDriver();
                            }
                        } else {
                            Toast.makeText(getApplicationContext(), "Invalid Code", Toast.LENGTH_LONG).show();
                            progressDialog.dismiss();
                        }
                    }
                });
    }

    private void saveDriver() {
        firebaseDB.collection("Drivers")
                .add(driverModel)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        Toast.makeText(activity, "Account created successfully. Login to continue.", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent();
                        intent.putExtra("action", "ok");
                        setResult(RESULT_OK, intent);
                        finish();
                        progressDialog.dismiss();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "saveDriver: onFailure: " + e);
                        Toast.makeText(activity, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        progressDialog.dismiss();
                    }
                });
    }

    private void updateDriver() {
        firebaseDB.collection("Drivers").whereEqualTo("number", oldNumber)
        .get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        firebaseDB.collection("Drivers").document(document.getId())
                                .set(driverModel, SetOptions.merge())
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void aVoid) {
                                        Toast.makeText(activity, "Your profile has been updated.", Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent();
                                        intent.putExtra("action", "ok");
                                        setResult(RESULT_OK, intent);
                                        finish();
                                        progressDialog.dismiss();
                                    }
                                });
                    }
                }
            }
        });
    }

    private void sendVerificationCode(final String number){
        PhoneAuthProvider.getInstance().verifyPhoneNumber(
                number,
                60,
                TimeUnit.SECONDS,
                TaskExecutors.MAIN_THREAD,
                mCallBack
        );
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                showResendCodeSnackBar(number);
            }
        }, 30000);
    }

    private void showResendCodeSnackBar(final String number) {
        resendCodeSB = Snackbar.make(mainRL, "Resend Code", Snackbar.LENGTH_INDEFINITE);
        resendCodeSB.setAction("SEND", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendVerificationCode(number);
            }
        });
        resendCodeSB.show();
    }

    private PhoneAuthProvider.OnVerificationStateChangedCallbacks
            mCallBack = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

        @Override
        public void onCodeSent(String s, PhoneAuthProvider.ForceResendingToken forceResendingToken) {
            super.onCodeSent(s, forceResendingToken);
            firebaseVerifId = s;
        }

        @Override
        public void onVerificationCompleted(PhoneAuthCredential phoneAuthCredential) {
            String code = phoneAuthCredential.getSmsCode();
            if (code != null){
                verifyCode(code);
            }
        }

        @Override
        public void onVerificationFailed(FirebaseException e) {
            Toast.makeText(activity, "Not an authorized user", Toast.LENGTH_LONG).show();
            Log.e(TAG, "onVerificationFailed: " + e);
        }
    };

    @Override
    public void onClick(View v) {
        if (v == backFAB) {
            onBackPressed();
        }
    }

    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
    }
}

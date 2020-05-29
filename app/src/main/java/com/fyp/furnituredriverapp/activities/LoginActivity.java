package com.fyp.furnituredriverapp.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.classess.UtilityClass;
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
import com.google.firebase.firestore.QuerySnapshot;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "LoginActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    private AlertDialog progressDialog;
    // UI controls
    private FloatingActionButton loginFAB, signupFAB;
    private TextInputLayout numberTIL;
    private AppCompatEditText numberET;
    private AppCompatImageView driverLogoIV, backgroundIV;
    // Firebase variable
    private FirebaseFirestore firebaseDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        bindControls();
        bindListeners();
        setUpProgressBar();
        setUpETTextWatcher();
    }

    private void bindControls() {
        activity = LoginActivity.this;
        utilityClass = new UtilityClass(activity);
        // Firebase variable
        firebaseDB = FirebaseFirestore.getInstance();
        // UI controls
        numberTIL = findViewById(R.id.numberTIL);
        numberET = findViewById(R.id.numberET);
        loginFAB = findViewById(R.id.loginFAB);
        signupFAB = findViewById(R.id.signupFAB);
        driverLogoIV = findViewById(R.id.driverLogoIV);
        backgroundIV = findViewById(R.id.backgroundIV);

        Glide.with(activity).load(R.drawable.app_background).into(backgroundIV);
        driverLogoIV.setClipToOutline(true);
    }

    private void bindListeners() {
        loginFAB.setOnClickListener(this);
        signupFAB.setOnClickListener(this);
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void setUpETTextWatcher() {
        numberET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String number = numberET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(number)) {
                    utilityClass.disableEditTextError(numberTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v == loginFAB) {
            validateNumber();
        } else if (v == signupFAB) {
            startActivity(new Intent(activity, SignupActivity.class));
            overridePendingTransition(R.anim.slide_in_up, R.anim.slide_out_up);
        }
    }

    private void validateNumber() {
        String number = numberET.getText().toString().trim();
        if (utilityClass.checkIsNullOrEmpty(number)) {
            utilityClass.enableEditTextError(numberTIL, "Field can not be empty");
            utilityClass.animateView(numberTIL);
        } else if (number.length() < 11) {
            utilityClass.enableEditTextError(numberTIL, "Number should contain '11' digits");
            utilityClass.animateView(numberTIL);
        } else if (!(number.charAt(0) + "" + number.charAt(1)).equalsIgnoreCase("03")) {
            utilityClass.enableEditTextError(numberTIL, "Number should start from '03'");
            utilityClass.animateView(numberTIL);
        } else if (!numberTIL.isErrorEnabled()) {
            checkIFUserExist(number);
        }
    }

    private void checkIFUserExist(final String number) {
        progressDialog.show();
        Query getDriver = firebaseDB.collection("Drivers").whereEqualTo("number", number);
        getDriver.get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (DocumentSnapshot documentSnapshot : task.getResult()) {
                                String num = documentSnapshot.getString("number");
                                if (num.equals(number)) {
                                    DriverModel driverModel = documentSnapshot.toObject(DriverModel.class);
                                    Intent intent = new Intent(activity, OTPActivity.class);
                                    intent.putExtra("activityName", TAG);
                                    intent.putExtra("driverModel", driverModel);
                                    startActivity(intent);
                                }
                            }
                        }

                        if (task.getResult().size() == 0) {
                            Toast.makeText(activity, "Number does not exist. Signup", Toast.LENGTH_SHORT).show();
                            utilityClass.enableEditTextError(numberTIL, "Number does not exist. Signup");
                            utilityClass.animateView(numberTIL);
                        }
                        progressDialog.dismiss();
                    }
                });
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

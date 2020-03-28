package com.fyp.furnituredriverapp.fragments;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.classess.UtilityClass;
import com.google.android.material.textfield.TextInputLayout;

public class SignupFragmentStep1 extends Fragment{

    private static final String TAG = "SignupFragmentStep1";
    private Activity activity;
    private UtilityClass utilityClass;
    // UI controls
    private TextInputLayout nameTIL, numberTIL, cnicTIL, licenseTIL;
    private AppCompatEditText nameET, numberET, cnicET, licenseET;
    // Interface variable
    private Step_1_Data step_1_data;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_signup_step1, container, false);
        bindControls(view);
        setUpETTextWatcher();
        updateData();
        return view;
    }

    private void bindControls(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(activity);
        nameTIL = view.findViewById(R.id.nameTIL);
        numberTIL = view.findViewById(R.id.numberTIL);
        cnicTIL = view.findViewById(R.id.cnicTIL);
        licenseTIL = view.findViewById(R.id.licenseTIL);
        nameET = view.findViewById(R.id.nameET);
        numberET = view.findViewById(R.id.numberET);
        cnicET = view.findViewById(R.id.cnicET);
        licenseET = view.findViewById(R.id.licenseET);
    }

    private void setUpETTextWatcher() {
        nameET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateData();
                String name = nameET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(name)) {
                    utilityClass.disableEditTextError(nameTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        numberET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateData();
                String number = numberET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(number)) {
                    utilityClass.disableEditTextError(numberTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        cnicET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateData();
                String cnic = cnicET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(cnic)) {
                    utilityClass.disableEditTextError(cnicTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        licenseET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateData();
                String license = licenseET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(license)) {
                    utilityClass.disableEditTextError(licenseTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    public void updateData() {
        step_1_data.updateDataStep1(
                nameET.getText().toString().trim(),
                numberET.getText().toString().trim(),
                cnicET.getText().toString().trim(),
                licenseET.getText().toString().trim(),
                nameTIL,
                numberTIL,
                cnicTIL,
                licenseTIL
        );
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Step_1_Data) {
            step_1_data = (Step_1_Data) context;
        } else {
            throw new RuntimeException(context.toString() + " must implement Step_1_Data interface.");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        step_1_data = null;
    }

    public interface Step_1_Data {
        void updateDataStep1(String name, String number, String cnic, String license, TextInputLayout nameTIL, TextInputLayout numberTIL, TextInputLayout cnicTIL, TextInputLayout licenseTIL);
    }

}

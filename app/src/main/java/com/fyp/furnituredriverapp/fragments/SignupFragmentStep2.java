package com.fyp.furnituredriverapp.fragments;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.classess.UtilityClass;
import com.fyp.furnituredriverapp.models.CargoTypeModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class SignupFragmentStep2 extends Fragment implements View.OnClickListener {

    private static final String TAG = "SignupFragmentStep2";
    private Activity activity;
    private UtilityClass utilityClass;
    private AlertDialog progressDialog;
    private List<CargoTypeModel> cargoTypeModelList;
    private List<String> carList;
    private int cargoPosition = -1;
    // UI controls
    private FloatingActionButton backFAB;
    private AutoCompleteTextView carSP;
    private TextInputLayout regNumberTIL, carTIL;
    private AppCompatEditText regNumberET;
    // Interface variable
    private Step_2_Data step_2_data;
    // Firebase variable
    private FirebaseFirestore firebaseDB;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_signup_step2, container, false);

        bindControls(view);
        bindListeners();
        setUpETTextWatcher();
        setUpProgressBar();
        setUpCargoList();
        updateData();
        return view;
    }

    private void bindControls(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(activity);
        // Firebase variable
        firebaseDB = FirebaseFirestore.getInstance();
        // UI controls
        backFAB = view.findViewById(R.id.backFAB);
        carSP = view.findViewById(R.id.carSP);
        carSP.setInputType(InputType.TYPE_NULL);
        regNumberTIL = view.findViewById(R.id.registrationTIL);
        carTIL = view.findViewById(R.id.carTIL);
        regNumberET = view.findViewById(R.id.registrationET);
    }

    private void bindListeners() {
        backFAB.setOnClickListener(this);
        carSP.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                cargoPosition = position;
                utilityClass.disableEditTextError(carTIL);
                updateData();
            }
        });
    }

    private void setUpETTextWatcher() {
        regNumberET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateData();
                String regNumber = regNumberET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(regNumber)) {
                    utilityClass.disableEditTextError(regNumberTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void updateData() {
        String id;
        try {
            id = cargoTypeModelList.get(cargoPosition).getCargoTypeID();
        } catch (Exception e) {
            id = null;
        }
        step_2_data.updateDataStep2(
                regNumberET.getText().toString().trim(),
                id,
                regNumberTIL,
                carTIL
        );
    }


    private void setUpCargoList() {
        progressDialog.show();
        firebaseDB.collection("CargoTypes")
                .orderBy("cargoName", Query.Direction.ASCENDING)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            cargoTypeModelList = new ArrayList<>();
                            carList = new ArrayList<>();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                CargoTypeModel model = document.toObject(CargoTypeModel.class);
                                cargoTypeModelList.add(model);
                                carList.add(model.getCargoName());
                            }
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, carList);
                            carSP.setAdapter(adapter);
                        } else {
                            Toast.makeText(activity, "" + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "Error getting documents: ", task.getException());
                        }
                        progressDialog.dismiss();
                    }
                });
    }

    @Override
    public void onClick(View v) {
        if (v == backFAB) {
            getActivity().onBackPressed();
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Step_2_Data) {
            step_2_data = (Step_2_Data) context;
        } else {
            throw new RuntimeException(context.toString() + " must implement Step_2_Data interface.");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        step_2_data = null;
    }

    public interface Step_2_Data {
        void updateDataStep2(String regNumber, String cargoTypeID, TextInputLayout regNumberTIL, TextInputLayout carTIL);
    }
}

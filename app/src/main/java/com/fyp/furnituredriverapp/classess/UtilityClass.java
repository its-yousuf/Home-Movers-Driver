package com.fyp.furnituredriverapp.classess;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.animation.CycleInterpolator;
import android.view.inputmethod.InputMethodManager;

import androidx.appcompat.app.AlertDialog;

import com.fyp.furnituredriverapp.R;
import com.google.android.material.textfield.TextInputLayout;

import static android.content.Context.INPUT_METHOD_SERVICE;
import static android.content.Context.MODE_PRIVATE;

public class UtilityClass {

    private Activity activity;

    public UtilityClass(Activity activity) {
        this.activity = activity;
    }

    public void putValueInSharedPreference(String key, String value) {
        SharedPreferences.Editor editor = activity.getSharedPreferences("driverDetails", MODE_PRIVATE).edit();
        editor.putString(key, value);
        editor.apply();
        editor.commit();
    }

    public String getValueFromSharedPreference(String key) {
        SharedPreferences sharedPreferences = activity.getSharedPreferences("driverDetails", MODE_PRIVATE);
        return sharedPreferences.getString(key, null);
    }

    public void clearSharedPreference() {
        SharedPreferences.Editor editor = activity.getSharedPreferences("driverDetails", MODE_PRIVATE).edit();
        editor.clear().apply();
    }

    public AlertDialog initializeProgressBar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LayoutInflater inflater = activity.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_progress_bar, null);
        builder.setView(dialogView);
        AlertDialog progressDialog = builder.create();
        progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.setCancelable(false);
        progressDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        return progressDialog;
    }

    public String getToken(){
        SharedPreferences sharedPreferences = activity.getSharedPreferences("clientDetails", Context.MODE_PRIVATE);
        return sharedPreferences.getString("token", null);
    }

    public void enableEditTextError(TextInputLayout view, String errorMsg){
        view.setErrorEnabled(true);
        view.setError(errorMsg);
    }

    public void disableEditTextError(TextInputLayout view){
        view.setErrorEnabled(false);
    }

    public void animateDialog(AlertDialog dialog) {
        dialog.getWindow()
                .getDecorView()
                .animate()
                .translationX(16f)
                .setInterpolator(new CycleInterpolator(7f));
    }

    public void animateView(View view) {
        view.animate()
                .translationX(16f)
                .setInterpolator(new CycleInterpolator(7f));
    }

    public boolean checkIsNullOrEmpty(String value) {
        if (value.isEmpty() || value.equals("")){
            return true;
        } else {
            return false;
        }
    }

    public boolean isEmailAddressValid(CharSequence email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public void hideSoftKeyboard() {
        if(activity.getCurrentFocus()!=null) {
            InputMethodManager inputMethodManager = (InputMethodManager) activity.getSystemService(INPUT_METHOD_SERVICE);
            inputMethodManager.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), 0);
        }
    }
}

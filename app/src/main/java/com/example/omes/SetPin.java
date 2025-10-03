package com.example.omes;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

public class SetPin extends AppCompatActivity {
    String meternumber;
    String phonenumber; // Store the phone number
    String enteredphone;
    String otp;
    String nida;

    String API_saveDataToOTPTable ="http://192.168.215.238:8080/saveDataToOTPTable";
    private ProgressDialog progressDialog;
    private String meter_type;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.setpin);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);


        getMeterNumber();
    }

    public void getMeterNumber() {
        Intent i = getIntent();

        meternumber = i.getStringExtra("meter");
        phonenumber = i.getStringExtra("phone");
        meter_type = i.getStringExtra("meter_type");
        //nida=i.getStringExtra("nida");

        String lastTwoDigits = phonenumber.substring(10);

        TextView t3 = findViewById(R.id.textview);

        t3.setText("To Generate OTP enter your valid Registration Phone Number which end with  **********"+lastTwoDigits);
    }
    public void back(View view) {
        // Close the current activity or navigate back
        finish(); // This will close the current activity
    }

    public void generateOTP(View view){

        TextInputLayout inputLayoutPhone = findViewById(R.id.phone_number_input_layout);
        EditText edphone = findViewById(R.id.phone_number_input);
        String phone = edphone.getText().toString();
        enteredphone="255" + phone;

        edphone.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // Do nothing before text changes
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // As soon as the user types, clear the error and show the password toggle
                inputLayoutPhone.setError(null);  // Clear the error
                inputLayoutPhone.setEndIconVisible(true);  // Show the password toggle icon
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Do nothing after text changes
            }
        });
        if (enteredphone.isEmpty()) {
            // Show error and hide the password toggle icon
            inputLayoutPhone.setError("Phone number is required");
            inputLayoutPhone.setEndIconVisible(false);  // Hide password toggle when error is shown
            edphone.requestFocus();
            return;
        } else {
            // Clear error and show the password toggle icon
            inputLayoutPhone.setError(null);  // Clear the error
        }


        if(phonenumber.equals(enteredphone)){
            //call method to genarate otp five digits otp
            otp = String.valueOf((int) (Math.random() * 90000) + 10000);
            //deleteFromOTPTable();
            saveDataToOTPTable();
        }else{

                inputLayoutPhone.setError("Incorrect phone number");
                inputLayoutPhone.setEndIconVisible(false);  // Hide password toggle when error is shown
                edphone.requestFocus();
                return;
        }

    }

    private void saveDataToOTPTable() {
        progressDialog.show();
        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meternumber", meternumber);
            jsonBody.put("phone", phonenumber);
            jsonBody.put("otp", otp);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_saveDataToOTPTable, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("OTPData", "meter: " + meternumber
                                + ", phonenumber: " + phonenumber
                                + ", otp: " + otp
                                + ", meter_type: " + meter_type);

                        Intent i = new Intent(SetPin.this, OtpPage.class);
                        i.putExtra("meter", meternumber);
                        i.putExtra("phonenumber", phonenumber);
                        i.putExtra("otp", otp);
                        i.putExtra("meter_type", meter_type);
                        //i.putExtra("nida", nida);

                        progressDialog.dismiss();
                        startActivity(i);
                        //finish(); // Optionally finish the current activity
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        String errorMessage = (error.getMessage() != null) ? error.getMessage() : "Unknown network error";
                        showNetworkError(errorMessage);                    }
                }
        );

        queue.add(request);
    }
    private void showNetworkError(String errorMessage) {
        Intent intent = new Intent(SetPin.this, NetworkErrorActivity.class);
        intent.putExtra("ERROR_MESSAGE", errorMessage);
        progressDialog.dismiss();
        startActivity(intent);
    }
}

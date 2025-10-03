package com.example.omes;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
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
import com.chaos.view.PinView;

import org.json.JSONException;
import org.json.JSONObject;

public class OtpPage extends AppCompatActivity {
    String meternumber;
    String phonenumber; // Store the phone number
    String otp;
    String nida;

    String API_saveDataToOTPTable ="http://192.168.215.238:8080/saveDataToOTPTable";

    ProgressDialog progressDialog;
    private String expiretime;
    private String meter_type;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.otppage);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);

        TextView resendListener = findViewById(R.id.resendlistener);
        resendListener.setPaintFlags(resendListener.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        getMeterNumber();

        // Initialize the PinView EditText for OTP input
        EditText edpinview = findViewById(R.id.pinview);

        // Automatically focus on the OTP input field and show the keyboard
        edpinview.requestFocus();
        InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        inputMethodManager.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);

        // Add a TextWatcher to listen for changes in the OTP input field
        edpinview.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void afterTextChanged(Editable editable) {
                // When the user has entered the full OTP (e.g., 5 digits), verify it automatically
                if (editable.toString().length() == 5) {
                    verifyOtp(editable.toString());
                }
            }
        });

        // Handle resend OTP functionality
        resendListener.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resendOtp(); // Call method to resend OTP
            }
        });
    }

    public void back(View view) {
        // Close the current activity or navigate back
        finish(); // This will close the current activity
    }

    // Method to get the meter number, phone number, and OTP from the intent
    public void getMeterNumber() {
        Intent i = getIntent();
        meternumber = i.getStringExtra("meter");
        phonenumber = i.getStringExtra("phonenumber");
        otp = i.getStringExtra("otp");
        meter_type = i.getStringExtra("meter_type");
        expiretime=i.getStringExtra("expiretime");



        //Toast.makeText(OtpPage.this, "OTP is "+otp, Toast.LENGTH_LONG).show();
    }

    // Method to verify the OTP entered by the user
    private void verifyOtp(String enteredOtp) {



        if (enteredOtp.equals(otp)) {
            // If the OTP matches, show success message
            Toast.makeText(OtpPage.this, "OTP Verified Successfully", Toast.LENGTH_SHORT).show();
            // Proceed with the next step (e.g., navigate to the next activity)
            Intent i= new Intent(OtpPage.this, InsertPin.class); // Replace NextActivity with your target activity
            i.putExtra("meter", meternumber);
            i.putExtra("nida", nida);
            i.putExtra("phonenumber", phonenumber);
            startActivity(i);
            finish(); // Optionally finish the current activity
        } else {
            // If the OTP does not match, show an error message
            Toast.makeText(OtpPage.this, "Invalid OTP, please try again", Toast.LENGTH_SHORT).show();
        }
    }
    // Method to generate and send a new OTP
    private void resendOtp() {
        // Simulate OTP generation (e.g., a random 5-digit number)
        otp = String.valueOf((int) (Math.random() * 90000) + 10000);

        // Clear the PinView field for the user to enter the new OTP
        EditText edpinview = findViewById(R.id.pinview);
        edpinview.setText(""); // Clear the input field
        edpinview.requestFocus(); // Focus on the input field

        saveDataToOTPTableInPage();
        //deleteFromOTP();
        // Optionally, hide and then show the keyboard again if needed
        InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        inputMethodManager.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);
    }

    private void saveDataToOTPTableInPage() {
        progressDialog.show();
        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meternumber", meternumber);
            jsonBody.put("phone", phonenumber);
            jsonBody.put("otp", otp);
            jsonBody.put("meter_type", meter_type);


        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_saveDataToOTPTable, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressDialog.dismiss();
                        //Toast.makeText(OtpPage.this, "New OTP sent: " + otp, Toast.LENGTH_SHORT).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        String errorMessage = (error.getMessage() != null) ? error.getMessage() : "Unknown network error";
                        showNetworkError(errorMessage);
                    }
                }
        );

        queue.add(request);
    }

    private void showNetworkError(String errorMessage) {
        Intent intent = new Intent(OtpPage.this, NetworkErrorActivity.class);
        intent.putExtra("ERROR_MESSAGE", errorMessage);
        progressDialog.dismiss();
        startActivity(intent);
    }

    public void verifybutton(View view) {
        // Get the entered OTP from the PinView
        PinView pinView = findViewById(R.id.pinview);
        String enteredOtp = pinView.getText().toString();

        if(enteredOtp.isEmpty() || enteredOtp.length() < 5){
            pinView.setError("Please enter a valid 5-digit OTP");
            return;
        }
        // Verify the OTP
        if (enteredOtp.equals(otp)) {
            // If the OTP matches
            Toast.makeText(this, "OTP Verified Successfully", Toast.LENGTH_SHORT).show();

            Intent i= new Intent(OtpPage.this, InsertPin.class); // Replace NextActivity with your target activity
            i.putExtra("meter", meternumber);
            i.putExtra("nida", nida);
            i.putExtra("phonenumber", phonenumber);
            startActivity(i);
            //finish(); // Optionally finish the current activity
        } else {
            // If the OTP does not match
            Toast.makeText(this, "Invalid OTP, please try again", Toast.LENGTH_SHORT).show();
        }
    }
}
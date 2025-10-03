package com.example.omes;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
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
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class InsertPin extends AppCompatActivity {
    String meternumber;
    String phonenumber; // Store the phone number
    String pin;
    String nida;
    private ProgressDialog progressDialog;

    String fullname;
    String phone;
    String tariffindex;
    String meter_type;

    String API_updatePIN ="http://192.168.215.238:8080/updatePIN";
    String API_meterinfodata ="http://192.168.215.238:8080/getMeterInfo";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.insertpin);
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);

        getMeterNumber();
    }


    public void getMeterNumber() {
        Intent i = getIntent();

        meternumber = i.getStringExtra("meter");
        phonenumber = i.getStringExtra("phone");
        //nida=i.getStringExtra("nida");
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish(); // Finish the current activity (optional if you want to close the current activity)
    }

    public void save(View view) {
        TextInputLayout inputLayoutPin1 = findViewById(R.id.pin1);  // TextInputLayout for PIN1
        TextInputLayout inputLayoutPin2 = findViewById(R.id.pin2);  // TextInputLayout for PIN1
        TextInputEditText edpin1 = findViewById(R.id.input_pin1);   // TextInputEditText for PIN1
        TextInputEditText edpin2 = findViewById(R.id.input_pin2);   // TextInputEditText for PIN2

        String pin1 = edpin1.getText().toString();
        String pin2 = edpin2.getText().toString();

        // Add a TextWatcher to edpin1 to remove error when user starts typing
        edpin1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // Do nothing before text changes
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // As soon as the user types, clear the error and show the password toggle
                inputLayoutPin1.setError(null);  // Clear the error
                inputLayoutPin1.setEndIconVisible(true);  // Show the password toggle icon
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Do nothing after text changes
            }
        });

        edpin2.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // Do nothing before text changes
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // As soon as the user types, clear the error and show the password toggle
                inputLayoutPin2.setError(null);  // Clear the error
                inputLayoutPin2.setEndIconVisible(true);  // Show the password toggle icon
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Do nothing after text changes
            }
        });

        // Validate input
        if (pin1.isEmpty()) {
            // Show error and hide the password toggle icon
            inputLayoutPin1.setError("PIN is required");
            inputLayoutPin1.setEndIconVisible(false);  // Hide password toggle when error is shown
            edpin1.requestFocus();
            return;
        } else {
            // Clear error and show the password toggle icon
            inputLayoutPin1.setError(null);  // Clear the error
            inputLayoutPin1.setEndIconVisible(true);  // Show password toggle again
        }

        if (pin1.length() < 4) {
            inputLayoutPin1.setError("PIN must be four digits");
            edpin1.requestFocus();
            return;
        }

        if (pin2.isEmpty()) {
            // Show error and hide the password toggle icon
            inputLayoutPin2.setError("PIN is required");
            inputLayoutPin2.setEndIconVisible(false);  // Hide password toggle when error is shown
            edpin2.requestFocus();
            return;
        } else {
            // Clear error and show the password toggle icon
            inputLayoutPin2.setError(null);  // Clear the error
            inputLayoutPin2.setEndIconVisible(true);  // Show password toggle again
        }


        if (!pin1.equals(pin2)) {
            inputLayoutPin2.setError("PINs must match");
            inputLayoutPin2.setEndIconVisible(false);  // Hide password toggle when error is shown
            edpin2.requestFocus();
            return;
        } else {
            try {
                String hashedPin = hashPassword(pin2);

                // Save the hashed PIN securely
                pin = hashedPin;

                updatePIN();
            } catch (NoSuchAlgorithmException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error hashing the PIN", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updatePIN() {
        progressDialog.show();
        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meternumber", meternumber);
            jsonBody.put("pin", pin);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_updatePIN, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            // Assuming the response contains a message field
                            String message = response.getString("message");
                            Log.d("UpdatePINResponse", message);

                            if (message.equals("PIN updated successfully")) {
                                getMeterDataPrivate(meternumber);
                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), "Transaction failed", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            progressDialog.dismiss();
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Invalid response format", Toast.LENGTH_SHORT).show();
                        }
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
        Intent intent = new Intent(InsertPin.this, NetworkErrorActivity.class);
        intent.putExtra("ERROR_MESSAGE", errorMessage);
        progressDialog.dismiss();
        startActivity(intent);
    }

    private void getMeterDataPrivate(String meterNumber) {
        //progressDialog.show();
        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meterNumber", meterNumber);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_meterinfodata, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            meter_type = response.getString("meter_type");
                            tariffindex = response.getString("tariffindex");
                            fullname = response.getString("CustomerName");
                            phone = response.getString("SitePhone");
                            pin = response.getString("pin");

                            openPrivateMenuActivity();
                        } catch (JSONException e) {
                            progressDialog.dismiss();
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Error processing data", Toast.LENGTH_SHORT).show();
                        }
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

    private void openPrivateMenuActivity() {
        Intent intent = new Intent(this, PrivateMenu.class);
        intent.putExtra("meter", meternumber);
        intent.putExtra("meter_type", meter_type);
        intent.putExtra("tariffindex", tariffindex);
        intent.putExtra("fullname", fullname);
        intent.putExtra("phone", phone);
        intent.putExtra("pin", pin);
        progressDialog.dismiss();
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }


    private static String hashPassword(String password) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = md.digest(password.getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}

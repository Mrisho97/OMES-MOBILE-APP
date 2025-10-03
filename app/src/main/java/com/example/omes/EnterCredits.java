package com.example.omes;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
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

import java.security.Timestamp;
import java.text.DecimalFormat;

public class EnterCredits extends AppCompatActivity {

    String meternumber;
    double units;
    String token;
    String status;


    private Dialog dialogconfirm;
    private Dialog dialogcongratulations;

    private ProgressDialog progressDialog;

    String fullname;
    String phone;
    String pin;
    String tariffindex;
    String meter_type;


    private String API_retrieveLaterUnits="http://192.168.215.238:8080/retrieveLaterUnits";
    private String API_updateStatusIntoTokenTable="http://192.168.215.238:8080/updateStatusIntoTokenTable";
    String API_meterinfodata ="http://192.168.215.238:8080/getMeterInfo";





    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.entercredits);

        // Initialize ProgressDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);


        getMeterNumber();
    }
    public void getMeterNumber() {
        Intent i = getIntent();
        meternumber = i.getStringExtra("meter");
        meter_type = i.getStringExtra("meter_type");
    }

    public void send(View v) {
        TextInputLayout inputLayoutPToken = findViewById(R.id.token_input_layout);
        EditText et= findViewById(R.id.token_input);

        token = et.getText().toString().trim();

        et.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // Do nothing before text changes
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // As soon as the user types, clear the error and show the password toggle
                inputLayoutPToken.setError(null);  // Clear the error
                inputLayoutPToken.setEndIconVisible(true);  // Show the password toggle icon
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Do nothing after text changes
            }
        });

        // Validate input
        if (token.isEmpty()) {
            // Show error and hide the password toggle icon
            inputLayoutPToken.setError("Token is required");
            inputLayoutPToken.setEndIconVisible(false);  // Hide password toggle when error is shown
            et.requestFocus();
            return;
        } else {
            // Clear error and show the password toggle icon
            inputLayoutPToken.setError(null);  // Clear the error
        }
        if (token.length()<20) {
            // Show error and hide the password toggle icon
            inputLayoutPToken.setError("Token length must be equal to 20 digits");
            inputLayoutPToken.setEndIconVisible(false);  // Hide password toggle when error is shown
            et.requestFocus();
            return;
        } else {
            // Clear error and show the password toggle icon
            inputLayoutPToken.setError(null);  // Clear the error
        }


        retrieveLaterUnits();
    }


    private void retrieveLaterUnits() {
        progressDialog.show();

        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("token", token);
            jsonBody.put("meternumber", meternumber);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_retrieveLaterUnits, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            String message = response.getString("massage"); // "massage" key as per your response
                            status = response.optString("status", "");  // Default to empty if "status" is not present
                            units = response.optDouble("units", 0.0); // Default to 0.0 if "units" is not present

                            // Check if the response has the expected structure
                            if ("No data found".equals(message)) {
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), "Token not found", Toast.LENGTH_SHORT).show();
                                return;
                            } else if (!"later".equals(status)) {
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), "Invalid!, Token used.", Toast.LENGTH_SHORT).show();
                            } else if ("Data found successfully".equals(message)) {
                                progressDialog.dismiss();
                                // Handle the case where data is found successfully
                                showConfirmationDialog();
                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), "Unexpected response", Toast.LENGTH_SHORT).show();
                            }

                        } catch (JSONException e) {
                            progressDialog.dismiss();
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Error parsing data from later table", Toast.LENGTH_SHORT).show();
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
        Intent intent = new Intent(EnterCredits.this, NetworkErrorActivity.class);
        intent.putExtra("ERROR_MESSAGE", errorMessage);
        progressDialog.dismiss();
        startActivity(intent);
    }



    // Back method for cancel button
    public void back(View view) {
        // Close the current activity or navigate back
        finish(); // This will close the current activity
    }


    private void showConfirmationDialog() {
        dialogconfirm = new Dialog(this);
        dialogconfirm.setContentView(R.layout.enterconfirm); // Use your existing layout or create a new one
        dialogconfirm.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialogconfirm.setCancelable(false);

        WindowManager.LayoutParams layoutParams = dialogconfirm.getWindow().getAttributes();
        layoutParams.dimAmount = 0.8f;
        dialogconfirm.getWindow().setAttributes(layoutParams);
        dialogconfirm.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        // Set the data in the confirmation dialog
        TextView infoTextView = dialogconfirm.findViewById(R.id.textview7);
        TextView meterNumberTextView = dialogconfirm.findViewById(R.id.textview8);
        TextView unitsTextView = dialogconfirm.findViewById(R.id.textview9);

        infoTextView.setText("You are about to Enter electricity credits.");
        meterNumberTextView.setText("Meter Number : "+meternumber);

        DecimalFormat df = new DecimalFormat("#.###");
        double unitsDisplayed= Double.parseDouble(df.format(units));
        unitsTextView.setText("Units : " + unitsDisplayed + " KWH");

        Button confirmButton = dialogconfirm.findViewById(R.id.confirm_button);
        Button cancelButton = dialogconfirm.findViewById(R.id.cancel_button);

        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Dismiss the confirmation dialog
                dialogconfirm.dismiss();
                status = "enterused";
                updateStatusIntoTokenTable();
            }
        });

      cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle cancellation action here
                dialogconfirm.dismiss();
            }
        });
        dialogconfirm.show();
    }

    private void updateStatusIntoTokenTable() {
        progressDialog.show();

        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meternumber", meternumber);
            jsonBody.put("token", token);
            jsonBody.put("units", units);
            jsonBody.put("status", status);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_updateStatusIntoTokenTable, jsonBody, // Use API_URL3 for update
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("API Response", response.toString()); // Log the entire response

                        try {
                            // Assuming the response contains a message field
                            String message = response.getString("success");

                            if (message.equals("Token status updated and meter updated successfully.")) {
                                progressDialog.dismiss();
                                showCongratulationDialog();
                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), "Oparation failed!", Toast.LENGTH_SHORT).show();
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

    private void showCongratulationDialog() {
        dialogcongratulations = new Dialog(this);
        dialogcongratulations.setContentView(R.layout.enterconglatulation); // Ensure this layout exists
        dialogcongratulations.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialogcongratulations.setCancelable(false);

        WindowManager.LayoutParams layoutParams = dialogcongratulations.getWindow().getAttributes();
        layoutParams.dimAmount = 0.8f;
        dialogcongratulations.getWindow().setAttributes(layoutParams);
        dialogcongratulations.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        // Set the congratulation message
        TextView tv1 = dialogcongratulations.findViewById(R.id.textview1);
        TextView tv2 = dialogcongratulations.findViewById(R.id.textview2);
        TextView tv3 = dialogcongratulations.findViewById(R.id.textview3);
        TextView tv4 = dialogcongratulations.findViewById(R.id.textview4);
        TextView tv5 = dialogcongratulations.findViewById(R.id.textview5);

        if (tv1 != null && tv2 != null && tv3 != null && tv4 != null && tv5 != null) {

            tv1.setText("Congratulations, operation complete.");
            tv2.setText("Meter Number : "+meternumber);
            tv3.setText("Units : " + units + " KWH added");
            tv4.setText("Token : " + formatToken(token));
            status="Used token";
            tv5.setText("Token Status : " + status + ".");
        } else {
            Log.e("ConfirmDialog", "One or more TextViews not found in congratulation dialog.");
        }

        Button okButton = dialogcongratulations.findViewById(R.id.okbutton);
        if (okButton != null) {
            okButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (dialogcongratulations != null && dialogcongratulations.isShowing()) {
                        dialogcongratulations.dismiss();
                    }

                    getMeterDataPrivate(meternumber);
                }
            });
        }

        dialogcongratulations.show();
    }

    private void getMeterDataPrivate(String meterNumber) {
        progressDialog.show();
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
                            e.printStackTrace();
                            progressDialog.dismiss();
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
    private static String formatToken(String token) {
        StringBuilder formattedToken = new StringBuilder();
        for (int i = 0; i < token.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                formattedToken.append(" ");
            }
            formattedToken.append(token.charAt(i));
        }
        return formattedToken.toString();
    }
}

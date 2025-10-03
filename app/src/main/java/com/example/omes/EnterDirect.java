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

import java.text.DecimalFormat;

public class EnterDirect extends AppCompatActivity {
    private Dialog dialogconfirm;
    private Dialog dialogcongratulations;

    private String meternumber;
    private String meter_type;
    private String transactionphone;
    private double amount;
    private String token;
    private String status = "directused";
    private double unitsprovided;
    private double unitsDisplayed;

    private double TARIFF_PRICE;

    private String API_saveDataIntoTokenTableDirect= "http://192.168.215.238:8080/saveDataIntoTokenTableDirect";

    String API_meterinfodata ="http://192.168.215.238:8080/getMeterInfo";

    String fullname;
    String phone;
    String pin;
    String tariffindex;

    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.enterdirect);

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

        String input_tariff_price=i.getStringExtra("indexPrice");

//        TextView tv1 = findViewById(R.id.price);
//        tv1.setText("price : " + input_tariff_price);

       TARIFF_PRICE=Double.parseDouble(input_tariff_price);
    }

    public void send(View v) {
        TextInputLayout inputLayoutPhone = findViewById(R.id.phone_number_input_layout);  // TextInputLayout for PIN1
        TextInputLayout inputLayoutAmount = findViewById(R.id.amount_input_layout);
        EditText etPhone = findViewById(R.id.phone_number_input);
        EditText etAmount = findViewById(R.id.amount_input);

        etPhone.addTextChangedListener(new TextWatcher() {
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

        etAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // Do nothing before text changes
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // As soon as the user types, clear the error and show the password toggle
                inputLayoutAmount.setError(null);  // Clear the error
                inputLayoutAmount.setEndIconVisible(true);  // Show the password toggle icon
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Do nothing after text changes
            }
        });


        String phone = etPhone.getText().toString();

        transactionphone="255" + phone;
        String enteredamount = etAmount.getText().toString();

        if (phone.isEmpty() || phone.length()< 9 || phone.startsWith("0")) {
            // Show error and hide the password toggle icon
            if(phone.isEmpty() ) {
                inputLayoutPhone.setError("Phone number is required");
                inputLayoutPhone.setEndIconVisible(false);  // Hide password toggle when error is shown
                etPhone.requestFocus();
                return;
            }else if(phone.length()< 9 || phone.startsWith("0")){
                inputLayoutPhone.setError("Invalid phone number");
                inputLayoutPhone.setEndIconVisible(false);  // Hide password toggle when error is shown
                etPhone.requestFocus();
                return;
            }
        } else {
            // Clear error and show the password toggle icon
            inputLayoutPhone.setError(null);  // Clear the error

        }
        if (enteredamount.isEmpty()) {
            // Show error and hide the password toggle icon
            inputLayoutAmount.setError("Amount is required");
            inputLayoutAmount.setEndIconVisible(false);  // Hide password toggle when error is shown
            etAmount.requestFocus();
            return;
        } else {
            // Clear error and show the password toggle icon
            inputLayoutAmount.setError(null);  // Clear the error
        }

        // Validate and parse amount
        try {
            amount = Double.parseDouble(enteredamount);
        } catch (NumberFormatException e) {
            inputLayoutPhone.setError("Please enter a valid amount");
            etAmount.requestFocus();
            return;
        }

        // Validate amount value
        if (amount < 1000) {
            inputLayoutAmount.setError("Amount must be greater than 1000");
            inputLayoutAmount.setEndIconVisible(false);  // Hide password toggle when error is shown
            etAmount.requestFocus();
            return;
        }

        // Calculate units based on tariff index
        try {
            unitsprovided = (amount / TARIFF_PRICE);

        } catch (Exception e) {
            Log.e("UnitCalculation", "Error calculating units: " + e.getMessage());
            Toast.makeText(this, "Error calculating units. Please try again.", Toast.LENGTH_LONG).show();
            return;
        }

        // Generate a token and set status
        token = TokenGenerator.generateToken(meternumber); // Implement this method to generate the token

        // Show confirmation dialog
        showConfirmationDialog();
    }

    // Back method for cancel button
    public void back(View view) {
        // Close the current activity or navigate back
        finish(); // This will close the current activity
    }


    private void showConfirmationDialog() {
        dialogconfirm = new Dialog(this);
        dialogconfirm.setContentView(R.layout.confirmbuycredits); // Use your existing layout or create a new one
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
        TextView amountTextView = dialogconfirm.findViewById(R.id.textview10);
        TextView phoneTextView = dialogconfirm.findViewById(R.id.textview11);

        infoTextView.setText("You are about to buy electricity credits and Enter direct.");
        meterNumberTextView.setText("Meter Number : "+meternumber);

        DecimalFormat df = new DecimalFormat("#.###");
        unitsDisplayed= Double.parseDouble(df.format(unitsprovided));
        unitsTextView.setText("Units : " + unitsDisplayed + " KWH");

        amountTextView.setText("Amount : " + amount + " Tzs");
        phoneTextView.setText("Phone Number : " + transactionphone);

        Button confirmButton = dialogconfirm.findViewById(R.id.confirm_button);
        Button cancelButton = dialogconfirm.findViewById(R.id.cancel_button);

        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Dismiss the confirmation dialog
                dialogconfirm.dismiss();

                saveDataIntoDirectPrivate();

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

    private void saveDataIntoDirectPrivate() {
        progressDialog.show();

        RequestQueue queue = Volley.newRequestQueue(this);
        Log.d("DEBUG_TOKEN2", "token=" + token +
                ", meternumber=" + meternumber +
                ", meter_type=" + meter_type +
                ", transactionphone=" + transactionphone +
                ", units=" + unitsDisplayed +
                ", amount=" + amount +
                ", status=" + status);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("token", token);
            jsonBody.put("meternumber", meternumber);
            jsonBody.put("meterType", meter_type);
            jsonBody.put("transactionphone", transactionphone);
            jsonBody.put("units", unitsDisplayed);
            jsonBody.put("amount", amount);
            jsonBody.put("status", status);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_saveDataIntoTokenTableDirect, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            // Assuming the response contains a message field
                            String message = response.getString("success");

                            if ("Token recorded and meter updated successfully.".equals(message)) {
                                progressDialog.dismiss();
                                showCongratulationDialog();
                                //Toast.makeText(getApplicationContext(), "Operation complete successfully", Toast.LENGTH_SHORT).show();

                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), "Operation failed", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            progressDialog.dismiss();
                            Toast.makeText(getApplicationContext(), "Invalid response format", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("VolleyError", "Error: ", error);
                        String errorMessage = (error.getMessage() != null) ? error.getMessage() : "Unknown network error";
                        showNetworkError(errorMessage);
                    }
                }
        );

        queue.add(request);
    }
    private void showNetworkError(String errorMessage) {
        Intent intent = new Intent(EnterDirect.this, NetworkErrorActivity.class);
        intent.putExtra("ERROR_MESSAGE", errorMessage);
        progressDialog.dismiss();
        startActivity(intent);
    }

    private void showCongratulationDialog() {
        dialogcongratulations = new Dialog(this);
        dialogcongratulations.setContentView(R.layout.conglatulationpage); // Ensure this layout exists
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
        TextView tv6 = dialogcongratulations.findViewById(R.id.textview6);
        TextView tv7 = dialogcongratulations.findViewById(R.id.textview7);

        if (tv1 != null && tv2 != null && tv3 != null && tv4 != null && tv5 != null && tv6 != null) {

            tv1.setText("Congratulations, the transaction is successfully complete.");
            tv2.setText("Meter Number : "+meternumber);

            DecimalFormat df = new DecimalFormat("#.###");
            double unitsDisplayed= Double.parseDouble(df.format(unitsprovided));
            tv3.setText("Units : " + unitsDisplayed + " KWH");

            tv4.setText("Amount : " + amount + " Tzs");
            tv5.setText("Phone Number : " + transactionphone);
            tv6.setText("Token : " + formatToken(token));
            status="Directly Used";
            tv7.setText("Token Status : " + status + ".");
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


    // Helper method to format the token with spaces every 4 characters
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

    @Override
    protected void onDestroy() {
        if (dialogconfirm != null && dialogconfirm.isShowing()) {
            dialogconfirm.dismiss();
        }
        if (dialogcongratulations != null && dialogcongratulations.isShowing()) {
            dialogcongratulations.dismiss();
        }
        super.onDestroy();
    }
}
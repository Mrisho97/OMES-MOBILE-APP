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
import androidx.appcompat.widget.Toolbar;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

public class TransferCredits extends AppCompatActivity {

    private String meternumbersender;
    private String tariffindexsender;
    private double totalunitssender;
    private double unitstobeshifted;
    String phonesender;
    String meter_type;

    private String receivermeternumber;
    private String tariffindexreceiver;
    private String nidareciever;
    private String namereceiver;
    private double totalunitsreceiver;
    private String phonereceiver;


    private Dialog dialogUnitsInput;

    private ProgressDialog progressDialog;

    String API_checkReciever ="http://192.168.215.238:8080/checkReciever";
    String API_sendUnits ="http://192.168.215.238:8080/sendUnits";

    String API_meterinfodata ="http://192.168.215.238:8080/getMeterInfo";


    String mmiliki_id;
    String portnumber;
    String fullname;
    String phone;
    String pin;
    String tariffindex;
    String totalunits;



    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.transfercredits);
        privatetoolbar();
        getMeterNumber();

        // Initialize ProgressDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Handle back button press
            finish(); // Go back to the previous activity
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    public void privatetoolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Set the title for the Toolbar
        toolbar.setTitle("Transfer Credits");

        // Enable the home button to allow navigation back
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Show the back button
            getSupportActionBar().setDisplayShowHomeEnabled(true);

        }
    }

    private void getMeterNumber() {
        Intent intent = getIntent();
        meternumbersender = intent.getStringExtra("meter");
        tariffindexsender = intent.getStringExtra("tariffindex");
        phonesender =intent.getStringExtra("phone");
        String unitssender = intent.getStringExtra("totalunitssender");
        meter_type= intent.getStringExtra("meter_type");

        if (unitssender != null && !unitssender.isEmpty()) {
            try {
                totalunitssender = Double.parseDouble(unitssender);
            } catch (NumberFormatException e) {
                totalunitssender = 0; // Handle parsing error gracefully
            }
        } else {
            totalunitssender = 0; // Fallback for empty or null values
        }
    }
    public void back(View view) {
        // Close the current activity or navigate back
        finish(); // This will close the current activity
    }

    public void go(View v) {
        TextInputLayout inputLayoutReceiver = findViewById(R.id.receiver_input_layout);
        EditText edReceiver = findViewById(R.id.receiver_input);

        edReceiver.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int before, int count) {
                // Do nothing before text changes
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                inputLayoutReceiver.setError(null); // Clear error on input
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Do nothing after text changes
            }
        });

        receivermeternumber = edReceiver.getText().toString();

        if (receivermeternumber.isEmpty()) {
            inputLayoutReceiver.setError("Meter number is required");
            edReceiver.requestFocus();
            return;
        } else if (receivermeternumber.equals(meternumbersender)) {
            inputLayoutReceiver.setError("Meter numbers can't be equal");
            edReceiver.requestFocus();
            return;
        }
//        else if (receivermeternumber.length() != 5) {
//            inputLayoutReceiver.setError("Invalid meter number");
//            edReceiver.requestFocus();
//            return;
//        }

        //retrieveRecieversData(receivermeternumber);
        checkReciever();
    }

    private void checkReciever() {
        progressDialog.show();

        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("receivermeternumber", receivermeternumber);
            jsonBody.put("tariffindexsender", tariffindexsender);
            jsonBody.put("meter_type", meter_type);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                API_checkReciever,
                jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            if (response.has("error")) {
                                progressDialog.dismiss();
                                String errorMessage = response.getString("error");
                                Toast.makeText(getApplicationContext(), errorMessage, Toast.LENGTH_LONG).show();
                            } else {
                                namereceiver = response.getString("SiteName");
                                phonereceiver = response.getString("SitePhone");
                                progressDialog.dismiss();
                                showUnitsInputDialog();

                            }
                        } catch (JSONException e) {
                            progressDialog.dismiss();
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Error parsing server response", Toast.LENGTH_LONG).show();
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
        Intent intent = new Intent(TransferCredits.this, NetworkErrorActivity.class);
        intent.putExtra("ERROR_MESSAGE", errorMessage);
        progressDialog.dismiss();
        startActivity(intent);
    }


    private void showUnitsInputDialog() {
        dialogUnitsInput = new Dialog(this);
        dialogUnitsInput.setContentView(R.layout.unitsinputdialog);
        dialogUnitsInput.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialogUnitsInput.setCancelable(false);

        WindowManager.LayoutParams layoutParams = dialogUnitsInput.getWindow().getAttributes();
        layoutParams.dimAmount = 0.8f;
        dialogUnitsInput.getWindow().setAttributes(layoutParams);
        dialogUnitsInput.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        TextView receiverMeterTextView = dialogUnitsInput.findViewById(R.id.textview1);
        TextView receiverNameTextView = dialogUnitsInput.findViewById(R.id.textview2);
        TextView unitsTextView = dialogUnitsInput.findViewById(R.id.textview3);

        receiverMeterTextView.setText("Receiver's meter number: " + receivermeternumber);
        receiverNameTextView.setText("Name: " + namereceiver);
        unitsTextView.setText("You must enter the credits that are less or equal to your currently remaining credits.");

        Button sendButton = dialogUnitsInput.findViewById(R.id.send_button);
        Button cancelButton = dialogUnitsInput.findViewById(R.id.cancel_button);

        sendButton.setOnClickListener(v -> {
            TextInputLayout inputUnitsLayout = dialogUnitsInput.findViewById(R.id.units_input_layout);
            EditText edUnits = dialogUnitsInput.findViewById(R.id.units_input);

            edUnits.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int start, int before, int count) {
                    // Do nothing before text changes
                }

                @Override
                public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                    inputUnitsLayout.setError(null); // Clear error on input
                }

                @Override
                public void afterTextChanged(Editable editable) {
                    // Do nothing after text changes
                }
            });
            String unitShifted = edUnits.getText().toString();

            if (unitShifted.isEmpty()) {
                inputUnitsLayout.setError("Transfer units are required");
                edUnits.requestFocus();
                return;
            }

            try {
                unitstobeshifted = Double.parseDouble(unitShifted);
            } catch (NumberFormatException e) {
                inputUnitsLayout.setError("Invalid unit format");
                edUnits.requestFocus();
                return;
            }

            sendUnits();
        });

        cancelButton.setOnClickListener(v -> dialogUnitsInput.dismiss());

        dialogUnitsInput.show();
    }

    private void sendUnits() {
        progressDialog.show();

        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meternumbersender", meternumbersender);
            jsonBody.put("receivermeternumber", receivermeternumber);
            jsonBody.put("unitstobeshifted", unitstobeshifted);
            jsonBody.put("phonesender", phonesender);
            jsonBody.put("phonereceiver", phonereceiver);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                API_sendUnits,
                jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            if (response.has("error")) {
                                progressDialog.dismiss();
                                String errorMsg = response.getString("error");
                                Toast.makeText(getApplicationContext(), errorMsg, Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(getApplicationContext(), "Units transferred successfully", Toast.LENGTH_SHORT).show();
                                getMeterDataPrivate(meternumbersender);
                            }
                        } catch (JSONException e) {
                            progressDialog.dismiss();
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Error parsing server response", Toast.LENGTH_LONG).show();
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
        intent.putExtra("meter", meternumbersender);
        intent.putExtra("meter_type", meter_type);
        intent.putExtra("tariffindex", tariffindex);
        intent.putExtra("fullname", fullname);
        intent.putExtra("phone", phone);
        intent.putExtra("pin", pin);
        progressDialog.dismiss();
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }
}

package com.example.omes;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TokenPage extends AppCompatActivity implements Adapter.OnItemClickListener {

    private String meterNumber;
    String token;
    String units;
    String status="enterused";
    String time;
    String phone;
    String amount;
    String meter_type;

    private List<Model> list;
    private Adapter adapter;
    private RecyclerView recyclerView;
    private ProgressDialog progressDialog;
    private TextView noTokensText;
    private Dialog dialogconfirm;

    String API_retrieveTokens ="http://192.168.215.238:8080/tokens";
    private String API_updateStatusIntoTokenTable="http://192.168.215.238:8080/updateStatusIntoTokenTable";
    String API_meterinfodata ="http://192.168.215.238:8080/getMeterInfo";

    String fullname;
    String pin;
    String tariffindex;

    private Dialog dialogcongratulations;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.tokenpage);

        tokenstoolbar();
        getMeterNumber();

        // Initialize adapter and views
        recyclerView = findViewById(R.id.tokenrecycle);
        noTokensText = findViewById(R.id.no_tokens_text);
        list = new ArrayList<>();
        adapter = new Adapter(this, list, this);

        // Format RecyclerView
        recyclerView.setHasFixedSize(true);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);

        // Call method to request data and write into adapter
        retrieveTokens();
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


    @Override
    public void onItemClick(int position) {
        // Get the selected Model based on the clicked position
        Model selectedModel = list.get(position);

        // Initialize data from the selected model
        meterNumber = selectedModel.getMeternumber();
        units = selectedModel.getUnits();
        token = selectedModel.getToken().replaceAll("\\s+", ""); // Assuming your Model class has this method
        status = selectedModel.getStatus(); // Assuming your Model class has this method
        time = selectedModel.getTime(); // Assuming your Model class has this method
        phone = selectedModel.getPhone(); // Assuming your Model class has this method
        amount = selectedModel.getAmount(); // Assuming your Model class has this method

        // Pass the selected meter number and units to the confirmation dialog
        entertokenconfirm(meterNumber, units);
    }
    public void back(View view) {
        // Close the current activity or navigate back
        finish(); // This will close the current activity
    }

    private void entertokenconfirm(String meterNumber, String units) {
        dialogconfirm = new Dialog(this);
        dialogconfirm.setContentView(R.layout.enterconfirm);
        dialogconfirm.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialogconfirm.setCancelable(true);

        WindowManager.LayoutParams layoutParams = dialogconfirm.getWindow().getAttributes();
        layoutParams.dimAmount = 0.9f;
        dialogconfirm.getWindow().setAttributes(layoutParams);
        dialogconfirm.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        // Set the data in the confirmation dialog
        TextView infoTextView = dialogconfirm.findViewById(R.id.textview7);
        TextView meterNumberTextView = dialogconfirm.findViewById(R.id.textview8);
        TextView unitsTextView = dialogconfirm.findViewById(R.id.textview9);

        infoTextView.setText("You are about to Enter electricity credits.");
        meterNumberTextView.setText("Meter Number: " + meterNumber);
        unitsTextView.setText("Units: " + units + " KWH");

        Button confirmButton = dialogconfirm.findViewById(R.id.confirm_button);
        Button cancelButton = dialogconfirm.findViewById(R.id.cancel_button);

        confirmButton.setOnClickListener(v -> {
            dialogconfirm.dismiss();
            // Handle confirmation logic here
            status="enterused";
            updateStatusIntoTokenTable();
        });

        cancelButton.setOnClickListener(v ->
                dialogconfirm.dismiss()
        );

        dialogconfirm.show();
    }

    private void updateStatusIntoTokenTable() {
        progressDialog.show();

        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meternumber", meterNumber);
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
                            progressDialog.dismiss();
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
            tv2.setText("Meter Number : "+meterNumber);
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

                    getMeterDataPrivate(meterNumber);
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
        intent.putExtra("meter", meterNumber);
        intent.putExtra("meter_type", meter_type);
        intent.putExtra("tariffindex", tariffindex);
        intent.putExtra("fullname", fullname);
        intent.putExtra("phone", phone);
        intent.putExtra("pin", pin);
        progressDialog.dismiss();
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    private void retrieveTokens() {
        progressDialog.show();

        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meternumber", meterNumber);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_retrieveTokens, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            // Access the "data" array in the JSON response
                            JSONArray dataArray = response.optJSONArray("data");

                            if (dataArray != null && dataArray.length() > 0) {
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject object = dataArray.getJSONObject(i);
                                    String token = formatToken(object.getString("token"));

                                    list.add(new Model(
                                            object.getString("meternumber"),
                                            token,
                                            object.getString("units"),
                                            object.getString("status"),
                                            object.getString("transactiontime"),
                                            object.getString("transactionphone"),
                                            object.getString("amount")
                                    ));
                                }
                                // Hide the no tokens text and notify adapter of the changes
                                progressDialog.dismiss();
                                noTokensText.setVisibility(View.GONE);
                            } else {
                                // Show the no tokens text
                                progressDialog.dismiss();
                                noTokensText.setVisibility(View.VISIBLE);
                            }

                            progressDialog.dismiss();
                            adapter.notifyDataSetChanged();

                        } catch (JSONException e) {
                            progressDialog.dismiss();
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Error parsing JSON response", Toast.LENGTH_SHORT).show();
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
        Intent intent = new Intent(TokenPage.this, NetworkErrorActivity.class);
        intent.putExtra("ERROR_MESSAGE", errorMessage);
        progressDialog.dismiss();
        startActivity(intent);
    }

    private void tokenstoolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Set the title for the Toolbar
        toolbar.setTitle("Tokens");

        // Enable the home button to allow navigation back
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    public void getMeterNumber() {
        Intent i = getIntent();
        meterNumber = i.getStringExtra("meter");
    }

    // Method to format the token
    private String formatToken(String token) {
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < token.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                formatted.append("  "); // Add space every 4 digits
            }
            formatted.append(token.charAt(i));
        }
        return formatted.toString();
    }
}

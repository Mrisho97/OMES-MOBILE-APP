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
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {
    String meterNumber;
    String fullname;
    String phone;
    String pin;
    String tariffindex;
    String meter_type;

    String API_meterinfodata ="http://192.168.215.238:8080/getMeterInfo";

    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize ProgressDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
    }
    public void back(View view) {
        // Close the current activity or navigate back
        finish(); // This will close the current activity
    }

    public void enter(View v) {
        TextInputLayout inputLayoutMeterNumber = findViewById(R.id.meter_number_input_layout);
        EditText r = findViewById(R.id.meter_number_input);
        meterNumber = r.getText().toString();

        r.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // Do nothing before text changes
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // As soon as the user types, clear the error and show the password toggle
                inputLayoutMeterNumber.setError(null);  // Clear the error
                inputLayoutMeterNumber.setEndIconVisible(true);  // Show the password toggle icon
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Do nothing after text changes
            }
        });
        if (meterNumber.isEmpty()) {
            // Show error and hide the password toggle icon
            inputLayoutMeterNumber.setError("Meter number is required!");
            inputLayoutMeterNumber.setEndIconVisible(false);  // Hide password toggle when error is shown
            r.requestFocus();
            return;
        } else {
            // Clear error and show the password toggle icon
            inputLayoutMeterNumber.setError(null);  // Clear the error
            inputLayoutMeterNumber.setEndIconVisible(true);
        }

        // Call the method to fetch meter data from private
        getMeterDataPrivate(meterNumber);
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
                        progressDialog.dismiss();

                        try {
                            if (response.has("error")) {
                                // If not found in private, search in public
                                Toast.makeText(getApplicationContext(), "Meter number not found", Toast.LENGTH_SHORT).show();
                                //getMeterDataPublic(meterNumber);
                            } else {
                                meter_type = response.getString("meter_type");

                                if("private".equals(meter_type)){
                                    tariffindex = response.getString("tariffindex");
                                    fullname = response.getString("CustomerName");
                                    phone = response.getString("SitePhone");
                                    pin = response.getString("pin");
                                    openPrivateMenuActivity();
                                }else{
                                    tariffindex = response.getString("tariffindex");
                                    fullname = response.getString("CustomerName");
                                    phone = response.getString("SitePhone");
                                    openPublicMenuActivity();
                                }

                            }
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
                        Log.e("VolleyError", "Error: ", error);
                        String errorMessage = (error.getMessage() != null) ? error.getMessage() : "Unknown network error";
                        showNetworkError(errorMessage);
                    }
                }
        );

        queue.add(request);
    }
    private void showNetworkError(String errorMessage) {
        Intent intent = new Intent(MainActivity.this, NetworkErrorActivity.class);
        intent.putExtra("ERROR_MESSAGE", errorMessage);
        progressDialog.dismiss();
        startActivity(intent);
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
        startActivity(intent);
    }

    private void openPublicMenuActivity() {
        progressDialog.dismiss();
        Intent intent = new Intent(this, PublicMenu.class);
        intent.putExtra("meter", meterNumber);
        intent.putExtra("meter_type", meter_type);
       // intent.putExtra("mmiliki_id", mmiliki_id);
        intent.putExtra("tariffindex", tariffindex);
        intent.putExtra("fullname", fullname);
        intent.putExtra("phone", phone);
        startActivity(intent);
    }
}

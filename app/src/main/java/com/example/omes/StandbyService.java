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
import android.widget.ImageView;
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

import java.text.DecimalFormat;
import java.util.InputMismatchException;

public class StandbyService extends AppCompatActivity {

    private Dialog addwallet;
    private Dialog dialogwalletcomfirn;
    private Dialog dialogwalletpopup;
    private Dialog addstandbyamount;
    private Dialog dialogamountcomfirn;


    String meternumber;
    int wallet;
    int standbyamount;
    double standbyunits;
    int newwallet;
    String tariffindex;
    private String phone;
    String meter_type;

    private int wallettoadd;
    private int amounttoadd;

    private double TARIFF_PRICE;
    private double standbyUnits;
    private int standbyamountnew;

    String API_addWallet ="http://192.168.215.238:8080/addWallet";
    String API_addStandbyAmountAndUnits ="http://192.168.215.238:8080/addStandbyAmountAndUnitsService";

    String API_meterinfodata ="http://192.168.215.238:8080/getMeterInfo";


    private ProgressDialog progressDialog;

    String mmiliki_id;
    String portnumber;
    String fullname;
    String pin;
    String totalunits;



    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.standbyservice);

        privatetoolbar();

        getMeterNumber();
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);

        // Find the ImageView
        ImageView imageViewAdd = findViewById(R.id.image_view_add);

        // Set OnClickListener
        imageViewAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleImageViewClick(); // Call the method to handle the click
            }
        });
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


    private void handleImageViewClick() {
        addwallet = new Dialog(this);
        addwallet.setContentView(R.layout.addwalletlayout); // Use your existing layout or create a new one
        addwallet.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        addwallet.setCancelable(true);

        WindowManager.LayoutParams layoutParams = addwallet.getWindow().getAttributes();
        layoutParams.dimAmount = 0.8f;
        addwallet.getWindow().setAttributes(layoutParams);
        addwallet.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        TextInputLayout inputLayoutWallet= addwallet.findViewById(R.id.addwallet_layout);
        EditText edamount = addwallet.findViewById(R.id.addwallet);
        Button button = addwallet.findViewById(R.id.add);

        button.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                String enteredamount = edamount.getText().toString();

                edamount.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        // Do nothing before text changes
                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        // As soon as the user types, clear the error and show the password toggle
                        inputLayoutWallet.setError(null);  // Clear the error
                        inputLayoutWallet.setEndIconVisible(true);  // Show the password toggle icon
                    }

                    @Override
                    public void afterTextChanged(Editable editable) {
                        // Do nothing after text changes
                    }
                });

                // Check if the input field is empty
                if (enteredamount.isEmpty()) {
                    inputLayoutWallet.setError("Please enter an amount.");
                    edamount.requestFocus();
                    return;
                }
                wallettoadd =Integer.parseInt(enteredamount);


                if (wallet < 1000) {
                    int walletRequired = 1000 - wallet;
                    if (wallettoadd >= walletRequired) {
                        // Valid input, proceed to update the account

                        newwallet = wallet+ wallettoadd;
                        walletconfirmationdialog();
                        //Toast.makeText(StandbyService.this, "You have added to your main standby balance. Your new balance is " + newwallet + " TZS.", Toast.LENGTH_SHORT).show();
                    } else {
                        inputLayoutWallet.setError("The amount should be greater than or equal to " + walletRequired + " TZS");
                        inputLayoutWallet.setEndIconVisible(false);  // Hide password toggle when error is shown
                        edamount.requestFocus();
                    }
                } else if (wallettoadd >= 1000) {
                    // Valid input for standbyAccount >= 1000
                    newwallet =wallet+ wallettoadd;
                    walletconfirmationdialog();
                    //addwallet.dismiss();
                   // Toast.makeText(StandbyService.this, "You have added to your main standby balance. Your new balance is " + newwallet + " TZS.", Toast.LENGTH_SHORT).show();
                }else if(wallet>1000 && wallettoadd != 0){
                    // Valid input for standbyAccount >= 1000
                    newwallet =wallet+ wallettoadd;
                    walletconfirmationdialog();
                }else {
                    inputLayoutWallet.setError("Invalid amount. Please enter an amount greater than 1000 TZS.");
                    inputLayoutWallet.setEndIconVisible(false);  // Hide password toggle when error is shown
                    edamount.requestFocus();
                }
            }
        });

        addwallet.show();

    }

    private void walletconfirmationdialog() {
        dialogwalletcomfirn = new Dialog(this);
        dialogwalletcomfirn.setContentView(R.layout.wallateconfirmationdialog); // Use your existing layout or create a new one
        dialogwalletcomfirn.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialogwalletcomfirn.setCancelable(false);

        WindowManager.LayoutParams layoutParams = dialogwalletcomfirn.getWindow().getAttributes();
        layoutParams.dimAmount = 0.8f;
        dialogwalletcomfirn.getWindow().setAttributes(layoutParams);
        dialogwalletcomfirn.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        // Set the data in the confirmation dialog
        TextView infoTextView = dialogwalletcomfirn.findViewById(R.id.textviewconfim);

        infoTextView.setText("Your previous Standby Wallet was "+wallet+" TZS, you are now about to add "+ wallettoadd +" TZS in Standby Wallet. Your new Standby Wallet will be "+newwallet+ " TZS.");



        Button confirmButton = dialogwalletcomfirn.findViewById(R.id.confirm_button);
        Button cancelButton = dialogwalletcomfirn.findViewById(R.id.cancel_button);

        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addWallet();

            }
        });

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle cancellation action here
                dialogwalletcomfirn.dismiss();
            }
        });

        dialogwalletcomfirn.show();
    }

    private void addWallet(){
        progressDialog.show();
        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meternumber", meternumber);
            jsonBody.put("wallet", newwallet);
            jsonBody.put("phone", phone);

        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_addWallet, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            boolean success = response.getBoolean("success");
                            String message = response.getString("message");

                            if (success) {
                                getMeterDataPrivate(meternumber);
                                Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                                // You can add more logic here if needed, e.g., redirect or update UI
                            } else {
                                progressDialog.dismiss(); // Always dismiss once we get a response
                                Toast.makeText(getApplicationContext(), "Failed: " + message, Toast.LENGTH_LONG).show();
                            }

                        } catch (JSONException e) {
                            progressDialog.dismiss(); // Always dismiss once we get a response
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
        Intent intent = new Intent(StandbyService.this, NetworkErrorActivity.class);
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

    public void privatetoolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setTitle("Private Menu");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    public void getMeterNumber() {
        Intent i = getIntent();
        meternumber = i.getStringExtra("meter");
        meter_type = i.getStringExtra("meter_type");

        wallet = (int) Double.parseDouble(i.getStringExtra("wallet"));
        standbyamount = (int) Double.parseDouble(i.getStringExtra("standbyamount"));
        standbyunits = Double.parseDouble(i.getStringExtra("standbyunits"));
        tariffindex = i.getStringExtra("tariffindex");
        TARIFF_PRICE = Double.parseDouble(i.getStringExtra("TARIFF_PRICE"));
        phone = i.getStringExtra("phone");


       // Toast.makeText(getApplicationContext(), "phone "+phone, Toast.LENGTH_SHORT).show();

        TextView t1 = findViewById(R.id.text_view_amount);
        TextView t2 = findViewById(R.id.amountvalue);
        TextView t3 = findViewById(R.id.standbyunitsvalue);

        t1.setText(wallet + " TZS");
        t2.setText(standbyamount + " TZS");
        t3.setText(standbyunits + " KWH");

    }
    public void back(View view) {
        // Close the current activity or navigate back
        finish(); // This will close the current activity
    }

    public void addamount(View view){
        if(wallet<1000 || standbyamount>wallet){
           // Pop up to to show that the standby amount should be added
            walletPopUp();
        }else{
            addStandbyAmount();
        }

    }

    private void addStandbyAmount() {
        addstandbyamount = new Dialog(this);
        addstandbyamount.setContentView(R.layout.addamountlayout); // Use your existing layout or create a new one
        addstandbyamount.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        addstandbyamount.setCancelable(true);

        WindowManager.LayoutParams layoutParams = addstandbyamount.getWindow().getAttributes();
        layoutParams.dimAmount = 0.8f;
        addstandbyamount.getWindow().setAttributes(layoutParams);
        addstandbyamount.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        TextInputLayout inputLayoutAmount= addstandbyamount.findViewById(R.id.addamount_layout);
        EditText edamount = addstandbyamount.findViewById(R.id.addamount);
        Button button = addstandbyamount.findViewById(R.id.add);

        button.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                String enteredamount = edamount.getText().toString();

                edamount.addTextChangedListener(new TextWatcher() {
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

                // Check if the input field is empty
                if (enteredamount.isEmpty()) {
                    inputLayoutAmount.setError("Please enter an amount.");
                    edamount.requestFocus();
                    return;
                }

                amounttoadd =Integer.parseInt(enteredamount);

                try {
                    int amountRequired=wallet-standbyamount;
//                    if(amount==0 || standbyamount >wallet){
//                        walletPopUp();
//                        return;
//                    }


                    if (amounttoadd <= amountRequired && amounttoadd>=1000 && standbyamount==0) {
                        standbyamountnew =standbyamount+ amounttoadd;
                        calcUnits(standbyamountnew);
                        //updateStandbyAmountAndUnits() in tables;
                        amountconfirmdialog();


                    } else if(standbyamount>=1000 && amounttoadd<=amountRequired && amounttoadd>0){

                        standbyamountnew =standbyamount+ amounttoadd;
                        calcUnits(standbyamountnew);
                        //updateStandbyAmountAndUnits() in tables;
                        amountconfirmdialog();

                    }else {
                        if(standbyamount>1000){
                            inputLayoutAmount.setError("The amount should be less or equal to " + amountRequired + " TZS");
                            inputLayoutAmount.setEndIconVisible(false);  // Hide password toggle when error is shown
                            edamount.requestFocus();
                        }else {
                            inputLayoutAmount.setError("The amount should be greater than 1000 and less or equal to " + amountRequired + " TZS");
                            inputLayoutAmount.setEndIconVisible(false);  // Hide password toggle when error is shown
                            edamount.requestFocus();
                        }
                    }
                } catch (InputMismatchException e) {
                    inputLayoutAmount.setError("Invalid amount, try again");
                    inputLayoutAmount.setEndIconVisible(false);  // Hide password toggle when error is shown
                    edamount.requestFocus();
                }
            }
        });

        addstandbyamount.show();
    }

    private void calcUnits(int standbyamountnew) {

        // Calculate units based on tariff index
        try {
            DecimalFormat df = new DecimalFormat("#.###");
            standbyUnits= Double.parseDouble(df.format(standbyamountnew / TARIFF_PRICE));
        } catch (Exception e) {
            Log.e("UnitCalculation", "Error calculating units: " + e.getMessage());
            Toast.makeText(this, "Error calculating units. Please try again.", Toast.LENGTH_LONG).show();
            return;
        }

    }

    private void amountconfirmdialog() {
        dialogamountcomfirn = new Dialog(this);
        dialogamountcomfirn.setContentView(R.layout.amountconfirmationdialog); // Use your existing layout or create a new one
        dialogamountcomfirn.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialogamountcomfirn.setCancelable(false);

        WindowManager.LayoutParams layoutParams = dialogamountcomfirn.getWindow().getAttributes();
        layoutParams.dimAmount = 0.8f;
        dialogamountcomfirn.getWindow().setAttributes(layoutParams);
        dialogamountcomfirn.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        // Set the data in the confirmation dialog
        TextView infoTextView = dialogamountcomfirn.findViewById(R.id.textviewconfim);

        infoTextView.setText("You are about to add "+amounttoadd+" TZS in your standby amount.Your new standby amount is "+standbyamountnew+" TZS, You will get "+standbyUnits+" KHW as your units run out.");

        Button confirmButton = dialogamountcomfirn.findViewById(R.id.confirm_button);
        Button cancelButton = dialogamountcomfirn.findViewById(R.id.cancel_button);

        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                addStandbyAmountAndUnits();
            }
        });

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle cancellation action here
                dialogamountcomfirn.dismiss();
            }
        });

        dialogamountcomfirn.show();
    }

    private void addStandbyAmountAndUnits() {
        progressDialog.show();
        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meternumber", meternumber);
            jsonBody.put("standbyamount", standbyamountnew);
            jsonBody.put("standbyunits", standbyUnits);
            jsonBody.put("phone", phone);

        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_addStandbyAmountAndUnits, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            boolean success = response.getBoolean("success");
                            String message = response.getString("message");

                            if (success) {
                                getMeterDataPrivate(meternumber);
                                Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                                // Optionally update UI or navigate
                            } else {
                                progressDialog.dismiss(); // Dismiss after receiving a response
                                Toast.makeText(getApplicationContext(), "Failed: " + message, Toast.LENGTH_LONG).show();
                            }

                        } catch (JSONException e) {
                            progressDialog.dismiss(); // Dismiss after receiving a response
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


    private void walletPopUp() {
        dialogwalletpopup = new Dialog(this);
        dialogwalletpopup.setContentView(R.layout.walletpopup); // Use your existing layout or create a new one
        dialogwalletpopup.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialogwalletpopup.setCancelable(true);

        WindowManager.LayoutParams layoutParams = dialogwalletpopup.getWindow().getAttributes();
        layoutParams.dimAmount = 0.8f;
        dialogwalletpopup.getWindow().setAttributes(layoutParams);
        dialogwalletpopup.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        // Set the data in the confirmation dialog
        TextView infoTextView = dialogwalletpopup.findViewById(R.id.alertmassage);

        double amount=wallet-standbyamount;

        if(wallet<1000) {
            infoTextView.setText("You cant add standby amount because your wallet " + wallet + " TZS is less than 1000 TZS");
        }else if(standbyamount>wallet){
            infoTextView.setText("You cant add standby amount because your wallet " + wallet + " TZS is less than your standby amount "+standbyamount+" TZS");
        }



        Button buttonaddwallet = dialogwalletpopup.findViewById(R.id.add);

        buttonaddwallet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleImageViewClick();
            }
        });

        dialogwalletpopup.show();
    }

}

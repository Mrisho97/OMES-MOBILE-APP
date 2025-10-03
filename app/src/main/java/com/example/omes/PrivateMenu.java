package com.example.omes;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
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

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PrivateMenu extends AppCompatActivity {

    private Dialog setPinDialog;
    private Dialog enterPinDialog;

    String meterNumber;
    String meter_type;
    String nida;
    String fullname;
    String phone;
    String pin;


    String tariffindex;
    String index_type;
    String indexPrice;
    String totalunits;
    String creditsRemaining;
//    String voltage;
//    String current;
//    String power;
    String totalcreditspurchased;
    String totalcreditsconsumed;


    String wallet;
    String standbyamount;
    String standbyunits;

    String API_retrievetariffsforlater="http://192.168.215.238:8080/getTariff";
    String API_retrieveCredits="http://192.168.215.238:8080/meterData";

    String API_retrieveStandbyData="http://192.168.215.238:8080/retrieveStandbyData";

    String API_retrieveOTPDataForSetPIN="http://192.168.215.238:8080/retrieveOTPDataForSetPIN";

    //String API_URL3="https://umeme.alhusnaintradersltd.com/retrieveDataFromStandbyService.php";
    //String API_URL4="https://umeme.alhusnaintradersltd.com/retrieveOTPData.php";

    GridView grid;

    int icons[] = {
            R.drawable.baseline_lightbulb_outline_24 ,
            R.drawable.baseline_credit_score_24,
            R.drawable.baseline_credit_card_24,
            R.drawable.baseline_download_24,
            R.drawable.baseline_import_export_24,
            R.drawable.baseline_model_training_24,
            R.drawable.baseline_manage_accounts_24
    };

    String name[] = {"Buy Credits", "Enter Credits", "View Credits", "Tokens", "Transfer Credits","Auto Buy" ,"Self Care"};

    int buydialogicons[] = {
            R.drawable.baseline_lightbulb_24,
            R.drawable.baseline_light_mode_24
    };

    String buydialogname[] = {"Use Later", "Enter Direct"};
    Dialog dialogbuy;

    private ProgressDialog progressDialog;
    private String otp;
    private String expiretime;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.privatemenu);

        privatetoolbar();

        // Initialize ProgressDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);

        getMeterNumber();
        gridMenu();
        buyDialog(); // Prepare the dialog (but don’t show it yet)

        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) ImageView imageViewAdd = findViewById(R.id.image_view_info);

        // Set OnClickListener
        imageViewAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PrivateMenu.this, NewsPage.class);
                startActivity(intent);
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



    public void privatetoolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Set the title for the Toolbar
        toolbar.setTitle("Private Menu");

        // Enable the home button to allow navigation back
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Show the back button
            getSupportActionBar().setDisplayShowHomeEnabled(true);

        }
    }


    public void getMeterNumber() {
        Intent i = getIntent();
        meterNumber = i.getStringExtra("meter");
        meter_type = i.getStringExtra("meter_type");
        fullname = i.getStringExtra("fullname");
        tariffindex = i.getStringExtra("tariffindex");
        phone = i.getStringExtra("phone");
        pin = i.getStringExtra("pin");

        TextView t1= findViewById(R.id.meternumber);
        TextView t2 = findViewById(R.id.mmilikiname);


        t1.setText(meterNumber);
        t2.setText(fullname);
//        t3.setText(portnumber);
    }

    public void gridMenu() {
        grid = findViewById(R.id.datagrid);
        GridAdapter ga = new GridAdapter(name, icons, this);
        grid.setAdapter(ga);

        // Set an item click listener for the GridView
        grid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    dialogbuy.show();
                } else if (position == 1) {
                    Intent i = new Intent(PrivateMenu.this, EnterCredits.class);
                    i.putExtra("meter", meterNumber);
                    i.putExtra("meter_type", meter_type);
                    startActivity(i);
                }else if (position == 2) {
                    //fetch data from the database
                    retrieveCredits();

                } else if (position >= 3 && position <= 5) {  // For positions 3, 4, 5
                    if (pin.equals("null") || pin.isEmpty()) {
                        setPinDialog();
                    } else {
                        showPinDialog(position);  // Pass position to showPinDialog
                    }
                } else if (position == 6) {
                    showDialog();
                } else {
                    Toast.makeText(PrivateMenu.this, "Clicked: " + name[position], Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

    private void retrieveCredits() {
        progressDialog.show();

        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meternumber", meterNumber);
            jsonBody.put("tariffindex", tariffindex);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_retrieveCredits, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                       try{
//                            voltage = response.getString("voltage");
//                            current = response.getString("current");
//                            power = response.getString("power");
                            totalcreditspurchased = response.getString("CurrentTanescoCutoffReading");
                            totalcreditsconsumed = response.getString("EnergyMain");
                            creditsRemaining = response.getString("creditsRemaining");
                            index_type = response.getString("index_type");
                            indexPrice = response.getString("price");

                            Intent i = new Intent(PrivateMenu.this, ViewCredits.class);
//                            i.putExtra("voltage", voltage);
//                            i.putExtra("current", current);
//                            i.putExtra("power", power);
                            i.putExtra("totalunits", creditsRemaining);
                            i.putExtra("totalcreditspurchased", totalcreditspurchased);
                            i.putExtra("totalcreditsconsumed", totalcreditsconsumed);
                            i.putExtra("indexPrice", indexPrice);
                            i.putExtra("index_type", index_type);
                            progressDialog.dismiss();
                            startActivity(i);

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

    private void showPinDialog(int position) {
        enterPinDialog = new Dialog(this);
        enterPinDialog.setContentView(R.layout.pindialog);
        enterPinDialog.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        enterPinDialog.setCancelable(true);

        WindowManager.LayoutParams layoutParams = enterPinDialog.getWindow().getAttributes();
        layoutParams.dimAmount = 0.8f;
        enterPinDialog.getWindow().setAttributes(layoutParams);
        enterPinDialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        TextInputLayout inputLayoutPin = enterPinDialog.findViewById(R.id.enterpin);
        EditText edpin = enterPinDialog.findViewById(R.id.input_pin1);

        Button button = enterPinDialog.findViewById(R.id.enter);

        button.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                String enteredpin = edpin.getText().toString();

                edpin.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        // Do nothing before text changes
                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        // As soon as the user types, clear the error and show the password toggle
                        inputLayoutPin.setError(null);  // Clear the error
                        inputLayoutPin.setEndIconVisible(true);  // Show the password toggle icon
                    }

                    @Override
                    public void afterTextChanged(Editable editable) {
                        // Do nothing after text changes
                    }
                });



                try {
                    enteredpin = hashPassword(enteredpin);
                } catch (NoSuchAlgorithmException e) {
                    throw new RuntimeException(e);
                }


                if (pin.equals(enteredpin)) {
                    // Display unique toast for the corresponding grid item
                    switch (position) {
                        case 3:
                            enterPinDialog.dismiss();
                            Intent intenttoken = new Intent(PrivateMenu.this, TokenPage.class);
                            intenttoken.putExtra("meter", meterNumber);
                            startActivity(intenttoken);
                            break;
                        case 4:
                            enterPinDialog.dismiss();

                            Intent intent = new Intent(PrivateMenu.this, TransferCredits.class);
                            intent.putExtra("meter", meterNumber);
                            intent.putExtra("tariffindex", tariffindex);
                            intent.putExtra("totalunitssender", totalunits);
                            intent.putExtra("phone", phone);
                            intent.putExtra("meter_type", meter_type);
                            startActivity(intent);
                            //Toast.makeText(PrivateMenu.this, "meter"+meterNumber+" index"+tariffindex+" units"+totalunits, Toast.LENGTH_SHORT).show();
                            break;
                        case 5:
                            enterPinDialog.dismiss();
                            //retrieve data from database
                            retrieveStandbyData();
                            //retrieveDataFromStandbyService();
                            break;
                        default:
                            enterPinDialog.dismiss();
                            Toast.makeText(PrivateMenu.this, "PIN Entered Correctly", Toast.LENGTH_SHORT).show();
                            break;
                    }
                } else {
                    inputLayoutPin.setError("Incorrect PIN");
                    inputLayoutPin.setEndIconVisible(false);  // Hide password toggle when error is shown
                    edpin.requestFocus();
                    return;
                }
            }
        });


        enterPinDialog.show();
    }

    private void retrieveStandbyData() {
        progressDialog.show();

        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meternumber", meterNumber);
            jsonBody.put("tariffindex", tariffindex);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_retrieveStandbyData, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            if (response.has("success") && response.getBoolean("success")) {
                                wallet = response.getString("wallet");
                                standbyamount = response.getString("standbyamount");
                                standbyunits = response.getString("standbyunits");
                                indexPrice = response.getString("price");

                                Log.d("StandbyData", "meter: " + meterNumber +
                                        ", wallet: " + wallet +
                                        ", standbyamount: " + standbyamount +
                                        ", standbyunits: " + standbyunits +
                                        ", tariffindex: " + tariffindex +
                                        ", TARIFF_PRICE: " + indexPrice +
                                        ", phone: " + phone +
                                        ", meter_type: " + meter_type +
                                        ", full JSON response: " + response.toString());
                                Intent i = new Intent(PrivateMenu.this, StandbyService.class);
                                i.putExtra("meter", meterNumber);
                                i.putExtra("wallet", wallet);
                                i.putExtra("standbyamount", standbyamount);
                                i.putExtra("standbyunits", standbyunits);
                                i.putExtra("tariffindex", tariffindex);
                                i.putExtra("TARIFF_PRICE", indexPrice);
                                i.putExtra("phone", phone);
                                i.putExtra("meter_type", meter_type);
                                progressDialog.dismiss();
                                startActivity(i);
                            } else if (response.has("error")) {
                                progressDialog.dismiss();
                                String errorMsg = response.getString("error");
                                Toast.makeText(getApplicationContext(), "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), "Unexpected response format.", Toast.LENGTH_LONG).show();
                            }
                        } catch (JSONException e) {
                            progressDialog.dismiss();
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Response parsing error: " + e.getMessage(), Toast.LENGTH_LONG).show();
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

    private static String hashPassword(String password) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = md.digest(password.getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private void setPinDialog() {
        setPinDialog = new Dialog(this);
        setPinDialog.setContentView(R.layout.setpindialog); // Use your existing layout or create a new one
        setPinDialog.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        setPinDialog.setCancelable(true);

        WindowManager.LayoutParams layoutParams = setPinDialog.getWindow().getAttributes();
        layoutParams.dimAmount = 0.8f;
        setPinDialog.getWindow().setAttributes(layoutParams);
        setPinDialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        Button button = setPinDialog.findViewById(R.id.setpin);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Dismiss the confirmation dialog
                retrieveOTPDataForSetPIN();
                //retrieveOTPData();
            }
        });

        setPinDialog.show();


    }



    private void retrieveOTPDataForSetPIN() {
        progressDialog.show();
        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meternumber", meterNumber);
            jsonBody.put("phone", phone);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_retrieveOTPDataForSetPIN, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {

                            if (response.has("error")) {
                                String error = response.getString("error");
                                if ("No OTP data found for this meter number and phone.".equals(error)) {
                                    // Redirect to SetPin if no OTP data is found or status is not unused
                                    Intent i = new Intent(PrivateMenu.this, SetPin.class);
                                    i.putExtra("meter", meterNumber);
                                    i.putExtra("phone", phone);
                                    i.putExtra("meter_type", meter_type);
                                   //i.putExtra("nida", nida);
                                    progressDialog.dismiss();
                                    startActivity(i);
                                    return;  // Exit the method after redirect
                                }
                            }


                            otp = response.getString("otpcode");
                            expiretime = response.getString("expirytime");

                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

                            try {
                                // Parse the expiretime string into a Date object
                                Date expiretimeDate = dateFormat.parse(expiretime);

                                if (expiretimeDate != null) {
                                    // Get the timestamp in milliseconds
                                    long expiretimeMillis = expiretimeDate.getTime();

                                    // Get the current time in milliseconds
                                    long currentTimeMillis = System.currentTimeMillis();

                                    // Compare current time with expiretime
                                    if (currentTimeMillis > expiretimeMillis) {
                                        // OTP has expired, proceed with logic
                                        Intent i = new Intent(PrivateMenu.this, SetPin.class);
                                        i.putExtra("meter", meterNumber);
                                        i.putExtra("phone", phone);
                                        i.putExtra("nida", nida);
                                        progressDialog.dismiss();
                                        startActivity(i);
                                    } else {

                                        Intent i = new Intent(PrivateMenu.this, OtpPage.class);
                                        i.putExtra("meter", meterNumber);
                                        i.putExtra("phonenumber", phone);
                                        i.putExtra("otp", otp);
                                        //i.putExtra("nida", nida);
                                        i.putExtra("expiretime", expiretime);
                                        progressDialog.dismiss();
                                        startActivity(i);
                                        //finish();
                                    }
                                } else {
                                    // Handle the case where the parsing failed
                                    progressDialog.dismiss();
                                    Toast.makeText(PrivateMenu.this, "Invalid expire time format.", Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception e) {
                                // Handle parsing exception
                                progressDialog.dismiss();
                                e.printStackTrace();
                                Toast.makeText(PrivateMenu.this, "Error parsing expire time.", Toast.LENGTH_SHORT).show();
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


    private void showDialog() {
        final Dialog dialog= new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.bottomsheet);

        if(pin.equals("null") || pin.isEmpty()){

            LinearLayout changepin=dialog.findViewById(R.id.changepin);
            LinearLayout forgotpin=dialog.findViewById(R.id.forgotpin);

            // Set changepin and forgotpin to be invisible
            changepin.setVisibility(View.GONE);
            forgotpin.setVisibility(View.GONE);

            LinearLayout setpin=dialog.findViewById(R.id.setpin);


            setpin.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    retrieveOTPData();
                }
            });



            dialog.show();
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
            dialog.getWindow().setGravity(Gravity.BOTTOM);

        }else{

            LinearLayout setpin=dialog.findViewById(R.id.setpin);
            setpin.setVisibility(View.GONE);

            LinearLayout changepin=dialog.findViewById(R.id.changepin);
            LinearLayout forgotpin=dialog.findViewById(R.id.forgotpin);


            changepin.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    changePin();
                    //Toast.makeText(PrivateMenu.this, "Change PIN clicked" , Toast.LENGTH_SHORT).show();
                }
            });
            forgotpin.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    retrieveOTPDataForSetPIN();
                    //Toast.makeText(PrivateMenu.this, "Forgot PIN clicked" , Toast.LENGTH_SHORT).show();
                }
            });

            dialog.show();
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
            dialog.getWindow().setGravity(Gravity.BOTTOM);

        }

    }
    public void back(View view) {
        // Close the current activity or navigate back
        finish(); // This will close the current activity
    }

    private void changePin() {
        enterPinDialog = new Dialog(this);
        enterPinDialog.setContentView(R.layout.pindialog);
        enterPinDialog.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        enterPinDialog.setCancelable(true);

        WindowManager.LayoutParams layoutParams = enterPinDialog.getWindow().getAttributes();
        layoutParams.dimAmount = 0.8f;
        enterPinDialog.getWindow().setAttributes(layoutParams);
        enterPinDialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        TextInputLayout inputLayoutPin = enterPinDialog.findViewById(R.id.enterpin);
        EditText edpin = enterPinDialog.findViewById(R.id.input_pin1);

        Button button = enterPinDialog.findViewById(R.id.enter);

        button.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                String enteredpin = edpin.getText().toString();

                edpin.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        // Do nothing before text changes
                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        // As soon as the user types, clear the error and show the password toggle
                        inputLayoutPin.setError(null);  // Clear the error
                        inputLayoutPin.setEndIconVisible(true);  // Show the password toggle icon
                    }

                    @Override
                    public void afterTextChanged(Editable editable) {
                        // Do nothing after text changes
                    }
                });



                try {
                    enteredpin = hashPassword(enteredpin);
                } catch (NoSuchAlgorithmException e) {
                    throw new RuntimeException(e);
                }


                if (pin.equals(enteredpin)) {
                    Intent i= new Intent(PrivateMenu.this, InsertPin.class);
                    i.putExtra("meter", meterNumber);
                    i.putExtra("nida", nida);
                    i.putExtra("phonenumber", phone);
                    startActivity(i);
                    enterPinDialog.dismiss();
                } else {
                    inputLayoutPin.setError("Incorrect PIN");
                    inputLayoutPin.setEndIconVisible(false);  // Hide password toggle when error is shown
                    edpin.requestFocus();
                    return;
                }
            }
        });


        enterPinDialog.show();
    }

    private void retrieveOTPData() {
        progressDialog.show();
        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("meternumber", meterNumber);
            jsonBody.put("phone", phone);

        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_retrieveOTPDataForSetPIN, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {

                            if (response.has("error")) {
                                String error = response.getString("error");
                                if ("No OTP data found for this meter number and phone.".equals(error)) {
                                    // Redirect to SetPin if no OTP data is found or status is not unused
                                    Intent i = new Intent(PrivateMenu.this, SetPin.class);
                                    i.putExtra("meter", meterNumber);
                                    i.putExtra("phone", phone);
                                    i.putExtra("nida", nida);
                                    progressDialog.dismiss();
                                    startActivity(i);
                                }
                            }


                            otp = response.getString("otpcode");
                            expiretime = response.getString("expirytime");

                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

                            try {
                                // Parse the expiretime string into a Date object
                                Date expiretimeDate = dateFormat.parse(expiretime);

                                if (expiretimeDate != null) {
                                    // Get the timestamp in milliseconds
                                    long expiretimeMillis = expiretimeDate.getTime();

                                    // Get the current time in milliseconds
                                    long currentTimeMillis = System.currentTimeMillis();

                                    // Compare current time with expiretime
                                    if (currentTimeMillis > expiretimeMillis) {
                                        // OTP has expired, proceed with logic
                                        Intent i = new Intent(PrivateMenu.this, SetPin.class);
                                        i.putExtra("meter", meterNumber);
                                        i.putExtra("phone", phone);
                                        i.putExtra("nida", nida);
                                        progressDialog.dismiss();
                                        startActivity(i);
                                    } else {

                                        Intent i = new Intent(PrivateMenu.this, OtpPage.class);
                                        i.putExtra("meter", meterNumber);
                                        i.putExtra("phonenumber", phone);
                                        i.putExtra("otp", otp);
                                        i.putExtra("nida", nida);
                                        i.putExtra("expiretime", expiretime);
                                        progressDialog.dismiss();
                                        startActivity(i);
                                    }
                                } else {
                                    // Handle the case where the parsing failed
                                    progressDialog.dismiss();
                                    Toast.makeText(PrivateMenu.this, "Invalid expire time format.", Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception e) {
                                // Handle parsing exception
                                progressDialog.dismiss();
                                e.printStackTrace();
                                Toast.makeText(PrivateMenu.this, "Error parsing expire time.", Toast.LENGTH_SHORT).show();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            progressDialog.dismiss();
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

    public void buyDialog() {
        dialogbuy = new Dialog(PrivateMenu.this);
        dialogbuy.setContentView(R.layout.buydialog); // Set your dialog layout
        dialogbuy.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialogbuy.setCancelable(true); // Make the dialog cancelable

        WindowManager.LayoutParams layoutParams = dialogbuy.getWindow().getAttributes();
        layoutParams.dimAmount = 0.8f; // Adjust the dim amount (0.0f is no dim, 1.0f is fully dimmed)
        dialogbuy.getWindow().setAttributes(layoutParams);
        dialogbuy.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        GridView dialogGrid = dialogbuy.findViewById(R.id.buydatagrid); // Correctly reference the GridView in the dialog
        GridAdapter ga = new GridAdapter(buydialogname, buydialogicons, this);
        dialogGrid.setAdapter(ga);

        dialogGrid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                // Check if the first item (Use Later) is clicked
                if (position == 0) {
                    initializeTariffPricesForLater(tariffindex);
                }else if(position == 1) {
                    initializeTariffPricesForDirect(tariffindex);

                }
            }
        });
    }

    private void initializeTariffPricesForLater(String tariffindex) {
       progressDialog.show();

        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("tariffindex", tariffindex);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_retrievetariffsforlater, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try{
                            index_type = response.getString("index_type");
                            indexPrice = response.getString("price");

                            // Launch a new  activity
                            Intent i = new Intent(PrivateMenu.this, UseLater.class);

                            i.putExtra("meter", meterNumber);
                            i.putExtra("meter_type", meter_type);
                            i.putExtra("tariffindex", tariffindex);
                            i.putExtra("index_type", index_type);
                            i.putExtra("indexPrice", indexPrice);
                            progressDialog.dismiss();
                            startActivity(i);  // This line should trigger the new activity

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
        Intent intent = new Intent(PrivateMenu.this, NetworkErrorActivity.class);
        intent.putExtra("ERROR_MESSAGE", errorMessage);
        progressDialog.dismiss();
        startActivity(intent);
    }

    public void initializeTariffPricesForDirect(String tariffindex){
        progressDialog.show();

        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("tariffindex", tariffindex);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, API_retrievetariffsforlater, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressDialog.dismiss();
                        
                    try{
                        index_type = response.getString("index_type");
                        indexPrice = response.getString("price");

                        // Launch a new  activity
                        Intent i = new Intent(PrivateMenu.this, EnterDirect.class);

                        i.putExtra("meter", meterNumber);
                        i.putExtra("tariffindex", tariffindex);
                        i.putExtra("index_type", index_type);
                        i.putExtra("indexPrice", indexPrice);
                        i.putExtra("meter_type", meter_type);

                        startActivity(i);

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Error parsing JSON response", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        progressDialog.dismiss();
                        String errorMessage = (error.getMessage() != null) ? error.getMessage() : "Unknown network error";
                        showNetworkError(errorMessage);
                    }
                }
        );

        queue.add(request);

    }
}

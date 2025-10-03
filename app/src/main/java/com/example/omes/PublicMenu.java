package com.example.omes;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.GridView;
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

import org.json.JSONException;
import org.json.JSONObject;

public class PublicMenu extends AppCompatActivity {
    String meterNumber;
    String meterName;

    String tariffindex;
    String index_type;
    String indexPrice;

    GridView grid;

    int icons[] = {
            R.drawable.baseline_lightbulb_outline_24 ,
            R.drawable.baseline_credit_score_24,
            R.drawable.baseline_credit_card_24,
            R.drawable.baseline_download_24,
    };

    String name[] = {"Buy Credits", "Enter Credits", "View Credits","Tokens"};

    int buydialogicons[] = {
            R.drawable.baseline_lightbulb_24,
            R.drawable.baseline_light_mode_24
    };

    String buydialogname[] = {"Use Later", "Enter Direct"};
    Dialog dialogbuy;

    private ProgressDialog progressDialog;

    String API_URL1="https://umeme.alhusnaintradersltd.com/tariffPrices.php";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.publicmenu);

        // Initialize ProgressDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);

        getMeterNumber();
        gridMenu();
        buyDialog();
    }

    public void getMeterNumber() {
        Intent i = getIntent();
        meterNumber = i.getStringExtra("meter");
        meterName = i.getStringExtra("fullname");
        tariffindex = i.getStringExtra("tariffindex");

        TextView t = findViewById(R.id.meternumber);
        TextView t2 = findViewById(R.id.metername);

        t.setText(meterNumber);
        t2.setText(meterName);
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
                }
//                else if (position == 1) {
//                    Intent i = new Intent(PublicMenu.this, EnterCredits.class);
//                    i.putExtra("meter", meterNumber);
//                    startActivity(i);
//                }else if (position == 2) {
//                    //fetch data from the database
//                    retrieveMeterPrivateCredits();
//
//                } else if (position == 3) {  // For positions 3, 4, 5
//                    Intent intenttoken = new Intent(PublicMenu.this, TokenPage.class);
//                }
               else {
                    Toast.makeText(PublicMenu.this, "Clicked: " + name[position], Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

    public void buyDialog() {
        dialogbuy = new Dialog(PublicMenu.this);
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
                    Toast.makeText(PublicMenu.this, "Use Later Clicked" , Toast.LENGTH_SHORT).show();
                    //initializeTariffPricesForDirect(tariffindex);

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
                Request.Method.POST, API_URL1, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressDialog.dismiss();

                        try{
                            index_type = response.getString("index_type");
                            indexPrice = response.getString("price");

                            // Launch a new  activity
                            Intent i = new Intent(PublicMenu.this, UseLater.class);

                            i.putExtra("meter", meterNumber);
                            i.putExtra("tariffindex", tariffindex);
                            i.putExtra("index_type", index_type);
                            i.putExtra("indexPrice", indexPrice);

                            startActivity(i);  // This line should trigger the new activity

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
                        Toast.makeText(getApplicationContext(), "Failed to retrieve data: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
        );

        queue.add(request);
    }

//    public void initializeTariffPricesForDirect(String tariffindex){
//        progressDialog.show();
//
//        RequestQueue queue = Volley.newRequestQueue(this);
//
//        JSONObject jsonBody = new JSONObject();
//        try {
//            jsonBody.put("tariffindex", tariffindex);
//        } catch (JSONException e) {
//            e.printStackTrace();
//        }
//
//        JsonObjectRequest request = new JsonObjectRequest(
//                Request.Method.POST, API_URL1, jsonBody,
//                new Response.Listener<JSONObject>() {
//                    @Override
//                    public void onResponse(JSONObject response) {
//                        progressDialog.dismiss();
//
//                        try{
//                            index_type = response.getString("index_type");
//                            indexPrice = response.getString("price");
//
//                            // Launch a new  activity
//                            Intent i = new Intent(PublicMenu.this, EnterDirect.class);
//
//                            i.putExtra("meter", meterNumber);
//                            i.putExtra("tariffindex", tariffindex);
//                            i.putExtra("index_type", index_type);
//                            i.putExtra("indexPrice", indexPrice);
//
//                            startActivity(i);
//
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                            Toast.makeText(getApplicationContext(), "Error parsing JSON response", Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        progressDialog.dismiss();
//                        Toast.makeText(getApplicationContext(), "Failed to retrieve data: " + error.getMessage(), Toast.LENGTH_LONG).show();
//                    }
//                }
//        );
//
//        queue.add(request);
//
//    }

}

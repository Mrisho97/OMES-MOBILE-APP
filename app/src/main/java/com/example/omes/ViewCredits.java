package com.example.omes;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.text.DecimalFormat;

public class ViewCredits extends AppCompatActivity {

    private boolean isExpanded = false; // Track the expanded state

    String index_type;
    String indexPrice;
    String totalunits;
//    String voltage;
//    String current;
//    String power;
    String totalcreditspurchased;
    String totalcreditsconsumed;

    TextView textView2, textView3, textView4, textView5, textView6;
    TextView textView7, textView8, textView9, textView10, textView11;
    TextView textView12, textView13, textView14;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.viewcredits);

        // Initialize TextViews here
        textView2 = findViewById(R.id.textTotalUnits);
//        textView3 = findViewById(R.id.textView3);
//        textView4 = findViewById(R.id.textView4);
//        textView5 = findViewById(R.id.textView5);
//        textView6 = findViewById(R.id.textView6);
//        textView7 = findViewById(R.id.textView7);
//        textView8 = findViewById(R.id.textView8);
        textView9 = findViewById(R.id.titleTotalCreditsPurchased);
        textView10 = findViewById(R.id.textTotalCreditsPurchased);
        textView11 = findViewById(R.id.titleTotalCreditsConsumed);
        textView12 = findViewById(R.id.textTotalCreditsConsumed);
        textView13 = findViewById(R.id.titleTarrifs);
        textView14 = findViewById(R.id.textTarrifs);

        privatetoolbar();

        getdata();

        // Define Button reference
        Button buttonMore = findViewById(R.id.button);
        // Set an onClickListener for the "More" button
        buttonMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Toggle the visibility of the additional TextViews
                if (isExpanded) {
//                    textView3.setVisibility(View.GONE);
//                    textView4.setVisibility(View.GONE);
//                    textView5.setVisibility(View.GONE);
//                    textView6.setVisibility(View.GONE);
//                    textView7.setVisibility(View.GONE);
//                    textView8.setVisibility(View.GONE);
                    textView9.setVisibility(View.GONE);
                    textView10.setVisibility(View.GONE);
                    textView11.setVisibility(View.GONE);
                    textView12.setVisibility(View.GONE);
                    textView13.setVisibility(View.GONE);
                    textView14.setVisibility(View.GONE);
                    buttonMore.setText("More"); // Change button text to "More"
                } else {
//                    textView3.setVisibility(View.VISIBLE);
//                    textView4.setVisibility(View.VISIBLE);
//                    textView5.setVisibility(View.VISIBLE);
//                    textView6.setVisibility(View.VISIBLE);
//                    textView7.setVisibility(View.VISIBLE);
//                    textView8.setVisibility(View.VISIBLE);
                    textView9.setVisibility(View.VISIBLE);
                    textView10.setVisibility(View.VISIBLE);
                    textView11.setVisibility(View.VISIBLE);
                    textView12.setVisibility(View.VISIBLE);
                    textView13.setVisibility(View.VISIBLE);
                    textView14.setVisibility(View.VISIBLE);
                    buttonMore.setText("Less"); // Change button text to "Less"
                }
                // Toggle the state
                isExpanded = !isExpanded;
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


    private void getdata() {
        Intent i = getIntent();

        index_type = i.getStringExtra("index_type");
        indexPrice = i.getStringExtra("indexPrice");
        totalunits = i.getStringExtra("totalunits");
//        voltage = i.getStringExtra("voltage");
//        current = i.getStringExtra("current");
//        power = i.getStringExtra("power");
        totalcreditspurchased = i.getStringExtra("totalcreditspurchased");
        totalcreditsconsumed = i.getStringExtra("totalcreditsconsumed");


        DecimalFormat df = new DecimalFormat("#.###");

        // Parse the strings to doubles first
        double totalUnitsValue = Double.parseDouble(totalunits);
        double totalPurchasedValue = Double.parseDouble(totalcreditspurchased);
        double totalConsumedValue = Double.parseDouble(totalcreditsconsumed);

        // Format the numbers
        String totalUnitsFormatted = df.format(totalUnitsValue);
        String totalPurchasedFormatted = df.format(totalPurchasedValue);
        String totalConsumedFormatted = df.format(totalConsumedValue);

        // Set the text to the views
        textView2.setText(totalUnitsFormatted + " KWH");
        textView10.setText(totalPurchasedFormatted + " KWH");
        textView12.setText(totalConsumedFormatted + " KWH");
        textView14.setText(index_type + "  " + indexPrice + " TZS");
    }

    public void privatetoolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Set the title for the Toolbar
        toolbar.setTitle("Credits");

        // Enable the home button to allow navigation back
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Show the back button
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }
    public void back(View view) {
        // Close the current activity or navigate back
        finish(); // This will close the current activity
    }
}

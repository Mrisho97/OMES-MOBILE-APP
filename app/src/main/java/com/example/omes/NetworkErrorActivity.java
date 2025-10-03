package com.example.omes;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.omes.MainActivity;
import com.example.omes.R;

public class NetworkErrorActivity extends AppCompatActivity {

    private Button refreshButton;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.networkerroractivity);  // Make sure this matches your layout file name

        // Get the error message from the intent
        TextView wifiMessage = findViewById(R.id.wifiMessage);
        String errorMessage = getIntent().getStringExtra("ERROR_MESSAGE");

        if (errorMessage != null && !errorMessage.isEmpty()) {
            wifiMessage.setText(errorMessage);
        }

        // Set up refresh button
//        refreshButton = findViewById(R.id.refreshButton);
//        refreshButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                retryNetworkRequest();
//            }
//        });
    }
        @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish(); // Finish the current activity (optional if you want to close the current activity)
    }
}

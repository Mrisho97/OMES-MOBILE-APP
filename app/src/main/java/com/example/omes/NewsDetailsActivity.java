package com.example.omes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class NewsDetailsActivity extends AppCompatActivity {

    TextView heading, description, author, position, dateCreated, dateEdited;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_news_details);

        heading = findViewById(R.id.news_detail_heading);
        description = findViewById(R.id.news_detail_description);
        author = findViewById(R.id.news_detail_author);
        position = findViewById(R.id.news_detail_position);
        dateCreated = findViewById(R.id.news_detail_date_created);
        dateEdited = findViewById(R.id.news_detail_date_edited);

        // Get intent extras
        Intent intent = getIntent();

        setTextOrHide(heading, intent.getStringExtra("heading"));
        setTextOrHide(description, intent.getStringExtra("description"));
        setTextOrHide(author, intent.getStringExtra("author"));
        setTextOrHide(position, intent.getStringExtra("positionOfAuthor"));
        setTextOrHide(dateCreated, intent.getStringExtra("dateCreated"));
        setTextOrHide(dateEdited, intent.getStringExtra("dateEdited"));
    }

    private void setTextOrHide(TextView view, String value) {
        if (value == null || value.trim().isEmpty()) {
            view.setVisibility(View.GONE);
        } else {
            view.setText(value);
        }
    }
}

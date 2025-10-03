package com.example.omes;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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

public class NewsPage extends AppCompatActivity implements NewsAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private List<NewsModel> newsList;
    private NewsAdapter adapter;
    private TextView no_news_text;
    private ProgressDialog progressDialog;

    private static final String API_retrieveNews = "http://192.168.215.238:8080/news";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.newspage);

        newstoolbar();

        recyclerView = findViewById(R.id.newsrecycle);
        recyclerView.setLayoutManager(new LinearLayoutManager(this)); // ✅ LayoutManager added

        no_news_text = findViewById(R.id.no_news_text);
        newsList = new ArrayList<>();

        adapter = new NewsAdapter(this, newsList, this);
        recyclerView.setAdapter(adapter);
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);

        retrieveNews();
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


    public void back(View view) {
        finish();
    }

    private void retrieveNews() {
        progressDialog.show();

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                API_retrieveNews,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressDialog.dismiss();
                        try {
                            JSONArray dataArray = response.getJSONArray("data");

                            if (dataArray.length() > 0) {
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject object = dataArray.getJSONObject(i);

                                    newsList.add(new NewsModel(
                                            object.getString("id"),
                                            object.optString("photo", null),
                                            object.getString("heading"),
                                            object.getString("description"),
                                            object.getString("author"),
                                            object.getString("positionOfAuthor"),
                                            object.getString("date_created"),
                                            object.optString("date_edited", null)
                                    ));
                                }

                                no_news_text.setVisibility(View.GONE);
                                adapter.notifyDataSetChanged(); // ✅ Corrected update call
                            } else {
                                no_news_text.setVisibility(View.VISIBLE);
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), "Error parsing data", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        progressDialog.dismiss();
                        Toast.makeText(getApplicationContext(), "Failed to load data: " + error.toString(), Toast.LENGTH_LONG).show();
                    }
                }
        );

        queue.add(request);
    }

    private void newstoolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setTitle("News");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    @Override
    public void onItemClick(NewsModel model) {
        Intent intent = new Intent(this, NewsDetailsActivity.class);
        intent.putExtra("photo", model.getPhoto());
        intent.putExtra("id", model.getId());
        intent.putExtra("heading", model.getHeading());
        intent.putExtra("description", model.getDescription());
        intent.putExtra("author", model.getAuthor());
        intent.putExtra("positionOfAuthor", model.getPositionOfAuthor());
        intent.putExtra("dateCreated", model.getDateCreated());
        intent.putExtra("dateEdited", model.getDateEdited());
        startActivity(intent);
    }
}

package com.example.assetmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AssetDetailActivity extends AppCompatActivity {

    TextView tvName, tvType, tvDescription;
    TextView tvDateCreated, tvDateModified, tvDateConsulted;
    Button btnEdit;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_asset_detail);

        tvName = findViewById(R.id.tvName);
        tvType = findViewById(R.id.tvType);
        tvDescription = findViewById(R.id.tvDescription);
        tvDateCreated = findViewById(R.id.tvDateCreated);
        tvDateModified = findViewById(R.id.tvDateModified);
        tvDateConsulted = findViewById(R.id.tvDateConsulted);
        btnEdit = findViewById(R.id.btnEdit);
        db = new DatabaseHelper(this);

        int assetId = getIntent().getIntExtra("assetId", -1);
        boolean isAdmin = getIntent().getBooleanExtra("isAdmin", false);

        // Show edit button only for admin
        if (isAdmin) {
            btnEdit.setVisibility(View.VISIBLE);
        }

        if (assetId != -1) {
            Asset asset = db.getAssetById(assetId);
            if (asset != null) {
                tvName.setText("Name: " + asset.getName());
                tvType.setText("Type: " + asset.getType());
                tvDescription.setText("Description: " + asset.getDescription());
                tvDateCreated.setText("Created: " + asset.getDateCreated());
                tvDateModified.setText("Modified: " + asset.getDateModified());
                tvDateConsulted.setText("Last consulted: " + asset.getDateConsulted());
            }
        }

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditActivity.class);
            intent.putExtra("assetId", assetId);
            intent.putExtra("isAdmin", true);
            startActivity(intent);
        });
    }
}
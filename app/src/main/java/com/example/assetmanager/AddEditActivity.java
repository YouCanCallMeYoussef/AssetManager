package com.example.assetmanager;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class AddEditActivity extends AppCompatActivity {

    EditText etName, etDescription;
    Spinner spinnerType;
    Button btnSave, btnDelete;
    TextView tvTitle;
    DatabaseHelper db;

    String[] types = {"mobilier", "immobilier"};
    int assetId = -1;
    boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        etName = findViewById(R.id.etName);
        etDescription = findViewById(R.id.etDescription);
        spinnerType = findViewById(R.id.spinnerType);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        tvTitle = findViewById(R.id.tvTitle);
        db = new DatabaseHelper(this);

        // Setup spinner
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, types);
        spinnerType.setAdapter(typeAdapter);

        // Check if we're editing an existing asset
        assetId = getIntent().getIntExtra("assetId", -1);
        if (assetId != -1) {
            isEditMode = true;
            tvTitle.setText("Edit Asset");
            btnDelete.setVisibility(View.VISIBLE);
            loadAsset();
        }

        btnSave.setOnClickListener(v -> saveAsset());
        btnDelete.setOnClickListener(v -> deleteAsset());
    }

    private void loadAsset() {
        Asset asset = db.getAssetById(assetId);
        if (asset != null) {
            etName.setText(asset.getName());
            etDescription.setText(asset.getDescription());
            int pos = asset.getType().equals("mobilier") ? 0 : 1;
            spinnerType.setSelection(pos);
        }
    }

    private void saveAsset() {
        String name = etName.getText().toString().trim();
        String type = spinnerType.getSelectedItem().toString();
        String description = etDescription.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        Asset asset = new Asset();
        asset.setName(name);
        asset.setType(type);
        asset.setDescription(description);

        if (isEditMode) {
            asset.setId(assetId);
            db.updateAsset(asset);
            Toast.makeText(this, "Asset updated", Toast.LENGTH_SHORT).show();
        } else {
            db.addAsset(asset);
            Toast.makeText(this, "Asset added", Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    private void deleteAsset() {
        db.deleteAsset(assetId);
        Toast.makeText(this, "Asset deleted", Toast.LENGTH_SHORT).show();
        finish();
    }
}
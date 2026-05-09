package com.example.assetmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    ListView listViewAssets;
    Button btnAddAsset;
    DatabaseHelper db;
    boolean isAdmin;
    List<Asset> assetList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        listViewAssets = findViewById(R.id.listViewAssets);
        btnAddAsset = findViewById(R.id.btnAddAsset);
        db = new DatabaseHelper(this);

        isAdmin = getIntent().getBooleanExtra("isAdmin", false);

        // Show Add button only for admin
        if (isAdmin) {
            btnAddAsset.setVisibility(View.VISIBLE);
        }

        btnAddAsset.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditActivity.class);
            intent.putExtra("isAdmin", true);
            startActivity(intent);
        });

        // Click on asset to view details
        listViewAssets.setOnItemClickListener((parent, view, position, id) -> {
            Asset selected = assetList.get(position);
            Intent intent = new Intent(this, AssetDetailActivity.class);
            intent.putExtra("assetId", selected.getId());
            intent.putExtra("isAdmin", isAdmin);
            startActivity(intent);
        });

        loadAssets();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAssets(); // Refresh list when coming back
    }

    private void loadAssets() {
        assetList = db.getAllAssets();
        List<String> names = new ArrayList<>();
        for (Asset a : assetList) {
            names.add(a.getName() + " — " + a.getType());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, names);
        listViewAssets.setAdapter(adapter);
    }
}
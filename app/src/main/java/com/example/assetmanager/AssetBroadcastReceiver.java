package com.example.assetmanager;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class AssetBroadcastReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (action == null) return;

        switch (action) {

            // 1. Phone finished booting
            case Intent.ACTION_BOOT_COMPLETED:
                handleBoot(context);
                break;

            // 2. System date changed
            case Intent.ACTION_DATE_CHANGED:
            case Intent.ACTION_TIME_CHANGED:
                handleDateChange(context);
                break;

            // 3. Another app requesting an asset
            case "com.example.assetmanager.GET_ASSET":
                handleAssetRequest(context, intent);
                break;
        }
    }

    // Show most recent dates from DB after boot
    private void handleBoot(Context context) {
        DatabaseHelper db = new DatabaseHelper(context);

        String created = db.getMostRecentDate("date_created");
        String modified = db.getMostRecentDate("date_modified");
        String consulted = db.getMostRecentDate("date_consulted");
        String deleted = db.getMostRecentDate("date_deleted");

        String message = "Last DB activity:" +
                "\nCreated: " + (created != null ? created : "N/A") +
                "\nModified: " + (modified != null ? modified : "N/A") +
                "\nConsulted: " + (consulted != null ? consulted : "N/A") +
                "\nDeleted: " + (deleted != null ? deleted : "N/A");

        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }

    // Warn if system date is set to before most recent DB date
    private void handleDateChange(Context context) {
        DatabaseHelper db = new DatabaseHelper(context);

        // Get the most recent date across all operations
        String[] columns = {"date_created", "date_modified", "date_consulted", "date_deleted"};
        String mostRecent = null;

        for (String col : columns) {
            String date = db.getMostRecentDate(col);
            if (date != null) {
                if (mostRecent == null || date.compareTo(mostRecent) > 0) {
                    mostRecent = date;
                }
            }
        }

        if (mostRecent != null) {
            // Get current system date as string
            String currentDate = new java.text.SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    java.util.Locale.getDefault()
            ).format(new java.util.Date());

            if (currentDate.compareTo(mostRecent) < 0) {
                Toast.makeText(context,
                        "⚠️ Warning: System date is before the most recent DB record (" + mostRecent + ")",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    // Respond to external app requesting an asset by ID or name
    private void handleAssetRequest(Context context, Intent intent) {
        DatabaseHelper db = new DatabaseHelper(context);
        Asset asset = null;

        // Try by ID first
        int id = intent.getIntExtra("assetId", -1);
        if (id != -1) {
            asset = db.getAssetById(id);
        }

        // Try by name if no ID
        if (asset == null) {
            String name = intent.getStringExtra("assetName");
            if (name != null) {
                asset = db.getAssetByName(name);
            }
        }

        if (asset != null) {
            Toast.makeText(context,
                    "Asset found: " + asset.getName() +
                            "\nType: " + asset.getType() +
                            "\nDescription: " + asset.getDescription(),
                    Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(context, "Asset not found", Toast.LENGTH_SHORT).show();
        }
    }
}
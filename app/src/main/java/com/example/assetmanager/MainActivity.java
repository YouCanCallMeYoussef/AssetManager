package com.example.assetmanager;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText etUsername, etPassword;
    Button btnLogin, btnGuest;

    // Hardcoded admin credentials for simplicity
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "1234";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGuest = findViewById(R.id.btnGuest);

        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (user.equals(ADMIN_USER) && pass.equals(ADMIN_PASS)) {
                goToHome(true); // isAdmin = true
            } else {
                Toast.makeText(this, "Wrong credentials", Toast.LENGTH_SHORT).show();
            }
        });

        btnGuest.setOnClickListener(v -> goToHome(false)); // isAdmin = false
    }

    private void goToHome(boolean isAdmin) {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra("isAdmin", isAdmin);
        startActivity(intent);
    }
}
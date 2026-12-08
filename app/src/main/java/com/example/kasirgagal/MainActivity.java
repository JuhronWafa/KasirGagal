package com.example.kasirgagal;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

public class MainActivity extends AppCompatActivity {

    TextView txtGreeting, txtDateTime;
    Button btnAddTransaction, btnTransactionList, btnProduct, btnSettings, btnLogout;

    private FirebaseAuth mAuth;
    private Handler handler = new Handler();
    private Runnable timeUpdater;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inisialisasi View
        txtGreeting = findViewById(R.id.txtGreeting);
        txtDateTime = findViewById(R.id.txtDateTime);
        btnAddTransaction = findViewById(R.id.btnAddTransaction);
        btnTransactionList = findViewById(R.id.btnTransactionList);
        btnProduct = findViewById(R.id.btnProduct);
        btnSettings = findViewById(R.id.btnSettings);
        btnLogout = findViewById(R.id.btnLogout);

        // Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // ✅ Ambil username dari SharedPreferences dan update dari Firebase
        if (mAuth.getCurrentUser() != null) {
            loadUsername();
        } else {
            txtGreeting.setText("Hi, Guest");
        }

        // Mulai jam realtime
        startRealTimeClock();

        // Navigasi
        btnAddTransaction.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, OrderActivity.class)));
        btnTransactionList.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, HistoryTransactionActivity.class)));
        btnProduct.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ProductActivity.class)));
        btnSettings.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SettingsActivity.class)));

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadUsername() {
        // Ambil dulu dari SharedPreferences supaya cepat tampil
        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
        String localUsername = prefs.getString("USERNAME", "User");
        txtGreeting.setText("Hi, " + localUsername);

        // Update dari Firebase Realtime Database
        String uid = mAuth.getCurrentUser().getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists() && snapshot.child("username").getValue() != null) {
                    String username = snapshot.child("username").getValue(String.class);
                    txtGreeting.setText("Hi, " + username);

                    // Simpan juga ke SharedPreferences untuk akses cepat di masa depan
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("USERNAME", username);
                    editor.apply();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Abaikan error, tetap pakai username dari lokal
            }
        });
    }

    private void startRealTimeClock() {
        timeUpdater = new Runnable() {
            @Override
            public void run() {
                txtDateTime.setText(getCurrentDateTime());
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(timeUpdater);
    }

    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMM dd, yyyy | HH:mm:ss", Locale.ENGLISH);
        return sdf.format(new Date());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(timeUpdater);
    }
}

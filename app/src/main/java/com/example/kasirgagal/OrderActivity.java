package com.example.kasirgagal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;

public class OrderActivity extends AppCompatActivity {

    private int countKebab = 0;
    private int countBurger = 0;
    private int countKentang = 0;
    private int countHotdog = 0;

    private TextView tvCountKebab, tvCountBurger, tvCountKentang, tvCountHotdog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        // Kebab
        tvCountKebab = findViewById(R.id.tvCountKebab);
        Button btnPlusKebab = findViewById(R.id.btnPlusKebab);
        Button btnMinusKebab = findViewById(R.id.btnMinusKebab);

        btnPlusKebab.setOnClickListener(v -> {
            countKebab++;
            tvCountKebab.setText(String.valueOf(countKebab));
        });

        btnMinusKebab.setOnClickListener(v -> {
            if (countKebab > 0) countKebab--;
            tvCountKebab.setText(String.valueOf(countKebab));
        });

        // Burger
        tvCountBurger = findViewById(R.id.tvCountBurger);
        Button btnPlusBurger = findViewById(R.id.btnPlusBurger);
        Button btnMinusBurger = findViewById(R.id.btnMinusBurger);

        btnPlusBurger.setOnClickListener(v -> {
            countBurger++;
            tvCountBurger.setText(String.valueOf(countBurger));
        });

        btnMinusBurger.setOnClickListener(v -> {
            if (countBurger > 0) countBurger--;
            tvCountBurger.setText(String.valueOf(countBurger));
        });

        // Kentang
        tvCountKentang = findViewById(R.id.tvCountKentang);
        Button btnPlusKentang = findViewById(R.id.btnPlusKentang);
        Button btnMinusKentang = findViewById(R.id.btnMinusKentang);

        btnPlusKentang.setOnClickListener(v -> {
            countKentang++;
            tvCountKentang.setText(String.valueOf(countKentang));
        });

        btnMinusKentang.setOnClickListener(v -> {
            if (countKentang > 0) countKentang--;
            tvCountKentang.setText(String.valueOf(countKentang));
        });

        // Hotdog
        tvCountHotdog = findViewById(R.id.tvCountHotdog);
        Button btnPlusHotdog = findViewById(R.id.btnPlusHotdog);
        Button btnMinusHotdog = findViewById(R.id.btnMinusHotdog);

        btnPlusHotdog.setOnClickListener(v -> {
            countHotdog++;
            tvCountHotdog.setText(String.valueOf(countHotdog));
        });

        btnMinusHotdog.setOnClickListener(v -> {
            if (countHotdog > 0) countHotdog--;
            tvCountHotdog.setText(String.valueOf(countHotdog));
        });

        // Tombol Checkout
        Button checkoutButton = findViewById(R.id.checkoutButton);
        checkoutButton.setOnClickListener(v -> {
            Intent intent = new Intent(OrderActivity.this, TransactionActivity.class);

            HashMap<String, Integer> selectedItems = new HashMap<>();
            selectedItems.put("Kebab", countKebab);
            selectedItems.put("Burger", countBurger);
            selectedItems.put("Fries", countKentang);
            selectedItems.put("Hotdog", countHotdog);

            intent.putExtra("selectedItems", selectedItems);
            startActivity(intent);
        });
    }
}

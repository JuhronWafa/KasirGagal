package com.example.kasirgagal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ProofTransactionActivity extends AppCompatActivity {

    private TextView tvTrxCode, tvCustomerValue, tvDateValue;
    private TextView tvItemNo, tvItemName, tvQuantity, tvItemTotal;
    private TextView tvDiscountValue, tvTaxValue, tvTotalValue, tvAmountPaid, tvChangeValue;

    private DatabaseReference transactionRef;
    private DecimalFormat df = (DecimalFormat) DecimalFormat.getInstance(new Locale("in", "ID"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_proof_transaction);

        // Initialize UI components
        tvTrxCode = findViewById(R.id.tvTrxCode);
        tvCustomerValue = findViewById(R.id.tvCustomerValue);
        tvDateValue = findViewById(R.id.tvDateValue);
        tvItemNo = findViewById(R.id.tvItemNo);
        tvItemName = findViewById(R.id.tvItemName);
        tvQuantity = findViewById(R.id.tvQuantity);
        tvItemTotal = findViewById(R.id.tvItemTotal);
        tvDiscountValue = findViewById(R.id.tvDiscountValue);
        tvTaxValue = findViewById(R.id.tvTaxValue);
        tvTotalValue = findViewById(R.id.tvTotalValue);
        tvAmountPaid = findViewById(R.id.tvAmountPaid);
        tvChangeValue = findViewById(R.id.tvChangeValue);

        // Get intent extras
        Intent intent = getIntent();
        String trxCode = intent.getStringExtra("code");
        String customerName = intent.getStringExtra("customer");
        String timestamp = intent.getStringExtra("timestamp");
        int amountPaid = intent.getIntExtra("amount_paid", 0);

        // Validate data
        if (trxCode == null || customerName == null || timestamp == null) {
            Toast.makeText(this, "Data transaksi tidak lengkap", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set UI initial values
        tvTrxCode.setText(trxCode);
        tvCustomerValue.setText(customerName);
        tvDateValue.setText(timestamp);
        tvAmountPaid.setText("Rp " + df.format(amountPaid));

        // Firebase reference
        transactionRef = FirebaseDatabase.getInstance().getReference("transactions").child(trxCode);

        transactionRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(ProofTransactionActivity.this, "Transaksi tidak ditemukan", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                Map<String, Long> items = (Map<String, Long>) snapshot.child("items").getValue();
                if (items == null) items = new HashMap<>();

                Map<String, Integer> itemPrices = new HashMap<String, Integer>() {{
                    put("Kebab", 15000);
                    put("Burger", 18000);
                    put("Fries", 10000);
                    put("Hotdog", 16000);
                }};

                int subtotal = 0;
                int counter = 1;

                StringBuilder itemNumbers = new StringBuilder();
                StringBuilder itemNames = new StringBuilder();
                StringBuilder quantities = new StringBuilder();
                StringBuilder itemTotals = new StringBuilder();

                String[] itemOrder = {"Kebab", "Burger", "Fries", "Hotdog"};

                for (String item : itemOrder) {
                    int qty = items.containsKey(item) ? items.get(item).intValue() : 0;
                    if (qty > 0 && itemPrices.containsKey(item)) {
                        int price = itemPrices.get(item);
                        int total = qty * price;
                        subtotal += total;

                        itemNumbers.append(counter++).append(".\n");
                        itemNames.append(item).append("\n");
                        quantities.append(qty).append("x\n");
                        itemTotals.append("Rp").append(df.format(total)).append("\n");
                    }
                }

                double discount = subtotal * 0.05;
                double tax = subtotal * 0.11;
                double totalPayment = subtotal - discount + tax;
                double change = amountPaid - totalPayment;

                // Set result to views
                tvItemNo.setText(itemNumbers.toString().trim());
                tvItemName.setText(itemNames.toString().trim());
                tvQuantity.setText(quantities.toString().trim());
                tvItemTotal.setText(itemTotals.toString().trim());

                tvDiscountValue.setText("-Rp " + df.format(discount));
                tvTaxValue.setText("+Rp " + df.format(tax));
                tvTotalValue.setText("Rp " + df.format(totalPayment));
                tvChangeValue.setText("Rp " + df.format(change));
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(ProofTransactionActivity.this, "Gagal mengambil data", Toast.LENGTH_SHORT).show();
            }
        });

        Button btnBackToMain = findViewById(R.id.btnBackToMain);
        btnBackToMain.setOnClickListener(v -> {
            Intent backIntent = new Intent(ProofTransactionActivity.this, MainActivity.class);
            backIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(backIntent);
            finish();
        });
    }
}

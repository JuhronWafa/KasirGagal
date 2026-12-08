package com.example.kasirgagal;

import android.content.Intent;
import android.os.Bundle;
import android.text.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.*;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

public class TransactionActivity extends AppCompatActivity {

    private DatabaseReference databaseReference;
    private int transactionNumber = 1;

    private TextView tvTrxCode, tvItemName, tvQuantity, tvUnitPrice, tvItemTotal, tvItemNo;
    private TextView tvSubtotalValue, tvDiscountValue, tvTaxValue, tvTotalValue;
    private TextInputEditText editTextCustomerName, editTextAmount;
    private Button btnConfirm;

    private final Map<String, Integer> itemPrices = new HashMap<String, Integer>() {{
        put("Kebab", 15000);
        put("Burger", 18000);
        put("Fries", 10000);
        put("Hotdog", 16000);
    }};

    private Map<String, Integer> selectedItems;
    private final DecimalFormat idrFormat = (DecimalFormat) DecimalFormat.getInstance(new Locale("in", "ID"));
    private double totalPaymentAmount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction);

        databaseReference = FirebaseDatabase.getInstance().getReference("transactions");

        tvTrxCode = findViewById(R.id.tvTrxCode);
        tvItemName = findViewById(R.id.tvItemName);
        tvQuantity = findViewById(R.id.tvQuantity);
        tvUnitPrice = findViewById(R.id.tvUnitPrice);
        tvItemTotal = findViewById(R.id.tvItemTotal);
        tvItemNo = findViewById(R.id.tvItemNo);
        tvSubtotalValue = findViewById(R.id.tvSubtotalValue);
        tvDiscountValue = findViewById(R.id.tvDiscountValue);
        tvTaxValue = findViewById(R.id.tvTaxValue);
        tvTotalValue = findViewById(R.id.tvTotalValue);
        editTextCustomerName = findViewById(R.id.editTextCustomerName);
        editTextAmount = findViewById(R.id.editTextAmount);
        btnConfirm = findViewById(R.id.btnConfirm);

        Serializable received = getIntent().getSerializableExtra("selectedItems");
        if (received instanceof Map) {
            selectedItems = (Map<String, Integer>) received;
        } else {
            selectedItems = new HashMap<>();
        }

        if (selectedItems == null || selectedItems.isEmpty()) {
            Toast.makeText(this, "No items selected", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupAmountFormatter();
        setupCustomerNameCapitalization();
        fetchTransactionCountAndDisplay();
        populateTransactionItemDetails();

        btnConfirm.setOnClickListener(v -> saveTransactionAndNavigate());
    }

    private void setupCustomerNameCapitalization() {
        editTextCustomerName.setFilters(new InputFilter[]{
                (source, start, end, dest, dstart, dend) -> {
                    StringBuilder builder = new StringBuilder();
                    boolean capitalizeNext = dstart == 0 || dest.toString().charAt(dstart - 1) == ' ';
                    for (int i = start; i < end; i++) {
                        char c = source.charAt(i);
                        if (capitalizeNext && Character.isLetter(c)) {
                            builder.append(Character.toUpperCase(c));
                            capitalizeNext = false;
                        } else {
                            builder.append(c);
                            capitalizeNext = c == ' ';
                        }
                    }
                    return builder.toString();
                }
        });
    }

    private void setupAmountFormatter() {
        editTextAmount.addTextChangedListener(new TextWatcher() {
            private String current = "";

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (!s.toString().equals(current)) {
                    editTextAmount.removeTextChangedListener(this);
                    String cleanString = s.toString().replaceAll("[Rp,.\\s]", "");
                    if (cleanString.isEmpty()) cleanString = "0";

                    try {
                        long parsed = Long.parseLong(cleanString);
                        String formatted = "Rp" + idrFormat.format(parsed);
                        current = formatted;
                        editTextAmount.setText(formatted);
                        editTextAmount.setSelection(formatted.length());
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }

                    editTextAmount.addTextChangedListener(this);
                }
            }
        });
    }

    private void fetchTransactionCountAndDisplay() {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                transactionNumber = (int) snapshot.getChildrenCount() + 1;
                String trxCode = String.format("TRX%02d", transactionNumber);
                tvTrxCode.setText(trxCode);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TransactionActivity.this, "Failed to get transaction count", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateTransactionItemDetails() {
        int subtotal = 0;
        int itemCounter = 1;

        StringBuilder itemNumbers = new StringBuilder();
        StringBuilder itemNames = new StringBuilder();
        StringBuilder qtyString = new StringBuilder();
        StringBuilder priceString = new StringBuilder();
        StringBuilder totalPerItem = new StringBuilder();

        String[] itemOrder = {"Kebab", "Burger", "Fries", "Hotdog"};

        for (String item : itemOrder) {
            int qty = selectedItems.getOrDefault(item, 0);
            if (qty > 0 && itemPrices.containsKey(item)) {
                int price = itemPrices.get(item);
                int total = qty * price;
                subtotal += total;

                itemNumbers.append(itemCounter++).append(".\n");
                itemNames.append(item).append("\n");
                qtyString.append(qty).append("x\n");
                priceString.append("Rp").append(idrFormat.format(price)).append("\n");
                totalPerItem.append("Rp").append(idrFormat.format(total)).append("\n");
            }
        }

        double discount = subtotal * 0.05;
        double tax = subtotal * 0.11;
        totalPaymentAmount = subtotal - discount + tax;

        tvItemNo.setText(itemNumbers.toString().trim());
        tvItemName.setText(itemNames.toString().trim());
        tvQuantity.setText(qtyString.toString().trim());
        tvUnitPrice.setText(priceString.toString().trim());
        tvItemTotal.setText(totalPerItem.toString().trim());

        tvSubtotalValue.setText("Rp" + idrFormat.format(subtotal));
        tvDiscountValue.setText("- Rp" + idrFormat.format(discount));
        tvTaxValue.setText("+ Rp" + idrFormat.format(tax));
        tvTotalValue.setText("Rp" + idrFormat.format(totalPaymentAmount));
    }

    private void saveTransactionAndNavigate() {
        String customerName = editTextCustomerName.getText().toString().trim();
        String amountStr = editTextAmount.getText().toString().replaceAll("[^\\d]", "");

        if (customerName.isEmpty() || amountStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int amountPaid = Integer.parseInt(amountStr);
        if (amountPaid < totalPaymentAmount) {
            Toast.makeText(this, "Amount paid must be equal to or greater than total payment!", Toast.LENGTH_SHORT).show();
            return;
        }

        String trxCode = String.format("TRX%02d", transactionNumber);
        String formattedTime = new SimpleDateFormat("EEEE, MMMM dd, yyyy | HH:mm:ss", Locale.ENGLISH)
                .format(new Date());

        Map<String, Object> transactionData = new HashMap<>();
        transactionData.put("code", trxCode);
        transactionData.put("customer", customerName);
        transactionData.put("items", selectedItems);
        transactionData.put("amount_paid", amountPaid);
        transactionData.put("timestamp", System.currentTimeMillis());
        transactionData.put("formatted_time", formattedTime);

        // ✅ Tambahkan total_payment agar bisa digunakan oleh MainActivity
        transactionData.put("total_payment", totalPaymentAmount);

        databaseReference.child(trxCode).setValue(transactionData)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(TransactionActivity.this, "Transaction saved", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(TransactionActivity.this, ProofTransactionActivity.class);
                    intent.putExtra("code", trxCode);
                    intent.putExtra("customer", customerName);
                    intent.putExtra("amount_paid", amountPaid);
                    intent.putExtra("timestamp", formattedTime);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(TransactionActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}

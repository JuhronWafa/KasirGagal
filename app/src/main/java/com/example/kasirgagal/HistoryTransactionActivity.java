package com.example.kasirgagal;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.DecimalFormat;
import java.util.Locale;

public class HistoryTransactionActivity extends AppCompatActivity {

    private LinearLayout transactionContainer;
    private final DecimalFormat idrFormat = (DecimalFormat) DecimalFormat.getInstance(new Locale("in", "ID"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history_transaction);

        // Setup system bar insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        transactionContainer = findViewById(R.id.transactionContainer);

        loadTransactionData();
    }

    private void loadTransactionData() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("transactions");

        databaseReference.orderByChild("timestamp").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(HistoryTransactionActivity.this, "No transactions found", Toast.LENGTH_SHORT).show();
                    return;
                }

                transactionContainer.removeViews(1, transactionContainer.getChildCount() - 1);

                for (DataSnapshot trxSnapshot : snapshot.getChildren()) {
                    View cardView = LayoutInflater.from(HistoryTransactionActivity.this)
                            .inflate(R.layout.item_transaction_history, transactionContainer, false);

                    TextView tvCode = cardView.findViewById(R.id.tvCode);
                    TextView tvCustomer = cardView.findViewById(R.id.tvCustomer);
                    TextView tvTime = cardView.findViewById(R.id.tvTime);
                    TextView tvTotal = cardView.findViewById(R.id.tvTotal);

                    String code = trxSnapshot.child("code").getValue(String.class);
                    String customer = trxSnapshot.child("customer").getValue(String.class);
                    String time = trxSnapshot.child("formatted_time").getValue(String.class);
                    Double totalPayment = 0.0;

                    if (trxSnapshot.child("total_payment").getValue() instanceof Long) {
                        totalPayment = ((Long) trxSnapshot.child("total_payment").getValue()).doubleValue();
                    } else if (trxSnapshot.child("total_payment").getValue() instanceof Double) {
                        totalPayment = trxSnapshot.child("total_payment").getValue(Double.class);
                    }

                    Long timestamp = trxSnapshot.child("timestamp").getValue(Long.class);
                    Integer amountPaid = trxSnapshot.child("amount_paid").getValue(Integer.class);

                    tvCode.setText("#" + code);
                    tvCustomer.setText("Customer: " + customer);
                    tvTime.setText(time != null ? time : "-");
                    tvTotal.setText("Total: Rp " + idrFormat.format(totalPayment));

                    // ✅ OnClickListener untuk membuka ProofTransactionActivity
                    cardView.setOnClickListener(v -> {
                        Intent intent = new Intent(HistoryTransactionActivity.this, ProofTransactionActivity.class);
                        intent.putExtra("code", code);
                        intent.putExtra("customer", customer);
                        intent.putExtra("timestamp", time);
                        intent.putExtra("amount_paid", amountPaid != null ? amountPaid : 0);
                        startActivity(intent);
                    });

                    transactionContainer.addView(cardView);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(HistoryTransactionActivity.this, "Failed to load data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

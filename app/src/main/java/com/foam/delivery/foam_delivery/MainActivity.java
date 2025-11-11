package com.foam.delivery.foam_delivery;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.app.DatePickerDialog;
import java.util.Calendar;

// For java.time.* support on API <26, use ThreeTenABP or fallback to Calendar/Date
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.Period;
import java.time.format.DateTimeParseException;

public class MainActivity extends AppCompatActivity {

    private EditText inputJoinDate;
    private AppCompatButton btnCalculateAnniversary, btnCopyAnniversary, btnShareAnniversary, btnResetJobTick;
    private CardView resultCardJobTick;
    private TextView textAnniversaryResult;
    private String anniversaryResultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputJoinDate = findViewById(R.id.inputJoinDate);
        btnCalculateAnniversary = findViewById(R.id.btnCalculateAnniversary);
        btnCopyAnniversary = findViewById(R.id.btnCopyAnniversary);
        btnShareAnniversary = findViewById(R.id.btnShareAnniversary);
        btnResetJobTick = findViewById(R.id.btnResetJobTick);
        resultCardJobTick = findViewById(R.id.resultCardJobTick);
        textAnniversaryResult = findViewById(R.id.textAnniversaryResult);

        // Show the DatePickerDialog when the input field is clicked
        inputJoinDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        btnCalculateAnniversary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateAnniversary();
            }
        });

        btnCopyAnniversary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyAnniversaryResult();
            }
        });

        btnShareAnniversary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareAnniversaryResult();
            }
        });

        btnResetJobTick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetAll();
            }
        });
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(android.widget.DatePicker view, int year, int month, int dayOfMonth) {
                        // Calendar months are 0-based so add 1
                        String pickedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                        inputJoinDate.setText(pickedDate);
                    }
                }, year, month, day);

        datePickerDialog.show();
    }

    private void calculateAnniversary() {
        String joinDateStr = inputJoinDate.getText().toString().trim();

        if (TextUtils.isEmpty(joinDateStr)) {
            Toast.makeText(this, "Please enter your join date", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate joinDate = LocalDate.parse(joinDateStr, formatter);
            LocalDate today = LocalDate.now();

            if (joinDate.isAfter(today)) {
                Toast.makeText(this, "Join date cannot be in the future", Toast.LENGTH_SHORT).show();
                return;
            }

            Period period = Period.between(joinDate, today);

            anniversaryResultText = String.format(
                    "You have been in the company for %d years, %d months, and %d days.",
                    period.getYears(), period.getMonths(), period.getDays()
            );
            textAnniversaryResult.setText(anniversaryResultText);
            resultCardJobTick.setVisibility(View.VISIBLE);
            btnCopyAnniversary.setVisibility(View.VISIBLE);
            btnShareAnniversary.setVisibility(View.VISIBLE);
        } catch (DateTimeParseException e) {
            Toast.makeText(this, "Invalid date format. Use YYYY-MM-DD.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyAnniversaryResult() {
        if (!TextUtils.isEmpty(anniversaryResultText)) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Anniversary Result", anniversaryResultText);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Result copied to clipboard", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareAnniversaryResult() {
        if (!TextUtils.isEmpty(anniversaryResultText)) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, anniversaryResultText);
            startActivity(Intent.createChooser(shareIntent, "Share Work Anniversary"));
        }
    }

    private void resetAll() {
        inputJoinDate.setText("");
        resultCardJobTick.setVisibility(View.GONE);
        btnCopyAnniversary.setVisibility(View.GONE);
        btnShareAnniversary.setVisibility(View.GONE);
        anniversaryResultText = "";
    }
}
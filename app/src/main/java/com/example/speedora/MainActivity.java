package com.example.speedora;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextDistance, editTextTime;
    private Spinner spinnerUnit;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textSpeedoraResult;
    private String resultText = "";

    DecimalFormat format = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextDistance = findViewById(R.id.editTextDistance);
        editTextTime = findViewById(R.id.editTextTime);
        spinnerUnit = findViewById(R.id.spinnerUnit);
        btnCalc = findViewById(R.id.btnCalculateSpeedora);
        btnCopy = findViewById(R.id.btnCopySpeedora);
        btnShare = findViewById(R.id.btnShareSpeedora);
        btnReset = findViewById(R.id.btnResetSpeedora);
        resultCard = findViewById(R.id.resultCardSpeedora);
        textSpeedoraResult = findViewById(R.id.textSpeedoraResult);

        // Spinner set up
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new String[]{
                "km/h", "mph", "m/s"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUnit.setAdapter(adapter);

        resultCard.setVisibility(View.VISIBLE);
        textSpeedoraResult.setText("Average speed will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateSpeedora();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateSpeedora() {
        String distStr = editTextDistance.getText().toString().trim();
        String timeStr = editTextTime.getText().toString().trim();
        String unit = spinnerUnit.getSelectedItem().toString();

        if (distStr.isEmpty() || timeStr.isEmpty()) {
            Toast.makeText(this, "Enter distance and time.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double distance = Double.parseDouble(distStr);
            // time format: "hh:mm:ss" or "mm:ss" or "h" or "m"
            double hours = 0;
            double minutes = 0;
            double seconds = 0;

            String[] parts = timeStr.split(":");
            if (parts.length == 3) {
                hours = Double.parseDouble(parts[0]);
                minutes = Double.parseDouble(parts[1]);
                seconds = Double.parseDouble(parts[2]);
            } else if (parts.length == 2) {
                minutes = Double.parseDouble(parts[0]);
                seconds = Double.parseDouble(parts[1]);
            } else if (parts.length == 1) {
                minutes = Double.parseDouble(parts[0]);
            }

            double totalSeconds = hours * 3600 + minutes * 60 + seconds;
            if (distance <= 0 || totalSeconds <= 0) {
                Toast.makeText(this, "Values must be positive.", Toast.LENGTH_SHORT).show();
                return;
            }
            double speed = 0.0;
            String outputUnit = "";

            switch (unit) {
                case "km/h":
                    speed = (distance) / (totalSeconds / 3600.0);
                    outputUnit = "km/h";
                    break;
                case "mph":
                    speed = (distance) / (totalSeconds / 3600.0);
                    outputUnit = "mph";
                    break;
                case "m/s":
                    speed = (distance) / totalSeconds;
                    outputUnit = "m/s";
                    break;
            }

            resultText = "Average Speed: " + format.format(speed) + " " + outputUnit + "\n\n"
                    + "Example: 10km in 0:30:00 (km/h) = 20.00 km/h";

            textSpeedoraResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (Exception e) {
            Toast.makeText(this, "Enter valid values (e.g. time as 30:00 or 0:30:00).", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Speedora Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextDistance.setText("");
        editTextTime.setText("");
        spinnerUnit.setSelection(0);
        resultText = "";
        textSpeedoraResult.setText("Average speed will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
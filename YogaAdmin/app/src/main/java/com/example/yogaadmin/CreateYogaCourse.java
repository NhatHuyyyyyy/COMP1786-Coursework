package com.example.yogaadmin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CreateYogaCourse extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_yoga_course);

        setupSpinner(R.id.spDayOfWeek, R.array.day_of_week);
        setupSpinner(R.id.spTime, R.array.time_slot);
        setupSpinner(R.id.spType, R.array.yoga_type);
    }
    private void setupSpinner(int spinnerId, int arrayId) {
        Spinner spinner = findViewById(spinnerId);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                arrayId,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }


    public void onClickCreateYogaCourse(View v) {
        String dayOfWeek, time, type, des;
        float price;
        int capacity, duration;
        Spinner sp;

        sp = (Spinner)findViewById(R.id.spDayOfWeek);
        dayOfWeek = sp.getSelectedItem().toString();

        sp = (Spinner)findViewById(R.id.spTime);
        time = sp.getSelectedItem().toString();

        sp = (Spinner)findViewById(R.id.spType);
        type = sp.getSelectedItem().toString();

        EditText edPrice = findViewById(R.id.edPrice);
        EditText edDes = findViewById(R.id.edmDes);
        EditText edCapacity = findViewById(R.id.edCapacity);
        EditText edDuration = findViewById(R.id.edDuration);

        String priceStr = edPrice.getText().toString().trim();
        des = edDes.getText().toString().trim();
        String capacityStr = edCapacity.getText().toString().trim();
        String durationStr = edDuration.getText().toString().trim();

        if (priceStr.isEmpty() || des.isEmpty() || capacityStr.isEmpty() || durationStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        price = Float.parseFloat(priceStr);
        capacity = Integer.parseInt(capacityStr);
        duration = Integer.parseInt(durationStr);

        MainActivity.helper.createNewYogaCourse(dayOfWeek, time, price, type, capacity, duration, des);
        CloudUploader.syncCoursesToFirebase(this, MainActivity.helper);
        Toast.makeText(this, "A yoga class is just created", Toast.LENGTH_LONG).show();

        Intent intent = new Intent(CreateYogaCourse.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    public void onClickClearForm(View v) {
        EditText edPrice = findViewById(R.id.edPrice);
        EditText edDes = findViewById(R.id.edmDes);
        EditText edCapacity = findViewById(R.id.edCapacity);
        EditText edDuration = findViewById(R.id.edDuration);
        edPrice.setText("");
        edCapacity.setText("");
        edDuration.setText("");
        edDes.setText("");

        Spinner spDayOfWeek = findViewById(R.id.spDayOfWeek);
        Spinner spTime = findViewById(R.id.spTime);
        Spinner spType = findViewById(R.id.spType);
        spDayOfWeek.setSelection(0);
        spTime.setSelection(0);
        spType.setSelection(0);

        Toast.makeText(this, "Form cleared", Toast.LENGTH_SHORT).show();
    }
}
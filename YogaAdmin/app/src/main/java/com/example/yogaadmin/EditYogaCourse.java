package com.example.yogaadmin;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditYogaCourse extends AppCompatActivity {

    int courseId;
    Spinner spDayOfWeek, spTime, spType;
    EditText edPrice, edCapacity, edDuration, edDes;
    Button btnUpdate, btnDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_yoga_course);

        spDayOfWeek = findViewById(R.id.spDayOfWeekEdit);
        spTime = findViewById(R.id.spTimeEdit);
        spType = findViewById(R.id.spTypeEdit);
        edPrice = findViewById(R.id.edPriceEdit);
        edCapacity = findViewById(R.id.edCapacityEdit);
        edDuration = findViewById(R.id.edDurationEdit);
        edDes = findViewById(R.id.edDesEdit);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        setupSpinner(spDayOfWeek, R.array.day_of_week);
        setupSpinner(spTime, R.array.time_slot);
        setupSpinner(spType, R.array.yoga_type);

        Intent i = getIntent();
        courseId = i.getIntExtra("id", -1);

        Cursor cursor = MainActivity.helper.readYogaCourseById(courseId);
        if (cursor != null && cursor.moveToFirst()) {
            spDayOfWeek.setSelection(getIndex(spDayOfWeek, cursor.getString(cursor.getColumnIndexOrThrow("dayofweek"))));
            spTime.setSelection(getIndex(spTime, cursor.getString(cursor.getColumnIndexOrThrow("time"))));
            spType.setSelection(getIndex(spType, cursor.getString(cursor.getColumnIndexOrThrow("type"))));
            edPrice.setText(String.valueOf(cursor.getFloat(cursor.getColumnIndexOrThrow("price"))));
            edCapacity.setText(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow("capacity"))));
            edDuration.setText(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow("duration"))));
            edDes.setText(cursor.getString(cursor.getColumnIndexOrThrow("description")));
        }

        btnUpdate.setOnClickListener(v -> updateCourse());
        btnDelete.setOnClickListener(v -> deleteCourse());
    }

    private void setupSpinner(Spinner spinner, int arrayId) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, arrayId, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private int getIndex(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(value)) {
                return i;
            }
        }
        return 0;
    }

    private void updateCourse() {
        String dow = spDayOfWeek.getSelectedItem().toString();
        String time = spTime.getSelectedItem().toString();
        String type = spType.getSelectedItem().toString();
        String des = edDes.getText().toString().trim();
        String priceStr = edPrice.getText().toString().trim();
        String capacityStr = edCapacity.getText().toString().trim();
        String durationStr = edDuration.getText().toString().trim();

        if (priceStr.isEmpty() || capacityStr.isEmpty() || durationStr.isEmpty() || des.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        float price = Float.parseFloat(priceStr);
        int capacity = Integer.parseInt(capacityStr);
        int duration = Integer.parseInt(durationStr);

        MainActivity.helper.updateYogaCourse(courseId, dow, time, price, type, capacity, duration, des);
        CloudUploader.syncCoursesToFirebase(this, MainActivity.helper);
        Toast.makeText(this, "Course updated", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void deleteCourse() {
        MainActivity.helper.deleteYogaCourse(courseId);
        CloudUploader.syncCoursesToFirebase(this, MainActivity.helper);
        Toast.makeText(this, "Course deleted", Toast.LENGTH_SHORT).show();
        finish();
    }
}

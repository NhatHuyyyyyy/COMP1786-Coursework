package com.example.yogaadmin;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class EditClassInstance extends AppCompatActivity {

    int instanceId, courseId;
    String courseDay;
    EditText edDate, edTeacher, edComments;
    Calendar selectedDate = Calendar.getInstance();

    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_class_instance);

        edDate = findViewById(R.id.edDateEdit);
        edTeacher = findViewById(R.id.edTeacherEdit);
        edComments = findViewById(R.id.edCommentsEdit);

        dbHelper = new DatabaseHelper(getApplicationContext());

        instanceId = getIntent().getIntExtra("instanceId", -1);
        courseId = getIntent().getIntExtra("courseId", -1);

        if (instanceId == -1 || courseId == -1) {
            Toast.makeText(this, "Instance or Course ID is invalid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Take courseDay form db
        courseDay = dbHelper.getCourseDayOfWeek(courseId);
        if (courseDay != null) courseDay = courseDay.trim();

        // Load data instance from DB
        var c = dbHelper.getInstanceById(instanceId);
        if (c.moveToFirst()) {
            String dateStr = c.getString(c.getColumnIndexOrThrow("date"));
            edDate.setText(dateStr);
            edTeacher.setText(c.getString(c.getColumnIndexOrThrow("teacher")));
            edComments.setText(c.getString(c.getColumnIndexOrThrow("comments")));

            try {
                Date d = new SimpleDateFormat("dd/MM/yyyy").parse(dateStr);
                selectedDate.setTime(d);
            } catch (Exception ignored) {}
        }

        edDate.setOnClickListener(v -> showDatePicker());

        findViewById(R.id.btnUpdateInstance).setOnClickListener(v -> update());
        findViewById(R.id.btnDeleteInstance).setOnClickListener(v -> delete());
    }

    private void showDatePicker() {
        int year = selectedDate.get(Calendar.YEAR);
        int month = selectedDate.get(Calendar.MONTH);
        int day = selectedDate.get(Calendar.DAY_OF_MONTH);

        new DatePickerDialog(this, (view, y, m, d) -> {
            selectedDate.set(y, m, d);
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            edDate.setText(sdf.format(selectedDate.getTime()));
        }, year, month, day).show();
    }

    private void update() {
        String dateStr = edDate.getText().toString().trim();
        String teacher = edTeacher.getText().toString().trim();
        String comments = edComments.getText().toString().trim();

        if (dateStr.isEmpty() || teacher.isEmpty()) {
            Toast.makeText(this, "Date and Teacher are required", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        String selectedDay = days[selectedDate.get(Calendar.DAY_OF_WEEK) - 1];

        if (courseDay == null || courseDay.isEmpty()) {
            Toast.makeText(this, "Could not fetch course day", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!selectedDay.equalsIgnoreCase(courseDay)) {
            Toast.makeText(this, "Selected day is " + selectedDay + ", but course runs on " + courseDay, Toast.LENGTH_LONG).show();
            return;
        }

        dbHelper.updateClassInstance(instanceId, dateStr, teacher, comments);
        Toast.makeText(this, "Updated successfully", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void delete() {
        dbHelper.deleteClassInstance(instanceId);
        Toast.makeText(this, "Deleted successfully", Toast.LENGTH_SHORT).show();
        finish();
    }
}

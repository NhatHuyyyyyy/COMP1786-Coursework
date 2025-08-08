package com.example.yogaadmin;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.Button;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;

public class AddClassInstance extends AppCompatActivity {

    EditText edDate, edTeacher, edComments;
    Spinner spCourse;
    Button btnSave;

    ArrayList<Integer> courseIds = new ArrayList<>();
    HashMap<Integer, String> courseDayMap = new HashMap<>();

    Calendar selectedDate = Calendar.getInstance();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_class_instance);

        edDate = findViewById(R.id.edDate);
        edTeacher = findViewById(R.id.edTeacher);
        edComments = findViewById(R.id.edComments);
        spCourse = findViewById(R.id.spCourse);
        btnSave = findViewById(R.id.btnSaveInstance);

        loadCoursesIntoSpinner();

        edDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveInstance());
    }

    private void loadCoursesIntoSpinner() {
        Cursor cursor = MainActivity.helper.readAllYogaCourse();
        ArrayList<String> courseDisplay = new ArrayList<>();
        courseIds.clear();
        courseDayMap.clear();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
                String dow = cursor.getString(cursor.getColumnIndexOrThrow("dayofweek"));
                String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
                String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));

                courseIds.add(id);
                courseDayMap.put(id, dow);
                courseDisplay.add(type + " - " + dow + " at " + time);
            } while (cursor.moveToNext());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, courseDisplay);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCourse.setAdapter(adapter);
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (DatePicker view, int year, int month, int dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                    edDate.setText(sdf.format(selectedDate.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void saveInstance() {
        String dateStr = edDate.getText().toString().trim();
        String teacher = edTeacher.getText().toString().trim();
        String comments = edComments.getText().toString().trim();

        if (dateStr.isEmpty() || teacher.isEmpty()) {
            Toast.makeText(this, "Date and Teacher are required", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedIndex = spCourse.getSelectedItemPosition();
        if (selectedIndex < 0 || selectedIndex >= courseIds.size()) {
            Toast.makeText(this, "Please select a course", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedCourseId = courseIds.get(selectedIndex);
        String expectedDay = courseDayMap.get(selectedCourseId);

        Date date;
        String formattedDate;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            date = sdf.parse(dateStr);
            formattedDate = sdf.format(date);
        } catch (ParseException e) {
            Toast.makeText(this, "Invalid date format", Toast.LENGTH_SHORT).show();
            return;
        }

        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        String actualDay = days[cal.get(Calendar.DAY_OF_WEEK) - 1];

        if (!actualDay.equalsIgnoreCase(expectedDay)) {
            Toast.makeText(this, "Date must be on a " + expectedDay + "\nYou selected: " + actualDay, Toast.LENGTH_LONG).show();
            return;
        }

        // Lưu vào DB
        long result = MainActivity.helper.insertClassInstance(selectedCourseId, formattedDate, teacher, comments);
        if (result > 0) {
            Toast.makeText(this, "Class instance saved", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to save instance", Toast.LENGTH_SHORT).show();
        }
    }
}

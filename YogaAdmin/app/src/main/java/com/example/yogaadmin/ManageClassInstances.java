package com.example.yogaadmin;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ManageClassInstances extends AppCompatActivity {

    int courseId;
    ListView lv;
    Button btnAdd, btnSearch;
    TextView tvTitle;
    EditText edSearch;
    Spinner spDayFilter;
    Cursor currentCursor;
    String[] days = {"All Days", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_class_instances);

        lv = findViewById(R.id.lvInstances);
        btnAdd = findViewById(R.id.btnAddInstance);
        btnSearch = findViewById(R.id.btnSearch);
        tvTitle = findViewById(R.id.tvCourseTitle);
        edSearch = findViewById(R.id.edSearch);
        spDayFilter = findViewById(R.id.spDayFilter);

        // Setup Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, days);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDayFilter.setAdapter(adapter);

        courseId = getIntent().getIntExtra("courseId", -1);

        btnAdd.setOnClickListener(view -> {
            Intent i = new Intent(getApplicationContext(), AddClassInstance.class);
            i.putExtra("courseId", courseId);
            startActivity(i);
        });

        btnSearch.setOnClickListener(view -> applyFilters());

        lv.setOnItemClickListener((adapterView, view, position, id) -> {
            currentCursor.moveToPosition(position);
            int instanceId = currentCursor.getInt(currentCursor.getColumnIndexOrThrow("_id"));
            int actualCourseId = courseId;
            if (courseId == -1) {
                actualCourseId = currentCursor.getInt(currentCursor.getColumnIndexOrThrow("course_id"));
            }

            Intent intent = new Intent(getApplicationContext(), EditClassInstance.class);
            intent.putExtra("instanceId", instanceId);
            intent.putExtra("courseId", actualCourseId);
            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadInstances();
    }

    void loadInstances() {
        if (courseId == -1) {
            currentCursor = MainActivity.helper.getAllClassInstances();
            tvTitle.setText("All Class Instances");
        } else {
            currentCursor = MainActivity.helper.getClassInstancesForCourse(courseId);
            tvTitle.setText("Instances for Course #" + courseId);
        }

        updateListView(currentCursor);
    }

    void applyFilters() {
        String teacher = edSearch.getText().toString().trim();
        String selectedDay = spDayFilter.getSelectedItem().toString();

        if (selectedDay.equals("All Days")) selectedDay = null;
        if (teacher.isEmpty()) teacher = null;

        currentCursor = MainActivity.helper.searchClassInstances(teacher, selectedDay);
        updateListView(currentCursor);

        String title = "Search Results";
        if (teacher != null) title += " for '" + teacher + "'";
        if (selectedDay != null) title += " on " + selectedDay;
        tvTitle.setText(title);
    }

    void updateListView(Cursor cursor) {
        SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                this,
                R.layout.class_instance_item,
                cursor,
                new String[]{"date", "teacher", "comments"},
                new int[]{R.id.tvInstanceDate, R.id.tvTeacher, R.id.tvComments},
                0
        );
        lv.setAdapter(adapter);
    }
}

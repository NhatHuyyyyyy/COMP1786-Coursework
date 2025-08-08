package com.example.yogaadmin;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cursoradapter.widget.ResourceCursorAdapter;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    public static DatabaseHelper helper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        helper = new DatabaseHelper(getApplicationContext());
    }

    public void onCreateYogaCourse(View v) {
        Intent i = new Intent(getApplicationContext(), CreateYogaCourse.class);
        startActivity(i);
    }

    public void onClickViewSchedule(View v) {
        Intent i = new Intent(getApplicationContext(), ManageClassInstances.class);
        i.putExtra("courseId", -1);
        startActivity(i);
    }

    public void onUploadCourses(View v) {
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "No internet connection!", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor c = helper.readAllYogaCourse();
        if (c == null || c.getCount() == 0) {
            Toast.makeText(this, "No local courses to upload", Toast.LENGTH_SHORT).show();
            if (c != null) c.close();
            return;
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://yoga-app-3bc12-default-rtdb.asia-southeast1.firebasedatabase.app/"
        );
        DatabaseReference ref = database.getReference("yoga_courses");

        int count = 0;

        if (c.moveToFirst()) {
            do {
                int id = c.getInt(c.getColumnIndexOrThrow("_id"));
                HashMap<String, Object> course = new HashMap<>();
                course.put("dayofweek", c.getString(c.getColumnIndexOrThrow("dayofweek")));
                course.put("time", c.getString(c.getColumnIndexOrThrow("time")));
                course.put("price", (float) c.getDouble(c.getColumnIndexOrThrow("price")));
                course.put("type", c.getString(c.getColumnIndexOrThrow("type")));
                course.put("capacity", c.getInt(c.getColumnIndexOrThrow("capacity")));
                course.put("duration", c.getInt(c.getColumnIndexOrThrow("duration")));
                course.put("description", c.getString(c.getColumnIndexOrThrow("description")));

                ref.child(String.valueOf(id)).setValue(course).addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Toast.makeText(MainActivity.this,
                                "Failed to upload course id " + id + ": " + task.getException(),
                                Toast.LENGTH_SHORT).show();
                    }
                });

                count++;
            } while (c.moveToNext());
        }
        c.close();
        Toast.makeText(this, count + " course(s) sync started. Upload may take a few seconds.", Toast.LENGTH_SHORT).show();
    }


    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo active = cm.getActiveNetworkInfo();
        return active != null && active.isConnected();
    }

    @Override
    protected void onStart() {
        super.onStart();

        Cursor r = helper.readAllYogaCourse();
        YogaCourseCursorAdapter adapter = new YogaCourseCursorAdapter(this, R.layout.yoga_course_item, r, 0);

        ListView lv = findViewById(R.id.lvCourse);
        lv.setAdapter(adapter);

        lv.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(MainActivity.this, EditYogaCourse.class);
            intent.putExtra("id", (int) id);
            startActivity(intent);
        });
    }
}

class YogaCourseCursorAdapter extends ResourceCursorAdapter {
    public YogaCourseCursorAdapter(Context context, int layout, Cursor cursor, int flags) {
        super(context, layout, cursor, flags);
    }

    @SuppressLint("Range")
    @Override
    public void bindView(View view, Context context, Cursor cursor) {
        TextView dow = view.findViewById(R.id.tvDayOfWeek);
        TextView type = view.findViewById(R.id.tvType);
        TextView time = view.findViewById(R.id.tvTime);
        TextView cap = view.findViewById(R.id.tvCapacity);
        TextView dur = view.findViewById(R.id.tvDuration);
        TextView des = view.findViewById(R.id.tvDescription);
        TextView price = view.findViewById(R.id.tvPrice);

        dow.setText(cursor.getString(cursor.getColumnIndex("dayofweek")));
        type.setText(cursor.getString(cursor.getColumnIndex("type")));
        time.setText(cursor.getString(cursor.getColumnIndex("time")));
        des.setText(cursor.getString(cursor.getColumnIndex("description")));
        cap.setText(cursor.getInt(cursor.getColumnIndex("capacity")) + " people");
        dur.setText(cursor.getInt(cursor.getColumnIndex("duration")) + " mins");
        price.setText(cursor.getFloat(cursor.getColumnIndex("price")) + " $");
    }
}

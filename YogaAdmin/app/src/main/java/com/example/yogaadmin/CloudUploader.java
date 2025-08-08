package com.example.yogaadmin;

import android.content.Context;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class CloudUploader {

    public static void syncCoursesToFirebase(Context context, DatabaseHelper helper) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo == null || !netInfo.isConnected()) {
            Toast.makeText(context, "No internet connection", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor c = helper.readAllYogaCourse();
        if (c == null || c.getCount() == 0) {
            Toast.makeText(context, "No local courses to upload", Toast.LENGTH_SHORT).show();
            if (c != null) c.close();
            return;
        }

        FirebaseDatabase db = FirebaseDatabase.getInstance(
                "https://yoga-app-3bc12-default-rtdb.asia-southeast1.firebasedatabase.app/"
        );
        DatabaseReference ref = db.getReference("yoga_courses");
        int count = 0;
        while (c.moveToNext()) {
            int id = c.getInt(c.getColumnIndexOrThrow("_id"));
            HashMap<String, Object> course = new HashMap<>();
            course.put("dayofweek", c.getString(c.getColumnIndexOrThrow("dayofweek")));
            course.put("time", c.getString(c.getColumnIndexOrThrow("time")));

            double priceDouble = c.getDouble(c.getColumnIndexOrThrow("price"));
            course.put("price", (float) priceDouble);

            course.put("type", c.getString(c.getColumnIndexOrThrow("type")));
            course.put("capacity", c.getInt(c.getColumnIndexOrThrow("capacity")));
            course.put("duration", c.getInt(c.getColumnIndexOrThrow("duration")));
            course.put("description", c.getString(c.getColumnIndexOrThrow("description")));

            ref.child(String.valueOf(id)).setValue(course).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                } else {
                    Toast.makeText(context,
                            "Failed to upload course id " + id + ": " + task.getException(),
                            Toast.LENGTH_SHORT).show();
                }
            });
            count++;
        }
        c.close();
        Toast.makeText(context, count + " course(s) sync started", Toast.LENGTH_SHORT).show();
    }
}


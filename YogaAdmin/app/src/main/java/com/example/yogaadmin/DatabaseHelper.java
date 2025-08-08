package com.example.yogaadmin;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private SQLiteDatabase database;

    public DatabaseHelper(Context context) {
        super(context, "YogaDB", null, 1);
        database = getWritableDatabase();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            String CREATE_TABLE_YOGACOURSE = "create table YogaCourse(_id integer primary key autoincrement," +
                    "dayofweek text, time text, price float, type text, capacity integer, duration integer, description text)";
            db.execSQL(CREATE_TABLE_YOGACOURSE);

            String CREATE_TABLE_CLASS_INSTANCE = "CREATE TABLE ClassInstance (_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "course_id INTEGER, date TEXT, teacher TEXT, comments TEXT, " +
                    "FOREIGN KEY(course_id) REFERENCES YogaCourse(_id))";
            db.execSQL(CREATE_TABLE_CLASS_INSTANCE);
        }
        catch (Exception e) {
            Log.e("DatabaseHelper", "Error creating database", e);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + "YogaCourse");
        db.execSQL("DROP TABLE IF EXISTS " + "ClassInstance");
        Log.w(this.getClass().getName(),"YogaCourse" + " upgrade to version "
                + newVersion + " - old data lost");
        onCreate(db);
    }

    public long createNewYogaCourse(String dow, String time, float p, String type,int capacity, int duration, String des) {
        ContentValues rowValues = new ContentValues();
        rowValues.put("dayofweek", dow);
        rowValues.put("time", time);
        rowValues.put("price", p);
        rowValues.put("type", type);
        rowValues.put("capacity", capacity);
        rowValues.put("duration", duration);
        rowValues.put("description", des);
        return database.insertOrThrow("YogaCourse", null, rowValues);
    }

    public Cursor readAllYogaCourse() {
        Cursor results = database.query("YogaCourse",
                new String[] { "_id", "dayofweek", "time", "price", "type","capacity", "duration", "description"},
                null, null, null, null, null
        );
        results.moveToFirst();
        return results;
    }
    public Cursor readYogaCourseById(int id) {
        return database.rawQuery("SELECT * FROM YogaCourse WHERE _id = ?", new String[]{String.valueOf(id)});
    }

    public int updateYogaCourse(int id, String dow, String time, float price, String type, int cap, int dur, String des) {
        ContentValues values = new ContentValues();
        values.put("dayofweek", dow);
        values.put("time", time);
        values.put("price", price);
        values.put("type", type);
        values.put("capacity", cap);
        values.put("duration", dur);
        values.put("description", des);
        return database.update("YogaCourse", values, "_id=?", new String[]{String.valueOf(id)});
    }

    public int deleteYogaCourse(int id) {
        return database.delete("YogaCourse", "_id=?", new String[]{String.valueOf(id)});
    }

    // Class Instance
    public String getCourseDayOfWeek(int courseId) {
        Cursor c = database.query("YogaCourse",
                new String[]{"dayofweek"},
                "_id = ?",
                new String[]{String.valueOf(courseId)},
                null, null, null);
        if (c.moveToFirst()) {
            return c.getString(0);
        }
        return "";
    }
    // Insert instance
    public long insertClassInstance(int courseId, String date, String teacher, String comments) {
        ContentValues row = new ContentValues();
        row.put("course_id", courseId);
        row.put("date", date);
        row.put("teacher", teacher);
        row.put("comments", comments);
        return database.insert("ClassInstance", null, row);
    }

    public Cursor getAllClassInstances() {
        return database.query("ClassInstance",
                new String[]{"_id", "date", "teacher", "comments", "course_id"},
                null, null, null, null, "date ASC");
    }
    public Cursor getClassInstancesForCourse(int courseId) {
        return database.query("ClassInstance",
                new String[]{"_id", "date", "teacher", "comments"},
                "course_id=?",
                new String[]{String.valueOf(courseId)},
                null, null, "date ASC");
    }
    public Cursor getInstanceById(int id) {
        return database.query("ClassInstance", null, "_id = ?", new String[]{String.valueOf(id)}, null, null, null);
    }

    public int updateClassInstance(int id, String date, String teacher, String comments) {
        ContentValues row = new ContentValues();
        row.put("date", date);
        row.put("teacher", teacher);
        row.put("comments", comments);
        return database.update("ClassInstance", row, "_id = ?", new String[]{String.valueOf(id)});
    }

    public int deleteClassInstance(int id) {
        return database.delete("ClassInstance", "_id = ?", new String[]{String.valueOf(id)});
    }
    public Cursor searchClassInstances(String teacherName, String dayOfWeek) {
        String query = "SELECT ClassInstance._id, date, teacher, comments, course_id " +
                "FROM ClassInstance JOIN YogaCourse ON ClassInstance.course_id = YogaCourse._id WHERE 1=1";

        ArrayList<String> args = new ArrayList<>();

        if (teacherName != null) {
            query += " AND teacher LIKE ?";
            args.add(teacherName + "%");
        }

        if (dayOfWeek != null) {
            query += " AND dayofweek = ?";
            args.add(dayOfWeek);
        }

        return database.rawQuery(query, args.toArray(new String[0]));
    }
}

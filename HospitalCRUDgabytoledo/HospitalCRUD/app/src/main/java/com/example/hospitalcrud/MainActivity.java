package com.example.hospitalcrud;

import android.os.Bundle;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {


    public class HospitalDBHelper extends SQLiteOpenHelper {

        private static final String DATABASE_NAME = "hospital.db";
        private static final int DATABASE_VERSION = 1;

        public HospitalDBHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            // Tabla de usuarios
            db.execSQL("CREATE TABLE usuarios (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE," +
                    "password TEXT," +
                    "tipo TEXT CHECK(tipo IN ('doctor', 'paciente'))" +
                    ");");

            // Tabla de pacientes
            db.execSQL("CREATE TABLE pacientes (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "nombre TEXT," +
                    "apellido TEXT," +
                    "dni TEXT UNIQUE," +
                    "fecha_admision TEXT," +
                    "historial TEXT," +
                    "condiciones TEXT," +
                    "id_usuario_relacionado INTEGER," +
                    "FOREIGN KEY(id_usuario_relacionado) REFERENCES usuarios(id)" +
                    ");");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS pacientes");
            db.execSQL("DROP TABLE IF EXISTS usuarios");
            onCreate(db);
        }
    }
}
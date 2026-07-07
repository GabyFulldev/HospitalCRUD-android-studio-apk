package com.example.hospitalcrud;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class HospitalDBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "hospital.db";
    private static final int DATABASE_VERSION = 3;

    public HospitalDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {


        db.execSQL(
                "CREATE TABLE usuarios (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "username TEXT UNIQUE NOT NULL, " +
                        "password TEXT NOT NULL, " +
                        "tipo TEXT NOT NULL CHECK(tipo IN ('doctor', 'paciente'))" +
                        ");"
        );

        // Tabla de pacientes
        db.execSQL(
                "CREATE TABLE pacientes (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nombre TEXT NOT NULL, " +
                        "apellido TEXT NOT NULL, " +
                        "dni TEXT NOT NULL, " +
                        "fecha_admision TEXT, " +
                        "foto_uri TEXT, " +
                        "id_doctor_cabecera INTEGER, " +
                        "id_usuario_relacionado INTEGER UNIQUE, " + // 👈 Nueva columna para vincular con usuarios
                        "FOREIGN KEY (id_doctor_cabecera) REFERENCES usuarios(id), " +
                        "FOREIGN KEY (id_usuario_relacionado) REFERENCES usuarios(id)" +
                        ");"
        );


        db.execSQL(
                "CREATE TABLE historial_eventos (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "id_paciente INTEGER NOT NULL, " +
                        "fecha_evento TEXT NOT NULL, " +
                        "descripcion TEXT, " +
                        "tratamiento TEXT, " +
                        "FOREIGN KEY (id_paciente) REFERENCES pacientes(id)" +
                        ");"
        );


        db.execSQL(
                "CREATE TABLE turnos (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "id_paciente INTEGER NOT NULL, " +
                        "id_doctor INTEGER NOT NULL, " +
                        "fecha_turno TEXT NOT NULL, " +
                        "hora_turno TEXT NOT NULL, " +
                        "observacion TEXT, " +
                        "FOREIGN KEY (id_paciente) REFERENCES pacientes(id), " +
                        "FOREIGN KEY (id_doctor) REFERENCES usuarios(id)" +
                        ");"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Eliminar todas las tablas y volver a crearlas
        db.execSQL("DROP TABLE IF EXISTS turnos");
        db.execSQL("DROP TABLE IF EXISTS historial_eventos");
        db.execSQL("DROP TABLE IF EXISTS pacientes");
        db.execSQL("DROP TABLE IF EXISTS usuarios");
        onCreate(db);
    }
}

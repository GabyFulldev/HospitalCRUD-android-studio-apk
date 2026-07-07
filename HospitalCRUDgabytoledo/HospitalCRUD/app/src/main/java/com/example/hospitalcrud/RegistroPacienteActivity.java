package com.example.hospitalcrud;
import android.database.Cursor;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class RegistroPacienteActivity extends AppCompatActivity {

    EditText etNombre, etApellido, etDni, etFechaAdmision;
    Button btnRegistrar;
    HospitalDBHelper dbHelper;
    int idDoctor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_paciente);

        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etDni = findViewById(R.id.etDni);
        etFechaAdmision = findViewById(R.id.etFechaAdmision);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        dbHelper = new HospitalDBHelper(this);
        idDoctor = getIntent().getIntExtra("idDoctor", -1);

        btnRegistrar.setOnClickListener(v -> registrarPaciente());
    }

    private void registrarPaciente() {
        String nombre = etNombre.getText().toString().trim();
        String apellido = etApellido.getText().toString().trim();
        String dni = etDni.getText().toString().trim();
        String fecha = etFechaAdmision.getText().toString().trim();

        if (nombre.isEmpty() || apellido.isEmpty() || dni.isEmpty() || fecha.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // Verificar que no exista ya un paciente con ese DNI
        Cursor cursor = db.rawQuery("SELECT id FROM pacientes WHERE dni = ?", new String[]{dni});
        if (cursor.moveToFirst()) {
            Toast.makeText(this, "Ya existe una ficha para ese DNI", Toast.LENGTH_SHORT).show();
            cursor.close();
            db.close();
            return;
        }
        cursor.close();


        ContentValues valores = new ContentValues();
        valores.put("nombre", nombre);
        valores.put("apellido", apellido);
        valores.put("dni", dni);
        valores.put("fecha_admision", fecha);
        valores.put("id_doctor_cabecera", idDoctor);

        long idPaciente = db.insert("pacientes", null, valores);
        db.close();

        if (idPaciente != -1) {
            Toast.makeText(this, "Ficha creada con éxito", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al registrar la ficha", Toast.LENGTH_SHORT).show();
        }
    }
}

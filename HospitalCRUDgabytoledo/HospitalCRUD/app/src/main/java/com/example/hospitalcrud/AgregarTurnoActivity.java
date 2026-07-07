package com.example.hospitalcrud;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class AgregarTurnoActivity extends AppCompatActivity {

    EditText etFecha, etHora, etObservacion;
    Button btnGuardarTurno;
    HospitalDBHelper dbHelper;
    int idPaciente, idDoctor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_turno);

        etFecha = findViewById(R.id.etFechaTurno);
        etHora = findViewById(R.id.etHoraTurno);
        etObservacion = findViewById(R.id.etObservacionTurno);
        btnGuardarTurno = findViewById(R.id.btnGuardarTurno);

        dbHelper = new HospitalDBHelper(this);
        idPaciente = getIntent().getIntExtra("idPaciente", -1);
        idDoctor = getIntent().getIntExtra("idDoctor", -1);

        btnGuardarTurno.setOnClickListener(v -> guardarTurno());
    }

    private void guardarTurno() {
        String fecha = etFecha.getText().toString().trim();
        String hora = etHora.getText().toString().trim();
        String observacion = etObservacion.getText().toString().trim();

        if (fecha.isEmpty() || hora.isEmpty()) {
            Toast.makeText(this, "Por favor completá fecha y hora", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("id_paciente", idPaciente);
        valores.put("id_doctor", idDoctor);
        valores.put("fecha_turno", fecha);
        valores.put("hora_turno", hora);
        valores.put("observacion", observacion);

        long resultado = db.insert("turnos", null, valores);
        db.close();

        if (resultado != -1) {
            Toast.makeText(this, "Turno guardado", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }
}


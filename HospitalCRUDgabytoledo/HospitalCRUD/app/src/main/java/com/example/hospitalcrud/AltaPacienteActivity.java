package com.example.hospitalcrud;


import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class AltaPacienteActivity extends AppCompatActivity {

    EditText etNombre, etApellido, etDni, etFecha, etHistorial, etCondiciones;
    Button btnGuardar;

    int idDoctor;
    HospitalDBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alta_paciente);

        idDoctor = getIntent().getIntExtra("idDoctor", -1);

        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etDni = findViewById(R.id.etDni);
        etFecha = findViewById(R.id.etFecha);
        etHistorial = findViewById(R.id.etHistorial);
        etCondiciones = findViewById(R.id.etCondiciones);
        btnGuardar = findViewById(R.id.btnGuardar);

        dbHelper = new HospitalDBHelper(this);

        btnGuardar.setOnClickListener(v -> {
            guardarPaciente();
        });
    }

    private void guardarPaciente() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre", etNombre.getText().toString());
        values.put("apellido", etApellido.getText().toString());
        values.put("dni", etDni.getText().toString());
        values.put("fecha_admision", etFecha.getText().toString());
        values.put("historial", etHistorial.getText().toString());
        values.put("condiciones", etCondiciones.getText().toString());
        values.put("id_usuario_relacionado", idDoctor);

        long id = db.insert("pacientes", null, values);
        if (id > 0) {
            Toast.makeText(this, "Paciente registrado", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al registrar", Toast.LENGTH_SHORT).show();
        }

        db.close();
    }
}

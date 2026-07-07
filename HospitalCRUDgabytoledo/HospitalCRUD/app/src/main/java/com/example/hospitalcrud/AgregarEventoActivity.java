package com.example.hospitalcrud;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class AgregarEventoActivity extends AppCompatActivity {

    EditText etFechaEvento, etDescripcion, etTratamiento;
    Button btnGuardarEvento;
    HospitalDBHelper dbHelper;
    int idPaciente;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_evento);

        etFechaEvento = findViewById(R.id.etFechaEvento);
        etDescripcion = findViewById(R.id.etDescripcionEvento);
        etTratamiento = findViewById(R.id.etTratamientoEvento);
        btnGuardarEvento = findViewById(R.id.btnGuardarEvento);

        dbHelper = new HospitalDBHelper(this);
        idPaciente = getIntent().getIntExtra("idPaciente", -1);

        btnGuardarEvento.setOnClickListener(v -> guardarEvento());
    }

    private void guardarEvento() {
        String fecha = etFechaEvento.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String tratamiento = etTratamiento.getText().toString().trim();

        if (fecha.isEmpty()) {
            Toast.makeText(this, "Ingresá la fecha del evento", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("id_paciente", idPaciente);
        valores.put("fecha_evento", fecha);
        valores.put("descripcion", descripcion);
        valores.put("tratamiento", tratamiento);

        long resultado = db.insert("historial_eventos", null, valores);
        db.close();

        if (resultado != -1) {
            Toast.makeText(this, "Evento guardado", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al guardar evento", Toast.LENGTH_SHORT).show();
        }
    }
}

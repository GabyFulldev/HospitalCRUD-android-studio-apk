package com.example.hospitalcrud;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class EditarEventoActivity extends AppCompatActivity {

    EditText etFecha, etDescripcion, etTratamiento;
    Button btnGuardar;
    HospitalDBHelper dbHelper;
    int eventoId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_evento);

        etFecha = findViewById(R.id.etFecha);
        etDescripcion = findViewById(R.id.etDescripcion);
        etTratamiento = findViewById(R.id.etTratamiento);
        btnGuardar = findViewById(R.id.btnGuardarCambios);

        dbHelper = new HospitalDBHelper(this);


        eventoId = getIntent().getIntExtra("idEvento", -1);
        String fecha = getIntent().getStringExtra("fecha");
        String descripcion = getIntent().getStringExtra("descripcion");
        String tratamiento = getIntent().getStringExtra("tratamiento");

        etFecha.setText(fecha);
        etDescripcion.setText(descripcion);
        etTratamiento.setText(tratamiento);

        btnGuardar.setOnClickListener(v -> guardarCambios());
    }

    private void guardarCambios() {
        String nuevaFecha = etFecha.getText().toString();
        String nuevaDescripcion = etDescripcion.getText().toString();
        String nuevoTratamiento = etTratamiento.getText().toString();

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("fecha_evento", nuevaFecha);
        valores.put("descripcion", nuevaDescripcion);
        valores.put("tratamiento", nuevoTratamiento);

        int filas = db.update("historial_eventos", valores, "id = ?", new String[]{String.valueOf(eventoId)});
        db.close();

        if (filas > 0) {
            Toast.makeText(this, "Evento actualizado", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
        }
    }
}

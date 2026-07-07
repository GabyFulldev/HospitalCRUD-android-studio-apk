package com.example.hospitalcrud;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class EditarPacienteActivity extends AppCompatActivity {

    EditText etNombre, etApellido, etDni;
    Button btnGuardarCambios, btnEliminarPaciente;
    HospitalDBHelper dbHelper;
    int idPaciente;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_paciente);


        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etDni = findViewById(R.id.etDni);
        btnGuardarCambios = findViewById(R.id.btnGuardarCambios);
        btnEliminarPaciente = findViewById(R.id.btnEliminarPaciente); // ¡ESTO FALTABA!

        dbHelper = new HospitalDBHelper(this);
        idPaciente = getIntent().getIntExtra("idPaciente", -1);

        if (idPaciente == -1) {
            Toast.makeText(this, "Error: paciente no encontrado", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cargarDatosPaciente();

        btnGuardarCambios.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString();
            String apellido = etApellido.getText().toString();
            String dni = etDni.getText().toString();

            if (nombre.isEmpty() || apellido.isEmpty() || dni.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.execSQL("UPDATE pacientes SET nombre = ?, apellido = ?, dni = ? WHERE id = ?",
                    new Object[]{nombre, apellido, dni, idPaciente});
            db.close();

            Toast.makeText(this, "Datos actualizados", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnEliminarPaciente.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Eliminar paciente")
                    .setMessage("¿Estás seguro de eliminar este paciente? Esta acción no se puede deshacer.")
                    .setPositiveButton("Sí", (dialog, which) -> {
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        db.delete("historial_eventos", "id_paciente = ?", new String[]{String.valueOf(idPaciente)});
                        db.delete("turnos", "id_paciente = ?", new String[]{String.valueOf(idPaciente)});
                        db.delete("pacientes", "id = ?", new String[]{String.valueOf(idPaciente)});
                        db.close();
                        Toast.makeText(this, "Paciente eliminado", Toast.LENGTH_SHORT).show();

                        // Volver al menú del doctor
                        Intent intent = new Intent(this, DoctorMenuActivity.class);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    private void cargarDatosPaciente() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT nombre, apellido, dni FROM pacientes WHERE id = ?",
                new String[]{String.valueOf(idPaciente)});

        if (c.moveToFirst()) {
            etNombre.setText(c.getString(0));
            etApellido.setText(c.getString(1));
            etDni.setText(c.getString(2));
        }

        c.close();
        db.close();
    }
}

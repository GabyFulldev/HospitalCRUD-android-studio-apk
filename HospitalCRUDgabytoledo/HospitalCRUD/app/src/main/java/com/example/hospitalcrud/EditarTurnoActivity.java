package com.example.hospitalcrud;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class EditarTurnoActivity extends AppCompatActivity {

    EditText etFechaTurno, etHoraTurno;
    Button btnGuardarTurno;
    HospitalDBHelper dbHelper;
    int idTurno;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_turno);

        etFechaTurno = findViewById(R.id.etFechaTurno);
        etHoraTurno = findViewById(R.id.etHoraTurno);
        btnGuardarTurno = findViewById(R.id.btnGuardarTurno);
        dbHelper = new HospitalDBHelper(this);

        idTurno = getIntent().getIntExtra("idTurno", -1);
        if (idTurno == -1) {
            Toast.makeText(this, "Turno inválido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cargarTurno();

        btnGuardarTurno.setOnClickListener(v -> guardarCambios());
    }

    private void cargarTurno() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT fecha_turno, hora_turno FROM turnos WHERE id = ?", new String[]{String.valueOf(idTurno)});

        if (c.moveToFirst()) {
            etFechaTurno.setText(c.getString(0));
            etHoraTurno.setText(c.getString(1));
        }

        c.close();
        db.close();
    }

    private void guardarCambios() {
        String nuevaFecha = etFechaTurno.getText().toString().trim();
        String nuevaHora = etHoraTurno.getText().toString().trim();

        if (nuevaFecha.isEmpty() || nuevaHora.isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("UPDATE turnos SET fecha_turno = ?, hora_turno = ? WHERE id = ?",
                new Object[]{nuevaFecha, nuevaHora, idTurno});
        db.close();

        Toast.makeText(this, "Turno actualizado", Toast.LENGTH_SHORT).show();
        finish();
    }
}

package com.example.hospitalcrud;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class DoctorMenuActivity extends AppCompatActivity {

    Button btnAlta, btnListado, btnCerrarSesion;
    ListView listViewTurnos;
    TextView tvTurnosTitulo, tvBienvenida;
    HospitalDBHelper dbHelper;
    ArrayAdapter<String> turnosAdapter;
    int idDoctor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_menu);


        btnAlta = findViewById(R.id.btnAlta);
        btnListado = findViewById(R.id.btnListado);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        listViewTurnos = findViewById(R.id.listViewTurnos);
        tvTurnosTitulo = findViewById(R.id.tvTurnosTitulo);
        tvBienvenida = findViewById(R.id.tvBienvenida);

        dbHelper = new HospitalDBHelper(this);
        idDoctor = getIntent().getIntExtra("idUsuario", -1);

        mostrarNombreDoctor(idDoctor);
        cargarTurnos(idDoctor);

        btnAlta.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegistroPacienteActivity.class);
            intent.putExtra("idDoctor", idDoctor);
            startActivity(intent);
        });

        btnListado.setOnClickListener(v -> {
            Intent intent = new Intent(this, ListaPacientesActivity.class);
            intent.putExtra("idDoctor", idDoctor);
            startActivity(intent);
        });

        btnCerrarSesion.setOnClickListener(v -> {
            finishAffinity();
            startActivity(new Intent(this, LoginActivity.class));
        });
    }

    private void mostrarNombreDoctor(int idDoctor) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT username FROM usuarios WHERE id = ?", new String[]{String.valueOf(idDoctor)});
        if (cursor.moveToFirst()) {
            String nombre = cursor.getString(0);
            tvBienvenida.setText("Bienvenido, Dr. " + nombre);
        }
        cursor.close();
        db.close();
    }

    private void cargarTurnos(int idDoctor) {
        ArrayList<String> turnos = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT turnos.fecha_turno, turnos.hora_turno, pacientes.nombre, pacientes.apellido " +
                        "FROM turnos " +
                        "INNER JOIN pacientes ON turnos.id_paciente = pacientes.id " +
                        "WHERE turnos.id_doctor = ? " +
                        "ORDER BY turnos.fecha_turno, turnos.hora_turno",
                new String[]{String.valueOf(idDoctor)}
        );

        while (cursor.moveToNext()) {
            String fecha = cursor.getString(0);
            String hora = cursor.getString(1);
            String nombre = cursor.getString(2);
            String apellido = cursor.getString(3);
            turnos.add("📅 " + fecha + " " + hora + " - " + nombre + " " + apellido);
        }

        cursor.close();
        db.close();

        turnosAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, turnos);
        listViewTurnos.setAdapter(turnosAdapter);
    }
}

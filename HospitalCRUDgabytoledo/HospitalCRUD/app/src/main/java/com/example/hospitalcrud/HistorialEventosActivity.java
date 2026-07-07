package com.example.hospitalcrud;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class HistorialEventosActivity extends AppCompatActivity {

    ListView listViewEventos;
    Button btnAgregarEvento, btnVolver;
    HospitalDBHelper dbHelper;
    ArrayAdapter<String> adapter;
    ArrayList<EventoClinico> listaEventos = new ArrayList<>();
    int idPaciente;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial_eventos);

        listViewEventos = findViewById(R.id.listViewEventos);
        btnAgregarEvento = findViewById(R.id.btnAgregarEvento);
        btnVolver = findViewById(R.id.btnVolverEventos);

        dbHelper = new HospitalDBHelper(this);
        idPaciente = getIntent().getIntExtra("idPaciente", -1);

        cargarEventos();

        btnAgregarEvento.setOnClickListener(v -> {
            Intent i = new Intent(this, AgregarEventoActivity.class);
            i.putExtra("idPaciente", idPaciente);
            startActivity(i);
        });

        btnVolver.setOnClickListener(v -> finish());

        listViewEventos.setOnItemClickListener((parent, view, position, id) -> {
            EventoClinico evento = listaEventos.get(position);

            final String fecha = evento.getFecha();
            final String descripcion = evento.getDescripcion();
            final String tratamiento = evento.getTratamiento();
            final int idEvento = evento.getId();

            mostrarDialogoEvento(fecha, descripcion, tratamiento, idEvento);
        });
    }

    private void cargarEventos() {
        listaEventos.clear();
        ArrayList<String> textos = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, fecha_evento, descripcion, tratamiento FROM eventos_clinicos WHERE id_paciente = ? ORDER BY fecha_evento DESC",
                new String[]{String.valueOf(idPaciente)}
        );

        while (c.moveToNext()) {
            int idEvento = c.getInt(0);
            String fecha = c.getString(1);
            String descripcion = c.getString(2);
            String tratamiento = c.getString(3);

            EventoClinico evento = new EventoClinico(idEvento, fecha, descripcion, tratamiento);
            listaEventos.add(evento);
            textos.add(fecha + " - " + descripcion);
        }

        c.close();
        db.close();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, textos);
        listViewEventos.setAdapter(adapter);
    }

    private void mostrarDialogoEvento(String fecha, String descripcion, String tratamiento, int idEvento) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Evento del " + fecha);
        builder.setMessage("Descripción:\n" + descripcion + "\n\nTratamiento:\n" + tratamiento);
        builder.setPositiveButton("Eliminar", (dialog, which) -> eliminarEvento(idEvento));
        builder.setNegativeButton("Cerrar", null);
        builder.show();
    }

    private void eliminarEvento(int idEvento) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int filas = db.delete("eventos_clinicos", "id = ?", new String[]{String.valueOf(idEvento)});
        db.close();

        if (filas > 0) {
            Toast.makeText(this, "Evento eliminado", Toast.LENGTH_SHORT).show();
            cargarEventos();
        } else {
            Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarEventos();
    }
}

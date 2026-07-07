package com.example.hospitalcrud;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class SeleccionarEventoActivity extends AppCompatActivity {

    ListView listView;
    HospitalDBHelper dbHelper;
    int idPaciente;
    ArrayList<String> eventosList;
    ArrayList<Integer> idsEvento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seleccionar_evento);

        listView = findViewById(R.id.listViewEventos);
        dbHelper = new HospitalDBHelper(this);

        idPaciente = getIntent().getIntExtra("idPaciente", -1);
        eventosList = new ArrayList<>();
        idsEvento = new ArrayList<>();

        cargarEventos();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            int idEvento = idsEvento.get(position);
            abrirEditarEvento(idEvento);
        });
    }

    private void cargarEventos() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, fecha, descripcion, tratamiento FROM eventos WHERE id_paciente=?", new String[]{String.valueOf(idPaciente)});

        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String fecha = cursor.getString(1);
            String descripcion = cursor.getString(2);
            String tratamiento = cursor.getString(3);

            eventosList.add(fecha + " - " + descripcion);
            idsEvento.add(id);
        }

        cursor.close();
        db.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, eventosList);
        listView.setAdapter(adapter);
    }

    private void abrirEditarEvento(int idEvento) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT fecha, descripcion, tratamiento FROM eventos WHERE id=?", new String[]{String.valueOf(idEvento)});

        if (cursor.moveToFirst()) {
            Intent i = new Intent(this, EditarEventoActivity.class);
            i.putExtra("idEvento", idEvento);
            i.putExtra("fecha", cursor.getString(0));
            i.putExtra("descripcion", cursor.getString(1));
            i.putExtra("tratamiento", cursor.getString(2));
            startActivity(i);
        }

        cursor.close();
        db.close();
    }
}

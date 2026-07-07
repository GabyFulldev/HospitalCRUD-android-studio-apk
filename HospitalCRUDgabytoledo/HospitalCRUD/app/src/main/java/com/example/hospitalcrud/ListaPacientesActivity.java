package com.example.hospitalcrud;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ListaPacientesActivity extends AppCompatActivity {

    ListView listaPacientes;
    ArrayList<String> lista;
    ArrayList<Integer> ids;
    int idDoctor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_pacientes);

        listaPacientes = findViewById(R.id.listaPacientes);
        lista = new ArrayList<>();
        ids = new ArrayList<>();

        idDoctor = getIntent().getIntExtra("idDoctor", -1);
        if (idDoctor == -1) {
            Toast.makeText(this, "Error: ID de doctor no recibido", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        cargarPacientes();

        listaPacientes.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                int idPaciente = ids.get(i);
                Intent intent = new Intent(ListaPacientesActivity.this, FichaPacienteActivity.class);
                intent.putExtra("idPaciente", idPaciente);
                intent.putExtra("idDoctor", idDoctor);
                startActivity(intent);
            }
        });
    }

    private void cargarPacientes() {
        HospitalDBHelper dbHelper = new HospitalDBHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        lista.clear();
        ids.clear();

        Cursor cursor = db.rawQuery("SELECT id, nombre, apellido FROM pacientes WHERE id_doctor_cabecera = ?", new String[]{String.valueOf(idDoctor)});
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String nombre = cursor.getString(1);
                String apellido = cursor.getString(2);

                lista.add(nombre + " " + apellido);
                ids.add(id);
            } while (cursor.moveToNext());
        } else {
            lista.add("No hay pacientes registrados");
        }

        cursor.close();
        db.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lista);
        listaPacientes.setAdapter(adapter);
    }
}

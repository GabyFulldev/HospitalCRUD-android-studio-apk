package com.example.hospitalcrud;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class FichaPacienteActivity extends AppCompatActivity {

    ImageView imgPaciente;
    TextView tvNombre, tvApellido, tvDni, tvFecha, tvMedicoCabecera;
    ListView listViewEventos, listViewTurnos;
    Button btnAgregarEvento, btnAgregarTurno, btnCerrarSesion;
    Button btnEditarPaciente, btnEditarEvento, btnEditarTurno, btnEliminarPaciente;
    Button btnEliminarEvento, btnEliminarTurno, btnActualizarDatos;

    HospitalDBHelper dbHelper;
    int idPaciente, idDoctor;

    ArrayList<EventoClinico> eventos = new ArrayList<>();
    ArrayList<Turno> turnos = new ArrayList<>();
    ArrayAdapter<String> adapterEventos, adapterTurnos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ficha_paciente);

        imgPaciente = findViewById(R.id.imgPaciente);
        tvNombre = findViewById(R.id.tvNombre);
        tvApellido = findViewById(R.id.tvApellido);
        tvDni = findViewById(R.id.tvDni);
        tvFecha = findViewById(R.id.tvFecha);
        tvMedicoCabecera = findViewById(R.id.tvMedicoCabecera);
        listViewEventos = findViewById(R.id.listViewEventos);
        listViewTurnos = findViewById(R.id.listViewTurnos);
        btnAgregarEvento = findViewById(R.id.btnAgregarEvento);
        btnAgregarTurno = findViewById(R.id.btnAgregarTurno);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnEditarPaciente = findViewById(R.id.btnEditarPaciente);
        btnEditarEvento = findViewById(R.id.btnEditarEvento);
        btnEditarTurno = findViewById(R.id.btnEditarTurno);
        btnEliminarPaciente = findViewById(R.id.btnEliminarPaciente);
        btnEliminarEvento = findViewById(R.id.btnEliminarEvento);
        btnEliminarTurno = findViewById(R.id.btnEliminarTurno);
        btnActualizarDatos = findViewById(R.id.btnActualizarDatos);

        dbHelper = new HospitalDBHelper(this);
        idPaciente = getIntent().getIntExtra("idPaciente", -1);
        idDoctor = getIntent().getIntExtra("idDoctor", -1);

        if (idPaciente == -1) {
            int idUsuario = getIntent().getIntExtra("idUsuario", -1);
            if (idUsuario != -1) {
                SQLiteDatabase db = dbHelper.getReadableDatabase();
                Cursor c = db.rawQuery("SELECT id FROM pacientes WHERE id_usuario_relacionado = ?", new String[]{String.valueOf(idUsuario)});
                if (c.moveToFirst()) {
                    idPaciente = c.getInt(0);
                }
                c.close();
                db.close();
            }
        }

        if (idPaciente == -1) {
            Toast.makeText(this, "Paciente inválido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (idDoctor == -1) {
            btnAgregarEvento.setVisibility(View.GONE);
            btnAgregarTurno.setVisibility(View.GONE);
            btnEditarPaciente.setVisibility(View.GONE);
            btnEditarEvento.setVisibility(View.GONE);
            btnEditarTurno.setVisibility(View.GONE);
            btnEliminarPaciente.setVisibility(View.GONE);
            btnEliminarEvento.setVisibility(View.GONE);
            btnEliminarTurno.setVisibility(View.GONE);
            btnCerrarSesion.setVisibility(View.GONE);
        }

        cargarFicha();
        cargarEventos();
        cargarTurnos();

        btnActualizarDatos.setOnClickListener(v -> {
            cargarFicha();
            cargarEventos();
            cargarTurnos();
            Toast.makeText(this, "Datos actualizados", Toast.LENGTH_SHORT).show();
        });

        btnEliminarEvento.setOnClickListener(v -> {
            if (eventos.isEmpty()) {
                Toast.makeText(this, "No hay eventos para eliminar", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] items = new String[eventos.size()];
            for (int i = 0; i < eventos.size(); i++) {
                EventoClinico ev = eventos.get(i);
                items[i] = ev.getFecha() + ": " + ev.getDescripcion();
            }

            new AlertDialog.Builder(this)
                    .setTitle("Seleccionar evento a eliminar")
                    .setItems(items, (dialog, index) -> {
                        EventoClinico ev = eventos.get(index);
                        new AlertDialog.Builder(this)
                                .setTitle("Confirmar")
                                .setMessage("¿Eliminar el evento del " + ev.getFecha() + "?")
                                .setPositiveButton("Sí", (d, w) -> {
                                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                                    db.delete("historial_eventos", "id = ?", new String[]{String.valueOf(ev.getId())});
                                    db.close();
                                    cargarEventos();
                                    Toast.makeText(this, "Evento eliminado", Toast.LENGTH_SHORT).show();
                                })
                                .setNegativeButton("Cancelar", null)
                                .show();
                    })
                    .show();
        });

        btnEliminarTurno.setOnClickListener(v -> {
            if (turnos.isEmpty()) {
                Toast.makeText(this, "No hay turnos para eliminar", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] items = new String[turnos.size()];
            for (int i = 0; i < turnos.size(); i++) {
                Turno t = turnos.get(i);
                items[i] = t.getFecha() + " " + t.getHora();
            }

            new AlertDialog.Builder(this)
                    .setTitle("Seleccionar turno a eliminar")
                    .setItems(items, (dialog, index) -> {
                        Turno t = turnos.get(index);
                        new AlertDialog.Builder(this)
                                .setTitle("Confirmar")
                                .setMessage("¿Eliminar el turno del " + t.getFecha() + " a las " + t.getHora() + "?")
                                .setPositiveButton("Sí", (d, w) -> {
                                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                                    db.delete("turnos", "id = ?", new String[]{String.valueOf(t.getId())});
                                    db.close();
                                    cargarTurnos();
                                    Toast.makeText(this, "Turno eliminado", Toast.LENGTH_SHORT).show();
                                })
                                .setNegativeButton("Cancelar", null)
                                .show();
                    })
                    .show();
        });

        btnAgregarEvento.setOnClickListener(v -> {
            Intent i = new Intent(this, AgregarEventoActivity.class);
            i.putExtra("idPaciente", idPaciente);
            startActivity(i);
        });

        btnAgregarTurno.setOnClickListener(v -> {
            Intent i = new Intent(this, AgregarTurnoActivity.class);
            i.putExtra("idPaciente", idPaciente);
            i.putExtra("idDoctor", idDoctor);
            startActivity(i);
        });

        btnEditarPaciente.setOnClickListener(v -> {
            Intent i = new Intent(this, EditarPacienteActivity.class);
            i.putExtra("idPaciente", idPaciente);
            startActivity(i);
        });

        btnEditarEvento.setOnClickListener(v -> {
            if (eventos.isEmpty()) {
                Toast.makeText(this, "No hay eventos", Toast.LENGTH_SHORT).show();
                return;
            }
            String[] items = new String[eventos.size()];
            for (int i = 0; i < eventos.size(); i++) {
                EventoClinico ev = eventos.get(i);
                items[i] = ev.getFecha() + ": " + ev.getDescripcion();
            }
            new AlertDialog.Builder(this)
                    .setTitle("Seleccionar evento a editar")
                    .setItems(items, (dialog, index) -> {
                        EventoClinico ev = eventos.get(index);
                        Intent i = new Intent(this, EditarEventoActivity.class);
                        i.putExtra("idEvento", ev.getId());
                        startActivity(i);
                    }).show();
        });

        btnEditarTurno.setOnClickListener(v -> {
            if (turnos.isEmpty()) {
                Toast.makeText(this, "No hay turnos", Toast.LENGTH_SHORT).show();
                return;
            }
            String[] items = new String[turnos.size()];
            for (int i = 0; i < turnos.size(); i++) {
                Turno t = turnos.get(i);
                items[i] = t.getFecha() + " " + t.getHora();
            }
            new AlertDialog.Builder(this)
                    .setTitle("Seleccionar turno a editar")
                    .setItems(items, (dialog, index) -> {
                        Turno t = turnos.get(index);
                        Intent i = new Intent(this, EditarTurnoActivity.class);
                        i.putExtra("idTurno", t.getId());
                        startActivity(i);
                    }).show();
        });

        btnEliminarPaciente.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Eliminar paciente")
                    .setMessage("¿Eliminar este paciente?")
                    .setPositiveButton("Sí", (dialog, which) -> {
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        db.delete("pacientes", "id = ?", new String[]{String.valueOf(idPaciente)});
                        db.close();
                        Toast.makeText(this, "Paciente eliminado", Toast.LENGTH_SHORT).show();
                        finish();
                    }).setNegativeButton("Cancelar", null).show();
        });
    }

    private void cargarFicha() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT nombre, apellido, dni, fecha_admision, foto_uri, id_doctor_cabecera FROM pacientes WHERE id = ?",
                new String[]{String.valueOf(idPaciente)});

        if (c.moveToFirst()) {
            tvNombre.setText("Nombre: " + c.getString(0));
            tvApellido.setText("Apellido: " + c.getString(1));
            tvDni.setText("DNI: " + c.getString(2));
            tvFecha.setText("Ingreso: " + c.getString(3));
            String uri = c.getString(4);
            if (uri != null && !uri.isEmpty()) {
                imgPaciente.setImageURI(Uri.parse(uri));
            } else {
                imgPaciente.setImageResource(R.drawable.ic_person_placeholder);
            }
            Cursor d = db.rawQuery("SELECT username FROM usuarios WHERE id = ?", new String[]{c.getString(5)});
            if (d.moveToFirst()) {
                tvMedicoCabecera.setText("Dr. de cab.: " + d.getString(0));
            }
            d.close();
        }
        c.close();
        db.close();
    }

    private void cargarEventos() {
        eventos.clear();
        ArrayList<String> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, fecha_evento, descripcion, tratamiento FROM historial_eventos WHERE id_paciente = ? ORDER BY fecha_evento DESC",
                new String[]{String.valueOf(idPaciente)});

        while (c.moveToNext()) {
            EventoClinico ev = new EventoClinico(c.getInt(0), c.getString(1), c.getString(2), c.getString(3));
            eventos.add(ev);
            items.add(ev.getFecha() + ": " + ev.getDescripcion());
        }

        adapterEventos = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        listViewEventos.setAdapter(adapterEventos);

        c.close();
        db.close();
    }

    private void cargarTurnos() {
        turnos.clear();
        ArrayList<String> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, fecha_turno, hora_turno FROM turnos WHERE id_paciente = ? ORDER BY fecha_turno, hora_turno",
                new String[]{String.valueOf(idPaciente)});

        while (c.moveToNext()) {
            Turno t = new Turno(c.getInt(0), c.getString(1), c.getString(2));
            turnos.add(t);
            items.add(t.getFecha() + " " + t.getHora());
        }

        adapterTurnos = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        listViewTurnos.setAdapter(adapterTurnos);

        c.close();
        db.close();
    }
}

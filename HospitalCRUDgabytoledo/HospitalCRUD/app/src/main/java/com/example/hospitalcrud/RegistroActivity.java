package com.example.hospitalcrud;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class RegistroActivity extends AppCompatActivity {

    EditText etNewUser, etNewPass, etDniPaciente;
    RadioGroup rgTipo;
    Button btnRegister;
    HospitalDBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        etNewUser = findViewById(R.id.etNewUser);
        etNewPass = findViewById(R.id.etNewPass);
        etDniPaciente = findViewById(R.id.etDniPaciente);
        rgTipo = findViewById(R.id.rgTipo);
        btnRegister = findViewById(R.id.btnRegister);
        dbHelper = new HospitalDBHelper(this);

        rgTipo.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbPaciente) {
                etDniPaciente.setVisibility(View.VISIBLE);
            } else {
                etDniPaciente.setVisibility(View.GONE);
            }
        });

        btnRegister.setOnClickListener(v -> {
            String user = etNewUser.getText().toString().trim();
            String pass = etNewPass.getText().toString().trim();
            String tipo = (rgTipo.getCheckedRadioButtonId() == R.id.rbDoctor) ? "doctor" : "paciente";

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Completá usuario y contraseña", Toast.LENGTH_SHORT).show();
                return;
            }

            if (tipo.equals("paciente")) {
                String dni = etDniPaciente.getText().toString().trim();
                if (dni.isEmpty()) {
                    Toast.makeText(this, "Ingresá tu DNI", Toast.LENGTH_SHORT).show();
                    return;
                }

                registrarPaciente(user, pass, dni);
            } else {
                registrarDoctor(user, pass);
            }
        });
    }

    private void registrarDoctor(String user, String pass) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", user);
        values.put("password", pass);
        values.put("tipo", "doctor");

        try {
            long id = db.insertOrThrow("usuarios", null, values);
            Toast.makeText(this, "Doctor registrado", Toast.LENGTH_SHORT).show();
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            db.close();
        }
    }

    private void registrarPaciente(String user, String pass, String dni) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            // Verificamos si ya existe un usuario con ese username
            Cursor checkUser = db.rawQuery("SELECT id FROM usuarios WHERE username = ?", new String[]{user});
            if (checkUser.moveToFirst()) {
                Toast.makeText(this, "Ese nombre de usuario ya está registrado", Toast.LENGTH_LONG).show();
                checkUser.close();
                return;
            }
            checkUser.close();


            Cursor cursor = db.rawQuery("SELECT id, id_usuario_relacionado FROM pacientes WHERE dni = ?", new String[]{dni});
            if (cursor.moveToFirst()) {
                int idFicha = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                int usuarioRelacionado = cursor.getInt(cursor.getColumnIndexOrThrow("id_usuario_relacionado"));

                if (usuarioRelacionado > 0) {
                    Toast.makeText(this, "Ese paciente ya tiene una cuenta registrada", Toast.LENGTH_LONG).show();
                    cursor.close();
                    return;
                }


                ContentValues userValues = new ContentValues();
                userValues.put("username", user);
                userValues.put("password", pass);
                userValues.put("tipo", "paciente");
                long idUsuario = db.insertOrThrow("usuarios", null, userValues);


                ContentValues updateFicha = new ContentValues();
                updateFicha.put("id_usuario_relacionado", idUsuario);
                db.update("pacientes", updateFicha, "id = ?", new String[]{String.valueOf(idFicha)});

                Toast.makeText(this, "Paciente registrado con éxito", Toast.LENGTH_SHORT).show();
                cursor.close();
                finish();
            } else {
                Toast.makeText(this, "No hay ficha asociada a ese DNI. Contactá al hospital.", Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            db.close();
        }
    }
}

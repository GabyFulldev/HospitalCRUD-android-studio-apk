package com.example.hospitalcrud;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etUsername, etPassword;
    Button btnLogin;
    TextView tvGoToRegister;

    HospitalDBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);

        dbHelper = new HospitalDBHelper(this);

        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();
            login(user, pass);
        });

        tvGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegistroActivity.class));
        });
    }

    private void login(String user, String pass) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.rawQuery("SELECT * FROM usuarios WHERE username=? AND password=?", new String[]{user, pass});

            if (cursor.moveToFirst()) {
                String tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"));
                int idUsuario = cursor.getInt(cursor.getColumnIndexOrThrow("id"));

                if (tipo.equals("doctor")) {
                    Intent i = new Intent(this, DoctorMenuActivity.class);
                    i.putExtra("idUsuario", idUsuario);
                    startActivity(i);
                } else {
                    // Paciente: pasamos su idUsuario y dejamos que FichaPacienteActivity encuentre su ficha
                    Intent i = new Intent(this, FichaPacienteActivity.class);
                    i.putExtra("idUsuario", idUsuario);
                    startActivity(i);
                }

                finish();
            } else {
                Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
            }

        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
            db.close();
        }
    }
}

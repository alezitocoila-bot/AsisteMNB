package com.alef.asistemnb;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.alef.asistemnb.database.DatabaseHelper;
import com.alef.asistemnb.model.Usuario;

/**
 * Pantalla de registro para crear una nueva cuenta de usuario en la aplicación AsisteMNB.
 */
public class RegistroActivity extends AppCompatActivity {

    private EditText etNombre;
    private EditText etCorreo;
    private EditText etUsuario;
    private EditText etPassword;
    private EditText etConfirmarPassword;
    private Button btnCrearCuenta;
    private Button btnVolverLogin;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        // Inicializar helper de base de datos
        databaseHelper = new DatabaseHelper(this);

        // Vincular vistas
        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        etConfirmarPassword = findViewById(R.id.etConfirmarPassword);
        btnCrearCuenta = findViewById(R.id.btnCrearCuenta);
        btnVolverLogin = findViewById(R.id.btnVolverLogin);

        // Acción del botón Crear Cuenta
        btnCrearCuenta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registrarUsuario();
            }
        });

        // Acción del botón Volver al Login
        btnVolverLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Volver a la actividad previa (LoginActivity)
            }
        });
    }

    /**
     * Valida los datos ingresados y registra un nuevo usuario en la base de datos SQLite.
     */
    private void registrarUsuario() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String usuario = etUsuario.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmarPassword = etConfirmarPassword.getText().toString().trim();

        // 1. Validar campos vacíos
        if (nombre.isEmpty() || correo.isEmpty() || usuario.isEmpty() || password.isEmpty() || confirmarPassword.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Validar formato de correo electrónico
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            Toast.makeText(this, "Ingrese un correo electrónico válido", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Validar coincidencia de contraseñas
        if (!password.equals(confirmarPassword)) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            return;
        }

        // 4. Verificar si el usuario ya existe en la base de datos
        if (databaseHelper.verificarUsuarioExiste(usuario)) {
            Toast.makeText(this, "El nombre de usuario ya se encuentra registrado", Toast.LENGTH_SHORT).show();
            return;
        }

        // 5. Registrar el nuevo usuario en SQLite
        Usuario nuevoUsuario = new Usuario(nombre, correo, usuario, password);
        boolean exito = databaseHelper.registrarUsuario(nuevoUsuario);

        if (exito) {
            Toast.makeText(this, "Usuario registrado correctamente. Inicie sesión.", Toast.LENGTH_LONG).show();
            finish(); // Finalizar y retornar a LoginActivity
        } else {
            Toast.makeText(this, "Error al registrar el usuario. Inténtelo nuevamente.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        com.alef.asistemnb.util.FestiveAudioHelper.getInstance(this).startOrResume(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        com.alef.asistemnb.util.FestiveAudioHelper.getInstance(this).pause();
    }
}

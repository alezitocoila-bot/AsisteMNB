package com.alef.asistemnb;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.alef.asistemnb.database.DatabaseHelper;

/**
 * Pantalla de inicio de sesión de la aplicación AsisteMNB.
 * Permite autenticar al usuario contra la base de datos SQLite y guardar la preferencia
 * de sesión activa en SharedPreferences.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsuario;
    private EditText etPassword;
    private CheckBox cbRecordarSesion;
    private Button btnIngresar;
    private Button btnRegistrar;

    private DatabaseHelper databaseHelper;

    private static final String PREF_NAME = "AsisteMNBPrefs";
    private static final String KEY_SESION_ACTIVA = "sesion_activa";
    private static final String KEY_USUARIO_NOMBRE = "usuario_nombre";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicializar helper de base de datos
        databaseHelper = new DatabaseHelper(this);

        // Vincular vistas de la interfaz
        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        cbRecordarSesion = findViewById(R.id.cbRecordarSesion);
        btnIngresar = findViewById(R.id.btnIngresar);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        // Ejecutar animación suave de entrada
        View rootContainer = findViewById(R.id.rootLoginContainer);
        com.alef.asistemnb.util.CyberAnimHelper.aplicarEntradaCyberGlow(rootContainer, null);

        // Configurar acción del botón Ingresar
        btnIngresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                com.alef.asistemnb.util.CyberAnimHelper.aplicarPulsoBoton(v);
                iniciarSesion();
            }
        });

        // Configurar acción del botón Registrar nuevo usuario
        btnRegistrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                com.alef.asistemnb.util.CyberAnimHelper.aplicarPulsoBoton(v);
                Intent intent = new Intent(LoginActivity.this, RegistroActivity.class);
                startActivity(intent);
            }
        });
    }

    /**
     * Valida los campos e intenta iniciar sesión consultando la base de datos SQLite.
     */
    private void iniciarSesion() {
        String usuario = etUsuario.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validar campos vacíos
        if (usuario.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validar credenciales contra la base de datos
        boolean esValido = databaseHelper.validarLogin(usuario, password);

        if (esValido) {
            // Guardar en SharedPreferences
            SharedPreferences preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean(KEY_SESION_ACTIVA, cbRecordarSesion.isChecked());
            editor.putString(KEY_USUARIO_NOMBRE, usuario);
            editor.apply();

            Toast.makeText(this, "¡Bienvenido, " + usuario + "!", Toast.LENGTH_SHORT).show();

            // Navegar hacia el menú principal enviando el nombre del usuario
            Intent intent = new Intent(LoginActivity.this, MenuActivity.class);
            intent.putExtra("nombre_usuario", usuario);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        com.alef.asistemnb.util.GoldenSnowView snowView = findViewById(R.id.snowView);
        if (snowView != null) {
            snowView.resumeAnimation();
        }
        com.alef.asistemnb.util.FestiveAudioHelper.getInstance(this).startOrResume(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        com.alef.asistemnb.util.GoldenSnowView snowView = findViewById(R.id.snowView);
        if (snowView != null) {
            snowView.pauseAnimation();
        }
        com.alef.asistemnb.util.FestiveAudioHelper.getInstance(this).pause();
    }
}

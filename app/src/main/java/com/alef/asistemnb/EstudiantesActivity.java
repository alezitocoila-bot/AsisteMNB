package com.alef.asistemnb;

import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.alef.asistemnb.database.DatabaseHelper;
import com.alef.asistemnb.model.Estudiante;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.util.ArrayList;
import java.util.List;

/**
 * Módulo CRUD completo de Gestión de Estudiantes para la aplicación AsisteMNB.
 * Permite registrar, editar, eliminar, consultar y filtrar la lista de estudiantes.
 */
public class EstudiantesActivity extends AppCompatActivity {

    private ImageButton ibVolver;

    // Componentes del Formulario
    private EditText etNombre;
    private EditText etDni;
    private EditText etCodigo;
    private Spinner spSemestre;
    private RadioGroup rgTurno;
    private RadioButton rbDiurno;
    private RadioButton rbNocturno;
    private CheckBox cbEsDelegado;

    // Botones de Acciones CRUD
    private Button btnGuardar;
    private Button btnActualizar;
    private Button btnEliminar;
    private Button btnLimpiar;

    // Generador y visor de Código QR
    private Button btnGenerarQr;
    private View layoutQrContainer;
    private ImageView ivQrCode;
    private TextView tvQrInfo;

    // Barra de Búsqueda y ListView
    private EditText etBuscar;
    private ImageButton ibBuscar;
    private ImageButton ibLimpiarBusqueda;
    private ListView lvEstudiantes;

    // Helper y variables de control
    private DatabaseHelper databaseHelper;
    private List<Estudiante> listaEstudiantes;
    private EstudianteAdapter adapter;
    private int idEstudianteSeleccionado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_estudiantes);

        // Inicializar DatabaseHelper
        databaseHelper = new DatabaseHelper(this);
        listaEstudiantes = new ArrayList<>();

        // Vincular vistas de la interfaz
        ibVolver = findViewById(R.id.ibVolver);

        etNombre = findViewById(R.id.etNombre);
        etDni = findViewById(R.id.etDni);
        etCodigo = findViewById(R.id.etCodigo);
        spSemestre = findViewById(R.id.spSemestre);
        rgTurno = findViewById(R.id.rgTurno);
        rbDiurno = findViewById(R.id.rbDiurno);
        rbNocturno = findViewById(R.id.rbNocturno);
        cbEsDelegado = findViewById(R.id.cbEsDelegado);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnLimpiar = findViewById(R.id.btnLimpiar);

        btnGenerarQr = findViewById(R.id.btnGenerarQr);
        layoutQrContainer = findViewById(R.id.layoutQrContainer);
        ivQrCode = findViewById(R.id.ivQrCode);
        tvQrInfo = findViewById(R.id.tvQrInfo);

        etBuscar = findViewById(R.id.etBuscar);
        ibBuscar = findViewById(R.id.ibBuscar);
        ibLimpiarBusqueda = findViewById(R.id.ibLimpiarBusqueda);
        lvEstudiantes = findViewById(R.id.lvEstudiantes);

        View emptyViewEst = findViewById(R.id.layoutEmptyState);
        if (emptyViewEst != null) {
            lvEstudiantes.setEmptyView(emptyViewEst);
        }

        // Configurar botón Volver
        ibVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Configurar botones de acciones CRUD
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarEstudiante();
            }
        });

        btnActualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                actualizarEstudiante();
            }
        });

        btnEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmarEliminarEstudiante();
            }
        });

        btnLimpiar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                limpiarFormulario();
            }
        });

        btnGenerarQr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generarQrEjemploOSeleccionado();
            }
        });

        // Configurar botones de búsqueda
        ibBuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buscarEstudiantes();
            }
        });

        ibLimpiarBusqueda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etBuscar.setText("");
                cargarEstudiantes();
            }
        });

        // Evento de selección de un ítem en el ListView
        lvEstudiantes.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Estudiante estudiante = listaEstudiantes.get(position);
                idEstudianteSeleccionado = estudiante.getId();

                // Cargar datos en el formulario
                etNombre.setText(estudiante.getNombre());
                etDni.setText(estudiante.getDni());
                etCodigo.setText(estudiante.getCodigo());

                // Seleccionar semestre en el Spinner
                String[] semestres = getResources().getStringArray(R.array.semestres_array);
                for (int i = 0; i < semestres.length; i++) {
                    if (semestres[i].equalsIgnoreCase(estudiante.getSemestre())) {
                        spSemestre.setSelection(i);
                        break;
                    }
                }

                // Seleccionar turno en RadioGroup
                if ("Nocturno".equalsIgnoreCase(estudiante.getTurno())) {
                    rbNocturno.setChecked(true);
                } else {
                    rbDiurno.setChecked(true);
                }

                // Configurar CheckBox de delegado
                cbEsDelegado.setChecked(estudiante.getEsDelegado() == 1);

                // Generar automáticamente el código QR del estudiante seleccionado
                generarCodigoQR("DNI:" + estudiante.getDni());

                // Notificar al adaptador para resaltar la selección si se requiere
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }

                Toast.makeText(EstudiantesActivity.this, "Estudiante seleccionado", Toast.LENGTH_SHORT).show();
            }
        });

        // Cargar lista inicial de estudiantes
        cargarEstudiantes();
    }

    /**
     * Carga todos los estudiantes desde la base de datos y los muestra en el ListView.
     */
    private void cargarEstudiantes() {
        listaEstudiantes = databaseHelper.obtenerTodosEstudiantes();
        adapter = new EstudianteAdapter(listaEstudiantes);
        lvEstudiantes.setAdapter(adapter);
    }

    /**
     * Inserta un nuevo estudiante en la base de datos SQLite con previa validación.
     */
    private void guardarEstudiante() {
        String nombre = etNombre.getText().toString().trim();
        String dni = etDni.getText().toString().trim();
        String codigo = etCodigo.getText().toString().trim();
        String semestre = spSemestre.getSelectedItem().toString();
        String turno = rbDiurno.isChecked() ? "Diurno" : "Nocturno";
        int esDelegado = cbEsDelegado.isChecked() ? 1 : 0;

        // Validaciones
        if (nombre.isEmpty() || dni.isEmpty() || codigo.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos requeridos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dni.length() != 8) {
            Toast.makeText(this, "El DNI debe tener exactamente 8 dígitos", Toast.LENGTH_SHORT).show();
            return;
        }

        Estudiante nuevoEstudiante = new Estudiante(nombre, dni, codigo, semestre, turno, esDelegado);
        boolean exito = databaseHelper.insertarEstudiante(nuevoEstudiante);

        if (exito) {
            Toast.makeText(this, "Estudiante guardado correctamente", Toast.LENGTH_SHORT).show();
            limpiarFormulario();
            cargarEstudiantes();
        } else {
            Toast.makeText(this, "Error al guardar el estudiante", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Actualiza la información del estudiante seleccionado en la base de datos.
     */
    private void actualizarEstudiante() {
        if (idEstudianteSeleccionado == -1) {
            Toast.makeText(this, "Seleccione un estudiante de la lista para actualizar", Toast.LENGTH_SHORT).show();
            return;
        }

        String nombre = etNombre.getText().toString().trim();
        String dni = etDni.getText().toString().trim();
        String codigo = etCodigo.getText().toString().trim();
        String semestre = spSemestre.getSelectedItem().toString();
        String turno = rbDiurno.isChecked() ? "Diurno" : "Nocturno";
        int esDelegado = cbEsDelegado.isChecked() ? 1 : 0;

        // Validaciones
        if (nombre.isEmpty() || dni.isEmpty() || codigo.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos requeridos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dni.length() != 8) {
            Toast.makeText(this, "El DNI debe tener exactamente 8 dígitos", Toast.LENGTH_SHORT).show();
            return;
        }

        Estudiante estudiante = new Estudiante(idEstudianteSeleccionado, nombre, dni, codigo, semestre, turno, esDelegado);
        boolean exito = databaseHelper.actualizarEstudiante(estudiante);

        if (exito) {
            Toast.makeText(this, "Estudiante actualizado correctamente", Toast.LENGTH_SHORT).show();
            limpiarFormulario();
            cargarEstudiantes();
        } else {
            Toast.makeText(this, "Error al actualizar el estudiante", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Muestra un diálogo de confirmación AlertDialog antes de eliminar un estudiante.
     */
    private void confirmarEliminarEstudiante() {
        if (idEstudianteSeleccionado == -1) {
            Toast.makeText(this, "Seleccione un estudiante de la lista para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Está seguro de que desea eliminar a este estudiante?")
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        boolean exito = databaseHelper.eliminarEstudiante(idEstudianteSeleccionado);
                        if (exito) {
                            Toast.makeText(EstudiantesActivity.this, "Estudiante eliminado correctamente", Toast.LENGTH_SHORT).show();
                            limpiarFormulario();
                            cargarEstudiantes();
                        } else {
                            Toast.makeText(EstudiantesActivity.this, "Error al eliminar el estudiante", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Filtra la lista de estudiantes por coincidencia de texto en nombre o DNI.
     */
    private void buscarEstudiantes() {
        String texto = etBuscar.getText().toString().trim();
        if (texto.isEmpty()) {
            Toast.makeText(this, "Ingrese un nombre o DNI para buscar", Toast.LENGTH_SHORT).show();
            cargarEstudiantes();
            return;
        }

        listaEstudiantes = databaseHelper.buscarEstudiantes(texto);
        if (listaEstudiantes.isEmpty()) {
            Toast.makeText(this, "No se encontraron estudiantes", Toast.LENGTH_SHORT).show();
        }

        adapter = new EstudianteAdapter(listaEstudiantes);
        lvEstudiantes.setAdapter(adapter);
    }

    /**
     * Restablece los campos del formulario y borra la selección actual.
     */
    private void limpiarFormulario() {
        idEstudianteSeleccionado = -1;
        etNombre.setText("");
        etDni.setText("");
        etCodigo.setText("");
        spSemestre.setSelection(0);
        rbDiurno.setChecked(true);
        cbEsDelegado.setChecked(false);
        if (layoutQrContainer != null) {
            layoutQrContainer.setVisibility(View.GONE);
        }
        etNombre.requestFocus();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    /**
     * Genera un código QR para el estudiante seleccionado o un ejemplo predeterminado ("DNI:12345678").
     */
    private void generarQrEjemploOSeleccionado() {
        String contenidoQr;
        String dniText = etDni.getText().toString().trim();
        String codigoText = etCodigo.getText().toString().trim();

        if (idEstudianteSeleccionado != -1 && !dniText.isEmpty()) {
            contenidoQr = "DNI:" + dniText;
        } else if (!dniText.isEmpty()) {
            contenidoQr = "DNI:" + dniText;
        } else if (!codigoText.isEmpty()) {
            contenidoQr = "COD:" + codigoText;
        } else {
            contenidoQr = "DNI:12345678";
        }

        generarCodigoQR(contenidoQr);
    }

    /**
     * Convierte una cadena de texto en un bitmap de código QR usando BarcodeFormat.QR_CODE, MultiFormatWriter y BarcodeEncoder.
     *
     * @param texto Cadena a codificar en el QR.
     */
    private void generarCodigoQR(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            texto = "DNI:12345678";
        }
        MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
        try {
            BitMatrix bitMatrix = multiFormatWriter.encode(texto, BarcodeFormat.QR_CODE, 400, 400);
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);
            ivQrCode.setImageBitmap(bitmap);
            layoutQrContainer.setVisibility(View.VISIBLE);
            tvQrInfo.setText("Contenido QR: " + texto);
        } catch (WriterException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al generar código QR", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Adaptador personalizado para mostrar los estudiantes en el ListView.
     */
    private class EstudianteAdapter extends ArrayAdapter<Estudiante> {

        public EstudianteAdapter(List<Estudiante> estudiantes) {
            super(EstudiantesActivity.this, 0, estudiantes);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_estudiante, parent, false);
            }

            Estudiante estudiante = getItem(position);

            if (estudiante != null) {
                TextView tvNombre = convertView.findViewById(R.id.tvNombreEstudiante);
                TextView tvDniCodigo = convertView.findViewById(R.id.tvDniCodigo);
                TextView tvSemestreTurno = convertView.findViewById(R.id.tvSemestreTurno);
                TextView tvTagDelegado = convertView.findViewById(R.id.tvTagDelegado);

                tvNombre.setText(estudiante.getNombre());
                tvDniCodigo.setText("DNI: " + estudiante.getDni() + " | Cód: " + estudiante.getCodigo());
                tvSemestreTurno.setText(estudiante.getSemestre() + " (" + estudiante.getTurno() + ")");

                if (estudiante.getEsDelegado() == 1) {
                    tvTagDelegado.setVisibility(View.VISIBLE);
                } else {
                    tvTagDelegado.setVisibility(View.GONE);
                }

                // Resaltar elemento seleccionado
                if (estudiante.getId() == idEstudianteSeleccionado) {
                    convertView.setBackgroundResource(R.drawable.bg_input);
                } else {
                    convertView.setBackgroundResource(R.drawable.bg_card);
                }
            }

            return convertView;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        com.alef.asistemnb.util.GoldenSnowView snowView = findViewById(R.id.snowView);
        if (snowView != null) {
            snowView.resumeAnimation();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        com.alef.asistemnb.util.GoldenSnowView snowView = findViewById(R.id.snowView);
        if (snowView != null) {
            snowView.pauseAnimation();
        }
    }
}

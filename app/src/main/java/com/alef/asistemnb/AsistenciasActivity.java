package com.alef.asistemnb;

import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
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
import androidx.core.content.FileProvider;

import com.alef.asistemnb.database.DatabaseHelper;
import com.alef.asistemnb.model.Asistencia;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Módulo CRUD completo de Control de Asistencias para la aplicación AsisteMNB.
 * Permite registrar, editar, eliminar, buscar y listar las asistencias de estudiantes.
 */
public class AsistenciasActivity extends AppCompatActivity {

    private ImageButton ibVolver;

    // Componentes del Formulario
    private EditText etEstudianteNombre;
    private Spinner spCursoNombre;
    private EditText etFecha;
    private RadioGroup rgEstado;
    private RadioButton rbPresente;
    private RadioButton rbTardanza;
    private RadioButton rbFalta;
    private CheckBox cbJustificada;
    private EditText etObservacion;

    // Botones de Acciones CRUD
    private Button btnGuardar;
    private Button btnActualizar;
    private Button btnEliminar;
    private Button btnLimpiar;

    // Botones de Exportación e Informes CSV
    private Button btnExportarCsv;
    private Button btnCompartirReporte;

    // Barra de Búsqueda, Filtro y ListView
    private Spinner spFiltroCurso;
    private EditText etBuscar;
    private ImageButton ibBuscar;
    private ImageButton ibLimpiarBusqueda;
    private ListView lvAsistencias;

    // Métricas del Resumen en Tiempo Real
    private TextView tvResumenTotal;
    private TextView tvResumenPresentes;
    private TextView tvResumenTardanzas;
    private TextView tvResumenFaltas;
    private TextView tvResumenPorcentaje;
    private Button btnLimpiarFiltrosEmpty;

    // Helper y variables de control
    private DatabaseHelper databaseHelper;
    private List<Asistencia> listaAsistencias;
    private List<String> listaNombresCursos;
    private AsistenciaAdapter adapter;
    private int idAsistenciaSeleccionada = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_asistencias);

        // Inicializar Helper de Base de Datos
        databaseHelper = new DatabaseHelper(this);
        listaAsistencias = new ArrayList<>();

        // Vincular vistas de la interfaz
        ibVolver = findViewById(R.id.ibVolver);

        etEstudianteNombre = findViewById(R.id.etEstudianteNombre);
        spCursoNombre = findViewById(R.id.spCursoNombre);
        etFecha = findViewById(R.id.etFecha);
        rgEstado = findViewById(R.id.rgEstado);
        rbPresente = findViewById(R.id.rbPresente);
        rbTardanza = findViewById(R.id.rbTardanza);
        rbFalta = findViewById(R.id.rbFalta);
        cbJustificada = findViewById(R.id.cbJustificada);
        etObservacion = findViewById(R.id.etObservacion);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnLimpiar = findViewById(R.id.btnLimpiar);

        btnExportarCsv = findViewById(R.id.btnExportarCsv);
        btnCompartirReporte = findViewById(R.id.btnCompartirReporte);

        spFiltroCurso = findViewById(R.id.spFiltroCurso);
        etBuscar = findViewById(R.id.etBuscar);
        ibBuscar = findViewById(R.id.ibBuscar);
        ibLimpiarBusqueda = findViewById(R.id.ibLimpiarBusqueda);
        lvAsistencias = findViewById(R.id.lvAsistencias);

        tvResumenTotal = findViewById(R.id.tvResumenTotal);
        tvResumenPresentes = findViewById(R.id.tvResumenPresentes);
        tvResumenTardanzas = findViewById(R.id.tvResumenTardanzas);
        tvResumenFaltas = findViewById(R.id.tvResumenFaltas);
        tvResumenPorcentaje = findViewById(R.id.tvResumenPorcentaje);
        btnLimpiarFiltrosEmpty = findViewById(R.id.btnLimpiarFiltrosEmpty);

        View emptyViewAsis = findViewById(R.id.layoutEmptyState);
        if (emptyViewAsis != null) {
            lvAsistencias.setEmptyView(emptyViewAsis);
        }

        if (btnLimpiarFiltrosEmpty != null) {
            btnLimpiarFiltrosEmpty.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (etBuscar != null) etBuscar.setText("");
                    if (spFiltroCurso != null && spFiltroCurso.getAdapter() != null) {
                        spFiltroCurso.setSelection(0);
                    }
                    aplicarFiltros();
                }
            });
        }

        // Cargar nombres de cursos dinámicamente en los Spinners (formulario y filtro)
        cargarCursosSpinner();

        // Configurar listener para el Spinner de filtro rápido por curso
        if (spFiltroCurso != null) {
            spFiltroCurso.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    aplicarFiltros();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        }

        // Precargar la fecha actual (dd/MM/yyyy)
        precargarFechaActual();

        // Configurar botón Volver
        ibVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Configurar acciones de los botones CRUD
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarAsistencia();
            }
        });

        btnActualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                actualizarAsistencia();
            }
        });

        btnEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmarEliminarAsistencia();
            }
        });

        btnLimpiar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                limpiarFormulario();
            }
        });

        // Configurar acciones de los botones de exportación CSV
        btnExportarCsv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                descargarReporteCsv();
            }
        });

        btnCompartirReporte.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                compartirReporteCsv();
            }
        });

        // Configurar acciones de los botones de búsqueda y recargar
        ibBuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                aplicarFiltros();
            }
        });

        ibLimpiarBusqueda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (etBuscar != null) {
                    etBuscar.setText("");
                }
                if (spFiltroCurso != null && spFiltroCurso.getAdapter() != null) {
                    spFiltroCurso.setSelection(0);
                }
                aplicarFiltros();
            }
        });

        // Evento de selección de un ítem en el ListView
        lvAsistencias.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Asistencia asistencia = listaAsistencias.get(position);
                idAsistenciaSeleccionada = asistencia.getId();

                // Cargar datos en el formulario
                etEstudianteNombre.setText(asistencia.getEstudianteNombre());
                etFecha.setText(asistencia.getFecha());
                etObservacion.setText(asistencia.getObservacion() != null ? asistencia.getObservacion() : "");

                // Seleccionar curso en el Spinner
                if (listaNombresCursos != null) {
                    for (int i = 0; i < listaNombresCursos.size(); i++) {
                        if (listaNombresCursos.get(i).equalsIgnoreCase(asistencia.getCursoNombre())) {
                            spCursoNombre.setSelection(i);
                            break;
                        }
                    }
                }

                // Seleccionar RadioButton según el estado
                String estado = asistencia.getEstado();
                if ("Tardanza".equalsIgnoreCase(estado)) {
                    rbTardanza.setChecked(true);
                } else if ("Falta".equalsIgnoreCase(estado)) {
                    rbFalta.setChecked(true);
                } else {
                    rbPresente.setChecked(true);
                }

                // Configurar CheckBox de justificación
                cbJustificada.setChecked(asistencia.getJustificada() == 1);

                // Notificar al adaptador para refrescar selección visual
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }

                Toast.makeText(AsistenciasActivity.this, "Registro de asistencia seleccionado", Toast.LENGTH_SHORT).show();
            }
        });

        // Cargar lista inicial de asistencias
        cargarAsistencias();
    }

    /**
     * Carga dinámicamente los nombres de los cursos registrados desde la base de datos
     * y los asigna tanto al Spinner del formulario como al Spinner de filtro rápido.
     */
    private void cargarCursosSpinner() {
        listaNombresCursos = databaseHelper.obtenerNombresCursos();
        if (listaNombresCursos == null || listaNombresCursos.isEmpty()) {
            listaNombresCursos = new ArrayList<>();
            listaNombresCursos.add("Aplicativos Móviles");
            listaNombresCursos.add("Base de Datos");
            listaNombresCursos.add("Desarrollo Web");
        }

        // Adapter para el formulario
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listaNombresCursos);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCursoNombre.setAdapter(spinnerAdapter);

        // Adapter para el filtro rápido
        List<String> opcionesFiltro = new ArrayList<>();
        opcionesFiltro.add("Todos los cursos");
        opcionesFiltro.addAll(listaNombresCursos);

        ArrayAdapter<String> filtroAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, opcionesFiltro);
        filtroAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spFiltroCurso != null) {
            spFiltroCurso.setAdapter(filtroAdapter);
        }
    }

    /**
     * Precarga la fecha actual en el formato dd/MM/yyyy asegurando compatibilidad con minSdk 24.
     */
    private void precargarFechaActual() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String fechaHoy = sdf.format(new Date());
        etFecha.setText(fechaHoy);
    }

    /**
     * Aplica de forma combinada el filtro rápido por unidad didáctica / curso y la búsqueda por texto,
     * calculando además el resumen de métricas y porcentaje de asistencia en tiempo real.
     */
    private void aplicarFiltros() {
        String textoBusqueda = (etBuscar != null) ? etBuscar.getText().toString().trim().toLowerCase(Locale.getDefault()) : "";
        String cursoFiltro = (spFiltroCurso != null && spFiltroCurso.getSelectedItem() != null)
                ? spFiltroCurso.getSelectedItem().toString()
                : "Todos los cursos";

        List<Asistencia> listaBase = databaseHelper.obtenerTodasAsistencias();
        List<Asistencia> listaFiltrada = new ArrayList<>();

        int totalReg = 0;
        int presentes = 0;
        int tardanzas = 0;
        int faltas = 0;

        if (listaBase != null) {
            for (Asistencia a : listaBase) {
                boolean coincideCurso = "Todos los cursos".equalsIgnoreCase(cursoFiltro)
                        || (a.getCursoNombre() != null && a.getCursoNombre().equalsIgnoreCase(cursoFiltro));

                boolean coincideTexto = textoBusqueda.isEmpty()
                        || (a.getEstudianteNombre() != null && a.getEstudianteNombre().toLowerCase(Locale.getDefault()).contains(textoBusqueda))
                        || (a.getCursoNombre() != null && a.getCursoNombre().toLowerCase(Locale.getDefault()).contains(textoBusqueda))
                        || (a.getFecha() != null && a.getFecha().toLowerCase(Locale.getDefault()).contains(textoBusqueda))
                        || (a.getEstado() != null && a.getEstado().toLowerCase(Locale.getDefault()).contains(textoBusqueda))
                        || (a.getObservacion() != null && a.getObservacion().toLowerCase(Locale.getDefault()).contains(textoBusqueda));

                if (coincideCurso && coincideTexto) {
                    listaFiltrada.add(a);

                    String estado = a.getEstado() != null ? a.getEstado() : "Presente";
                    if ("Tardanza".equalsIgnoreCase(estado)) {
                        tardanzas++;
                    } else if ("Falta".equalsIgnoreCase(estado)) {
                        faltas++;
                    } else {
                        presentes++;
                    }
                }
            }
        }

        totalReg = listaFiltrada.size();
        double porcentaje = (totalReg > 0) ? ((double) presentes / totalReg) * 100.0 : 0.0;

        // Actualizar la tarjeta de resumen en tiempo real
        if (tvResumenTotal != null) tvResumenTotal.setText(String.valueOf(totalReg));
        if (tvResumenPresentes != null) tvResumenPresentes.setText(String.valueOf(presentes));
        if (tvResumenTardanzas != null) tvResumenTardanzas.setText(String.valueOf(tardanzas));
        if (tvResumenFaltas != null) tvResumenFaltas.setText(String.valueOf(faltas));
        if (tvResumenPorcentaje != null) tvResumenPorcentaje.setText(String.format(Locale.US, "%.1f%%", porcentaje));

        listaAsistencias = listaFiltrada;
        adapter = new AsistenciaAdapter(listaAsistencias);
        lvAsistencias.setAdapter(adapter);
    }

    /**
     * Carga las asistencias aplicando los filtros vigentes.
     */
    private void cargarAsistencias() {
        aplicarFiltros();
    }

    /**
     * Registra una nueva asistencia en la base de datos SQLite con previa validación.
     */
    private void guardarAsistencia() {
        String estudianteNombre = etEstudianteNombre.getText().toString().trim();
        String cursoNombre = spCursoNombre.getSelectedItem() != null ? spCursoNombre.getSelectedItem().toString() : "";
        String fecha = etFecha.getText().toString().trim();
        String observacion = etObservacion.getText().toString().trim();

        String estado = "Presente";
        if (rbTardanza.isChecked()) {
            estado = "Tardanza";
        } else if (rbFalta.isChecked()) {
            estado = "Falta";
        }
        int justificada = cbJustificada.isChecked() ? 1 : 0;

        // Validaciones
        if (estudianteNombre.isEmpty() || fecha.isEmpty()) {
            Toast.makeText(this, "Por favor, complete el nombre del estudiante y la fecha", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!validarFormatoFecha(fecha)) {
            Toast.makeText(this, "La fecha debe tener el formato dd/MM/yyyy (ej. 24/05/2024)", Toast.LENGTH_SHORT).show();
            return;
        }

        Asistencia nueva = new Asistencia(estudianteNombre, cursoNombre, fecha, estado, justificada, observacion);
        boolean exito = databaseHelper.insertarAsistencia(nueva);

        if (exito) {
            Toast.makeText(this, "Asistencia registrada correctamente", Toast.LENGTH_SHORT).show();
            limpiarFormulario();
            cargarAsistencias();
        } else {
            Toast.makeText(this, "Error al registrar la asistencia", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Actualiza el registro de asistencia seleccionado en la base de datos.
     */
    private void actualizarAsistencia() {
        if (idAsistenciaSeleccionada == -1) {
            Toast.makeText(this, "Seleccione un registro de asistencia de la lista para actualizar", Toast.LENGTH_SHORT).show();
            return;
        }

        String estudianteNombre = etEstudianteNombre.getText().toString().trim();
        String cursoNombre = spCursoNombre.getSelectedItem() != null ? spCursoNombre.getSelectedItem().toString() : "";
        String fecha = etFecha.getText().toString().trim();
        String observacion = etObservacion.getText().toString().trim();

        String estado = "Presente";
        if (rbTardanza.isChecked()) {
            estado = "Tardanza";
        } else if (rbFalta.isChecked()) {
            estado = "Falta";
        }
        int justificada = cbJustificada.isChecked() ? 1 : 0;

        // Validaciones
        if (estudianteNombre.isEmpty() || fecha.isEmpty()) {
            Toast.makeText(this, "Por favor, complete el nombre del estudiante y la fecha", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!validarFormatoFecha(fecha)) {
            Toast.makeText(this, "La fecha debe tener el formato dd/MM/yyyy (ej. 24/05/2024)", Toast.LENGTH_SHORT).show();
            return;
        }

        Asistencia asistencia = new Asistencia(idAsistenciaSeleccionada, estudianteNombre, cursoNombre, fecha, estado, justificada, observacion);
        boolean exito = databaseHelper.actualizarAsistencia(asistencia);

        if (exito) {
            Toast.makeText(this, "Asistencia actualizada correctamente", Toast.LENGTH_SHORT).show();
            limpiarFormulario();
            cargarAsistencias();
        } else {
            Toast.makeText(this, "Error al actualizar la asistencia", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Muestra un diálogo de confirmación AlertDialog antes de eliminar un registro de asistencia.
     */
    private void confirmarEliminarAsistencia() {
        if (idAsistenciaSeleccionada == -1) {
            Toast.makeText(this, "Seleccione un registro de asistencia de la lista para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Está seguro de eliminar este registro de asistencia?")
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        boolean exito = databaseHelper.eliminarAsistencia(idAsistenciaSeleccionada);
                        if (exito) {
                            Toast.makeText(AsistenciasActivity.this, "Asistencia eliminada correctamente", Toast.LENGTH_SHORT).show();
                            limpiarFormulario();
                            cargarAsistencias();
                        } else {
                            Toast.makeText(AsistenciasActivity.this, "Error al eliminar la asistencia", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Filtra la lista de asistencias por coincidencia de texto en estudiante, curso o fecha.
     */
    private void buscarAsistencias() {
        String texto = etBuscar.getText().toString().trim();
        if (texto.isEmpty()) {
            Toast.makeText(this, "Ingrese estudiante, curso o fecha para buscar", Toast.LENGTH_SHORT).show();
            cargarAsistencias();
            return;
        }

        listaAsistencias = databaseHelper.buscarAsistencias(texto);
        if (listaAsistencias.isEmpty()) {
            Toast.makeText(this, "No se encontraron registros de asistencia", Toast.LENGTH_SHORT).show();
        }

        adapter = new AsistenciaAdapter(listaAsistencias);
        lvAsistencias.setAdapter(adapter);
    }

    /**
     * Restablece los campos del formulario, precarga la fecha actual y deselecciona el ítem.
     */
    private void limpiarFormulario() {
        idAsistenciaSeleccionada = -1;
        etEstudianteNombre.setText("");
        precargarFechaActual();
        etObservacion.setText("");
        if (spCursoNombre.getAdapter() != null && spCursoNombre.getAdapter().getCount() > 0) {
            spCursoNombre.setSelection(0);
        }
        rbPresente.setChecked(true);
        cbJustificada.setChecked(false);
        etEstudianteNombre.requestFocus();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    /**
     * Valida que la cadena dada cumpla estrictamente con el formato de fecha dd/MM/yyyy.
     */
    private boolean validarFormatoFecha(String fecha) {
        if (fecha == null || fecha.length() != 10) {
            return false;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        sdf.setLenient(false);
        try {
            sdf.parse(fecha);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    // =========================================================================
    // MÉTODOS DE EXPORTACIÓN Y COMPARTICIÓN DE REPORTES CSV (PLUS)
    // =========================================================================

    /**
     * Exporta y guarda el reporte CSV de asistencias en la carpeta pública de Descargas del dispositivo.
     */
    private void descargarReporteCsv() {
        List<Asistencia> listaAExportar = (listaAsistencias != null && !listaAsistencias.isEmpty())
                ? listaAsistencias
                : databaseHelper.obtenerTodasAsistencias();

        if (listaAExportar == null || listaAExportar.isEmpty()) {
            Toast.makeText(this, "No hay asistencias registradas para exportar", Toast.LENGTH_SHORT).show();
            return;
        }

        String csvData = generarContenidoCsv(listaAExportar);
        String fileName = obtenerNombreArchivoDinamico();

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "text/csv");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    try (OutputStream os = getContentResolver().openOutputStream(uri);
                         OutputStreamWriter writer = new OutputStreamWriter(os, StandardCharsets.UTF_8)) {
                        writer.write(csvData);
                        writer.flush();
                    }
                    Toast.makeText(this, "Archivo guardado en Descargas: " + fileName, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Error al crear el archivo en Descargas", Toast.LENGTH_SHORT).show();
                }
            } else {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!downloadsDir.exists()) {
                    downloadsDir.mkdirs();
                }
                File file = new File(downloadsDir, fileName);
                try (FileOutputStream fos = new FileOutputStream(file);
                     OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
                    writer.write(csvData);
                    writer.flush();
                }
                Toast.makeText(this, "Archivo guardado en Descargas: " + fileName, Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al guardar el archivo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Genera el archivo CSV en el almacenamiento de caché/archivos internos y abre el diálogo para compartir.
     */
    private void compartirReporteCsv() {
        List<Asistencia> listaAExportar = (listaAsistencias != null && !listaAsistencias.isEmpty())
                ? listaAsistencias
                : databaseHelper.obtenerTodasAsistencias();

        if (listaAExportar == null || listaAExportar.isEmpty()) {
            Toast.makeText(this, "No hay asistencias registradas para exportar", Toast.LENGTH_SHORT).show();
            return;
        }

        String csvData = generarContenidoCsv(listaAExportar);
        String fileName = obtenerNombreArchivoDinamico();

        try {
            File reportesFolder = new File(getCacheDir(), "reportes");
            if (!reportesFolder.exists()) {
                reportesFolder.mkdirs();
            }

            File csvFile = new File(reportesFolder, fileName);
            try (FileOutputStream fos = new FileOutputStream(csvFile);
                 OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
                writer.write(csvData);
                writer.flush();
            }

            Uri contentUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    csvFile
            );

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/csv");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Reporte de Asistencia AsisteMNB");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Adjunto reporte de asistencia en formato CSV (IESTP Manuel Núñez Butrón - ALEXANDER DAVID COILA YERBA).");
            shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(shareIntent, "Compartir Reporte de Asistencia"));

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al compartir reporte: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Genera un nombre de archivo dinámico basado en la fecha y hora actual.
     * Ejemplo: Reporte_Asistencia_AsisteMNB_20240524_153045.csv
     */
    private String obtenerNombreArchivoDinamico() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
        return "Reporte_Asistencia_AsisteMNB_" + sdf.format(new Date()) + ".csv";
    }

    /**
     * Genera la estructura completa en formato CSV profesional con BOM UTF-8 y separador ';'
     * para los registros de asistencia.
     *
     * @param asistencias Lista de objetos Asistencia a incluir en el reporte.
     * @return Cadena formateada en CSV.
     */
    private String generarContenidoCsv(List<Asistencia> asistencias) {
        StringBuilder csv = new StringBuilder();

        // 1. Agregar BOM UTF-8 (\uFEFF) para compatibilidad nativa de tildes y caracteres especiales en Excel
        csv.append("\uFEFF");

        // 2. Encabezado institucional en las primeras filas
        csv.append("IESTP Manuel Núñez Butrón - Reporte de Asistencia Estudiantil (AsisteMNB)\n");

        SimpleDateFormat sdfHora = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        String fechaHoraActual = sdfHora.format(new Date());

        csv.append("Generado por: ALEXANDER DAVID COILA YERBA | Fecha: ").append(fechaHoraActual).append("\n\n");

        // 3. Fila de Encabezados de Columna con separador ';'
        csv.append("ID;Estudiante;Unidad Didáctica;Fecha;Estado;Justificada;Observación\n");

        int totalPresentes = 0;
        int totalTardanzas = 0;
        int totalFaltas = 0;

        // 4. Filas de datos
        if (asistencias != null) {
            for (Asistencia a : asistencias) {
                String idStr = String.valueOf(a.getId());
                String estudianteStr = a.getEstudianteNombre() != null ? a.getEstudianteNombre().replace(";", ",") : "";
                String cursoStr = a.getCursoNombre() != null ? a.getCursoNombre().replace(";", ",") : "";
                String fechaStr = a.getFecha() != null ? a.getFecha().replace(";", ",") : "";
                String estadoStr = a.getEstado() != null ? a.getEstado().replace(";", ",") : "Presente";
                String justificadaStr = (a.getJustificada() == 1) ? "Sí" : "No";
                String obsStr = a.getObservacion() != null ? a.getObservacion().replace(";", ",").replace("\n", " ") : "";

                // Conteo para resumen
                if ("Tardanza".equalsIgnoreCase(estadoStr)) {
                    totalTardanzas++;
                } else if ("Falta".equalsIgnoreCase(estadoStr)) {
                    totalFaltas++;
                } else {
                    totalPresentes++;
                }

                csv.append(idStr).append(";")
                   .append(estudianteStr).append(";")
                   .append(cursoStr).append(";")
                   .append(fechaStr).append(";")
                   .append(estadoStr).append(";")
                   .append(justificadaStr).append(";")
                   .append(obsStr).append("\n");
            }
        }

        // 5. Resumen estadístico al final del reporte
        int totalRegistros = asistencias != null ? asistencias.size() : 0;
        double porcentajeAsistencia = totalRegistros > 0 ? ((double) totalPresentes / totalRegistros) * 100.0 : 0.0;

        csv.append("\n");
        csv.append("RESUMEN DE ASISTENCIA\n");
        csv.append("Total de Registros: ;").append(totalRegistros).append("\n");
        csv.append("Presentes: ;").append(totalPresentes).append("\n");
        csv.append("Tardanzas: ;").append(totalTardanzas).append("\n");
        csv.append("Faltas: ;").append(totalFaltas).append("\n");
        csv.append("Porcentaje de Asistencia: ;").append(String.format(Locale.US, "%.2f%%", porcentajeAsistencia)).append("\n");

        return csv.toString();
    }

    /**
     * Adaptador personalizado para mostrar los registros de asistencia en el ListView.
     */
    private class AsistenciaAdapter extends ArrayAdapter<Asistencia> {

        public AsistenciaAdapter(List<Asistencia> asistencias) {
            super(AsistenciasActivity.this, 0, asistencias);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_asistencia, parent, false);
            }

            Asistencia asistencia = getItem(position);

            if (asistencia != null) {
                TextView tvEstudianteNombre = convertView.findViewById(R.id.tvEstudianteNombre);
                TextView tvCursoFecha = convertView.findViewById(R.id.tvCursoFecha);
                TextView tvEstado = convertView.findViewById(R.id.tvEstado);
                TextView tvTagJustificada = convertView.findViewById(R.id.tvTagJustificada);
                TextView tvObservacion = convertView.findViewById(R.id.tvObservacion);

                tvEstudianteNombre.setText(asistencia.getEstudianteNombre());
                tvCursoFecha.setText("Curso: " + asistencia.getCursoNombre() + " | Fecha: " + asistencia.getFecha());

                // Configurar Estado de la Asistencia con Badges de Fondo y Texto Contrastado
                String estado = asistencia.getEstado() != null ? asistencia.getEstado() : "Presente";
                tvEstado.setText(estado.toUpperCase(Locale.getDefault()));

                if ("Tardanza".equalsIgnoreCase(estado)) {
                    tvEstado.setBackgroundResource(R.drawable.bg_badge_tardanza);
                    tvEstado.setTextColor(androidx.core.content.ContextCompat.getColor(AsistenciasActivity.this, R.color.badge_tardanza_text));
                } else if ("Falta".equalsIgnoreCase(estado)) {
                    tvEstado.setBackgroundResource(R.drawable.bg_badge_falta);
                    tvEstado.setTextColor(androidx.core.content.ContextCompat.getColor(AsistenciasActivity.this, R.color.badge_falta_text));
                } else {
                    tvEstado.setBackgroundResource(R.drawable.bg_badge_presente);
                    tvEstado.setTextColor(androidx.core.content.ContextCompat.getColor(AsistenciasActivity.this, R.color.badge_presente_text));
                }

                // Tag Justificada
                if (asistencia.getJustificada() == 1) {
                    tvTagJustificada.setVisibility(View.VISIBLE);
                } else {
                    tvTagJustificada.setVisibility(View.GONE);
                }

                // Observación
                if (asistencia.getObservacion() != null && !asistencia.getObservacion().trim().isEmpty()) {
                    tvObservacion.setText("Obs: " + asistencia.getObservacion());
                    tvObservacion.setVisibility(View.VISIBLE);
                } else {
                    tvObservacion.setVisibility(View.GONE);
                }

                // Resaltar elemento seleccionado
                if (asistencia.getId() == idAsistenciaSeleccionada) {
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

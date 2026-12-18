package com.alef.asistemnb;

import android.content.DialogInterface;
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
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.alef.asistemnb.database.DatabaseHelper;
import com.alef.asistemnb.model.Curso;

import java.util.ArrayList;
import java.util.List;

/**
 * Módulo CRUD completo de Gestión de Unidades Didácticas (Cursos) para la aplicación AsisteMNB.
 * Permite registrar, modificar, eliminar, buscar y listar los cursos en la base de datos SQLite.
 */
public class CursosActivity extends AppCompatActivity {

    private ImageButton ibVolver;

    // Componentes del Formulario
    private EditText etNombreCurso;
    private EditText etCodigoCurso;
    private EditText etDocente;
    private Spinner spSemestre;
    private CheckBox cbRequiereLab;

    // Botones de Acciones CRUD
    private Button btnGuardar;
    private Button btnActualizar;
    private Button btnEliminar;
    private Button btnLimpiar;

    // Barra de Búsqueda y ListView
    private EditText etBuscar;
    private ImageButton ibBuscar;
    private ImageButton ibLimpiarBusqueda;
    private ListView lvCursos;

    // Helper y variables de control
    private DatabaseHelper databaseHelper;
    private List<Curso> listaCursos;
    private CursoAdapter adapter;
    private int idCursoSeleccionado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cursos);

        // Inicializar Helper de Base de Datos
        databaseHelper = new DatabaseHelper(this);
        listaCursos = new ArrayList<>();

        // Vincular vistas de la interfaz
        ibVolver = findViewById(R.id.ibVolver);

        etNombreCurso = findViewById(R.id.etNombreCurso);
        etCodigoCurso = findViewById(R.id.etCodigoCurso);
        etDocente = findViewById(R.id.etDocente);
        spSemestre = findViewById(R.id.spSemestre);
        cbRequiereLab = findViewById(R.id.cbRequiereLab);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnLimpiar = findViewById(R.id.btnLimpiar);

        etBuscar = findViewById(R.id.etBuscar);
        ibBuscar = findViewById(R.id.ibBuscar);
        ibLimpiarBusqueda = findViewById(R.id.ibLimpiarBusqueda);
        lvCursos = findViewById(R.id.lvCursos);

        View emptyViewCur = findViewById(R.id.layoutEmptyState);
        if (emptyViewCur != null) {
            lvCursos.setEmptyView(emptyViewCur);
        }

        // Configurar botón Volver
        ibVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Configurar acciones de botones CRUD
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarCurso();
            }
        });

        btnActualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                actualizarCurso();
            }
        });

        btnEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmarEliminarCurso();
            }
        });

        btnLimpiar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                limpiarFormulario();
            }
        });

        // Configurar botones de búsqueda
        ibBuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buscarCursos();
            }
        });

        ibLimpiarBusqueda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etBuscar.setText("");
                cargarCursos();
            }
        });

        // Evento de selección de un ítem en el ListView
        lvCursos.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Curso curso = listaCursos.get(position);
                idCursoSeleccionado = curso.getId();

                // Cargar datos en el formulario
                etNombreCurso.setText(curso.getNombreCurso());
                etCodigoCurso.setText(curso.getCodigoCurso());
                etDocente.setText(curso.getDocente());

                // Seleccionar semestre en el Spinner
                String[] semestres = getResources().getStringArray(R.array.semestres_array);
                for (int i = 0; i < semestres.length; i++) {
                    if (semestres[i].equalsIgnoreCase(curso.getSemestre())) {
                        spSemestre.setSelection(i);
                        break;
                    }
                }

                // Configurar CheckBox de laboratorio
                cbRequiereLab.setChecked(curso.getRequiereLab() == 1);

                // Notificar al adaptador para refrescar selección visual
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }

                Toast.makeText(CursosActivity.this, "Unidad didáctica seleccionada", Toast.LENGTH_SHORT).show();
            }
        });

        // Cargar lista inicial de cursos
        cargarCursos();
    }

    /**
     * Carga todas las unidades didácticas desde la base de datos y las muestra en el ListView.
     */
    private void cargarCursos() {
        listaCursos = databaseHelper.obtenerTodosCursos();
        adapter = new CursoAdapter(listaCursos);
        lvCursos.setAdapter(adapter);
    }

    /**
     * Inserta una nueva unidad didáctica en la base de datos con validación de campos.
     */
    private void guardarCurso() {
        String nombreCurso = etNombreCurso.getText().toString().trim();
        String codigoCurso = etCodigoCurso.getText().toString().trim();
        String docente = etDocente.getText().toString().trim();
        String semestre = spSemestre.getSelectedItem().toString();
        int requiereLab = cbRequiereLab.isChecked() ? 1 : 0;

        // Validaciones
        if (nombreCurso.isEmpty() || codigoCurso.isEmpty() || docente.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        Curso nuevoCurso = new Curso(nombreCurso, codigoCurso, docente, semestre, requiereLab);
        boolean exito = databaseHelper.insertarCurso(nuevoCurso);

        if (exito) {
            Toast.makeText(this, "Unidad didáctica guardada correctamente", Toast.LENGTH_SHORT).show();
            limpiarFormulario();
            cargarCursos();
        } else {
            Toast.makeText(this, "Error al guardar la unidad didáctica", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Actualiza la unidad didáctica seleccionada en la base de datos SQLite.
     */
    private void actualizarCurso() {
        if (idCursoSeleccionado == -1) {
            Toast.makeText(this, "Seleccione una unidad didáctica de la lista para actualizar", Toast.LENGTH_SHORT).show();
            return;
        }

        String nombreCurso = etNombreCurso.getText().toString().trim();
        String codigoCurso = etCodigoCurso.getText().toString().trim();
        String docente = etDocente.getText().toString().trim();
        String semestre = spSemestre.getSelectedItem().toString();
        int requiereLab = cbRequiereLab.isChecked() ? 1 : 0;

        // Validaciones
        if (nombreCurso.isEmpty() || codigoCurso.isEmpty() || docente.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        Curso curso = new Curso(idCursoSeleccionado, nombreCurso, codigoCurso, docente, semestre, requiereLab);
        boolean exito = databaseHelper.actualizarCurso(curso);

        if (exito) {
            Toast.makeText(this, "Unidad didáctica actualizada correctamente", Toast.LENGTH_SHORT).show();
            limpiarFormulario();
            cargarCursos();
        } else {
            Toast.makeText(this, "Error al actualizar la unidad didáctica", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Muestra un diálogo de confirmación AlertDialog antes de eliminar una unidad didáctica.
     */
    private void confirmarEliminarCurso() {
        if (idCursoSeleccionado == -1) {
            Toast.makeText(this, "Seleccione una unidad didáctica de la lista para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Está seguro de eliminar esta unidad didáctica?")
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        boolean exito = databaseHelper.eliminarCurso(idCursoSeleccionado);
                        if (exito) {
                            Toast.makeText(CursosActivity.this, "Unidad didáctica eliminada correctamente", Toast.LENGTH_SHORT).show();
                            limpiarFormulario();
                            cargarCursos();
                        } else {
                            Toast.makeText(CursosActivity.this, "Error al eliminar la unidad didáctica", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Filtra la lista de cursos por coincidencia de texto en el nombre del curso o docente.
     */
    private void buscarCursos() {
        String texto = etBuscar.getText().toString().trim();
        if (texto.isEmpty()) {
            Toast.makeText(this, "Ingrese un nombre de curso o docente para buscar", Toast.LENGTH_SHORT).show();
            cargarCursos();
            return;
        }

        listaCursos = databaseHelper.buscarCursos(texto);
        if (listaCursos.isEmpty()) {
            Toast.makeText(this, "No se encontraron unidades didácticas", Toast.LENGTH_SHORT).show();
        }

        adapter = new CursoAdapter(listaCursos);
        lvCursos.setAdapter(adapter);
    }

    /**
     * Restablece los campos del formulario y deselecciona el ítem actual.
     */
    private void limpiarFormulario() {
        idCursoSeleccionado = -1;
        etNombreCurso.setText("");
        etCodigoCurso.setText("");
        etDocente.setText("");
        spSemestre.setSelection(0);
        cbRequiereLab.setChecked(false);
        etNombreCurso.requestFocus();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    /**
     * Adaptador personalizado para mostrar los cursos en el ListView.
     */
    private class CursoAdapter extends ArrayAdapter<Curso> {

        public CursoAdapter(List<Curso> cursos) {
            super(CursosActivity.this, 0, cursos);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_curso, parent, false);
            }

            Curso curso = getItem(position);

            if (curso != null) {
                TextView tvNombreCurso = convertView.findViewById(R.id.tvNombreCurso);
                TextView tvCodigoSemestre = convertView.findViewById(R.id.tvCodigoSemestre);
                TextView tvDocente = convertView.findViewById(R.id.tvDocente);
                TextView tvTagLab = convertView.findViewById(R.id.tvTagLab);

                tvNombreCurso.setText(curso.getNombreCurso());
                tvCodigoSemestre.setText("Cód: " + curso.getCodigoCurso() + " | " + curso.getSemestre());
                tvDocente.setText("Docente: " + curso.getDocente());

                if (curso.getRequiereLab() == 1) {
                    tvTagLab.setVisibility(View.VISIBLE);
                } else {
                    tvTagLab.setVisibility(View.GONE);
                }

                // Resaltar elemento seleccionado
                if (curso.getId() == idCursoSeleccionado) {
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

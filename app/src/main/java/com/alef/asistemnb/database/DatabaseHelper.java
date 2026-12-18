package com.alef.asistemnb.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.alef.asistemnb.model.Asistencia;
import com.alef.asistemnb.model.Curso;
import com.alef.asistemnb.model.Estudiante;
import com.alef.asistemnb.model.Usuario;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase gestora de la base de datos SQLite para la aplicación AsisteMNB.
 * Administra la creación, actualización y operaciones CRUD para los módulos de
 * usuarios, estudiantes, cursos y asistencias del IESTP Manuel Núñez Butrón.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Nombre y versión de la base de datos
    private static final String DATABASE_NAME = "asistencia_mnb.db";
    private static final int DATABASE_VERSION = 1;

    // Tabla Usuarios
    public static final String TABLE_USUARIOS = "usuarios";
    public static final String COL_USUARIO_ID = "id";
    public static final String COL_USUARIO_NOMBRE = "nombre";
    public static final String COL_USUARIO_CORREO = "correo";
    public static final String COL_USUARIO_USUARIO = "usuario";
    public static final String COL_USUARIO_PASSWORD = "password";

    // Tabla Estudiantes
    public static final String TABLE_ESTUDIANTES = "estudiantes";
    public static final String COL_ESTUDIANTE_ID = "id";
    public static final String COL_ESTUDIANTE_NOMBRE = "nombre";
    public static final String COL_ESTUDIANTE_DNI = "dni";
    public static final String COL_ESTUDIANTE_CODIGO = "codigo";
    public static final String COL_ESTUDIANTE_SEMESTRE = "semestre";
    public static final String COL_ESTUDIANTE_TURNO = "turno";
    public static final String COL_ESTUDIANTE_ES_DELEGADO = "es_delegado";

    // Tabla Cursos
    public static final String TABLE_CURSOS = "cursos";
    public static final String COL_CURSO_ID = "id";
    public static final String COL_CURSO_NOMBRE = "nombre_curso";
    public static final String COL_CURSO_CODIGO = "codigo_curso";
    public static final String COL_CURSO_DOCENTE = "docente";
    public static final String COL_CURSO_SEMESTRE = "semestre";
    public static final String COL_CURSO_REQUIERE_LAB = "requiere_lab";

    // Tabla Asistencias
    public static final String TABLE_ASISTENCIAS = "asistencias";
    public static final String COL_ASISTENCIA_ID = "id";
    public static final String COL_ASISTENCIA_ESTUDIANTE_NOMBRE = "estudiante_nombre";
    public static final String COL_ASISTENCIA_CURSO_NOMBRE = "curso_nombre";
    public static final String COL_ASISTENCIA_FECHA = "fecha";
    public static final String COL_ASISTENCIA_ESTADO = "estado";
    public static final String COL_ASISTENCIA_JUSTIFICADA = "justificada";
    public static final String COL_ASISTENCIA_OBSERVACION = "observacion";

    /**
     * Constructor de DatabaseHelper.
     *
     * @param context Contexto de la aplicación.
     */
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Sentencia SQL para crear la tabla de usuarios
        String CREATE_TABLE_USUARIOS = "CREATE TABLE " + TABLE_USUARIOS + " ("
                + COL_USUARIO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USUARIO_NOMBRE + " TEXT, "
                + COL_USUARIO_CORREO + " TEXT, "
                + COL_USUARIO_USUARIO + " TEXT UNIQUE, "
                + COL_USUARIO_PASSWORD + " TEXT)";

        // Sentencia SQL para crear la tabla de estudiantes
        String CREATE_TABLE_ESTUDIANTES = "CREATE TABLE " + TABLE_ESTUDIANTES + " ("
                + COL_ESTUDIANTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ESTUDIANTE_NOMBRE + " TEXT, "
                + COL_ESTUDIANTE_DNI + " TEXT, "
                + COL_ESTUDIANTE_CODIGO + " TEXT, "
                + COL_ESTUDIANTE_SEMESTRE + " TEXT, "
                + COL_ESTUDIANTE_TURNO + " TEXT, "
                + COL_ESTUDIANTE_ES_DELEGADO + " INTEGER)";

        // Sentencia SQL para crear la tabla de cursos
        String CREATE_TABLE_CURSOS = "CREATE TABLE " + TABLE_CURSOS + " ("
                + COL_CURSO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CURSO_NOMBRE + " TEXT, "
                + COL_CURSO_CODIGO + " TEXT, "
                + COL_CURSO_DOCENTE + " TEXT, "
                + COL_CURSO_SEMESTRE + " TEXT, "
                + COL_CURSO_REQUIERE_LAB + " INTEGER)";

        // Sentencia SQL para crear la tabla de asistencias
        String CREATE_TABLE_ASISTENCIAS = "CREATE TABLE " + TABLE_ASISTENCIAS + " ("
                + COL_ASISTENCIA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ASISTENCIA_ESTUDIANTE_NOMBRE + " TEXT, "
                + COL_ASISTENCIA_CURSO_NOMBRE + " TEXT, "
                + COL_ASISTENCIA_FECHA + " TEXT, "
                + COL_ASISTENCIA_ESTADO + " TEXT, "
                + COL_ASISTENCIA_JUSTIFICADA + " INTEGER, "
                + COL_ASISTENCIA_OBSERVACION + " TEXT)";

        // Ejecutar la creación de las 4 tablas
        db.execSQL(CREATE_TABLE_USUARIOS);
        db.execSQL(CREATE_TABLE_ESTUDIANTES);
        db.execSQL(CREATE_TABLE_CURSOS);
        db.execSQL(CREATE_TABLE_ASISTENCIAS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Eliminar tablas antiguas si existen y volver a crearlas
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USUARIOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ESTUDIANTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CURSOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ASISTENCIAS);
        onCreate(db);
    }

    // =========================================================================
    // MÉTODOS DE GESTIÓN DE USUARIOS Y AUTENTICACIÓN
    // =========================================================================

    /**
     * Registra un nuevo usuario en la base de datos.
     *
     * @param usuario Objeto Usuario con los datos a insertar.
     * @return true si el registro fue exitoso, false en caso contrario.
     */
    public boolean registrarUsuario(Usuario usuario) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USUARIO_NOMBRE, usuario.getNombre());
        values.put(COL_USUARIO_CORREO, usuario.getCorreo());
        values.put(COL_USUARIO_USUARIO, usuario.getUsuario());
        values.put(COL_USUARIO_PASSWORD, usuario.getPassword());

        long result = db.insert(TABLE_USUARIOS, null, values);
        return result != -1;
    }

    /**
     * Verifica si un nombre de usuario ya existe en la base de datos.
     *
     * @param usuario Nombre de usuario a comprobar.
     * @return true si el usuario ya existe, false de lo contrario.
     */
    public boolean verificarUsuarioExiste(String usuario) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_USUARIO_ID + " FROM " + TABLE_USUARIOS + " WHERE " + COL_USUARIO_USUARIO + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{usuario});
        boolean existe = cursor.getCount() > 0;
        cursor.close();
        return existe;
    }

    /**
     * Valida las credenciales de un usuario para iniciar sesión.
     *
     * @param usuario  Nombre de usuario ingresado.
     * @param password Contraseña ingresada.
     * @return true si las credenciales coinciden, false si son incorrectas.
     */
    public boolean validarLogin(String usuario, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_USUARIO_ID + " FROM " + TABLE_USUARIOS + " WHERE " + COL_USUARIO_USUARIO + " = ? AND " + COL_USUARIO_PASSWORD + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{usuario, password});
        boolean valido = cursor.getCount() > 0;
        cursor.close();
        return valido;
    }

    // =========================================================================
    // MÉTODOS CRUD DE ESTUDIANTES
    // =========================================================================

    /**
     * Inserta un nuevo estudiante en la base de datos aplicando trim() en DNI y código.
     *
     * @param estudiante Objeto Estudiante con la información.
     * @return true si se insertó correctamente, false de lo contrario.
     */
    public boolean insertarEstudiante(Estudiante estudiante) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ESTUDIANTE_NOMBRE, estudiante.getNombre() != null ? estudiante.getNombre().trim() : "");
        values.put(COL_ESTUDIANTE_DNI, estudiante.getDni() != null ? estudiante.getDni().trim() : "");
        values.put(COL_ESTUDIANTE_CODIGO, estudiante.getCodigo() != null ? estudiante.getCodigo().trim() : "");
        values.put(COL_ESTUDIANTE_SEMESTRE, estudiante.getSemestre() != null ? estudiante.getSemestre().trim() : "");
        values.put(COL_ESTUDIANTE_TURNO, estudiante.getTurno() != null ? estudiante.getTurno().trim() : "");
        values.put(COL_ESTUDIANTE_ES_DELEGADO, estudiante.getEsDelegado());

        long result = db.insert(TABLE_ESTUDIANTES, null, values);
        return result != -1;
    }

    /**
     * Obtiene la lista completa de todos los estudiantes registrados.
     *
     * @return Lista de objetos Estudiante.
     */
    public List<Estudiante> obtenerTodosEstudiantes() {
        List<Estudiante> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_ESTUDIANTES + " ORDER BY " + COL_ESTUDIANTE_NOMBRE + " ASC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Estudiante est = new Estudiante();
                est.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_ID)));
                est.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_NOMBRE)));
                est.setDni(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_DNI)));
                est.setCodigo(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_CODIGO)));
                est.setSemestre(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_SEMESTRE)));
                est.setTurno(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_TURNO)));
                est.setEsDelegado(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_ES_DELEGADO)));
                lista.add(est);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    /**
     * Actualiza la información de un estudiante existente aplicando trim() en DNI y código.
     *
     * @param estudiante Objeto Estudiante con los datos actualizados.
     * @return true si la actualización fue exitosa, false de lo contrario.
     */
    public boolean actualizarEstudiante(Estudiante estudiante) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ESTUDIANTE_NOMBRE, estudiante.getNombre() != null ? estudiante.getNombre().trim() : "");
        values.put(COL_ESTUDIANTE_DNI, estudiante.getDni() != null ? estudiante.getDni().trim() : "");
        values.put(COL_ESTUDIANTE_CODIGO, estudiante.getCodigo() != null ? estudiante.getCodigo().trim() : "");
        values.put(COL_ESTUDIANTE_SEMESTRE, estudiante.getSemestre() != null ? estudiante.getSemestre().trim() : "");
        values.put(COL_ESTUDIANTE_TURNO, estudiante.getTurno() != null ? estudiante.getTurno().trim() : "");
        values.put(COL_ESTUDIANTE_ES_DELEGADO, estudiante.getEsDelegado());

        int result = db.update(TABLE_ESTUDIANTES, values, COL_ESTUDIANTE_ID + " = ?", new String[]{String.valueOf(estudiante.getId())});
        return result > 0;
    }

    /**
     * Elimina un estudiante de la base de datos por su ID.
     *
     * @param id Identificador único del estudiante.
     * @return true si la eliminación fue exitosa, false de lo contrario.
     */
    public boolean eliminarEstudiante(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_ESTUDIANTES, COL_ESTUDIANTE_ID + " = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    /**
     * Busca y filtra estudiantes por coincidencia de texto en nombre, DNI, código, semestre o turno.
     *
     * @param texto Texto de búsqueda.
     * @return Lista de estudiantes filtrados.
     */
    public List<Estudiante> buscarEstudiantes(String texto) {
        List<Estudiante> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_ESTUDIANTES + " WHERE "
                + COL_ESTUDIANTE_NOMBRE + " LIKE ? OR "
                + COL_ESTUDIANTE_DNI + " LIKE ? OR "
                + COL_ESTUDIANTE_CODIGO + " LIKE ? OR "
                + COL_ESTUDIANTE_SEMESTRE + " LIKE ? OR "
                + COL_ESTUDIANTE_TURNO + " LIKE ? ORDER BY " + COL_ESTUDIANTE_NOMBRE + " ASC";
        String searchPattern = "%" + texto + "%";
        String[] args = new String[]{searchPattern, searchPattern, searchPattern, searchPattern, searchPattern};

        Cursor cursor = db.rawQuery(query, args);
        if (cursor.moveToFirst()) {
            do {
                Estudiante est = new Estudiante();
                est.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_ID)));
                est.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_NOMBRE)));
                est.setDni(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_DNI)));
                est.setCodigo(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_CODIGO)));
                est.setSemestre(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_SEMESTRE)));
                est.setTurno(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_TURNO)));
                est.setEsDelegado(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_ES_DELEGADO)));
                lista.add(est);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    /**
     * Busca un estudiante en la base de datos a partir del contenido de un código QR o código de barras.
     * Extrae sólo la sección primaria numérica/código (lo que está antes del primer guion "-"), aplica trim()
     * y ejecuta una consulta SQL parametrizada limpia buscando por código o DNI.
     *
     * Ejemplos de formatos soportados:
     * - "75755383-DESARROLLO DE SISTEMAS DE INFORMACIÓN-2026" -> "75755383"
     * - "75755383" -> "75755383"
     * - "DNI:75755383" -> "75755383"
     *
     * @param qrContent Texto escaneado del lector.
     * @return Objeto Estudiante si es encontrado en la tabla estudiantes, o null si no existe.
     */
    public Estudiante buscarEstudiantePorQr(String qrContent) {
        if (qrContent == null || qrContent.trim().isEmpty()) {
            return null;
        }

        String limpio = qrContent.trim();

        // 1. Extraer sólo el contenido antes del primer guion (-)
        if (limpio.contains("-")) {
            limpio = limpio.split("-")[0].trim();
        }

        // 2. Limpiar prefijos comunes como DNI: o COD:
        if (limpio.toUpperCase().startsWith("DNI:")) {
            limpio = limpio.substring(4).trim();
        } else if (limpio.toUpperCase().startsWith("COD:")) {
            limpio = limpio.substring(4).trim();
        } else if (limpio.toUpperCase().startsWith("DNI ")) {
            limpio = limpio.substring(4).trim();
        } else if (limpio.toUpperCase().startsWith("CODIGO:")) {
            limpio = limpio.substring(7).trim();
        }

        // 3. Consulta parametrizada buscando por codigo = ? o dni = ? (con TRIM)
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_ESTUDIANTES + " WHERE "
                + COL_ESTUDIANTE_CODIGO + " = ? OR "
                + COL_ESTUDIANTE_DNI + " = ? OR "
                + "TRIM(" + COL_ESTUDIANTE_CODIGO + ") = ? OR "
                + "TRIM(" + COL_ESTUDIANTE_DNI + ") = ? LIMIT 1";

        String[] args = new String[]{limpio, limpio, limpio, limpio};

        Cursor cursor = db.rawQuery(query, args);
        Estudiante est = null;
        if (cursor.moveToFirst()) {
            est = new Estudiante();
            est.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_ID)));
            est.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_NOMBRE)));
            est.setDni(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_DNI)));
            est.setCodigo(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_CODIGO)));
            est.setSemestre(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_SEMESTRE)));
            est.setTurno(cursor.getString(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_TURNO)));
            est.setEsDelegado(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ESTUDIANTE_ES_DELEGADO)));
        }
        cursor.close();
        return est;
    }

    /**
     * Alias del método de búsqueda para legibilidad semántica.
     */
    public Estudiante buscarEstudiantePorCodigo(String codigo) {
        return buscarEstudiantePorQr(codigo);
    }

    // =========================================================================
    // MÉTODOS CRUD DE CURSOS
    // =========================================================================

    /**
     * Inserta un nuevo curso en la base de datos.
     *
     * @param curso Objeto Curso con los datos.
     * @return true si se insertó con éxito, false de lo contrario.
     */
    public boolean insertarCurso(Curso curso) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CURSO_NOMBRE, curso.getNombreCurso());
        values.put(COL_CURSO_CODIGO, curso.getCodigoCurso());
        values.put(COL_CURSO_DOCENTE, curso.getDocente());
        values.put(COL_CURSO_SEMESTRE, curso.getSemestre());
        values.put(COL_CURSO_REQUIERE_LAB, curso.getRequiereLab());

        long result = db.insert(TABLE_CURSOS, null, values);
        return result != -1;
    }

    /**
     * Obtiene la lista completa de todos los cursos registrados.
     *
     * @return Lista de objetos Curso.
     */
    public List<Curso> obtenerTodosCursos() {
        List<Curso> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_CURSOS + " ORDER BY " + COL_CURSO_NOMBRE + " ASC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Curso c = new Curso();
                c.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CURSO_ID)));
                c.setNombreCurso(cursor.getString(cursor.getColumnIndexOrThrow(COL_CURSO_NOMBRE)));
                c.setCodigoCurso(cursor.getString(cursor.getColumnIndexOrThrow(COL_CURSO_CODIGO)));
                c.setDocente(cursor.getString(cursor.getColumnIndexOrThrow(COL_CURSO_DOCENTE)));
                c.setSemestre(cursor.getString(cursor.getColumnIndexOrThrow(COL_CURSO_SEMESTRE)));
                c.setRequiereLab(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CURSO_REQUIERE_LAB)));
                lista.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    /**
     * Actualiza la información de un curso existente.
     *
     * @param curso Objeto Curso con la información actualizada.
     * @return true si la actualización fue exitosa, false de lo contrario.
     */
    public boolean actualizarCurso(Curso curso) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CURSO_NOMBRE, curso.getNombreCurso());
        values.put(COL_CURSO_CODIGO, curso.getCodigoCurso());
        values.put(COL_CURSO_DOCENTE, curso.getDocente());
        values.put(COL_CURSO_SEMESTRE, curso.getSemestre());
        values.put(COL_CURSO_REQUIERE_LAB, curso.getRequiereLab());

        int result = db.update(TABLE_CURSOS, values, COL_CURSO_ID + " = ?", new String[]{String.valueOf(curso.getId())});
        return result > 0;
    }

    /**
     * Elimina un curso de la base de datos por su ID.
     *
     * @param id Identificador del curso.
     * @return true si fue eliminado correctamente, false de lo contrario.
     */
    public boolean eliminarCurso(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_CURSOS, COL_CURSO_ID + " = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    /**
     * Busca y filtra cursos por coincidencia de texto en nombre del curso, código, docente o semestre.
     *
     * @param texto Texto de búsqueda.
     * @return Lista de cursos filtrados.
     */
    public List<Curso> buscarCursos(String texto) {
        List<Curso> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_CURSOS + " WHERE "
                + COL_CURSO_NOMBRE + " LIKE ? OR "
                + COL_CURSO_CODIGO + " LIKE ? OR "
                + COL_CURSO_DOCENTE + " LIKE ? OR "
                + COL_CURSO_SEMESTRE + " LIKE ? ORDER BY " + COL_CURSO_NOMBRE + " ASC";
        String searchPattern = "%" + texto + "%";
        String[] args = new String[]{searchPattern, searchPattern, searchPattern, searchPattern};

        Cursor cursor = db.rawQuery(query, args);
        if (cursor.moveToFirst()) {
            do {
                Curso c = new Curso();
                c.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CURSO_ID)));
                c.setNombreCurso(cursor.getString(cursor.getColumnIndexOrThrow(COL_CURSO_NOMBRE)));
                c.setCodigoCurso(cursor.getString(cursor.getColumnIndexOrThrow(COL_CURSO_CODIGO)));
                c.setDocente(cursor.getString(cursor.getColumnIndexOrThrow(COL_CURSO_DOCENTE)));
                c.setSemestre(cursor.getString(cursor.getColumnIndexOrThrow(COL_CURSO_SEMESTRE)));
                c.setRequiereLab(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CURSO_REQUIERE_LAB)));
                lista.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    // =========================================================================
    // MÉTODOS CRUD DE ASISTENCIAS
    // =========================================================================

    /**
     * Inserta un nuevo registro de asistencia en la base de datos.
     *
     * @param asistencia Objeto Asistencia con los datos del registro.
     * @return true si la inserción fue exitosa, false de lo contrario.
     */
    public boolean insertarAsistencia(Asistencia asistencia) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ASISTENCIA_ESTUDIANTE_NOMBRE, asistencia.getEstudianteNombre() != null ? asistencia.getEstudianteNombre().trim() : "");
        values.put(COL_ASISTENCIA_CURSO_NOMBRE, asistencia.getCursoNombre() != null ? asistencia.getCursoNombre().trim() : "");
        values.put(COL_ASISTENCIA_FECHA, asistencia.getFecha() != null ? asistencia.getFecha().trim() : "");
        values.put(COL_ASISTENCIA_ESTADO, asistencia.getEstado() != null ? asistencia.getEstado().trim() : "");
        values.put(COL_ASISTENCIA_JUSTIFICADA, asistencia.getJustificada());
        values.put(COL_ASISTENCIA_OBSERVACION, asistencia.getObservacion() != null ? asistencia.getObservacion().trim() : "");

        long result = db.insert(TABLE_ASISTENCIAS, null, values);
        return result != -1;
    }

    /**
     * Verifica si ya existe un registro de asistencia para un estudiante y fecha determinados.
     * Evita la duplicación al registrar la asistencia múltiples veces el mismo día.
     *
     * @param estudianteNombre Nombre completo del estudiante.
     * @param fecha            Fecha de la asistencia (formato dd/MM/yyyy).
     * @return true si ya existe una asistencia registrada ese día, false de lo contrario.
     */
    public boolean existeAsistenciaEnFecha(String estudianteNombre, String fecha) {
        if (estudianteNombre == null || fecha == null) return false;
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_ASISTENCIA_ID + " FROM " + TABLE_ASISTENCIAS
                + " WHERE TRIM(" + COL_ASISTENCIA_ESTUDIANTE_NOMBRE + ") = ? AND TRIM("
                + COL_ASISTENCIA_FECHA + ") = ? LIMIT 1";
        Cursor cursor = db.rawQuery(query, new String[]{estudianteNombre.trim(), fecha.trim()});
        boolean existe = cursor.getCount() > 0;
        cursor.close();
        return existe;
    }

    /**
     * Obtiene la lista completa de todos los registros de asistencia.
     *
     * @return Lista de objetos Asistencia.
     */
    public List<Asistencia> obtenerTodasAsistencias() {
        List<Asistencia> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_ASISTENCIAS + " ORDER BY " + COL_ASISTENCIA_FECHA + " DESC, " + COL_ASISTENCIA_ID + " DESC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Asistencia a = new Asistencia();
                a.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_ID)));
                a.setEstudianteNombre(cursor.getString(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_ESTUDIANTE_NOMBRE)));
                a.setCursoNombre(cursor.getString(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_CURSO_NOMBRE)));
                a.setFecha(cursor.getString(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_FECHA)));
                a.setEstado(cursor.getString(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_ESTADO)));
                a.setJustificada(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_JUSTIFICADA)));
                a.setObservacion(cursor.getString(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_OBSERVACION)));
                lista.add(a);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    /**
     * Actualiza un registro de asistencia existente.
     *
     * @param asistencia Objeto Asistencia con los datos actualizados.
     * @return true si la actualización fue exitosa, false de lo contrario.
     */
    public boolean actualizarAsistencia(Asistencia asistencia) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ASISTENCIA_ESTUDIANTE_NOMBRE, asistencia.getEstudianteNombre());
        values.put(COL_ASISTENCIA_CURSO_NOMBRE, asistencia.getCursoNombre());
        values.put(COL_ASISTENCIA_FECHA, asistencia.getFecha());
        values.put(COL_ASISTENCIA_ESTADO, asistencia.getEstado());
        values.put(COL_ASISTENCIA_JUSTIFICADA, asistencia.getJustificada());
        values.put(COL_ASISTENCIA_OBSERVACION, asistencia.getObservacion());

        int result = db.update(TABLE_ASISTENCIAS, values, COL_ASISTENCIA_ID + " = ?", new String[]{String.valueOf(asistencia.getId())});
        return result > 0;
    }

    /**
     * Elimina un registro de asistencia por su ID.
     *
     * @param id Identificador de la asistencia.
     * @return true si se eliminó con éxito, false de lo contrario.
     */
    public boolean eliminarAsistencia(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_ASISTENCIAS, COL_ASISTENCIA_ID + " = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    /**
     * Busca y filtra asistencias por coincidencia de texto en estudiante, curso, fecha, estado u observación.
     *
     * @param texto Texto de búsqueda.
     * @return Lista de asistencias filtradas.
     */
    public List<Asistencia> buscarAsistencias(String texto) {
        List<Asistencia> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_ASISTENCIAS + " WHERE "
                + COL_ASISTENCIA_ESTUDIANTE_NOMBRE + " LIKE ? OR "
                + COL_ASISTENCIA_CURSO_NOMBRE + " LIKE ? OR "
                + COL_ASISTENCIA_FECHA + " LIKE ? OR "
                + COL_ASISTENCIA_ESTADO + " LIKE ? OR "
                + COL_ASISTENCIA_OBSERVACION + " LIKE ? ORDER BY " + COL_ASISTENCIA_FECHA + " DESC";
        String searchPattern = "%" + texto + "%";
        String[] args = new String[]{searchPattern, searchPattern, searchPattern, searchPattern, searchPattern};

        Cursor cursor = db.rawQuery(query, args);
        if (cursor.moveToFirst()) {
            do {
                Asistencia a = new Asistencia();
                a.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_ID)));
                a.setEstudianteNombre(cursor.getString(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_ESTUDIANTE_NOMBRE)));
                a.setCursoNombre(cursor.getString(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_CURSO_NOMBRE)));
                a.setFecha(cursor.getString(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_FECHA)));
                a.setEstado(cursor.getString(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_ESTADO)));
                a.setJustificada(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_JUSTIFICADA)));
                a.setObservacion(cursor.getString(cursor.getColumnIndexOrThrow(COL_ASISTENCIA_OBSERVACION)));
                lista.add(a);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    // =========================================================================
    // MÉTODOS DE CONTEO Y CONSULTAS ADICIONALES
    // =========================================================================

    /**
     * Obtiene el conteo total de estudiantes registrados en la base de datos.
     *
     * @return Cantidad total de estudiantes.
     */
    public int obtenerTotalEstudiantes() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_ESTUDIANTES;
        Cursor cursor = db.rawQuery(query, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    /**
     * Obtiene el conteo total de cursos registrados en la base de datos.
     *
     * @return Cantidad total de cursos.
     */
    public int obtenerTotalCursos() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_CURSOS;
        Cursor cursor = db.rawQuery(query, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    /**
     * Obtiene el conteo total de asistencias registradas en la base de datos.
     *
     * @return Cantidad total de asistencias.
     */
    public int obtenerTotalAsistencias() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_ASISTENCIAS;
        Cursor cursor = db.rawQuery(query, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    /**
     * Obtiene una lista con los nombres de todos los cursos ordenados alfabéticamente.
     *
     * @return Lista de Strings con los nombres de los cursos.
     */
    public List<String> obtenerNombresCursos() {
        List<String> nombresCursos = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_CURSO_NOMBRE + " FROM " + TABLE_CURSOS + " ORDER BY " + COL_CURSO_NOMBRE + " ASC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                nombresCursos.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return nombresCursos;
    }
}

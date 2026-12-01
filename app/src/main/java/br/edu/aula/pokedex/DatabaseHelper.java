package br.edu.aula.pokedex;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Cria o banco SQLite e guarda as contas de usuário (nome + senha).
 * A senha NÃO é salva em texto puro: guardamos só o hash SHA-256 dela.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String NOME_BANCO = "pokedex.db";
    private static final int VERSAO_BANCO = 1;

    public static final String TABELA = "usuarios";
    public static final String COL_ID = "id";
    public static final String COL_NOME = "nome";
    public static final String COL_SENHA = "senha";

    private static final String SQL_CRIAR_TABELA =
            "CREATE TABLE " + TABELA + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_NOME + " TEXT NOT NULL UNIQUE, " +
                    COL_SENHA + " TEXT NOT NULL)";

    public DatabaseHelper(Context context) {
        super(context, NOME_BANCO, null, VERSAO_BANCO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CRIAR_TABELA);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int versaoAntiga, int versaoNova) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA);
        onCreate(db);
    }

    // ===================== CREATE =====================
    /** Cria uma conta. Devolve true se deu certo, false se o nome já existe. */
    public boolean cadastrar(String nome, String senha) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(COL_NOME, nome);
        valores.put(COL_SENHA, gerarHash(senha));
        return db.insert(TABELA, null, valores) != -1;
    }

    // ===================== READ =====================
    /** Verifica se já existe uma conta com esse nome. */
    public boolean nomeExiste(String nome) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABELA, new String[]{COL_ID},
                COL_NOME + " = ?", new String[]{nome}, null, null, null);
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close(); // SEMPRE feche o Cursor
        }
    }

    /** Confere nome e senha. Devolve true se existe uma conta com os dois. */
    public boolean autenticar(String nome, String senha) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABELA, new String[]{COL_ID},
                COL_NOME + " = ? AND " + COL_SENHA + " = ?",
                new String[]{nome, gerarHash(senha)}, null, null, null);
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    /** Transforma a senha em um hash SHA-256 (texto hexadecimal). */
    private static String gerarHash(String senha) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(senha.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}

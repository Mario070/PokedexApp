package br.edu.aula.pokedex;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Tela de criar conta (Java): só nome e senha, salvos no SQLite. */
public class CadastroActivity extends AppCompatActivity {

    private EditText edtNome;
    private EditText edtSenha;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cadastro);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        edtNome = findViewById(R.id.edtNome);
        edtSenha = findViewById(R.id.edtSenha);
        Button btnCadastrar = findViewById(R.id.btnCadastrar);
        TextView txtVoltarLogin = findViewById(R.id.txtVoltarLogin);

        btnCadastrar.setOnClickListener(v -> criarConta());
        txtVoltarLogin.setOnClickListener(v -> finish());
    }

    private void criarConta() {
        String nome = edtNome.getText().toString().trim();
        String senha = edtSenha.getText().toString();

        if (nome.isEmpty()) {
            edtNome.setError("Digite um nome");
            return;
        }
        if (senha.length() < 4) {
            edtSenha.setError("A senha deve ter pelo menos 4 caracteres");
            return;
        }
        if (db.nomeExiste(nome)) {
            edtNome.setError("Esse nome já está em uso");
            return;
        }

        if (db.cadastrar(nome, senha)) {
            Toast.makeText(this, "Conta criada! Faça login.", Toast.LENGTH_SHORT).show();
            finish(); // volta para o login
        } else {
            Toast.makeText(this, "Não foi possível criar a conta", Toast.LENGTH_SHORT).show();
        }
    }
}

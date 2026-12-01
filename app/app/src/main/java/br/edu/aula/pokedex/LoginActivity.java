package br.edu.aula.pokedex;

import android.content.Intent;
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

/** Tela de login (Java). Se der certo, abre a PokemonActivity (Kotlin). */
public class LoginActivity extends AppCompatActivity {

    private EditText edtNome;
    private EditText edtSenha;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        edtNome = findViewById(R.id.edtNome);
        edtSenha = findViewById(R.id.edtSenha);
        Button btnEntrar = findViewById(R.id.btnEntrar);
        TextView txtIrCadastro = findViewById(R.id.txtIrCadastro);

        btnEntrar.setOnClickListener(v -> fazerLogin());
        txtIrCadastro.setOnClickListener(v ->
                startActivity(new Intent(this, CadastroActivity.class)));
    }

    private void fazerLogin() {
        String nome = edtNome.getText().toString().trim();
        String senha = edtSenha.getText().toString();

        if (nome.isEmpty()) {
            edtNome.setError("Digite seu nome");
            return;
        }
        if (senha.isEmpty()) {
            edtSenha.setError("Digite sua senha");
            return;
        }

        if (db.autenticar(nome, senha)) {
            // Abre a tela Kotlin e envia o nome do usuário
            Intent intent = new Intent(this, PokemonActivity.class);
            intent.putExtra("nome", nome);
            startActivity(intent);
            finish(); // o botão "voltar" não retorna ao login
        } else {
            Toast.makeText(this, "Nome ou senha incorretos", Toast.LENGTH_SHORT).show();
        }
    }
}

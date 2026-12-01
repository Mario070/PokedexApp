package br.edu.aula.pokedex;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONException;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Tela de pesquisa de Pokémon. A rede roda em thread de fundo (como na aula de ViaCEP). */
public class PokemonActivity extends AppCompatActivity {

    private EditText edtNumero;
    private Button btnBuscar;
    private ProgressBar progresso;
    private ImageView imgPokemon;
    private TextView txtResultado;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handlerTela = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pokemon);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });

        edtNumero = findViewById(R.id.edtNumero);
        btnBuscar = findViewById(R.id.btnBuscar);
        progresso = findViewById(R.id.progresso);
        imgPokemon = findViewById(R.id.imgPokemon);
        txtResultado = findViewById(R.id.txtResultado);
        TextView txtBemVindo = findViewById(R.id.txtBemVindo);
        Button btnSair = findViewById(R.id.btnSair);

        // Nome enviado pela LoginActivity
        String nome = getIntent().getStringExtra("nome");
        if (nome == null) nome = "";
        txtBemVindo.setText(getString(R.string.bem_vindo, nome));

        btnBuscar.setOnClickListener(v -> buscarPokemon());
        btnSair.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void buscarPokemon() {
        String texto = edtNumero.getText().toString().trim();
        int numero;
        try {
            numero = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            edtNumero.setError("Digite o número do Pokémon");
            return;
        }
        if (numero < 1) {
            edtNumero.setError("Digite um número maior que zero");
            return;
        }

        mostrarCarregando(true);
        txtResultado.setText("");
        imgPokemon.setImageDrawable(null);

        final int numeroFinal = numero;

        // Tudo dentro desta lambda roda na thread de fundo
        executor.execute(() -> {
            Pokemon pokemon = null;
            Bitmap imagem = null;
            String erro = null;

            try {
                pokemon = PokeApiService.buscarPokemon(numeroFinal);
                if (pokemon.getSprite() != null) {
                    imagem = PokeApiService.baixarImagem(pokemon.getSprite());
                }
            } catch (PokeApiService.PokemonException e) {
                erro = e.getMessage();
            } catch (IOException e) {
                erro = "Falha de conexão. Verifique a internet.";
            } catch (JSONException e) {
                erro = "Resposta inválida do servidor.";
            }

            // Cópias que não mudam, para usar dentro da próxima lambda
            Pokemon pokemonFinal = pokemon;
            Bitmap imagemFinal = imagem;
            String erroFinal = erro;

            // Volta para a thread principal: só ela pode mexer na tela
            handlerTela.post(() -> {
                mostrarCarregando(false);
                if (erroFinal != null) {
                    txtResultado.setText(erroFinal);
                } else if (pokemonFinal != null) {
                    txtResultado.setText(pokemonFinal.formatado());
                    imgPokemon.setImageBitmap(imagemFinal);
                }
            });
        });
    }

    private void mostrarCarregando(boolean carregando) {
        progresso.setVisibility(carregando ? View.VISIBLE : View.GONE);
        btnBuscar.setEnabled(!carregando);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}

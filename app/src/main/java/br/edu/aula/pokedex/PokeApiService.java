package br.edu.aula.pokedex;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Faz a requisição GET na PokéAPI (https://pokeapi.co) e transforma o JSON
 * em um objeto Pokemon. Mesma estrutura do ViaCepService da aula.
 */
public class PokeApiService {

    private static final String URL_BASE = "https://pokeapi.co/api/v2/pokemon/";

    /** Erro "de negócio" (ex.: Pokémon não encontrado), separado dos erros de rede. */
    public static class PokemonException extends Exception {
        public PokemonException(String mensagem) {
            super(mensagem);
        }
    }

    public static Pokemon buscarPokemon(int numero)
            throws IOException, JSONException, PokemonException {

        URL url = new URL(URL_BASE + numero + "/");
        HttpURLConnection conexao = (HttpURLConnection) url.openConnection();
        try {
            conexao.setRequestMethod("GET");
            conexao.setRequestProperty("Accept", "application/json");
            conexao.setConnectTimeout(10000);
            conexao.setReadTimeout(10000);

            int status = conexao.getResponseCode();
            if (status == HttpURLConnection.HTTP_NOT_FOUND) {
                throw new PokemonException("Pokémon não encontrado");
            }
            if (status != HttpURLConnection.HTTP_OK) {
                throw new PokemonException("Erro no servidor (código " + status + ")");
            }

            String corpo = lerCorpo(conexao.getInputStream());
            JSONObject json = new JSONObject(corpo);

            // "types" é uma lista: [ { "type": { "name": "grass" } }, ... ]
            JSONArray tiposJson = json.getJSONArray("types");
            List<String> tipos = new ArrayList<>();
            for (int i = 0; i < tiposJson.length(); i++) {
                tipos.add(tiposJson.getJSONObject(i)
                        .getJSONObject("type")
                        .getString("name"));
            }

            // A imagem pode vir null no JSON
            JSONObject sprites = json.getJSONObject("sprites");
            String sprite = sprites.isNull("front_default")
                    ? null
                    : sprites.getString("front_default");

            return new Pokemon(
                    json.getInt("id"),
                    json.getString("name"),
                    tipos,
                    json.getInt("height") / 10.0,  // vem em decímetros
                    json.getInt("weight") / 10.0,  // vem em hectogramas
                    sprite);
        } finally {
            conexao.disconnect();
        }
    }

    /** Baixa a imagem do Pokémon. Devolve null se falhar (o app segue sem a imagem). */
    public static Bitmap baixarImagem(String endereco) {
        HttpURLConnection conexao = null;
        try {
            conexao = (HttpURLConnection) new URL(endereco).openConnection();
            conexao.setConnectTimeout(10000);
            conexao.setReadTimeout(10000);
            return BitmapFactory.decodeStream(conexao.getInputStream());
        } catch (IOException e) {
            return null;
        } finally {
            if (conexao != null) conexao.disconnect();
        }
    }

    private static String lerCorpo(InputStream entrada) throws IOException {
        StringBuilder texto = new StringBuilder();
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                texto.append(linha);
            }
        }
        return texto.toString();
    }
}

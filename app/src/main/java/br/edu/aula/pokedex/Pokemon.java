package br.edu.aula.pokedex;

import java.util.List;
import java.util.Locale;

/** Classe modelo: guarda os dados de um Pokémon (igual ao Endereco da aula de ViaCEP). */
public class Pokemon {

    private final int id;
    private final String nome;
    private final List<String> tipos;
    private final double alturaM;
    private final double pesoKg;
    private final String sprite; // URL da imagem (pode ser null)

    public Pokemon(int id, String nome, List<String> tipos,
                   double alturaM, double pesoKg, String sprite) {
        this.id = id;
        this.nome = nome;
        this.tipos = tipos;
        this.alturaM = alturaM;
        this.pesoKg = pesoKg;
        this.sprite = sprite;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public List<String> getTipos() { return tipos; }
    public double getAlturaM() { return alturaM; }
    public double getPesoKg() { return pesoKg; }
    public String getSprite() { return sprite; }

    /** Monta o texto que vai para a tela. */
    public String formatado() {
        String nomeBonito = nome.substring(0, 1).toUpperCase() + nome.substring(1);
        return "#" + id + "  " + nomeBonito + "\n"
                + "Tipo: " + String.join(", ", tipos) + "\n"
                + String.format(Locale.getDefault(), "Altura: %.1f m", alturaM) + "\n"
                + String.format(Locale.getDefault(), "Peso: %.1f kg", pesoKg);
    }
}

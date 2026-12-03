package br.com.snackattack.dominio;

import com.badlogic.gdx.graphics.Color;

/** Cores da interface: tons de pão, chocolate e creme, para conversar com o céu azul do jogo. */
public final class Paleta {
    public static final Color CONTORNO = Color.valueOf("2b160d");
    public static final Color CREME = Color.valueOf("ffe5bd");
    public static final Color CREME_SUAVE = Color.valueOf("d9bf98");
    public static final Color PAINEL = Color.valueOf("3a2217");

    public static final Color MARROM = Color.valueOf("8d5a37");
    public static final Color MARROM_BORDA = Color.valueOf("56321e");

    public static final Color OURO = Color.valueOf("f5ae3c");
    public static final Color OURO_BORDA = Color.valueOf("b8651b");

    // Menu de pausa: botões lembram as camadas de um sanduíche
    public static final Color PAO = Color.valueOf("b3743f");
    public static final Color PAO_BORDA = Color.valueOf("7a4a25");
    public static final Color ALFACE = Color.valueOf("6fae45");
    public static final Color TOMATE = Color.valueOf("d9462f");
    public static final Color QUEIJO = Color.valueOf("f2c230");
    public static final Color CARNE = Color.valueOf("5a3320");

    private Paleta() {
    }
}

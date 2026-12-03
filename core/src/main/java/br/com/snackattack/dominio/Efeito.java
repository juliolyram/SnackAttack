package br.com.snackattack.dominio;

/**
 * Efeitos sonoros do jogo. Cada efeito procura um arquivo em assets/audio/ com o nome indicado
 * e extensão .ogg, .wav ou .mp3. Se o arquivo não existir, o efeito simplesmente não toca.
 * Os arquivos já são suaves (ver tools/gerar_sons.py); "ganho" só equilibra o conjunto.
 */
public enum Efeito {
    // partida
    PULO("pulo", 0.8f),
    PULO_DUPLO("pulo_duplo", 0.8f),
    DANO("dano", 0.8f),
    PISAO("pisao", 0.8f),
    INIMIGO_DERROTADO("derrota", 0.8f),
    QUEDA("queda", 0.8f),
    REAPARECER("reaparecer", 0.8f),
    FALA("fala", 0.8f),
    // menus e pausa
    NAVEGAR("navegar", 0.8f),
    CLIQUE("clique", 0.8f),
    INICIAR("iniciar", 0.8f),
    PAUSAR("pausar", 0.8f),
    RETOMAR("retomar", 0.8f),
    AJUSTE("ajuste", 0.8f);

    public final String arquivo;
    public final float ganho;

    Efeito(String arquivo, float ganho) {
        this.arquivo = arquivo;
        this.ganho = ganho;
    }
}

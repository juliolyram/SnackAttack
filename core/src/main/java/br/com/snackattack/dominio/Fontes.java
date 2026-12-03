package br.com.snackattack.dominio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.utils.Disposable;

/**
 * Fontes da interface, geradas com FreeType a partir dos arquivos do projeto.
 * <ul>
 *   <li>font.ttf (Impact): título e botões</li>
 *   <li>fonts/ShipporiMincho-Regular.ttf: textos corridos</li>
 * </ul>
 * As fontes são regeradas quando o tamanho da janela muda de faixa, para o texto ficar nítido.
 * Todas ficam em "unidades de interface" (a tela virtual é de 1280x720).
 */
public class Fontes implements Disposable {
    public static final String ACENTOS = "áàâãäéèêíìîóòôõöúùûüçÁÀÂÃÄÉÈÊÍÌÎÓÒÔÕÖÚÙÛÜÇñÑ«»“”‘’–—…º°ª";
    private static final String CARACTERES = FreeTypeFontGenerator.DEFAULT_CHARS + ACENTOS;

    public BitmapFont titulo;
    public BitmapFont tituloPainel;
    public BitmapFont botaoGrande;
    public BitmapFont botao;
    public BitmapFont texto;

    private final FreeTypeFontGenerator geradorDestaque;
    private final FreeTypeFontGenerator geradorTexto;
    private float escalaAtual = 0f;

    public Fontes() {
        geradorDestaque = new FreeTypeFontGenerator(Gdx.files.internal("font.ttf"));
        geradorTexto = new FreeTypeFontGenerator(Gdx.files.internal("fonts/ShipporiMincho-Regular.ttf"));
        gerar(1f);
    }

    /** Informa quantos pixels de tela cabem em uma unidade de interface. */
    public void ajustar(float pixelsPorUnidade) {
        float escala = Math.max(0.5f, Math.round(pixelsPorUnidade * 2f) / 2f);
        if (escala != escalaAtual) {
            gerar(escala);
        }
    }

    private void gerar(float escala) {
        liberar();
        escalaAtual = escala;
        titulo = criar(geradorDestaque, 124, 7f, Paleta.CONTORNO, "SnackAt", escala, 1f);
        tituloPainel = criar(geradorDestaque, 58, 4f, Paleta.CONTORNO, CARACTERES, escala, 1f);
        botaoGrande = criar(geradorDestaque, 38, 3f, Paleta.CONTORNO, CARACTERES, escala, 1f);
        botao = criar(geradorDestaque, 30, 3f, Paleta.CONTORNO, CARACTERES, escala, 1f);
        texto = criar(geradorTexto, 22, 0f, Paleta.CONTORNO, CARACTERES, escala, 0.85f);
    }

    private BitmapFont criar(FreeTypeFontGenerator gerador, int tamanho, float borda, Color corBorda,
                             String caracteres, float escala, float alturaLinha) {
        FreeTypeFontParameter p = new FreeTypeFontParameter();
        p.size = Math.max(8, Math.round(tamanho * escala));
        p.color = Color.WHITE;
        p.borderWidth = borda * escala;
        p.borderColor = corBorda;
        p.minFilter = Texture.TextureFilter.Linear;
        p.magFilter = Texture.TextureFilter.Linear;
        p.characters = caracteres;
        BitmapFont fonte = gerador.generateFont(p);
        // textos corridos ficam mais compactos (a fonte tem entrelinha generosa)
        fonte.getData().setLineHeight(fonte.getData().lineHeight * alturaLinha);
        fonte.getData().setScale(1f / escala);
        fonte.setUseIntegerPositions(false);
        return fonte;
    }

    private void liberar() {
        if (titulo != null) titulo.dispose();
        if (tituloPainel != null) tituloPainel.dispose();
        if (botaoGrande != null) botaoGrande.dispose();
        if (botao != null) botao.dispose();
        if (texto != null) texto.dispose();
        titulo = tituloPainel = botaoGrande = botao = texto = null;
    }

    @Override
    public void dispose() {
        liberar();
        geradorDestaque.dispose();
        geradorTexto.dispose();
    }
}

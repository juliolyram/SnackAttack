package br.com.snackattack;

import br.com.snackattack.dominio.*;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.physics.box2d.*;

import java.util.ArrayList;
import java.util.Iterator;

public class Mundo {
    private Jogador jogador;
    private World mundo;
    private Box2DDebugRenderer debugRenderer;
    private Mapa mapa;
    private Barras barras;

    private ArrayList<Npc> npcs;
    private ArrayList<Inimigos> inimigos;
    private Texture texturaInimigo;

    private static final float TAMANHO_FONTE_PT = 16f;
    private static final float PIXELS_POR_PONTO = 96f / 72f;
    private static final int TAMANHO_FONTE_PX = Math.round(TAMANHO_FONTE_PT * PIXELS_POR_PONTO); // 21

    private static final float MARGEM_ACIMA_NPC = 0.15f;
    private static final float MARGEM_TELA = 8f;

    private BitmapFont fonte;
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 ponto = new Vector3();
    private SpriteBatch batchTexto;
    private OrthographicCamera cameraTexto;

    public Mundo() {
        Box2D.init();

        mundo = new World(new Vector2(0, -22), true);
        debugRenderer = new Box2DDebugRenderer();

        jogador = new Jogador(mundo);
        mapa = new Mapa(mundo);
        barras = new Barras();

        npcs = new ArrayList<>();
        // Inimigos: x e y onde nascem, depois até onde andam (esquerda e direita)
        texturaInimigo = new Texture("hamburger.png");
        inimigos = new ArrayList<>();
        inimigos.add(new Inimigos(mundo, 58f, 4.5f, 54f, 62f, texturaInimigo));
        inimigos.add(new Inimigos(mundo, 77f, 4.5f, 72f, 82f, texturaInimigo));
        inimigos.add(new Inimigos(mundo, 112f, 16.5f, 106f, 118f, texturaInimigo));
        inimigos.add(new Inimigos(mundo, 150f, 4.5f, 136f, 156f, texturaInimigo));
        inimigos.add(new Inimigos(mundo, 210f, 4.5f, 205f, 215f, texturaInimigo));
        inimigos.add(new Inimigos(mundo, 220f, 4.5f, 217f, 224f, texturaInimigo));
        inimigos.add(new Inimigos(mundo, 245f, 18.5f, 241f, 255f,texturaInimigo));
        inimigos.add(new Inimigos(mundo, 255f, 18.5f, 250f, 275f,texturaInimigo));
        inimigos.add(new Inimigos(mundo, 275f, 18.5f, 270f, 285f,texturaInimigo));
        inimigos.add(new Inimigos(mundo, 305f, 4.5f, 300f, 310f, texturaInimigo));

        // Configuração da fonte (FreeType, em pixels de tela)
        fonte = criarFonte();
        batchTexto = new SpriteBatch();
        cameraTexto = new OrthographicCamera();

        // NPC que apresenta a missão principal
        npcs.add(new Npc(35f, 4.6f,
            "Olá, viajante!\n" +
                "Preciso de sua ajuda.\n" +
                "Pegue as sementes pelo caminho\n" +
                "para salvar nosso reino.\n" +
                "Tem uma aventureira que vai te ajudar."
        ));

        // NPC que dá uma dica ao jogador
        npcs.add(new Npc(86f, 4.6f,
            "Olá, aventureiro!\n" +
                "Nosso rei me mandou para te ajudar.\n" +
                "Mas não acredito na sua capacidade.\n" +
                "Você precisa provar sua capacidade primeiro."
        ));

        mundo.setContactListener(new ContactListener() {

            @Override
            public void beginContact(Contact contato) {
                Fixture fixtureA = contato.getFixtureA();
                Fixture fixtureB = contato.getFixtureB();

                if (ehContatoDosPes(fixtureA, fixtureB)) {
                    jogador.adicionarContatoPe();
                }

                Inimigos inimigo = pegarInimigoDoContato(fixtureA, fixtureB);
                if (inimigo != null) {
                    inimigo.adicionarContatoJogador();
                }
            }

            @Override
            public void endContact(Contact contato) {
                Fixture fixtureA = contato.getFixtureA();
                Fixture fixtureB = contato.getFixtureB();

                if (ehContatoDosPes(fixtureA, fixtureB)) {
                    jogador.removerContatoPe();
                }

                Inimigos inimigo = pegarInimigoDoContato(fixtureA, fixtureB);
                if (inimigo != null) {
                    inimigo.removerContatoJogador();
                }
            }

            @Override
            public void preSolve(Contact contato, Manifold manifold) {
            }

            @Override
            public void postSolve(Contact contato, ContactImpulse impulso) {
            }
        });
    }

    // gerado pela IA para solução da Fonte revisar dps
    private BitmapFont criarFonte() {
        FreeTypeFontGenerator gerador = new FreeTypeFontGenerator(Gdx.files.internal("fonts/ShipporiMincho-Regular.ttf"));

        FreeTypeFontParameter parametros = new FreeTypeFontParameter();
        parametros.size = TAMANHO_FONTE_PX;
        parametros.color = Color.WHITE;
        parametros.borderWidth = 2f;               // contorno preto
        parametros.borderColor = Color.BLACK;
        parametros.minFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;
        parametros.magFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;
        // O adicionar os: "á", "ç", "ã"
        parametros.characters = FreeTypeFontGenerator.DEFAULT_CHARS
            + "áàâãéèêíìóòôõúùçÁÀÂÃÉÈÊÍÌÎÓÒÔÕÚÙÛÇñÑ«»“”‘’–—…º°ª";

        BitmapFont resultado = gerador.generateFont(parametros);
        gerador.dispose();
        return resultado;
    }

    // Verifica se a colisão envolve o sensor dos pés
    private boolean ehContatoDosPes(Fixture fixtureA, Fixture fixtureB) {
        if ("pe".equals(fixtureA.getUserData())) {
            return !fixtureB.isSensor();
        }

        if ("pe".equals(fixtureB.getUserData())) {
            return !fixtureA.isSensor();
        }

        return false;
    }

    // Se o contato for entre o jogador e um inimigo, devolve o inimigo (senão, null)
    private Inimigos pegarInimigoDoContato(Fixture fixtureA, Fixture fixtureB) {
        Object corpoA = fixtureA.getBody().getUserData();
        Object corpoB = fixtureB.getBody().getUserData();

        if (corpoA instanceof Jogador && corpoB instanceof Inimigos) {
            return (Inimigos) corpoB;
        }

        if (corpoB instanceof Jogador && corpoA instanceof Inimigos) {
            return (Inimigos) corpoA;
        }

        return null;
    }

    private void resolverContatoInimigo(Inimigos inimigo) {
        boolean porCima = jogador.getY() - 0.5f > inimigo.getY();

        if (porCima) {
            if (jogador.getVelocidadeY() <= 0.5f) {
                inimigo.receberDano(jogador.getDano());
                jogador.rebater();
            }
        } else {
            jogador.receberDanoEstomago(inimigo.getDano());
        }
    }

    public void update(float delta, float mundoLargura, float mundoAltura) {
        jogador.lerEntrada();
        jogador.mover(delta);

        for (Inimigos inimigo : inimigos) {
            inimigo.mover(delta);
        }

        mundo.step(1 / 60f, 6, 2);

        jogador.animar(delta);

        Iterator<Inimigos> iterador = inimigos.iterator();
        while (iterador.hasNext()) {
            Inimigos inimigo = iterador.next();
            if (inimigo.estaTocandoJogador()) {
                resolverContatoInimigo(inimigo);
            }
            if (!inimigo.estaVivo()) {
                inimigo.destruirCorpo();
                iterador.remove();
            }
        }

        if (!jogador.estaVivo()) {
            jogador.reviver();
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            for (Npc npc : npcs) {
                if (npc.estaPerto(jogador.getX(), jogador.getY())) {
                    npc.conversar();
                    break;
                }
            }
        }
    }

    public void renderMapa(OrthographicCamera camera) {
        mapa.render(camera);
    }

    public void renderJogador(SpriteBatch batch) {
        jogador.render(batch);
    }

    public void renderInimigos(SpriteBatch batch) {
        for (Inimigos inimigo : inimigos) {
            inimigo.render(batch);
        }
    }

    public void renderNPCs(SpriteBatch batch) {
        for (Npc npc : npcs) {
            npc.render(batch);
        }
    }

    // gerado por IA revisar depois
    public void renderFalas(OrthographicCamera camera, Viewport viewport) {
        int telaL = Gdx.graphics.getWidth();
        int telaA = Gdx.graphics.getHeight();

        cameraTexto.setToOrtho(false, telaL, telaA);
        batchTexto.setProjectionMatrix(cameraTexto.combined);
        batchTexto.begin();

        for (Npc npc : npcs) {
            if (!npc.estaPerto(jogador.getX(), jogador.getY())) {
                continue;
            }

            String texto = npc.estaConversando() ? npc.getFala() : "Aperte E para conversar";
            layout.setText(fonte, texto);

            // Topo do sprite do NPC (o sprite tem 1 unidade de altura e é centrado em y)
            ponto.set(npc.getX(), npc.getY() + 0.5f + MARGEM_ACIMA_NPC, 0f);
            camera.project(ponto, viewport.getScreenX(), viewport.getScreenY(),
                viewport.getScreenWidth(), viewport.getScreenHeight());

            // BitmapFont desenha a partir do TOPO do texto, então somamos a altura do bloco:
            // assim a base do texto fica acima do NPC e o texto cresce para cima.
            float x = MathUtils.clamp(ponto.x - layout.width / 2f,
                MARGEM_TELA, Math.max(MARGEM_TELA, telaL - layout.width - MARGEM_TELA));
            float y = Math.min(ponto.y + layout.height, telaA - MARGEM_TELA);

            fonte.draw(batchTexto, texto, x, y, layout.width, Align.center, false);
        }

        batchTexto.end();
    }

    public void renderBarras() {
        barras.render(jogador);
    }

    public void redimensionar(int largura, int altura) {
        barras.redimensionar(largura, altura);
    }

    public void renderDebug(Matrix4 camera) {
        debugRenderer.render(mundo, camera);
    }

    // Dados que o Main usa para posicionar a câmera
    public float getJogadorX() {
        return jogador.getX();
    }

    public float getJogadorY() {
        return jogador.getY();
    }

    public int getMapaLargura() {
        return mapa.largura;
    }

    public int getMapaAltura() {
        return mapa.altura;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public void dispose() {
        jogador.dispose();
        mapa.dispose();
        debugRenderer.dispose();
        barras.dispose();
        fonte.dispose();
        batchTexto.dispose();

        for (Npc npc : npcs) {
            npc.dispose();
        }

        texturaInimigo.dispose();

        mundo.dispose();
    }
}

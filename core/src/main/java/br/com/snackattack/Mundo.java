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
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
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
    private final GerenciadorAudio audio;
    private Boss boss;

    private static final float ARENA_TOPO = 18f;
    private static final float ARENA_ESQUERDA = 334f;
    private static final float ARENA_DIREITA = 368f;
    private static final float DANO_VIDA_INIMIGO = 5f;

    private static final String[] PERGUNTAS = {
        "Qual nutriente da cenoura vira vitamina A?",
        "Vitamina A é importante para qual sentido?",
        "A fibra da cenoura ajuda em quê?"
    };
    private static final String[][] OPCOES = {
        {"Colesterol", "Betacaroteno", "Sódio"},
        {"Visão", "Audição", "Olfato"},
        {"Fazer o cabelo crescer", "Esquentar o corpo", "Digestão"}
    };
    private static final int[] CORRETAS = {1, 0, 2};

    private Npc npcFinal;
    private int perguntaAtual = -1;
    private int acertos = 0;
    private String resultadoAnterior = "";
    private boolean venceu = false;
    private String mensagem = "";
    private float tempoMensagem = 0f;

    // abaixo disso o jogador está fora do mapa (o chão começa em y = 0): caiu em um vão
    private static final float LIMITE_QUEDA_Y = -2f;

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

    public Mundo(GerenciadorAudio audio) {
        this.audio = audio;
        Box2D.init();

        mundo = new World(new Vector2(0, -22), true);
        debugRenderer = new Box2DDebugRenderer();

        jogador = new Jogador(mundo);
        jogador.definirAudio(audio);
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

        // Chefe da fase, ativado quando o jogador entra na arena final.
        boss = new Boss(mundo, 358f, ARENA_TOPO + 0.8f, ARENA_ESQUERDA + 2f, ARENA_DIREITA - 2f);

        // Configuração da fonte (FreeType, em pixels de tela)
        fonte = criarFonte();
        batchTexto = new SpriteBatch();
        cameraTexto = new OrthographicCamera();

        // NPCs aliados. Os dois primeiros mantêm os diálogos do SnackAttack1.
        npcs.add(new Npc("npc_guerreiro.png", 1.1f, 35f, 4.6f,
            "Olá, viajante!\n" +
                "Preciso de sua ajuda.\n" +
                "Pegue as sementes pelo caminho\n" +
                "para salvar nosso reino.\n" +
                "Tem uma aventureira que vai te ajudar."
        ));

        npcs.add(new Npc("npc_guerreiro.png", 1.1f, 86f, 4.6f,
            "Olá, aventureiro!\n" +
                "Nosso rei me mandou para te ajudar.\n" +
                "Mas não acredito na sua capacidade.\n" +
                "Você precisa provar sua capacidade primeiro."
        ));

        npcs.add(new Npc("npc_guerreiro.png", 1.1f, 157f, 4.5f,
            "Você conseguiu passar!\n" +
                "A cenoura é rica em betacaroteno,\n" +
                "que o corpo transforma em vitamina A.\n" +
                "A vitamina A ajuda a visão e a imunidade,\n" +
                "e as fibras ajudam na digestão."
        ));

        npcs.add(new Npc("npc_guerreiro.png", 1.1f, 311f, 4.5f,
            "Cuidado com o chefe Pizza!\n" +
                "Quando ele treme e fica vermelho, vai atacar: pule!\n" +
                "Depois ele fica azul e atordoado.\n" +
                "Só nessa hora o pisão na cabeça machuca!"
        ));

        npcFinal = new Npc("npc_cenoura.png", 0.9f, 385f, 16.5f,
            "Parabéns, viajante! Você derrotou\n" +
                "o chefe Pizza e salvou o reino!\n" +
                "Antes de ir, responda 3 perguntas\n" +
                "sobre a cenoura. Aperte E de novo."
        );
        npcs.add(npcFinal);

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
                boss.registrarContato(fixtureA, fixtureB, jogador);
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
                boss.removerContato(fixtureA, fixtureB, jogador);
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
                if (!inimigo.estaInvencivel()) {
                    audio.tocar(Efeito.PISAO);
                }
                inimigo.receberDano(jogador.getDano());
                jogador.rebater();
            }
        } else {
            jogador.receberDanoInimigo(inimigo.getDano(), DANO_VIDA_INIMIGO);
        }
    }

    public void update(float delta, float mundoLargura, float mundoAltura) {
        if (venceu) return;

        if (tempoMensagem > 0f) {
            tempoMensagem = Math.max(0f, tempoMensagem - delta);
        }

        if (perguntaAtual >= 0) {
            responderQuiz();
            return;
        }

        jogador.lerEntrada();
        jogador.mover(delta);

        for (Inimigos inimigo : inimigos) {
            inimigo.mover(delta);
        }

        boss.atualizar(delta, jogador, jogadorNaArena());
        boss.resolverContatos(jogador);

        mundo.step(1 / 60f, 6, 2);

        jogador.animar(delta);

        // NPCs aliados funcionam como checkpoints, sem remover o ponto seguro automático.
        for (Npc npc : npcs) {
            if (npc.estaPerto(jogador.getX(), jogador.getY())) {
                jogador.definirCheckpoint(npc.getX(), npc.getY() + 0.5f);
            }
        }

        // guarda o último lugar firme e longe de bordas; é para onde ele volta se cair
        if (jogador.noChao() && mapa.ehPontoSeguro(jogador.getX(), jogador.getY())) {
            jogador.definirPontoSeguro(jogador.getX(), jogador.getY());
        }
        // passou do limite do mapa: caiu em um vão (perde vida e volta ao ponto seguro)
        if (jogador.getY() < LIMITE_QUEDA_Y) {
            jogador.cairNoVao();
        }

        Iterator<Inimigos> iterador = inimigos.iterator();
        while (iterador.hasNext()) {
            Inimigos inimigo = iterador.next();
            if (inimigo.estaTocandoJogador()) {
                resolverContatoInimigo(inimigo);
            }
            if (!inimigo.estaVivo()) {
                audio.tocar(Efeito.INIMIGO_DERROTADO);
                inimigo.destruirCorpo();
                iterador.remove();
            }
        }

        if (!jogador.estaVivo()) {
            String motivo = jogador.morreuPorVida()
                ? "Você perdeu toda a vida!"
                : "Você comeu besteira demais!";
            mostrarMensagem("DERROTA\n" + motivo + "\nVoltando ao último aliado...", 3.5f);
            jogador.reviver();
            boss.reiniciar();
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            for (Npc npc : npcs) {
                if (npc.estaPerto(jogador.getX(), jogador.getY())) {
                    conversarCom(npc);
                    audio.tocar(Efeito.FALA);
                    break;
                }
            }
        }
    }

    private boolean jogadorNaArena() {
        return jogador.getX() >= ARENA_ESQUERDA
            && jogador.getX() <= ARENA_DIREITA
            && jogador.getY() > ARENA_TOPO;
    }

    private void conversarCom(Npc npc) {
        if (npc != npcFinal) {
            npc.conversar();
        } else if (boss.estaVivo()) {
            mostrarMensagem("Derrote o chefe Pizza antes de falar comigo!", 2.5f);
        } else if (!npc.estaConversando()) {
            npc.conversar();
        } else {
            perguntaAtual = 0;
            resultadoAnterior = "";
            acertos = 0;
        }
    }

    private void responderQuiz() {
        for (int i = 0; i < OPCOES[perguntaAtual].length; i++) {
            if (!Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)
                && !Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_1 + i)) {
                continue;
            }

            boolean acertou = i == CORRETAS[perguntaAtual];
            if (acertou) acertos++;
            resultadoAnterior = acertou ? "Correto!"
                : "Errado! Era: " + OPCOES[perguntaAtual][CORRETAS[perguntaAtual]];

            perguntaAtual++;
            if (perguntaAtual >= PERGUNTAS.length) {
                perguntaAtual = -1;
                venceu = true;
            }
            return;
        }
    }

    private String textoQuiz() {
        StringBuilder texto = new StringBuilder();
        if (!resultadoAnterior.isEmpty()) texto.append(resultadoAnterior).append("\n\n");
        texto.append("Pergunta ").append(perguntaAtual + 1).append(" de ")
            .append(PERGUNTAS.length).append("\n");
        texto.append(PERGUNTAS[perguntaAtual]).append("\n\n");
        for (int i = 0; i < OPCOES[perguntaAtual].length; i++) {
            texto.append(i + 1).append(") ").append(OPCOES[perguntaAtual][i]).append("\n");
        }
        return texto.toString();
    }

    private void mostrarMensagem(String texto, float duracao) {
        mensagem = texto;
        tempoMensagem = duracao;
    }

    /** Desenha a partida inteira: câmera seguindo o jogador, mapa, personagens, falas e HUD. */
    public void renderizar(SpriteBatch batch, ExtendViewport viewport) {
        ScreenUtils.clear(Color.BLACK);
        viewport.apply(false);
        OrthographicCamera camera = (OrthographicCamera) viewport.getCamera();

        float metadeL = viewport.getWorldWidth() / 2f;
        float metadeA = viewport.getWorldHeight() / 1.5f;

        camera.position.x = MathUtils.clamp(getJogadorX(), metadeL, getMapaLargura() - metadeL);
        camera.position.y = MathUtils.clamp(getJogadorY(), metadeA, getMapaAltura() - metadeA);
        camera.update();
        renderMapa(camera);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        renderInimigos(batch);
        renderBoss(batch);
        renderJogador(batch);
        renderNPCs(batch);
        batch.end();

        renderFalas(camera, viewport);

        renderBarras();
        renderDebug(camera.combined);
        renderMensagens();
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

    public void renderBoss(SpriteBatch batch) {
        boss.render(batch);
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
            if (perguntaAtual >= 0 || venceu
                || !npc.estaPerto(jogador.getX(), jogador.getY())) {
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
        barras.render(jogador, boss);
    }

    public void renderMensagens() {
        String texto;
        if (venceu) {
            texto = "VITÓRIA!\nVocê acertou " + acertos + " de " + PERGUNTAS.length
                + " perguntas sobre a cenoura.\nVocê salvou o reino!";
        } else if (perguntaAtual >= 0) {
            texto = textoQuiz();
        } else if (tempoMensagem > 0f) {
            texto = mensagem;
        } else {
            return;
        }

        int telaL = Gdx.graphics.getWidth();
        int telaA = Gdx.graphics.getHeight();
        cameraTexto.setToOrtho(false, telaL, telaA);
        batchTexto.setProjectionMatrix(cameraTexto.combined);
        batchTexto.begin();
        layout.setText(fonte, texto);
        fonte.draw(batchTexto, texto, 0f, (telaA + layout.height) / 2f,
            telaL, Align.center, false);
        batchTexto.end();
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
        boss.dispose();

        mundo.dispose();
    }
}

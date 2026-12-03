package br.com.snackattack.dominio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

public class Jogador extends Entidades {
    private Mapa mapa;
    private Texture textura;
    private Animation<TextureRegion> animacaoParado;

    private TextureRegion quadroAtual;
    private TextureRegion quadroProximo;
    private TextureRegion puloSubindo;
    private TextureRegion puloPico;
    private TextureRegion puloCaindo;
    private TextureRegion quadroSobrePeso;
    private TextureRegion quadroObeso;

    private float tempoEstado = 0f;

    // onde o jogador nasce e volta quando morre
    private static final float INICIO_X = 2f;
    private static final float INICIO_Y = 4f;

    private float checkpointX = INICIO_X;
    private float checkpointY = INICIO_Y;

    // configurações da física
    private static final float VELOCIDADE = 30f; /* é 6 o valor desgraça */
    private static final float FORCA_PULO = 12f;
    private static final float FORCA_PULO_DUPLO = 13f;
    private static final float VELOCIDADE_MAX_QUEDA = -16f;
    private static final float GRAVIDADE_NORMAL = 1.0f;
    private static final float GRAVIDADE_QUEDA = 1.5f;
    private static final float GRAVIDADE_PICO = 0.5f;
    private static final float LIMITE_PULO = 1.5f;
    private static final float CORTE_PULO = 0.45f;
    private static final float TEMPO_COIOTE = 0.1f;
    private static final float BUFFER_PULO = 0.12f;

    private float temporizadorCoiote = 0f;
    private float temporizadorBufferPulo = 0f;

    private int contatosPes = 0;
    private int pulosNoArRestantes = 1;

    private boolean puloPressionado = false;

    // atributos
    private float estomago = 0f;
    private final float ESTOMAGO_MAX = 100f;

    public Jogador(World mundo, Mapa mapa) {
        // atributos e física
        super(mundo, INICIO_X, INICIO_Y, 100f, 10f);
        this.mapa = mapa;
        // o Mundo usa isso pra saber se o contato é com o jogador
        corpo.setUserData(this);

        // animação
        textura = new Texture("spritesheet_boneco.png");
        TextureRegion[] quadros = TextureRegion.split(textura, 113, 113)[0];

        animacaoParado = new Animation<>(0.4f, quadros[3], quadros[4]);
        animacaoParado.setPlayMode(Animation.PlayMode.LOOP);
        
        

        quadroSobrePeso = quadros[1];
        quadroObeso = quadros[2];
        quadroAtual = quadros[3];
        quadroProximo = quadros[4];
        puloSubindo = quadros[5];
        puloPico = quadros[6];
        puloCaindo = quadros[7];

        // hitbox
        criarCapsula();
    }

    public void animar(float delta) {
        tempoEstado += delta;
        float velocidadeY = corpo.getLinearVelocity().y;
        boolean noChao = contatosPes > 0 && velocidadeY <= 0.1f;
        if (noChao) {
            quadroAtual = animacaoParado.getKeyFrame(tempoEstado);
        } else if (velocidadeY > 2f) {
            quadroAtual = puloSubindo;
        } else if (velocidadeY < -2f) {
            quadroAtual = puloCaindo;
        } else {
            quadroAtual = puloPico;
        }
    }

    public void lerEntrada() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            temporizadorBufferPulo = BUFFER_PULO;
        }
    }

    public void mover(float delta) {
        atualizar(delta);

        Vector2 velocidade = corpo.getLinearVelocity();
        float velocidadeY = velocidade.y;
        float velocidadeX = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            velocidadeX += VELOCIDADE;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            velocidadeX -= VELOCIDADE;
        }
        boolean noChao = contatosPes > 0 && velocidadeY <= 0.1f;

        if (noChao) {
            temporizadorCoiote = TEMPO_COIOTE;
            pulosNoArRestantes = 1;
        } else {
            temporizadorCoiote -= delta;
        }

        temporizadorBufferPulo -= delta;
        if (temporizadorBufferPulo > 0f) {
            if (temporizadorCoiote > 0f) {
                velocidadeY = FORCA_PULO;
                temporizadorCoiote = 0f;
                temporizadorBufferPulo = 0f;
            } else if (pulosNoArRestantes > 0) {
                velocidadeY = FORCA_PULO_DUPLO;
                pulosNoArRestantes--;
                temporizadorBufferPulo = 0f;
            }
        }

        boolean espacoPressionado = Gdx.input.isKeyPressed(Input.Keys.SPACE);
        if (puloPressionado && !espacoPressionado && velocidadeY > 0f) {
            velocidadeY *= CORTE_PULO;
        }

        puloPressionado = espacoPressionado;
        if (!noChao && Math.abs(velocidadeY) < LIMITE_PULO && espacoPressionado) {
            corpo.setGravityScale(GRAVIDADE_PICO);
        } else if (velocidadeY < 0f) {
            corpo.setGravityScale(GRAVIDADE_QUEDA);
        } else {
            corpo.setGravityScale(GRAVIDADE_NORMAL);
        }

        if (velocidadeY < VELOCIDADE_MAX_QUEDA) {
            velocidadeY = VELOCIDADE_MAX_QUEDA;
        }
        corpo.setLinearVelocity(velocidadeX, velocidadeY);

        /* função que coloca o jogador de volta no mapa depois de ele cair no void */

    }

    public void reset() {
        if (!isOnVoid())
            return;

        boolean isPrimeiraCelula = true;
        TiledMapTileLayer chao = (TiledMapTileLayer) this.mapa.mapa.getLayers().get("chao");
        TiledMapTileLayer RampaSubindo = (TiledMapTileLayer) this.mapa.mapa.getLayers().get("Rampa-Subindo");
        TiledMapTileLayer RampaDescendo = (TiledMapTileLayer) this.mapa.mapa.getLayers().get("Rampa-Descendo");
        TiledMapTileLayer[] camadas = { chao, RampaDescendo, RampaSubindo };
        Float temp = this.getX();
        int xAtual = (int) Math.floor(temp.doubleValue());
        for (TiledMapTileLayer camada : camadas) {
            for (int y = camada.getHeight(); y >= 0; y--) {
                for (int x = xAtual; x >= xAtual - 5; x--) {
                    
                    TiledMapTileLayer.Cell celula = camada.getCell(x, y);
                    System.out.println(celula);
                    if (celula == null) {
                        continue;
                    }

                    if (isPrimeiraCelula) {
                        isPrimeiraCelula = false;
                        continue;
                    }
                    corpo.setLinearVelocity(0, 0);
                    setX(x);
                    setY(y + 2);
                    return;
                }
            }

        }
    }

    public boolean isOnVoid() {
        float altura = this.getY();
        if (altura < -2.0f) {
            return true;
        }

        return false;
    }

    // inimigo comum: tira vida e enche o estômago no mesmo golpe (uma única invencibilidade)
    public void receberDanoInimigo(float danoEstomago, float danoVida) {
        if (estaInvencivel()) return;

        vida = Math.max(0f, vida - danoVida);
        receberDanoEstomago(danoEstomago);
    }

    public void receberDanoEstomago(float quantidade) {
        if (!estaInvencivel()) {
            estomago = Math.min(ESTOMAGO_MAX, estomago + quantidade);
            iniciarInvencibilidade();
        }

    }

    @Override
    public boolean estaVivo() {
        return vida > 0f && estomago < ESTOMAGO_MAX;
    }

    public void definirCheckpoint(float x, float y) {
        checkpointX = x;
        checkpointY = y;
    }

    public void rebater() {
        corpo.setLinearVelocity(corpo.getLinearVelocity().x, 9f);
    }

    public boolean morreuPorVida() {
        return vida <= 0f;
    }

    // morreu por vida: recomeça a jornada do início / por estômago (ou queda): volta pro último NPC aliado
    public void reviver() {
        if (morreuPorVida()) {
            checkpointX = INICIO_X;
            checkpointY = INICIO_Y;
        }

        vida = vidaMaxima;
        estomago = 0f;
        corpo.setTransform(checkpointX, checkpointY, 0f);
        corpo.setLinearVelocity(0f, 0f);
        corpo.setAwake(true);
        iniciarInvencibilidade();
    }

    public void render(SpriteBatch batch) {
        if (estaInvencivel() && ((int) (tempoEstado * 10f)) % 2 == 0) {
            return;
        }

        float largura = 1f;
        float altura = 1f;
        if(estomago < 50 ){
            batch.draw(
                quadroAtual,
                corpo.getPosition().x - largura / 2f,
                corpo.getPosition().y - altura / 2f,
                largura,
                altura);
        }
        if(estomago > 80 ){
            batch.draw(
                quadroObeso,
                corpo.getPosition().x - largura / 2f,
                corpo.getPosition().y - altura / 2f,
                largura,
                altura);
        }
        if(estomago >= 50 ){
            batch.draw(
                quadroSobrePeso,
                corpo.getPosition().x - largura / 2f,
                corpo.getPosition().y - altura / 2f,
                largura,
                altura);
        }
        
    }

    public void dispose() {
        textura.dispose();
    }

    // feito por terceiros
    private void criarCapsula() {
        FixtureDef confColisor = new FixtureDef();
        confColisor.density = 1f;
        confColisor.friction = 0f;
        confColisor.restitution = 0f;
        confColisor.filter.categoryBits = CAT_JOGADOR;
        confColisor.filter.maskBits = (short) (CAT_SOLO | CAT_INIMIGO);
        PolygonShape tronco = new PolygonShape();
        tronco.setAsBox(0.25f, 0.25f);
        confColisor.shape = tronco;
        corpo.createFixture(confColisor);
        tronco.dispose();
        CircleShape pe = new CircleShape();
        pe.setRadius(0.25f);
        pe.setPosition(new Vector2(0f, -0.25f));
        confColisor.shape = pe;
        corpo.createFixture(confColisor);
        pe.dispose();
        CircleShape cabeca = new CircleShape();
        cabeca.setRadius(0.25f);
        cabeca.setPosition(new Vector2(0f, 0.25f));
        confColisor.shape = cabeca;
        corpo.createFixture(confColisor);
        cabeca.dispose();
        PolygonShape formaSensor = new PolygonShape();
        formaSensor.setAsBox(0.18f, 0.05f, new Vector2(0f, -0.50f), 0f);
        confColisor.shape = formaSensor;
        confColisor.isSensor = true;
        Fixture sensorPe = corpo.createFixture(confColisor);
        sensorPe.setUserData("pe");
        formaSensor.dispose();
    }

    public float getESTOMAGO_MAX() {
        return ESTOMAGO_MAX;
    }

    public float getEstomago() {
        return estomago;
    }

    public void adicionarContatoPe() {
        contatosPes++;
    }

    public void removerContatoPe() {
        contatosPes = Math.max(0, contatosPes - 1);
    }

    public float getVelocidadeY() {
        return corpo.getLinearVelocity().y;
    }
}


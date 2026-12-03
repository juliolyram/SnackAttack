package br.com.snackattack.dominio;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

import java.util.ArrayList;


public class Boss extends Entidades {

    private enum Estado { DORMINDO, PARADO, PREPARANDO, RUSH, ATORDOADO }

    private enum TipoProjetil {
        PIZZA(0.30f, 0.85f, 20f),
        CALABRESA(0.22f, 0.65f, 10f);

        final float raio, tamanho, dano;

        TipoProjetil(float raio, float tamanho, float dano) {
            this.raio = raio;
            this.tamanho = tamanho;
            this.dano = dano;
        }
    }

    private static class ProjetilBoss {
        final Body corpo;
        final TipoProjetil tipo;
        float idade = 0f;
        boolean acertouJogador = false;

        ProjetilBoss(Body corpo, TipoProjetil tipo) {
            this.corpo = corpo;
            this.tipo = tipo;
        }
    }

    private static final float TAMANHO = 1.8f;
    private static final float INTERVALO_PIZZA = 1.4f;
    private static final float DURACAO_RUSH = 0.85f;
    private static final float VIDA_PROJETIL = 4f;
    private static final Color COR_AVISO = new Color(1f, 0.3f, 0.3f, 1f);
    private static final Color COR_ATORDOADO = new Color(0.55f, 0.7f, 1f, 1f);

    private final World mundo;
    private final float inicioX, inicioY, areaEsquerda, areaDireita;
    private final TextureRegion regiaoBoss, regiaoPizza, regiaoCalabresa;
    private final ArrayList<ProjetilBoss> projeteis = new ArrayList<>();

    private Estado estado = Estado.DORMINDO;
    private float tempo;      // tempo restante do estado atual
    private float tempoPizza;
    private float direcaoRush = 1f;
    private float rotacao = 0f;

    private int contatosCorpo = 0;
    private int contatosCabeca = 0;
    private boolean cabecaJaAcertada = false;

    // x, y = onde nasce / areaEsquerda e areaDireita = limites do rush
    public Boss(World mundo, float x, float y, float areaEsquerda, float areaDireita) {
        super(mundo, x, y, 100f, 20f);
        this.mundo = mundo;
        this.inicioX = x;
        this.inicioY = y;
        this.areaEsquerda = areaEsquerda;
        this.areaDireita = areaDireita;

        durInv = 0.5f;
        corpo.setUserData(this);

        regiaoBoss = new TextureRegion(new Texture("boss_pizza.png"));
        regiaoPizza = new TextureRegion(new Texture("ataque_de_pizza.png"));
        regiaoCalabresa = new TextureRegion(new Texture("calabresa.png"));

        CircleShape formaCorpo = new CircleShape();
        formaCorpo.setRadius(0.78f);
        adicionarFixture(formaCorpo, false, (short) (CAT_SOLO | CAT_JOGADOR), "boss_corpo");

        PolygonShape formaCabeca = new PolygonShape();
        formaCabeca.setAsBox(0.48f, 0.18f, new Vector2(0f, 0.68f), 0f);
        adicionarFixture(formaCabeca, true, CAT_JOGADOR, "boss_cabeca");
    }

    private void adicionarFixture(Shape forma, boolean sensor, short mascara, String nome) {
        FixtureDef conf = new FixtureDef();
        conf.shape = forma;
        conf.density = 1f;
        conf.friction = 0.4f;
        conf.isSensor = sensor;
        conf.filter.categoryBits = CAT_INIMIGO;
        conf.filter.maskBits = mascara;

        corpo.createFixture(conf).setUserData(nome);
        forma.dispose();
    }

    // ---------- Fases ----------

    private boolean enfurecido() {
        return vida <= vidaMaxima / 2f;
    }

    private float porFase(float normal, float furioso) {
        return enfurecido() ? furioso : normal;
    }

    public boolean estaAtivo() {
        return estado != Estado.DORMINDO;
    }

    // ---------- Atualização ----------

    public void atualizar(float delta, Jogador jogador, boolean jogadorNaArena) {
        super.atualizar(delta);

        // projéteis expiram por tempo
        for (ProjetilBoss p : projeteis) p.idade += delta;
        projeteis.removeIf(p -> {
            if (p.idade < VIDA_PROJETIL) return false;
            mundo.destroyBody(p.corpo);
            return true;
        });

        if (!estaVivo()) {
            if (corpo.isActive()) {
                limparProjeteis();
                moverX(0f);
                corpo.setActive(false);
            }
            return;
        }

        if (!jogadorNaArena) {
            if (estado != Estado.DORMINDO) {
                limparProjeteis();
                moverX(0f);
                mudar(Estado.DORMINDO, 0f);
            }
            return;
        }

        if (estado == Estado.DORMINDO) {
            iniciarParado();
            return;
        }

        tempo -= delta;

        switch (estado) {
            case PARADO:
                moverX(0f);
                tempoPizza -= delta;
                if (tempoPizza <= 0f) {
                    lancarPizzas(jogador);
                    tempoPizza = INTERVALO_PIZZA;
                }
                if (tempo <= 0f) mudar(Estado.PREPARANDO, porFase(0.7f, 0.5f));
                break;

            case PREPARANDO:
                moverX(0f);
                rotacao = MathUtils.sin(tempo * 70f) * 10f; // tremedeira
                if (tempo <= 0f) {
                    direcaoRush = jogador.getX() >= getX() ? 1f : -1f;
                    mudar(Estado.RUSH, DURACAO_RUSH);
                }
                break;

            case RUSH:
                atualizarRush(delta);
                break;

            case ATORDOADO:
                moverX(0f);
                if (tempo <= 0f) iniciarParado();
                break;

            default:
                break;
        }
    }

    private void atualizarRush(float delta) {
        float velocidade = porFase(10f, 12f);
        float proximaX = getX() + direcaoRush * velocidade * delta;
        rotacao += 900f * delta * direcaoRush;

        if (tempo <= 0f || proximaX <= areaEsquerda || proximaX >= areaDireita) {
            mudar(Estado.ATORDOADO, porFase(2.2f, 1.6f));
            moverX(0f);
        } else {
            moverX(direcaoRush * velocidade);
        }
    }

    private void iniciarParado() {
        tempoPizza = 0.6f;
        mudar(Estado.PARADO, porFase(3f, 2f));
    }

    private void mudar(Estado novo, float duracao) {
        estado = novo;
        tempo = duracao;
        rotacao = 0f;
    }

    private void moverX(float velocidade) {
        corpo.setLinearVelocity(velocidade, corpo.getLinearVelocity().y);
    }

    // Se o jogador morre: o boss volta pro lugar com a vida cheia (mas não ressuscita se já morreu)
    public void reiniciar() {
        if (!estaVivo()) return;

        limparProjeteis();
        vida = vidaMaxima;
        corpo.setTransform(inicioX, inicioY, 0f);
        corpo.setLinearVelocity(0f, 0f);
        mudar(Estado.DORMINDO, 0f);
    }

    public void registrarContato(Fixture a, Fixture b, Jogador jogador) {
        contarContato(a, b, jogador, 1);
        marcarAcerto(a, b, jogador);
        marcarAcerto(b, a, jogador);
    }

    public void removerContato(Fixture a, Fixture b, Jogador jogador) {
        contarContato(a, b, jogador, -1);
    }

    private void contarContato(Fixture a, Fixture b, Jogador jogador, int variacao) {
        Fixture meu = a.getBody() == corpo ? a : b;
        Fixture outro = meu == a ? b : a;
        if (meu.getBody() != corpo || outro.getBody().getUserData() != jogador) return;

        if ("boss_cabeca".equals(meu.getUserData())) {
            contatosCabeca = Math.max(0, contatosCabeca + variacao);
            if (contatosCabeca == 0) cabecaJaAcertada = false;
        } else {
            contatosCorpo = Math.max(0, contatosCorpo + variacao);
        }
    }

    private void marcarAcerto(Fixture projetil, Fixture alvo, Jogador jogador) {
        Object dados = projetil.getBody().getUserData();
        if (dados instanceof ProjetilBoss && alvo.getBody().getUserData() == jogador) {
            ((ProjetilBoss) dados).acertouJogador = true;
        }
    }

    public void resolverContatos(Jogador jogador) {
        if (!estaVivo()) return;

        boolean pisouNaCabeca = contatosCabeca > 0 && !cabecaJaAcertada
            && jogador.getVelocidadeY() <= 0f
            && jogador.getY() - 0.5f > getY() + 0.55f;

        if (pisouNaCabeca) {
            cabecaJaAcertada = true;
            // fora da janela de atordoamento o pisão só quica
            if (estado == Estado.ATORDOADO && !estaInvencivel()) {
                receberDano(jogador.getDano());
                for (int i = 0; i < (int) porFase(1f, 2f); i++) lancarCalabresa(jogador);
            }
            jogador.rebater();
        } else if (estado == Estado.RUSH && contatosCorpo > 0) {
            jogador.receberDanoEstomago(getDano());
        }

        projeteis.removeIf(p -> {
            if (!p.acertouJogador) return false;
            jogador.receberDanoEstomago(p.tipo.dano);
            mundo.destroyBody(p.corpo);
            return true;
        });
    }

    // ---------- Ataques ----------

    // 1 pizza mirada no jogador; enfurecido: 3 em leque
    private void lancarPizzas(Jogador jogador) {
        Vector2 mira = new Vector2(jogador.getX() - getX(), jogador.getY() - getY());
        if (mira.len2() < 0.001f) mira.set(1f, 0f);

        int quantidade = (int) porFase(1f, 3f);
        for (int i = 0; i < quantidade; i++) {
            Vector2 direcao = mira.cpy().rotateDeg((i - (quantidade - 1) / 2f) * 20f).nor().scl(7f);
            criarProjetil(TipoProjetil.PIZZA, getX(), getY(), direcao.x, direcao.y);
        }
    }

    // reação quando o boss leva dano
    private void lancarCalabresa(Jogador jogador) {
        float lado = jogador.getX() >= getX() ? 1f : -1f;

        criarProjetil(TipoProjetil.CALABRESA, getX(), getY() + 0.35f,
            lado * MathUtils.random(2.5f, 4f), MathUtils.random(4.5f, 5.5f));
    }

    private void criarProjetil(TipoProjetil tipo, float x, float y, float vx, float vy) {
        boolean pizza = tipo == TipoProjetil.PIZZA;

        BodyDef confCorpo = new BodyDef();
        confCorpo.type = pizza ? BodyDef.BodyType.KinematicBody : BodyDef.BodyType.DynamicBody;
        confCorpo.position.set(x, y);
        confCorpo.bullet = true;

        Body novoCorpo = mundo.createBody(confCorpo);
        novoCorpo.setLinearVelocity(vx, vy);

        CircleShape forma = new CircleShape();
        forma.setRadius(tipo.raio);

        FixtureDef confFixture = new FixtureDef();
        confFixture.shape = forma;
        confFixture.density = 0.5f;
        confFixture.friction = 0.2f;
        confFixture.restitution = 0.2f;
        confFixture.isSensor = pizza;
        confFixture.filter.categoryBits = CAT_INIMIGO;
        confFixture.filter.maskBits = pizza ? CAT_JOGADOR : (short) (CAT_SOLO | CAT_JOGADOR);

        novoCorpo.createFixture(confFixture);
        forma.dispose();

        ProjetilBoss projetil = new ProjetilBoss(novoCorpo, tipo);
        novoCorpo.setUserData(projetil);
        projeteis.add(projetil);
    }

    private void limparProjeteis() {
        for (ProjetilBoss p : projeteis) mundo.destroyBody(p.corpo);
        projeteis.clear();
    }

    public void render(SpriteBatch batch) {
        if (estaVivo()) {
            Color cor = estado == Estado.PREPARANDO ? COR_AVISO
                : estado == Estado.ATORDOADO ? COR_ATORDOADO : Color.WHITE;

            batch.setColor(cor.r, cor.g, cor.b, estaInvencivel() ? 0.6f : 1f);
            desenhar(batch, regiaoBoss, getX(), getY(), TAMANHO, rotacao);
            batch.setColor(Color.WHITE);
        }

        for (ProjetilBoss p : projeteis) {
            TextureRegion regiao = p.tipo == TipoProjetil.PIZZA ? regiaoPizza : regiaoCalabresa;
            Vector2 pos = p.corpo.getPosition();
            desenhar(batch, regiao, pos.x, pos.y, p.tipo.tamanho, p.idade * 360f);
        }
    }

    private static void desenhar(SpriteBatch batch, TextureRegion regiao,
                                 float x, float y, float tamanho, float graus) {
        float metade = tamanho / 2f;
        batch.draw(regiao, x - metade, y - metade, metade, metade, tamanho, tamanho, 1f, 1f, graus);
    }

    public void dispose() {
        limparProjeteis();
        destruirCorpo();

        regiaoBoss.getTexture().dispose();
        regiaoPizza.getTexture().dispose();
        regiaoCalabresa.getTexture().dispose();
    }
}


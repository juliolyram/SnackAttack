"""
Gera os efeitos sonoros do SnackAttack em assets/audio/*.wav.
Os sons são sintetizados aqui (tons curtos, suaves e com volume baixo), então não há
direitos autorais de terceiros. Para ajustar um som, edite a receita e rode:

    python tools/gerar_sons.py
"""
import math
import os
import struct
import wave

TAXA = 44100
PASTA = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "assets", "audio")
# Cada som é normalizado para um pico próprio (0 a 1). Todos ficam bem abaixo do máximo,
# para soarem delicados mesmo com o volume do jogo no padrão.


def nota(f0, f1, duracao, amplitude=0.4, queda=6.0, harmonico=0.0, inicio=0.0):
    """Um tom que desliza de f0 a f1 Hz, com ataque suave e decaimento exponencial."""
    n = int(duracao * TAXA)
    ataque = max(1, int(0.006 * TAXA))
    fase = 0.0
    amostras = []
    for i in range(n):
        t = i / n
        freq = f0 + (f1 - f0) * t
        fase += 2 * math.pi * freq / TAXA
        s = math.sin(fase) + harmonico * math.sin(2 * fase)
        amostras.append(s * amplitude * min(1.0, i / ataque) * math.exp(-queda * t))
    return inicio, amostras


def misturar(pico, *partes):
    total = max(int((ini + len(a) / TAXA) * TAXA) for ini, a in partes) + 1
    saida = [0.0] * total
    for ini, a in partes:
        base = int(ini * TAXA)
        for i, v in enumerate(a):
            saida[base + i] += v
    # normaliza para o pico máximo e zera as pontas (sem estalos)
    atual = max(abs(v) for v in saida) or 1.0
    saida = [v * pico / atual for v in saida]
    fade = int(0.008 * TAXA)
    for i in range(min(fade, len(saida))):
        saida[-1 - i] *= i / fade
    return saida


def salvar(nome, amostras):
    os.makedirs(PASTA, exist_ok=True)
    with wave.open(os.path.join(PASTA, nome + ".wav"), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(TAXA)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 32767)) for v in amostras))


SONS = {
    # jogo
    "pulo": misturar(0.35, nota(360, 540, 0.13, 0.45, 5)),
    "pulo_duplo": misturar(0.32, nota(480, 760, 0.12, 0.40, 5)),
    "dano": misturar(0.45, nota(240, 150, 0.24, 0.50, 4, harmonico=0.25)),
    "pisao": misturar(0.38, nota(300, 170, 0.09, 0.55, 9)),
    "derrota": misturar(0.3, nota(523, 523, 0.12, 0.35, 7), nota(659, 659, 0.12, 0.35, 7, inicio=0.07),
                        nota(784, 784, 0.14, 0.35, 7, inicio=0.14)),
    "queda": misturar(0.4, nota(620, 130, 0.55, 0.40, 3.2)),
    "reaparecer": misturar(0.35, nota(392, 587, 0.22, 0.40, 3.5), nota(587, 784, 0.22, 0.35, 3.5, inicio=0.12)),
    "fala": misturar(0.22, nota(620, 640, 0.05, 0.30, 8)),
    # menus e pausa
    "navegar": misturar(0.2, nota(880, 900, 0.035, 0.30, 10)),
    "clique": misturar(0.28, nota(520, 520, 0.05, 0.35, 9), nota(780, 780, 0.07, 0.35, 8, inicio=0.04)),
    "iniciar": misturar(0.3, nota(440, 440, 0.16, 0.35, 5), nota(554, 554, 0.16, 0.35, 5, inicio=0.09),
                        nota(659, 659, 0.22, 0.35, 5, inicio=0.18)),
    "pausar": misturar(0.28, nota(620, 480, 0.10, 0.40, 6)),
    "retomar": misturar(0.28, nota(480, 640, 0.10, 0.40, 6)),
    "ajuste": misturar(0.22, nota(700, 700, 0.03, 0.30, 10)),
}

if __name__ == "__main__":
    for nome, dados in SONS.items():
        salvar(nome, dados)
        print("%-12s %.2fs" % (nome, len(dados) / TAXA))

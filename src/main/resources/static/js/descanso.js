const CHAVE_DESCANSO = 'logbook-descanso';
const AVISO_VISIVEL_MS = 5000;

const timerDescanso = document.getElementById('timer-descanso');
const bolinhaDescanso = timerDescanso.querySelector('[data-abrir-timer]');
const temposDescanso = timerDescanso.querySelectorAll('.timer-descanso-tempo');
const aneisDescanso = timerDescanso.querySelectorAll('.timer-descanso-progresso');
const avisoDescanso = timerDescanso.querySelector('[data-aviso-descanso]');
const seriesSendoConcluidas = new Set();

let descanso = null;
let relogioDescanso;
let fecharAvisoDescanso;
let telaAcesa = null;

document.addEventListener('htmx:beforeRequest', (evento) => {
    const form = evento.detail.elt;
    if (form.matches('form.serie') && !form.classList.contains('concluida')) {
        seriesSendoConcluidas.add(form.getAttribute('action'));
    }
});

document.addEventListener('htmx:load', (evento) => {
    const elemento = evento.detail.elt;
    const acao = elemento.matches('form.serie') ? elemento.getAttribute('action') : null;
    if (seriesSendoConcluidas.has(acao)) {
        seriesSendoConcluidas.delete(acao);
        const segundos = Number(elemento.closest('.exercicio-treino').dataset.descanso);
        if (elemento.classList.contains('concluida') && segundos > 0) {
            iniciarDescanso(segundos, acao);
            return;
        }
    }
    if (descanso?.serie && !serieDoDescansoConcluida()) {
        pularDescanso();
    }
});

document.addEventListener('click', (evento) => {
    const ajuste = evento.target.closest('[data-ajuste]');
    if (ajuste && descanso) {
        ajustarDescanso(Number(ajuste.dataset.ajuste));
    } else if (evento.target.closest('[data-pular]')) {
        pularDescanso();
    } else if (evento.target.closest('[data-abrir-timer]')) {
        abrirPainelDescanso(true);
    } else if (evento.target.closest('[data-recolher-timer]')) {
        abrirPainelDescanso(false);
    }
});

document.addEventListener('visibilitychange', () => {
    if (document.visibilityState === 'visible' && descanso) {
        atualizarDescanso();
        manterTelaAcesa();
    }
});

function iniciarDescanso(segundos, serie) {
    descanso = { fim: Date.now() + segundos * 1000, total: segundos * 1000, serie };
    guardarDescanso();
    mostrarDescanso();
}

function serieDoDescansoConcluida() {
    const form = document.querySelector(`form.serie[action="${descanso.serie}"]`);
    return form !== null && form.classList.contains('concluida');
}

function mostrarDescanso() {
    clearTimeout(fecharAvisoDescanso);
    clearInterval(relogioDescanso);
    timerDescanso.classList.remove('terminou', 'aberto');
    bolinhaDescanso.setAttribute('aria-expanded', 'false');
    avisoDescanso.textContent = '';
    timerDescanso.hidden = false;
    atualizarDescanso();
    relogioDescanso = setInterval(atualizarDescanso, 250);
    manterTelaAcesa();
}

function atualizarDescanso() {
    const restante = descanso.fim - Date.now();
    if (restante <= 0) {
        terminarDescanso();
        return;
    }
    const segundos = Math.ceil(restante / 1000);
    const texto = `${Math.floor(segundos / 60)}:${String(segundos % 60).padStart(2, '0')}`;
    temposDescanso.forEach((tempo) => {
        tempo.textContent = texto;
    });
    aneisDescanso.forEach((anel) => {
        anel.style.strokeDashoffset = 100 - (restante / descanso.total) * 100;
    });
}

function abrirPainelDescanso(aberto) {
    timerDescanso.classList.toggle('aberto', aberto);
    bolinhaDescanso.setAttribute('aria-expanded', String(aberto));
    if (aberto) {
        timerDescanso.querySelector('[data-pular]').focus();
    } else {
        bolinhaDescanso.focus();
    }
}

function ajustarDescanso(segundos) {
    descanso.fim += segundos * 1000;
    descanso.total = Math.max(descanso.total, descanso.fim - Date.now());
    guardarDescanso();
    atualizarDescanso();
}

function terminarDescanso() {
    pararDescanso();
    timerDescanso.classList.add('terminou');
    avisoDescanso.textContent = 'Descanso acabou';
    fecharAvisoDescanso = setTimeout(() => {
        timerDescanso.hidden = true;
    }, AVISO_VISIVEL_MS);
}

function pularDescanso() {
    pararDescanso();
    timerDescanso.hidden = true;
}

function pararDescanso() {
    clearInterval(relogioDescanso);
    descanso = null;
    guardarDescanso();
    soltarTela();
}

function guardarDescanso() {
    try {
        if (descanso) {
            localStorage.setItem(CHAVE_DESCANSO, JSON.stringify({ treino: timerDescanso.dataset.treino, ...descanso }));
        } else {
            localStorage.removeItem(CHAVE_DESCANSO);
        }
    } catch {
        // Sem armazenamento no navegador, o timer só não volta depois de recarregar a página.
    }
}

function retomarDescanso() {
    let guardado = null;
    try {
        guardado = JSON.parse(localStorage.getItem(CHAVE_DESCANSO));
    } catch {
        return;
    }
    if (guardado && guardado.treino === timerDescanso.dataset.treino && guardado.fim > Date.now()) {
        descanso = { fim: guardado.fim, total: guardado.total, serie: guardado.serie };
        mostrarDescanso();
    }
}

async function manterTelaAcesa() {
    if (!('wakeLock' in navigator) || telaAcesa) {
        return;
    }
    try {
        telaAcesa = await navigator.wakeLock.request('screen');
        telaAcesa.addEventListener('release', () => {
            telaAcesa = null;
        });
        if (!descanso) {
            soltarTela();
        }
    } catch {
        telaAcesa = null;
    }
}

function soltarTela() {
    telaAcesa?.release();
    telaAcesa = null;
}

retomarDescanso();

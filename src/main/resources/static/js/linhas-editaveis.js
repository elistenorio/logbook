const PAINEIS = '.linha-editavel, .etiqueta-editavel';
const formatoData = new Intl.DateTimeFormat('pt-BR', { weekday: 'short', day: 'numeric', month: 'short', timeZone: 'UTC' });

function dataCurta(valor) {
    if (!valor) {
        return '';
    }
    const texto = formatoData.format(new Date(`${valor}T00:00:00Z`)).replaceAll('.', '');
    return texto.charAt(0).toUpperCase() + texto.slice(1);
}

function atualizar(linha) {
    const data = linha.querySelector('input[type="date"]');
    if (data) {
        linha.querySelector('[data-valor-data]').textContent = dataCurta(data.value);
    }
    const [inicio, fim] = linha.querySelectorAll('input[type="time"]');
    if (inicio && fim) {
        linha.querySelector('[data-valor-horario]').textContent = `${inicio.value} – ${fim.value}`;
    }
}

function descartar(painel) {
    painel.querySelectorAll('input').forEach((campo) => {
        campo.value = campo.defaultValue;
    });
}

document.addEventListener('click', (evento) => {
    const botao = evento.target.closest('[data-fechar-linha]');
    if (botao) {
        const linha = botao.closest('details');
        atualizar(linha);
        linha.open = false;
        linha.querySelector('summary').focus();
    }
});

// Editor de rotina: o painel de cada exercício muda campos do formulário da página; ao fechar,
// a linha e o total de séries mostram os números novos, que só são gravados no Salvar rotina.
function resumoDaMeta(painel) {
    const valor = (nome) => painel.querySelector(`[data-meta="${nome}"]`).value.trim();
    const series = valor('series') || '—';
    const [minimo, maximo, descanso] = [valor('min'), valor('max'), valor('descanso')];
    const reps = minimo && maximo && minimo !== maximo ? `${minimo}–${maximo}` : (minimo || maximo);
    const texto = reps ? `${series} × ${reps}` : `${series} ${series === '1' ? 'série' : 'séries'}`;
    return descanso ? `${texto} · ${descanso} s de descanso` : texto;
}

function atualizarRotina(painel) {
    painel.querySelector('[data-resumo-meta]').textContent = resumoDaMeta(painel);
    const total = [...document.querySelectorAll('[data-meta="series"]')]
        .reduce((soma, campo) => soma + (parseInt(campo.value, 10) || 0), 0);
    document.querySelector('[data-total-series]').textContent = `${total} séries`;
}

document.addEventListener('toggle', (evento) => {
    const painel = evento.target;
    if (painel.matches?.('.exercicio-rotina') && !painel.open) {
        atualizarRotina(painel);
        return;
    }
    if (!painel.matches?.(PAINEIS)) {
        return;
    }
    if (painel.open) {
        painel.querySelector('input')?.focus();
    } else if (painel.matches('.linha-editavel')) {
        atualizar(painel);
    } else {
        descartar(painel);
    }
}, true);

let painelSalvando = null;

document.addEventListener('htmx:beforeRequest', (evento) => {
    if (evento.detail.elt.id === 'horario-treino') {
        painelSalvando = evento.detail.elt.querySelector('.etiqueta-editavel[open]')?.id ?? null;
    }
});

document.addEventListener('htmx:afterSettle', () => {
    const painel = painelSalvando && document.getElementById(painelSalvando);
    painelSalvando = null;
    if (painel && !painel.open) {
        painel.querySelector('summary').focus();
    }
});

document.addEventListener('keydown', (evento) => {
    if (evento.key === 'Escape') {
        document.querySelectorAll(`${PAINEIS}, .exercicio-rotina`).forEach((painel) => {
            painel.open = false;
        });
    }
});

const alvo = location.hash && document.querySelector(`.linha-editavel#${CSS.escape(location.hash.slice(1))}`);
if (alvo) {
    alvo.open = true;
}

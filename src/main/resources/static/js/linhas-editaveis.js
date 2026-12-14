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

document.addEventListener('click', (evento) => {
    const botao = evento.target.closest('[data-fechar-linha]');
    if (botao) {
        const linha = botao.closest('details');
        atualizar(linha);
        linha.open = false;
        linha.querySelector('summary').focus();
    }
});

document.addEventListener('toggle', (evento) => {
    const linha = evento.target;
    if (linha.matches?.('.linha-editavel')) {
        if (linha.open) {
            linha.querySelector('input')?.focus();
        } else {
            atualizar(linha);
        }
    }
}, true);

document.addEventListener('keydown', (evento) => {
    if (evento.key === 'Escape') {
        document.querySelectorAll('.linha-editavel[open]').forEach((linha) => {
            linha.open = false;
        });
    }
});

const alvo = location.hash && document.querySelector(`.linha-editavel#${CSS.escape(location.hash.slice(1))}`);
if (alvo) {
    alvo.open = true;
}

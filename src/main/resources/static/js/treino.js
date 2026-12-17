document.addEventListener('htmx:sendError', () => {
    alert('Sem conexão. Confira a internet e tente de novo.');
});

document.addEventListener('htmx:responseError', () => {
    alert('Não deu para salvar. Tente de novo.');
});

document.addEventListener('htmx:load', () => {
    htmx.config.scrollIntoViewOnBoost = false;
}, { once: true });

document.addEventListener('htmx:afterSwap', (evento) => {
    const painel = document.getElementById('painel-adicionar');
    if (evento.detail.target.id === 'painel-conteudo' && !painel.open) {
        painel.showModal();
        painel.scrollTop = 0;
    }
});

document.addEventListener('click', (evento) => {
    if (evento.target.closest('[data-fechar-painel]')) {
        document.getElementById('painel-adicionar').close();
    }
});

document.addEventListener('input', (evento) => {
    const form = evento.target.closest('form.serie.concluida');
    if (!form) {
        return;
    }
    const mudou = [...form.querySelectorAll('.campo-serie')].some((campo) => campo.value !== campo.defaultValue);
    form.classList.toggle('editada', mudou);
});

let esperaDaBusca;
document.addEventListener('input', (evento) => {
    const campo = evento.target;
    if (campo.id !== 'busca-exercicio' || !campo.closest('#painel-conteudo')) {
        return;
    }
    clearTimeout(esperaDaBusca);
    esperaDaBusca = setTimeout(() => campo.form.requestSubmit(), 300);
});

// Na edição não há check: cada série salva sozinha quando o foco sai da linha com algo mudado.
const linhaMudou = (linha) => [...linha.querySelectorAll('.campo-serie')].some((campo) => campo.value !== campo.defaultValue);
let seriesSalvando = 0;
let depoisDeSalvar = null;

const salvarLinha = (linha) => {
    if (!linha.classList.contains('htmx-request') && linhaMudou(linha)) {
        linha.requestSubmit();
    }
};

document.addEventListener('focusout', (evento) => {
    const linha = evento.target.closest('form.serie-edicao');
    if (linha && !linha.contains(evento.relatedTarget)) {
        salvarLinha(linha);
    }
});

document.addEventListener('htmx:beforeRequest', (evento) => {
    if (evento.detail.elt.matches('form.serie-edicao')) {
        seriesSalvando++;
    }
});

// A linha é trocada pela resposta, e os eventos depois da troca já não chegam ao document.
const terminouDeSalvar = (deuErro) => {
    seriesSalvando = Math.max(0, seriesSalvando - 1);
    if (deuErro) {
        depoisDeSalvar = null;
    } else if (seriesSalvando === 0 && depoisDeSalvar) {
        setTimeout(depoisDeSalvar);
        depoisDeSalvar = null;
    }
};

document.addEventListener('htmx:beforeSwap', (evento) => {
    if (evento.detail.elt.matches('form.serie-edicao')) {
        terminouDeSalvar(evento.detail.isError || evento.detail.serverResponse.includes('serie-erros'));
    }
});

['htmx:sendError', 'htmx:timeout'].forEach((nome) => document.addEventListener(nome, (evento) => {
    if (evento.detail.elt.matches('form.serie-edicao')) {
        terminouDeSalvar(true);
    }
}));

// Concluir ou voltar espera as séries terminarem de salvar; se alguma voltar com erro, fica na tela.
const esperarSeries = (evento, acao) => {
    document.querySelectorAll('form.serie-edicao').forEach(salvarLinha);
    if (seriesSalvando > 0) {
        evento.preventDefault();
        depoisDeSalvar = acao;
    }
};

document.addEventListener('submit', (evento) => {
    const form = evento.target;
    if (form.id === 'concluir-edicao') {
        esperarSeries(evento, () => form.requestSubmit());
    }
});

document.addEventListener('click', (evento) => {
    const link = evento.target.closest('a[data-esperar-series]');
    if (link) {
        esperarSeries(evento, () => { location.href = link.href; });
    }
});

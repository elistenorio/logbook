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

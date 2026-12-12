let esperaDaBusca;
let ultimoPedido = 0;

document.addEventListener('input', (evento) => {
    const campo = evento.target;
    if (campo.id !== 'busca-exercicio' || campo.closest('#painel-conteudo')) {
        return;
    }
    clearTimeout(esperaDaBusca);
    esperaDaBusca = setTimeout(() => atualizarResultados(campo.form), 300);
});

async function atualizarResultados(formulario) {
    const url = new URL(formulario.action, location.href);
    url.search = new URLSearchParams(new FormData(formulario)).toString();
    const pedido = ++ultimoPedido;
    try {
        const resposta = await fetch(url);
        if (!resposta.ok || pedido !== ultimoPedido) {
            return;
        }
        const pagina = new DOMParser().parseFromString(await resposta.text(), 'text/html');
        const novos = pagina.getElementById('resultados-busca');
        const atuais = document.getElementById('resultados-busca');
        if (novos && atuais) {
            atuais.replaceWith(novos);
            history.replaceState(null, '', url);
        }
    } catch (erro) {
        return;
    }
}

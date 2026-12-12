document.addEventListener('htmx:sendError', () => {
    alert('Sem conexão. Confira a internet e tente de novo.');
});

document.addEventListener('htmx:responseError', () => {
    alert('Não deu para salvar. Tente de novo.');
});

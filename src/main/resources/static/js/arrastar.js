const treino = document.querySelector('main.treino');
let focoDepoisDeSalvar = null;
let arrasto = null;
let toque = null;
let ignorarClique = false;

function ordemAtual(lista) {
    return [...lista.children].map((item) => item.dataset.id).join(',');
}

function sairDoReordenar() {
    treino.classList.remove('reordenando');
}

document.addEventListener('click', (evento) => {
    if (ignorarClique) {
        evento.preventDefault();
        evento.stopPropagation();
        return;
    }
    const reordenar = evento.target.closest('[data-reordenar]');
    if (reordenar) {
        reordenar.closest('details').open = false;
        treino.classList.add('reordenando');
        treino.querySelector('.reordenar-alca')?.focus();
        return;
    }
    if (evento.target.closest('[data-sair-reordenar]')) {
        sairDoReordenar();
    }
}, true);

document.addEventListener('keydown', (evento) => {
    if (!treino.classList.contains('reordenando')) {
        return;
    }
    if (evento.key === 'Escape') {
        sairDoReordenar();
        return;
    }
    const alca = evento.target.closest?.('.reordenar-alca');
    if (!alca || (evento.key !== 'ArrowUp' && evento.key !== 'ArrowDown')) {
        return;
    }
    evento.preventDefault();
    const item = alca.closest('li');
    const lista = item.parentElement;
    if (evento.key === 'ArrowUp' && item.previousElementSibling) {
        lista.insertBefore(item, item.previousElementSibling);
    } else if (evento.key === 'ArrowDown' && item.nextElementSibling) {
        lista.insertBefore(item.nextElementSibling, item);
    } else {
        return;
    }
    alca.focus();
    focoDepoisDeSalvar = item.dataset.id;
    item.closest('form').requestSubmit();
});

document.addEventListener('htmx:afterSwap', () => {
    if (focoDepoisDeSalvar && treino.classList.contains('reordenando')) {
        treino.querySelector(`.reordenar-lista li[data-id="${focoDepoisDeSalvar}"] .reordenar-alca`)?.focus();
    }
    focoDepoisDeSalvar = null;
});

document.addEventListener('pointerdown', (evento) => {
    const alca = evento.target.closest('.reordenar-alca');
    if (alca) {
        const item = alca.closest('li');
        arrasto = { item, lista: item.parentElement, inicioY: evento.clientY, topo: item.offsetTop, ordem: ordemAtual(item.parentElement) };
        alca.setPointerCapture(evento.pointerId);
        item.classList.add('arrastando');
        evento.preventDefault();
        return;
    }

    document.querySelectorAll('.serie-deslize.aberta').forEach((linha) => {
        if (!linha.contains(evento.target)) {
            linha.classList.remove('aberta');
        }
    });
    const serie = evento.target.closest('.serie-deslize > .serie');
    if (serie && (evento.pointerType !== 'mouse' || evento.button === 0)) {
        const linha = serie.parentElement;
        toque = { serie, linha, x: evento.clientX, y: evento.clientY, posicao: 0, ativo: false, aberta: linha.classList.contains('aberta') };
    }
});

document.addEventListener('pointermove', (evento) => {
    if (arrasto) {
        const { item, lista } = arrasto;
        const antes = [...lista.children].find((outro) => outro !== item
            && evento.clientY < outro.getBoundingClientRect().top + outro.offsetHeight / 2) ?? null;
        if (antes !== item.nextElementSibling) {
            lista.insertBefore(item, antes);
        }
        item.style.transform = `translateY(${evento.clientY - arrasto.inicioY - (item.offsetTop - arrasto.topo)}px)`;
        return;
    }
    if (!toque) {
        return;
    }
    const dx = evento.clientX - toque.x;
    const dy = evento.clientY - toque.y;
    if (!toque.ativo) {
        if (Math.abs(dy) > 10 && Math.abs(dy) > Math.abs(dx)) {
            toque = null;
            return;
        }
        if (Math.abs(dx) <= 10) {
            return;
        }
        toque.ativo = true;
        toque.linha.classList.add('deslizando');
        toque.serie.setPointerCapture(evento.pointerId);
    }
    toque.posicao = Math.min(0, Math.max(-80, (toque.aberta ? -64 : 0) + dx));
    toque.serie.style.transform = `translateX(${toque.posicao}px)`;
});

function soltar() {
    if (arrasto) {
        const { item, lista, ordem } = arrasto;
        arrasto = null;
        item.style.transform = '';
        item.classList.remove('arrastando');
        sairDoReordenar();
        if (ordemAtual(lista) !== ordem) {
            item.closest('form').requestSubmit();
        }
        return;
    }
    if (toque?.ativo) {
        const { linha, serie, posicao } = toque;
        linha.classList.remove('deslizando');
        serie.style.transform = '';
        linha.classList.toggle('aberta', posicao < -32);
        ignorarClique = true;
        setTimeout(() => {
            ignorarClique = false;
        });
    }
    toque = null;
}

document.addEventListener('pointerup', soltar);
document.addEventListener('pointercancel', soltar);

(() => {
    const canvas = document.getElementById('grafico-corpo');
    const fonte = document.getElementById('dados-grafico');
    if (!canvas || !fonte || typeof Chart === 'undefined') {
        return;
    }
    const dados = JSON.parse(fonte.textContent);
    const estilo = getComputedStyle(document.documentElement);
    const cor = nome => estilo.getPropertyValue(nome).trim();
    const verde = cor('--bs-primary');
    const verdeRgb = cor('--bs-primary-rgb');
    const cinza = cor('--bs-secondary-color');
    const fundo = cor('--bs-secondary-bg');

    const valores = dados.series.flatMap(serie => serie.pontos.map(ponto => ponto[1]));
    const dias = dados.series.flatMap(serie => serie.pontos.map(ponto => ponto[0]));
    let minimo = Math.floor(Math.min(...valores) * 2) / 2;
    let maximo = Math.ceil(Math.max(...valores) * 2) / 2;
    if (maximo - minimo < 1) {
        minimo -= 0.5;
    }
    const passo = Math.max(0.5, Math.ceil((maximo - minimo)) / 2);
    maximo = minimo + passo * 2;
    let inicio = Math.min(...dias);
    let fim = Math.max(...dias);
    if (inicio === fim) {
        inicio -= 1;
        fim += 1;
    }

    const contexto = canvas.getContext('2d');
    const area = contexto.createLinearGradient(0, 0, 0, canvas.parentElement.clientHeight);
    area.addColorStop(0, `rgba(${verdeRgb}, 0.22)`);
    area.addColorStop(1, `rgba(${verdeRgb}, 0)`);

    const datasets = dados.series.map(serie => {
        const linha = serie.lado === 'DIREITO' ? cinza : verde;
        const ultimo = serie.pontos.length - 1;
        return {
            data: serie.pontos.map(ponto => ({ x: ponto[0], y: ponto[1] })),
            borderColor: linha,
            borderWidth: 2,
            clip: 8,
            tension: 0,
            fill: serie.lado === 'UNICO' ? 'start' : false,
            backgroundColor: area,
            pointRadius: item => item.dataIndex === ultimo ? 5 : 0,
            pointBackgroundColor: linha,
            pointBorderColor: fundo,
            pointBorderWidth: 2
        };
    });

    new Chart(canvas, {
        type: 'line',
        data: { datasets },
        options: {
            animation: false,
            maintainAspectRatio: false,
            events: [],
            layout: { padding: { top: 6, bottom: 6 } },
            plugins: { legend: { display: false }, tooltip: { enabled: false } },
            scales: {
                x: { type: 'linear', display: false, min: inicio, max: fim },
                y: {
                    position: 'right',
                    min: minimo,
                    max: maximo,
                    border: { display: false },
                    grid: { color: cor('--bs-border-color'), drawTicks: false },
                    ticks: {
                        count: 3,
                        padding: 8,
                        color: cor('--bs-tertiary-color'),
                        font: { family: 'Inter', size: 11, weight: 500 },
                        callback: valor => valor.toLocaleString('pt-BR', { maximumFractionDigits: 1 })
                    }
                }
            }
        }
    });
})();

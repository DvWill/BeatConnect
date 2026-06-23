document.addEventListener('DOMContentLoaded', () => {
    const menuButton = document.querySelector('.menu-toggle');
    const menu = document.querySelector('.nav-links');
    if (menuButton && menu) {
        menuButton.addEventListener('click', () => {
            const open = menu.classList.toggle('open');
            menuButton.setAttribute('aria-expanded', String(open));
            menuButton.setAttribute('aria-label', open ? 'Fechar menu' : 'Abrir menu');
        });
    }

    document.querySelectorAll('[data-confirm]').forEach((element) => {
        element.addEventListener('click', (event) => {
            if (!window.confirm(element.dataset.confirm)) event.preventDefault();
        });
    });

    document.querySelectorAll('form').forEach((form) => {
        form.addEventListener('submit', () => {
            const button = form.querySelector('button[type="submit"][data-loading-text]');
            if (!button || button.disabled) return;
            button.dataset.originalText = button.textContent;
            button.textContent = button.dataset.loadingText;
            button.disabled = true;
            button.setAttribute('aria-busy', 'true');
        });
    });

    document.querySelectorAll('audio').forEach((audio) => {
        audio.addEventListener('play', () => {
            document.querySelectorAll('audio').forEach((other) => {
                if (other !== audio) other.pause();
            });
        });
    });

    document.querySelectorAll('[data-audio-toggle]').forEach((button) => {
        const audio = button.closest('.social-post')?.querySelector('.social-audio');
        const path = button.querySelector('path');
        if (!audio || !path) return;

        const syncButton = () => {
            const playing = !audio.paused && !audio.ended;
            button.classList.toggle('playing', playing);
            button.setAttribute('aria-label', playing ? 'Pausar beat' : 'Reproduzir beat');
            path.setAttribute('d', playing ? 'M7 5h4v14H7zm6 0h4v14h-4z' : 'M8 5v14l11-7z');
        };

        button.addEventListener('click', () => audio.paused ? audio.play() : audio.pause());
        audio.addEventListener('play', syncButton);
        audio.addEventListener('pause', syncButton);
        audio.addEventListener('ended', syncButton);
    });

    document.querySelectorAll('[data-share-beat]').forEach((button) => {
        button.addEventListener('click', async () => {
            const url = new URL(button.dataset.shareUrl, window.location.origin).href;
            const payload = { title: button.dataset.shareTitle || 'BeatConnect', url };
            try {
                if (navigator.share) await navigator.share(payload);
                else await navigator.clipboard.writeText(url);
                button.classList.add('copied');
                button.setAttribute('aria-label', 'Link copiado');
                window.setTimeout(() => {
                    button.classList.remove('copied');
                    button.setAttribute('aria-label', 'Compartilhar beat');
                }, 1800);
            } catch (error) {
                if (error?.name !== 'AbortError') console.warn('Não foi possível compartilhar o beat.', error);
            }
        });
    });

    let savedBeats = new Set();
    try { savedBeats = new Set(JSON.parse(localStorage.getItem('beatconnect.savedBeats') || '[]')); }
    catch (error) { localStorage.removeItem('beatconnect.savedBeats'); }
    document.querySelectorAll('[data-save-beat]').forEach((button) => {
        const beatId = button.dataset.saveBeat;
        const syncSaved = () => {
            const saved = savedBeats.has(beatId);
            button.classList.toggle('saved', saved);
            button.setAttribute('aria-pressed', String(saved));
            button.setAttribute('aria-label', saved ? 'Remover dos salvos' : 'Salvar beat');
        };
        syncSaved();
        button.addEventListener('click', () => {
            if (savedBeats.has(beatId)) savedBeats.delete(beatId); else savedBeats.add(beatId);
            localStorage.setItem('beatconnect.savedBeats', JSON.stringify([...savedBeats]));
            syncSaved();
        });
    });

    document.querySelectorAll('.password-toggle').forEach((button) => {
        button.addEventListener('click', () => {
            const input = button.parentElement.querySelector('input');
            const showing = input.type === 'text';
            input.type = showing ? 'password' : 'text';
            button.textContent = showing ? 'Mostrar' : 'Ocultar';
            button.setAttribute('aria-label', showing ? 'Mostrar senha' : 'Ocultar senha');
        });
    });

    document.querySelectorAll('[data-current-year]').forEach((element) => {
        element.textContent = String(new Date().getFullYear());
    });

    const backButton = document.querySelector('[data-go-back]');
    if (backButton) backButton.addEventListener('click', () => window.history.back());
});

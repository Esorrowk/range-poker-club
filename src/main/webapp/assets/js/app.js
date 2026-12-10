/* RANGE poker club — клиентские скрипты (без сторонних библиотек) */
(function () {
    'use strict';

    const $ = (sel, root = document) => root.querySelector(sel);
    const $$ = (sel, root = document) => Array.from(root.querySelectorAll(sel));
    const ctx = document.body.dataset.ctx || '';

    /* ---------- Мобильное меню и меню пользователя ---------- */
    const burger = $('[data-toggle-nav]');
    if (burger) burger.addEventListener('click', () => $('#nav').classList.toggle('open'));

    $$('[data-toggle]').forEach(btn => {
        btn.addEventListener('click', e => {
            e.stopPropagation();
            document.getElementById(btn.dataset.toggle).classList.toggle('open');
        });
    });
    document.addEventListener('click', e => {
        $$('.user-menu.open').forEach(m => { if (!m.contains(e.target)) m.classList.remove('open'); });
    });

    /* ---------- Flash-сообщения: закрытие и автоскрытие ---------- */
    $$('.flash-wrap .flash').forEach(f => {
        const close = () => { f.classList.add('hide'); setTimeout(() => f.remove(), 300); };
        const btn = $('[data-close-flash]', f);
        if (btn) btn.addEventListener('click', close);
        setTimeout(close, 6000);
    });

    /* ---------- Подтверждение опасных действий ---------- */
    $$('form[data-confirm]').forEach(form => {
        form.addEventListener('submit', e => {
            if (!confirm(form.dataset.confirm)) e.preventDefault();
        });
    });

    /* ---------- Автоотправка select ---------- */
    $$('select[data-autosubmit]').forEach(s => s.addEventListener('change', () => s.form.submit()));

    /* ---------- Маска телефона: +7 (900) 000-00-00 ---------- */
    $$('input[data-phone]').forEach(input => {
        input.addEventListener('input', () => {
            let d = input.value.replace(/\D/g, '');
            if (!d) { input.value = ''; return; }
            if (d[0] === '8') d = '7' + d.slice(1);
            if (d[0] !== '7') d = '7' + d;
            d = d.slice(0, 11);
            let r = '+7';
            if (d.length > 1) r += ' (' + d.slice(1, 4);
            if (d.length >= 4) r += ') ' + d.slice(4, 7);
            if (d.length >= 7) r += '-' + d.slice(7, 9);
            if (d.length >= 9) r += '-' + d.slice(9, 11);
            input.value = r;
        });
    });

    /* ---------- Оплата: способ, маски и превью карты ---------- */
    const payForm = $('#payForm');
    if (payForm) {
        const cardFields = $('#cardFields'), sbpFields = $('#sbpFields');
        $$('input[name="method"]', payForm).forEach(r => r.addEventListener('change', () => {
            const sbp = r.value === 'SBP' && r.checked;
            cardFields.hidden = sbp;
            sbpFields.hidden = !sbp;
        }));

        const card = $('#card'), exp = $('#expiry'), cvc = $('#cvc'), holder = $('#holder');
        card.addEventListener('input', () => {
            const d = card.value.replace(/\D/g, '').slice(0, 19);
            card.value = d.replace(/(.{4})/g, '$1 ').trim();
            const masked = (d + '•'.repeat(Math.max(0, 16 - d.length))).replace(/(.{4})/g, '$1 ').trim();
            $('#cardPreview').textContent = masked;
        });
        exp.addEventListener('input', () => {
            let d = exp.value.replace(/\D/g, '').slice(0, 4);
            if (d.length >= 3) d = d.slice(0, 2) + '/' + d.slice(2);
            exp.value = d;
            $('#expPreview').textContent = d || 'ММ/ГГ';
        });
        cvc.addEventListener('input', () => { cvc.value = cvc.value.replace(/\D/g, '').slice(0, 3); });

        // проверка согласия до отправки, чтобы не терять введённые данные
        payForm.addEventListener('submit', e => {
            const agree = $('input[name="agree"]', payForm);
            if (!agree.checked) {
                e.preventDefault();
                agree.closest('.check').classList.add('red');
                agree.focus();
            }
        });
        holder.addEventListener('input', () => {
            $('#holderPreview').textContent = holder.value.toUpperCase() || 'IVAN PETROV';
        });
    }

    /* ---------- Франшиза: выбор формата из карточки ---------- */
    $$('[data-plan]').forEach(a => a.addEventListener('click', () => {
        const sel = $('#fPackage');
        if (sel) sel.value = a.dataset.plan;
    }));

    /* ---------- Подсказки на графике рейтинга ---------- */
    const tip = $('#chartTip');
    if (tip) {
        $$('.chart .dot').forEach(dot => {
            dot.addEventListener('mouseenter', () => {
                tip.innerHTML = '';
                const b = document.createElement('b');
                b.textContent = dot.dataset.value;
                const s = document.createElement('div');
                s.textContent = dot.dataset.tip;
                tip.append(b, s);
                tip.style.opacity = 1;
            });
            dot.addEventListener('mousemove', e => {
                tip.style.left = (e.clientX + 14) + 'px';
                tip.style.top = (e.clientY - 10) + 'px';
            });
            dot.addEventListener('mouseleave', () => { tip.style.opacity = 0; });
        });
    }

    /* ---------- Админка: автозаполнение мест по порядку ---------- */
    const autofill = $('[data-autofill]');
    if (autofill) autofill.addEventListener('click', () => {
        $$('input[data-place]').forEach((inp, i) => { inp.value = i + 1; });
    });

    /* ---------- Анимация счётчиков на главной ---------- */
    const counters = $$('[data-count]');
    if (counters.length && 'IntersectionObserver' in window) {
        const io = new IntersectionObserver(entries => entries.forEach(en => {
            if (!en.isIntersecting) return;
            const el = en.target, target = +el.dataset.count, start = performance.now();
            const step = now => {
                const p = Math.min(1, (now - start) / 1200);
                el.textContent = Math.round(target * (1 - Math.pow(1 - p, 3))).toLocaleString('ru-RU');
                if (p < 1) requestAnimationFrame(step);
            };
            requestAnimationFrame(step);
            io.unobserve(el);
        }), { threshold: .4 });
        counters.forEach(c => io.observe(c));
    }

    /* ---------- Актуальный баланс через REST API (/api/me) ---------- */
    const balances = $$('[data-balance]');
    if (balances.length) {
        const refresh = () => fetch(ctx + '/api/me', { credentials: 'same-origin' })
            .then(r => r.ok ? r.json() : null)
            .then(data => {
                if (data) balances.forEach(b => { b.textContent = data.chipBalance.toLocaleString('ru-RU'); });
            })
            .catch(() => {});
        document.addEventListener('visibilitychange', () => { if (!document.hidden) refresh(); });
    }
})();

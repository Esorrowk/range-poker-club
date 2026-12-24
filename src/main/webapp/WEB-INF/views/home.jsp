<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="hero">
    <div class="container hero-grid">
        <div>
            <div class="eyebrow">Клуб спортивного покера · Санкт-Петербург</div>
            <h1>Покер — это <span class="text-gradient">спорт ума</span></h1>
            <p class="lead">RANGE — место, где покер играют ради мастерства, а не денег. Турниры каждую неделю,
                честный рейтинг, личная статистика и сильное сообщество игроков.</p>
            <div class="hero-actions">
                <c:choose>
                    <c:when test="${empty me}">
                        <a class="btn btn-primary btn-lg" href="${ctx}/register">Стать игроком клуба
                            <svg width="18" height="18"><use href="${ic}#i-arrow"/></svg></a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-primary btn-lg" href="${ctx}/cabinet">Моя статистика
                            <svg width="18" height="18"><use href="${ic}#i-arrow"/></svg></a>
                    </c:otherwise>
                </c:choose>
                <a class="btn btn-ghost btn-lg" href="${ctx}/tournaments">Расписание турниров</a>
            </div>
            <div class="hero-badges">
                <span><svg><use href="${ic}#i-check-circle"/></svg>Не на деньги</span>
                <span><svg><use href="${ic}#i-check-circle"/></svg>Рейтинг RANGE</span>
                <span><svg><use href="${ic}#i-check-circle"/></svg>Турнир для новичков бесплатно</span>
            </div>
        </div>

        <div class="hero-visual" aria-hidden="true">
            <div class="felt"></div>
            <div class="pcard c1"><div class="rank">A</div><div class="suit-sm">♠</div><div class="suit-lg">♠</div></div>
            <div class="pcard c2 red"><div class="rank">K</div><div class="suit-sm">♥</div><div class="suit-lg">♥</div></div>
            <div class="chip-stack s1"><i></i><i></i><i></i><i></i><i></i><i></i><i></i></div>
            <div class="chip-stack s2"><i></i><i></i><i></i><i></i></div>
            <div class="chip-stack s3"><i></i><i></i><i></i><i></i><i></i></div>
            <div class="chip-stack s4"><i></i><i></i><i></i><i></i><i></i><i></i><i></i><i></i><i></i></div>
            <svg class="floating-chip f1"><use href="${ic}#chip"/></svg>
            <svg class="floating-chip f2"><use href="${ic}#chip-red"/></svg>
        </div>
    </div>

    <div class="container mt-4">
        <div class="counters">
            <div class="counter"><b class="mono" data-count="${playersCount}">${playersCount}</b><span>игроков в рейтинге</span></div>
            <div class="counter"><b class="mono" data-count="${finishedCount}">${finishedCount}</b><span>турниров сыграно</span></div>
            <div class="counter"><b class="mono" data-count="${gamesCount}">${gamesCount}</b><span>турнирных результатов</span></div>
            <div class="counter"><b class="mono" data-count="${citiesCount}">${citiesCount}</b><span>города сети RANGE</span></div>
        </div>
    </div>
</section>

<section class="section">
    <div class="container">
        <div class="section-head">
            <div class="eyebrow">Почему RANGE</div>
            <h2>Не казино. Клуб для тех, кто думает</h2>
            <p class="lead">Мы развиваем покер как интеллектуальный вид спорта: вероятности, психология, дисциплина и стратегия.</p>
        </div>
        <div class="grid grid-4">
            <div class="card card-hover feature">
                <div class="icon"><svg><use href="${ic}#i-brain"/></svg></div>
                <h3>Интеллектуальная игра</h3>
                <p>Никаких денежных ставок. Фишки — игровой инвентарь, призы — рейтинговые очки и кубки.</p>
            </div>
            <div class="card card-hover feature">
                <div class="icon"><svg><use href="${ic}#i-trophy"/></svg></div>
                <h3>Рейтинг RANGE</h3>
                <p>Каждый турнир приносит очки: за место, выход в призы и нокауты. Таблица лидеров обновляется сразу.</p>
            </div>
            <div class="card card-hover feature">
                <div class="icon"><svg><use href="${ic}#i-chart"/></svg></div>
                <h3>Личная статистика</h3>
                <p>График рейтинга, процент побед и призовых мест, средний результат, нокауты — всё в кабинете.</p>
            </div>
            <div class="card card-hover feature">
                <div class="icon"><svg><use href="${ic}#i-graduation"/></svg></div>
                <h3>Обучение</h3>
                <p>Новичковые турниры, разборы раздач с тренерами и дружелюбные дилеры, которые объяснят правила.</p>
            </div>
        </div>
    </div>
</section>

<section class="section" style="padding-top:0">
    <div class="container">
        <div class="section-row">
            <div class="section-head">
                <div class="eyebrow">Ближайшие турниры</div>
                <h2>Занимайте место за столом</h2>
            </div>
            <a class="btn btn-outline" href="${ctx}/tournaments">Всё расписание <svg width="18" height="18"><use href="${ic}#i-arrow"/></svg></a>
        </div>
        <div class="t-list">
            <c:forEach var="t" items="${upcoming}">
                <%@ include file="/WEB-INF/views/partials/tournament-row.jspf" %>
            </c:forEach>
        </div>
    </div>
</section>

<section class="section" style="padding-top:20px">
    <div class="container grid grid-2" style="align-items:center; gap:50px">
        <div>
            <div class="eyebrow">Билет на турнир</div>
            <h2>Один билет — весь вечер игры</h2>
            <p class="lead muted">Оплатите вход онлайн и приходите к началу. Дополнительных фишек и докупок нет: у всех равные условия.</p>
            <ul class="check-list">
                <li><svg><use href="${ic}#i-check-circle"/></svg>Место за столом и профессиональный дилер</li>
                <li><svg><use href="${ic}#i-check-circle"/></svg>Одинаковый стартовый стек у каждого игрока</li>
                <li><svg><use href="${ic}#i-check-circle"/></svg>Очки в рейтинг RANGE и статистика в кабинете</li>
                <li><svg><use href="${ic}#i-check-circle"/></svg>Возврат билета до начала турнира</li>
            </ul>
        </div>
        <c:if test="${not empty upcoming}">
            <c:set var="t" value="${upcoming[0]}"/>
            <a class="ticket ticket-promo" href="${ctx}/tickets/checkout?tournament=${t.id}">
                <div class="ticket-main">
                    <div class="ticket-top"><span class="ticket-brand">RANGE · ближайший турнир</span></div>
                    <h3><c:out value="${t.title}"/></h3>
                    <div class="t-meta">
                        <span><svg><use href="${ic}#i-clock"/></svg>${t.startText}</span>
                        <span><svg><use href="${ic}#i-layers"/></svg>${t.formatLabel}</span>
                    </div>
                    <span class="btn btn-primary btn-sm mt-3"><svg width="16" height="16"><use href="${ic}#i-ticket"/></svg>Купить билет</span>
                </div>
                <div class="ticket-stub">
                    <span class="ticket-day">${t.day}</span>
                    <span class="ticket-month">${t.month} · ${t.time}</span>
                    <b class="ticket-price">${t.priceText}</b>
                    <span class="small">мест: ${t.spotsLeft}</span>
                </div>
            </a>
        </c:if>
    </div>
</section>

<section class="section">
    <div class="container grid grid-2" style="align-items:center; gap:50px">
        <div>
            <div class="eyebrow">Рейтинг сезона</div>
            <h2>Лучшие игроки клуба</h2>
            <p class="lead muted">Рейтинг считается по формуле RANGE: очки за занятое место, бонусы призёрам и награды за нокауты.
                Стартовый рейтинг каждого игрока — 1000.</p>
            <a class="btn btn-ghost mt-2" href="${ctx}/rating">Полная таблица рейтинга</a>
        </div>
        <div class="card" style="padding:12px">
            <c:forEach var="u" items="${leaders}" varStatus="s">
                <a class="leader ${not empty me && me.id == u.id ? 'me' : ''}" href="${ctx}/player?id=${u.id}">
                    <span class="pos p${s.index + 1}">${s.index + 1}</span>
                    <span class="avatar sm ${s.index % 2 == 1 ? 'alt' : ''}">${u.initials}</span>
                    <span class="name"><b><c:out value="${u.nickname}"/></b><small><c:out value="${u.city}"/></small></span>
                    <span class="score mono">${u.rating}</span>
                </a>
            </c:forEach>
        </div>
    </div>
</section>

<section class="section">
    <div class="container">
        <div class="section-head center">
            <div class="eyebrow">Как это работает</div>
            <h2>Четыре шага до первого турнира</h2>
        </div>
        <div class="steps">
            <div class="step"><h4>Регистрация</h4><p>Создайте аккаунт за минуту: нужны имя, никнейм и e-mail.</p></div>
            <div class="step"><h4>Турнир</h4><p>Выберите турнир в расписании: формат, дату и клуб.</p></div>
            <div class="step"><h4>Билет</h4><p>Оплатите вход картой или через СБП — место закрепится за вами.</p></div>
            <div class="step"><h4>Рейтинг</h4><p>Играйте, набирайте очки и следите за прогрессом в личном кабинете.</p></div>
        </div>
    </div>
</section>

<section class="section-sm">
    <div class="container">
        <div class="cta">
            <div>
                <div class="eyebrow">Франшиза RANGE</div>
                <h2>Откройте клуб RANGE в своём городе</h2>
                <p>Готовая модель клуба спортивного покера: бренд, IT-платформа с рейтингом и личными кабинетами, обучение дилеров и поддержка запуска.</p>
            </div>
            <a class="btn btn-primary btn-lg" href="${ctx}/franchise">Узнать условия</a>
        </div>
    </div>
</section>

<section class="section">
    <div class="container">
        <div class="section-head center">
            <div class="eyebrow">Вопросы</div>
            <h2>Частые вопросы</h2>
        </div>
        <div class="faq">
            <details open>
                <summary>Это законно? Вы же покерный клуб</summary>
                <p>Да. RANGE проводит турниры по спортивному покеру — интеллектуальной игре без денежных ставок и выигрышей.
                    Игровые фишки не покупаются и не обмениваются на деньги, а призы — это рейтинговые очки, кубки и сертификаты партнёров.</p>
            </details>
            <details>
                <summary>За что я плачу, когда покупаю билет?</summary>
                <p>Вы оплачиваете участие в мероприятии: работу дилеров, аренду зала, инвентарь и обслуживание.
                    Стартовые фишки выдают за столом, у всех участников их поровну.</p>
            </details>
            <details>
                <summary>Я никогда не играл. Можно прийти?</summary>
                <p>Конечно. Приходите на «Новичковый турнир» — дилер объяснит правила, а в клубе есть памятка по комбинациям.
                    Вход на этот турнир бесплатный.</p>
            </details>
            <details>
                <summary>Как начисляется рейтинг?</summary>
                <p>10 очков за каждого соперника, которого вы «пересидели», плюс 10 за участие. Призёры получают бонус (+100, +60, +30),
                    а каждый нокаут приносит +5 очков (в формате Knockout — +15).</p>
            </details>
            <details>
                <summary>Можно ли вернуть билет?</summary>
                <p>Да, до начала турнира — в личном кабинете или в карточке турнира. Если турнир отменит клуб, стоимость билета вернётся автоматически.</p>
            </details>
        </div>
    </div>
</section>

<section class="section-sm" style="padding-top:0">
    <div class="container">
        <div class="legal-strip">
            <span class="age">18+</span>
            <span>Участие в турнирах доступно с 18 лет. Спортивный покер в RANGE не является азартной игрой:
                участники не делают денежных ставок и не получают денежных выигрышей.</span>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>

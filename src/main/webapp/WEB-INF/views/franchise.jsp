<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-sm">
    <div class="container">
        <div class="fr-hero">
            <div class="eyebrow">Франшиза RANGE poker club</div>
            <h1 style="max-width:820px">Откройте клуб спортивного покера в своём городе</h1>
            <p class="lead muted" style="max-width:640px">Готовый бизнес в растущей нише интеллектуальных развлечений: бренд, IT-платформа,
                обучение команды и сопровождение на каждом этапе. Без азартных игр и юридических рисков.</p>
            <div style="display:flex; gap:14px; flex-wrap:wrap; margin-top:30px">
                <a class="btn btn-primary btn-lg" href="#form">Оставить заявку</a>
                <a class="btn btn-ghost btn-lg" href="#plans">Форматы и стоимость</a>
            </div>
            <div class="kv">
                <div><span>Инвестиции</span><b>от 1,9 млн ₽</b></div>
                <div><span>Окупаемость</span><b>12–18 мес.</b></div>
                <div><span>Запуск</span><b>за 60 дней</b></div>
                <div><span>Роялти от выручки</span><b>5%</b></div>
            </div>
        </div>
    </div>
</section>

<section class="section">
    <div class="container">
        <div class="section-head">
            <div class="eyebrow">Что вы получаете</div>
            <h2>Всё для запуска и роста клуба</h2>
        </div>
        <div class="grid grid-3">
            <div class="card feature"><div class="icon"><svg><use href="${ic}#i-star"/></svg></div>
                <h3>Узнаваемый бренд</h3><p>Фирменный стиль, брендбук, дизайн-проект зала и готовые рекламные материалы.</p></div>
            <div class="card feature"><div class="icon"><svg><use href="${ic}#i-dashboard"/></svg></div>
                <h3>IT-платформа</h3><p>Этот сайт: онлайн-запись на турниры, продажа фишек, рейтинг, личные кабинеты и панель управления.</p></div>
            <div class="card feature"><div class="icon"><svg><use href="${ic}#i-graduation"/></svg></div>
                <h3>Обучение команды</h3><p>Школа дилеров и турнирных директоров, стандарты сервиса, регламенты турниров.</p></div>
            <div class="card feature"><div class="icon"><svg><use href="${ic}#i-shield"/></svg></div>
                <h3>Юридическая модель</h3><p>Проверенная модель спортивного покера без азартной составляющей, типовые договоры и оферты.</p></div>
            <div class="card feature"><div class="icon"><svg><use href="${ic}#i-megaphone"/></svg></div>
                <h3>Маркетинг</h3><p>Федеральные турниры сети, общий рейтинг, SMM-поддержка и запуск рекламы в вашем городе.</p></div>
            <div class="card feature"><div class="icon"><svg><use href="${ic}#i-handshake"/></svg></div>
                <h3>Сопровождение</h3><p>Персональный менеджер, поставщики инвентаря со скидкой и закрытое сообщество партнёров.</p></div>
        </div>
    </div>
</section>

<section class="section" id="plans" style="padding-top:0">
    <div class="container">
        <div class="section-head center">
            <div class="eyebrow">Форматы</div>
            <h2>Выберите формат клуба</h2>
        </div>
        <div class="grid grid-3">
            <div class="card fr-plan">
                <span class="badge" style="align-self:flex-start">Start</span>
                <div class="price">1,9 млн ₽</div>
                <span class="muted small">паушальный взнос 350 000 ₽</span>
                <ul>
                    <li><svg><use href="${ic}#i-check"/></svg>Зал от 80 м², 4 игровых стола</li>
                    <li><svg><use href="${ic}#i-check"/></svg>До 40 игроков на турнире</li>
                    <li><svg><use href="${ic}#i-check"/></svg>IT-платформа и брендинг</li>
                    <li><svg><use href="${ic}#i-check"/></svg>Обучение 2 дилеров</li>
                </ul>
                <a class="btn btn-ghost btn-block" href="#form" data-plan="Start">Выбрать Start</a>
            </div>
            <div class="card fr-plan featured">
                <span class="badge badge-gold" style="align-self:flex-start">Standard · популярный</span>
                <div class="price">3,4 млн ₽</div>
                <span class="muted small">паушальный взнос 550 000 ₽</span>
                <ul>
                    <li><svg><use href="${ic}#i-check"/></svg>Зал от 150 м², 8 игровых столов</li>
                    <li><svg><use href="${ic}#i-check"/></svg>До 80 игроков, бар-зона</li>
                    <li><svg><use href="${ic}#i-check"/></svg>Участие в федеральных турнирах сети</li>
                    <li><svg><use href="${ic}#i-check"/></svg>Обучение 4 дилеров и турнирного директора</li>
                    <li><svg><use href="${ic}#i-check"/></svg>Маркетинговый пакет на запуск</li>
                </ul>
                <a class="btn btn-primary btn-block" href="#form" data-plan="Standard">Выбрать Standard</a>
            </div>
            <div class="card fr-plan">
                <span class="badge" style="align-self:flex-start">Premium</span>
                <div class="price">5,8 млн ₽</div>
                <span class="muted small">паушальный взнос 800 000 ₽</span>
                <ul>
                    <li><svg><use href="${ic}#i-check"/></svg>Зал от 250 м², 12+ столов</li>
                    <li><svg><use href="${ic}#i-check"/></svg>Стрим-стол с RFID и трансляциями</li>
                    <li><svg><use href="${ic}#i-check"/></svg>Эксклюзив на город</li>
                    <li><svg><use href="${ic}#i-check"/></svg>Проведение этапа Main Event сети</li>
                </ul>
                <a class="btn btn-ghost btn-block" href="#form" data-plan="Premium">Выбрать Premium</a>
            </div>
        </div>
    </div>
</section>

<section class="section" style="padding-top:0">
    <div class="container">
        <div class="section-head"><div class="eyebrow">Этапы</div><h2>Путь до открытия</h2></div>
        <div class="steps">
            <div class="step"><h4>Заявка и встреча</h4><p>Знакомимся, обсуждаем город, помещение и финансовую модель.</p></div>
            <div class="step"><h4>Договор</h4><p>Подписываем договор коммерческой концессии, получаете доступ к базе знаний.</p></div>
            <div class="step"><h4>Подготовка</h4><p>Ремонт по дизайн-проекту, закупка инвентаря, набор и обучение команды.</p></div>
            <div class="step"><h4>Открытие</h4><p>Гранд-турнир открытия, подключение к рейтингу сети и онлайн-платформе.</p></div>
        </div>
    </div>
</section>

<section class="section" style="padding-top:0">
    <div class="container grid grid-2" style="gap:40px">
        <div>
            <div class="eyebrow">Сеть RANGE</div>
            <h2>Клубы сети</h2>
            <p class="muted">Собственные клубы в Санкт-Петербурге и партнёрские клубы по франшизе.</p>
            <div class="mini-list mt-3">
                <c:forEach var="cl" items="${clubs}">
                    <div class="mini-item">
                        <svg width="22" height="22" style="color:var(--gold); flex-shrink:0"><use href="${ic}#i-pin"/></svg>
                        <div><b><c:out value="${cl.city}"/></b><small><c:out value="${cl.address}"/></small></div>
                        <span class="badge ${cl.franchise ? 'badge-blue' : 'badge-gold'}">${cl.franchise ? 'Франшиза' : 'Собственный'}</span>
                    </div>
                </c:forEach>
            </div>
        </div>

        <form class="card form" method="post" action="${ctx}/franchise" id="form" novalidate>
            <input type="hidden" name="_csrf" value="${csrf}">
            <h3 style="font-size:1.4rem">Заявка на франшизу</h3>
            <p class="muted small" style="margin-top:-10px">Менеджер по развитию свяжется с вами в течение рабочего дня и пришлёт финансовую модель.</p>
            <div class="form-row">
                <div class="field ${not empty errors.name ? 'has-error' : ''}">
                    <label for="fName">Имя</label>
                    <input class="input" id="fName" name="name" value="${fn:escapeXml(param.name)}" placeholder="Как к вам обращаться">
                    <c:if test="${not empty errors.name}"><span class="error">${errors.name}</span></c:if>
                </div>
                <div class="field ${not empty errors.city ? 'has-error' : ''}">
                    <label for="fCity">Город</label>
                    <input class="input" id="fCity" name="city" value="${fn:escapeXml(param.city)}" placeholder="Где хотите открыть клуб">
                    <c:if test="${not empty errors.city}"><span class="error">${errors.city}</span></c:if>
                </div>
            </div>
            <div class="form-row">
                <div class="field ${not empty errors.phone ? 'has-error' : ''}">
                    <label for="fPhone">Телефон</label>
                    <input class="input" id="fPhone" name="phone" type="tel" data-phone value="${fn:escapeXml(param.phone)}" placeholder="+7 900 000-00-00">
                    <c:if test="${not empty errors.phone}"><span class="error">${errors.phone}</span></c:if>
                </div>
                <div class="field ${not empty errors.email ? 'has-error' : ''}">
                    <label for="fEmail">E-mail</label>
                    <input class="input" id="fEmail" name="email" type="email" value="${fn:escapeXml(param.email)}" placeholder="you@example.com">
                    <c:if test="${not empty errors.email}"><span class="error">${errors.email}</span></c:if>
                </div>
            </div>
            <div class="field ${not empty errors['package'] ? 'has-error' : ''}">
                <label for="fPackage">Формат</label>
                <select class="input" id="fPackage" name="package">
                    <option value="">Выберите формат</option>
                    <c:forEach var="pl" items="Start,Standard,Premium">
                        <option value="${pl}" ${param['package'] == pl ? 'selected' : ''}>${pl}</option>
                    </c:forEach>
                </select>
                <c:if test="${not empty errors['package']}"><span class="error">${errors['package']}</span></c:if>
            </div>
            <div class="field">
                <label for="fMsg">Комментарий</label>
                <textarea class="input" id="fMsg" name="message" maxlength="1000" placeholder="Расскажите о помещении, опыте, сроках"><c:out value="${param.message}"/></textarea>
            </div>
            <label class="check">
                <input type="checkbox" name="consent" ${not empty param.consent ? 'checked' : ''}>
                <span>Согласен на обработку персональных данных</span>
            </label>
            <c:if test="${not empty errors.consent}"><span class="error red small" style="margin-top:-10px">${errors.consent}</span></c:if>
            <button class="btn btn-primary btn-lg btn-block">Отправить заявку</button>
        </form>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>

<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="page-hero">
    <div class="container">
        <div class="eyebrow">Сезон 2026</div>
        <h1>Рейтинг игроков RANGE</h1>
        <p class="lead">Очки начисляются за каждый турнир: за занятое место, попадание в призы и нокауты. Стартовый рейтинг — 1000.</p>
    </div>
</section>

<section class="container">
    <c:if test="${fn:length(leaders) >= 3}">
        <div class="podium">
            <c:forEach var="i" items="1,0,2">
                <c:set var="u" value="${leaders[i]}"/>
                <a class="card card-hover place-${i + 1}" href="${ctx}/player?id=${u.id}" style="color:inherit">
                    <div class="medal ${i == 0 ? 'gold' : 'muted'}">${i + 1}-е место</div>
                    <div class="avatar ${i == 0 ? 'lg' : ''} ${i == 1 ? 'alt' : ''}">${u.initials}</div>
                    <h3 class="mb-0"><c:out value="${u.nickname}"/></h3>
                    <p class="muted small"><c:out value="${u.fullName}"/> · <c:out value="${u.city}"/></p>
                    <div style="font-family:var(--font-head); font-size:${i == 0 ? '2rem' : '1.5rem'}" class="gold">${u.rating}</div>
                </a>
            </c:forEach>
        </div>
    </c:if>

    <div class="table-wrap">
        <table class="table">
            <thead><tr><th style="width:80px">Место</th><th>Игрок</th><th>Город</th><th>В клубе с</th><th class="num">Рейтинг</th></tr></thead>
            <tbody>
            <c:forEach var="u" items="${leaders}" varStatus="s">
                <tr style="${not empty me && me.id == u.id ? 'background:var(--gold-soft)' : ''}">
                    <td><span class="medal-dot ${s.index == 0 ? 'gold' : s.index == 1 ? 'silver' : s.index == 2 ? 'bronze' : ''}">${s.index + 1}</span></td>
                    <td><a class="player-cell" href="${ctx}/player?id=${u.id}" style="color:inherit">
                        <span class="avatar sm ${s.index % 2 == 1 ? 'alt' : ''}">${u.initials}</span>
                        <span><b><c:out value="${u.nickname}"/></b><small><c:out value="${u.fullName}"/></small></span></a></td>
                    <td class="muted"><c:out value="${u.city}"/></td>
                    <td class="muted">${u.createdDate}</td>
                    <td class="num"><b class="gold" style="font-family:var(--font-head)">${u.rating}</b></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>

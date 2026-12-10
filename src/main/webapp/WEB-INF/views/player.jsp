<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-sm">
    <div class="container">
        <a class="muted small" href="${ctx}/rating">← Рейтинг игроков</a>
        <div class="profile-head mt-2">
            <div class="avatar lg">${player.initials}</div>
            <div>
                <h1><c:out value="${player.nickname}"/></h1>
                <div class="meta">
                    <span><c:out value="${player.fullName}"/></span>
                    <c:if test="${not empty player.city}"><span>·</span><span><c:out value="${player.city}"/></span></c:if>
                    <span>·</span><span>в клубе с ${player.createdDate}</span>
                </div>
            </div>
            <div class="balance">
                <span>Позиция в рейтинге</span>
                <b>#${stats.ratingPosition}</b>
            </div>
        </div>
        <%@ include file="/WEB-INF/views/partials/stats-block.jspf" %>
    </div>
</section>
<div class="chart-tip" id="chartTip"></div>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>

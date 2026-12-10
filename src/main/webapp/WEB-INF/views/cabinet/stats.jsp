<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-sm">
    <div class="container">
        <%@ include file="/WEB-INF/views/partials/cabinet-head.jspf" %>

        <c:if test="${not empty upcoming}">
            <div class="card" style="margin-bottom:22px">
                <div class="card-title"><h3>Мои ближайшие турниры</h3><a class="small" href="${ctx}/tournaments">Расписание →</a></div>
                <div class="grid grid-3" style="gap:12px">
                    <c:forEach var="r" items="${upcoming}">
                        <a class="mini-item" href="${ctx}/tournaments/view?id=${r.tournamentId}">
                            <div class="t-date"><b>${fn:substring(r.tournamentStart, 8, 10)}</b><span>${fn:substring(r.tournamentStart, 11, 16)}</span></div>
                            <div><b><c:out value="${r.tournamentTitle}"/></b><small>${r.tournamentDate} · ${r.fieldSize} игроков</small></div>
                        </a>
                    </c:forEach>
                </div>
            </div>
        </c:if>

        <%@ include file="/WEB-INF/views/partials/stats-block.jspf" %>
    </div>
</section>
<div class="chart-tip" id="chartTip"></div>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>

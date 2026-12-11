<%@ include file="../fragments/head.jspf" %>
<%-- Student page to create or join a group. --%>
<%@ include file="../fragments/nav.jspf" %>
<main class="container py-4">
  <%@ include file="../fragments/flash.jspf" %>
  <h1 class="h3 mb-4">
    Groupes disponibles
  </h1>
  <div class="row g-3">
    <c:forEach items="${groupes}" var="g">
      <div class="col-md-6 col-lg-4">
        <div class="card h-100 shadow-sm">
          <div class="card-body">
            <h2 class="h5">
              Groupe ${g.numero}
            </h2>
            <p>
              ${g.membres.size()} / ${max} membres
            </p>
            <ul class="small">
              <c:forEach items="${g.membres}" var="m">
                <li>
                  ${m.prenom} ${m.nom}
                </li>
              </c:forEach>
            </ul>
            <c:if test="${empty groupeId && g.membres.size() < max}">
            <form method="post" action="${pageContext.request.contextPath}/groupe">
              <input type="hidden" name="action" value="rejoindre">
              <input type="hidden" name="groupeId" value="${g.id}">
              <button class="btn btn-primary btn-sm">
                Rejoindre
              </button>
            </form>
          </c:if>
          <c:if test="${g.membres.size() >= max}">
            <span class="badge text-bg-danger">
              Complet
            </span>
          </c:if>
        </div>
      </div>
    </div>
  </c:forEach>
</div>
</main>
<%@ include file="../fragments/foot.jspf" %>

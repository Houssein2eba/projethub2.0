<%@ include file="../fragments/head.jspf" %>
<%-- Teacher overview: groups and submitted subjects. --%>
<%@ include file="../fragments/nav.jspf" %>
<main class="container py-4">
  <%@ include file="../fragments/flash.jspf" %>
  <div class="d-flex justify-content-between align-items-center mb-4">
    <div>
      <h1 class="h3">
        Groupes et sujets
      </h1>
      <p class="text-secondary mb-0">
        Validez les sujets et consultez les livrables.
      </p>
    </div>
  </div>
  <div class="row g-3">
    <c:forEach items="${groupes}" var="g">
      <div class="col-md-6 col-xl-4">
        <div class="card h-100 shadow-sm">
          <div class="card-body">
            <h2 class="h5">
              Groupe ${g.numero}
            </h2>
            <p class="small text-secondary">
              ${g.membres.size()} membre(s)
            </p>
            <ul class="small">
              <c:forEach items="${g.membres}" var="m">
                <li>
                  ${m.prenom} ${m.nom}
                </li>
              </c:forEach>
            </ul>
            <c:set var="found" value="false"/>
            <c:forEach items="${sujets}" var="s">
              <c:if test="${s.groupeId == g.id}">
                <c:set var="found" value="true"/>
                <hr>
                <strong>
                  ${s.titre}
                </strong>
                <p class="small">
                  ${s.description}
                </p>
                <span class="badge text-bg-secondary">
                  ${s.statut}
                </span>
                <c:if test="${s.statut == 'EN_ATTENTE'}">
                  <form method="post" action="${pageContext.request.contextPath}/sujet" class="d-flex gap-2 mt-3">
                    <input type="hidden" name="sujetId" value="${s.id}">
                    <button name="statut" value="VALIDE" class="btn btn-success btn-sm">
                      Valider
                    </button>
                    <button name="statut" value="REFUSE" class="btn btn-outline-danger btn-sm">
                      Refuser
                    </button>
                  </form>
                </c:if>
              </c:if>
            </c:forEach>
            <c:if test="${not found}">
              <p class="text-secondary small">
                Aucun sujet.
              </p>
            </c:if>
          </div>
          <div class="card-footer bg-white">
            <a class="btn btn-outline-primary btn-sm" href="${pageContext.request.contextPath}/enseignant/groupe?id=${g.id}">
              Details
            </a>
          </div>
        </div>
      </div>
    </c:forEach>
    <c:if test="${empty groupes}">
      <div class="col-12">
        <div class="alert alert-info">
          Aucun groupe cree.
        </div>
      </div>
    </c:if>
  </div>
</main>
<%@ include file="../fragments/foot.jspf" %>

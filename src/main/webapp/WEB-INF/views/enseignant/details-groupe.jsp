<%@ include file="../fragments/head.jspf" %>
<%-- Teacher detail page for one selected group. --%>
<%@ include file="../fragments/nav.jspf" %>
<main class="container py-4">
  <h1 class="h3">
    Groupe ${groupe.numero}
  </h1>
  <div class="row g-4">
    <div class="col-md-5">
      <div class="card shadow-sm">
        <div class="card-body">
          <h2 class="h5">
            Membres
          </h2>
          <ul>
            <c:forEach items="${groupe.membres}" var="m">
              <li>
                ${m.prenom} ${m.nom}
              </li>
            </c:forEach>
          </ul>
        </div>
      </div>
    </div>
    <div class="col-md-7">
      <div class="card shadow-sm">
        <div class="card-body">
          <h2 class="h5">
            Sujet
          </h2>
          <c:choose>
            <c:when test="${not empty groupe.sujet}">
              <h3 class="h6">
                ${groupe.sujet.titre}
              </h3>
              <p>
                ${groupe.sujet.description}
              </p>
              <span class="badge text-bg-secondary">
                ${groupe.sujet.statut}
              </span>
            </c:when>
            <c:otherwise>
              <p class="text-secondary">
                Aucun sujet.
              </p>
            </c:otherwise>
          </c:choose>
          <hr>
          <h2 class="h5">
            Livrables
          </h2>
          <c:if test="${not empty groupe.livrable.cheminRapport}">
            <a class="btn btn-outline-primary btn-sm" target="_blank" href="${pageContext.request.contextPath}/rapport?groupeId=${groupe.id}">
              Ouvrir le rapport
            </a>
          </c:if>
          <c:if test="${not empty groupe.livrable.lienGithub}">
            <a class="btn btn-dark btn-sm" target="_blank" rel="noopener" href="${groupe.livrable.lienGithub}">
              GitHub
            </a>
          </c:if>
        </div>
      </div>
    </div>
  </div>
</main>
<%@ include file="../fragments/foot.jspf" %>

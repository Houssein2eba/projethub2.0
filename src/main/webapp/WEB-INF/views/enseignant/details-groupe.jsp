<%@ include file="../fragments/head.jspf" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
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
          <c:if test="${groupe.sujet.statut == 'VALIDE'}">
            <hr>
            <h2 class="h5">Progression : <fmt:formatNumber value="${groupe.progression}" maxFractionDigits="1"/>%</h2>
            <div class="progress mb-3" role="progressbar" aria-label="Progression du projet"
                 aria-valuenow="${groupe.progression}" aria-valuemin="0" aria-valuemax="100">
              <div class="progress-bar" style="width: ${groupe.progression}%"></div>
            </div>
            <ul>
              <c:forEach items="${groupe.fonctionnalites}" var="f">
                <li>${f.nom} — ${f.terminee ? 'Terminee' : 'A faire'}</li>
              </c:forEach>
            </ul>
            <p class="mb-0">
              Note :
              <strong>
                <c:choose>
                  <c:when test="${not empty groupe.note}">${groupe.note} / 20</c:when>
                  <c:otherwise>Non attribuee</c:otherwise>
                </c:choose>
              </strong>
            </p>
          </c:if>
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

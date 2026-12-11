<%@ include file="../fragments/head.jspf" %>
<%-- Student workspace for subject and deliverables. --%>
<%@ include file="../fragments/nav.jspf" %>
<main class="container py-4">
  <%@ include file="../fragments/flash.jspf" %>
  <div class="d-flex justify-content-between align-items-center mb-4">
    <h1 class="h3">
      Groupe ${groupe.numero}
    </h1>
    <form method="post" action="${pageContext.request.contextPath}/groupe" onsubmit="return confirm('Quitter ce groupe ?')">
      <input type="hidden" name="action" value="quitter">
      <button class="btn btn-outline-danger btn-sm">
        Quitter
      </button>
    </form>
  </div>
  <div class="row g-4">
    <div class="col-lg-4">
      <div class="card shadow-sm">
        <div class="card-body">
          <h2 class="h5">
            Membres
          </h2>
          <ul class="mb-0">
            <c:forEach items="${groupe.membres}" var="m">
              <li>
                ${m.prenom} ${m.nom}
              </li>
            </c:forEach>
          </ul>
        </div>
      </div>
    </div>
    <div class="col-lg-8">
      <div class="card shadow-sm mb-4">
        <div class="card-body">
          <h2 class="h5">
            Sujet
          </h2>
          <c:if test="${not empty groupe.sujet}">
            <span class="badge text-bg-secondary mb-3">
              ${groupe.sujet.statut}
            </span>
          </c:if>
          <c:if test="${empty groupe.sujet || groupe.sujet.statut != 'VALIDE'}">
            <form method="post" action="${pageContext.request.contextPath}/sujet">
              <label class="form-label">
                Titre
              </label>
              <input class="form-control mb-3" name="titre" value="${groupe.sujet.titre}" required>
              <label class="form-label">
                Description
              </label>
              <textarea class="form-control mb-3" name="description" rows="4" required>
                ${groupe.sujet.description}
              </textarea>
              <button class="btn btn-primary">
                Soumettre
              </button>
            </form>
          </c:if>
          <c:if test="${groupe.sujet.statut == 'VALIDE'}">
            <h3 class="h6">
              ${groupe.sujet.titre}
            </h3>
            <p>
              ${groupe.sujet.description}
            </p>
          </c:if>
        </div>
      </div>
      <div class="card shadow-sm">
        <div class="card-body">
          <h2 class="h5">
            Livrables
          </h2>
          <c:choose>
            <c:when test="${groupe.sujet.statut == 'VALIDE'}">
              <form method="post" action="${pageContext.request.contextPath}/livrable" enctype="multipart/form-data">
                <label class="form-label">
                  Rapport PDF, 10 Mo maximum
                </label>
                <input class="form-control mb-3" type="file" name="rapport" accept="application/pdf">
                <label class="form-label">
                  Lien GitHub
                </label>
                <input class="form-control mb-3" type="url" name="github" value="${groupe.livrable.lienGithub}" placeholder="https://github.com/...">
                <button class="btn btn-primary">
                  Enregistrer
                </button>
                <c:if test="${not empty groupe.livrable.cheminRapport}">
                  <a class="btn btn-outline-primary" target="_blank" href="${pageContext.request.contextPath}/rapport?groupeId=${groupe.id}">
                    Rapport actuel
                  </a>
                </c:if>
              </form>
            </c:when>
            <c:otherwise>
              <p class="text-secondary mb-0">
                Disponible apres validation du sujet.
              </p>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </div>
  </div>
</main>
<%@ include file="../fragments/foot.jspf" %>

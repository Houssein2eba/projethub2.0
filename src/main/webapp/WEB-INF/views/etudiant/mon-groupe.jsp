<%@ include file="../fragments/head.jspf" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- Student workspace for subject and deliverables. --%>
<%@ include file="../fragments/nav.jspf" %>
<main class="container py-4">
  <%@ include file="../fragments/flash.jspf" %>
  <div class="d-flex justify-content-between align-items-center mb-4">
    <h1 class="h3">
      Groupe ${groupe.numero}
    </h1>
    <c:choose>
      <c:when test="${groupe.sujet.statut == 'VALIDE'}">
        <span class="text-secondary small">La composition est definitive apres validation du sujet.</span>
      </c:when>
      <c:otherwise>
        <form method="post" action="${pageContext.request.contextPath}/groupe" onsubmit="return confirm('Quitter ce groupe ?')">
          <input type="hidden" name="action" value="quitter">
          <button class="btn btn-outline-danger btn-sm">
            Quitter
          </button>
        </form>
      </c:otherwise>
    </c:choose>
  </div>
  <div class="alert alert-info">
    <c:choose>
      <c:when test="${not empty dateLimite}">
        Date limite de depot des sujets : <strong>${dateLimite}</strong>
      </c:when>
      <c:otherwise>
        Aucune date limite de depot n'est configuree.
      </c:otherwise>
    </c:choose>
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
            <c:if test="${delaiDepasse && (empty groupe.sujet || groupe.sujet.statut != 'REFUSE')}">
              <div class="alert alert-warning">
                La periode de depot est terminee. Seul un groupe dont le sujet a ete refuse peut en proposer un nouveau.
              </div>
            </c:if>
            <c:if test="${not delaiDepasse || groupe.sujet.statut == 'REFUSE'}">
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
                ${groupe.sujet.statut == 'REFUSE' ? 'Proposer un nouveau sujet' : 'Soumettre'}
              </button>
            </form>
            </c:if>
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
      <c:if test="${groupe.sujet.statut == 'VALIDE'}">
        <div class="card shadow-sm mb-4">
          <div class="card-body">
            <h2 class="h5">Suivi des fonctionnalites</h2>
            <div class="d-flex justify-content-between mb-2">
              <span>Progression du projet</span>
              <strong><fmt:formatNumber value="${groupe.progression}" maxFractionDigits="1"/>%</strong>
            </div>
            <div class="progress mb-3" role="progressbar" aria-label="Progression du projet"
                 aria-valuenow="${groupe.progression}" aria-valuemin="0" aria-valuemax="100">
              <div class="progress-bar" style="width: ${groupe.progression}%"></div>
            </div>
            <c:forEach items="${groupe.fonctionnalites}" var="f">
              <div class="d-flex flex-wrap align-items-center gap-2 border-bottom py-2">
                <form method="post" action="${pageContext.request.contextPath}/fonctionnalite" class="d-inline">
                  <input type="hidden" name="action" value="terminer">
                  <input type="hidden" name="fonctionnaliteId" value="${f.id}">
                  <input type="hidden" name="terminee" value="${!f.terminee}">
                  <button class="btn btn-sm ${f.terminee ? 'btn-success' : 'btn-outline-secondary'}">
                    ${f.terminee ? 'Terminee' : 'A faire'}
                  </button>
                </form>
                <form method="post" action="${pageContext.request.contextPath}/fonctionnalite" class="d-flex gap-2 flex-grow-1">
                  <input type="hidden" name="action" value="modifier">
                  <input type="hidden" name="fonctionnaliteId" value="${f.id}">
                  <input class="form-control form-control-sm" name="nom" value="${f.nom}" maxlength="200" required>
                  <button class="btn btn-outline-primary btn-sm">Modifier</button>
                </form>
                <form method="post" action="${pageContext.request.contextPath}/fonctionnalite">
                  <input type="hidden" name="action" value="supprimer">
                  <input type="hidden" name="fonctionnaliteId" value="${f.id}">
                  <button class="btn btn-outline-danger btn-sm">Supprimer</button>
                </form>
              </div>
            </c:forEach>
            <form method="post" action="${pageContext.request.contextPath}/fonctionnalite" class="d-flex gap-2 mt-3">
              <input type="hidden" name="action" value="ajouter">
              <input class="form-control" name="nom" maxlength="200" placeholder="Nouvelle fonctionnalite" required>
              <button class="btn btn-primary">Ajouter</button>
            </form>
          </div>
        </div>
      </c:if>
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

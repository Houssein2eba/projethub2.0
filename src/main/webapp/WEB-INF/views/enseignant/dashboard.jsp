<%@ include file="../fragments/head.jspf" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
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
        Validez les sujets et suivez l'avancement des projets.
      </p>
    </div>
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
            <c:choose>
              <c:when test="${not empty g.sujet}">
                <hr>
                <strong>${g.sujet.titre}</strong>
                <p class="small">${g.sujet.description}</p>
                <span class="badge text-bg-secondary">${g.sujet.statut}</span>
                <c:if test="${g.sujet.statut == 'EN_ATTENTE'}">
                  <form method="post" action="${pageContext.request.contextPath}/sujet" class="d-flex gap-2 mt-3">
                    <input type="hidden" name="sujetId" value="${g.sujet.id}">
                    <button name="statut" value="VALIDE" class="btn btn-success btn-sm">Valider</button>
                    <button name="statut" value="REFUSE" class="btn btn-outline-danger btn-sm">Refuser</button>
                  </form>
                </c:if>
                <c:if test="${g.sujet.statut == 'VALIDE'}">
                  <div class="mt-3">
                    <div class="d-flex justify-content-between">
                      <span class="small">Progression</span>
                      <strong><fmt:formatNumber value="${g.progression}" maxFractionDigits="1"/>%</strong>
                    </div>
                    <div class="progress" role="progressbar" aria-label="Progression du groupe ${g.numero}"
                         aria-valuenow="${g.progression}" aria-valuemin="0" aria-valuemax="100">
                      <div class="progress-bar" style="width: ${g.progression}%"></div>
                    </div>
                    <ul class="small mt-2 mb-0">
                      <c:forEach items="${g.fonctionnalites}" var="f">
                        <li class="${f.terminee ? 'text-success' : 'text-secondary'}">
                          ${f.nom} — ${f.terminee ? 'Terminee' : 'A faire'}
                        </li>
                      </c:forEach>
                    </ul>
                  </div>
                  <form method="post" action="${pageContext.request.contextPath}/note" class="d-flex gap-2 align-items-center mt-3">
                    <input type="hidden" name="groupeId" value="${g.id}">
                    <label class="form-label mb-0" for="note-${g.id}">Note / 20</label>
                    <input id="note-${g.id}" class="form-control form-control-sm" style="max-width: 100px"
                           type="number" name="note" min="0" max="20" step="0.01" value="${g.note}" required>
                    <button class="btn btn-primary btn-sm">Enregistrer</button>
                  </form>
                </c:if>
              </c:when>
              <c:otherwise>
              <p class="text-secondary small">
                Aucun sujet.
              </p>
              </c:otherwise>
            </c:choose>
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

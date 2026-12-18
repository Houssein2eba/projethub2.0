<%@ include file="../fragments/head.jspf" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- Student summary and quick links. --%>
<%@ include file="../fragments/nav.jspf" %>
<main class="container py-5">
  <%@ include file="../fragments/flash.jspf" %>
  <div class="p-5 bg-white rounded-4 shadow-sm">
    <h1 class="display-6 fw-bold">
      Bonjour ${sessionScope.user.prenom}
    </h1>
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
    <c:if test="${delaiDepasse}">
      <div class="alert alert-warning">
        La periode de depot est terminee. La creation de groupes et le depot de nouveaux sujets sont fermes.
      </div>
    </c:if>
    <c:choose>
      <c:when test="${not empty groupeId}">
        <p class="lead">
          Vous appartenez deja a un groupe.
        </p>
        <p>
          Statut du sujet :
          <strong>${not empty groupe.sujet ? groupe.sujet.statut : 'Aucun sujet propose'}</strong>
        </p>
        <c:if test="${groupe.sujet.statut == 'VALIDE'}">
          <div class="d-flex justify-content-between">
            <span>Progression du projet</span>
            <strong><fmt:formatNumber value="${groupe.progression}" maxFractionDigits="1"/>%</strong>
          </div>
          <div class="progress mb-3" role="progressbar" aria-label="Progression du projet"
               aria-valuenow="${groupe.progression}" aria-valuemin="0" aria-valuemax="100">
            <div class="progress-bar" style="width: ${groupe.progression}%"></div>
          </div>
          <ul class="small">
            <c:forEach items="${groupe.fonctionnalites}" var="f">
              <li>${f.nom} — ${f.terminee ? 'Terminee' : 'A faire'}</li>
            </c:forEach>
          </ul>
        </c:if>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/etudiant/mon-groupe">
          Ouvrir mon groupe
        </a>
      </c:when>
      <c:otherwise>
        <p class="lead">
          Creez un groupe ou rejoignez un groupe disponible.
        </p>
        <form method="post" action="${pageContext.request.contextPath}/groupe" class="d-inline">
          <input type="hidden" name="action" value="creer">
          <button class="btn btn-primary" ${delaiDepasse ? 'disabled' : ''}>
            Creer un groupe
          </button>
        </form>
        <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/etudiant/groupes">
          Voir les groupes
        </a>
      </c:otherwise>
    </c:choose>
  </div>
</main>
<%@ include file="../fragments/foot.jspf" %>

<%@ include file="../fragments/head.jspf" %>
<%-- Student summary and quick links. --%>
<%@ include file="../fragments/nav.jspf" %>
<main class="container py-5">
  <%@ include file="../fragments/flash.jspf" %>
  <div class="p-5 bg-white rounded-4 shadow-sm">
    <h1 class="display-6 fw-bold">
      Bonjour ${sessionScope.user.prenom}
    </h1>
    <c:choose>
      <c:when test="${not empty groupeId}">
        <p class="lead">
          Vous appartenez deja a un groupe.
        </p>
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
          <button class="btn btn-primary">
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

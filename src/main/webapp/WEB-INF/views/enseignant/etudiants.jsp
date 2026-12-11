<%@ include file="../fragments/head.jspf" %>
<%-- Teacher page listing all student accounts. --%>
<%@ include file="../fragments/nav.jspf" %>
<main class="container py-4">
  <%@ include file="../fragments/flash.jspf" %>
  <div class="d-flex justify-content-between mb-3">
    <h1 class="h3">
      Etudiants
    </h1>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/enseignant/etudiants/ajouter">
      Ajouter
    </a>
  </div>
  <div class="card shadow-sm">
    <div class="table-responsive">
      <table class="table table-hover mb-0">
        <thead>
          <tr>
            <th>
              Identifiant
            </th>
            <th>
              Nom
            </th>
            <th>
              Email
            </th>
            <th>
            </th>
          </tr>
        </thead>
        <tbody>
          <c:forEach items="${etudiants}" var="e">
            <tr>
              <td>
                ${e.identifiantEtudiant}
              </td>
              <td>
                ${e.prenom} ${e.nom}
              </td>
              <td>
                ${e.email}
              </td>
              <td class="text-end">
                <form method="post" action="${pageContext.request.contextPath}/enseignant/etudiants/supprimer" onsubmit="return confirm('Supprimer cet etudiant ?')">
                  <input type="hidden" name="id" value="${e.id}">
                  <button class="btn btn-outline-danger btn-sm">
                    Supprimer
                  </button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </div>
</main>
<%@ include file="../fragments/foot.jspf" %>

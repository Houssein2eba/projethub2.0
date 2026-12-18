<%@ include file="../fragments/head.jspf" %>
<%-- Teacher setting for maximum group size. --%>
<%@ include file="../fragments/nav.jspf" %>
<main class="container py-4">
  <%@ include file="../fragments/flash.jspf" %>
  <div class="row justify-content-center">
    <div class="col-md-6">
      <div class="card shadow-sm">
        <div class="card-body p-4">
          <h1 class="h4">Parametres</h1>
          <form method="post" action="${pageContext.request.contextPath}/groupe">
            <input type="hidden" name="action" value="max">
            <label class="form-label">
              Nombre maximal de membres
            </label>
            <input class="form-control mb-3" type="number" name="max" value="${max}" min="2" max="10" required>
            <button class="btn btn-primary">
              Enregistrer
            </button>
          </form>
          <hr>
          <h2 class="h5">Date limite de depot des sujets</h2>
          <p>
            Date actuellement configuree :
            <strong>${not empty dateLimite ? dateLimite : 'Aucune date limite'}</strong>
          </p>
          <form method="post" action="${pageContext.request.contextPath}/groupe">
            <input type="hidden" name="action" value="dateLimite">
            <label class="form-label" for="dateLimite">Nouvelle date et heure limite</label>
            <input class="form-control mb-3" id="dateLimite" type="datetime-local" name="dateLimite"
                   value="${dateLimite}" step="60">
            <button class="btn btn-primary">Enregistrer la date limite</button>
            <p class="form-text">Laisser vide pour supprimer la limite.</p>
          </form>
        </div>
      </div>
    </div>
  </div>
</main>
<%@ include file="../fragments/foot.jspf" %>

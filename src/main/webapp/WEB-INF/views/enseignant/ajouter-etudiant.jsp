<%@ include file="../fragments/head.jspf" %>
<%-- Form used to create one student account. --%>
<%@ include file="../fragments/nav.jspf" %>
<main class="container py-4">
  <div class="row justify-content-center">
    <div class="col-lg-7">
      <div class="card shadow-sm">
        <div class="card-body p-4">
          <h1 class="h4 mb-4">
            Ajouter un etudiant
          </h1>
          <form method="post">
            <div class="row g-3">
              <div class="col-md-6">
                <label class="form-label">
                  Identifiant
                </label>
                <input class="form-control" name="identifiant" required>
              </div>
              <div class="col-md-6">
                <label class="form-label">
                  Email
                </label>
                <input class="form-control" type="email" name="email" required>
              </div>
              <div class="col-md-6">
                <label class="form-label">
                  Prenom
                </label>
                <input class="form-control" name="prenom" required>
              </div>
              <div class="col-md-6">
                <label class="form-label">
                  Nom
                </label>
                <input class="form-control" name="nom" required>
              </div>
              <div class="col-12">
                <label class="form-label">
                  Mot de passe initial
                </label>
                <input class="form-control" type="password" name="password" minlength="8" required>
              </div>
              <div class="col-12">
                <button class="btn btn-primary">
                  Enregistrer
                </button>
                <a class="btn btn-light" href="${pageContext.request.contextPath}/enseignant/etudiants">
                  Annuler
                </a>
              </div>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</main>
<%@ include file="../fragments/foot.jspf" %>

<%@ include file="fragments/head.jspf" %>
<%-- Public login page: credentials are posted to /login. --%>
<main class="min-vh-100 d-flex align-items-center login-bg">
  <div class="container">
    <div class="row justify-content-center">
      <div class="col-md-6 col-lg-4">
        <div class="card shadow-lg border-0">
          <div class="card-body p-4 p-lg-5">
            <h1 class="h3 text-center mb-1">
              ProjectHub
            </h1>
            <p class="text-secondary text-center mb-4">
              Gestion simple des projets
            </p>
            <c:if test="${not empty error}">
              <div class="alert alert-danger">
                ${error}
              </div>
            </c:if>
            <form method="post">
              <div class="mb-3">
                <label class="form-label">
                  Adresse e-mail
                </label>
                <input class="form-control" type="email" name="email" required autofocus>
              </div>
              <div class="mb-4">
                <label class="form-label">
                  Mot de passe
                </label>
                <input class="form-control" type="password" name="password" required>
              </div>
              <button class="btn btn-primary w-100">
                Se connecter
              </button>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</main>
<%@ include file="fragments/foot.jspf" %>

<%@ include file="fragments/head.jspf" %>
<%-- Page shown for prohibited role access. --%>
<main class="container py-5 text-center">
  <h1>
    Acces refuse
  </h1>
  <p>
    Vous n'avez pas les droits necessaires.
  </p>
  <a class="btn btn-primary" href="${pageContext.request.contextPath}/login">
    Retour
  </a>
</main>
<%@ include file="fragments/foot.jspf" %>

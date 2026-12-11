<%-- Entry page: always start the application at the login route. --%>
<% response.sendRedirect(request.getContextPath() + "/login"); %>

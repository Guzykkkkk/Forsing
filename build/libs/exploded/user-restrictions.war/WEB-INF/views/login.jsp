<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<head>
  <title>Login - User Restrictions</title>
  <style>
    body { font-family: Arial, sans-serif; background: #f5f5f5; margin: 0; padding: 20px; }
    .login-form {
      max-width: 340px; margin: 100px auto; background: white;
      padding: 30px; border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,.15);
    }
    h2 { text-align: center; margin-bottom: 20px; color: #333; }
    .form-group { margin-bottom: 16px; }
    label { display: block; margin-bottom: 5px; font-weight: bold; color: #555; }
    input[type="text"], input[type="password"] {
      width: 100%; padding: 9px 12px; border: 1px solid #ccc;
      border-radius: 4px; box-sizing: border-box; font-size: 14px;
    }
    button {
      width: 100%; padding: 11px; background: #007bff; color: white;
      border: none; border-radius: 4px; cursor: pointer; font-size: 15px;
    }
    button:hover { background: #0056b3; }
    .alert-error {
      background: #f8d7da; color: #721c24; border: 1px solid #f5c6cb;
      padding: 10px; border-radius: 4px; margin-bottom: 15px; text-align: center;
    }
    .hint { margin-top: 14px; font-size: 12px; color: #888; text-align: center; }
    .field-error { color: #dc3545; font-size: 12px; margin-top: 3px; display: block; }
  </style>
</head>
<body>
<div class="login-form">
  <h2>User Restrictions System</h2>

  <c:if test="${not empty error}">
    <div class="alert-error">${error}</div>
  </c:if>

  <%-- action без контекста — Spring MVC сам подставит правильный путь --%>
  <form:form action="${pageContext.request.contextPath}/auth" method="post" modelAttribute="loginRequest">
    <div class="form-group">
      <label>Номер телефона:</label>
      <form:input path="phoneNumber" type="text" placeholder="+79991234567" cssClass=""/>
      <form:errors path="phoneNumber" cssClass="field-error"/>
    </div>
    <div class="form-group">
      <label>Пароль:</label>
      <form:password path="password" placeholder="Пароль"/>
      <form:errors path="password" cssClass="field-error"/>
    </div>
    <button type="submit">Войти</button>
  </form:form>

  <c:if test="${not empty hint}">
    <div class="hint">${hint}</div>
  </c:if>
  <div class="hint">Тестовые данные: +79991234567 / admin123</div>
</div>
</body>
</html>

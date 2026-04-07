<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<head>
  <title>User Restrictions Management</title>
  <style>
    * { box-sizing: border-box; }
    body { font-family: Arial, sans-serif; margin: 0; background: #f5f5f5; }
    .header {
      background: #333; color: white; padding: 14px 24px;
      display: flex; justify-content: space-between; align-items: center;
    }
    .header h1 { margin: 0; font-size: 20px; }
    .container { max-width: 1100px; margin: 24px auto; padding: 0 16px; }
    .card { background: white; padding: 22px; margin-bottom: 22px; border-radius: 6px; box-shadow: 0 1px 6px rgba(0,0,0,.1); }
    .card h2 { margin-top: 0; color: #333; }
    .alert { padding: 11px 15px; margin-bottom: 16px; border-radius: 4px; }
    .alert-success { background: #d4edda; color: #155724; border: 1px solid #c3e6cb; }
    .alert-error   { background: #f8d7da; color: #721c24; border: 1px solid #f5c6cb; }
    .alert-info    { background: #d1ecf1; color: #0c5460; border: 1px solid #bee5eb; }
    table { width: 100%; border-collapse: collapse; margin-top: 12px; }
    th, td { padding: 10px 12px; text-align: left; border-bottom: 1px solid #dee2e6; }
    th { background: #f8f9fa; font-weight: bold; color: #495057; }
    tr:hover { background: #fafafa; }
    .btn { padding: 7px 14px; border: none; border-radius: 4px; cursor: pointer; font-size: 13px; text-decoration: none; display: inline-block; margin: 2px; }
    .btn-primary   { background: #007bff; color: white; }
    .btn-warning   { background: #ffc107; color: #212529; }
    .btn-danger    { background: #dc3545; color: white; }
    .btn-secondary { background: #6c757d; color: white; }
    .btn-info      { background: #17a2b8; color: white; }
    .form-row { display: flex; gap: 14px; flex-wrap: wrap; align-items: flex-end; }
    .form-group { flex: 1; min-width: 180px; }
    .form-group label { display: block; margin-bottom: 5px; font-weight: bold; font-size: 13px; }
    .form-control { width: 100%; padding: 8px 10px; border: 1px solid #ced4da; border-radius: 4px; font-size: 14px; }
    .form-control:focus { outline: none; border-color: #007bff; box-shadow: 0 0 0 2px rgba(0,123,255,.2); }
    .uuid-input { font-family: monospace; letter-spacing: 0.5px; }
    .badge { padding: 3px 9px; border-radius: 12px; font-size: 12px; font-weight: bold; }
    .badge-particular { background: #fff3cd; color: #856404; }
    .badge-total      { background: #f8d7da; color: #721c24; }
    .status-active   { color: #28a745; font-weight: bold; }
    .status-inactive { color: #dc3545; font-weight: bold; }
    .actions { display: flex; gap: 4px; flex-wrap: wrap; align-items: center; }
    .field-error { color: #dc3545; font-size: 12px; margin-top: 3px; display: block; }
    .hint-text { font-size: 11px; color: #999; margin-top: 3px; }
  </style>
</head>
<body>

<div class="header">
  <h1>User Restrictions Management</h1>
  <a href="${pageContext.request.contextPath}/auth/logout" class="btn btn-secondary">Выйти</a>
</div>

<div class="container">

  <c:if test="${not empty success}">
    <div class="alert alert-success">${success}</div>
  </c:if>
  <c:if test="${not empty error}">
    <div class="alert alert-error">${error}</div>
  </c:if>

  <%-- Результат поиска --%>
  <c:if test="${not empty searchedUserId}">
    <div class="alert alert-info">
      <strong>Поиск по userId: ${searchedUserId}</strong><br>
      <c:choose>
        <c:when test="${not empty checkResult}">
          Найдено: ID=${checkResult.id}, тип=${checkResult.blockType}, активно=${checkResult.active}
        </c:when>
        <c:otherwise>Активных ограничений не найдено</c:otherwise>
      </c:choose>
    </div>
  </c:if>

  <%-- Форма создания --%>
  <div class="card">
    <h2>Создать ограничение</h2>
    <form:form action="${pageContext.request.contextPath}/restrictions/create" method="post" modelAttribute="createRequest" id="createForm">
      <div class="form-row">
        <div class="form-group">
          <label>User ID:</label>
          <form:input path="userId" cssClass="form-control uuid-input" id="createUserId"
                      placeholder="xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"/>
          <div class="hint-text">Пример: 11111111-1111-1111-1111-111111111111</div>
          <form:errors path="userId" cssClass="field-error"/>
        </div>
        <div class="form-group" style="flex:0; align-self:flex-start;">
          <label>Тип блокировки:</label>
          <form:select path="blockType" cssClass="form-control">
            <form:option value="" label="— выберите —"/>
            <form:options items="${blockTypes}"/>
          </form:select>
          <form:errors path="blockType" cssClass="field-error"/>
        </div>
        <div class="form-group" style="flex:0; align-self:center;">
          <button type="submit" class="btn btn-primary">Создать</button>
        </div>
      </div>
    </form:form>
  </div>

  <%-- Форма поиска --%>
  <div class="card">
    <h2>Проверить пользователя</h2>
    <form action="${pageContext.request.contextPath}/restrictions/check" method="get" id="checkForm">
      <div class="form-row">
        <div class="form-group">
          <label>User ID:</label>
          <input type="text" name="userId" id="checkUserId" class="form-control uuid-input"
                 placeholder="xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx" value="${searchedUserId}"
                 maxlength="36"/>
          <div class="hint-text">Дефисы проставляются автоматически</div>
        </div>
        <div class="form-group" style="flex:0; align-self:center;">
          <button type="submit" class="btn btn-info">Проверить</button>
        </div>
      </div>
    </form>
  </div>

  <%-- Таблица --%>
  <div class="card">
    <h2>Активные ограничения</h2>
    <c:choose>
      <c:when test="${empty restrictions}">
        <p style="color:#888">Ограничений не найдено.</p>
      </c:when>
      <c:otherwise>
        <table>
          <thead>
          <tr>
            <th>ID</th>
            <th>User ID</th>
            <th>Тип блокировки</th>
            <th>Статус</th>
            <th>Действия</th>
          </tr>
          </thead>
          <tbody>
          <c:forEach var="r" items="${restrictions}">
            <tr>
              <td style="font-size:12px;color:#666;font-family:monospace">${r.id}</td>
              <td style="font-size:12px;font-family:monospace">${r.userId}</td>
              <td>
                <span class="badge badge-${r.blockType.name().toLowerCase()}">${r.blockType}</span>
              </td>
              <td>
                <span class="${r.active ? 'status-active' : 'status-inactive'}">
                  ${r.active ? 'ACTIVE' : 'INACTIVE'}
                </span>
              </td>
              <td class="actions">
                <form action="${pageContext.request.contextPath}/restrictions/${r.id}/update" method="post" style="display:inline-flex; align-items:center; gap:4px;">
                  <select name="blockType" class="form-control" style="width:auto; padding:5px;">
                    <c:forEach var="bt" items="${blockTypes}">
                      <option value="${bt}" <c:if test="${bt == r.blockType}">selected</c:if>>${bt}</option>
                    </c:forEach>
                  </select>
                  <button type="submit" class="btn btn-warning">Обновить</button>
                </form>
                <form action="${pageContext.request.contextPath}/restrictions/${r.id}/delete" method="post" style="display:inline;">
                  <button type="submit" class="btn btn-danger"
                          onclick="return confirm('Деактивировать это ограничение?')">Удалить</button>
                </form>
              </td>
            </tr>
          </c:forEach>
          </tbody>
        </table>
      </c:otherwise>
    </c:choose>
  </div>

</div>

<script>
  const UUID_REGEX = /^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$/;

  // Форматирует строку в UUID с дефисами
  function formatUuid(raw) {
    let val = raw.replace(/[^0-9a-fA-F]/g, '');
    let result = '';
    const parts = [8, 4, 4, 4, 12];
    let pos = 0;
    for (let i = 0; i < parts.length; i++) {
      if (pos >= val.length) break;
      if (i > 0) result += '-';
      result += val.substr(pos, parts[i]);
      pos += parts[i];
    }
    return result;
  }

  // Показывает ошибку под полем
  function showError(input, msg) {
    let err = input.parentElement.querySelector('.uuid-validation-error');
    if (!err) {
      err = document.createElement('div');
      err.className = 'uuid-validation-error';
      err.style.cssText = 'color:#dc3545;font-size:12px;margin-top:4px;';
      input.parentElement.appendChild(err);
    }
    err.textContent = msg;
    input.style.borderColor = '#dc3545';
  }

  // Убирает ошибку
  function clearError(input) {
    const err = input.parentElement.querySelector('.uuid-validation-error');
    if (err) err.textContent = '';
    input.style.borderColor = '';
  }

  // Маска + валидация для поля
  function uuidMask(input) {
    input.addEventListener('input', function (e) {
      e.target.value = formatUuid(e.target.value);
      clearError(input);
    });

    input.addEventListener('paste', function (e) {
      setTimeout(function () {
        input.value = formatUuid(input.value);
        clearError(input);
      }, 0);
    });

    // Валидация при потере фокуса
    input.addEventListener('blur', function () {
      const val = input.value.trim();
      if (val === '') return;
      if (!UUID_REGEX.test(val)) {
        showError(input, 'Неполный UUID. Нужно 32 символа, например: 44444444-4444-4444-4444-444444444444');
      } else {
        clearError(input);
      }
    });
  }

  // Валидация формы перед отправкой
  function validateUuidForm(formId, inputId) {
    const form = document.getElementById(formId);
    const input = document.getElementById(inputId);
    if (!form || !input) return;

    form.addEventListener('submit', function (e) {
      const val = input.value.trim();
      if (!UUID_REGEX.test(val)) {
        e.preventDefault();
        showError(input, 'Введите полный UUID (32 символа). Например: 44444444-4444-4444-4444-444444444444');
        input.focus();
      }
    });
  }

  // Применяем маску к полям
  const checkInput = document.getElementById('checkUserId');
  const createInput = document.getElementById('createUserId');
  if (checkInput) uuidMask(checkInput);
  if (createInput) uuidMask(createInput);

  // Валидация форм при отправке
  validateUuidForm('createForm', 'createUserId');
  validateUuidForm('checkForm', 'checkUserId');
</script>

</body>
</html>

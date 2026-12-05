<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
    <meta charset="UTF-8">
    <title>Login amministratore</title>
</head>
<body>

    <h1>Login amministratore</h1>

    <p class="errore">${errore}</p>

    <form action="${pageContext.request.contextPath}/login"
          method="post"
          class="scheda">

        <p>
            <label for="username">Username</label>
            <input id="username"
                   name="username"
                   type="text"
                   required>
        </p>

        <p>
            <label for="password">Password</label>
            <input id="password"
                   name="password"
                   type="password"
                   required>
        </p>

        <button type="submit">Accedi</button>
    </form>

</body>
</html>

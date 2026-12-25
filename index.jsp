<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Automate Resume Analyser</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@6.0.0-alpha.1/dist/css/bootstrap.min.css" rel="stylesheet"
            integrity="sha384-B/GM4XqrwHnWXNOWMbloTmrYXZg10cakYGmpfsR/bbzQ6JAJI4ihuyADKLnBgrCe" crossorigin="anonymous">
        <script type="module" src="https://cdn.jsdelivr.net/npm/bootstrap@6.0.0-alpha.1/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-1a/pXj49ZQ1aHEmrJ+gMw1otqoVsYwlEnlD8mIfY2TV03r20Y0CN7uqx1tQogjPL"
            crossorigin="anonymous"></script>
        <link rel="stylesheet" href="static/css/header.css">
        <link rel="stylesheet" href="static/css/history.css">
        <link rel="stylesheet" href="static/css/resultStyle.css">
        <link rel="stylesheet" href="static/css/formStyle.css">
        <link rel="stylesheet" href="static/css/signin.css">
        <link rel="stylesheet" href="static/css/about.css">
        <link rel="stylesheet" href="static/css/contact.css">
        <script src="https://www.google.com/recaptcha/enterprise.js" async defer></script>
    </head>

    <body class="main_container">
        <jsp:useBean id="now" class="java.util.Date" />
        <c:set var="historyVerified" scope="request"
            value="${not empty sessionScope.verifiedEmail and now.time - sessionScope.verifiedAt < 1800000}" />
        <c:set var="lockedEmail" scope="request" value="${historyVerified ? sessionScope.verifiedEmail : ''}" />
        <div class="main_container border border-white" style="min-height: 100vh;height: auto;">
            <c:import url="static/jsp/about.jsp" />
            <c:import url="static/jsp/contact.jsp" />
            <c:import url="static/jsp/header.jsp" />
            <c:import url="static/jsp/history.jsp" />
            <c:import url="static/jsp/signin.jsp" />
            <c:import url="static/jsp/result.jsp" />
            <c:import url="static/jsp/form.jsp" />
        </div>
        <script src="static/js/index.js"></script>
    </body>

    </html>
<html>
<head>
</head>

<body>
<h2>Informationen</h2>
<#list courseInformation as c>
    <p><h3>${c.name}</h3>
    Ersteller:${c.creator}<br>
    ${c.desc} <br>
    Anzahl freier Plätze:${c.freeSeats}</p>
</#list>
<input type="button" id="enroll" name="enroll" value="Einschreiben">
</body>

</html>
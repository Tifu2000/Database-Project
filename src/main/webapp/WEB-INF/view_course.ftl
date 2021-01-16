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
    <a href ="/new_enroll?id=${c.kursid}"> Einschreiben </a>
</#list>
</body>

</html>
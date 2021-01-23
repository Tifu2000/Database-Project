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
<#if subscribed>
    <h2>Liste der Aufgaben</h2>
    <#list taskInfo as t>
        <p>${t.name}</p>
    </#list>
</#if>
</body>

</html>
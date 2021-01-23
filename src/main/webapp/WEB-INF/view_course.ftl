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
    <#if !subscribed>
        <a href ="/new_enroll?id=${c.kursid}"> Einschreiben </a>
    </#if>
</#list>
<#if subscribed>
    <h2>Liste der Aufgaben</h2>
    <#list taskInfo as t>
        <a href="/new_assignment?kursid=aid=">${t.name}</a>
        <p>${t.abgabetext}</p>
        <p>
            <#if t.note == 0>Noch keine Bewertung</#if>
            <#if t.note gt 0>${t.note}</#if>
        </p>
    </#list>
</#if>
</body>

</html>
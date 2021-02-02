<html>
<head>
</head>

<body>
<h2>Informationen</h2>
<p>
<h3>${courseInfo.name}</h3>
Ersteller:${courseInfo.creator}<br>
${courseInfo.desc} <br>
Anzahl freier Plätze:${courseInfo.freeSeats}</p>
<#if !subscribed>
    <a href="/new_enroll?id=${courseInfo.kursid}"> Einschreiben </a>
</#if>
<#if subscribed>
    <form method="post">
    <input type="submit" value="Kurs löschen">
        </form>
    <h2>Liste der Aufgaben</h2>
    <#list taskInfo as t>
        <a href="/new_assignment?kursid=${courseInfo.kursid}&anummer=${t.anummer}">${t.name}</a>
        <p>${t.abgabetext}</p>
        <p>
            <#if t.aid == 0>Noch keine Abgabe :(<#elseif t.note == 0>Noch keine Bewertung</#if>
            <#if t.note != 0>${t.note}</#if>
        </p>
    </#list>
</#if>
</body>

</html>
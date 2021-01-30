<html>
<head>
</head>
<body>
<#list assignmentInformation as a>
Kurs: ${a.kursname} <br>
Aufgabe: ${a.name}  <br>
Beschreibung: ${a.desc} <br>
<form method="Post" action="/new_assignment?kursid=${a.kursid}&anummer=${a.aufgabenid}">
    Abgabetext:<br>
    <input type="text" id="loesung" name="loesung"><br>
    <input type="submit" value="Einreichen">
</form>
</body>
</#list>
</html>
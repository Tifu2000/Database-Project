<html>
<head>
</head>
<body>
<#list assignmentInformation as a>
Kurs: ${a.kursname} <br>
Aufgabe: ${a.name}  <br>
Beschreibung: ${a.desc} <br>
<form method="Get" action="/view_course?id=${a.kursid}">
    </#list>
    Abgabetext:<br>
    <input type="text" id="loesung" name="loesung"><br>
    <input type="submit" value="Einreichen">
</form>
</body>
</html>
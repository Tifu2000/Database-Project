<html>
<head>
    <title>Datenbanken</title>
</head>
<body>
<h2>Informationen</h2>

<#list courseInformation as c>
    <p><h3>${c.name}</h3></p>
    <p><h3>${c.freiePlaetze}</h3></p>
</#list>


Bitte den Einschreibeschlüssel für den Kurs eingeben:<br>


<form method="Post">
    <div>
        <label for="enrollkey">Einschreibeschlüssel:</label>
        <input type="password" id="enrollkey" name="enrollkey"><br>
    </div>
    <div>
        <input type="submit" value="Submit">
    </div>
</form>


</body>
</html>
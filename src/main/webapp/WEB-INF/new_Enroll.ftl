<html>
<head>
    <title>Datenbanken</title>
</head>
<body>
<h2>Informationen</h2>

<#list courseInformation as c>
    <p><h3>${c.name}</h3></p>





    <form method="Post">
        <#if c.einschreibeSchluesselBool>
                <div>
                    Bitte den Einschreibeschlüssel für den Kurs eingeben:<br>
                    <label for="enrollkey">Einschreibeschlüssel:</label>
                    <input type="password" id="enrollkey" name="enrollkey"><br>
                </div>
        <#else>
                <div>
                    Es gibt keinen Einschreibeschlüssel <br>
                </div>

        </#if>

        <div>
            <input type="submit" value="Einschreiben">
        </div>
    </form>




</#list>

</body>
</html>
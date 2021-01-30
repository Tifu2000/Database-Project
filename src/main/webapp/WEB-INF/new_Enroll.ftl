<html>
<head>
    <title>Datenbanken</title>
</head>
<body>
<h2>Informationen</h2>

<#list courseInformation as c>
    <p><h3>${c.name}</h3></p>





    <form method="Post">

        <#if c.einschreibeschluessel == "">
            <div>
                Es gibt keinen Einschreibeschlüssel <br>
            </div>

            <#else>
                <div>
                    Bitte den Einschreibeschlüssel für den Kurs eingeben:<br>
                    <label for="enrollkey">Einschreibeschlüssel:</label>
                    <input type="password" id="enrollkey" name="enrollkey"><br>
                </div>
        </#if>

        <div>
            <input type="submit" value="Submit">
        </div>
    </form>




</#list>

</body>
</html>
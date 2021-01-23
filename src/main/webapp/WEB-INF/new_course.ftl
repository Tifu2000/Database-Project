<html xmlns="http://www.w3.org/1999/html">
    <head>


    </head>


    <body>
        <hl><b><center>Kurs erstellen</center></b></hl>
        <form method="Post" action="/new_course">
            <label for="name">Name</label>
            <input id="name" name="name"><br>

            <label for="einschreibeschlüssel">Einschreibeschlüssel</label>
            <input type="password" id="einschreibeschlüssel" name="einschreibeschlüssel"><br>

                <label for = "anz. freier Plätze"> Anz. freier Plätze </label>
                <input type="number" id="anz. freier Plätze" name="anz. freier Plätze" min ="1" step ="1" value="0">
                <br>

            <label for="beschreibung">Beschreibung</label>
            <textarea id="beschreibung" name="beschreibung" rows = 5 cols = 50>
            </textarea><br>

            <input type="submit" value = "Erstellen">
        </form>
    </body>

</html>
<html>
<head><title>OnlineLearner</title>
    <style type="text/css">
        * {
            margin:0;
            padding:0;
        }

        body{
            text-align:center;
            background: #efe4bf none repeat scroll 0 0;
        }

        #wrapper, #meineKurse, #verfuegbareKurse{
            width:960px;
            margin:0 auto;
            text-align:center;
            background-color: #fff;
            border-radius: 0 0 10px 10px;
            padding: 20px;
            box-shadow: 1px -2px 14px rgba(0, 0, 0, 0.4);
        }

        #meineKurse, #verfuegbareKurse{
            width:960px;
            margin: 10px auto;
            text-align:left;
            background-color: #fff;
            border-radius: 10px 10px 10px 10px;
            padding: 20px;
            box-shadow: 1px -2px 14px rgba(0, 0, 0, 0.4);
        }

        .course {
            width: 920px;
            height: 100px;
            margin: 20px;
            background-color: #fff;
            border-radius: 10px 10px 10px 10px;
            box-shadow: 1px -2px 14px rgba(0, 0, 0, 0.4);
        }


        #header{
            color: #fff;
            background-color: #2c5b9c;
            height: 3.5em;
            padding: 1em 0em 1em 1em;

        }

        #site{
            background-color: #fff;
            padding: 20px 0px 0px 0px;
        }
        .centerBlock{
            margin:0 auto;
        }
    </style>

<body>
<div id="wrapper">
    <h1>Online Learner</h1>
</div>
<div id="meineKurse">
    <h2>Meine Kurse</h2>
    <p></p>
    <#list subcourses as c>
        <div class="course">
            <a href="/view_course?id=${c.kid}">${c.name}    Ersteller: ${c.creator}     freie Plätze: ${c.freeSeats}</a>
        </div>
    <div></div>
    </#list>
</div>
<div id="verfuegbareKurse">
    <h2>Verfügbare Kurse</h2>
    <#list availcourses as c>
    <p></p>
        <div class="course">
            <a href="/view_course?id=${c.kid}">${c.name}    Ersteller: ${c.creator}     freie Plätze: ${c.freeSeats}</a>
        </div>
    <div></div>
    </#list>
</div>
<div id="createCourse">
    <a href="/new_course">Kurs erstellen</a>
</div>
</body>
</html>

package de.unidue.inf.is;

import de.unidue.inf.is.utils.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Properties;

public class new_courseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    public static Connection createConnection() throws
            ClassNotFoundException , SQLException {
        Class.forName("com.ibm.db2.jcc.DB2Driver");
        Properties properties = new Properties();
        properties.setProperty("user","DBP049");
        properties.setProperty("password","co4eit3s");
        Connection connection = DriverManager.getConnection("jdbc:db2://helios.is.inf.uni-due.de:50049/learner:currentSchema=DBP049;", properties);
        return connection;
    }



    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        System.out.println("Do post wird verabeitet.");
        PrintWriter pw;
        response.setContentType("text/html");
        pw = response.getWriter();

        String kname = request.getParameter("name");
        System.out.println(kname);
        String einschreibeschluessel = request.getParameter("einschreibeschlüssel");
        int anzahl;
        if(request.getParameter("anz. freier Plätze") == ""){
            anzahl = -1;
        }else {
            anzahl = Integer.parseInt(request.getParameter("anz. freier Plätze"));
        }
        String beschreibung = request.getParameter("beschreibung");
        int benutzerid = 1;

        //Parameter überprüfen
        if(kname == "" || beschreibung == ""){
            pw.write("Du hast vergessen einen Namen oder eine Beschreibung anzugeben");
        }
        else if(kname.length() > 50){
            pw.write("Der Kursname ist zu lang");
        }else if(anzahl > 100 || anzahl < 0){
            pw.write("Die Teilnehmeranzahl ist ungültig, bitte gib eine ein die zwischen 0 und 100 liegt");
        }else{

        try{
            DBUtil.getExternalConnection();
            Connection con = createConnection();

            PreparedStatement pstmt = con.prepareStatement("INSERT INTO kurs(name,beschreibungstext,einschreibeschlüssel,freiePlaetze,ersteller) " +
                    "VALUES (?,?, ?, ?, ?) ");
            pstmt.setString(1,kname);
            pstmt.setString(2,beschreibung);
            pstmt.setString(3,einschreibeschluessel);
            pstmt.setInt(4,anzahl);
            pstmt.setInt(5,benutzerid);

            int check = pstmt.executeUpdate();
            con.close();

            if(check==1){
                pw.println("Neuer Kurs erfolgreich eingefügt!");
            }

        }catch(Exception e) {
            pw.println("Es ist ein Fehler bei der Datenbank aufgetaucht!");
            e.printStackTrace();
        }
        }
        pw.close();
    }


    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("new_course.ftl").forward(request, response);
    }


}

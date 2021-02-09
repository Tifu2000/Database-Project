package de.unidue.inf.is;

import de.unidue.inf.is.utils.DBUtil;
import de.unidue.inf.is.utils.Freemarker;
import freemarker.template.Template;
import freemarker.template.TemplateException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class view_courseServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private Map<String, Object> root = new HashMap<>();

    public class CourseInfo {
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getFreeSeats() {
            return freeSeats;
        }

        public void setFreeSeats(int freeSeats) {
            this.freeSeats = freeSeats;
        }

        public String getCreator() {
            return creator;
        }

        public void setCreator(String creator) {
            this.creator = creator;
        }

        public String getDesc() {
            return desc;
        }

        public void setDesc(String desc) {
            this.desc = desc;
        }

        String name = "Invalid Name";
        int freeSeats = 0;
        String creator = "INVALID CREATOR";
        String desc = "";
        int kursid = 0;

        public int getKursid() {
            return kursid;
        }

        public void setKursid(int kursid) {
            this.kursid = kursid;
        }

        public CourseInfo(String name, int freeSeats, String creator, String desc, int kursid) {
            this.name = name;
            this.freeSeats = freeSeats;
            this.creator = creator;
            this.desc = desc;
            this.kursid = kursid;
        }
    }

    public class TaskInfo {

        private int anummer;

        private String name = "";

        private int aid;

        private String abgabetext = "";

        private int note;

        public int getAnummer() {
            return anummer;
        }

        public void setAnummer(int anummer) {
            this.anummer = anummer;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAid() {
            return aid;
        }

        public void setAid(int aid) {
            this.aid = aid;
        }

        public String getAbgabetext() {
            return abgabetext;
        }

        public void setAbgabetext(String abgabetext) {
            this.abgabetext = abgabetext;
        }

        public int getNote() {
            return note;
        }

        public void setNote(int note) {
            this.note = note;
        }

        public TaskInfo(int anummer, String name, int aid, String abgabetext, int note) {
            this.anummer = anummer;
            this.name = name;
            this.aid = aid;
            this.abgabetext = abgabetext;
            this.note = note;
        }
    }

    private void queryDB(int kursid) {
        root.clear();
        try (Connection connection = DBUtil.getExternalConnection()) {
            PreparedStatement checkIfSubscribed = connection.prepareStatement("select * from (select count(*) as eintrag from (select * from DBP049.EINSCHREIBEN where BNUMMER = 1 and KID = ?))");
            checkIfSubscribed.setInt(1, kursid);
            ResultSet subscribedResult = checkIfSubscribed.executeQuery();
            subscribedResult.next();
            int countOfSubs = subscribedResult.getInt(1);
            boolean subscribed = false;
            if (countOfSubs == 1) {
                subscribed = true;
            } else {
                subscribed = false;
            }
            System.out.println("is subscribed" + subscribed);
            root.put("subscribed", subscribed);

            if (subscribed)  { //Wenn man im Kurs eingeschrieben ist, wird dies zusätzlich angezeigt
                //Am Ende entsteht eine Tabelle wo alle Abgaben mit ihren nötigen Informationen gespeichert werden
                PreparedStatement getCourseData = connection.prepareStatement("select ANUMMER, NAME, kursAufgabenUndAbgabeIDsUndInhalt.AID, ABGABETEXT, NOTE from\n" +
                        "(select ANUMMER, NAME, kursAufgabenUndAbgabeIDs.AID, ABGABETEXT from\n" +
                            "(select kursAufgaben.ANUMMER, NAME, AID from\n" +
                                "(select ANUMMER, NAME from DBP049.AUFGABE where KID = ?) as kursAufgaben\n" + //ANummer und Aufgabenname von jeder Aufgabe des Kurses suchen
                                "left join\n" + //Erstellt eine Tabelle, wo alle Aufgabe mit ihren Abgaben verknüpft werden(Abhängig vom Kurs und Benutzer)
                                "(select ANUMMER, AID from DBP049.EINREICHEN where KID = ? and BNUMMER = ?) as eingereichteAbgabeIDs\n" + // Sucht alle Abgaben und Aufgaben des Benutzers
                                "on kursAufgaben.ANUMMER = eingereichteAbgabeIDs.ANUMMER) as kursAufgabenUndAbgabeIDs\n" +
                            "left join\n" + //Verknüpfe jede Abgabe mit dem Abgabetext
                            "DBP049.ABGABE as abgabeInhalt on kursAufgabenUndAbgabeIDs.AID = abgabeInhalt.AID) as kursAufgabenUndAbgabeIDsUndInhalt\n" +
                        "left join\n" + //Verküpfe noch die durchschnittliche Note zu den Abgaben
                        "(select AID, AVG(NOTE) as NOTE from DBP049.BEWERTEN group by AID) as bewerteteAbgaben\n" + //Abgabe mit Durchschnittsnote erhalten
                        "on kursAufgabenUndAbgabeIDsUndInhalt.AID = bewerteteAbgaben.AID ORDER BY kursAufgabenUndAbgabeIDsUndInhalt.ANUMMER");


                getCourseData.setInt(1, kursid);
                getCourseData.setInt(2, kursid);
                getCourseData.setInt(3, 1);
                //getCourseData.setInt(4,1);


                //Packe die Abgabeninfos in eine Liste
                ResultSet resultSet = getCourseData.executeQuery();
                List<TaskInfo> taskInfoList = new ArrayList<>();
                while (resultSet.next()) {
                    TaskInfo taskInfo = new TaskInfo(resultSet.getInt(1), resultSet.getString(2), resultSet.getInt(3), resultSet.getString(4), resultSet.getInt(5));
                    if (taskInfo.abgabetext == null)
                        taskInfo.abgabetext = "";
                    if (taskInfo.name == null)
                        taskInfo.name = "";
                    taskInfoList.add(taskInfo);
                }
                root.put("taskInfo", taskInfoList);
            }

            PreparedStatement psmtm = connection.prepareStatement("SELECT name, beschreibungstext, freieplaetze , b.bname FROM " +
                    "((SELECT name, beschreibungstext, freieplaetze, ersteller FROM dbp049.kurs where kid = ?) as k " +
                                                                        "JOIN (select bnummer, name as bname FROM dbp049.benutzer) as b ON b.bnummer = k.ersteller)");

            psmtm.setInt(1, kursid);

            ResultSet rs = psmtm.executeQuery();
            CourseInfo ci = null;
            while (rs.next()) {
                ci = new CourseInfo(rs.getString(1), rs.getInt(3), rs.getString(4), rs.getString(2), kursid);
            }
            if (ci != null) {
                root.put("courseInfo", ci);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void fillTemplate(HttpServletResponse response) {
        Template template = null;
        try {
            template = Freemarker.getConfiguration().getTemplate("view_course.ftl");
        } catch (IOException e) {
            e.printStackTrace();
        }

        /* Merge data-model with template */
        try {
            template.process(root, response.getWriter());
        } catch (TemplateException | IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PrintWriter pw;
        response.setContentType("text/html");
        pw = response.getWriter();
        try (Connection con = DBUtil.getExternalConnection()) {
            int benutzerid = 1;
            //Initialisiere erstellerid und aid als ein Wert der nicht existieren kann
            int erstellerid = -1;
            int aid = -1;
            int kursid = Integer.parseInt(request.getParameter("id"));
            ArrayList<Integer> aide = new ArrayList<>();
            int i = 0;
            //Suche Ersteller des Kurses
            PreparedStatement psmtm1 = con.prepareStatement("SELECT ersteller FROM dbp049.kurs WHERE kid = ?");
            psmtm1.setInt(1, kursid);
            ResultSet rs = psmtm1.executeQuery();
            while (rs.next()) {
                erstellerid = rs.getInt(1);
            }
            // Überprüfe ob die Person die den Kurs löschen will, der Ersteller ist
            if(erstellerid == benutzerid){
                //Aid's vorher rausnehmen
                PreparedStatement psmtm0 = con.prepareStatement("SELECT aid FROM dbp049.einreichen WHERE kid = ?");
                psmtm0.setInt(1, kursid);
                ResultSet Aid = psmtm0.executeQuery();
                while(Aid.next()) {
                    aide.add(Aid.getInt(1));
                    i++;
                }

                //Einträge aus einreichen löschen
                PreparedStatement psmtm = con.prepareStatement("DELETE FROM dbp049.einreichen WHERE kid = ?");
                psmtm.setInt(1, kursid);
                psmtm.executeUpdate();
                //Einträge aus Bewerten löschen
                PreparedStatement psmtm2b = con.prepareStatement("DELETE FROM dbp049.bewerten WHERE aid = ?");
                i = 0;
                while(i < aide.size()) {
                    System.out.println(aide.get(i));
                    psmtm2b.setInt(1, aide.get(i));
                    psmtm2b.executeUpdate();
                    i++;
                }
                //Einträge aus Abgabe löschen
                PreparedStatement psmtm2 = con.prepareStatement("DELETE FROM dbp049.abgabe WHERE aid = ?");

                i=0;
                while(i < aide.size()) {
                    System.out.println(aide.get(i));
                    psmtm2.setInt(1, aide.get(i));
                    psmtm2.executeUpdate();
                    i++;
                }
                psmtm2.setInt(1, aid);
                psmtm2.executeUpdate();

                //Einträge aus Aufgabe löschen
                PreparedStatement psmtm3 = con.prepareStatement("DELETE FROM dbp049.aufgabe WHERE kid = ?");
                psmtm3.setInt(1, kursid);
                psmtm3.executeUpdate();
                //Einträge aus Einschreiben löschen
                PreparedStatement psmtm4 = con.prepareStatement("DELETE FROM dbp049.einschreiben WHERE kid = ?");
                psmtm4.setInt(1, kursid);
                psmtm4.executeUpdate();
                //Eintrag aus Kurs löschen
                PreparedStatement psmtm5 = con.prepareStatement("DELETE FROM dbp049.kurs WHERE kid = ?");
                psmtm5.setInt(1, kursid);
                psmtm5.executeUpdate();
                //Zurück zu viewMain schicken
                response.sendRedirect("/viewMain");
            } else {
                //Wenn der Benutzer nicht derjenige ist der den Kurs erstellt hat

                pw.println("Du kannst den Kurs nicht löschen, da du nicht der Ersteller bist");
            }


        } catch (Exception e) {
            pw.println("Es ist ein Fehler bei der Datenbank aufgetaucht!");
            e.printStackTrace();
        }
        pw.close();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int kursid = Integer.parseInt(request.getParameter("id"));
        queryDB(kursid);
        fillTemplate(response);
    }
}


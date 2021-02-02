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

            if (subscribed) {
                PreparedStatement getCourseData = connection.prepareStatement("select ANUMMER, NAME, kursAufgabenUndAbgabeIDsUndInhalt.AID, ABGABETEXT, NOTE from\n" +
                        "(select ANUMMER, NAME, kursAufgabenUndAbgabeIDs.AID, ABGABETEXT from\n" +
                        "(select kursAufgaben.ANUMMER, NAME, AID from\n" +
                        "(select * from (select ANUMMER, NAME from DBP049.AUFGABE where KID = ?)) as kursAufgaben\n" +
                        "left join\n" +
                        "(select ANUMMER, AID from DBP049.EINREICHEN where KID = ? and BNUMMER = ?) as eingereichteAbgabeIDs\n" +
                        "on kursAufgaben.ANUMMER = eingereichteAbgabeIDs.ANUMMER) as kursAufgabenUndAbgabeIDs\n" +
                        "left join\n" +
                        "DBP049.ABGABE as abgabeInhalt on kursAufgabenUndAbgabeIDs.AID = abgabeInhalt.AID) as kursAufgabenUndAbgabeIDsUndInhalt\n" +
                        "left join\n" +
                        "(select AID, AVG(NOTE) as NOTE from DBP049.BEWERTEN group by AID) as bewerteteAbgaben\n" +
                        "on kursAufgabenUndAbgabeIDsUndInhalt.AID = bewerteteAbgaben.AID ORDER BY kursAufgabenUndAbgabeIDsUndInhalt.ANUMMER");
                // GEADDED: ORDER BY partTwo.ANUMMER
                //AVG noch machen


                getCourseData.setInt(1, kursid);
                getCourseData.setInt(2, kursid);
                getCourseData.setInt(3, 1);
                //getCourseData.setInt(4,1);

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

            PreparedStatement psmtm = connection.prepareStatement("SELECT name, beschreibungstext, freieplaetze, ersteller FROM dbp049.kurs where kid = ?");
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
        try (Connection con = DBUtil.getExternalConnection()) {
            int benutzerid = 1;
            int erstellerid = -1;
            int aid = -1;
            int kursid = Integer.parseInt(request.getParameter("id"));
            ArrayList<Integer> aide = new ArrayList<>();
            int i = 0;
            PreparedStatement psmtm1 = con.prepareStatement("SELECT ersteller FROM dbp049.kurs WHERE kid = ?");
            psmtm1.setInt(1, kursid);
            ResultSet rs = psmtm1.executeQuery();
            while (rs.next()) {
                erstellerid = rs.getInt(1);
            }
            System.out.println(erstellerid);
<<<<<<< HEAD
            if(erstellerid == benutzerid){
                //Aid's vorher rausnehmen
                PreparedStatement psmtm0 = con.prepareStatement("SELECT aid FROM dbp049.einreichen WHERE kid = ?");
                psmtm0.setInt(1, kursid);
                ResultSet Aid = psmtm0.executeQuery();
                while(Aid.next()){
                    aide.add(Aid.getInt(1));
                    i++;
=======
            if (erstellerid == benutzerid) {
                //Aid vorher rausnehmen
                PreparedStatement psmtm0 = con.prepareStatement("SELECT aid FROM dbp049.einreichen WHERE kid = ?");
                psmtm0.setInt(1, kursid);
                ResultSet Aid = psmtm0.executeQuery();
                while (Aid.next()) {
                    aid = Aid.getInt(1);
>>>>>>> 78af29f31e7f37540043e7ba1ee7c430c67c40d2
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
<<<<<<< HEAD
                i=0;
                while(i < aide.size()) {
                    System.out.println(aide.get(i));
                    psmtm2.setInt(1, aide.get(i));
                    psmtm2.executeUpdate();
                    i++;
                }
=======
                psmtm2.setInt(1, aid);
                psmtm2.executeUpdate();
>>>>>>> 78af29f31e7f37540043e7ba1ee7c430c67c40d2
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
                PrintWriter pw;
                response.setContentType("text/html");
                pw = response.getWriter();
                pw.println("Du kannst den Kurs nicht löschen, da du nicht der Ersteller bist");
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int kursid = Integer.parseInt(request.getParameter("id"));
        queryDB(kursid);
        fillTemplate(response);
    }
}

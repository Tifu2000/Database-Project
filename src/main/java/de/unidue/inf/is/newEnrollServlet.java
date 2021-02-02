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

public class newEnrollServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Map<String, Object> root = new HashMap<>();
    private List<CourseEnrollInfo> courseEnrollInfo = new ArrayList<CourseEnrollInfo>();

    public class CourseEnrollInfo {
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEinschreibeSchluessel() {
            return einschreibeSchluessel;
        }

        public void setEinschreibeSchluessel(String einschreibeSchluessel) {
            this.einschreibeSchluessel = einschreibeSchluessel;
        }

        public int getFreiePlaetze() {
            return freiePlaetze;
        }

        public void setFreiePlaetze(int freiePlaetze) {
            this.freiePlaetze = freiePlaetze;
        }

        public boolean getEinschreibeSchluesselBool() {
            return einschreibeSchluesselBool;
        }

        public void setEinschreibeSchluesselBool(boolean einschreibeSchluesselBool) {
            this.einschreibeSchluesselBool = einschreibeSchluesselBool;
        }


        String name = "Invalid Name";
        String einschreibeSchluessel = "";
        boolean einschreibeSchluesselBool = false;
        int freiePlaetze = 0;

        public CourseEnrollInfo(String name, String einschreibeSchluessel, int freiePlaetze) {

            this.name = name;
            if (einschreibeSchluessel != null && !einschreibeSchluessel.equals("")) {
                this.einschreibeSchluessel = einschreibeSchluessel;
                this.einschreibeSchluesselBool = true;
            }

            this.freiePlaetze = freiePlaetze;

        }
    }

    private void queryKursData(int kursid) {
        root.clear();
        courseEnrollInfo.clear();
        try (Connection connection = DBUtil.getExternalConnection()) {
            PreparedStatement psmtm = connection.prepareStatement("SELECT name, einschreibeschlüssel, freiePlaetze FROM dbp049.kurs where kid = ?");
            psmtm.setInt(1, kursid);
            ResultSet rs = psmtm.executeQuery();


            while (rs.next()) {
                CourseEnrollInfo ci = new CourseEnrollInfo(rs.getString(1), rs.getString(2), rs.getInt(3));
                courseEnrollInfo.add(ci);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
        root.put("courseInformation", courseEnrollInfo);
    }

    private boolean queryIsEnrolled(int kursid, int bnummer) {

        try (Connection connection = DBUtil.getExternalConnection()) {
            PreparedStatement psmtmIsEnrolled = connection.prepareStatement("SELECT COUNT(1) FROM dbp049.einschreiben WHERE bnummer = ? AND kid = ?");
            psmtmIsEnrolled.setInt(1, bnummer);
            psmtmIsEnrolled.setInt(2, kursid);
            ResultSet rsIsEnrolled = psmtmIsEnrolled.executeQuery();

            //Sets the Boolean if the count is != 0 he is already enrolled
            boolean isEnrolledBool = false;
            while (rsIsEnrolled.next()) {
                if (rsIsEnrolled.getInt(1) != 0) {
                    isEnrolledBool = true;
                }
            }

            return isEnrolledBool;

        } catch (Exception e) {
            e.printStackTrace();
        }

        //If there is a problem just say that the person is already enrolled
        return true;


    }

    private void updateEinschreiben(int kursid, int bnummer) {
        root.clear();
        courseEnrollInfo.clear();

        try (Connection connection = DBUtil.getExternalConnection()) {
            PreparedStatement psmtmUpdateKurs = connection.prepareStatement("UPDATE dbp049.kurs SET freiePlaetze = freiePlaetze -1 WHERE kid = ?");
            psmtmUpdateKurs.setInt(1, kursid);

            int checkUpdateKurs = psmtmUpdateKurs.executeUpdate();
            if (checkUpdateKurs == 1) {
                System.out.println("FreiePlaetze vom Kurs aktualisiert!");
            }

            PreparedStatement psmtmInsertEinschreiben = connection.prepareStatement("INSERT INTO dbp049.einschreiben(bnummer,kid) VALUES (?,?) ");
            psmtmInsertEinschreiben.setInt(1, bnummer);
            psmtmInsertEinschreiben.setInt(2, kursid);

            int checkInsertEinschreiben = psmtmInsertEinschreiben.executeUpdate();
            if (checkInsertEinschreiben == 1) {
                //No problems
                System.out.println("Person wurde eingetragen!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void fillTemplate(HttpServletResponse response) {
        Template template = null;
        try {
            template = Freemarker.getConfiguration().getTemplate("new_Enroll.ftl");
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

        int kursid = Integer.parseInt(request.getParameter("id"));


        String enrollmentKey = "";
        if (request.getParameterMap().containsKey("enrollkey")) {
            enrollmentKey = request.getParameter("enrollkey");
        }

        queryKursData(kursid);
        int KursFreiePlaetze = 0;
        String Kurseinschreibeschluessel = "";
        try {
            CourseEnrollInfo InfoKursData = courseEnrollInfo.get(0);
            KursFreiePlaetze = InfoKursData.getFreiePlaetze();
            System.out.println("Die Vorlesung ist:" + KursFreiePlaetze);
            Kurseinschreibeschluessel = InfoKursData.getEinschreibeSchluessel();
            System.out.println("Das Passwort ist:" + Kurseinschreibeschluessel);


        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("KID Received is:" + kursid);
        System.out.println("POST Request Received with " + enrollmentKey);

        try {
            PrintWriter pw;
            response.setContentType("text/html");
            pw = response.getWriter();
            if (KursFreiePlaetze > 0) {
                if (enrollmentKey.equals(Kurseinschreibeschluessel)) {
                    //muss noch getestet werden ob to person schon drin ist.
                    if (!queryIsEnrolled(kursid, 1)) {
                        updateEinschreiben(kursid, 1);
                        pw.println("Es verlief alles ohne Probleme!");
                    } else {
                        //Error Nutzer ist schon eingeschrieben
                        pw.println("ERROR: Sie sind schon eingeschrieben!");
                        System.out.println("Nutzer ist schon eingeschrieben!");
                    }

                } else {
                    //Error Einschreibeschlüssel falsch
                    //request.setAttribute("errormsg","Falscher EinschreibeSchlüssel");
                    pw.println("ERROR: Falscher EinschreibeSchlüssel!");
                    System.out.println("Falscher EinschreibeSchlüssel");
                }
            } else {
                //Error nicht genug Plätze
                pw.println("ERROR: Es ist leider nicht genug Platz im Kurs vorhanden!");
                System.out.println("nicht genug Plätze");
            }
            pw.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        /*
        StringBuilder error = new StringBuilder();
        error.append("Your Enrollment Key Is not correct");
        * */

        //doGet(request, response);

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        //request.getRequestDispatcher("new_Enroll.ftl").forward(request, response);
        int kursid = Integer.parseInt(request.getParameter("id"));



        /*ToDO:
        //Ein name wird Ausgelassen wenn nichts angegeben wird. Wir wollen vielleicht sowas wie:
        //"zu dieser ID gibt es keinen Kurs!"

        Die error dem Nutzer ausgeben!!
        <#if errormsg><p>${errormsg}</p></#if>
        */
        queryKursData(kursid);
        //request.setAttribute("errormsg","Falscher EinschreibeSchlüssel");
        fillTemplate(response);

    }

}

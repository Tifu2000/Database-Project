package de.unidue.inf.is;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import de.unidue.inf.is.utils.DBUtil;
import de.unidue.inf.is.utils.Freemarker;
import freemarker.template.Template;
import freemarker.template.TemplateException;

public class newEnrollServlet extends HttpServlet{
    private static final long serialVersionUID = 1L;
    private Map<String, Object> root = new HashMap<>();
    private List<CourseEnrollInfo> courseEnrollInfo = new ArrayList<CourseEnrollInfo>();

    public class CourseEnrollInfo {
        public String getName() {
            return name;
        }

        public void setName(String name) { this.name = name; }

        public  String getEinschreibeschluessel(){return einschreibeschluessel;}
        public  void  setEinschreibeschluessel(String einschreibeschluessel){this.einschreibeschluessel = einschreibeschluessel;}

        public int getFreiePlaetze(){return freiePlaetze;}
        public void setFreiePlaetze(int freiePlaetze){this.freiePlaetze = freiePlaetze;}


        String name = "Invalid Name";
        String einschreibeschluessel = "";
        int freiePlaetze = 0;

        public CourseEnrollInfo(String name, String einschreibeschluessel, int freiePlaetze) {

            System.out.println(einschreibeschluessel);
            this.name = name;
            if(einschreibeschluessel!=null){
                this.einschreibeschluessel = einschreibeschluessel;
            }

            this.freiePlaetze = freiePlaetze;

        }



    }

    private void queryKursData(int kursid){
        root.clear();
        courseEnrollInfo.clear();
        try (Connection connection = DBUtil.getExternalConnection()) {
            PreparedStatement psmtm = connection.prepareStatement("SELECT name, einschreibeschlüssel, freiePlaetze FROM dbp049.kurs where kid = ?");
            psmtm.setInt(1,kursid);

            ResultSet rs = psmtm.executeQuery();
            while(rs.next()){
                CourseEnrollInfo ci = new CourseEnrollInfo(rs.getString(1),rs.getString(2),rs.getInt(3));
                courseEnrollInfo.add(ci);
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        root.put("courseInformation", courseEnrollInfo);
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

    private void queryEinschreibeschluessel(int kursid){
        root.clear();
        courseEnrollInfo.clear();

    }

    @Override
    protected void doPost(HttpServletRequest request,HttpServletResponse response)
            throws ServletException, IOException{

        int kursid = Integer.parseInt(request.getParameter("id"));

        queryKursData(kursid);

        String enrollmentKey = request.getParameter("enrollkey");

        try {
            CourseEnrollInfo InfoKursData = courseEnrollInfo.get(0);
            int KursFreiePlaetze = InfoKursData.getFreiePlaetze();
            System.out.println("Die Vorlesung ist:" + KursFreiePlaetze);
            String Kurseinschreibeschluessel = InfoKursData.getEinschreibeschluessel();
            System.out.println("Das Passwort ist:"+ Kurseinschreibeschluessel);

        } catch (Exception e) {
            e.printStackTrace();
        }




        System.out.println("KID Received is:" + kursid);
        System.out.println("POST Request Received with "+ enrollmentKey);




        String correctKeyFromServer = "krassesPasswort";

        /*
        StringBuilder error = new StringBuilder();
        error.append("Your Enrollment Key Is not correct");
        * */

        if(enrollmentKey.equals(correctKeyFromServer)){
            //request.setAttribute("error","Your Enrollment Key Is not correct");

        }
        doGet(request, response);

    }
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        //request.getRequestDispatcher("new_Enroll.ftl").forward(request, response);
        int kursid = Integer.parseInt(request.getParameter("id"));
        //IM MOMENT FUNKTIONIERT NUR ID=3 (Wahrscheinlich da es keine anderen kurse in der Tabelle gibt)
        //Ein name wird Ausgelassen wenn nichts angegeben wird. Wir wollen vielleicht sowas wie:
        //"zu dieser ID gibt es keinen Kurs!"


        /*ToDO:
        Das Textfeld darf nicht eingeblenden werden, wenn es keinen einschreibeschlüssel gibt
        wenn freie plätze vorhanden sind, soll es einschreibbar sein
        wenn man schon eingeschrieben ist, geht es nicht.
        */
        queryKursData(kursid);
        fillTemplate(response);
    }

}

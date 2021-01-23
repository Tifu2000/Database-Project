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
    private List courseenrollinfo = new ArrayList<newEnrollServlet.courseenrollinfo>();

    public class courseenrollinfo{
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }


        String name = "Invalid Name";

        public courseenrollinfo(String name) {

            this.name = name;
        }
    }

    private void queryNameOfKurs(int kursid){
        root.clear();
        courseenrollinfo.clear();
        try (Connection connection = DBUtil.getExternalConnection()) {
            PreparedStatement psmtm = connection.prepareStatement("SELECT name FROM dbp049.kurs where kid = ?");
            psmtm.setInt(1,kursid);

            ResultSet rs = psmtm.executeQuery();
            while(rs.next()){
                courseenrollinfo ci = new courseenrollinfo(rs.getString(1));
                courseenrollinfo.add(ci);
            }


        }catch(Exception e){
            e.printStackTrace();
        }
        root.put("courseInformation",courseenrollinfo);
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
    protected void doPost(HttpServletRequest request,HttpServletResponse response)
            throws ServletException, IOException{

        int kursid = Integer.parseInt(request.getParameter("id"));

        queryNameOfKurs(kursid);

        String enrollmentKey = request.getParameter("enrollkey");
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

        queryNameOfKurs(kursid);
        fillTemplate(response);
    }

}

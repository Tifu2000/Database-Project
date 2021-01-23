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

import de.unidue.inf.is.domain.User;
import de.unidue.inf.is.stores.UserStore;
import de.unidue.inf.is.utils.DBUtil;
import de.unidue.inf.is.utils.Freemarker;
import freemarker.template.Template;
import freemarker.template.TemplateException;


public class view_courseServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Map<String, Object> root = new HashMap<>();
    private List courseInfo = new ArrayList<view_courseServlet.courseinfo>();

    public class courseinfo {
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

        public courseinfo(String name, int freeSeats, String creator, String desc, int kursid) {
            this.name = name;
            this.freeSeats = freeSeats;
            this.creator = creator;
            this.desc = desc;
            this.kursid = kursid;
        }
    }

    private void queryDB(int kursid){
        root.clear();
        courseInfo.clear();
        try (Connection connection = DBUtil.getExternalConnection()) {
            PreparedStatement checkIfSubscribed = connection.prepareStatement("select * from (select count(*) as eintrag from (select * from DBP049.EINSCHREIBEN where BNUMMER = 1 and KID = ?))");
            checkIfSubscribed.setInt(1,kursid);
            ResultSet subscribedResult = checkIfSubscribed.executeQuery();
            subscribedResult.next();
            int countOfSubs = subscribedResult.getInt(1);
            boolean subscribed = false;
            if(countOfSubs == 1){
                subscribed = true;
            } else {
                subscribed = false;
            }
            System.out.println("is subscribed" + subscribed);
            root.put("subscribed",subscribed);

            PreparedStatement psmtm = connection.prepareStatement("SELECT name, beschreibungstext, freieplaetze, ersteller FROM dbp049.kurs where kid = ?");
            psmtm.setInt(1,kursid);

            ResultSet rs = psmtm.executeQuery();
            while(rs.next()){
                courseinfo ci = new courseinfo(rs.getString(1),rs.getInt(3), rs.getString(4),rs.getString(2),kursid);
                courseInfo.add(ci);
            }


        }catch(Exception e){
            e.printStackTrace();
        }
        root.put("courseInformation",courseInfo);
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
            protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
            int kursid = Integer.parseInt(request.getParameter("id"));
                queryDB(kursid);
                fillTemplate(response);
    }
}

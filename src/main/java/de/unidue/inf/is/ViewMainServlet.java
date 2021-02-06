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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ViewMainServlet extends HttpServlet {

    private Map<String, Object> root = new HashMap<>();

    public class Course {

        String name = "INVALID NAME";
        int freeSeats = 0;
        String creator = "INVALID CREATOR";
        int kid = 0;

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

        public int getKid() {
            return kid;
        }

        public void setKid(int kid) {
            this.kid = kid;
        }

        @Override
        public String toString() {
            return "Course{" +
                    "name='" + name + '\'' +
                    ", freeSeats=" + freeSeats +
                    ", creator='" + creator + '\'' +
                    '}';
        }

        public Course(String name, int freeSeats, String creator, int kid) {
            this.name = name;
            this.freeSeats = freeSeats;
            this.creator = creator;
            this.kid = kid;
        }
    }

    private void queryDB() {
        root.clear();
        // TODO: implement jetty sessions and put user id there
        int userID = 1;
        // connection implements auto closable interface
        List availableCourses = new ArrayList<Course>();
        List subscribedCourses = new ArrayList<Course>();
        try (Connection connection = DBUtil.getExternalConnection()) {
            //Erstellt eine Tabelle mit den eingeschriebenen Kursen
            PreparedStatement preparedStatement = connection.prepareStatement("select VISITEDCOURSE.NAME, CREATOR.NAME, VISITEDCOURSE.FREIEPLAETZE, VISITEDCOURSE.KID from\n" +
                    "(select KID, NAME, BESCHREIBUNGSTEXT, ERSTELLER, FREIEPLAETZE from (select kid as ekid from DBP049.EINSCHREIBEN WHERE BNUMMER = ?)\n" + //Alle KursIds in denen man eingeschrieben ist
                    "inner join DBP049.KURS as visitedCourse on ekid = visitedCourse.KID) as VISITEDCOURSE join DBP049.BENUTZER as CREATOR on ERSTELLER = BNUMMER");
            preparedStatement.setInt(1, userID);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                Course course = new Course(resultSet.getString(1), resultSet.getInt(3), resultSet.getString(2), resultSet.getInt(4));
                subscribedCourses.add(course);
                System.out.println(course.toString());
            }

            //Alle Kurse in denen man nicht eingeschrieben ist
            PreparedStatement preparedStatement1 = connection.prepareStatement("select COURSE.KID, COURSE.NAME, COURSE.FREIEPLAETZE, USER.NAME\n" +
                    "from (select * from DBP049.KURS where KID not in (select KID from DBP049.EINSCHREIBEN where BNUMMER = ?))\n" + //Alle KIDs in denen man nicht eingeschrieben ist
                    "as COURSE inner join DBP049.BENUTZER as USER on COURSE.ERSTELLER = USER.BNUMMER");
            preparedStatement1.setInt(1, userID);

            ResultSet resultSet1 = preparedStatement1.executeQuery();
            while (resultSet1.next()){
                Course course = new Course(resultSet1.getString(2), resultSet1.getInt(3), resultSet1.getString(4), resultSet1.getInt(1));
                availableCourses.add(course);
                System.out.println(course.toString());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        root.put("subcourses", subscribedCourses);
        root.put("availcourses", availableCourses);
    }

    private void fillTemplate(HttpServletResponse response) {
        Template template = null;
        try {
            template = Freemarker.getConfiguration().getTemplate("viewMain.ftl");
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
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        queryDB();
        fillTemplate(response);
    }
}

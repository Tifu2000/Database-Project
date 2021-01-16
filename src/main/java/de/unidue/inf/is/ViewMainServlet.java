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
import java.lang.annotation.Repeatable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ViewMainServlet extends HttpServlet {

    private List subscribedCourses = new ArrayList<Map>();

    private Map availableCourses = new HashMap<String, Object>();

    class Course {

        String name = "INVALID NAME";
        int freeSeats = 0;
        String creator = "INVALID CREATOR";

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

        public Course() {

        }
    }

    private void queryDB() {
        // TODO: implement jetty sessions and put user id there
        int userID = 1;
        // connection implements auto closable interface
        try (Connection connection = DBUtil.getExternalConnection()) {
            subscribedCourses.clear();
            PreparedStatement preparedStatement = connection.prepareStatement("select VISITEDCOURSE.NAME, CREATOR.NAME, VISITEDCOURSE.FREIEPLAETZE from\n" +
                    "(select KID, NAME, BESCHREIBUNGSTEXT, ERSTELLER, FREIEPLAETZE from (select kid as ekid from DBP049.EINSCHREIBEN WHERE BNUMMER = ?)\n" +
                    "inner join DBP049.KURS as visitedCourse on ekid = visitedCourse.KID) as VISITEDCOURSE join DBP049.BENUTZER as CREATOR on ERSTELLER = BNUMMER");
            preparedStatement.setInt(1, userID);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                Map<String, Object> entry = new HashMap<>();
                entry.put("courseName", resultSet.getString(1));
                entry.put("creatorName", resultSet.getString(2));
                entry.put("freeSeats", resultSet.getInt(3));
                subscribedCourses.add(entry);
                System.out.println(entry.toString());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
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
            template.process(subscribedCourses, response.getWriter());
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

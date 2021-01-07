package de.unidue.inf.is.stores.model;

/*
respects Java beans std.
 */

import de.unidue.inf.is.utils.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Course {

    private String name;

    private int freeSeats;

    private String creator;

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

    public Course getForUser(int id) {
        Course course = null;
        try (Connection connection = DBUtil.getExternalConnection()) {
            PreparedStatement statement = connection.prepareStatement("select VISITEDCOURSE.NAME, CREATOR.NAME, VISITEDCOURSE.FREIEPLAETZE from\n" +
                    "(select KID, NAME, BESCHREIBUNGSTEXT, ERSTELLER, FREIEPLAETZE from (select kid as ekid from DBP049.EINSCHREIBEN WHERE BNUMMER = ?)\n" +
                    "inner join DBP049.KURS as visitedCourse on ekid = visitedCourse.KID) as VISITEDCOURSE join DBP049.BENUTZER as CREATOR on ERSTELLER = BNUMMER");
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            course = new Course();
            course.name = resultSet.getString(1);
            course.creator = resultSet.getString(2);
            course.freeSeats = resultSet.getShort(3);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return course;
    }

    public Course() {
        // std. constr.
    }
}

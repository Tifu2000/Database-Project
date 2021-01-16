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


public class new_assignmentServlet extends HttpServlet {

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





    }


    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("new_assignment.ftl").forward(request, response);
    }

}

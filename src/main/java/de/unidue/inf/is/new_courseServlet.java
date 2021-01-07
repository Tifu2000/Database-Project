package de.unidue.inf.is;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

public class new_courseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if(request.getParameter("plus") != null) {
            Integer value = Integer.parseInt(request.getParameter("Stepper"));
            request.setAttribute("Stepper",++value);
            request.getRequestDispatcher("new_course.ftl").forward(request,response);
        }
        if(request.getParameter("minus") != null) {
            Integer value = Integer.parseInt(request.getParameter("Stepper"));
            request.setAttribute("Stepper",--value);
            request.getRequestDispatcher("new_course.ftl").forward(request,response);
        }

    }


    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("new_course.ftl").forward(request, response);
    }


}

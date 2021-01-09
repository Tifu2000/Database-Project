package de.unidue.inf.is;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import de.unidue.inf.is.utils.DBUtil;

public final class newEnrollServlet extends HttpServlet{
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,HttpServletResponse response)
            throws ServletException, IOException{
        String enrollmentKey = request.getParameter("enrollkey");

        System.out.println("POST Request Received with "+ enrollmentKey);

        String correctKeyFromServer = "krassesPasswort";
        //doGet(request,response);
        StringBuilder error = new StringBuilder();
        error.append("Your Enrollment Key Is not correct");
        //request.setAttribute("error",error.toString());
        if(enrollmentKey.equals(correctKeyFromServer)){
            //request.setAttribute("error","Your Enrollment Key Is not correct");
            doGet(request,response);
        } else{

            doGet(request,response);
        }


    }
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("new_Enroll.ftl").forward(request, response);
    }

}

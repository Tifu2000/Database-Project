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
import java.sql.*;
import java.util.*;


public class new_assignmentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private Map<String, Object> root = new HashMap<>();
    private List assignmentinfo = new ArrayList<new_assignmentServlet.assignmentInfo>();

    public class assignmentInfo{
        String kursname = "Invalid Name";
        String name = "Invalid Name";
        String desc = "";
        int aufgabenid = 0;
        int kursid = 0;
        public String getKursname() {
            return kursname;
        }

        public void setKursname(String kursname) {
            this.kursname = kursname;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDesc() {
            return desc;
        }

        public void setDesc(String desc) {
            this.desc = desc;
        }

        public int getAufgabenid() {
            return aufgabenid;
        }

        public void setAufgabenid(int aufgabenid) {
            this.aufgabenid = aufgabenid;
        }

        public int getKursid() {
            return kursid;
        }

        public void setKursid(int kursid) {
            this.kursid = kursid;
        }


        public assignmentInfo(String kursname,String name, String desc, int aufgabenid, int kursid) {
            this.kursname = kursname;
            this.name = name;
            this.desc = desc;
            this.aufgabenid = aufgabenid;
            this.kursid = kursid;
        }
    }

    private void queryDB(int kursid, int aufgabenid){
        root.clear();
        assignmentinfo.clear();
        try(Connection con = DBUtil.getExternalConnection()){
            PreparedStatement psmtm = con.prepareStatement("SELECT k.name,a.name,a.beschreibung FROM dbp049.aufgabe as a JOIN dbp049.kurs as k ON a.kid = k.kid WHERE a.kid = ? AND a.anummer=?");
            psmtm.setInt(1, kursid);
            psmtm.setInt(2,aufgabenid);


            ResultSet rs = psmtm.executeQuery();
            while(rs.next()){
                assignmentInfo aI = new assignmentInfo(rs.getString(1),rs.getString(2),rs.getString(3),aufgabenid,kursid);
                assignmentinfo.add(aI);
            }

        }catch(Exception e){
            e.printStackTrace();
        }
        root.put("assignmentInformation",assignmentinfo);
    }

    private void fillTemplate(HttpServletResponse response) {
        Template template = null;
        try {
            template = Freemarker.getConfiguration().getTemplate("new_assignment.ftl");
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
<<<<<<< HEAD
        int bnummer = 1;
        int kursid = Integer.parseInt(request.getParameter("kursid"));
        int abgabenid = Integer.parseInt(request.getParameter("aid"));
        String loesung = request.getParameter("loesung");
        try(Connection con = DBUtil.getExternalConnection()){
            PreparedStatement psmtm = con.prepareStatement("INSERT INTO dbp049.abgabe(aid,abgabetext) VALUES(?,?)");
            psmtm.setInt(1,abgabenid);
            psmtm.setString(2,loesung);
            psmtm.executeUpdate();
            PreparedStatement search = con.prepareStatement("select IDENTITY_VAL_LOCAL() as aid from sysibm.sysdummy1");
            ResultSet aidSet = search.executeQuery();
            PreparedStatement psmtm1 = con.prepareStatement("INSERT INTO dpb049.einreichen(bnummer,kid,anummer,aid) VALUES (?,?,?,?)");
            psmtm1.setInt(1,bnummer);
            psmtm1.setInt(2,kursid);
            psmtm1.setInt(3,);
            psmtm1.setInt(4,abgabenid);

        }catch(Exception e){
            e.printStackTrace();
        }


=======
>>>>>>> 6bf245cf773da32b840790e3fbe6e38e4d93331e

    }


    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
<<<<<<< HEAD
        int kursid = Integer.parseInt(request.getParameter("kursid"));
        int aufgabenid = Integer.parseInt(request.getParameter("aid"));
        queryDB(kursid,aufgabenid);
        fillTemplate(response);
=======
        request.getRequestDispatcher("new_assignment.ftl").forward(request, response);
>>>>>>> 6bf245cf773da32b840790e3fbe6e38e4d93331e
    }

}

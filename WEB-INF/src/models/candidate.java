package models;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import utils.DBManager;

public class Candidate {

    // ************************** PROPERTIES(VARIABlES) ***************************

    private Integer candidateId;
    private String name;
    private String email;
    private String contact;
    private Gender gender; 
    private Date dob;

    // **************************** CONSTRUCTORS *****************************

    public Candidate() {
    }

    public Candidate(String name, String email, String contact, Gender gender, Date dob) {
        this.name = name;
        this.email = email;
        this.contact = contact;
        this.gender = gender;
        this.dob = dob;
    }

    /* new candidate registration */
    public boolean newCandidateRegistration() {
        boolean flag = false;

        try {
            Connection con = DBManager.getConnection();

            String query = "insert into Candidates(name, email, contact,, gender_id, dob) values (?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, contact);
            ps.setInt(4, gender.getGenderId());
            ps.setDate(5, dob);

            int val = ps.executeUpdate();
            if (val == 1) {
                flag = true;
            }

            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return flag;
    }

    /* Check Email Exist Method */
    public static boolean checkEmailExists(String email) {
        boolean flag = false;

        try {
            Connection con = DBManager.getConnection();

            String query = "select candidate_id from candidates where email=?";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                flag = true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return flag;
    }

    /* Check Phone Exist Method */public static boolean checkPhoneExists(String phone) {
        boolean flag = false;

        try {
            Connection con = DBManager.getConnection();

            String query = "select candidate_id from candidates where contact=?";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, phone);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                flag = true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return flag;
    }

    // ************************ GETTER SETTER METHODS ***************************

    public Integer getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(Integer candidateId) {
        this.candidateId = candidateId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getContact() {
        return contact;
    }
    public void setContact(String contact) {
        this.contact = contact;
    }

    public Gender getGender() {
        return gender;
    }
    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public Date getDob() {
        return dob;
    }
    public void setDob(Date dob) {
        this.dob = dob;
    }
}
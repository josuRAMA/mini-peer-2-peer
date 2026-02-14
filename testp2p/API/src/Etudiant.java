package school;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.*;

import java.util.ArrayList;

import connection.Connexion;

public class Etudiant {
    private int id;
    private String nom;
    private String prenom;
    private int age;
    private String gender;

    public Etudiant(int id, String nom, String prenom, int age, String gender) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.age = age;
        this.gender = gender;

    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public void setAge(int age) {
        this.age = age;

    }

    public void setId(int id) {
        this.id = id;

    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;

    }

    public static void remove() {

    }

    public void finbyId() throws Exception {
        String request = "Select * from students where id = ?";
        try (Connection conn = Connexion.dbconnect()) {
            conn.setAutoCommit(false);
            PreparedStatement ps = conn.prepareStatement(request);
            ps.setInt(1, this.getId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Etudiant etudiant = null;
                etudiant.setId(rs.getInt("id"));
                etudiant.setNom(rs.getString("nom"));
                etudiant.setPrenom(rs.getString("prenom"));
                etudiant.setAge(rs.getInt("age"));
                etudiant.setGender(rs.getString("gender"));

                ;
                rs.close();
                ps.close();

            }
        } catch (Exception e) {
            throw new Exception("Erreur dans le findbyId : " + e.getMessage());
        }

    }

    public static ArrayList<Etudiant> getAllStudents() {
        ArrayList<Etudiant> liste = new ArrayList<>();
        String requete = "SELECT * FROM students";

        try (Connection conn = Connexion.dbconnect();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(requete)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nom = rs.getString("nom");
                String prenom = rs.getString("prenom");
                int age = rs.getInt("age");
                String gender = rs.getString("gender");

                liste.add(new Etudiant(id, nom, prenom, age, gender));
                stmt.close();
                rs.close();
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des employés : " + e.getMessage());
        }
        return liste;
    }
}

// public static void save (){
// String requete = "INSERT INTO ";

// try (Connection conn = Connexion.dbconnect();
// Statement stmt = conn.createStatement();
// ResultSet rs = stmt.executeQuery(requete)) {

// while (rs.next()) {
// int id = rs.getInt("id");
// String nom = rs.getString("nom");
// String prenom = rs.getString("prenom");
// int age = rs.getInt("age");
// String gender = rs.getString("genre");

// liste.add(new Etudiant(id, nom, prenom, age, gender));
// }

// } catch (SQLException e) {
// System.err.println("❌ Erreur lors de la récupération des employés : " +
// e.getMessage());
// }

// }
// return liste;
// }

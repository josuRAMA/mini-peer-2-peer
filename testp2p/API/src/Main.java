package main;

import java.util.ArrayList;
import school.*;

public class Main {
    public static void main(String[] args) {
        ArrayList<Etudiant> list_Etudiants = Etudiant.getAllStudents();

        for (Etudiant e : list_Etudiants) {
            System.out.println("Nom : " + e.getNom() + " ;  " +  "Prénom : " + e.getPrenom() + " Age :"+ e.getAge());
        }

    }

}

CREATE DATABASE try;
USE try;
create TABLE students(
    id INT AUTO_INCREMENT PRIMARY key,
    nom varchar(20),
    prenom varchar (30),
    age INT,
    gender varchar(10)
);
INSERT INTO students (nom,prenom,age,gender) values ("Mandresy","Fitia",18,"Masculin");
package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class Main {

    String url = "jdbc:postgresql://localhost:5432/postgres";
    String user = "postgres";
    String password = "malalatiana";

    public void run() {
        try (Connection connection = DriverManager.getConnection(url, user, password);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("Connexion OK ");

            boolean running = true;

            while (running) {
                System.out.println("Que veux-tu faire ? (SELECT / INSERT / UPDATE / DELETE / EXIT) ?");
                String action = sc.nextLine().trim().toUpperCase();

                switch (action) {

                    case "SELECT":
                        try (Statement stmt = connection.createStatement();
                             ResultSet rs = stmt.executeQuery("SELECT * FROM ma_table ORDER BY id ASC")) {
                            System.out.println("Contenu de ma_table :");
                            while (rs.next()) {
                                System.out.println(rs.getInt("id") + " - " + rs.getString("nom"));
                            }
                        }
                        break;

                    case "INSERT":
                        System.out.print("Nom à ajouter : ");
                        String nomInsert = sc.nextLine();
                        try (PreparedStatement ps = connection.prepareStatement(
                                "INSERT INTO ma_table (nom) VALUES (?)")) {
                            ps.setString(1, nomInsert);
                            int count = ps.executeUpdate();
                            System.out.println("Lignes insérées : " + count);
                        }
                        break;

                    case "UPDATE":
                        System.out.print("ID à modifier : ");
                        int idUpdate = Integer.parseInt(sc.nextLine());
                        System.out.print("Nouveau nom : ");
                        String nomUpdate = sc.nextLine();
                        try (PreparedStatement ps = connection.prepareStatement(
                                "UPDATE ma_table SET nom=? WHERE id=?")) {
                            ps.setString(1, nomUpdate);
                            ps.setInt(2, idUpdate);
                            int count = ps.executeUpdate();
                            System.out.println("Lignes mises à jour : " + count);
                        }
                        break;

                    case "DELETE":
                        System.out.print("ID à supprimer : ");
                        int idDelete = Integer.parseInt(sc.nextLine());
                        try (PreparedStatement ps = connection.prepareStatement(
                                "DELETE FROM ma_table WHERE id=?")) {
                            ps.setInt(1, idDelete);
                            int count = ps.executeUpdate();
                            System.out.println("Lignes supprimées : " + count);
                        }
                        break;

                    case "EXIT":
                        running = false;
                        System.out.println("Au revoir ");
                        break;

                    default:
                        System.out.println("Commande inconnue" +
                                " Essaie SELECT, INSERT, UPDATE, DELETE ou EXIT");
                }
            }

        } catch (SQLException e) {
            System.out.println("Erreur SQL : " + e.getMessage());
        }
    }
}

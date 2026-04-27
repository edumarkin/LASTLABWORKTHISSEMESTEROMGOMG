package org.example;

import org.example.DatabaseUtil;
import org.example.AuthorBook;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class AuthorsBrowser {

    public static void main(String[] args) {

        String selectAll = "SELECT * FROM Authors";

        try (
                Connection connection = DatabaseUtil.getConnection();
                Statement statement = connection.createStatement();
                ResultSet results = statement.executeQuery(selectAll)
        ) {
            System.out.println("All authors:");

            while (results.next()) {
                int id = results.getInt("AuthorID");
                String firstName = results.getString("FirstName");
                String lastName  = results.getString("LastName");

                System.out.println("ID: " + id + " — " + firstName + " " + lastName);
            }

        } catch (SQLException error) {
            System.out.println("Database error: " + error.getMessage());
        }

        Scanner scanner = new Scanner(System.in);
        System.out.print("\nEnter last-name prefix to search: ");
        String prefix = scanner.nextLine().trim();

        String searchSQL = "SELECT * FROM Authors WHERE LastName LIKE ?";

        try (
                Connection connection = DatabaseUtil.getConnection();
                PreparedStatement prepared = connection.prepareStatement(searchSQL)
        ) {
            prepared.setString(1, prefix + "%");

            ResultSet results = prepared.executeQuery();

            boolean found = false;

            while (results.next()) {
                found = true;
                int id = results.getInt("AuthorID");
                String firstName = results.getString("FirstName");
                String lastName  = results.getString("LastName");

                System.out.println("ID: " + id + " — " + firstName + " " + lastName);
            }

            if (!found) {
                System.out.println("No results found.");
            }

        } catch (SQLException error) {
            System.out.println("Database error: " + error.getMessage());
        }

        scanner.close();
    }
}
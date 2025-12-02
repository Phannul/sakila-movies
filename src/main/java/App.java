import org.apache.commons.dbcp2.BasicDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class App {
    static Scanner scnr = new Scanner(System.in);
    public static void main(String[] args) {
        dataSource();

    }

    public static void dataSource(){
        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl("jdbc:mysql://localhost:3306/sakila");
        dataSource.setUsername("root");
        dataSource.setPassword(null);

        while (true) {
            System.out.println("\n=== Sakila Actor Lookup ===");
            System.out.println("1. Search actors by LAST name");
            System.out.println("2. Search movies by actor FIRST and LAST name");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            String choice = scnr.nextLine();

            switch (choice) {
                case "1":
                    displayAllTheActorsWithThatLastName(dataSource);
                    break;
                case "2":
                    searchMoviesByActor(dataSource);
                    break;
                case "3":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }

    }

    private static void displayAllTheActorsWithThatLastName(DataSource dataSource){
        System.out.println("Enter the last name of the Actor");
        String input = scnr.nextLine();
        try(Connection connection = dataSource.getConnection();
            PreparedStatement statement = connection.prepareStatement("Select * From actor" +
                    " Where last_name = ? ");
            ){
            statement.setString(1, input);
            try (ResultSet resultSet = statement.executeQuery()){
                while(resultSet.next()){
                    String firstName = resultSet.getString("first_name");
                    String lastName = resultSet.getString("last_name");
                    System.out.println("First Name :" + firstName + "\n Last Name: " + lastName);
                }
            }
        }catch (SQLException e){
            System.out.println(e);
        }
    }
    private static void searchMoviesByActor(DataSource dataSource){
        System.out.println("Enter the FIRST name of the Actor:");
        String firstName = scnr.nextLine();

        if (firstName == null || firstName.isBlank()) {
            System.out.println("Invalid first name.");
            return;
        }

        System.out.println("Enter the LAST name of the Actor:");
        String lastName = scnr.nextLine();

        if (lastName == null || lastName.isBlank()) {
            System.out.println("Invalid last name.");
            return;
        }
        try(Connection connection = dataSource.getConnection();
            PreparedStatement ps = connection.prepareStatement("select  f.film_id, f.title \n" +
                    " from actor a\n" +
                    " join film_actor fa \n" +
                    " on a.actor_id = fa.actor_id \n" +
                    " join film f\n" +
                    " on f.film_id = fa.film_id " +
                    " where UPPER(a.first_name) = UPPER(?) AND UPPER(a.last_name) = UPPER(?)")
        ){
            ps.setString(1, firstName);
            ps.setString(2,lastName);
            try(ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    String filmID = rs.getString("film_id");
                    String filmTitle = rs.getString("title");
                    System.out.println("Film ID: " + filmID + "\n Filme Title: " + filmTitle);
                }
            }
        }catch (SQLException e){
            System.out.println(e);
        }
    }

}

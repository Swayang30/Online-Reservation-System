import java.sql.*;
import java.util.Scanner;
import java.util.Random;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Task1 {
    private static final int min = 1000;
    private static final int max = 9999;

    public static class user {
        private String username;
        private String password;

        Scanner sc = new Scanner(System.in);

        public user() {
        }

        public String getUsername() {
            System.out.print("Enter username: ");
            username = sc.nextLine();
            return username;
        }

        public String getPassword() {
            System.out.print("Enter password: ");
            password = sc.nextLine();
            return password;
        }
    }

    public static class PnrRecord {
        private int pnrNumber;
        private String passengerName;
        private String trainNumber;
        private String classType;
        private String journeyDate;
        private String from;
        private String to;

        Scanner sc = new Scanner(System.in);

        public int getpnrNumber() {
            Random random = new Random();
            pnrNumber = random.nextInt(max - min + 1) + min;
            return pnrNumber;
        }

        public String getPassengerName() {
            System.out.print("Enter passenger name: ");
            passengerName = sc.nextLine();
            return passengerName;
        }

        public String gettrainNumber() {
            System.out.print("Enter train number: ");
            trainNumber = sc.nextLine();
            return trainNumber;
        }

        public String getclassType() {
            System.out.print("Enter class type: ");
            classType = sc.nextLine();
            return classType;
        }

        public String getjourneyDate() {
            System.out.print("Enter journey date (YYYY-MM-DD): ");
            journeyDate = sc.nextLine();
            return journeyDate;
        }

        public String getfrom() {
            System.out.print("Enter departure station: ");
            from = sc.nextLine();
            return from;
        }

        public String getto() {
            System.out.print("Enter arrival station: ");
            to = sc.nextLine();
            return to;
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        user ul = new user();
        String username = ul.getUsername();
        String password = ul.getPassword();

        String url = "jdbc:mysql://localhost:3306/?user=root";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection connection = DriverManager.getConnection(url, username, password)) {
                System.out.println("Connected to the database successfully!");
                while (true) {
                    String InsertQuery = "INSERT INTO reservation  VALUES (?, ?, ?, ?, ?, ?, ?)";
                    String DeleteQuery = "DELETE FROM reservation WHERE pnrNumber = ?";
                    String ShowQuery = "SELECT * FROM reservation ";

                    System.out.println("Enter the choice: ");
                    System.out.println("1. Insert Record.\n");
                    System.out.println("2. Delete Record.\n");
                    System.out.println("3. Show All Records.\n");
                    System.out.println("4. Exit.\n");

                    int choice = sc.nextInt();
                    if (choice == 1) {
                        PnrRecord p1 = new PnrRecord();
                        int pnr_number = p1.getpnrNumber();
                        String passengerName = p1.getPassengerName();
                        String trainNumber = p1.gettrainNumber();
                        String classType = p1.getclassType();
                        String journeyDate = p1.getjourneyDate();
                        String from = p1.getfrom();
                        String to = p1.getto();

                        try (PreparedStatement preparedStatement = connection.prepareStatement(InsertQuery)) {
                            preparedStatement.setInt(1, pnr_number);
                            preparedStatement.setString(2, passengerName);
                            preparedStatement.setString(3, trainNumber);
                            preparedStatement.setString(4, classType);
                            preparedStatement.setString(5, journeyDate);
                            preparedStatement.setString(6, from);
                            preparedStatement.setString(7, to);

                            int rowsAffected = preparedStatement.executeUpdate();
                            if (rowsAffected > 0) {
                                System.out.println("Record inserted successfully!");
                            } else {
                                System.out.println("Failed to insert record.");
                            }
                        }

                        catch (SQLException e) {
                            System.err.println("Error inserting record: " + e.getMessage());
                        }
                    }

                    else if (choice == 2) {
                        System.out.println("Enter PNR number to delete: ");
                        int pnrNumber = sc.nextInt();

                        try (PreparedStatement preparedStatement = connection.prepareStatement(DeleteQuery)) {
                            preparedStatement.setInt(1, pnrNumber);

                            int rowsAffected = preparedStatement.executeUpdate();
                            if (rowsAffected > 0) {
                                System.out.println("Record deleted successfully!");
                            } else {
                                System.out.println("Failed to delete record.");
                            }
                        }

                        catch (SQLException e) {
                            System.err.println("Error deleting record: " + e.getMessage());
                        }
                    }

                    else if (choice == 3) {
                        try (PreparedStatement preparedStatement = connection.prepareStatement(ShowQuery);
                                ResultSet resultSet = preparedStatement.executeQuery()) {
                            System.out.println("All Records:");
                            System.out.println("-----------------------------");

                            while (resultSet.next()) {
                                System.out.println("PNR Number: " + resultSet.getInt("pnrNumber"));
                                System.out.println("Passenger Name: " + resultSet.getString("passengerName"));
                                System.out.println("Train Number: " + resultSet.getString("trainNumber"));
                                System.out.println("Class Type: " + resultSet.getString("classType"));
                                System.out.println("Journey Date: " + resultSet.getString("journeyDate"));
                                System.out.println("From: " + resultSet.getString("from"));
                                System.out.println("To: " + resultSet.getString("to"));
                                System.out.println("-----------------------------");
                            }
                        }

                        catch (SQLException e) {
                            System.err.println("Error retrieving records: " + e.getMessage());
                        }
                    }

                    else if (choice == 4) {
                        System.out.println("Exiting...");
                        break;
                    }

                    else {
                        System.out.println("Invalid choice. Please try again.");
                    }
                }

            }

            catch (SQLException e) {
                System.err.println("Connection failed: " + e.getMessage());
            }
        }

        catch (ClassNotFoundException e) {
            System.err.println("JDBC Driver not found: " + e.getMessage());
        }

        finally {
            sc.close();
        }
    }
}
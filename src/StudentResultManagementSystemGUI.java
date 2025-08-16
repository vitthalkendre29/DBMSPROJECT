import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;

public class StudentResultManagementSystemGUI extends JFrame {

    private JPanel loginPanel;
    private JPanel adminPanel;
    private JPanel studentPanel;
    private JPanel containerPanel;

    private JTextField adminUsernameField;
    private JPasswordField adminPasswordField;
    private JButton adminLoginButton;

    private JTextField studentRollNumberField;
    private JTextField studentMotherNameField;
    private JButton studentLoginButton;

    private JButton addStudentButton;
    private JButton addStudentMarksButton;
    private JButton goToLoginButton;

    private JLabel studentNameLabel;
    private JLabel studentRollNumberLabel;
    private JLabel studentMotherNameLabel;
    private JLabel studentTotalMarksLabel;
    private JLabel studentGradeLabel;

    private JButton downloadButton;

    private Connection connection;
    private CardLayout cardLayout;

    public StudentResultManagementSystemGUI() {
        // Initialize Database Connection
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/student_result1", "root", "Vicky@123");
            System.out.println("Database connected successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Error connecting to database: " + ex.getMessage());
        }

        // Initialize Panels and Components
        initComponents();

        // Set up the frame
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void initComponents() {
        // CardLayout container
        cardLayout = new CardLayout();
        containerPanel = new JPanel(cardLayout);
        // Modern Fonts
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 14);

        // Panels initialization
        loginPanel = new JPanel();
        loginPanel.setLayout(new GridBagLayout());
        loginPanel.setBackground(Color.WHITE); // Modern white background
        loginPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        adminPanel = new JPanel();
        adminPanel.setLayout(new GridBagLayout());
        adminPanel.setBackground(new Color(245, 245, 245)); // Light gray background
        adminPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // Margin around panel

        studentPanel = new JPanel();
        studentPanel.setLayout(new GridBagLayout());
        studentPanel.setBackground(new Color(250, 250, 250)); // Very light gray background
        studentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // Margin around panel

        // Administrator Login Section
        adminUsernameField = new JTextField(15);
        adminUsernameField.setFont(labelFont);
        adminPasswordField = new JPasswordField(15);
        adminPasswordField.setFont(labelFont);
        adminLoginButton = new JButton("Login");
        adminLoginButton.setFont(buttonFont);
        adminLoginButton.setBackground(new Color(0, 123, 255)); // Bootstrap blue
        adminLoginButton.setForeground(Color.WHITE);
        adminLoginButton.setFocusPainted(false);
        adminLoginButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        adminLoginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = adminUsernameField.getText();
                String password = new String(adminPasswordField.getPassword());
                if (username.equals("admin") && password.equals("password")) {
                    cardLayout.show(containerPanel, "adminPanel");
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid username or password");
                }
            }
        });

        // Student Login Section
        studentRollNumberField = new JTextField(15);
        studentRollNumberField.setFont(labelFont);
        studentMotherNameField = new JTextField(15);
        studentMotherNameField.setFont(labelFont);
        studentLoginButton = new JButton("Login");
        studentLoginButton.setFont(buttonFont);
        studentLoginButton.setBackground(new Color(0, 123, 255)); // Bootstrap blue
        studentLoginButton.setForeground(Color.WHITE);
        studentLoginButton.setFocusPainted(false);
        studentLoginButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        studentLoginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String rollNumber = studentRollNumberField.getText();
                String motherName = studentMotherNameField.getText();
                try {
                    PreparedStatement statement = connection.prepareStatement(
                            "SELECT * FROM students WHERE roll_number = ? AND mother_name = ?");
                    statement.setString(1, rollNumber);
                    statement.setString(2, motherName);
                    ResultSet resultSet = statement.executeQuery();

                    if (resultSet.next()) {
                        cardLayout.show(containerPanel, "studentPanel");

                        studentNameLabel.setText("Name: " + resultSet.getString("name"));
                        studentRollNumberLabel.setText("Roll Number: " + resultSet.getString("roll_number"));
                        studentMotherNameLabel.setText("Mother's Name: " + resultSet.getString("mother_name"));
                        studentTotalMarksLabel.setText("Total Marks: " + resultSet.getString("total_marks"));
                        studentGradeLabel.setText("Grade: " + resultSet.getString("grade"));
                    } else {
                        JOptionPane.showMessageDialog(null, "Invalid roll number or mother name");
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
                }
            }
        });

        // Admin Panel Buttons
        addStudentButton = new JButton("Add Student");
        addStudentButton.setFont(buttonFont);
        addStudentButton.setBackground(new Color(0, 123, 255)); // Bootstrap blue
        addStudentButton.setForeground(Color.WHITE);
        addStudentButton.setFocusPainted(false);
        addStudentButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        addStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String PRN = JOptionPane.showInputDialog("Enter student PRN");
                String name = JOptionPane.showInputDialog("Enter student name");
                String rollNumber = JOptionPane.showInputDialog("Enter student roll number");
                String motherName = JOptionPane.showInputDialog("Enter student mother name");
                try {
                    PreparedStatement checkPRNStatement = connection.prepareStatement("SELECT * FROM students WHERE PRN = ?");
                    checkPRNStatement.setString(1, PRN);
                    ResultSet resultSet = checkPRNStatement.executeQuery();
                    if (resultSet.next()) {
                        JOptionPane.showMessageDialog(null, "PRN already exists. Cannot add student.");
                        }
                    else {
                        PreparedStatement statement = connection.prepareStatement(
                                "INSERT INTO students (PRN,name, roll_number, mother_name) VALUES (?,?, ?, ?)");
                        statement.setString(1, PRN);
                        statement.setString(2, name);
                        statement.setString(3, rollNumber);
                        statement.setString(4, motherName);
                        statement.executeUpdate();
                        JOptionPane.showMessageDialog(null, "Student added successfully!");
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
                }
            }
        });

        addStudentMarksButton = new JButton("Add Student Marks");
        addStudentMarksButton.setFont(buttonFont);
        addStudentMarksButton.setBackground(new Color(0, 123, 255)); // Bootstrap blue
        addStudentMarksButton.setForeground(Color.WHITE);
        addStudentMarksButton.setFocusPainted(false);
        addStudentMarksButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        addStudentMarksButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String rollNumber = JOptionPane.showInputDialog("Enter student roll number");

                // Taking input for 5 subjects
                String subject1Marks = JOptionPane.showInputDialog("Enter marks for Subject 1");
                String subject2Marks = JOptionPane.showInputDialog("Enter marks for Subject 2");
                String subject3Marks = JOptionPane.showInputDialog("Enter marks for Subject 3");
                String subject4Marks = JOptionPane.showInputDialog("Enter marks for Subject 4");
                String subject5Marks = JOptionPane.showInputDialog("Enter marks for Subject 5");

                try {
                    // Check if roll number exists in the 'students' table
                    PreparedStatement checkRollNumberStatement = connection.prepareStatement(
                            "SELECT * FROM students WHERE roll_number = ?");
                    checkRollNumberStatement.setString(1, rollNumber);
                    ResultSet resultSet = checkRollNumberStatement.executeQuery();

                    if (resultSet.next()) {
                        // Insert the marks for the 5 subjects into the 'marks' table
                        PreparedStatement statement = connection.prepareStatement(
                                "INSERT INTO marks (roll_number, subject1, subject2, subject3, subject4, subject5) VALUES (?, ?, ?, ?, ?, ?)");
                        statement.setString(1, rollNumber);
                        statement.setInt(2, Integer.parseInt(subject1Marks));
                        statement.setInt(3, Integer.parseInt(subject2Marks));
                        statement.setInt(4, Integer.parseInt(subject3Marks));
                        statement.setInt(5, Integer.parseInt(subject4Marks));
                        statement.setInt(6, Integer.parseInt(subject5Marks));

                        statement.executeUpdate();
                        JOptionPane.showMessageDialog(null, "Student marks added successfully!");
                    } else {
                        JOptionPane.showMessageDialog(null, "Student with this roll number does not exist.");
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Please enter valid numbers for marks.");
                }
            }
        });



        goToLoginButton = new JButton("Go to Login");
        goToLoginButton.setFont(buttonFont);
        goToLoginButton.setBackground(new Color(0, 123, 255)); // Bootstrap blue
        goToLoginButton.setForeground(Color.white);
        goToLoginButton.setFocusPainted(false);
        goToLoginButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        goToLoginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(containerPanel, "loginPanel");
            }
        });

        // Student Panel
        studentNameLabel = new JLabel();
        studentNameLabel.setFont(labelFont);
        studentRollNumberLabel = new JLabel();
        studentRollNumberLabel.setFont(labelFont);
        studentMotherNameLabel = new JLabel();
        studentMotherNameLabel.setFont(labelFont);
        studentTotalMarksLabel = new JLabel();
        studentTotalMarksLabel.setFont(labelFont);
        studentGradeLabel = new JLabel();
        studentGradeLabel.setFont(labelFont);


        downloadButton = new JButton("Download");
        downloadButton.setFont(buttonFont);
        downloadButton.setBackground(new Color(0, 123, 255)); // Bootstrap blue
        downloadButton.setForeground(Color.WHITE);
        downloadButton.setFocusPainted(false);
        downloadButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        downloadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Open a file chooser to select where to save the file
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Specify a file to save");

                int userSelection = fileChooser.showSaveDialog(null);
                if (userSelection == JFileChooser.APPROVE_OPTION) {
                    File fileToSave = fileChooser.getSelectedFile();

                    try {
                        // Fetch student roll number from the label
                        String rollNumber = studentRollNumberLabel.getText().split(": ")[1];

                        // Query the database for student's detailed marks and grade from 'students' table
                        PreparedStatement studentStatement = connection.prepareStatement(
                                "SELECT * FROM students WHERE roll_number = ?");
                        studentStatement.setString(1, rollNumber);
                        ResultSet studentResultSet = studentStatement.executeQuery();

                        // Query the database for subject marks from 'marks' table
                        PreparedStatement marksStatement = connection.prepareStatement(
                                "SELECT subject1, subject2, subject3, subject4, subject5 FROM marks WHERE roll_number = ?");
                        marksStatement.setString(1, rollNumber);
                        ResultSet marksResultSet = marksStatement.executeQuery();

                        if (studentResultSet.next() && marksResultSet.next()) {
                            // Writing student data to CSV file
                            FileWriter fileWriter = new FileWriter(fileToSave + ".txt");
                            // Header with fixed-width columns
                            fileWriter.write(String.format("%-12s %-20s %-15s %-20s %-12s %-8s %-10s %-10s %-10s %-10s %-10s\n",
                                    "PRN", "Name", "Roll Number", "Mother's Name", "Total Marks", "Grade", "Subject1", "Subject2", "Subject3", "Subject4", "Subject5"));

// Data with fixed-width formatting
                            fileWriter.write(String.format("%-12s %-20s %-15s %-20s %-12d %-8s %-10d %-10d %-10d %-10d %-10d\n",
                                    studentResultSet.getString("PRN"),
                                    studentResultSet.getString("name"),
                                    studentResultSet.getString("roll_number"),
                                    studentResultSet.getString("mother_name"),
                                    studentResultSet.getInt("total_marks"),
                                    studentResultSet.getString("grade"),
                                    marksResultSet.getInt("subject1"),
                                    marksResultSet.getInt("subject2"),
                                    marksResultSet.getInt("subject3"),
                                    marksResultSet.getInt("subject4"),
                                    marksResultSet.getInt("subject5")
                            ));

                            fileWriter.close();

                            JOptionPane.showMessageDialog(null, "File saved successfully!");
                        } else {
                            JOptionPane.showMessageDialog(null, "No data found for the student.");
                        }
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(null, "Error fetching student data: " + ex.getMessage());
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(null, "Error writing to file: " + ex.getMessage());
                    }
                }
            }
        });



        // Add components to panels
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0;
        gbc.gridy = 0;
        loginPanel.add(new JLabel("Admin Username:"), gbc);

        gbc.gridx = 1;
        loginPanel.add(adminUsernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        loginPanel.add(new JLabel("Admin Password:"), gbc);

        gbc.gridx = 1;
        loginPanel.add(adminPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        loginPanel.add(adminLoginButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        loginPanel.add(new JLabel("Student Roll Number:"), gbc);

        gbc.gridx = 1;
        loginPanel.add(studentRollNumberField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        loginPanel.add(new JLabel("Mother's Name:"), gbc);

        gbc.gridx = 1;
        loginPanel.add(studentMotherNameField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 5;
        loginPanel.add(studentLoginButton, gbc);

        // Admin Panel Buttons
        gbc.gridx = 0;  // Column 0
        gbc.gridy = 0;  // Row 0
        gbc.anchor = GridBagConstraints.CENTER;  // Center the button
        adminPanel.add(addStudentButton, gbc);

        gbc.gridy = 2;  // Move to the next row
        adminPanel.add(addStudentMarksButton, gbc);

        gbc.gridy = 1;  // Move to the next row for "Go to Login"
        adminPanel.add(goToLoginButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 0;
        studentPanel.add(studentNameLabel, gbc);

        gbc.gridy = 1;
        studentPanel.add(studentRollNumberLabel, gbc);

        gbc.gridy = 2;
        studentPanel.add(studentMotherNameLabel, gbc);

        gbc.gridy = 3;
        studentPanel.add(studentTotalMarksLabel, gbc);

        gbc.gridy = 4;
        studentPanel.add(studentGradeLabel, gbc);

        gbc.gridy = 5;
        studentPanel.add(downloadButton, gbc);

        gbc.gridy = 6;
        studentPanel.add(goToLoginButton, gbc);

        // Add panels to container
        containerPanel.add(loginPanel, "loginPanel");
        containerPanel.add(adminPanel, "adminPanel");
        containerPanel.add(studentPanel, "studentPanel");

        // Initially show login panel
        cardLayout.show(containerPanel, "loginPanel");

        // Add container panel to the frame
        add(containerPanel);
    }

    public static void main(String[] args) {
        new StudentResultManagementSystemGUI();
    }
}

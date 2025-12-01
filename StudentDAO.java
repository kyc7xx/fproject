// Package para sa database operations
package sis.database;

// Import necessary classes
import sis.models.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// StudentDAO class - handles all database operations para sa students
public class StudentDAO {
    // Connection object - kukuha from DatabaseConnection
    private Connection connection;
    
    // Constructor - initialize connection
    public StudentDAO() {
        this.connection = DatabaseConnection.getConnection();
    }
    
    // Method para mag-add ng new student sa database
    // @param student - Student object na i-add
    // @return true kung successful, false kung may error
    public boolean addStudent(Student student) {
        // SQL query para mag-insert - prepared statement para secure
        String query = "INSERT INTO students (id, name, email, phone, course, status) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            // Set parameters - replace yung question marks sa query
            pstmt.setString(1, student.getId());             // Student ID
            pstmt.setString(2, student.getName());           // Name
            pstmt.setString(3, student.getEmail());          // Email
            pstmt.setString(4, student.getPhone());          // Phone
            pstmt.setString(5, student.getCourse());         // Course
            pstmt.setString(6, student.getStatus());         // Status
            
            // Execute update - returns number of affected rows
            int rowsAffected = pstmt.executeUpdate();
            
            // Return true kung may na-insert (rows > 0)
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            // Print error message
            System.err.println("❌ Error adding student: " + e.getMessage());
            e.printStackTrace();
            return false;  // Return false kung may error
        }
    }
    
    // Method para mag-update ng existing student
    // @param student - Student object with updated data
    // @return true kung successful
    public boolean updateStudent(Student student) {
        // SQL update query
        String query = "UPDATE students SET name=?, email=?, phone=?, course=?, status=? WHERE id=?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            // Set parameters
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getEmail());
            pstmt.setString(3, student.getPhone());
            pstmt.setString(4, student.getCourse());
            pstmt.setString(5, student.getStatus());
            pstmt.setString(6, student.getId());             // WHERE clause
            
            // Execute at return result
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating student: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Method para mag-delete ng student
    // @param studentId - ID ng student na i-delete
    // @return true kung successful
    public boolean deleteStudent(String studentId) {
        // SQL delete query
        String query = "DELETE FROM students WHERE id=?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, studentId);                   // Set student ID
            
            return pstmt.executeUpdate() > 0;                // Execute at return
            
        } catch (SQLException e) {
            System.err.println("❌ Error deleting student: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Method para kunin yung specific student by ID
    // @param studentId - ID ng student
    // @return Student object or null kung wala
    public Student getStudentById(String studentId) {
        String query = "SELECT * FROM students WHERE id=?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, studentId);
            
            // Execute query - returns ResultSet
            ResultSet rs = pstmt.executeQuery();
            
            // Check kung may result
            if (rs.next()) {
                // Create Student object from result set
                return new Student(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("course"),
                    rs.getString("status")
                );
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting student: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;  // Return null kung wala or may error
    }
    
    // Method para kunin lahat ng students
    // @return List of all students
    public List<Student> getAllStudents() {
        // Create empty list para sa results
        List<Student> students = new ArrayList<>();
        
        // SQL query - get all students, ordered by name
        String query = "SELECT * FROM students ORDER BY name ASC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            // Loop through all results
            while (rs.next()) {
                // Create Student object para sa each row
                Student student = new Student(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("course"),
                    rs.getString("status")
                );
                
                // Add sa list
                students.add(student);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting all students: " + e.getMessage());
            e.printStackTrace();
        }
        
        return students;  // Return list (empty kung wala or may error)
    }
    
    // Method para mag-search ng students
    // @param keyword - search keyword
    // @return List of matching students
    public List<Student> searchStudents(String keyword) {
        List<Student> students = new ArrayList<>();
        
        // SQL query with LIKE - searches sa lahat ng fields
        String query = "SELECT * FROM students WHERE " +
                      "id LIKE ? OR name LIKE ? OR email LIKE ? OR " +
                      "phone LIKE ? OR course LIKE ? OR status LIKE ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            // Set keyword para sa lahat ng parameters - with wildcards
            String searchPattern = "%" + keyword + "%";
            for (int i = 1; i <= 6; i++) {
                pstmt.setString(i, searchPattern);
            }
            
            // Execute query
            ResultSet rs = pstmt.executeQuery();
            
            // Loop through results
            while (rs.next()) {
                Student student = new Student(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("course"),
                    rs.getString("status")
                );
                students.add(student);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error searching students: " + e.getMessage());
            e.printStackTrace();
        }
        
        return students;
    }
    
    // Method para kunin yung total count ng students
    // @return total number of students
    public int getTotalStudents() {
        String query = "SELECT COUNT(*) as total FROM students";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            // Get first result
            if (rs.next()) {
                return rs.getInt("total");                   // Return count
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting student count: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;  // Return 0 kung may error
    }
    
    // Method para kunin count by status
    // @param status - status na i-count (Active, Inactive, Graduated)
    // @return count ng students with specified status
    public int getStudentCountByStatus(String status) {
        String query = "SELECT COUNT(*) as total FROM students WHERE status=?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, status);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total");
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting student count by status: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
}

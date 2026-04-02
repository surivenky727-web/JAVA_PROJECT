# Digital Outpass System

A Java-based desktop application for managing student outpass requests. This system provides separate interfaces for students and administrators to manage and approve outpass requests with an intuitive GUI.

## Features

### Student Features
- **User Registration**: Create new student accounts
- **User Login**: Secure authentication for students
- **Apply for Outpass**: Submit outpass requests with start and end dates
- **View Requests**: Track the status of submitted outpass requests
- **Dashboard**: Centralized view of student information and request history

### Admin Features
- **Admin Login**: Secure administrative access
- **View All Requests**: Browse all submitted outpass requests
- **Manage Requests**: Approve or reject student outpass requests
- **Admin Dashboard**: Overview of system statistics and pending requests

## Technology Stack

- **Language**: Java
- **GUI Framework**: Java Swing
- **Database**: MySQL
- **Architecture**: DAO (Data Access Object) pattern
- **Build Tool**: Maven (bin/ and lib/ directories)

## Project Structure

```
jproject/
├── src/
│   ├── Main.java                    # Application entry point
│   ├── MainFrame.java               # Main GUI frame with navigation
│   ├── StudentLogin.java            # Student login panel
│   ├── StudentRegistration.java     # Student registration panel
│   ├── StudentDashboard.java        # Student dashboard UI
│   ├── ApplyOutpass.java            # Outpass application form
│   ├── ViewRequests.java            # Request viewing interface
│   ├── AdminLogin.java              # Admin login panel
│   ├── AdminDashboard.java          # Admin dashboard UI
│   ├── DatabaseConnection.java      # Database connection utility
│   ├── StudentDAO.java              # Student data access object
│   ├── OutpassDAO.java              # Outpass request data access object
│   ├── AdminDAO.java                # Admin data access object
│   ├── StudentRegistration.java     # Student registration model
│   └── OutpassRequest.java          # Outpass request model
├── database.sql                     # Database schema
├── setttings.json                   # Configuration file
└── README.md                        # This file
```

## Database Schema

### students Table
- `student_id`: Auto-incrementing primary key
- `name`: Student name
- `email`: Unique student email
- `password`: Hashed password

### outpass_requests Table
- `request_id`: Auto-incrementing primary key
- `student_id`: Foreign key referencing students
- `reason`: Reason for outpass request
- `start_date`: Outpass start date
- `end_date`: Outpass end date
- `status`: Request status (Pending/Approved/Rejected)

## Installation

### Prerequisites
- Java 8 or higher
- MySQL Server
- JDBC MySQL driver

### Setup Steps

1. **Clone/Download the project**
   ```bash
   cd jproject
   ```

2. **Create the database**
   ```bash
   mysql -u root -p < database.sql
   ```

3. **Configure database connection**
   - Update `DatabaseConnection.java` with your MySQL credentials:
     ```java
     String url = "jdbc:mysql://localhost:3306/outpass_db";
     String user = "your_username";
     String password = "your_password";
     ```

4. **Compile the project**
   ```bash
   javac -cp bin:lib/* src/*.java -d bin
   ```

5. **Run the application**
   ```bash
   java -cp bin:lib/* Main
   ```

## Usage

### For Students

1. **Launch the application** and select "Student" from the main menu
2. **Register**: Click "Register" to create a new account
3. **Login**: Enter your email and password
4. **Apply for Outpass**: 
   - Click "Apply for Outpass" on the dashboard
   - Fill in the reason, start date, and end date
   - Submit the request
5. **View Requests**: Check the status of your submitted requests

### For Admins

1. **Launch the application** and select "Admin" from the main menu
2. **Login**: Enter admin credentials
3. **Review Requests**: View all pending outpass requests
4. **Manage Requests**: Approve or reject requests as needed

## File Descriptions

| File | Purpose |
|------|---------|
| `Main.java` | Application entry point that initializes the Swing GUI |
| `MainFrame.java` | Main application window with navigation between panels |
| `StudentLogin.java` | Student authentication interface |
| `AdminLogin.java` | Administrator authentication interface |
| `StudentDashboard.java` | Student portal dashboard |
| `AdminDashboard.java` | Administrator control panel |
| `ApplyOutpass.java` | Form for submitting new outpass requests |
| `ViewRequests.java` | Interface for viewing request history |
| `DatabaseConnection.java` | Database connection management |
| `StudentDAO.java` | Database operations for students |
| `OutpassDAO.java` | Database operations for outpass requests |
| `AdminDAO.java` | Database operations for admins |
| `StudentRegistration.java` | Student registration model class |
| `OutpassRequest.java` | Outpass request model class |

## Configuration

Adjust the following in `setttings.json` or configuration files:
- Database host, port, and credentials
- Application window size and position
- UI theme and styling preferences

## Security Considerations

- Passwords should be hashed before storing in the database
- Implement proper input validation to prevent SQL injection
- Use prepared statements for all database queries
- Add authentication tokens for session management

## Future Enhancements

- Email notifications for request status updates
- Export reports in PDF format
- Mobile app version
- Multi-department support
- Advanced filtering and search capabilities
- Audit logging for all admin actions

## License

This project is provided as-is for educational purposes.

## Support

For issues or questions regarding the Digital Outpass System, please contact the development team.

---

**Version**: 1.0  
**Last Updated**: April 2026

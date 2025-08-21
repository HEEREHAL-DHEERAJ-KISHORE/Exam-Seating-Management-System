# Exam Seating Management System

A comprehensive full-stack web application for managing exam seating arrangements in educational institutions. Built with Java Servlets, JSP, MySQL, and modern frontend technologies.

## 🚀 Features

### Core Functionality
- **User Authentication**: Secure login/registration for Students and Teachers/Admins
- **Role-based Access Control**: Separate dashboards and permissions for different user types
- **Student Management**: CRUD operations for student records
- **Exam Management**: Create, edit, and manage exams
- **Seating Arrangement**: Automated generation with spacing and distribution algorithms
- **Real-time Updates**: Dynamic content updates using AJAX/Fetch API

### Student Features
- View upcoming exams and schedules
- Check assigned seating arrangements
- Update personal profile information
- Change password securely
- Real-time seating updates

### Teacher/Admin Features
- Comprehensive student management
- Exam creation and scheduling
- Automated seating plan generation
- Seating arrangement validation
- Export seating plans (PDF/Excel)
- Manage exam halls and capacities

### Technical Features
- **Responsive Design**: Modern, mobile-friendly UI
- **Session Management**: Secure user sessions with timeout
- **Form Validation**: Client and server-side validation
- **Error Handling**: Custom error pages and user-friendly messages
- **Search & Filter**: Advanced search and filtering capabilities
- **Print Support**: Print-friendly seating arrangements

## 🛠️ Tech Stack

### Backend
- **Java 11+**: Core application logic
- **Servlets & JSP**: Web framework
- **JDBC**: Database connectivity
- **MySQL**: Database management
- **Apache Tomcat**: Application server
- **Maven**: Build and dependency management

### Frontend
- **HTML5**: Semantic markup
- **CSS3**: Modern styling with responsive design
- **JavaScript (ES6+)**: Dynamic functionality
- **AJAX/Fetch API**: Asynchronous data loading
- **Font Awesome**: Icon library

### Libraries & Tools
- **Gson**: JSON processing
- **Apache Commons Lang**: Utility functions
- **SLF4J**: Logging framework
- **JUnit**: Testing framework

## 📁 Project Structure

```
Exam Seating Management System/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/examseating/
│   │   │       ├── model/          # Data models
│   │   │       ├── dao/            # Data Access Objects
│   │   │       ├── servlet/        # HTTP request handlers
│   │   │       └── util/           # Utility classes
│   │   ├── resources/
│   │   │   ├── db.properties      # Database configuration
│   │   │   └── schema.sql         # Database schema
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   └── web.xml        # Web application configuration
│   │       ├── html/              # HTML pages
│   │       ├── css/               # Stylesheets
│   │       ├── js/                # JavaScript files
│   │       └── index.html         # Landing page
│   └── test/                      # Test files
├── database/                       # Database scripts
├── pom.xml                        # Maven configuration
└── README.md                      # This file
```

## 🗄️ Database Schema

### Tables
- **students**: Student information and credentials
- **teachers**: Teacher information and credentials
- **exams**: Exam details and scheduling
- **exam_halls**: Hall information and capacities
- **exam_hall_assignments**: Exam-hall relationships
- **seating_arrangements**: Individual student seating assignments

### Key Relationships
- Students are assigned to exams
- Exams are held in exam halls
- Seating arrangements link students, exams, and specific seats

## 🚀 Quick Start

### Prerequisites
- Java 11 or higher
- MySQL 8.0 or higher
- Apache Tomcat 9.0 or higher
- Maven 3.6 or higher

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd exam-seating-management-system
   ```

2. **Database Setup**
   ```bash
   # Create MySQL database
   mysql -u root -p
   CREATE DATABASE exam_seating_db;
   USE exam_seating_db;
   
   # Run schema script
   source database/schema.sql;
   ```

3. **Configure Database**
   ```bash
   # Edit src/main/resources/db.properties
   db.username=your_username
   db.password=your_password
   db.url=jdbc:mysql://localhost:3306/exam_seating_db
   ```

4. **Build and Deploy**
   ```bash
   # Build with Maven
   mvn clean package
   
   # Deploy to Tomcat
   cp target/exam-seating-management-1.0.0.war $TOMCAT_HOME/webapps/
   ```

5. **Start Tomcat**
   ```bash
   $TOMCAT_HOME/bin/startup.sh
   ```

6. **Access Application**
   ```
   http://localhost:8080/exam-seating-management-1.0.0/
   ```

## 👥 User Roles & Access

### Student
- **Login**: `/student-login.html`
- **Dashboard**: `/student-dashboard.html`
- **Permissions**: View exams, check seating, update profile

### Teacher/Admin
- **Login**: `/teacher-login.html`
- **Dashboard**: `/teacher-dashboard.html`
- **Management Pages**: 
  - `/manage-students.html`
  - `/manage-exams.html`
  - `/view-seating.html`

## 🔐 Security Features

- **Password Hashing**: SHA-256 with salt
- **Session Management**: Configurable timeout (30 minutes)
- **Role-based Access**: URL-level security constraints
- **Input Validation**: Server-side validation for all inputs
- **SQL Injection Prevention**: Prepared statements

## 📱 Responsive Design

The application features a modern, responsive design that works seamlessly across:
- Desktop computers
- Tablets
- Mobile phones
- Different screen resolutions

## 🔄 API Endpoints

### Authentication
- `POST /auth/login` - User login
- `POST /auth/register` - User registration
- `POST /auth/logout` - User logout

### Student Operations
- `GET /student/exams` - Get student's exams
- `GET /student/seating` - Get seating arrangements
- `GET /student/stats` - Get student statistics
- `PUT /student/profile` - Update profile
- `PUT /student/password` - Change password

### Teacher Operations
- `GET /teacher/students` - Get students list
- `POST /teacher/students` - Add new student
- `PUT /teacher/students/{id}` - Update student
- `DELETE /teacher/students/{id}` - Delete student
- `GET /teacher/exams` - Get exams list
- `POST /teacher/exams` - Create new exam
- `GET /teacher/seating/{examId}` - Get seating for exam
- `POST /teacher/seating/{examId}/generate` - Generate seating

## 🎯 Seating Algorithm

The seating arrangement algorithm ensures:
- **Random Distribution**: Students are randomly assigned
- **No Duplicates**: Each student gets a unique seat
- **Proper Spacing**: Alternate seating for social distancing
- **Balanced Distribution**: Even distribution across exam halls
- **Validation**: Checks for conflicts and adjacency

## 🧪 Testing

Run tests using Maven:
```bash
mvn test
```

## 📦 Deployment

### Production Deployment
1. Configure production database
2. Set appropriate JVM options
3. Configure Tomcat for production use
4. Set up SSL/TLS certificates
5. Configure logging and monitoring

### Docker Deployment (Optional)
```dockerfile
FROM tomcat:9-jdk11
COPY target/exam-seating-management-1.0.0.war /usr/local/tomcat/webapps/
EXPOSE 8080
CMD ["catalina.sh", "run"]
```

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Check MySQL service status
   - Verify database credentials in `db.properties`
   - Ensure database exists

2. **404 Errors**
   - Verify Tomcat deployment
   - Check `web.xml` configuration
   - Ensure correct context path

3. **Session Timeout**
   - Check session configuration in `web.xml`
   - Verify browser cookie settings

4. **Seating Generation Fails**
   - Ensure exam halls are configured
   - Check student and exam data integrity
   - Verify algorithm parameters

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👨‍💻 Development Team

- **Backend Development**: Java Servlets, JSP, JDBC
- **Frontend Development**: HTML5, CSS3, JavaScript
- **Database Design**: MySQL schema and optimization
- **UI/UX Design**: Responsive and modern interface

## 📞 Support

For support and questions:
- Create an issue in the repository
- Check the troubleshooting section
- Review the API documentation

## 🔮 Future Enhancements

- **Real-time Notifications**: WebSocket integration
- **Advanced Analytics**: Dashboard metrics and reports
- **Mobile App**: Native mobile application
- **Integration APIs**: LMS and student information systems
- **Advanced Seating**: AI-powered optimal seating algorithms
- **Multi-language Support**: Internationalization
- **Backup & Recovery**: Automated backup systems

---

**Note**: This is a production-ready application with comprehensive error handling, security features, and responsive design. Follow the installation guide carefully for successful deployment.

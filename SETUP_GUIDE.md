# 🚀 Exam Seating Management System - Setup Guide

This guide will walk you through setting up and running the Exam Seating Management System on your local machine.

## 📋 Prerequisites

Before starting, ensure you have the following installed:

- **Java 11 or higher**
- **Maven 3.6 or higher**
- **MySQL 8.0 or higher**
- **Git** (for cloning the repository)

## 🛠️ Installation Methods

### Method 1: Automated Setup (Recommended)

#### For macOS/Linux:
```bash
# Make the setup script executable
chmod +x setup.sh

# Run the automated setup
./setup.sh
```

#### For Windows:
```cmd
# Run as Administrator
setup.bat
```

### Method 2: Manual Setup

Follow the step-by-step instructions below.

## 📥 Step 1: Download Dependencies

### Install Java 11+

#### macOS (using Homebrew):
```bash
brew install openjdk@11
echo 'export PATH="/opt/homebrew/opt/openjdk@11/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
```

#### Ubuntu/Debian:
```bash
sudo apt update
sudo apt install openjdk-11-jdk
```

#### Windows:
Download from [Adoptium](https://adoptium.net/) and install manually.

### Install Maven

#### macOS:
```bash
brew install maven
```

#### Ubuntu/Debian:
```bash
sudo apt install maven
```

#### Windows:
Download from [Maven](https://maven.apache.org/) and install manually.

### Install MySQL

#### macOS:
```bash
brew install mysql
brew services start mysql
mysql_secure_installation
```

#### Ubuntu/Debian:
```bash
sudo apt install mysql-server
sudo systemctl start mysql
sudo systemctl enable mysql
sudo mysql_secure_installation
```

#### Windows:
Download from [MySQL](https://dev.mysql.com/downloads/) and install manually.

## 🗄️ Step 2: Database Setup

### Option A: Using Python Script (Recommended)

1. **Install Python dependencies:**
   ```bash
   pip install -r python_requirements.txt
   ```

2. **Run the database setup script:**
   ```bash
   python3 setup_database.py
   ```

### Option B: Manual Database Setup

1. **Start MySQL and connect:**
   ```bash
   mysql -u root -p
   ```

2. **Create database:**
   ```sql
   CREATE DATABASE exam_seating_db;
   USE exam_seating_db;
   ```

3. **Run schema script:**
   ```bash
   mysql -u root -p exam_seating_db < database/schema.sql
   ```

4. **Verify tables:**
   ```sql
   SHOW TABLES;
   ```

## ⚙️ Step 3: Configure Database Connection

Edit `src/main/resources/db.properties`:

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/exam_seating_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=your_mysql_password
db.initialSize=5
db.maxActive=20
db.maxIdle=10
db.minIdle=5
db.maxWait=60000
```

## 🔨 Step 4: Build the Application

```bash
# Clean and build
mvn clean package
```

This will create a WAR file in the `target/` directory.

## 🚀 Step 5: Run the Application

### Option A: Using Maven Tomcat Plugin (Recommended for Development)

```bash
mvn tomcat7:run
```

Access the application at: `http://localhost:8080/`

### Option B: Deploy to Apache Tomcat

1. **Copy WAR file to Tomcat:**
   ```bash
   cp target/exam-seating-management-1.0.0.war $TOMCAT_HOME/webapps/
   ```

2. **Start Tomcat:**
   ```bash
   $TOMCAT_HOME/bin/startup.sh
   ```

3. **Access the application:**
   ```
   http://localhost:8080/exam-seating-management-1.0.0/
   ```

## 🧪 Step 6: Verify Installation

1. **Check application logs** for any errors
2. **Test login** with sample credentials:
   - **Student**: `student@example.com` / `password123`
   - **Teacher**: `teacher@example.com` / `password123`
3. **Verify all pages load** without errors
4. **Test basic functionality** like adding students, creating exams

## 🔧 Troubleshooting

### Common Issues

#### 1. Database Connection Failed
```bash
# Check MySQL status
mysql -u root -p -e "SELECT 1;"

# Verify database exists
mysql -u root -p -e "SHOW DATABASES;"

# Check MySQL service
sudo systemctl status mysql  # Linux
brew services list | grep mysql  # macOS
```

#### 2. Port Already in Use
```bash
# Check what's using port 8080
lsof -i :8080

# Kill the process or change Tomcat port
```

#### 3. Maven Build Fails
```bash
# Clean and rebuild
mvn clean install

# Check Java version compatibility
java -version
mvn -version
```

#### 4. Permission Denied
```bash
# Make scripts executable (Linux/macOS)
chmod +x setup.sh

# Run as Administrator (Windows)
# Right-click Command Prompt → Run as Administrator
```

### Error Messages and Solutions

| Error | Solution |
|-------|----------|
| `ClassNotFoundException` | Check Java version (need 11+) |
| `Connection refused` | Start MySQL service |
| `Access denied` | Check database credentials |
| `Port already in use` | Change port or kill existing process |
| `File not found` | Ensure you're in the project root directory |

## 📱 Accessing the Application

### Default URLs

- **Home Page**: `http://localhost:8080/`
- **Student Login**: `http://localhost:8080/student-login.html`
- **Teacher Login**: `http://localhost:8080/teacher-login.html`
- **Student Dashboard**: `http://localhost:8080/student-dashboard.html`
- **Teacher Dashboard**: `http://localhost:8080/teacher-dashboard.html`

### Sample Credentials

#### Students
- Email: `student@example.com`
- Password: `password123`

#### Teachers
- Email: `teacher@example.com`
- Password: `password123`

## 🔄 Development Workflow

1. **Make changes** to source code
2. **Rebuild** with `mvn clean package`
3. **Restart** the application
4. **Test** your changes

## 📊 Monitoring and Logs

### Application Logs
- **Maven Tomcat**: Check console output
- **Tomcat**: `$TOMCAT_HOME/logs/catalina.out`

### Database Logs
- **MySQL**: `/var/log/mysql/error.log` (Linux) or check MySQL Workbench

## 🚀 Production Deployment

For production deployment:

1. **Configure production database**
2. **Set appropriate JVM options**
3. **Configure Tomcat for production**
4. **Set up SSL/TLS certificates**
5. **Configure logging and monitoring**
6. **Set up backup and recovery**

## 📚 Additional Resources

- **README.md**: Project overview and features
- **API Documentation**: Check the servlet classes for endpoints
- **Database Schema**: See `database/schema.sql` for table structures

## 🆘 Getting Help

If you encounter issues:

1. **Check this setup guide** for common solutions
2. **Review the logs** for error messages
3. **Verify prerequisites** are correctly installed
4. **Check file permissions** and paths
5. **Ensure database is running** and accessible

## 🎉 Success!

Once everything is working, you should see:

- ✅ Application accessible at `http://localhost:8080/`
- ✅ Database connected and tables created
- ✅ Login working with sample credentials
- ✅ All pages loading without errors
- ✅ Basic functionality working (add students, create exams, etc.)

Congratulations! Your Exam Seating Management System is now running successfully! 🎊

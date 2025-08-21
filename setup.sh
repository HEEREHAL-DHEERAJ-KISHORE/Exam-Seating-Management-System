#!/bin/bash

# Exam Seating Management System - Setup Script
# This script automates the setup process

set -e  # Exit on any error

echo "🚀 Starting Exam Seating Management System Setup..."
echo "=================================================="

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check if command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to check Java version
check_java() {
    if command_exists java; then
        JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
        if [ "$JAVA_VERSION" -ge 11 ]; then
            print_success "Java $JAVA_VERSION found"
            return 0
        else
            print_error "Java 11+ required, found version $JAVA_VERSION"
            return 1
        fi
    else
        print_error "Java not found"
        return 1
    fi
}

# Function to check Maven
check_maven() {
    if command_exists mvn; then
        MAVEN_VERSION=$(mvn -version | head -n 1 | cut -d' ' -f3)
        print_success "Maven $MAVEN_VERSION found"
        return 0
    else
        print_error "Maven not found"
        return 1
    fi
}

# Function to check MySQL
check_mysql() {
    if command_exists mysql; then
        print_success "MySQL found"
        return 0
    else
        print_error "MySQL not found"
        return 1
    fi
}

# Function to install Java (macOS)
install_java_macos() {
    print_status "Installing Java using Homebrew..."
    if command_exists brew; then
        brew install openjdk@11
        echo 'export PATH="/opt/homebrew/opt/openjdk@11/bin:$PATH"' >> ~/.zshrc
        source ~/.zshrc
        print_success "Java installed successfully"
    else
        print_error "Homebrew not found. Please install Homebrew first: https://brew.sh/"
        return 1
    fi
}

# Function to install Maven (macOS)
install_maven_macos() {
    print_status "Installing Maven using Homebrew..."
    if command_exists brew; then
        brew install maven
        print_success "Maven installed successfully"
    else
        print_error "Homebrew not found"
        return 1
    fi
}

# Function to install MySQL (macOS)
install_mysql_macos() {
    print_status "Installing MySQL using Homebrew..."
    if command_exists brew; then
        brew install mysql
        brew services start mysql
        print_success "MySQL installed and started"
        
        # Set root password
        print_status "Setting MySQL root password..."
        mysql_secure_installation
    else
        print_error "Homebrew not found"
        return 1
    fi
}

# Function to install Java (Ubuntu/Debian)
install_java_ubuntu() {
    print_status "Installing Java..."
    sudo apt update
    sudo apt install -y openjdk-11-jdk
    print_success "Java installed successfully"
}

# Function to install Maven (Ubuntu/Debian)
install_maven_ubuntu() {
    print_status "Installing Maven..."
    sudo apt install -y maven
    print_success "Maven installed successfully"
}

# Function to install MySQL (Ubuntu/Debian)
install_mysql_ubuntu() {
    print_status "Installing MySQL..."
    sudo apt install -y mysql-server
    sudo systemctl start mysql
    sudo systemctl enable mysql
    print_success "MySQL installed and started"
    
    # Secure installation
    print_status "Securing MySQL installation..."
    sudo mysql_secure_installation
}

# Function to detect OS and install dependencies
install_dependencies() {
    print_status "Detecting operating system..."
    
    if [[ "$OSTYPE" == "darwin"* ]]; then
        print_status "macOS detected"
        install_java_macos
        install_maven_macos
        install_mysql_macos
    elif [[ "$OSTYPE" == "linux-gnu"* ]]; then
        if command_exists apt; then
            print_status "Ubuntu/Debian detected"
            install_java_ubuntu
            install_maven_ubuntu
            install_mysql_ubuntu
        elif command_exists yum; then
            print_status "CentOS/RHEL detected"
            print_warning "Please install Java, Maven, and MySQL manually for CentOS/RHEL"
            return 1
        else
            print_error "Unsupported Linux distribution"
            return 1
        fi
    else
        print_error "Unsupported operating system: $OSTYPE"
        return 1
    fi
}

# Function to setup database
setup_database() {
    print_status "Setting up database..."
    
    # Create database
    mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS exam_seating_db;" 2>/dev/null || {
        print_error "Failed to create database. Please check MySQL connection."
        return 1
    }
    
    # Run schema script
    if [ -f "database/schema.sql" ]; then
        print_status "Running database schema..."
        mysql -u root -p exam_seating_db < database/schema.sql
        print_success "Database schema created successfully"
    else
        print_error "Schema file not found: database/schema.sql"
        return 1
    fi
}

# Function to build application
build_application() {
    print_status "Building application with Maven..."
    
    if [ -f "pom.xml" ]; then
        mvn clean package
        print_success "Application built successfully"
    else
        print_error "pom.xml not found"
        return 1
    fi
}

# Function to start application
start_application() {
    print_status "Starting application..."
    
    # Check if WAR file exists
    if [ -f "target/exam-seating-management-1.0.0.war" ]; then
        print_success "WAR file found"
        print_status "You can now deploy this WAR file to Tomcat or use Maven to run it"
        
        # Option to run with Maven Tomcat plugin
        read -p "Do you want to run the application now using Maven Tomcat plugin? (y/n): " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            print_status "Starting application with Maven Tomcat plugin..."
            mvn tomcat7:run
        else
            print_status "To run the application manually:"
            echo "1. Deploy WAR file to Tomcat:"
            echo "   cp target/exam-seating-management-1.0.0.war \$TOMCAT_HOME/webapps/"
            echo "2. Start Tomcat:"
            echo "   \$TOMCAT_HOME/bin/startup.sh"
            echo "3. Access at: http://localhost:8080/exam-seating-management-1.0.0/"
        fi
    else
        print_error "WAR file not found. Build failed."
        return 1
    fi
}

# Main setup function
main() {
    print_status "Checking system requirements..."
    
    # Check Java
    if ! check_java; then
        print_warning "Java 11+ not found. Installing..."
        install_dependencies
    fi
    
    # Check Maven
    if ! check_maven; then
        print_warning "Maven not found. Installing..."
        install_dependencies
    fi
    
    # Check MySQL
    if ! check_mysql; then
        print_warning "MySQL not found. Installing..."
        install_dependencies
    fi
    
    # Final checks
    print_status "Final system checks..."
    check_java
    check_maven
    check_mysql
    
    print_status "Setting up database..."
    setup_database
    
    print_status "Building application..."
    build_application
    
    print_status "Starting application..."
    start_application
    
    print_success "Setup completed successfully!"
    echo
    echo "🎉 Exam Seating Management System is ready!"
    echo "📖 Check README.md for detailed usage instructions"
    echo "🌐 Access the application at: http://localhost:8080/exam-seating-management-1.0.0/"
}

# Run main function
main "$@"

#!/usr/bin/env python3
"""
Exam Seating Management System - Database Setup Script
This script helps set up and configure the MySQL database
"""

import mysql.connector
import sys
import os
from pathlib import Path

def print_status(message):
    """Print status message with color"""
    print(f"\033[94m[INFO]\033[0m {message}")

def print_success(message):
    """Print success message with color"""
    print(f"\033[92m[SUCCESS]\033[0m {message}")

def print_error(message):
    """Print error message with color"""
    print(f"\033[91m[ERROR]\033[0m {message}")

def print_warning(message):
    """Print warning message with color"""
    print(f"\033[93m[WARNING]\033[0m {message}")

def get_mysql_connection(host='localhost', user='root', password=None):
    """Create MySQL connection"""
    try:
        if password is None:
            password = input("Enter MySQL root password: ")
        
        connection = mysql.connector.connect(
            host=host,
            user=user,
            password=password,
            autocommit=True
        )
        return connection
    except mysql.connector.Error as err:
        print_error(f"Failed to connect to MySQL: {err}")
        return None

def create_database(connection, database_name):
    """Create database if it doesn't exist"""
    try:
        cursor = connection.cursor()
        cursor.execute(f"CREATE DATABASE IF NOT EXISTS {database_name}")
        print_success(f"Database '{database_name}' created/verified successfully")
        return True
    except mysql.connector.Error as err:
        print_error(f"Failed to create database: {err}")
        return False

def run_schema_script(connection, database_name, schema_file):
    """Run the database schema script"""
    try:
        if not os.path.exists(schema_file):
            print_error(f"Schema file not found: {schema_file}")
            return False
        
        cursor = connection.cursor()
        
        # Read and execute schema file
        with open(schema_file, 'r') as file:
            schema_content = file.read()
        
        # Split by semicolon and execute each statement
        statements = schema_content.split(';')
        
        for statement in statements:
            statement = statement.strip()
            if statement and not statement.startswith('--'):
                try:
                    cursor.execute(statement)
                except mysql.connector.Error as err:
                    if "already exists" not in str(err).lower():
                        print_warning(f"Statement execution warning: {err}")
        
        print_success("Database schema executed successfully")
        return True
        
    except Exception as err:
        print_error(f"Failed to run schema script: {err}")
        return False

def verify_database_setup(connection, database_name):
    """Verify that all tables were created successfully"""
    try:
        cursor = connection.cursor()
        cursor.execute(f"USE {database_name}")
        cursor.execute("SHOW TABLES")
        tables = cursor.fetchall()
        
        expected_tables = [
            'students', 'teachers', 'exams', 'exam_halls', 
            'exam_hall_assignments', 'seating_arrangements'
        ]
        
        actual_tables = [table[0] for table in tables]
        
        print_status("Verifying database setup...")
        print(f"Expected tables: {expected_tables}")
        print(f"Actual tables: {actual_tables}")
        
        missing_tables = set(expected_tables) - set(actual_tables)
        if missing_tables:
            print_warning(f"Missing tables: {missing_tables}")
            return False
        else:
            print_success("All expected tables found")
            return True
            
    except mysql.connector.Error as err:
        print_error(f"Failed to verify database: {err}")
        return False

def test_connection(database_name):
    """Test database connection and basic operations"""
    try:
        connection = get_mysql_connection()
        if not connection:
            return False
        
        # Test basic operations
        cursor = connection.cursor()
        cursor.execute(f"USE {database_name}")
        cursor.execute("SELECT COUNT(*) FROM students")
        student_count = cursor.fetchone()[0]
        
        cursor.execute("SELECT COUNT(*) FROM teachers")
        teacher_count = cursor.fetchone()[0]
        
        cursor.execute("SELECT COUNT(*) FROM exams")
        exam_count = cursor.fetchone()[0]
        
        print_success("Database connection test successful")
        print(f"Students: {student_count}")
        print(f"Teachers: {teacher_count}")
        print(f"Exams: {exam_count}")
        
        connection.close()
        return True
        
    except Exception as err:
        print_error(f"Connection test failed: {err}")
        return False

def main():
    """Main setup function"""
    print("🚀 Exam Seating Management System - Database Setup")
    print("=" * 55)
    
    # Configuration
    database_name = "exam_seating_db"
    schema_file = "database/schema.sql"
    
    # Check if schema file exists
    if not os.path.exists(schema_file):
        print_error(f"Schema file not found: {schema_file}")
        print("Please ensure you're running this script from the project root directory")
        sys.exit(1)
    
    # Get MySQL connection
    print_status("Connecting to MySQL...")
    connection = get_mysql_connection()
    if not connection:
        sys.exit(1)
    
    # Create database
    print_status("Creating database...")
    if not create_database(connection, database_name):
        connection.close()
        sys.exit(1)
    
    # Run schema script
    print_status("Running database schema...")
    if not run_schema_script(connection, database_name, schema_file):
        connection.close()
        sys.exit(1)
    
    # Verify setup
    print_status("Verifying database setup...")
    if not verify_database_setup(connection, database_name):
        connection.close()
        sys.exit(1)
    
    # Test connection
    print_status("Testing database connection...")
    connection.close()
    if not test_connection(database_name):
        sys.exit(1)
    
    print_success("Database setup completed successfully!")
    print("\n🎉 Your database is ready!")
    print(f"📊 Database: {database_name}")
    print("🔗 Connection: localhost:3306")
    print("👤 User: root")
    print("\nNext steps:")
    print("1. Update src/main/resources/db.properties with your database credentials")
    print("2. Build the application: mvn clean package")
    print("3. Run the application: mvn tomcat7:run")

if __name__ == "__main__":
    main()

// Authentication JavaScript file
// Handles login, registration, and authentication-related functionality

// Authentication handler
const AuthHandler = {
    // Initialize authentication functionality
    init: function() {
        this.setupLoginForms();
        this.setupRegistrationForms();
        this.setupLogoutHandlers();
        this.checkAuthStatus();
    },

    // Setup login forms
    setupLoginForms: function() {
        const studentLoginForm = document.getElementById('studentLoginForm');
        const teacherLoginForm = document.getElementById('teacherLoginForm');

        if (studentLoginForm) {
            FormHandler.handleSubmit(studentLoginForm, this.handleStudentLogin.bind(this), this.validateLoginForm);
        }

        if (teacherLoginForm) {
            FormHandler.handleSubmit(teacherLoginForm, this.handleTeacherLogin.bind(this), this.validateLoginForm);
        }
    },

    // Setup registration forms
    setupRegistrationForms: function() {
        const studentRegForm = document.getElementById('studentRegForm');
        const teacherRegForm = document.getElementById('teacherRegForm');

        if (studentRegForm) {
            FormHandler.handleSubmit(studentRegForm, this.handleStudentRegistration.bind(this), this.validateRegistrationForm);
        }

        if (teacherRegForm) {
            FormHandler.handleSubmit(teacherRegForm, this.handleTeacherRegistration.bind(this), this.validateRegistrationForm);
        }
    },

    // Setup logout handlers
    setupLogoutHandlers: function() {
        const logoutButtons = document.querySelectorAll('.logout-btn, .btn-logout');
        logoutButtons.forEach(btn => {
            btn.addEventListener('click', (e) => {
                e.preventDefault();
                this.handleLogout();
            });
        });
    },

    // Check authentication status
    checkAuthStatus: function() {
        if (SessionManager.isLoggedIn()) {
            const user = SessionManager.getCurrentUser();
            const role = SessionManager.getUserRole();
            
            // Redirect to appropriate dashboard if already logged in
            if (window.location.pathname.includes('login') || window.location.pathname.includes('register')) {
                if (role === 'student') {
                    window.location.href = '/student-dashboard.html';
                } else if (role === 'teacher') {
                    window.location.href = '/teacher-dashboard.html';
                }
            }
            
            // Update UI to show user info
            this.updateUserInfo(user);
        } else {
            // Redirect to login if trying to access protected pages
            const protectedPages = ['/student-dashboard.html', '/teacher-dashboard.html', '/manage-'];
            const currentPath = window.location.pathname;
            
            if (protectedPages.some(page => currentPath.includes(page))) {
                window.location.href = '/index.html';
            }
        }
    },

    // Update user information in UI
    updateUserInfo: function(user) {
        const userInfoElements = document.querySelectorAll('.user-info, .user-name');
        userInfoElements.forEach(element => {
            if (element.classList.contains('user-name')) {
                element.textContent = user.name;
            } else {
                element.innerHTML = `
                    <span class="user-name">${user.name}</span>
                    <span class="user-role">${user.role}</span>
                `;
            }
        });
    },

    // Validate login form
    validateLoginForm: function(form) {
        const errors = [];
        const email = form.querySelector('[name="email"]');
        const password = form.querySelector('[name="password"]');

        // Validate email
        if (!email.value || !Utils.validateEmail(email.value)) {
            errors.push('Please enter a valid email address');
            email.classList.add('error');
        } else {
            email.classList.remove('error');
        }

        // Validate password
        if (!password.value || password.value.length < 6) {
            errors.push('Password must be at least 6 characters long');
            password.classList.add('error');
        } else {
            password.classList.remove('error');
        }

        return errors;
    },

    // Validate registration form
    validateRegistrationForm: function(form) {
        const errors = [];
        const fields = form.querySelectorAll('[name]');
        
        // Check required fields
        const requiredFields = ['name', 'email', 'password', 'confirmPassword'];
        requiredFields.forEach(fieldName => {
            const field = form.querySelector(`[name="${fieldName}"]`);
            if (field && (!field.value || field.value.trim() === '')) {
                errors.push(`${field.placeholder || fieldName} is required`);
                field.classList.add('error');
            } else if (field) {
                field.classList.remove('error');
            }
        });

        // Validate email
        const email = form.querySelector('[name="email"]');
        if (email && email.value && !Utils.validateEmail(email.value)) {
            errors.push('Please enter a valid email address');
            email.classList.add('error');
        }

        // Validate password length
        const password = form.querySelector('[name="password"]');
        if (password && password.value && password.value.length < 6) {
            errors.push('Password must be at least 6 characters long');
            password.classList.add('error');
        }

        // Validate password confirmation
        const confirmPassword = form.querySelector('[name="confirmPassword"]');
        if (password && confirmPassword && password.value !== confirmPassword.value) {
            errors.push('Passwords do not match');
            confirmPassword.classList.add('error');
        }

        // Validate roll number for students
        const rollNo = form.querySelector('[name="rollNo"]');
        if (rollNo && rollNo.value && rollNo.value.length < 3) {
            errors.push('Roll number must be at least 3 characters long');
            rollNo.classList.add('error');
        }

        return errors;
    },

    // Handle student login
    handleStudentLogin: async function(form) {
        try {
            const formData = FormHandler.getFormData(form);
            const response = await API.post('/auth/login', {
                email: formData.email,
                password: formData.password,
                role: 'student'
            });

            if (response.success) {
                // Store user session
                SessionManager.setUserSession({
                    id: response.user.id,
                    name: response.user.name,
                    email: response.user.email,
                    role: 'student',
                    rollNo: response.user.rollNo,
                    department: response.user.department,
                    year: response.user.year,
                    semester: response.user.semester
                });

                Utils.showNotification('Login successful! Redirecting...', 'success');
                
                // Redirect to student dashboard
                setTimeout(() => {
                    window.location.href = '/student-dashboard.html';
                }, 1000);
            } else {
                Utils.showNotification(response.message || 'Login failed', 'error');
            }
        } catch (error) {
            console.error('Login error:', error);
            Utils.showNotification('Login failed. Please try again.', 'error');
        }
    },

    // Handle teacher login
    handleTeacherLogin: async function(form) {
        try {
            const formData = FormHandler.getFormData(form);
            const response = await API.post('/auth/login', {
                email: formData.email,
                password: formData.password,
                role: 'teacher'
            });

            if (response.success) {
                // Store user session
                SessionManager.setUserSession({
                    id: response.user.id,
                    name: response.user.name,
                    email: response.user.email,
                    role: 'teacher',
                    department: response.user.department
                });

                Utils.showNotification('Login successful! Redirecting...', 'success');
                
                // Redirect to teacher dashboard
                setTimeout(() => {
                    window.location.href = '/teacher-dashboard.html';
                }, 1000);
            } else {
                Utils.showNotification(response.message || 'Login failed', 'error');
            }
        } catch (error) {
            console.error('Login error:', error);
            Utils.showNotification('Login failed. Please try again.', 'error');
        }
    },

    // Handle student registration
    handleStudentRegistration: async function(form) {
        try {
            const formData = FormHandler.getFormData(form);
            const response = await API.post('/auth/register', {
                name: formData.name,
                email: formData.email,
                password: formData.password,
                role: 'student',
                rollNo: formData.rollNo,
                department: formData.department,
                year: formData.year,
                semester: formData.semester
            });

            if (response.success) {
                Utils.showNotification('Registration successful! Please login.', 'success');
                
                // Reset form and show login modal
                FormHandler.resetForm(form);
                ModalHandler.hide('studentRegModal');
                
                // Show login form
                setTimeout(() => {
                    ModalHandler.show('studentLoginModal');
                }, 1000);
            } else {
                Utils.showNotification(response.message || 'Registration failed', 'error');
            }
        } catch (error) {
            console.error('Registration error:', error);
            Utils.showNotification('Registration failed. Please try again.', 'error');
        }
    },

    // Handle teacher registration
    handleTeacherRegistration: async function(form) {
        try {
            const formData = FormHandler.getFormData(form);
            const response = await API.post('/auth/register', {
                name: formData.name,
                email: formData.email,
                password: formData.password,
                role: 'teacher',
                department: formData.department
            });

            if (response.success) {
                Utils.showNotification('Registration successful! Please login.', 'success');
                
                // Reset form and show login modal
                FormHandler.resetForm(form);
                ModalHandler.hide('teacherRegModal');
                
                // Show login form
                setTimeout(() => {
                    ModalHandler.show('teacherLoginModal');
                }, 1000);
            } else {
                Utils.showNotification(response.message || 'Registration failed', 'error');
            }
        } catch (error) {
            console.error('Registration error:', error);
            Utils.showNotification('Registration failed. Please try again.', 'error');
        }
    },

    // Handle logout
    handleLogout: function() {
        Utils.confirmAction('Are you sure you want to logout?', () => {
            // Clear session
            SessionManager.clearUserSession();
            
            // Show logout message
            Utils.showNotification('Logged out successfully', 'success');
            
            // Redirect to home page
            setTimeout(() => {
                window.location.href = '/index.html';
            }, 1000);
        });
    },

    // Toggle password visibility
    togglePasswordVisibility: function(button) {
        const input = button.parentElement.querySelector('input');
        const icon = button.querySelector('i');
        
        if (input.type === 'password') {
            input.type = 'text';
            icon.className = 'fas fa-eye-slash';
        } else {
            input.type = 'password';
            icon.className = 'fas fa-eye';
        }
    },

    // Switch between login and registration
    switchToRegistration: function(loginModalId, regModalId) {
        ModalHandler.hide(loginModalId);
        setTimeout(() => {
            ModalHandler.show(regModalId);
        }, 300);
    },

    switchToLogin: function(regModalId, loginModalId) {
        ModalHandler.hide(regModalId);
        setTimeout(() => {
            ModalHandler.show(loginModalId);
        }, 300);
    }
};

// Initialize authentication when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    AuthHandler.init();
});

// Export for use in other modules
window.AuthHandler = AuthHandler;

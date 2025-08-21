// Teacher Dashboard JavaScript file
// Handles teacher-specific functionality

const TeacherDashboard = {
    // Initialize teacher dashboard
    init: function() {
        this.checkAuth();
        this.loadDashboardData();
        this.setupEventListeners();
        this.setupAutoRefresh();
    },

    // Check authentication
    checkAuth: function() {
        if (!SessionManager.isLoggedIn() || SessionManager.getUserRole() !== 'teacher') {
            window.location.href = '/index.html';
            return;
        }
        
        // Update user info in UI
        const user = SessionManager.getCurrentUser();
        this.updateUserInfo(user);
    },

    // Update user information in UI
    updateUserInfo: function(user) {
        const userNameElements = document.querySelectorAll('.user-name');
        const userDeptElements = document.querySelectorAll('.user-dept');

        userNameElements.forEach(el => el.textContent = user.name);
        userDeptElements.forEach(el => el.textContent = user.department);
    },

    // Load dashboard data
    loadDashboardData: function() {
        this.loadQuickStats();
        this.loadUpcomingExams();
        this.loadRecentStudents();
        this.loadRecentExams();
    },

    // Setup event listeners
    setupEventListeners: function() {
        // Quick action buttons
        const addStudentBtn = document.querySelector('.btn-add-student');
        const createExamBtn = document.querySelector('.btn-create-exam');
        const generateSeatingBtn = document.querySelector('.btn-generate-seating');
        const manageHallsBtn = document.querySelector('.btn-manage-halls');

        if (addStudentBtn) {
            addStudentBtn.addEventListener('click', () => {
                ModalHandler.show('addStudentModal');
            });
        }

        if (createExamBtn) {
            createExamBtn.addEventListener('click', () => {
                ModalHandler.show('createExamModal');
            });
        }

        if (generateSeatingBtn) {
            generateSeatingBtn.addEventListener('click', () => {
                this.showGenerateSeatingModal();
            });
        }

        if (manageHallsBtn) {
            manageHallsBtn.addEventListener('click', () => {
                this.showManageHallsModal();
            });
        }

        // Form submissions
        this.setupFormHandlers();

        // Modal close buttons
        const closeButtons = document.querySelectorAll('.modal-close, .btn-close');
        closeButtons.forEach(btn => {
            btn.addEventListener('click', () => {
                const modal = btn.closest('.modal');
                if (modal) {
                    ModalHandler.hide(modal.id);
                }
            });
        });

        // Refresh buttons
        const refreshButtons = document.querySelectorAll('.refresh-btn, .btn-refresh');
        refreshButtons.forEach(btn => {
            btn.addEventListener('click', () => {
                this.loadDashboardData();
            });
        });

        // Profile and password buttons
        const editProfileBtn = document.querySelector('.btn-edit-profile');
        const changePasswordBtn = document.querySelector('.btn-change-password');

        if (editProfileBtn) {
            editProfileBtn.addEventListener('click', () => {
                this.loadProfileData();
                ModalHandler.show('profileEditModal');
            });
        }

        if (changePasswordBtn) {
            changePasswordBtn.addEventListener('click', () => {
                ModalHandler.show('passwordChangeModal');
            });
        }
    },

    // Setup form handlers
    setupFormHandlers: function() {
        // Add student form
        const addStudentForm = document.getElementById('addStudentForm');
        if (addStudentForm) {
            FormHandler.handleSubmit(addStudentForm, this.handleAddStudent.bind(this), this.validateStudentForm);
        }

        // Create exam form
        const createExamForm = document.getElementById('createExamForm');
        if (createExamForm) {
            FormHandler.handleSubmit(createExamForm, this.handleCreateExam.bind(this), this.validateExamForm);
        }

        // Profile edit form
        const profileForm = document.getElementById('profileEditForm');
        if (profileForm) {
            FormHandler.handleSubmit(profileForm, this.handleProfileUpdate.bind(this), this.validateProfileForm);
        }

        // Password change form
        const passwordForm = document.getElementById('passwordChangeForm');
        if (passwordForm) {
            FormHandler.handleSubmit(passwordForm, this.handlePasswordChange.bind(this), this.validatePasswordForm);
        }
    },

    // Setup auto refresh
    setupAutoRefresh: function() {
        // Refresh dashboard data every 5 minutes
        setInterval(() => {
            this.loadDashboardData();
        }, 5 * 60 * 1000);
    },

    // Load quick stats
    loadQuickStats: async function() {
        try {
            const response = await API.get('/teacher/stats');
            
            if (response.success && response.stats) {
                this.updateQuickStats(response.stats);
            }
        } catch (error) {
            console.error('Error loading quick stats:', error);
        }
    },

    // Update quick stats
    updateQuickStats: function(stats) {
        const totalStudentsElement = document.getElementById('totalStudents');
        const totalExamsElement = document.getElementById('totalExams');
        const upcomingExamsElement = document.getElementById('upcomingExamsCount');
        const totalHallsElement = document.getElementById('totalHalls');

        if (totalStudentsElement) totalStudentsElement.textContent = stats.totalStudents || 0;
        if (totalExamsElement) totalExamsElement.textContent = stats.totalExams || 0;
        if (upcomingExamsElement) upcomingExamsElement.textContent = stats.upcomingExams || 0;
        if (totalHallsElement) totalHallsElement.textContent = stats.totalHalls || 0;
    },

    // Load upcoming exams
    loadUpcomingExams: async function() {
        try {
            const container = document.getElementById('upcomingExams');
            if (!container) return;

            const response = await API.get('/teacher/exams/upcoming');
            
            if (response.success && response.exams) {
                this.renderUpcomingExams(container, response.exams);
            } else {
                container.innerHTML = '<p class="no-data">No upcoming exams found.</p>';
            }
        } catch (error) {
            console.error('Error loading upcoming exams:', error);
            const container = document.getElementById('upcomingExams');
            if (container) {
                container.innerHTML = '<p class="error-message">Failed to load upcoming exams.</p>';
            }
        }
    },

    // Render upcoming exams
    renderUpcomingExams: function(container, exams) {
        if (!exams || exams.length === 0) {
            container.innerHTML = '<p class="no-data">No upcoming exams found.</p>';
            return;
        }

        const examCards = exams.map(exam => `
            <div class="exam-card">
                <div class="exam-header">
                    <h3>${exam.subject}</h3>
                    <span class="exam-date">${Utils.formatDate(exam.examDate)}</span>
                </div>
                <div class="exam-details">
                    <p><strong>Time:</strong> ${Utils.formatTime(exam.startTime)} - ${Utils.formatTime(exam.endTime)}</p>
                    <p><strong>Duration:</strong> ${exam.duration} minutes</p>
                    <p><strong>Total Marks:</strong> ${exam.totalMarks}</p>
                    <p><strong>Status:</strong> ${exam.seatingGenerated ? 'Seating Generated' : 'Pending Seating'}</p>
                </div>
                <div class="exam-actions">
                    <button class="btn btn-sm btn-primary" onclick="TeacherDashboard.viewExamDetails(${exam.id})">
                        View Details
                    </button>
                    ${!exam.seatingGenerated ? 
                        `<button class="btn btn-sm btn-success" onclick="TeacherDashboard.generateSeatingForExam(${exam.id})">
                            Generate Seating
                        </button>` : 
                        `<button class="btn btn-sm btn-info" onclick="TeacherDashboard.viewSeatingPlan(${exam.id})">
                            View Seating
                        </button>`
                    }
                </div>
            </div>
        `).join('');

        container.innerHTML = examCards;
    },

    // Load recent students
    loadRecentStudents: async function() {
        try {
            const container = document.getElementById('recentStudents');
            if (!container) return;

            const response = await API.get('/teacher/students/recent');
            
            if (response.success && response.students) {
                this.renderRecentStudents(container, response.students);
            } else {
                container.innerHTML = '<p class="no-data">No recent students found.</p>';
            }
        } catch (error) {
            console.error('Error loading recent students:', error);
            const container = document.getElementById('recentStudents');
            if (container) {
                container.innerHTML = '<p class="error-message">Failed to load recent students.</p>';
            }
        }
    },

    // Render recent students
    renderRecentStudents: function(container, students) {
        if (!students || students.length === 0) {
            container.innerHTML = '<p class="no-data">No recent students found.</p>';
            return;
        }

        const studentRows = students.map(student => `
            <tr>
                <td>${student.rollNo}</td>
                <td>${student.name}</td>
                <td>${student.department}</td>
                <td>${student.year} Year, Sem ${student.semester}</td>
                <td>
                    <button class="btn btn-sm btn-primary" onclick="TeacherDashboard.viewStudentDetails(${student.id})">
                        View
                    </button>
                    <button class="btn btn-sm btn-warning" onclick="TeacherDashboard.editStudent(${student.id})">
                        Edit
                    </button>
                </td>
            </tr>
        `).join('');

        container.innerHTML = studentRows;
    },

    // Load recent exams
    loadRecentExams: async function() {
        try {
            const container = document.getElementById('recentExams');
            if (!container) return;

            const response = await API.get('/teacher/exams/recent');
            
            if (response.success && response.exams) {
                this.renderRecentExams(container, response.exams);
            } else {
                container.innerHTML = '<p class="no-data">No recent exams found.</p>';
            }
        } catch (error) {
            console.error('Error loading recent exams:', error);
            const container = document.getElementById('recentExams');
            if (container) {
                container.innerHTML = '<p class="no-data">No recent exams found.</p>';
            }
        }
    },

    // Render recent exams
    renderRecentExams: function(container, exams) {
        if (!exams || exams.length === 0) {
            container.innerHTML = '<p class="no-data">No recent exams found.</p>';
            return;
        }

        const examRows = exams.map(exam => `
            <tr>
                <td>${exam.subject}</td>
                <td>${Utils.formatDate(exam.examDate)}</td>
                <td>${Utils.formatTime(exam.startTime)} - ${Utils.formatTime(exam.endTime)}</td>
                <td>${exam.duration} min</td>
                <td>
                    <button class="btn btn-sm btn-primary" onclick="TeacherDashboard.viewExamDetails(${exam.id})">
                        View
                    </button>
                    <button class="btn btn-sm btn-warning" onclick="TeacherDashboard.editExam(${exam.id})">
                        Edit
                    </button>
                </td>
            </tr>
        `).join('');

        container.innerHTML = examRows;
    },

    // Show generate seating modal
    showGenerateSeatingModal: function() {
        // Load available exams for seating generation
        this.loadExamsForSeating();
        ModalHandler.show('generateSeatingModal');
    },

    // Load exams for seating generation
    loadExamsForSeating: async function() {
        try {
            const select = document.getElementById('examForSeating');
            if (!select) return;

            const response = await API.get('/teacher/exams/without-seating');
            
            if (response.success && response.exams) {
                select.innerHTML = '<option value="">Select an exam</option>' +
                    response.exams.map(exam => 
                        `<option value="${exam.id}">${exam.subject} - ${Utils.formatDate(exam.examDate)}</option>`
                    ).join('');
            }
        } catch (error) {
            console.error('Error loading exams for seating:', error);
        }
    },

    // Show manage halls modal
    showManageHallsModal: function() {
        this.loadExamHalls();
        ModalHandler.show('manageHallsModal');
    },

    // Load exam halls
    loadExamHalls: async function() {
        try {
            const container = document.getElementById('examHallsList');
            if (!container) return;

            const response = await API.get('/teacher/halls');
            
            if (response.success && response.halls) {
                this.renderExamHalls(container, response.halls);
            } else {
                container.innerHTML = '<p class="no-data">No exam halls found.</p>';
            }
        } catch (error) {
            console.error('Error loading exam halls:', error);
        }
    },

    // Render exam halls
    renderExamHalls: function(container, halls) {
        if (!halls || halls.length === 0) {
            container.innerHTML = '<p class="no-data">No exam halls found.</p>';
            return;
        }

        const hallRows = halls.map(hall => `
            <tr>
                <td>${hall.name}</td>
                <td>${hall.capacity}</td>
                <td>${hall.building}</td>
                <td>${hall.floor}</td>
                <td>
                    <button class="btn btn-sm btn-warning" onclick="TeacherDashboard.editHall(${hall.id})">
                        Edit
                    </button>
                    <button class="btn btn-sm btn-danger" onclick="TeacherDashboard.deleteHall(${hall.id})">
                        Delete
                    </button>
                </td>
            </tr>
        `).join('');

        container.innerHTML = hallRows;
    },

    // Validate student form
    validateStudentForm: function(form) {
        const errors = [];
        const requiredFields = ['name', 'email', 'rollNo', 'department', 'year', 'semester'];
        
        requiredFields.forEach(fieldName => {
            const field = form.querySelector(`[name="${fieldName}"]`);
            if (!field.value || field.value.trim() === '') {
                errors.push(`${field.placeholder || fieldName} is required`);
                field.classList.add('error');
            } else {
                field.classList.remove('error');
            }
        });

        // Validate email
        const email = form.querySelector('[name="email"]');
        if (email && email.value && !Utils.validateEmail(email.value)) {
            errors.push('Please enter a valid email address');
            email.classList.add('error');
        }

        // Validate roll number
        const rollNo = form.querySelector('[name="rollNo"]');
        if (rollNo && rollNo.value && rollNo.value.length < 3) {
            errors.push('Roll number must be at least 3 characters long');
            rollNo.classList.add('error');
        }

        return errors;
    },

    // Validate exam form
    validateExamForm: function(form) {
        const errors = [];
        const requiredFields = ['subject', 'examDate', 'startTime', 'endTime', 'duration', 'totalMarks'];
        
        requiredFields.forEach(fieldName => {
            const field = form.querySelector(`[name="${fieldName}"]`);
            if (!field.value || field.value.trim() === '') {
                errors.push(`${field.placeholder || fieldName} is required`);
                field.classList.add('error');
            } else {
                field.classList.remove('error');
            }
        });

        // Validate date
        const examDate = form.querySelector('[name="examDate"]');
        if (examDate && examDate.value) {
            const selectedDate = new Date(examDate.value);
            const today = new Date();
            if (selectedDate < today) {
                errors.push('Exam date cannot be in the past');
                examDate.classList.add('error');
            }
        }

        // Validate time
        const startTime = form.querySelector('[name="startTime"]');
        const endTime = form.querySelector('[name="endTime"]');
        if (startTime && endTime && startTime.value && endTime.value) {
            if (startTime.value >= endTime.value) {
                errors.push('End time must be after start time');
                endTime.classList.add('error');
            }
        }

        return errors;
    },

    // Handle add student
    handleAddStudent: async function(form) {
        try {
            const formData = FormHandler.getFormData(form);
            const response = await API.post('/teacher/students', formData);

            if (response.success) {
                Utils.showNotification('Student added successfully!', 'success');
                ModalHandler.hide('addStudentModal');
                FormHandler.resetForm(form);
                
                // Refresh dashboard data
                this.loadDashboardData();
            } else {
                Utils.showNotification(response.message || 'Failed to add student', 'error');
            }
        } catch (error) {
            console.error('Add student error:', error);
            Utils.showNotification('Failed to add student. Please try again.', 'error');
        }
    },

    // Handle create exam
    handleCreateExam: async function(form) {
        try {
            const formData = FormHandler.getFormData(form);
            const response = await API.post('/teacher/exams', formData);

            if (response.success) {
                Utils.showNotification('Exam created successfully!', 'success');
                ModalHandler.hide('createExamModal');
                FormHandler.resetForm(form);
                
                // Refresh dashboard data
                this.loadDashboardData();
            } else {
                Utils.showNotification(response.message || 'Failed to create exam', 'error');
            }
        } catch (error) {
            console.error('Create exam error:', error);
            Utils.showNotification('Failed to create exam. Please try again.', 'error');
        }
    },

    // Handle profile update
    handleProfileUpdate: async function(form) {
        try {
            const formData = FormHandler.getFormData(form);
            const response = await API.put('/teacher/profile', formData);

            if (response.success) {
                // Update session with new data
                const user = SessionManager.getCurrentUser();
                const updatedUser = { ...user, ...formData };
                SessionManager.setUserSession(updatedUser);

                // Update UI
                this.updateUserInfo(updatedUser);

                Utils.showNotification('Profile updated successfully!', 'success');
                ModalHandler.hide('profileEditModal');
                FormHandler.resetForm(form);
            } else {
                Utils.showNotification(response.message || 'Failed to update profile', 'error');
            }
        } catch (error) {
            console.error('Profile update error:', error);
            Utils.showNotification('Failed to update profile. Please try again.', 'error');
        }
    },

    // Validate profile form
    validateProfileForm: function(form) {
        const errors = [];
        const name = form.querySelector('[name="name"]');
        const email = form.querySelector('[name="email"]');

        if (!name.value || name.value.trim().length < 2) {
            errors.push('Name must be at least 2 characters long');
            name.classList.add('error');
        } else {
            name.classList.remove('error');
        }

        if (!email.value || !Utils.validateEmail(email.value)) {
            errors.push('Please enter a valid email address');
            email.classList.add('error');
        } else {
            email.classList.remove('error');
        }

        return errors;
    },

    // Validate password form
    validatePasswordForm: function(form) {
        const errors = [];
        const currentPassword = form.querySelector('[name="currentPassword"]');
        const newPassword = form.querySelector('[name="newPassword"]');
        const confirmPassword = form.querySelector('[name="confirmPassword"]');

        if (!currentPassword.value) {
            errors.push('Current password is required');
            currentPassword.classList.add('error');
        } else {
            currentPassword.classList.remove('error');
        }

        if (!newPassword.value || newPassword.value.length < 6) {
            errors.push('New password must be at least 6 characters long');
            newPassword.classList.add('error');
        } else {
            newPassword.classList.remove('error');
        }

        if (newPassword.value !== confirmPassword.value) {
            errors.push('Passwords do not match');
            confirmPassword.classList.add('error');
        } else {
            confirmPassword.classList.remove('error');
        }

        return errors;
    },

    // Handle password change
    handlePasswordChange: async function(form) {
        try {
            const formData = FormHandler.getFormData(form);
            const response = await API.put('/teacher/password', formData);

            if (response.success) {
                Utils.showNotification('Password changed successfully!', 'success');
                ModalHandler.hide('passwordChangeModal');
                FormHandler.resetForm(form);
            } else {
                Utils.showNotification(response.message || 'Failed to change password', 'error');
            }
        } catch (error) {
            console.error('Password change error:', error);
            Utils.showNotification('Failed to change password. Please try again.', 'error');
        }
    },

    // Load profile data for editing
    loadProfileData: async function() {
        try {
            const user = SessionManager.getCurrentUser();
            const form = document.getElementById('profileEditForm');
            
            if (form) {
                FormHandler.setFormData(form, {
                    name: user.name,
                    email: user.email,
                    department: user.department
                });
            }
        } catch (error) {
            console.error('Error loading profile data:', error);
        }
    },

    // Navigation methods
    viewStudentDetails: function(studentId) {
        window.location.href = `/manage-students.html?student=${studentId}`;
    },

    editStudent: function(studentId) {
        window.location.href = `/manage-students.html?edit=${studentId}`;
    },

    viewExamDetails: function(examId) {
        window.location.href = `/manage-exams.html?exam=${examId}`;
    },

    editExam: function(examId) {
        window.location.href = `/manage-exams.html?edit=${examId}`;
    },

    viewSeatingPlan: function(examId) {
        window.location.href = `/view-seating.html?exam=${examId}`;
    },

    generateSeatingForExam: function(examId) {
        window.location.href = `/view-seating.html?exam=${examId}&generate=true`;
    },

    editHall: function(hallId) {
        // Implementation for editing hall
        Utils.showNotification('Edit hall functionality will be implemented soon.', 'info');
    },

    deleteHall: function(hallId) {
        Utils.confirmAction('Are you sure you want to delete this exam hall?', () => {
            // Implementation for deleting hall
            Utils.showNotification('Delete hall functionality will be implemented soon.', 'info');
        });
    }
};

// Initialize teacher dashboard when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    TeacherDashboard.init();
});

// Export for use in other modules
window.TeacherDashboard = TeacherDashboard;

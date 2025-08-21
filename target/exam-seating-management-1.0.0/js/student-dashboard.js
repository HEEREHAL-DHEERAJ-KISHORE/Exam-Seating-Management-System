// Student Dashboard JavaScript file
// Handles student-specific functionality

const StudentDashboard = {
    // Initialize student dashboard
    init: function() {
        this.checkAuth();
        this.loadDashboardData();
        this.setupEventListeners();
        this.setupAutoRefresh();
    },

    // Check authentication
    checkAuth: function() {
        if (!SessionManager.isLoggedIn() || SessionManager.getUserRole() !== 'student') {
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
        const userRollElements = document.querySelectorAll('.user-roll');
        const userDeptElements = document.querySelectorAll('.user-dept');
        const userYearElements = document.querySelectorAll('.user-year');
        const userSemesterElements = document.querySelectorAll('.user-semester');

        userNameElements.forEach(el => el.textContent = user.name);
        userRollElements.forEach(el => el.textContent = user.rollNo);
        userDeptElements.forEach(el => el.textContent = user.department);
        userYearElements.forEach(el => el.textContent = user.year);
        userSemesterElements.forEach(el => el.textContent = user.semester);
    },

    // Load dashboard data
    loadDashboardData: function() {
        this.loadUpcomingExams();
        this.loadSeatingArrangements();
        this.loadQuickStats();
    },

    // Setup event listeners
    setupEventListeners: function() {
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

        // Refresh buttons
        const refreshButtons = document.querySelectorAll('.refresh-btn, .btn-refresh');
        refreshButtons.forEach(btn => {
            btn.addEventListener('click', () => {
                this.loadDashboardData();
            });
        });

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

        // Edit profile button
        const editProfileBtn = document.querySelector('.btn-edit-profile');
        if (editProfileBtn) {
            editProfileBtn.addEventListener('click', () => {
                this.loadProfileData();
                ModalHandler.show('profileEditModal');
            });
        }

        // Change password button
        const changePasswordBtn = document.querySelector('.btn-change-password');
        if (changePasswordBtn) {
            changePasswordBtn.addEventListener('click', () => {
                ModalHandler.show('passwordChangeModal');
            });
        }
    },

    // Setup auto refresh
    setupAutoRefresh: function() {
        // Refresh seating arrangements every 30 seconds
        setInterval(() => {
            this.loadSeatingArrangements();
        }, CONFIG.REFRESH_INTERVAL);
    },

    // Load upcoming exams
    loadUpcomingExams: async function() {
        try {
            const container = document.getElementById('upcomingExams');
            if (!container) return;

            const loading = Utils.showLoading(container, 'Loading upcoming exams...');
            
            const response = await API.get('/student/exams');
            
            if (response.success && response.exams) {
                this.renderUpcomingExams(container, response.exams);
            } else {
                container.innerHTML = '<p class="no-data">No upcoming exams found.</p>';
            }
            
            Utils.hideLoading(loading);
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
                    <p><strong>Hall:</strong> ${exam.hallName || 'TBD'}</p>
                </div>
                <div class="exam-status ${exam.hallName ? 'assigned' : 'pending'}">
                    ${exam.hallName ? 'Seat Assigned' : 'Seat Pending'}
                </div>
            </div>
        `).join('');

        container.innerHTML = examCards;
    },

    // Load seating arrangements
    loadSeatingArrangements: async function() {
        try {
            const container = document.getElementById('seatingInfo');
            if (!container) return;

            const loading = Utils.showLoading(container, 'Loading seating information...');
            
            const response = await API.get('/student/seating');
            
            if (response.success && response.seating) {
                this.renderSeatingInfo(container, response.seating);
            } else {
                container.innerHTML = '<p class="no-data">No seating information available.</p>';
            }
            
            Utils.hideLoading(loading);
        } catch (error) {
            console.error('Error loading seating arrangements:', error);
            const container = document.getElementById('seatingInfo');
            if (container) {
                container.innerHTML = '<p class="error-message">Failed to load seating information.</p>';
            }
        }
    },

    // Render seating information
    renderSeatingInfo: function(container, seatingArrangements) {
        if (!seatingArrangements || seatingArrangements.length === 0) {
            container.innerHTML = '<p class="no-data">No seating information available.</p>';
            return;
        }

        const seatingCards = seatingArrangements.map(arrangement => `
            <div class="seating-card">
                <div class="seating-header">
                    <h3>${arrangement.examSubject}</h3>
                    <span class="exam-date">${Utils.formatDate(arrangement.examDate)}</span>
                </div>
                <div class="seating-details">
                    <div class="seating-info">
                        <p><strong>Hall:</strong> ${arrangement.hallName}</p>
                        <p><strong>Seat Number:</strong> ${arrangement.seatNumber}</p>
                        <p><strong>Row:</strong> ${arrangement.rowNumber}</p>
                        <p><strong>Column:</strong> ${arrangement.columnNumber}</p>
                    </div>
                    <div class="seating-visual">
                        <div class="seat-indicator">
                            <span class="seat-number">${arrangement.seatNumber}</span>
                        </div>
                    </div>
                </div>
                <div class="exam-time">
                    <p><strong>Time:</strong> ${Utils.formatTime(arrangement.examStartTime)} - ${Utils.formatTime(arrangement.examEndTime)}</p>
                </div>
            </div>
        `).join('');

        container.innerHTML = seatingCards;
    },

    // Load quick stats
    loadQuickStats: async function() {
        try {
            const response = await API.get('/student/stats');
            
            if (response.success && response.stats) {
                this.updateQuickStats(response.stats);
            }
        } catch (error) {
            console.error('Error loading quick stats:', error);
        }
    },

    // Update quick stats
    updateQuickStats: function(stats) {
        const totalExamsElement = document.getElementById('totalExams');
        const upcomingExamsElement = document.getElementById('upcomingExamsCount');
        const assignedSeatsElement = document.getElementById('assignedSeats');
        const pendingSeatsElement = document.getElementById('pendingSeats');

        if (totalExamsElement) totalExamsElement.textContent = stats.totalExams || 0;
        if (upcomingExamsElement) upcomingExamsElement.textContent = stats.upcomingExams || 0;
        if (assignedSeatsElement) assignedSeatsElement.textContent = stats.assignedSeats || 0;
        if (pendingSeatsElement) pendingSeatsElement.textContent = stats.pendingSeats || 0;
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
                    department: user.department,
                    year: user.year,
                    semester: user.semester
                });
            }
        } catch (error) {
            console.error('Error loading profile data:', error);
        }
    },

    // Validate profile form
    validateProfileForm: function(form) {
        const errors = [];
        const name = form.querySelector('[name="name"]');
        const email = form.querySelector('[name="email"]');
        const year = form.querySelector('[name="year"]');
        const semester = form.querySelector('[name="semester"]');

        // Validate name
        if (!name.value || name.value.trim().length < 2) {
            errors.push('Name must be at least 2 characters long');
            name.classList.add('error');
        } else {
            name.classList.remove('error');
        }

        // Validate email
        if (!email.value || !Utils.validateEmail(email.value)) {
            errors.push('Please enter a valid email address');
            email.classList.add('error');
        } else {
            email.classList.remove('error');
        }

        // Validate year
        if (year.value && (year.value < 1 || year.value > 4)) {
            errors.push('Year must be between 1 and 4');
            year.classList.add('error');
        } else {
            year.classList.remove('error');
        }

        // Validate semester
        if (semester.value && (semester.value < 1 || semester.value > 8)) {
            errors.push('Semester must be between 1 and 8');
            semester.classList.add('error');
        } else {
            semester.classList.remove('error');
        }

        return errors;
    },

    // Handle profile update
    handleProfileUpdate: async function(form) {
        try {
            const formData = FormHandler.getFormData(form);
            const response = await API.put('/student/profile', formData);

            if (response.success) {
                // Update session with new data
                const user = SessionManager.getCurrentUser();
                const updatedUser = { ...user, ...formData };
                SessionManager.setUserSession(updatedUser);

                // Update UI
                this.updateUserInfo(updatedUser);

                // Show success message and close modal
                Utils.showNotification('Profile updated successfully!', 'success');
                ModalHandler.hide('profileEditModal');

                // Reset form
                FormHandler.resetForm(form);
            } else {
                Utils.showNotification(response.message || 'Failed to update profile', 'error');
            }
        } catch (error) {
            console.error('Profile update error:', error);
            Utils.showNotification('Failed to update profile. Please try again.', 'error');
        }
    },

    // Validate password form
    validatePasswordForm: function(form) {
        const errors = [];
        const currentPassword = form.querySelector('[name="currentPassword"]');
        const newPassword = form.querySelector('[name="newPassword"]');
        const confirmPassword = form.querySelector('[name="confirmPassword"]');

        // Validate current password
        if (!currentPassword.value) {
            errors.push('Current password is required');
            currentPassword.classList.add('error');
        } else {
            currentPassword.classList.remove('error');
        }

        // Validate new password
        if (!newPassword.value || newPassword.value.length < 6) {
            errors.push('New password must be at least 6 characters long');
            newPassword.classList.add('error');
        } else {
            newPassword.classList.remove('error');
        }

        // Validate password confirmation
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
            const response = await API.put('/student/password', formData);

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

    // Export seating plan
    exportSeatingPlan: function() {
        Utils.showNotification('Export functionality will be implemented soon.', 'info');
    },

    // Print seating plan
    printSeatingPlan: function() {
        window.print();
    }
};

// Initialize student dashboard when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    StudentDashboard.init();
});

// Export for use in other modules
window.StudentDashboard = StudentDashboard;

// Main JavaScript file for Exam Seating Management System
// Common utilities and functions used across the application

// Global configuration
const CONFIG = {
    API_BASE_URL: '',
    SESSION_TIMEOUT: 30 * 60 * 1000, // 30 minutes
    REFRESH_INTERVAL: 30000 // 30 seconds
};

// Utility functions
const Utils = {
    // Show notification message
    showNotification: function(message, type = 'info', duration = 3000) {
        const notification = document.createElement('div');
        notification.className = `notification notification-${type}`;
        notification.innerHTML = `
            <div class="notification-content">
                <span class="notification-message">${message}</span>
                <button class="notification-close" onclick="this.parentElement.parentElement.remove()">&times;</button>
            </div>
        `;
        
        document.body.appendChild(notification);
        
        // Auto remove after duration
        setTimeout(() => {
            if (notification.parentElement) {
                notification.remove();
            }
        }, duration);
        
        // Add show class for animation
        setTimeout(() => notification.classList.add('show'), 100);
    },

    // Show loading spinner
    showLoading: function(container, message = 'Loading...') {
        const loading = document.createElement('div');
        loading.className = 'loading-spinner';
        loading.innerHTML = `
            <div class="spinner"></div>
            <p>${message}</p>
        `;
        container.appendChild(loading);
        return loading;
    },

    // Hide loading spinner
    hideLoading: function(loading) {
        if (loading && loading.parentElement) {
            loading.remove();
        }
    },

    // Format date for display
    formatDate: function(dateString) {
        const date = new Date(dateString);
        return date.toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        });
    },

    // Format time for display
    formatTime: function(timeString) {
        const [hours, minutes] = timeString.split(':');
        const hour = parseInt(hours);
        const ampm = hour >= 12 ? 'PM' : 'AM';
        const displayHour = hour % 12 || 12;
        return `${displayHour}:${minutes} ${ampm}`;
    },

    // Format datetime for display
    formatDateTime: function(dateTimeString) {
        const date = new Date(dateTimeString);
        return date.toLocaleString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    },

    // Validate email format
    validateEmail: function(email) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return emailRegex.test(email);
    },

    // Validate required fields
    validateRequired: function(fields) {
        const errors = [];
        fields.forEach(field => {
            if (!field.value || field.value.trim() === '') {
                errors.push(`${field.name || field.placeholder || 'This field'} is required`);
                field.classList.add('error');
            } else {
                field.classList.remove('error');
            }
        });
        return errors;
    },

    // Clear form errors
    clearFormErrors: function(form) {
        const errorFields = form.querySelectorAll('.error');
        errorFields.forEach(field => field.classList.remove('error'));
        
        const errorMessages = form.querySelectorAll('.error-message');
        errorMessages.forEach(msg => msg.remove());
    },

    // Show form errors
    showFormErrors: function(form, errors) {
        this.clearFormErrors(form);
        
        errors.forEach(error => {
            const errorDiv = document.createElement('div');
            errorDiv.className = 'error-message';
            errorDiv.textContent = error;
            form.appendChild(errorDiv);
        });
    },

    // Confirm action
    confirmAction: function(message, callback) {
        if (confirm(message)) {
            callback();
        }
    },

    // Debounce function
    debounce: function(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    },

    // Throttle function
    throttle: function(func, limit) {
        let inThrottle;
        return function() {
            const args = arguments;
            const context = this;
            if (!inThrottle) {
                func.apply(context, args);
                inThrottle = true;
                setTimeout(() => inThrottle = false, limit);
            }
        };
    }
};

// API utility functions
const API = {
    // Make HTTP request
    request: async function(url, options = {}) {
        const defaultOptions = {
            headers: {
                'Content-Type': 'application/json',
                'X-Requested-With': 'XMLHttpRequest'
            },
            credentials: 'same-origin'
        };

        const finalOptions = { ...defaultOptions, ...options };
        
        try {
            const response = await fetch(url, finalOptions);
            
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            
            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                return await response.json();
            } else {
                return await response.text();
            }
        } catch (error) {
            console.error('API request failed:', error);
            throw error;
        }
    },

    // GET request
    get: function(url) {
        return this.request(url, { method: 'GET' });
    },

    // POST request
    post: function(url, data) {
        return this.request(url, {
            method: 'POST',
            body: JSON.stringify(data)
        });
    },

    // PUT request
    put: function(url, data) {
        return this.request(url, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    },

    // DELETE request
    delete: function(url) {
        return this.request(url, { method: 'DELETE' });
    }
};

// Session management
const SessionManager = {
    // Check if user is logged in
    isLoggedIn: function() {
        return sessionStorage.getItem('user') !== null;
    },

    // Get current user
    getCurrentUser: function() {
        const userStr = sessionStorage.getItem('user');
        return userStr ? JSON.parse(userStr) : null;
    },

    // Get user role
    getUserRole: function() {
        const user = this.getCurrentUser();
        return user ? user.role : null;
    },

    // Set user session
    setUserSession: function(user) {
        sessionStorage.setItem('user', JSON.stringify(user));
        sessionStorage.setItem('loginTime', Date.now().toString());
    },

    // Clear user session
    clearUserSession: function() {
        sessionStorage.removeItem('user');
        sessionStorage.removeItem('loginTime');
        window.location.href = '/index.html';
    },

    // Check session timeout
    checkSessionTimeout: function() {
        const loginTime = sessionStorage.getItem('loginTime');
        if (loginTime) {
            const elapsed = Date.now() - parseInt(loginTime);
            if (elapsed > CONFIG.SESSION_TIMEOUT) {
                this.clearUserSession();
                return false;
            }
        }
        return true;
    },

    // Extend session
    extendSession: function() {
        sessionStorage.setItem('loginTime', Date.now().toString());
    }
};

// Form handling utilities
const FormHandler = {
    // Handle form submission
    handleSubmit: function(form, submitCallback, validationCallback = null) {
        form.addEventListener('submit', async function(e) {
            e.preventDefault();
            
            // Clear previous errors
            Utils.clearFormErrors(form);
            
            // Validate form if validation callback provided
            if (validationCallback) {
                const errors = validationCallback(form);
                if (errors.length > 0) {
                    Utils.showFormErrors(form, errors);
                    return;
                }
            }
            
            // Show loading state
            const submitBtn = form.querySelector('button[type="submit"]');
            const originalText = submitBtn.textContent;
            submitBtn.disabled = true;
            submitBtn.textContent = 'Processing...';
            
            try {
                await submitCallback(form);
            } catch (error) {
                console.error('Form submission error:', error);
                Utils.showNotification('An error occurred. Please try again.', 'error');
            } finally {
                // Restore button state
                submitBtn.disabled = false;
                submitBtn.textContent = originalText;
            }
        });
    },

    // Get form data as object
    getFormData: function(form) {
        const formData = new FormData(form);
        const data = {};
        
        for (let [key, value] of formData.entries()) {
            data[key] = value;
        }
        
        return data;
    },

    // Set form data from object
    setFormData: function(form, data) {
        Object.keys(data).forEach(key => {
            const field = form.querySelector(`[name="${key}"]`);
            if (field) {
                field.value = data[key];
            }
        });
    },

    // Reset form
    resetForm: function(form) {
        form.reset();
        Utils.clearFormErrors(form);
    }
};

// Modal utilities
const ModalHandler = {
    // Show modal
    show: function(modalId) {
        const modal = document.getElementById(modalId);
        if (modal) {
            modal.style.display = 'block';
            modal.classList.add('show');
            document.body.style.overflow = 'hidden';
            
            // Focus first input if exists
            const firstInput = modal.querySelector('input, select, textarea');
            if (firstInput) {
                firstInput.focus();
            }
        }
    },

    // Hide modal
    hide: function(modalId) {
        const modal = document.getElementById(modalId);
        if (modal) {
            modal.classList.remove('show');
            setTimeout(() => {
                modal.style.display = 'none';
                document.body.style.overflow = '';
            }, 300);
        }
    },

    // Close modal when clicking outside
    setupOutsideClick: function(modalId) {
        const modal = document.getElementById(modalId);
        if (modal) {
            modal.addEventListener('click', function(e) {
                if (e.target === modal) {
                    ModalHandler.hide(modalId);
                }
            });
        }
    },

    // Close modal with escape key
    setupEscapeKey: function(modalId) {
        document.addEventListener('keydown', function(e) {
            if (e.key === 'Escape') {
                ModalHandler.hide(modalId);
            }
        });
    }
};

// Table utilities
const TableHandler = {
    // Create table row
    createRow: function(data, columns) {
        const row = document.createElement('tr');
        
        columns.forEach(column => {
            const cell = document.createElement('td');
            if (column.render) {
                cell.innerHTML = column.render(data[column.key], data);
            } else {
                cell.textContent = data[column.key] || '';
            }
            row.appendChild(cell);
        });
        
        return row;
    },

    // Render table
    renderTable: function(container, data, columns, emptyMessage = 'No data available') {
        if (!data || data.length === 0) {
            container.innerHTML = `<tr><td colspan="${columns.length}" class="text-center">${emptyMessage}</td></tr>`;
            return;
        }
        
        const tbody = container.querySelector('tbody') || container;
        tbody.innerHTML = '';
        
        data.forEach(item => {
            const row = this.createRow(item, columns);
            tbody.appendChild(row);
        });
    },

    // Add search functionality
    addSearch: function(input, table, columns) {
        input.addEventListener('input', Utils.debounce(function() {
            const searchTerm = this.value.toLowerCase();
            const rows = table.querySelectorAll('tbody tr');
            
            rows.forEach(row => {
                const text = row.textContent.toLowerCase();
                row.style.display = text.includes(searchTerm) ? '' : 'none';
            });
        }, 300));
    },

    // Add sorting functionality
    addSorting: function(header, table, columnKey, data) {
        let sortOrder = 1;
        
        header.addEventListener('click', function() {
            const tbody = table.querySelector('tbody');
            
            // Sort data
            data.sort((a, b) => {
                const aVal = a[columnKey];
                const bVal = b[columnKey];
                
                if (aVal < bVal) return -1 * sortOrder;
                if (aVal > bVal) return 1 * sortOrder;
                return 0;
            });
            
            // Re-render table
            TableHandler.renderTable(tbody, data, columns);
            
            // Toggle sort order
            sortOrder *= -1;
            
            // Update header appearance
            header.classList.toggle('sorted-asc', sortOrder === 1);
            header.classList.toggle('sorted-desc', sortOrder === -1);
        });
    }
};

// Initialize common functionality when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    // Check session timeout
    if (SessionManager.isLoggedIn()) {
        SessionManager.checkSessionTimeout();
        
        // Set up session timeout checker
        setInterval(() => {
            SessionManager.checkSessionTimeout();
        }, 60000); // Check every minute
        
        // Extend session on user activity
        ['click', 'keypress', 'scroll', 'mousemove'].forEach(event => {
            document.addEventListener(event, () => {
                SessionManager.extendSession();
            });
        });
    }
    
    // Set up modal outside click handlers
    document.querySelectorAll('.modal').forEach(modal => {
        ModalHandler.setupOutsideClick(modal.id);
    });
    
    // Set up escape key handlers
    ModalHandler.setupEscapeKey();
    
    // Add loading states to buttons
    document.querySelectorAll('button[type="submit"]').forEach(btn => {
        btn.addEventListener('click', function() {
            if (this.form && !this.form.checkValidity()) {
                return;
            }
        });
    });
});

// Export utilities for use in other modules
window.Utils = Utils;
window.API = API;
window.SessionManager = SessionManager;
window.FormHandler = FormHandler;
window.ModalHandler = ModalHandler;
window.TableHandler = TableHandler;

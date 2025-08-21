// Seating Management JavaScript file
// Handles seating arrangement generation, viewing, and management

const SeatingManager = {
    // Initialize seating manager
    init: function() {
        this.checkAuth();
        this.setupEventListeners();
        this.loadInitialData();
    },

    // Check authentication
    checkAuth: function() {
        if (!SessionManager.isLoggedIn() || SessionManager.getUserRole() !== 'teacher') {
            window.location.href = '/index.html';
            return;
        }
    },

    // Setup event listeners
    setupEventListeners: function() {
        // Generate seating button
        const generateBtn = document.querySelector('.btn-generate-seating');
        if (generateBtn) {
            generateBtn.addEventListener('click', () => {
                this.generateSeatingArrangement();
            });
        }

        // Regenerate seating button
        const regenerateBtn = document.querySelector('.btn-regenerate-seating');
        if (regenerateBtn) {
            regenerateBtn.addEventListener('click', () => {
                this.regenerateSeatingArrangement();
            });
        }

        // Export buttons
        const exportPdfBtn = document.querySelector('.btn-export-pdf');
        const exportExcelBtn = document.querySelector('.btn-export-excel');
        
        if (exportPdfBtn) {
            exportPdfBtn.addEventListener('click', () => {
                this.exportSeatingPlan('pdf');
            });
        }

        if (exportExcelBtn) {
            exportExcelBtn.addEventListener('click', () => {
                this.exportSeatingPlan('excel');
            });
        }

        // Print button
        const printBtn = document.querySelector('.btn-print');
        if (printBtn) {
            printBtn.addEventListener('click', () => {
                this.printSeatingPlan();
            });
        }

        // Search and filter
        const searchInput = document.querySelector('.seating-search');
        if (searchInput) {
            searchInput.addEventListener('input', Utils.debounce(() => {
                this.filterSeatingArrangements();
            }, 300));
        }

        // Filter dropdowns
        const filterDropdowns = document.querySelectorAll('.seating-filter');
        filterDropdowns.forEach(dropdown => {
            dropdown.addEventListener('change', () => {
                this.filterSeatingArrangements();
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
    },

    // Load initial data
    loadInitialData: function() {
        const urlParams = new URLSearchParams(window.location.search);
        const examId = urlParams.get('exam');
        const generate = urlParams.get('generate');

        if (examId) {
            this.loadExamDetails(examId);
            this.loadSeatingArrangement(examId);
            
            if (generate === 'true') {
                this.showGenerateSeatingModal(examId);
            }
        } else {
            this.loadAllExams();
        }
    },

    // Load exam details
    loadExamDetails: async function(examId) {
        try {
            const response = await API.get(`/teacher/exams/${examId}`);
            
            if (response.success && response.exam) {
                this.renderExamDetails(response.exam);
            }
        } catch (error) {
            console.error('Error loading exam details:', error);
            Utils.showNotification('Failed to load exam details', 'error');
        }
    },

    // Render exam details
    renderExamDetails: function(exam) {
        const container = document.getElementById('examDetails');
        if (!container) return;

        container.innerHTML = `
            <div class="exam-info-card">
                <h2>${exam.subject}</h2>
                <div class="exam-meta">
                    <p><strong>Date:</strong> ${Utils.formatDate(exam.examDate)}</p>
                    <p><strong>Time:</strong> ${Utils.formatTime(exam.startTime)} - ${Utils.formatTime(exam.endTime)}</p>
                    <p><strong>Duration:</strong> ${exam.duration} minutes</p>
                    <p><strong>Total Marks:</strong> ${exam.totalMarks}</p>
                    <p><strong>Status:</strong> 
                        <span class="status ${exam.seatingGenerated ? 'generated' : 'pending'}">
                            ${exam.seatingGenerated ? 'Seating Generated' : 'Pending Seating'}
                        </span>
                    </p>
                </div>
            </div>
        `;
    },

    // Load seating arrangement
    loadSeatingArrangement: async function(examId) {
        try {
            const container = document.getElementById('seatingArrangement');
            if (!container) return;

            const loading = Utils.showLoading(container, 'Loading seating arrangement...');
            
            const response = await API.get(`/teacher/seating/${examId}`);
            
            if (response.success && response.seating) {
                this.renderSeatingArrangement(container, response.seating, response.exam);
            } else {
                container.innerHTML = '<p class="no-data">No seating arrangement found for this exam.</p>';
            }
            
            Utils.hideLoading(loading);
        } catch (error) {
            console.error('Error loading seating arrangement:', error);
            const container = document.getElementById('seatingArrangement');
            if (container) {
                container.innerHTML = '<p class="error-message">Failed to load seating arrangement.</p>';
            }
        }
    },

    // Render seating arrangement
    renderSeatingArrangement: function(container, seatingArrangements, exam) {
        if (!seatingArrangements || seatingArrangements.length === 0) {
            container.innerHTML = '<p class="no-data">No seating arrangement found for this exam.</p>';
            return;
        }

        // Group by hall
        const halls = this.groupSeatingByHall(seatingArrangements);
        
        let html = '<div class="seating-overview">';
        html += `<h3>Seating Arrangement for ${exam.subject}</h3>`;
        html += `<p class="exam-summary">${Utils.formatDate(exam.examDate)} | ${Utils.formatTime(exam.startTime)} - ${Utils.formatTime(exam.endTime)}</p>`;
        
        Object.keys(halls).forEach(hallName => {
            html += this.renderHallSeating(hallName, halls[hallName]);
        });
        
        html += '</div>';
        
        // Add seating table
        html += this.renderSeatingTable(seatingArrangements);
        
        container.innerHTML = html;
    },

    // Group seating by hall
    groupSeatingByHall: function(seatingArrangements) {
        const halls = {};
        
        seatingArrangements.forEach(arrangement => {
            const hallName = arrangement.hallName;
            if (!halls[hallName]) {
                halls[hallName] = [];
            }
            halls[hallName].push(arrangement);
        });
        
        return halls;
    },

    // Render hall seating
    renderHallSeating: function(hallName, arrangements) {
        // Find hall dimensions
        const maxRow = Math.max(...arrangements.map(a => a.rowNumber));
        const maxCol = Math.max(...arrangements.map(a => a.columnNumber));
        
        let html = `<div class="hall-seating">`;
        html += `<h4>${hallName}</h4>`;
        html += `<div class="seating-grid" style="grid-template-columns: repeat(${maxCol}, 1fr);">`;
        
        // Create grid
        for (let row = 1; row <= maxRow; row++) {
            for (let col = 1; col <= maxCol; col++) {
                const arrangement = arrangements.find(a => a.rowNumber === row && a.columnNumber === col);
                
                if (arrangement) {
                    html += `
                        <div class="seat occupied" title="${arrangement.studentName} (${arrangement.studentRollNo})">
                            <span class="seat-number">${arrangement.seatNumber}</span>
                            <span class="student-name">${arrangement.studentName}</span>
                            <span class="student-roll">${arrangement.studentRollNo}</span>
                        </div>
                    `;
                } else {
                    html += `<div class="seat empty"></div>`;
                }
            }
        }
        
        html += `</div></div>`;
        return html;
    },

    // Render seating table
    renderSeatingTable: function(seatingArrangements) {
        let html = '<div class="seating-table-container">';
        html += '<h3>Detailed Seating List</h3>';
        html += '<div class="table-controls">';
        html += '<input type="text" class="seating-search" placeholder="Search students...">';
        html += '<select class="seating-filter" id="hallFilter">';
        html += '<option value="">All Halls</option>';
        
        // Get unique halls
        const halls = [...new Set(seatingArrangements.map(s => s.hallName))];
        halls.forEach(hall => {
            html += `<option value="${hall}">${hall}</option>`;
        });
        
        html += '</select>';
        html += '</div>';
        
        html += '<table class="seating-table">';
        html += '<thead><tr>';
        html += '<th>Seat No.</th><th>Student Name</th><th>Roll No.</th><th>Hall</th><th>Row</th><th>Column</th>';
        html += '</tr></thead><tbody>';
        
        seatingArrangements.forEach(arrangement => {
            html += `
                <tr data-hall="${arrangement.hallName}" data-student="${arrangement.studentName.toLowerCase()}">
                    <td>${arrangement.seatNumber}</td>
                    <td>${arrangement.studentName}</td>
                    <td>${arrangement.studentRollNo}</td>
                    <td>${arrangement.hallName}</td>
                    <td>${arrangement.rowNumber}</td>
                    <td>${arrangement.columnNumber}</td>
                </tr>
            `;
        });
        
        html += '</tbody></table></div>';
        return html;
    },

    // Load all exams
    loadAllExams: async function() {
        try {
            const container = document.getElementById('examsList');
            if (!container) return;

            const response = await API.get('/teacher/exams');
            
            if (response.success && response.exams) {
                this.renderExamsList(container, response.exams);
            } else {
                container.innerHTML = '<p class="no-data">No exams found.</p>';
            }
        } catch (error) {
            console.error('Error loading exams:', error);
            const container = document.getElementById('examsList');
            if (container) {
                container.innerHTML = '<p class="error-message">Failed to load exams.</p>';
            }
        }
    },

    // Render exams list
    renderExamsList: function(container, exams) {
        if (!exams || exams.length === 0) {
            container.innerHTML = '<p class="no-data">No exams found.</p>';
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
                    <p><strong>Status:</strong> 
                        <span class="status ${exam.seatingGenerated ? 'generated' : 'pending'}">
                            ${exam.seatingGenerated ? 'Seating Generated' : 'Pending Seating'}
                        </span>
                    </p>
                </div>
                <div class="exam-actions">
                    <button class="btn btn-primary" onclick="SeatingManager.viewSeating(${exam.id})">
                        ${exam.seatingGenerated ? 'View Seating' : 'Generate Seating'}
                    </button>
                </div>
            </div>
        `).join('');

        container.innerHTML = examCards;
    },

    // Show generate seating modal
    showGenerateSeatingModal: function(examId) {
        // Load exam details for confirmation
        this.loadExamForSeating(examId);
        ModalHandler.show('generateSeatingModal');
    },

    // Load exam for seating generation
    loadExamForSeating: async function(examId) {
        try {
            const response = await API.get(`/teacher/exams/${examId}`);
            
            if (response.success && response.exam) {
                const exam = response.exam;
                const container = document.getElementById('examSeatingDetails');
                
                if (container) {
                    container.innerHTML = `
                        <h3>${exam.subject}</h3>
                        <p><strong>Date:</strong> ${Utils.formatDate(exam.examDate)}</p>
                        <p><strong>Time:</strong> ${Utils.formatTime(exam.startTime)} - ${Utils.formatTime(exam.endTime)}</p>
                        <p><strong>Duration:</strong> ${exam.duration} minutes</p>
                        <p><strong>Total Marks:</strong> ${exam.totalMarks}</p>
                    `;
                }
                
                // Store exam ID for generation
                document.getElementById('generateSeatingForm').dataset.examId = examId;
            }
        } catch (error) {
            console.error('Error loading exam for seating:', error);
        }
    },

    // Generate seating arrangement
    generateSeatingArrangement: async function() {
        const form = document.getElementById('generateSeatingForm');
        const examId = form.dataset.examId;
        
        if (!examId) {
            Utils.showNotification('No exam selected for seating generation', 'error');
            return;
        }

        try {
            const generateBtn = document.querySelector('.btn-generate-seating');
            const originalText = generateBtn.textContent;
            generateBtn.disabled = true;
            generateBtn.textContent = 'Generating...';

            const response = await API.post(`/teacher/seating/${examId}/generate`);

            if (response.success) {
                Utils.showNotification('Seating arrangement generated successfully!', 'success');
                ModalHandler.hide('generateSeatingModal');
                
                // Reload seating arrangement
                this.loadSeatingArrangement(examId);
                
                // Refresh page to show new seating
                setTimeout(() => {
                    window.location.reload();
                }, 1000);
            } else {
                Utils.showNotification(response.message || 'Failed to generate seating arrangement', 'error');
            }
        } catch (error) {
            console.error('Error generating seating arrangement:', error);
            Utils.showNotification('Failed to generate seating arrangement. Please try again.', 'error');
        } finally {
            const generateBtn = document.querySelector('.btn-generate-seating');
            generateBtn.disabled = false;
            generateBtn.textContent = originalText;
        }
    },

    // Regenerate seating arrangement
    regenerateSeatingArrangement: async function() {
        const urlParams = new URLSearchParams(window.location.search);
        const examId = urlParams.get('exam');
        
        if (!examId) {
            Utils.showNotification('No exam selected for seating regeneration', 'error');
            return;
        }

        Utils.confirmAction('Are you sure you want to regenerate the seating arrangement? This will remove the current arrangement.', () => {
            this.generateSeatingArrangement();
        });
    },

    // Filter seating arrangements
    filterSeatingArrangements: function() {
        const searchTerm = document.querySelector('.seating-search')?.value.toLowerCase() || '';
        const hallFilter = document.getElementById('hallFilter')?.value || '';
        
        const rows = document.querySelectorAll('.seating-table tbody tr');
        
        rows.forEach(row => {
            const studentName = row.querySelector('td:nth-child(2)')?.textContent.toLowerCase() || '';
            const studentRoll = row.querySelector('td:nth-child(3)')?.textContent.toLowerCase() || '';
            const hall = row.dataset.hall || '';
            
            const matchesSearch = studentName.includes(searchTerm) || studentRoll.includes(searchTerm);
            const matchesHall = !hallFilter || hall === hallFilter;
            
            row.style.display = matchesSearch && matchesHall ? '' : 'none';
        });
    },

    // Export seating plan
    exportSeatingPlan: function(format) {
        const urlParams = new URLSearchParams(window.location.search);
        const examId = urlParams.get('exam');
        
        if (!examId) {
            Utils.showNotification('No exam selected for export', 'error');
            return;
        }

        try {
            if (format === 'pdf') {
                this.exportToPDF(examId);
            } else if (format === 'excel') {
                this.exportToExcel(examId);
            }
        } catch (error) {
            console.error('Export error:', error);
            Utils.showNotification('Export failed. Please try again.', 'error');
        }
    },

    // Export to PDF
    exportToPDF: function(examId) {
        Utils.showNotification('PDF export functionality will be implemented soon.', 'info');
        // Implementation for PDF export
    },

    // Export to Excel
    exportToExcel: function(examId) {
        Utils.showNotification('Excel export functionality will be implemented soon.', 'info');
        // Implementation for Excel export
    },

    // Print seating plan
    printSeatingPlan: function() {
        window.print();
    },

    // View seating for specific exam
    viewSeating: function(examId) {
        window.location.href = `/view-seating.html?exam=${examId}`;
    },

    // Validate seating arrangement
    validateSeatingArrangement: async function(examId) {
        try {
            const response = await API.get(`/teacher/seating/${examId}/validate`);
            
            if (response.success) {
                const validation = response.validation;
                let message = 'Seating arrangement validation:\n';
                
                if (validation.duplicateSeats.length > 0) {
                    message += `\n- ${validation.duplicateSeats.length} duplicate seats found`;
                }
                
                if (validation.adjacentStudents.length > 0) {
                    message += `\n- ${validation.adjacentStudents.length} students sitting adjacent`;
                }
                
                if (validation.unassignedStudents.length > 0) {
                    message += `\n- ${validation.unassignedStudents.length} students unassigned`;
                }
                
                if (validation.duplicateSeats.length === 0 && validation.adjacentStudents.length === 0 && validation.unassignedStudents.length === 0) {
                    message = 'Seating arrangement is valid!';
                }
                
                Utils.showNotification(message, validation.duplicateSeats.length === 0 ? 'success' : 'warning');
            }
        } catch (error) {
            console.error('Error validating seating arrangement:', error);
            Utils.showNotification('Failed to validate seating arrangement', 'error');
        }
    }
};

// Initialize seating manager when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    SeatingManager.init();
});

// Export for use in other modules
window.SeatingManager = SeatingManager;

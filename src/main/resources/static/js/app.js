/**
 * User Management System - JavaScript
 * Handles dynamic form interactions, modals, and client-side functionality
 */

// ===========================
// Dynamic Form Row Management
// ===========================

/**
 * Counters for tracking array indices in dynamic forms
 * These ensure proper Spring MVC list binding
 */
let careerIndex = 0;
let skillIndex = 0;
let refereeIndex = 0;

/**
 * Initialize counters based on existing form rows (for edit mode)
 */
document.addEventListener('DOMContentLoaded', function() {
    // Count existing career items
    const existingCareerItems = document.querySelectorAll('.career-item');
    careerIndex = existingCareerItems.length;

    // Count existing skill items
    const existingSkillItems = document.querySelectorAll('.skill-item');
    skillIndex = existingSkillItems.length;

    // Count existing referee items
    const existingRefereeItems = document.querySelectorAll('.referee-item');
    refereeIndex = existingRefereeItems.length;
});

/**
 * Add a new career journey row to the form
 */
function addCareerRow() {
    const container = document.getElementById('career-container');
    if (!container) return;

    const newRow = document.createElement('div');
    newRow.className = 'career-item border p-3 mb-3 position-relative';
    newRow.innerHTML = `
        <button type="button" class="btn-close" onclick="removeRow(this)" aria-label="Remove"></button>

        <div class="mb-3">
            <label class="form-label">Job Title</label>
            <input type="text" class="form-control" name="careerJourney[${careerIndex}].jobTitle"
                   placeholder="e.g., Senior Developer">
        </div>

        <div class="mb-3">
            <label class="form-label">Company</label>
            <input type="text" class="form-control" name="careerJourney[${careerIndex}].company"
                   placeholder="e.g., Tech Corp">
        </div>

        <div class="mb-3">
            <label class="form-label">Duration</label>
            <input type="text" class="form-control" name="careerJourney[${careerIndex}].years"
                   placeholder="e.g., 2020-2023">
        </div>

        <input type="hidden" name="careerJourney[${careerIndex}].id" value="">
    `;

    container.appendChild(newRow);
    careerIndex++;
}

/**
 * Add a new skill row to the form
 */
function addSkillRow() {
    const container = document.getElementById('skills-container');
    if (!container) return;

    const newRow = document.createElement('div');
    newRow.className = 'skill-item mb-2 d-flex gap-2';
    newRow.innerHTML = `
        <input type="text" class="form-control" name="skills[${skillIndex}].name"
               placeholder="e.g., Java, Spring Boot, SQL">
        <button type="button" class="btn btn-sm btn-outline-danger btn-close"
                onclick="removeRow(this)" aria-label="Remove"></button>
        <input type="hidden" name="skills[${skillIndex}].id" value="">
    `;

    container.appendChild(newRow);
    skillIndex++;
}

/**
 * Add a new referee row to the form
 */
function addRefereeRow() {
    const container = document.getElementById('referees-container');
    if (!container) return;

    const newRow = document.createElement('div');
    newRow.className = 'referee-item border p-3 mb-3 position-relative';
    newRow.innerHTML = `
        <button type="button" class="btn-close" onclick="removeRow(this)" aria-label="Remove"></button>

        <div class="mb-3">
            <label class="form-label">Referee Name</label>
            <input type="text" class="form-control" name="referees[${refereeIndex}].name"
                   placeholder="Enter name">
        </div>

        <div class="mb-3">
            <label class="form-label">Contact Info</label>
            <input type="text" class="form-control" name="referees[${refereeIndex}].contact"
                   placeholder="Email or phone">
        </div>

        <div class="mb-3">
            <label class="form-label">Position/Title</label>
            <input type="text" class="form-control" name="referees[${refereeIndex}].position"
                   placeholder="e.g., Manager, Director">
        </div>

        <input type="hidden" name="referees[${refereeIndex}].id" value="">
    `;

    container.appendChild(newRow);
    refereeIndex++;
}

/**
 * Remove a dynamic form row
 * @param {Element} button - The remove button that was clicked
 */
function removeRow(button) {
    const row = button.closest('.career-item, .skill-item, .referee-item');
    if (row) {
        row.remove();
    }
}

// ===========================
// Modal Management
// ===========================

/**
 * Open role modal for editing
 * @param {number} roleId - ID of the role to edit
 */
function openRoleModal(roleId) {
    const modal = document.getElementById('roleModal');
    const form = document.getElementById('roleForm');
    const modalTitle = modal.querySelector('.modal-title');

    if (roleId) {
        // Edit mode - fetch role data
        modalTitle.textContent = 'Edit Role';

        // TODO: Fetch role data via AJAX when backend is ready
        // Example:
        // fetch(`/roles/${roleId}`)
        //     .then(response => response.json())
        //     .then(data => {
        //         document.getElementById('roleId').value = data.id;
        //         document.getElementById('roleName').value = data.name;
        //         document.getElementById('roleDescription').value = data.description;
        //         // Check appropriate permission checkboxes
        //     });

        console.log('Edit role:', roleId);
    } else {
        // Add mode - clear form
        modalTitle.textContent = 'Add Role';
        clearModalForm('roleForm');
    }
}

/**
 * Open permission modal for editing
 * @param {number} permissionId - ID of the permission to edit
 */
function openPermissionModal(permissionId) {
    const modal = document.getElementById('permissionModal');
    const form = document.getElementById('permissionForm');
    const modalTitle = modal.querySelector('.modal-title');

    if (permissionId) {
        // Edit mode - fetch permission data
        modalTitle.textContent = 'Edit Permission';

        // TODO: Fetch permission data via AJAX when backend is ready
        // Example:
        // fetch(`/permissions/${permissionId}`)
        //     .then(response => response.json())
        //     .then(data => {
        //         document.getElementById('permissionId').value = data.id;
        //         document.getElementById('permissionName').value = data.name;
        //         document.getElementById('permissionRoute').value = data.route;
        //         document.getElementById('permissionActionType').value = data.actionType;
        //         document.getElementById('permissionDescription').value = data.description;
        //     });

        console.log('Edit permission:', permissionId);
    } else {
        // Add mode - clear form
        modalTitle.textContent = 'Add Permission';
        clearModalForm('permissionForm');
    }
}

/**
 * Clear all inputs in a modal form
 * @param {string} formId - ID of the form to clear
 */
function clearModalForm(formId) {
    const form = document.getElementById(formId);
    if (form) {
        form.reset();
        // Clear hidden ID fields
        const hiddenIdInputs = form.querySelectorAll('input[type="hidden"]');
        hiddenIdInputs.forEach(input => {
            if (input.name.includes('id') || input.name.includes('Id')) {
                input.value = '';
            }
        });
        // Uncheck all checkboxes
        const checkboxes = form.querySelectorAll('input[type="checkbox"]');
        checkboxes.forEach(checkbox => checkbox.checked = false);
    }
}

// ===========================
// Delete Confirmation Handling
// ===========================

/**
 * Set the entity ID for deletion in the delete confirmation modal
 * @param {string} modalId - ID of the delete modal
 * @param {number} entityId - ID of the entity to delete
 */
function setDeleteId(modalId, entityId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        const hiddenInput = modal.querySelector('input[name="id"]');
        if (hiddenInput) {
            hiddenInput.value = entityId;
        }

        // Update form action if using action-based deletion
        const form = modal.querySelector('form');
        if (form) {
            const baseAction = form.dataset.baseAction;
            if (baseAction) {
                form.action = `${baseAction}/${entityId}`;
            }
        }
    }
}

// ===========================
// Table Search and Filter
// ===========================

/**
 * Client-side table search (optional - can be replaced with server-side)
 * @param {string} tableId - ID of the table to search
 * @param {string} searchValue - Search term
 */
function searchTable(tableId, searchValue) {
    const table = document.getElementById(tableId);
    if (!table) return;

    const rows = table.querySelectorAll('tbody tr');
    const searchLower = searchValue.toLowerCase();

    rows.forEach(row => {
        const text = row.textContent.toLowerCase();
        if (text.includes(searchLower)) {
            row.style.display = '';
        } else {
            row.style.display = 'none';
        }
    });
}

/**
 * Filter table by dropdown selection
 * @param {string} tableId - ID of the table to filter
 * @param {string} columnClass - CSS class of the column to filter
 * @param {string} filterValue - Value to filter by
 */
function filterTable(tableId, columnClass, filterValue) {
    const table = document.getElementById(tableId);
    if (!table) return;

    const rows = table.querySelectorAll('tbody tr:not(.user-group-header)');

    rows.forEach(row => {
        if (filterValue === '' || filterValue === 'all') {
            row.style.display = '';
        } else {
            const cell = row.querySelector(`.${columnClass}`);
            if (cell && cell.textContent.toLowerCase().includes(filterValue.toLowerCase())) {
                row.style.display = '';
            } else {
                row.style.display = 'none';
            }
        }
    });
}

// ===========================
// Form Validation
// ===========================

/**
 * Validate profile form before submission
 * @param {Event} event - Form submit event
 */
function validateProfileForm(event) {
    const form = event.target;

    // Check if at least basic required fields are filled
    const requiredFields = form.querySelectorAll('[required]');
    let isValid = true;

    requiredFields.forEach(field => {
        if (!field.value.trim()) {
            isValid = false;
            field.classList.add('is-invalid');
        } else {
            field.classList.remove('is-invalid');
        }
    });

    if (!isValid) {
        event.preventDefault();
        alert('Please fill in all required fields.');
        return false;
    }

    return true;
}

/**
 * Validate email format
 * @param {string} email - Email address to validate
 * @returns {boolean} - True if valid
 */
function validateEmail(email) {
    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailPattern.test(email);
}

/**
 * Validate phone number format
 * @param {string} phone - Phone number to validate
 * @returns {boolean} - True if valid
 */
function validatePhone(phone) {
    const phonePattern = /^\+?[\d\s\-()]+$/;
    return phonePattern.test(phone);
}

// ===========================
// Event Listeners Setup
// ===========================

document.addEventListener('DOMContentLoaded', function() {

    // Setup form validation on submit
    const profileForm = document.querySelector('form[action*="/users/save"]');
    if (profileForm) {
        profileForm.addEventListener('submit', validateProfileForm);
    }

    // Setup search inputs
    const searchInputs = document.querySelectorAll('.search-input');
    searchInputs.forEach(input => {
        input.addEventListener('input', function(e) {
            const tableId = this.dataset.tableId;
            if (tableId) {
                searchTable(tableId, this.value);
            }
        });
    });

    // Setup filter dropdowns
    const filterSelects = document.querySelectorAll('.filter-select');
    filterSelects.forEach(select => {
        select.addEventListener('change', function(e) {
            const tableId = this.dataset.tableId;
            const columnClass = this.dataset.columnClass;
            if (tableId && columnClass) {
                filterTable(tableId, columnClass, this.value);
            }
        });
    });

    // Clear modal forms when opening in "add" mode
    const addButtons = document.querySelectorAll('[data-clear-form]');
    addButtons.forEach(button => {
        button.addEventListener('click', function() {
            const formId = this.dataset.clearForm;
            if (formId) {
                clearModalForm(formId);
            }
        });
    });

    // Setup responsive sidebar toggle (for mobile)
    const sidebarToggle = document.getElementById('sidebarToggle');
    const sidebar = document.querySelector('.sidebar');

    if (sidebarToggle && sidebar) {
        sidebarToggle.addEventListener('click', function() {
            sidebar.classList.toggle('show');
        });
    }
});

// ===========================
// Utility Functions
// ===========================

/**
 * Show a temporary success message
 * @param {string} message - Message to display
 */
function showSuccessMessage(message) {
    // TODO: Implement toast notification or alert
    console.log('Success:', message);
}

/**
 * Show a temporary error message
 * @param {string} message - Message to display
 */
function showErrorMessage(message) {
    // TODO: Implement toast notification or alert
    console.error('Error:', message);
}

/**
 * Confirm an action before proceeding
 * @param {string} message - Confirmation message
 * @returns {boolean} - True if confirmed
 */
function confirmAction(message) {
    return confirm(message);
}

// ===========================
// Export functions for global access
// ===========================

// Make functions available globally for inline onclick handlers
window.addCareerRow = addCareerRow;
window.addSkillRow = addSkillRow;
window.addRefereeRow = addRefereeRow;
window.removeRow = removeRow;
window.openRoleModal = openRoleModal;
window.openPermissionModal = openPermissionModal;
window.setDeleteId = setDeleteId;
window.clearModalForm = clearModalForm;

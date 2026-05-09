/**
 * GLOBAL REGISTRATION SCRIPT
 */

let currentStep = 1;

/**
 * 1. CORE STEPPER & NAVIGATION
 */
function nextStep(step) {
    if (step > currentStep && !validateStep(currentStep)) return;

    const stepContents = document.querySelectorAll('.step-content');
    if (stepContents.length > 0) {
        stepContents.forEach(s => s.classList.add('d-none'));
        const targetStep = document.getElementById('step' + step);
        if (targetStep) targetStep.classList.remove('d-none');
    }

    document.querySelectorAll('.step-node').forEach((node, idx) => {
        node.classList.toggle('active', (idx + 1) <= step);
    });

    const progressBar = document.getElementById('stepProgress');
    if (progressBar) {
        const progressWidth = ((step - 1) / 2 * 100);
        progressBar.style.width = progressWidth + '%';
    }

    currentStep = step;
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function validateStep(stepId) {
    const step = document.getElementById('step' + stepId);
    if (!step) return true;

    const inputs = step.querySelectorAll('input[required], select[required]');
    let valid = true;

    inputs.forEach(i => {
        if (i.offsetParent !== null && !i.checkValidity()) {
            i.classList.add('is-invalid');
            valid = false;
        } else {
            i.classList.remove('is-invalid');
        }
    });
    return valid;
}

/**
 * 2. INDIVIDUAL REGISTRATION LOGIC
 */
function updateIndividualFlow() {
    const catSelect = document.getElementById('categorySelect');
    if (!catSelect) return;

    const cat = catSelect.value;
    const isTempo = (cat === 'NON_TANZANIAN');
    const isStudent = (cat === 'STUDENT');

    const nidSection = document.getElementById('nidSection');
    const ninInput = document.getElementById('ninInput');
    if (nidSection) nidSection.classList.toggle('d-none', isTempo);
    if (ninInput) ninInput.required = !isTempo;

    const tempoDetails = document.getElementById('tempoDetails');
    const countrySection = document.getElementById('countrySection');
    const passportInput = document.getElementById('passportInput');

    if (tempoDetails) tempoDetails.classList.toggle('d-none', !isTempo);
    if (countrySection) countrySection.classList.toggle('d-none', !isTempo);
    if (passportInput) passportInput.required = isTempo;

    const academicSection = document.getElementById('academicSection');
    if (academicSection) {
        academicSection.classList.toggle('d-none', !isStudent);
        const gradYear = document.getElementById('gradYear');
        const uniName = document.getElementById('uniName');
        if (gradYear) gradYear.required = isStudent;
        if (uniName) uniName.required = isStudent;
    }

    const employmentSection = document.getElementById('employmentSection');
    const empSelect = document.getElementById('employmentSelect');

    if (employmentSection) employmentSection.classList.toggle('d-none', isStudent);

    if (empSelect) {
        if (isStudent) {
            empSelect.value = "";
            empSelect.required = false;
        } else if (isTempo) {
            empSelect.value = 'EMPLOYED';
            empSelect.disabled = true;
            empSelect.required = true;
        } else {
            empSelect.disabled = false;
            empSelect.required = true;
        }
    }

    toggleEmployerFields();
    updateIndividualUploadFields(cat);
}

function toggleEmployerFields() {
    const empSelect = document.getElementById('employmentSelect');
    const catSelect = document.getElementById('categorySelect');
    const container = document.getElementById('employerFields');

    if (!empSelect || !catSelect || !container) return;

    const isEmployed = empSelect.value === 'EMPLOYED';
    const isStudent = catSelect.value === 'STUDENT';
    const show = isEmployed && !isStudent;

    container.classList.toggle('d-none', !show);
    const empName = document.getElementById('empName');
    const empStreet = document.getElementById('empStreet');
    if (empName) empName.required = show;
    if (empStreet) empStreet.required = show;
}

function updateIndividualUploadFields(cat) {
    const container = document.getElementById('dynamicUploadContainer');
    if (!container) return;

    let files = [];
    if (cat === 'STUDENT') {
        files = [{ label: 'CV', name: 'cvFile' }, { label: 'Transcript', name: 'transcriptFile' }];
    } else if (cat === 'NON_TANZANIAN') {
        files = [{ label: 'CV', name: 'cvFile' }, { label: 'Passport', name: 'passportFile' }, { label: 'Employment Letter', name: 'invitationFile' }];
    } else if (cat === 'TECHNICIAN') {
        files = [{ label: 'CV', name: 'cvFile' }, { label: 'Academic Certificate', name: 'academicFile' }];
    } else if (cat) {
        files = [{ label: 'CV', name: 'cvFile' }, { label: 'Technical Report', name: 'reportFile' }, { label: 'Drawings/Samples', name: 'designFile' }];
    }

    container.innerHTML = files.map(f => `
        <div class="col-md-6">
            <div class="upload-card h-100 p-3 border rounded bg-white shadow-sm">
                <label class="form-label fw-bold text-dark">${f.label} <span class="text-danger">*</span></label>
                <input type="file" name="${f.name}" class="form-control" accept="application/pdf" required>
                <div class="form-text small text-muted">Upload PDF only.</div>
            </div>
        </div>
    `).join('');
}

/**
 * 3. FIRM REGISTRATION LOGIC
 */
function updateFirmFlow() {
    const firmTypeSelect = document.getElementById('firmTypeSelect');
    if (!firmTypeSelect) return;

    const firmType = firmTypeSelect.value;
    const isForeign = (firmType === 'FOREIGN');

    const tinNote = document.getElementById('foreignTinNote');
    if (tinNote) tinNote.classList.toggle('d-none', !isForeign);

    updateFirmUploadFields(firmType);
}

function updateFirmUploadFields(firmType) {
    const container = document.getElementById('dynamicFirmUploadContainer');
    if (!container) return;

    let files = [];
    if (firmType === 'LOCAL') {
        files = [
            { label: 'Certificate of Incorporation', name: 'incorporationCert' },
            { label: 'Company Profile', name: 'companyProfile' },
            { label: 'Current CR12 / BR-8', name: 'cr12Doc' }
        ];
    } else if (firmType === 'FOREIGN') {
        files = [
            { label: 'Foreign Registration Certificate', name: 'foreignRegCert' },
            { label: 'TIC Certificate / Permit', name: 'ticCert' },
            { label: 'Memorandum & Articles', name: 'articlesDoc' },
            { label: 'Local Representative Proof', name: 'localRepProof' }
        ];
    }

    container.innerHTML = files.map(f => `
        <div class="col-md-6">
            <div class="upload-card h-100 p-3 border rounded bg-white shadow-sm">
                <label class="form-label fw-bold text-dark">${f.label} <span class="text-danger">*</span></label>
                <input type="file" name="${f.name}" class="form-control" accept="application/pdf" required>
                <div class="form-text small text-muted">PDF required. Max 5MB.</div>
            </div>
        </div>
    `).join('');
}

/**
 * 4. INITIALIZATION
 */
document.addEventListener('DOMContentLoaded', () => {
    // Check for Individual elements
    if (document.getElementById('categorySelect')) {
        updateIndividualFlow();
    }

    // Check for Firm elements
    if (document.getElementById('firmTypeSelect')) {
        updateFirmFlow();
    }
});
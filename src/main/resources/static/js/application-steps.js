/* ================= STEP DEFINITIONS ================= */

const stepDefinitions = {
    step1: { title: "Service Selection" },
    step2: { title: "Project / Meeting Details" },
    step3: { title: "Upload & Submit" }
};

let currentFlow = ['step1', 'step3'];

/* ================= INIT ================= */

document.addEventListener("DOMContentLoaded", function () {

    const serviceSelect = document.getElementById('serviceId');
    if (serviceSelect) {
        serviceSelect.addEventListener('change', updateWizardFlow);
        if (serviceSelect.value) updateWizardFlow();
    }

    // Billing logic for General Meeting
    const billingSelect = document.getElementById("billingType");
    if (billingSelect) {
        billingSelect.addEventListener("change", function () {
            const groupSection = document.getElementById("groupPeopleCountSection");
            const groupInput = document.getElementById("groupPeopleCount");

            const isGroup = this.value === "GROUP";
            if (groupSection) groupSection.style.display = isGroup ? "block" : "none";
            if (groupInput) groupInput.required = isGroup;
        });
    }

});

/* ================= SERVICE DETECTION ================= */

function getServiceName() {
    const select = document.getElementById('serviceId');
    if (!select || select.selectedIndex <= 0) return "";
    return select.options[select.selectedIndex].text.toUpperCase();
}

const isDrawingsService = () => getServiceName().includes("SCHEME") || getServiceName().includes("DRAWING");
const isGeneralMeetingService = () => getServiceName().includes("GENERAL MEETING");
const isAnnualSubscription = () => getServiceName().includes("ANNUAL");
const isChangeOfLandUse = () => getServiceName().includes("CHANGE OF LAND USE");

/* ================= FLOW ENGINE ================= */

function updateWizardFlow() {

    const serviceName = getServiceName();
    if (!serviceName) {
        currentFlow = ['step1', 'step3'];
        renderStepper();
        return;
    }

    let needsStep2 = true;
    let needsDocs = true;

    /* ===== BUSINESS RULE MATRIX ===== */

    // Annual Subscription → No details, no docs
    if (isAnnualSubscription()) {
        needsStep2 = false;
        needsDocs = false;
    }

    // Professional fee - change of land use → No details, no docs, direct submit
    else if (isChangeOfLandUse()) {
        needsStep2 = false;
        needsDocs = false;
    }

    // General Meeting → Billing only, no documents
    else if (isGeneralMeetingService()) {
        needsStep2 = true;
        needsDocs = false;
    }

    // Drawings / Scheme → Details + documents
    else if (isDrawingsService()) {
        needsStep2 = true;
        needsDocs = true;
    }

    // Default (other services)
    else {
        needsStep2 = true;
        needsDocs = true;
    }

    currentFlow = needsStep2 ? ['step1', 'step2', 'step3'] : ['step1', 'step3'];

    renderStepper();
    renderStepContent(needsDocs);
    activateStep('step1');
}

/* ================= UI RENDERING ================= */

function renderStepper() {
    const container = document.getElementById('wizardStepsList');
    if (!container) return;

    container.innerHTML = '';
    currentFlow.forEach((stepId, i) => {
        const li = document.createElement('li');
        li.className = 'step-item' + (i === 0 ? ' active' : '');
        li.id = 'indicator-' + stepId;
        li.innerHTML = `
            <div class="step-link">
                <span class="step-circle">${i + 1}</span>
                <span class="d-none d-md-inline">${stepDefinitions[stepId].title}</span>
            </div>`;
        container.appendChild(li);
    });
}

function renderStepContent(needsDocs) {

    toggle('projectDetailsSection', !isAnnualSubscription() && !isGeneralMeetingService() && !isChangeOfLandUse());
    toggle('generalMeetingBillingSection', isGeneralMeetingService());
    toggle('specificProjectAttachments', isDrawingsService());
    toggle('attachmentsSection', needsDocs);

    disableHiddenRequired();
}

function toggle(id, show) {
    const el = document.getElementById(id);
    if (!el) return;
    el.style.display = show ? 'block' : 'none';
}

/* ================= FORM SAFETY ================= */

function disableHiddenRequired() {
    document.querySelectorAll("input, select, textarea").forEach(el => {
        if (el.offsetParent === null) {
            el.dataset.wasRequired = el.required;
            el.required = false;
        } else if (el.dataset.wasRequired) {
            el.required = true;
        }
    });
}

/* ================= STEP NAVIGATION ================= */

function activateStep(id) {
    if (!currentFlow.includes(id)) return;

    document.querySelectorAll('.tab-pane').forEach(p => p.classList.remove('active', 'show'));
    const pane = document.getElementById(id);
    if (pane) pane.classList.add('active', 'show');

    document.querySelectorAll('.step-item').forEach(item => item.classList.remove('active'));
    const indicator = document.getElementById('indicator-' + id);
    if (indicator) indicator.classList.add('active');

    window.scrollTo({top: 0, behavior: "smooth"});
}

function goToNextStep() {
    const activePane = document.querySelector('.tab-pane.active');
    const currentId = activePane.id;
    const idx = currentFlow.indexOf(currentId);

    if (currentId === 'step1') {
        const svc = document.getElementById('serviceId').value;
        if (!svc) {
            alert("Please select a service to continue.");
            return;
        }
    }

    if (idx < currentFlow.length - 1) {
        activateStep(currentFlow[idx + 1]);
    }
}

function goToPrevStep() {
    const activePane = document.querySelector('.tab-pane.active');
    const idx = currentFlow.indexOf(activePane.id);
    if (idx > 0) activateStep(currentFlow[idx - 1]);
}

document.addEventListener("DOMContentLoaded", function () {
    // 1. Pass All Checkbox logic (Image 1)
    const passAllDocs = document.getElementById('passAllDocs');
    if (passAllDocs) {
        passAllDocs.addEventListener('change', function() {
            const rowChecks = document.querySelectorAll('.doc-pass-check');
            rowChecks.forEach(cb => cb.checked = this.checked);
        });
    }

    // 2. Existing init logic for service selection and billing
    const serviceSelect = document.getElementById('serviceId');
    if (serviceSelect) {
        serviceSelect.addEventListener('change', updateWizardFlow);
        if (serviceSelect.value) updateWizardFlow();
    }

    const billingSelect = document.getElementById("billingType");
    if (billingSelect) {
        billingSelect.addEventListener("change", function () {
            const groupSection = document.getElementById("groupPeopleCountSection");
            const groupInput = document.getElementById("groupPeopleCount");
            const isGroup = this.value === "GROUP";
            if (groupSection) groupSection.style.display = isGroup ? "block" : "none";
            if (groupInput) groupInput.required = isGroup;
        });
    }
});

/* ================= MODAL HANDLERS ================= */

/**
 * Handles Payment Modal Triggering (Image 2)
 */
function openPaymentModal(amount) {
    const amountInput = document.getElementById('modalAmountField');
    if (amountInput) {
        // Format to currency style: 50,000.00
        amountInput.value = amount.toLocaleString('en-US', {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
    }

    // Show modal using Bootstrap 5 JS
    const myModal = new bootstrap.Modal(document.getElementById('paymentModal'));
    myModal.show();
}
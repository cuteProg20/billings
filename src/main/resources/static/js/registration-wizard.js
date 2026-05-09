// registration-wizard.js

document.addEventListener('DOMContentLoaded', () => {
    console.log("Registration wizard script loaded");

    const form = document.getElementById('registrationForm');
    const steps = document.querySelectorAll('.step');
    const progressBar = document.getElementById('progressBar');
    const nextButtons = document.querySelectorAll('.next-step');
    const prevButtons = document.querySelectorAll('.prev-step');

    let currentStep = 0;

    function showStep(n) {
        console.log(`Displaying step ${n+1} / ${steps.length}`);
        steps.forEach((s, i) => s.style.display = i === n ? 'block' : 'none');
        if (progressBar) {
            const percent = ((n + 1) / steps.length) * 100;
            progressBar.style.width = percent + '%';
            progressBar.textContent = Math.round(percent) + '%';
        }
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    function nextStep() {
        console.log(`Next clicked - current step: ${currentStep + 1}`);
        const current = steps[currentStep];
        const required = current.querySelectorAll('[required]');
        let valid = true;

        required.forEach(field => {
            if (window.getComputedStyle(field).display !== 'none' && !field.value.trim()) {
                field.classList.add('is-invalid');
                valid = false;
            } else {
                field.classList.remove('is-invalid');
            }
        });

        if (!valid) {
            console.log("Validation failed");
            alert('Please complete all required fields in this step.');
            return;
        }

        if (currentStep < steps.length - 1) {
            currentStep++;
            showStep(currentStep);
            updateVisibility();
        } else {
            console.log("Last step reached");
        }
    }

    function prevStep() {
        console.log("Previous clicked");
        if (currentStep > 0) {
            currentStep--;
            showStep(currentStep);
            updateVisibility();
        }
    }

    nextButtons.forEach(b => b.addEventListener('click', nextStep));
    prevButtons.forEach(b => b.addEventListener('click', prevStep));

    // Conditional visibility logic
    const category   = document.getElementById('category');
    const nationality = document.getElementById('nationality');
    const firmType    = document.getElementById('firmType');

    function updateVisibility() {
        console.log("Updating conditional visibility");
        if (!category) return;

        const isFirm  = category.value === 'FIRM';
        const isLocal = nationality && nationality.value === 'LOCAL';

        const indSection = document.getElementById('individualIdSection');
        const firmSect   = document.getElementById('firmSection');

        if (indSection) indSection.style.display = isFirm ? 'none' : 'block';
        if (firmSect)   firmSect.style.display   = isFirm ? 'block' : 'none';

        if (!isFirm) {
            const nin      = document.getElementById('ninField');
            const passport = document.getElementById('passportField');
            const country  = document.getElementById('countryOfOriginField');

            if (nin)      nin.style.display      = isLocal ? 'block' : 'none';
            if (passport) passport.style.display = isLocal ? 'none' : 'block';
            if (country)  country.style.display  = isLocal ? 'none' : 'block';
        }

        if (isFirm && firmType) {
            const foreignNote = document.getElementById('foreignFirmDetails');
            if (foreignNote) {
                foreignNote.style.display = (firmType.value === 'FOREIGN') ? 'block' : 'none';
            }
        }
    }

    if (category)   category.addEventListener('change', updateVisibility);
    if (nationality) nationality.addEventListener('change', updateVisibility);
    if (firmType)   firmType.addEventListener('change', updateVisibility);

    // Initialize
    showStep(currentStep);
    updateVisibility();
});
/**
 * SmartGrocery Login Module JavaScript
 * Handles Numpad Keypad, Keyboard input, PIN bullet rendering, and AJAX authentication.
 */

document.addEventListener('DOMContentLoaded', function () {
    let currentPin = '';
    const MAX_PIN_LENGTH = 4;
    let isSubmitting = false;

    // DOM Elements
    const numpadButtons = document.querySelectorAll('.numpad-btn');
    const pinDots = [
        document.getElementById('dot-0'),
        document.getElementById('dot-1'),
        document.getElementById('dot-2'),
        document.getElementById('dot-3')
    ];
    const statusAlert = document.getElementById('statusAlert');
    const btnLoginSubmit = document.getElementById('btnLoginSubmit');
    const userChips = document.querySelectorAll('.user-chip');

    // Update User Profile Chip Selection
    userChips.forEach(chip => {
        chip.addEventListener('click', function () {
            userChips.forEach(c => c.classList.remove('active'));
            this.classList.add('active');
            const userName = this.getAttribute('data-name');
            if (userName && userName !== 'Select User') {
                showAlert(`Selected user: ${userName}. Enter 4-digit PIN.`, 'info');
            } else {
                showAlert('Enter 4-digit Security PIN to log in.', 'info');
            }
        });
    });

    // Handle Numpad Button Clicks
    numpadButtons.forEach(button => {
        button.addEventListener('click', function (e) {
            e.preventDefault();
            if (isSubmitting) return;

            const key = this.getAttribute('data-key');
            const action = this.getAttribute('data-action');

            if (key !== null) {
                appendDigit(key);
            } else if (action === 'clear') {
                clearPin();
            } else if (action === 'backspace') {
                deleteDigit();
            }
        });
    });

    // Handle Physical Keyboard Numpad / Digits Input
    document.addEventListener('keydown', function (e) {
        if (isSubmitting) return;

        if (e.key >= '0' && e.key <= '9') {
            appendDigit(e.key);
        } else if (e.key === 'Backspace') {
            deleteDigit();
        } else if (e.key === 'Escape' || e.key === 'Delete') {
            clearPin();
        } else if (e.key === 'Enter') {
            if (currentPin.length === MAX_PIN_LENGTH) {
                submitLogin();
            }
        }
    });

    // Explicit Submit Button Event
    if (btnLoginSubmit) {
        btnLoginSubmit.addEventListener('click', function () {
            if (currentPin.length === MAX_PIN_LENGTH && !isSubmitting) {
                submitLogin();
            }
        });
    }

    // Append Digit to PIN
    function appendDigit(digit) {
        if (currentPin.length < MAX_PIN_LENGTH) {
            currentPin += digit;
            updatePinDots();

            if (currentPin.length === MAX_PIN_LENGTH) {
                submitLogin();
            }
        }
    }

    // Delete Last Digit
    function deleteDigit() {
        if (currentPin.length > 0) {
            currentPin = currentPin.slice(0, -1);
            updatePinDots();
        }
    }

    // Clear PIN
    function clearPin() {
        currentPin = '';
        updatePinDots();
        showAlert('PIN cleared. Enter your 4-digit PIN.', 'info');
    }

    // Update UI PIN Dot Bullets
    function updatePinDots() {
        pinDots.forEach((dot, index) => {
            if (dot) {
                if (index < currentPin.length) {
                    dot.classList.add('filled');
                } else {
                    dot.classList.remove('filled');
                }
            }
        });

        if (btnLoginSubmit) {
            btnLoginSubmit.disabled = (currentPin.length !== MAX_PIN_LENGTH);
        }
    }

    // Show Alert Message Box
    function showAlert(message, type = 'info') {
        if (!statusAlert) return;

        let alertClass = 'alert-info';
        let iconClass = 'bi-info-circle';

        if (type === 'danger' || type === 'error') {
            alertClass = 'alert-danger';
            iconClass = 'bi-exclamation-triangle-fill';
        } else if (type === 'success') {
            alertClass = 'alert-success';
            iconClass = 'bi-check-circle-fill';
        }

        statusAlert.innerHTML = `
            <div class="alert ${alertClass} py-2 px-3 m-0 small d-flex align-items-center justify-content-center" role="alert">
                <i class="bi ${iconClass} me-2"></i> ${escapeHtml(message)}
            </div>
        `;
    }

    // Submit PIN to Backend via AJAX Fetch
    function submitLogin() {
        if (currentPin.length !== MAX_PIN_LENGTH || isSubmitting) return;

        isSubmitting = true;
        showAlert('Verifying 4-digit PIN...', 'info');

        fetch('/api/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                pin: currentPin
            })
        })
        .then(response => response.json().then(data => ({ status: response.status, body: data })))
        .then(result => {
            if (result.status === 200 && result.body.success) {
                showAlert(result.body.message || 'Login successful!', 'success');
                // Redirect on successful authentication
                setTimeout(() => {
                    window.location.href = result.body.redirect_url || '/dashboard';
                }, 400);
            } else {
                isSubmitting = false;
                currentPin = '';
                updatePinDots();
                showAlert(result.body.message || 'Incorrect PIN. Please try again.', 'danger');
            }
        })
        .catch(error => {
            isSubmitting = false;
            currentPin = '';
            updatePinDots();
            console.error('Login request error:', error);
            showAlert('Network or connection error. Please try again.', 'danger');
        });
    }

    // HTML Escaping Utility
    function escapeHtml(str) {
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;');
    }
});

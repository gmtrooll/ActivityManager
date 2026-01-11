/**
 * Validare in timp real pentru formularele ActivityManager
 * Valideaza campurile in timp ce utilizatorul scrie
 * @author Madar Gabriel
 * @version 10 Decembrie 2025
 */

document.addEventListener('DOMContentLoaded', function () {

    // Reguli de validare cu mesaje specifice
    const validationRules = {
        // Registration form
        firstName: {
            required: true,
            minLength: 2,
            maxLength: 50,
            pattern: /^[a-zA-ZăâîșțĂÂÎȘȚ\s\-]+$/,
            messages: {
                required: 'Prenumele este obligatoriu',
                minLength: 'Prenumele trebuie să aibă cel puțin 2 caractere',
                maxLength: 'Prenumele nu poate depăși 50 caractere',
                pattern: 'Prenumele poate conține doar litere, spații și cratime (fără cifre sau caractere speciale)'
            }
        },
        lastName: {
            required: true,
            minLength: 2,
            maxLength: 50,
            pattern: /^[a-zA-ZăâîșțĂÂÎȘȚ\s\-]+$/,
            messages: {
                required: 'Numele este obligatoriu',
                minLength: 'Numele trebuie să aibă cel puțin 2 caractere',
                maxLength: 'Numele nu poate depăși 50 caractere',
                pattern: 'Numele poate conține doar litere, spații și cratime (fără cifre sau caractere speciale)'
            }
        },
        email: {
            required: true,
            pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
            messages: {
                required: 'Email-ul este obligatoriu',
                pattern: 'Formatul email-ului nu este valid (exemplu: nume@domeniu.com)'
            }
        },
        password: {
            required: true,
            minLength: 6,
            messages: {
                required: 'Parola este obligatorie',
                minLength: 'Parola trebuie să aibă cel puțin 6 caractere'
            }
        },
        username: {
            required: true,
            pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
            messages: {
                required: 'Email-ul este obligatoriu pentru autentificare',
                pattern: 'Introduceți o adresă de email validă'
            }
        },
        // Activity form
        title: {
            required: true,
            minLength: 3,
            maxLength: 200,
            messages: {
                required: 'Titlul activității este obligatoriu',
                minLength: 'Titlul trebuie să aibă cel puțin 3 caractere',
                maxLength: 'Titlul nu poate depăși 200 caractere'
            }
        },
        category: {
            required: true,
            messages: {
                required: 'Selectați o categorie pentru activitate'
            }
        },
        startDate: {
            required: true,
            messages: {
                required: 'Selectați data de început a activității'
            }
        },
        dueDate: {
            required: true,
            messages: {
                required: 'Selectați data limită pentru activitate'
            }
        }
    };

    /**
     * Valideaza un camp si returneaza toate mesajele de eroare
     */
    function validateField(field) {
        const name = field.id || field.name;
        const rules = validationRules[name];

        if (!rules) return [];

        const value = field.value.trim();
        const errors = [];

        // Check required
        if (rules.required && !value) {
            errors.push(rules.messages.required);
            return errors; // Return early if empty
        }

        if (value.length === 0) return errors;

        // Check minLength
        if (rules.minLength && value.length < rules.minLength) {
            errors.push(rules.messages.minLength + ' (acum: ' + value.length + ' caractere)');
        }

        // Check maxLength
        if (rules.maxLength && value.length > rules.maxLength) {
            errors.push(rules.messages.maxLength + ' (acum: ' + value.length + ' caractere)');
        }

        // Check pattern (regex)
        if (rules.pattern && !rules.pattern.test(value)) {
            errors.push(rules.messages.pattern);

            // Detalii specifice pentru prenume/nume
            if (name === 'firstName' || name === 'lastName') {
                const hasNumbers = /\d/.test(value);
                const hasSpecialChars = /[!@#$%^&*()_+=\[\]{};':"\\|,.<>\/?]/.test(value);

                if (hasNumbers) {
                    errors.push('→ Conține cifre care nu sunt permise');
                }
                if (hasSpecialChars && !hasNumbers) {
                    errors.push('→ Conține caractere speciale nepermise');
                } else if (hasSpecialChars && hasNumbers) {
                    errors.push('→ Conține și caractere speciale nepermise');
                }
            }
        }

        return errors;
    }

    /**
     * Valideaza datele (dueDate > startDate)
     */
    function validateDates() {
        const startDate = document.getElementById('startDate');
        const dueDate = document.getElementById('dueDate');

        if (!startDate || !dueDate) return [];

        if (startDate.value && dueDate.value) {
            const start = new Date(startDate.value);
            const due = new Date(dueDate.value);

            if (due <= start) {
                return ['Data scadentă trebuie să fie după data de start'];
            }
        }

        return [];
    }

    /**
     * Afiseaza erorile pentru un camp
     */
    function showErrors(field, errors) {
        // Adauga clasa is-invalid
        field.classList.add('is-invalid');
        field.classList.remove('is-valid');

        // Cauta sau creaza div-ul de eroare
        let errorDiv = field.parentElement.querySelector('.validation-feedback');
        if (!errorDiv) {
            errorDiv = document.createElement('div');
            errorDiv.className = 'validation-feedback invalid-feedback';
            errorDiv.style.display = 'block';
            field.parentElement.appendChild(errorDiv);
        }

        // Afiseaza toate erorile
        errorDiv.innerHTML = errors.map(e => '<div>' + e + '</div>').join('');
        errorDiv.style.display = 'block';
    }

    /**
     * Sterge eroarea pentru un camp
     */
    function clearError(field) {
        field.classList.remove('is-invalid');
        field.classList.add('is-valid');

        const errorDiv = field.parentElement.querySelector('.validation-feedback');
        if (errorDiv) {
            errorDiv.style.display = 'none';
            errorDiv.innerHTML = '';
        }
    }

    /**
     * Marcheaza campul ca neutru (fara validare)
     */
    function resetField(field) {
        field.classList.remove('is-invalid');
        field.classList.remove('is-valid');

        const errorDiv = field.parentElement.querySelector('.validation-feedback');
        if (errorDiv) {
            errorDiv.style.display = 'none';
        }
    }

    /**
     * Handler pentru validare in timp real (la fiecare tasta)
     */
    function handleInput(event) {
        const field = event.target;
        const value = field.value.trim();

        // Daca campul e gol si nu a fost niciodata validat, nu arata erori
        if (value.length === 0 && !field.dataset.touched) {
            resetField(field);
            return;
        }

        // Marcam campul ca "atins"
        field.dataset.touched = 'true';

        const errors = validateField(field);

        if (errors.length > 0) {
            showErrors(field, errors);
        } else {
            clearError(field);
        }

        // Validare speciala pentru date
        if (field.id === 'startDate' || field.id === 'dueDate') {
            const dateErrors = validateDates();
            const dueDateField = document.getElementById('dueDate');
            if (dateErrors.length > 0 && dueDateField) {
                showErrors(dueDateField, dateErrors);
            } else if (dueDateField && dueDateField.value) {
                clearError(dueDateField);
            }
        }
    }

    /**
     * Handler pentru blur - marcheaza campul ca touched
     */
    function handleBlur(event) {
        const field = event.target;
        field.dataset.touched = 'true';

        // Forteaza validarea la blur
        handleInput(event);
    }

    // Ataseaza event listeners la toate campurile din formulare
    const forms = document.querySelectorAll('form');
    forms.forEach(function (form) {
        const inputs = form.querySelectorAll('input, select, textarea');

        inputs.forEach(function (input) {
            // Validare in timp real la fiecare tasta
            input.addEventListener('input', handleInput);
            input.addEventListener('change', handleInput);

            // Marcheaza ca touched la blur
            input.addEventListener('blur', handleBlur);
        });
    });

    // Validare la submit pentru a arata toate erorile
    forms.forEach(function (form) {
        form.addEventListener('submit', function (event) {
            let hasErrors = false;
            const inputs = form.querySelectorAll('input, select, textarea');

            inputs.forEach(function (input) {
                input.dataset.touched = 'true';
                const errors = validateField(input);
                if (errors.length > 0) {
                    showErrors(input, errors);
                    hasErrors = true;
                }
            });

            // Verifica si datele
            const dateErrors = validateDates();
            if (dateErrors.length > 0) {
                const dueDateField = document.getElementById('dueDate');
                if (dueDateField) {
                    showErrors(dueDateField, dateErrors);
                    hasErrors = true;
                }
            }
        });
    });

    console.log('Real-time validation v2 initialized');
});

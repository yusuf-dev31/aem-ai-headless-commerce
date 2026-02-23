(function () {
    'use strict';

    function getCsrfToken() {
        return fetch('/libs/granite/csrf/token.json', { credentials: 'same-origin' })
            .then(function (response) {
                if (!response.ok) {
                    throw new Error('CSRF token request failed: ' + response.status);
                }
                return response.json();
            })
            .then(function (data) {
                return data && data.token ? data.token : '';
            });
    }

    function postGenerateAiWithPrompt(fragmentPath, prompt) {
        if (!fragmentPath) {
            return Promise.reject(new Error('Missing fragment path'));
        }

        return getCsrfToken().catch(function () {
            return '';
        }).then(function (token) {
            var headers = {
                'Content-Type': 'application/x-www-form-urlencoded'
            };
            if (token) {
                headers['CSRF-Token'] = token;
            }

            var body = 'fragmentPath=' + encodeURIComponent(fragmentPath);
            if (prompt) {
                body += '&prompt=' + encodeURIComponent(prompt);
            }

            return fetch('/bin/retailhub/generate-ai', {
                method: 'POST',
                headers: headers,
                body: body
            }).then(function (response) {
                return response.text().then(function (text) {
                    if (!response.ok) {
                        var message = text || ('Request failed: ' + response.status);
                        throw new Error(message);
                    }
                    return text;
                });
            });
        });
    }

    function getDialogFieldValue(dialog, selector) {
        var field = dialog.querySelector(selector);
        if (!field) {
            return '';
        }

        var adapter = window.Granite && window.Granite.$ ? window.Granite.$(field).adaptTo('foundation-field') : null;
        if (adapter && typeof adapter.getValue === 'function') {
            return adapter.getValue() || '';
        }

        if (typeof field.value !== 'undefined') {
            return field.value || '';
        }

        return field.getAttribute('value') || '';
    }

    function setDialogFieldValue(dialog, selector, value) {
        var field = dialog.querySelector(selector);
        if (!field) {
            return;
        }

        var adapter = window.Granite && window.Granite.$ ? window.Granite.$(field).adaptTo('foundation-field') : null;
        if (adapter && typeof adapter.setValue === 'function') {
            adapter.setValue(value || '');
            return;
        }

        if (typeof field.value !== 'undefined') {
            field.value = value || '';
            field.dispatchEvent(new Event('change'));
            return;
        }

        field.setAttribute('value', value || '');
    }

    function handleDialogGenerateClick(event) {
        var target = event.target;
        var button = target && target.closest ? target.closest('.productcard-dialog__generate') : null;
        if (!button) {
            return;
        }

        var dialog = button.closest('.cq-dialog');
        if (!dialog) {
            return;
        }

        event.preventDefault();

        var fragmentPath = getDialogFieldValue(dialog, '[name="./productFragmentPath"]');
        var prompt = getDialogFieldValue(dialog, '[name="./aiPrompt"]');

        if (!fragmentPath) {
            window.alert('Please select a Content Fragment first.');
            return;
        }

        postGenerateAiWithPrompt(fragmentPath, prompt)
            .then(function (text) {
                setDialogFieldValue(dialog, '[name="./aiDescriptionPreview"]', text);
                window.alert('AI Description Generated');
            })
            .catch(function (error) {
                window.console.error(error);
                window.alert('Failed to generate AI description: ' + error.message);
            });
    }

    document.addEventListener('click', handleDialogGenerateClick, false);
})();

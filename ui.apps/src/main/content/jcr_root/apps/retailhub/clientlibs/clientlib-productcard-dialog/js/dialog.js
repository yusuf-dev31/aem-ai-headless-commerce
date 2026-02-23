(function (document, $) {
    'use strict';

    var SELECTOR_BUTTON = '.productcard-dialog__generate';
    var SELECTOR_PATH = '[name="./productFragmentPath"]';
    var SELECTOR_PROMPT = '[name="./aiPrompt"]';
    var SELECTOR_PREVIEW = '[name="./aiDescriptionPreview"]';

    function getFieldValue(dialog, selector) {
        var field = dialog.querySelector(selector);
        if (!field) {
            return '';
        }

        var adapter = $(field).adaptTo('foundation-field');
        if (adapter && typeof adapter.getValue === 'function') {
            return adapter.getValue() || '';
        }

        if (typeof field.value !== 'undefined') {
            return field.value || '';
        }

        return field.getAttribute('value') || '';
    }

    function setFieldValue(dialog, selector, value) {
        var field = dialog.querySelector(selector);
        if (!field) {
            return;
        }

        var adapter = $(field).adaptTo('foundation-field');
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

    function postGenerateAi(fragmentPath, prompt) {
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

    function handleGenerateClick(event) {
        var button = event.target && event.target.closest(SELECTOR_BUTTON);
        if (!button) {
            return;
        }

        var dialog = button.closest('.cq-dialog');
        if (!dialog) {
            return;
        }

        event.preventDefault();

        var fragmentPath = getFieldValue(dialog, SELECTOR_PATH);
        var prompt = getFieldValue(dialog, SELECTOR_PROMPT);

        postGenerateAi(fragmentPath, prompt)
            .then(function (description) {
                setFieldValue(dialog, SELECTOR_PREVIEW, description);
                window.alert('AI Description Generated');
            })
            .catch(function (error) {
                window.console.error(error);
                window.alert('Failed to generate AI description: ' + error.message);
            });
    }

    function bindDialog(root) {
        var dialog = root.closest ? root.closest('.cq-dialog') : null;
        if (!dialog) {
            return;
        }

        dialog.addEventListener('click', handleGenerateClick, false);
    }

    $(document).on('foundation-contentloaded', function (event) {
        bindDialog(event.target);
    });
})(document, Granite.$);


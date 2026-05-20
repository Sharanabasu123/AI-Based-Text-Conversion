document.addEventListener('DOMContentLoaded', () => {
    const convertForm = document.getElementById('convertForm');
    const loaderContainer = document.getElementById('loaderContainer');
    const inputText = document.getElementById('inputText');
    const convertType = document.getElementById('convertType');
    const scriptLanguage = document.getElementById('scriptLanguage');
    const scriptLanguagePanel = document.getElementById('scriptLanguagePanel');
    const languageButtons = document.querySelectorAll('[data-script-language]');
    const formatCards = document.querySelectorAll('[data-open-converter]');
    const selectedFormatTitle = document.getElementById('selectedFormatTitle');
    const selectedConvertBtn = document.getElementById('selectedConvertBtn');
    const changeFormatBtn = document.getElementById('changeFormatBtn');
    const newConversionLink = document.getElementById('newConversionLink');

    const formatLabels = {
        pdf: {
            title: 'Your Text for PDF Conversion',
            button: 'Convert to PDF'
        },
        ppt: {
            title: 'Your Text for PPT Conversion',
            button: 'Convert to PPT'
        },
        script: {
            title: 'Your Text for Video Explanation',
            button: 'Generate Video Explanation'
        }
    };

    formatCards.forEach((button) => {
        button.addEventListener('click', () => {
            const selectedType = button.dataset.openConverter;
            const selectedLabel = formatLabels[selectedType] || formatLabels.pdf;

            if (convertType) {
                convertType.value = selectedType;
            }

            if (selectedFormatTitle) {
                selectedFormatTitle.textContent = selectedLabel.title;
            }

            if (selectedConvertBtn) {
                selectedConvertBtn.textContent = selectedLabel.button;
            }

            if (scriptLanguagePanel) {
                scriptLanguagePanel.classList.toggle('is-visible', selectedType === 'script');
            }

            formatCards.forEach((card) => {
                card.classList.toggle('active', card === button);
            });

            if (convertForm) {
                convertForm.classList.add('is-open');
                convertForm.scrollIntoView({ behavior: 'smooth', block: 'start' });
            }

            if (inputText) {
                inputText.focus();
            }
        });
    });

    if (changeFormatBtn && convertForm) {
        changeFormatBtn.addEventListener('click', () => {
            convertForm.classList.remove('is-open');
            formatCards.forEach((card) => card.classList.remove('active'));
            if (convertType) {
                convertType.value = '';
            }
            if (scriptLanguagePanel) {
                scriptLanguagePanel.classList.remove('is-visible');
            }
        });
    }

    if (newConversionLink) {
        newConversionLink.addEventListener('click', () => {
            if (convertForm) {
                convertForm.classList.remove('is-open');
            }
            formatCards.forEach((card) => card.classList.remove('active'));
            if (convertType) {
                convertType.value = '';
            }
        });
    }

    languageButtons.forEach((button) => {
        button.addEventListener('click', () => {
            if (scriptLanguage) {
                scriptLanguage.value = button.dataset.scriptLanguage;
            }

            languageButtons.forEach((choice) => {
                choice.classList.toggle('active', choice === button);
            });
        });
    });

    if (convertForm) {
        convertForm.addEventListener('submit', (event) => {
            if (!convertType || !convertType.value) {
                event.preventDefault();
                alert('Please select PDF, PPT, or Video Explanation first.');
                return;
            }

            if (!inputText || !inputText.value.trim()) {
                event.preventDefault();
                alert('Please enter source content before converting.');
                return;
            }

            formatCards.forEach((button) => {
                button.disabled = true;
            });

            if (selectedConvertBtn) {
                selectedConvertBtn.disabled = true;
            }

            if (loaderContainer) {
                loaderContainer.style.display = 'block';
            }
        });
    }

    // Animate counters on page load
    const animateCounters = () => {
        document.querySelectorAll('[data-counter]').forEach((counter) => {
            const target = parseInt(counter.getAttribute('data-counter'), 10) || 0;
            let current = 0;
            const steps = 30;
            const increment = target / steps;
            let stepCount = 0;

            const tick = () => {
                current += increment;
                stepCount++;
                if (stepCount >= steps) {
                    counter.textContent = String(target);
                    return;
                }
                counter.textContent = String(Math.floor(current));
                requestAnimationFrame(tick);
            };
            tick();
        });
    };

    // Run counter animation
    setTimeout(animateCounters, 300);
});

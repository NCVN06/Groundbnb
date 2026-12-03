/*
 * Mejoras progresivas del formulario de publicación de GroundBnB.
 * El formulario funciona igual sin este script; aquí solo se añade ayuda visual.
 */
(function () {
    "use strict";

    const form = document.querySelector("form.property-form");
    if (!form) {
        return;
    }

    // 1. Llevar el foco al primer campo con error tras un envío fallido.
    const firstError = form.querySelector(".field-error");
    if (firstError) {
        const container = firstError.closest(".field, .option-group");
        const control = container && container.querySelector("input:not([type=hidden]):not(:disabled), select:not(:disabled), textarea");
        if (control) {
            control.focus({ preventScroll: true });
            container.scrollIntoView({ behavior: "smooth", block: "center" });
        }
    }

    // 2. Contadores de caracteres para los campos de texto largo.
    form.querySelectorAll("[data-counter]").forEach(function (textarea) {
        const counter = document.getElementById(textarea.dataset.counter);
        if (!counter) {
            return;
        }
        const update = function () {
            const length = textarea.value.trim().length;
            counter.textContent = length === 1 ? "1 carácter" : length + " caracteres";
        };
        textarea.addEventListener("input", update);
        update();
    });

    // 3. Vista previa del precio con formato de moneda.
    const priceInput = document.getElementById("pricePerNight");
    const pricePreview = document.getElementById("pricePreview");
    if (priceInput && pricePreview) {
        const formatter = new Intl.NumberFormat("es-ES", { style: "currency", currency: "EUR" });
        const updatePrice = function () {
            const value = Number.parseFloat(priceInput.value);
            pricePreview.textContent = Number.isFinite(value) && value > 0
                ? "Los huéspedes verán: " + formatter.format(value) + " / noche"
                : "Introduce un precio mayor que 0.";
        };
        priceInput.addEventListener("input", updatePrice);
        updatePrice();
    }

    // 4. Evitar envíos duplicados y mostrar que se está procesando.
    form.addEventListener("submit", function () {
        const submit = form.querySelector("button[type=submit]");
        if (submit && form.checkValidity()) {
            submit.setAttribute("aria-busy", "true");
            submit.querySelector(".btn-label").textContent = "Publicando…";
        }
    });

    // 5. Resaltar en el índice lateral la sección visible.
    const stepLinks = Array.from(document.querySelectorAll(".steps a[href^='#']"));
    if (stepLinks.length && "IntersectionObserver" in window) {
        const observer = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (entry.isIntersecting) {
                    stepLinks.forEach(function (link) {
                        const current = link.getAttribute("href") === "#" + entry.target.id;
                        link.classList.toggle("is-current", current);
                        if (current) {
                            link.setAttribute("aria-current", "step");
                        } else {
                            link.removeAttribute("aria-current");
                        }
                    });
                }
            });
        }, { rootMargin: "-40% 0px -55% 0px" });
        stepLinks.forEach(function (link) {
            const section = document.querySelector(link.getAttribute("href"));
            if (section) {
                observer.observe(section);
            }
        });
    }
})();

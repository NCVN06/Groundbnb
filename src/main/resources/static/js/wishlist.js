/* Modal de acceso a la lista de deseos para visitantes sin sesión. */
(function () {
    "use strict";

    const dialog = document.getElementById("wishlistLoginDialog");
    if (!dialog) {
        return;
    }

    const loginLink = dialog.querySelector("[data-login-link]");
    const registerLink = dialog.querySelector("[data-register-link]");
    const closeButton = dialog.querySelector("[data-dialog-close]");

    document.querySelectorAll(".wishlist-login-trigger").forEach(function (trigger) {
        trigger.addEventListener("click", function () {
            const query = "?returnPropertyId=" + encodeURIComponent(trigger.dataset.propertyId);
            loginLink.href = dialog.dataset.loginUrl + query;
            registerLink.href = dialog.dataset.registerUrl + query;
            dialog.showModal();
        });
    });

    closeButton.addEventListener("click", function () {
        dialog.close();
    });

    dialog.addEventListener("click", function (event) {
        if (event.target === dialog) {
            dialog.close();
        }
    });
})();

document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll("form[data-search-form]").forEach((form) => {
        const minPrice = form.querySelector("#minPrice");
        const maxPrice = form.querySelector("#maxPrice");

        if (!minPrice || !maxPrice) return;

        const updatePriceRange = () => {
            maxPrice.min = minPrice.value || "0";
            const invalidRange = minPrice.value !== "" && maxPrice.value !== ""
                && Number(maxPrice.value) < Number(minPrice.value);
            maxPrice.setCustomValidity(invalidRange
                ? "El precio máximo no puede ser menor que el precio mínimo."
                : "");
        };

        minPrice.addEventListener("input", updatePriceRange);
        maxPrice.addEventListener("input", updatePriceRange);
        updatePriceRange();

        form.addEventListener("submit", (event) => {
            updatePriceRange();
            if (!form.checkValidity()) {
                event.preventDefault();
                form.reportValidity();
                return;
            }

            const resultsUrl = new URL(form.action, window.location.href);
            resultsUrl.hash = "results";
            form.action = resultsUrl.toString();
        });
    });
});

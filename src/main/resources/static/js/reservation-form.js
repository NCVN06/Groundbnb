document.addEventListener("DOMContentLoaded", async () => {
    const form = document.getElementById("reservationForm");
    if (!form) return;

    const checkIn = document.getElementById("checkIn");
    const checkOut = document.getElementById("checkOut");
    const checkInPicker = document.getElementById("checkInPicker");
    const checkOutPicker = document.getElementById("checkOutPicker");
    const calendar = document.getElementById("availabilityCalendar");
    const monthHeading = document.getElementById("calendarMonth");
    const dateError = document.getElementById("dateError");
    const submit = document.getElementById("reservationSubmit");
    const loading = document.getElementById("availabilityLoading");
    const reservedDates = new Set();
    const firstAvailableDate = new Date();
    firstAvailableDate.setHours(0, 0, 0, 0);
    firstAvailableDate.setDate(firstAvailableDate.getDate() + 1);
    const currentMonth = new Date(firstAvailableDate.getFullYear(), firstAvailableDate.getMonth(), 1);
    let displayedMonth = new Date(currentMonth);
    let choosing = "checkIn";

    const toKey = (date) => {
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, "0");
        const day = String(date.getDate()).padStart(2, "0");
        return `${year}-${month}-${day}`;
    };
    const fromKey = (value) => {
        const [year, month, day] = value.split("-").map(Number);
        return new Date(year, month - 1, day);
    };
    const showError = (message) => {
        dateError.textContent = message;
        dateError.hidden = !message;
    };
    const updateTriggers = () => {
        checkInPicker.textContent = checkIn.value ? fromKey(checkIn.value).toLocaleDateString("es-ES") : "Seleccionar fecha";
        checkOutPicker.textContent = checkOut.value ? fromKey(checkOut.value).toLocaleDateString("es-ES") : "Seleccionar fecha";
        submit.disabled = !(checkIn.value && checkOut.value);
    };
    const rangeHasUnavailableDates = (start, end) => {
        for (let date = new Date(start); date < end; date.setDate(date.getDate() + 1)) {
            if (reservedDates.has(toKey(date))) return true;
        }
        return false;
    };

    const renderCalendar = () => {
        const year = displayedMonth.getFullYear();
        const month = displayedMonth.getMonth();
        monthHeading.textContent = displayedMonth.toLocaleDateString("es-ES", { month: "long", year: "numeric" });
        calendar.replaceChildren();
        const firstWeekday = (new Date(year, month, 1).getDay() + 6) % 7;
        const daysInMonth = new Date(year, month + 1, 0).getDate();
        for (let blank = 0; blank < firstWeekday; blank += 1) {
            const spacer = document.createElement("span");
            spacer.className = "calendar-spacer";
            calendar.append(spacer);
        }
        for (let day = 1; day <= daysInMonth; day += 1) {
            const date = new Date(year, month, day);
            const key = toKey(date);
            const button = document.createElement("button");
            button.type = "button";
            button.className = "calendar-day";
            button.textContent = String(day);
            button.setAttribute("aria-label", date.toLocaleDateString("es-ES", {
                weekday: "long", day: "numeric", month: "long", year: "numeric"
            }));
            const unavailable = reservedDates.has(key);
            button.disabled = date < firstAvailableDate || unavailable;
            if (unavailable) {
                button.classList.add("is-unavailable");
                button.setAttribute("aria-label", `${button.getAttribute("aria-label")}, no disponible`);
            }
            if (key === checkIn.value || key === checkOut.value) button.classList.add("is-selected");
            if (checkIn.value && checkOut.value && key > checkIn.value && key < checkOut.value) {
                button.classList.add("is-in-range");
            }
            button.addEventListener("click", () => {
                showError("");
                if (choosing === "checkIn" || !checkIn.value) {
                    checkIn.value = key;
                    checkOut.value = "";
                    choosing = "checkOut";
                } else if (key <= checkIn.value) {
                    showError("La fecha de salida debe ser posterior a la fecha de entrada.");
                    return;
                } else if (rangeHasUnavailableDates(fromKey(checkIn.value), date)) {
                    showError("El periodo seleccionado incluye fechas ya reservadas.");
                    return;
                } else {
                    checkOut.value = key;
                    choosing = "checkIn";
                }
                updateTriggers();
                renderCalendar();
            });
            calendar.append(button);
        }
        document.getElementById("previousMonth").disabled = displayedMonth <= currentMonth;
    };

    try {
        const response = await fetch(form.dataset.unavailableUrl, { headers: { Accept: "application/json" } });
        if (!response.ok) throw new Error("availability request failed");
        (await response.json()).forEach((date) => reservedDates.add(date));
        loading.hidden = true;
        submit.disabled = true;
        renderCalendar();
        updateTriggers();
    } catch (error) {
        loading.textContent = "No se pudo cargar la disponibilidad. Recarga la página para volver a intentarlo.";
        submit.disabled = true;
        return;
    }

    checkInPicker.addEventListener("click", () => { choosing = "checkIn"; });
    checkOutPicker.addEventListener("click", () => { choosing = "checkOut"; });
    document.getElementById("previousMonth").addEventListener("click", () => {
        displayedMonth = new Date(displayedMonth.getFullYear(), displayedMonth.getMonth() - 1, 1);
        renderCalendar();
    });
    document.getElementById("nextMonth").addEventListener("click", () => {
        displayedMonth = new Date(displayedMonth.getFullYear(), displayedMonth.getMonth() + 1, 1);
        renderCalendar();
    });
    form.addEventListener("submit", (event) => {
        if (!checkIn.value || !checkOut.value) {
            event.preventDefault();
            showError("Selecciona las fechas de entrada y salida.");
        }
    });
});

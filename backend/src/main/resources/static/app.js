const openingForm = document.querySelector("#opening-balance-form");
const openingAmount = document.querySelector("#opening-amount");
const openingDate = document.querySelector("#opening-date");
const openingMessage = document.querySelector("#opening-message");
const recurringForm = document.querySelector("#recurring-form");
const recurringId = document.querySelector("#recurring-id");
const recurringMessage = document.querySelector("#recurring-message");
const recurringList = document.querySelector("#recurring-list");
const recurringSubmit = document.querySelector("#recurring-submit");
const recurringCancel = document.querySelector("#recurring-cancel");
const overviewPeriod = document.querySelector("#overview-period");
const overviewMessage = document.querySelector("#overview-message");
const plannedList = document.querySelector("#planned-list");
const transactionForm = document.querySelector("#transaction-form");
const transactionId = document.querySelector("#transaction-id");
const transactionMessage = document.querySelector("#transaction-message");
const transactionList = document.querySelector("#transaction-list");
const transactionSubmit = document.querySelector("#transaction-submit");
const transactionCancel = document.querySelector("#transaction-cancel");
const transactionType = document.querySelector("#transaction-type");
const transactionCategory = document.querySelector("#transaction-category");
const recurringType = document.querySelector("#recurring-type");
const recurringCategory = document.querySelector("#recurring-category");
const overdueSection = document.querySelector("#overdue-section");
const overdueList = document.querySelector("#overdue-list");
const savingsStatus = document.querySelector("#savings-status");
const savingsForm = document.querySelector("#savings-form");
const savingsId = document.querySelector("#savings-id");
const savingsMessage = document.querySelector("#savings-message");
const savingsList = document.querySelector("#savings-list");
const savingsSubmit = document.querySelector("#savings-submit");
const savingsCancel = document.querySelector("#savings-cancel");
const balanceValue = document.querySelector("#balance-value");
const balanceNote = document.querySelector("#balance-note");
const balanceHistoryCard = document.querySelector("#balance-history-card");
const balanceHistory = document.querySelector("#balance-history");
const trendChart = document.querySelector("#trend-chart");
const trendMeta = document.querySelector("#trend-meta");
const recentList = document.querySelector("#recent-list");
const categoryChart = document.querySelector("#category-chart");
const goalSummary = document.querySelector("#goal-summary");
let categories = { expense: [], income: [] };

const today = new Date();
const localDate = [
    today.getFullYear(),
    String(today.getMonth() + 1).padStart(2, "0"),
    String(today.getDate()).padStart(2, "0")
].join("-");
openingDate.value = localDate;
document.querySelector("#recurring-date").value = localDate;
document.querySelector("#transaction-date").value = localDate;

const currency = new Intl.NumberFormat("de-DE", { style: "currency", currency: "EUR" });
const dateFormat = new Intl.DateTimeFormat("de-DE", { day: "2-digit", month: "2-digit", year: "numeric" });
const monthFormat = new Intl.DateTimeFormat("de-DE", { month: "long", year: "numeric" });

// "2026-12-24" -> "24.12.2026" (parsed as local date, not UTC).
function formatDate(isoDate) {
    if (!isoDate) return "";
    const [year, month, day] = isoDate.split("-").map(Number);
    return dateFormat.format(new Date(year, month - 1, day));
}

// "2026-12" or "2026-12-24" -> "Dezember 2026".
function formatMonth(isoDate) {
    const [year, month] = isoDate.split("-").map(Number);
    return monthFormat.format(new Date(year, month - 1, 1));
}

// ---------- Period picker ----------
// Month, several months, a year or any range of days. Selects instead of
// <input type="month">, which Safari and Firefox on desktop do not support.
// The chosen period is kept in the hidden field #overview-period as
// "YYYY-MM-DD/YYYY-MM-DD"; a "change" event tells the rest of the page.
// The period only filters what is shown: the balance is always calculated
// continuously from the opening balance on the server.
const periodMode = document.querySelector("#period-mode");
const monthSelect = document.querySelector("#month-select");
const yearSelect = document.querySelector("#year-select");
const monthSelectTo = document.querySelector("#month-select-to");
const yearSelectTo = document.querySelector("#year-select-to");
const yearOnlySelect = document.querySelector("#year-only-select");
const periodFrom = document.querySelector("#period-from");
const periodTo = document.querySelector("#period-to");
const periodError = document.querySelector("#period-error");
const periodPrev = document.querySelector("#month-prev");
const periodNext = document.querySelector("#month-next");
const monthNames = Array.from({ length: 12 }, (_, index) =>
    new Intl.DateTimeFormat("de-DE", { month: "long" }).format(new Date(2000, index, 1)));
const arrowLabels = {
    month: ["Vorheriger Monat", "Nächster Monat"],
    months: ["Vorheriger Zeitraum", "Nächster Zeitraum"],
    year: ["Vorheriges Jahr", "Nächstes Jahr"]
};

let period = { mode: "month", from: "", to: "" };

[monthSelect, monthSelectTo].forEach((select) => monthNames.forEach((name, index) => {
    select.append(new Option(name, String(index + 1).padStart(2, "0")));
}));

function ensureYearOption(select, year) {
    if ([...select.options].some((option) => option.value === String(year))) return;
    const next = [...select.options].find((existing) => Number(existing.value) > year);
    select.insertBefore(new Option(String(year), String(year)), next ?? null);
}

[yearSelect, yearSelectTo, yearOnlySelect].forEach((select) => {
    for (let year = today.getFullYear() - 3; year <= today.getFullYear() + 3; year++) ensureYearOption(select, year);
});

// Date -> "YYYY-MM-DD" in local time.
function isoDate(date) {
    return [
        date.getFullYear(),
        String(date.getMonth() + 1).padStart(2, "0"),
        String(date.getDate()).padStart(2, "0")
    ].join("-");
}

// First and last day of a month; month 13 or 0 roll over into the next or previous year.
const firstOfMonth = (year, month) => new Date(year, month - 1, 1);
const lastOfMonth = (year, month) => new Date(year, month, 0);
const yearMonthOf = (iso) => iso.split("-").slice(0, 2).map(Number);

function setYearMonth(month, year, iso) {
    const [y, m] = iso.split("-");
    ensureYearOption(year, Number(y));
    year.value = y;
    month.value = m;
}

function syncPeriodControls() {
    periodMode.value = period.mode;
    document.querySelectorAll(".period-part").forEach((part) => {
        part.hidden = !part.dataset.modes.split(" ").includes(period.mode);
    });
    const labels = arrowLabels[period.mode];
    periodPrev.hidden = !labels;
    periodNext.hidden = !labels;
    if (labels) {
        periodPrev.setAttribute("aria-label", labels[0]);
        periodNext.setAttribute("aria-label", labels[1]);
    }
    monthSelect.setAttribute("aria-label", period.mode === "months" ? "Von Monat" : "Monat");
    yearSelect.setAttribute("aria-label", period.mode === "months" ? "Von Jahr" : "Jahr");
    setYearMonth(monthSelect, yearSelect, period.from);
    setYearMonth(monthSelectTo, yearSelectTo, period.to);
    ensureYearOption(yearOnlySelect, Number(period.from.slice(0, 4)));
    yearOnlySelect.value = period.from.slice(0, 4);
    periodFrom.value = period.from;
    periodTo.value = period.to;
    periodError.hidden = true;
    document.querySelectorAll(".period-name").forEach((element) => {
        element.textContent = period.mode === "month" ? "ausgewählten Monat" : "ausgewählten Zeitraum";
    });
}

function setPeriod(mode, from, to) {
    period = { mode, from: isoDate(from), to: isoDate(to) };
    overviewPeriod.value = `${period.from}/${period.to}`;
    syncPeriodControls();
    overviewPeriod.dispatchEvent(new Event("change"));
}

function setMonth(year, month) {
    setPeriod("month", firstOfMonth(year, month), lastOfMonth(year, month));
}

// "Dezember 2026", "Jahr 2026", "Januar 2026 – März 2026" or "14.02.2026 – 02.03.2026".
function periodLabel() {
    if (period.mode === "month") return formatMonth(period.from);
    if (period.mode === "year") return `Jahr ${period.from.slice(0, 4)}`;
    if (period.mode === "months") return `${formatMonth(period.from)} – ${formatMonth(period.to)}`;
    return `${formatDate(period.from)} – ${formatDate(period.to)}`;
}

// "diesen Monat" or "diesen Zeitraum", for messages.
function periodThis() {
    return period.mode === "month" ? "diesen Monat" : "diesen Zeitraum";
}

function periodQuery() {
    return `from=${encodeURIComponent(period.from)}&to=${encodeURIComponent(period.to)}`;
}

periodMode.addEventListener("change", () => {
    const [fromYear, fromMonth] = yearMonthOf(period.from);
    const [toYear, toMonth] = yearMonthOf(period.to);
    if (periodMode.value === "month") {
        setMonth(fromYear, fromMonth);
    } else if (periodMode.value === "months") {
        // Start with the last three months up to the selected one.
        const sameMonth = fromYear === toYear && fromMonth === toMonth;
        setPeriod(
            "months",
            sameMonth ? firstOfMonth(fromYear, fromMonth - 2) : firstOfMonth(fromYear, fromMonth),
            lastOfMonth(toYear, toMonth)
        );
    } else if (periodMode.value === "year") {
        setPeriod("year", firstOfMonth(fromYear, 1), lastOfMonth(fromYear, 12));
    } else {
        setPeriod("custom", new Date(`${period.from}T00:00`), new Date(`${period.to}T00:00`));
    }
});

function onFromMonthChange() {
    const year = Number(yearSelect.value);
    const month = Number(monthSelect.value);
    if (period.mode === "month") {
        setMonth(year, month);
        return;
    }
    // Several months: keep the end, unless it would lie before the start.
    const from = firstOfMonth(year, month);
    const to = isoDate(from) > period.to ? lastOfMonth(year, month) : new Date(`${period.to}T00:00`);
    setPeriod("months", from, to);
}

function onToMonthChange() {
    const to = lastOfMonth(Number(yearSelectTo.value), Number(monthSelectTo.value));
    const from = isoDate(to) < period.from
        ? firstOfMonth(Number(yearSelectTo.value), Number(monthSelectTo.value))
        : new Date(`${period.from}T00:00`);
    setPeriod("months", from, to);
}

function onCustomChange() {
    if (!periodFrom.value || !periodTo.value) return;
    if (periodTo.value < periodFrom.value) {
        periodError.textContent = "Das Enddatum darf nicht vor dem Startdatum liegen.";
        periodError.hidden = false;
        return;
    }
    setPeriod("custom", new Date(`${periodFrom.value}T00:00`), new Date(`${periodTo.value}T00:00`));
}

// Arrows move a month, a year, or several months by their own length.
function shiftPeriod(step) {
    const [fromYear, fromMonth] = yearMonthOf(period.from);
    const [toYear, toMonth] = yearMonthOf(period.to);
    if (period.mode === "month") {
        setMonth(fromYear, fromMonth + step);
    } else if (period.mode === "year") {
        setPeriod("year", firstOfMonth(fromYear + step, 1), lastOfMonth(fromYear + step, 12));
    } else if (period.mode === "months") {
        const length = (toYear - fromYear) * 12 + toMonth - fromMonth + 1;
        setPeriod(
            "months",
            firstOfMonth(fromYear, fromMonth + step * length),
            lastOfMonth(toYear, toMonth + step * length)
        );
    }
}

monthSelect.addEventListener("change", onFromMonthChange);
yearSelect.addEventListener("change", onFromMonthChange);
monthSelectTo.addEventListener("change", onToMonthChange);
yearSelectTo.addEventListener("change", onToMonthChange);
yearOnlySelect.addEventListener("change", () => {
    const year = Number(yearOnlySelect.value);
    setPeriod("year", firstOfMonth(year, 1), lastOfMonth(year, 12));
});
periodFrom.addEventListener("change", onCustomChange);
periodTo.addEventListener("change", onCustomChange);
periodPrev.addEventListener("click", () => shiftPeriod(-1));
periodNext.addEventListener("click", () => shiftPeriod(1));

// Start with the current month, without loading yet (the page loads everything at the end).
period = {
    mode: "month",
    from: isoDate(firstOfMonth(today.getFullYear(), today.getMonth() + 1)),
    to: isoDate(lastOfMonth(today.getFullYear(), today.getMonth() + 1))
};
overviewPeriod.value = `${period.from}/${period.to}`;
syncPeriodControls();

// Creates an element with an optional class name and text.
function el(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text !== undefined) element.textContent = text;
    return element;
}

function emptyItem(text) {
    return el("li", "empty", text);
}

// Asks before deleting, in a dialog of the page instead of the browser's
// confirm() box. Resolves to true when the user clicked "Löschen".
const confirmDialogElement = document.querySelector("#confirm-dialog");
function confirmDialog(text) {
    document.querySelector("#confirm-text").textContent = text;
    return new Promise((resolve) => {
        confirmDialogElement.returnValue = "";
        confirmDialogElement.addEventListener("close", () => resolve(confirmDialogElement.returnValue === "yes"), { once: true });
        confirmDialogElement.showModal();
    });
}

// Short confirmation at the bottom of the screen ("Buchung gespeichert.").
const toast = document.querySelector("#toast");
let toastTimer = null;
function showToast(text) {
    toast.textContent = text;
    toast.hidden = false;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => { toast.hidden = true; }, 2600);
}

// Fixed colour and icon letter per category, so a category always looks the same.
const categoryColors = {
    Wohnen: "#257de0", Lebensmittel: "#f47230", Freizeit: "#00b894", "Mobilität": "#f2a600",
    Abos: "#ee7fac", Sonstiges: "#6a4ce2", Gehalt: "#00a3a3", Nebenjob: "#257de0",
    Stipendium: "#6a4ce2", Geschenk: "#ee7fac"
};
const fallbackColor = "#8a97a3";
function categoryColor(name) {
    return categoryColors[name] ?? fallbackColor;
}

// Round coloured badge with the first letter of the category.
function categoryBadge(category, type) {
    const name = category || (type === "INCOME" ? "Einnahme" : "Ausgabe");
    const badge = el("span", "badge", name.charAt(0).toUpperCase());
    badge.style.setProperty("--badge", category ? categoryColor(category) : (type === "INCOME" ? "#00a3a3" : fallbackColor));
    badge.setAttribute("aria-hidden", "true");
    return badge;
}

// Segmented buttons ("Ausgabe | Einnahme") that drive a hidden select.
function syncSegments() {
    document.querySelectorAll(".segmented").forEach((group) => {
        const select = document.querySelector(`#${group.dataset.for}`);
        group.querySelectorAll("button").forEach((button) => {
            button.setAttribute("aria-checked", String(button.dataset.value === select.value));
        });
    });
}
document.querySelectorAll(".segmented").forEach((group) => {
    const select = document.querySelector(`#${group.dataset.for}`);
    group.querySelectorAll("button").forEach((button) => {
        button.addEventListener("click", () => {
            if (select.value === button.dataset.value) return;
            select.value = button.dataset.value;
            select.dispatchEvent(new Event("change"));
            syncSegments();
        });
    });
});
syncSegments();

// ---------- Navigation between the sections ----------

const views = ["uebersicht", "buchungen", "wiederkehrend", "sparziele", "import"];

function showView() {
    const name = views.includes(location.hash.slice(1)) ? location.hash.slice(1) : "uebersicht";
    let active;
    views.forEach((view) => {
        const section = document.querySelector(`#view-${view}`);
        section.hidden = view !== name;
        if (view === name) active = section;
    });
    document.querySelectorAll(".nav-link").forEach((link) => {
        if (link.dataset.view === name) link.setAttribute("aria-current", "page");
        else link.removeAttribute("aria-current");
    });
    document.querySelector("#page-title").textContent = active.dataset.title;
    const hour = new Date().getHours();
    const greeting = hour < 11 ? "Guten Morgen" : hour < 18 ? "Hallo" : "Guten Abend";
    document.querySelector("#page-eyebrow").textContent = name === "uebersicht"
        ? `${greeting}! Hier ist dein Finanzüberblick.`
        : active.dataset.eyebrow;
    document.querySelector("#quick-add").hidden = name !== "uebersicht";
    document.title = `BudgetBuddy – ${active.dataset.title}`;
}

window.addEventListener("hashchange", () => {
    showView();
    document.querySelector("#content").focus({ preventScroll: true });
    window.scrollTo(0, 0);
});
document.querySelector("#quick-add").addEventListener("click", () => {
    setTimeout(() => document.querySelector("#transaction-amount").focus(), 50);
});
showView();

function showMessage(element, text, isError = false) {
    element.textContent = text;
    element.dataset.error = String(isError);
}

async function request(url, options) {
    const response = await fetch(url, options);
    const bodyText = await response.text();
    const body = bodyText ? JSON.parse(bodyText) : null;
    if (!response.ok) {
        const error = new Error(body?.detail ?? "Die Anfrage ist fehlgeschlagen.");
        error.fieldErrors = body?.errors ?? {};
        throw error;
    }
    return body;
}

// Shows each server validation message next to its field. Error elements
// follow the id pattern "<prefix>-<field>-error", e.g. "transaction-amount-error".
function showFieldErrors(form, prefix, fieldErrors) {
    clearFieldErrors(form);
    Object.entries(fieldErrors ?? {}).forEach(([field, text]) => {
        const element = document.querySelector(`#${prefix}-${field}-error`);
        if (!element) return;
        element.textContent = text;
        element.hidden = false;
        const input = document.querySelector(`[aria-describedby~="${element.id}"]`);
        input?.setAttribute("aria-invalid", "true");
    });
}

function clearFieldErrors(form) {
    form.querySelectorAll(".field-error").forEach((element) => {
        element.textContent = "";
        element.hidden = true;
    });
    form.querySelectorAll("[aria-invalid]").forEach((input) => input.removeAttribute("aria-invalid"));
}

// Checks the browser rules (required, min, step) before sending and shows each
// problem next to its field, like the messages that come from the server.
function checkForm(form, prefix, messageElement) {
    const errors = {};
    form.querySelectorAll("input[name], select[name]").forEach((input) => {
        if (!input.checkValidity()) errors[input.name] = validationText(input);
    });
    showFieldErrors(form, prefix, errors);
    const valid = Object.keys(errors).length === 0;
    if (!valid) showMessage(messageElement, "Bitte prüfe die markierten Eingaben.", true);
    return valid;
}

function validationText(input) {
    const validity = input.validity;
    if (validity.valueMissing) {
        return input.tagName === "SELECT" ? "Bitte wähle eine Option." : "Bitte fülle dieses Feld aus.";
    }
    if (validity.badInput) return "Bitte gib eine gültige Zahl ein.";
    if (validity.rangeUnderflow) return "Der Betrag muss größer als 0 sein.";
    if (validity.stepMismatch) return "Höchstens 2 Stellen nach dem Komma.";
    return input.validationMessage;
}

function typeLabel(type) {
    return type === "INCOME" ? "Einnahme" : "Ausgabe";
}

const openingSummary = document.querySelector("#opening-summary");
const openingToggle = document.querySelector("#opening-toggle");
const openingIntro = document.querySelector("#opening-intro");

// The form is open when no opening balance exists yet; afterwards it folds
// away behind "Startsaldo ändern" and the saved value is shown as text.
const openingPanel = document.querySelector("#opening-panel");
const openingPanelHeading = document.querySelector("#opening-panel-heading");

function setOpeningFormOpen(open) {
    openingPanel.hidden = !open;
    openingToggle.setAttribute("aria-expanded", String(open));
    openingToggle.textContent = open ? "Schließen" : "Ändern";
}

function resetOpeningForm() {
    openingForm.reset();
    clearFieldErrors(openingForm);
    openingDate.value = localDate;
}

let currentOpening = null;

async function loadOpeningBalance() {
    try {
        const balance = await request("/api/opening-balance");
        currentOpening = balance.amount === null ? null : balance;
        const hasBalance = balance.amount !== null;
        openingSummary.textContent = hasBalance
            ? `${currency.format(balance.amount)} ab ${formatDate(balance.effectiveDate)}`
            : "noch nicht festgelegt";
        openingToggle.hidden = !hasBalance;
        openingIntro.hidden = hasBalance;
        openingPanelHeading.textContent = hasBalance ? "Startsaldo ändern" : "Willkommen! Leg zuerst deinen Startsaldo fest";
        setOpeningFormOpen(!hasBalance);
    } catch (error) {
        showMessage(openingMessage, error.message, true);
    }
}

openingToggle.addEventListener("click", () => {
    const open = openingPanel.hidden;
    resetOpeningForm();
    showMessage(openingMessage, "");
    // Start from the saved values, so only what changes has to be typed.
    if (open && currentOpening) {
        openingAmount.value = currentOpening.amount;
        openingDate.value = currentOpening.effectiveDate;
    }
    setOpeningFormOpen(open);
    if (open) openingAmount.focus();
});

openingForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (!checkForm(openingForm, "opening", openingMessage)) return;

    try {
        await request("/api/opening-balance", {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                // Sent as text so that large amounts keep every digit.
                amount: openingAmount.value,
                effectiveDate: openingDate.value
            })
        });
        resetOpeningForm();
        showMessage(openingMessage, "");
        showToast("Dein Startsaldo wurde gespeichert.");
        await Promise.all([loadOpeningBalance(), loadOverview()]);
    } catch (error) {
        showFieldErrors(openingForm, "opening", error.fieldErrors);
        showMessage(openingMessage, error.message, true);
    }
});

const kpiIncome = document.querySelector("#kpi-income");
const kpiIncomeSub = document.querySelector("#kpi-income-sub");
const kpiExpenses = document.querySelector("#kpi-expenses");
const kpiExpensesSub = document.querySelector("#kpi-expenses-sub");
const kpiRate = document.querySelector("#kpi-rate");
const kpiRestSub = document.querySelector("#kpi-rest-sub");

// The three coloured cards next to the balance: income, expenses and the share
// of income that is left over (completed plus still planned in the period).
function renderKpis(overview) {
    const income = Number(overview.completedIncome) + Number(overview.plannedIncome);
    const expenses = Number(overview.completedExpenses) + Number(overview.plannedExpenses);
    kpiIncome.textContent = currency.format(income);
    kpiIncomeSub.textContent = Number(overview.plannedIncome) > 0
        ? `${currency.format(overview.completedIncome)} erhalten · ${currency.format(overview.plannedIncome)} geplant`
        : `${currency.format(overview.completedIncome)} erhalten`;
    kpiExpenses.textContent = currency.format(expenses);
    kpiExpensesSub.textContent = Number(overview.plannedExpenses) > 0
        ? `${currency.format(overview.completedExpenses)} bezahlt · ${currency.format(overview.plannedExpenses)} geplant`
        : `${currency.format(overview.completedExpenses)} bezahlt`;
    kpiRate.textContent = income > 0
        ? `${new Intl.NumberFormat("de-DE", { maximumFractionDigits: 1 }).format((Number(overview.plannedRemaining) / income) * 100)} %`
        : "–";
    kpiRestSub.textContent = `Geplant verbleibend: ${currency.format(overview.plannedRemaining)}`;
    kpiRate.closest(".kpi").classList.toggle("is-negative", Number(overview.plannedRemaining) < 0);
}

// Column chart: income and expenses per month, the selected months highlighted.
// Plain HTML columns with heights in percent, so it scales with the card.
const shortMonth = new Intl.DateTimeFormat("de-DE", { month: "short" });
const tooltip = el("div", "chart-tooltip");
tooltip.hidden = true;
document.body.append(tooltip);

function niceMax(value) {
    if (value <= 0) return 100;
    const power = 10 ** Math.floor(Math.log10(value));
    const step = [1, 2, 2.5, 5, 10].find((factor) => factor * power >= value / 4) * power;
    return Math.ceil(value / step) * step;
}

function renderTrendChart(rows, highlightFrom, highlightTo) {
    trendChart.replaceChildren();
    const hasValues = rows.some((row) => Number(row.income) > 0 || Number(row.expenses) > 0);
    if (!hasValues) {
        trendChart.append(el("p", "chart-empty", "Noch keine abgeschlossenen Buchungen in diesen Monaten."));
        return;
    }
    const max = niceMax(Math.max(...rows.map((row) => Math.max(Number(row.income), Number(row.expenses)))));
    const axis = el("div", "trend-axis");
    axis.setAttribute("aria-hidden", "true");
    [1, 0.5, 0].forEach((share) => axis.append(el("span", "", currency.format(max * share).replace(",00", ""))));
    const plot = el("div", "trend-plot");
    plot.setAttribute("role", "list");
    rows.forEach((row) => {
        const [year, month] = yearMonthOf(row.from);
        const name = monthFormat.format(new Date(year, month - 1, 1));
        const group = el("div", "trend-group");
        group.setAttribute("role", "listitem");
        group.tabIndex = 0;
        const label = `${name}: Einnahmen ${currency.format(row.income)}, Ausgaben ${currency.format(row.expenses)}`;
        group.setAttribute("aria-label", label);
        if (row.to < highlightFrom || row.from > highlightTo) group.classList.add("is-dim");
        const bars = el("div", "trend-bars");
        [["income", row.income], ["expense", row.expenses]].forEach(([kind, value]) => {
            const bar = el("span", `trend-bar ${kind}`);
            bar.style.height = `${(Number(value) / max) * 100}%`;
            bars.append(bar);
        });
        group.append(bars, el("span", "trend-label", shortMonth.format(new Date(year, month - 1, 1)).replace(".", "")));
        const show = () => {
            tooltip.replaceChildren(
                el("strong", "", name),
                el("span", "tt-income", `Einnahmen ${currency.format(row.income)}`),
                el("span", "tt-expense", `Ausgaben ${currency.format(row.expenses)}`),
                el("span", "", `Saldo ${currency.format(Number(row.income) - Number(row.expenses))}`)
            );
            tooltip.hidden = false;
            const box = group.getBoundingClientRect();
            const left = Math.min(window.innerWidth - tooltip.offsetWidth - 8, Math.max(8, box.left + box.width / 2 - tooltip.offsetWidth / 2));
            tooltip.style.left = `${left + window.scrollX}px`;
            tooltip.style.top = `${box.top + window.scrollY - tooltip.offsetHeight - 8}px`;
        };
        const hide = () => { tooltip.hidden = true; };
        group.addEventListener("mouseenter", show);
        group.addEventListener("focus", show);
        group.addEventListener("mouseleave", hide);
        group.addEventListener("blur", hide);
        plot.append(group);
    });
    trendChart.append(axis, plot);
}

// Rows for the column chart: the months of the period, or for a single month
// the five months before it as well. Loaded separately, the period stays as it is.
async function loadTrend(overview) {
    try {
        let rows = overview.months;
        if (rows.length < 3) {
            const [year, month] = yearMonthOf(period.to);
            const from = isoDate(firstOfMonth(year, month - 5));
            const wider = await request(`/api/overview?from=${from}&to=${encodeURIComponent(period.to)}`);
            rows = wider.months;
        }
        rows = rows.slice(-12);
        trendMeta.textContent = rows.length > 1
            ? `Abgeschlossene Buchungen von ${formatMonth(rows[0].from)} bis ${formatMonth(rows[rows.length - 1].from)}`
            : "Abgeschlossene Buchungen";
        renderTrendChart(rows, period.from, period.to);
    } catch {
        trendChart.replaceChildren(el("p", "chart-empty", "Der Verlauf konnte nicht geladen werden."));
    }
}

// Donut with one segment per expense category plus a list with amount and share.
function renderCategoryChart(transactions) {
    const totals = new Map();
    transactions
        .filter((transaction) => transaction.type === "EXPENSE")
        .forEach((transaction) => {
            const name = transaction.category || "Ohne Kategorie";
            totals.set(name, (totals.get(name) ?? 0) + Number(transaction.amount));
        });
    categoryChart.replaceChildren();
    if (totals.size === 0) {
        categoryChart.append(el("p", "chart-empty", `Noch keine einmaligen Ausgaben in ${period.mode === "month" ? "diesem Monat" : "diesem Zeitraum"}. Erfasse sie unter „Buchungen“.`));
        return;
    }
    const sorted = [...totals.entries()].sort((a, b) => b[1] - a[1]);
    const sum = sorted.reduce((total, [, value]) => total + value, 0);

    const svgNs = "http://www.w3.org/2000/svg";
    const svg = document.createElementNS(svgNs, "svg");
    svg.setAttribute("viewBox", "0 0 120 120");
    svg.setAttribute("class", "donut");
    svg.setAttribute("role", "img");
    svg.setAttribute("aria-label", `Ausgaben nach Kategorie, gesamt ${currency.format(sum)}`);
    const radius = 46;
    const circumference = 2 * Math.PI * radius;
    const gap = sorted.length > 1 ? 1.5 : 0;
    let offset = 0;
    sorted.forEach(([name, value]) => {
        const length = (value / sum) * circumference;
        const circle = document.createElementNS(svgNs, "circle");
        circle.setAttribute("cx", "60");
        circle.setAttribute("cy", "60");
        circle.setAttribute("r", String(radius));
        circle.setAttribute("stroke", categoryColor(name));
        circle.setAttribute("stroke-dasharray", `${Math.max(0, length - gap)} ${circumference}`);
        circle.setAttribute("stroke-dashoffset", String(-offset));
        const title = document.createElementNS(svgNs, "title");
        title.textContent = `${name}: ${currency.format(value)}`;
        circle.append(title);
        svg.append(circle);
        offset += length;
    });
    const center = el("div", "donut-center");
    center.append(el("strong", "", currency.format(sum)), el("span", "", "gesamt"));
    const donut = el("div", "donut-wrap");
    donut.append(svg, center);

    const list = el("ul", "category-list");
    sorted.forEach(([name, value]) => {
        const share = Math.round((value / sum) * 100);
        const item = el("li");
        const swatch = el("span", "swatch");
        swatch.style.background = categoryColor(name);
        const bar = el("span", "category-bar");
        const fill = el("span");
        fill.style.width = `${share}%`;
        fill.style.background = categoryColor(name);
        bar.append(fill);
        item.append(swatch, el("span", "category-name", name), el("span", "category-share", `${share} %`),
            el("strong", "category-amount", currency.format(value)), bar);
        list.append(item);
    });
    categoryChart.append(donut, list);
}

function itemMain(title, meta) {
    const main = el("div", "item-main");
    main.append(el("div", "item-title", title), el("div", "item-meta", meta));
    return main;
}

function amountElement(amount, type) {
    const isIncome = type === "INCOME";
    return el("span", `amount${isIncome ? " income" : ""}`, `${isIncome ? "+" : "−"} ${currency.format(amount)}`);
}

function renderOccurrences(list, occurrences, emptyText) {
    list.replaceChildren();
    if (occurrences.length === 0) {
        list.append(emptyItem(emptyText));
        return;
    }

    occurrences.forEach((occurrence) => {
        const row = el("li");
        row.append(
            categoryBadge(occurrence.category, occurrence.type),
            itemMain(occurrence.description, `${formatDate(occurrence.date)} · ${occurrence.category}`),
            amountElement(occurrence.amount, occurrence.type)
        );
        if (!occurrence.completable) {
            row.append(el("small", "hint", "Erst die frühere Fälligkeit abschließen"));
            list.append(row);
            return;
        }
        const button = document.createElement("button");
        button.type = "button";
        button.textContent = occurrence.type === "INCOME" ? "Erhalten" : "Bezahlt";
        button.title = occurrence.type === "INCOME" ? "Als erhalten markieren" : "Als bezahlt markieren";
        button.className = "btn btn-small btn-outline";
        button.addEventListener("click", async () => {
            button.disabled = true;
            try {
                await request(`/api/recurring-items/${occurrence.recurringItemId}/occurrences/${occurrence.date}/complete`, {
                    method: "POST"
                });
                showMessage(overviewMessage, "");
                showToast("Fälligkeit als abgeschlossen erfasst.");
                await Promise.all([loadOverview(), loadRecurringItems()]);
            } catch (error) {
                showMessage(overviewMessage, error.message, true);
                button.disabled = false;
            }
        });
        row.append(button);
        list.append(row);
    });
}


// Table with start and end balance per month, shown for periods longer than one month.
function renderBalanceHistory(months) {
    balanceHistory.replaceChildren();
    balanceHistoryCard.hidden = months.length < 2;
    if (months.length < 2) return;
    const money = (value) => (value === null ? "–" : currency.format(value));
    months.forEach((row) => {
        const tr = document.createElement("tr");
        const wholeMonth = row.from.endsWith("-01") && row.to === isoDate(lastOfMonth(...yearMonthOf(row.to)));
        const name = wholeMonth ? formatMonth(row.from) : `${formatDate(row.from)} – ${formatDate(row.to)}`;
        const cells = [
            [name, ""],
            [money(row.startBalance), "numeric"],
            [currency.format(row.income), "numeric"],
            [currency.format(row.expenses), "numeric"],
            [money(row.endBalance), "numeric strong"]
        ];
        cells.forEach(([text, className], index) => {
            const cell = document.createElement(index === 0 ? "th" : "td");
            if (index === 0) cell.scope = "row";
            if (className) cell.className = className;
            cell.textContent = text;
            tr.append(cell);
        });
        balanceHistory.append(tr);
    });
}

async function loadOverview() {
    if (!overviewPeriod.value) return;
    try {
        const overview = await request(`/api/overview?${periodQuery()}`);
        // The big number is always today's balance, whatever period is selected.
        if (!overview.hasOpeningBalance) {
            balanceValue.textContent = "–";
            balanceNote.textContent = "Noch kein Startsaldo festgelegt. Trag ihn gleich hier darunter ein.";
        } else if (overview.currentBalance === null) {
            balanceValue.textContent = "–";
            balanceNote.textContent = `Startsaldo gilt erst ab ${formatDate(overview.openingDate)}`;
        } else {
            balanceValue.textContent = currency.format(overview.currentBalance);
            balanceNote.textContent = Number(overview.openExpensesThisMonth) > 0
                ? `Noch offene Fixkosten diesen Monat: ${currency.format(overview.openExpensesThisMonth)}`
                : "";
        }
        renderBalanceHistory(overview.months);
        renderKpis(overview);
        loadTrend(overview);
        showMessage(
            overviewMessage,
            overview.hasMonthlyData
                ? ""
                : `Für ${periodThis()} gibt es noch keine passenden Buchungen oder geplanten Fälligkeiten.`
        );
        if (overview.savingsMonthlyNeeded !== null) {
            showMessage(
                savingsStatus,
                overview.savingsCovered
                    ? `Gut unterwegs: Was diesen Monat übrig bleibt, deckt die Sparrate für deine Ziele (${currency.format(overview.savingsMonthlyNeeded)} pro Monat).`
                    : `Achtung: Was diesen Monat übrig bleibt, reicht nicht für die Sparrate deiner Ziele (${currency.format(overview.savingsMonthlyNeeded)} pro Monat).`,
                !overview.savingsCovered
            );
            savingsStatus.hidden = false;
        } else {
            savingsStatus.hidden = true;
        }
        renderOccurrences(
            plannedList,
            overview.plannedOccurrences,
            `Für ${periodThis()} sind keine wiederkehrenden Fälligkeiten geplant.`
        );
        overdueSection.hidden = overview.overdueOccurrences.length === 0;
        renderOccurrences(overdueList, overview.overdueOccurrences, "");
    } catch (error) {
        showMessage(overviewMessage, error.message, true);
    }
}

// Fills a category dropdown with the fixed list for the given type.
// One-time income may have no category; recurring items always need one.
// A saved value that is not in the list (older entries) is kept as an option.
function fillCategorySelect(select, type, optional, value = "") {
    const isIncome = type === "INCOME";
    const options = isIncome ? categories.income : categories.expense;
    select.replaceChildren(new Option(optional ? "Keine Kategorie" : "Bitte wählen", ""));
    options.forEach((name) => select.append(new Option(name, name)));
    if (value && !options.includes(value)) select.append(new Option(value, value));
    select.value = value;
    select.required = !optional;
}

// Expenses need a category from the fixed list; income may have none.
function fillCategoryOptions() {
    fillCategorySelect(transactionCategory, transactionType.value, transactionType.value === "INCOME");
}

function fillRecurringCategoryOptions(value = "") {
    fillCategorySelect(recurringCategory, recurringType.value, false, value);
}

async function loadCategories() {
    try {
        categories = await request("/api/transactions/categories");
        fillCategoryOptions();
        fillRecurringCategoryOptions();
    } catch (error) {
        showMessage(transactionMessage, error.message, true);
    }
}

// ---------- Category suggestion (#7) ----------
// While the user types a description, the server suggests a category. The
// suggestion is marked as such and only fills the field while the user has not
// chosen a category by hand.
const transactionDescription = document.querySelector("#transaction-description");
const categorySuggestionHint = document.querySelector("#transaction-category-suggestion");
let categoryChosenByUser = false;
let suggestionTimer = null;

function clearCategorySuggestion() {
    categorySuggestionHint.hidden = true;
    categorySuggestionHint.textContent = "";
}

async function suggestTransactionCategory() {
    const description = transactionDescription.value.trim();
    if (categoryChosenByUser || description === "") {
        if (description === "" && !categoryChosenByUser) {
            transactionCategory.value = "";
            clearCategorySuggestion();
        }
        return;
    }
    try {
        const params = new URLSearchParams({ type: transactionType.value, description });
        const suggestion = await request(`/api/categories/suggestion?${params}`);
        if (categoryChosenByUser || transactionDescription.value.trim() !== description) return;
        transactionCategory.value = suggestion.category;
        categorySuggestionHint.textContent = suggestion.source === "LEARNED"
            ? `Vorschlag: „${suggestion.category}“, wie bei deiner letzten Buchung mit dieser Beschreibung. Du kannst ihn ändern.`
            : `Vorschlag: „${suggestion.category}“ anhand der Beschreibung. Du kannst ihn ändern.`;
        categorySuggestionHint.hidden = false;
    } catch {
        clearCategorySuggestion();
    }
}

transactionDescription.addEventListener("input", () => {
    clearTimeout(suggestionTimer);
    suggestionTimer = setTimeout(suggestTransactionCategory, 300);
});
transactionCategory.addEventListener("change", () => {
    categoryChosenByUser = transactionCategory.value !== "";
    clearCategorySuggestion();
});

transactionType.addEventListener("change", () => {
    fillCategoryOptions();
    categoryChosenByUser = false;
    clearCategorySuggestion();
    suggestTransactionCategory();
});
recurringType.addEventListener("change", () => fillRecurringCategoryOptions());

function editTransaction(transaction) {
    clearFieldErrors(transactionForm);
    transactionId.value = transaction.id;
    document.querySelector("#transaction-description").value = transaction.description;
    document.querySelector("#transaction-amount").value = transaction.amount;
    // Set the type first so that the matching category list is shown.
    transactionType.value = transaction.type;
    fillCategorySelect(transactionCategory, transaction.type, transaction.type === "INCOME", transaction.category || "");
    syncSegments();
    document.querySelector("#transaction-heading").textContent = "Buchung bearbeiten";
    categoryChosenByUser = true;
    clearCategorySuggestion();
    document.querySelector("#transaction-date").value = transaction.transactionDate;
    transactionSubmit.textContent = "Änderungen speichern";
    transactionCancel.hidden = false;
    transactionForm.scrollIntoView({ behavior: "smooth", block: "center" });
}

function resetTransactionForm() {
    transactionForm.reset();
    clearFieldErrors(transactionForm);
    fillCategoryOptions();
    categoryChosenByUser = false;
    clearCategorySuggestion();
    transactionId.value = "";
    document.querySelector("#transaction-date").value = localDate;
    transactionSubmit.textContent = "Buchung speichern";
    transactionCancel.hidden = true;
    syncSegments();
    document.querySelector("#transaction-heading").textContent = "Neue Buchung";
}

// Transactions of the period, kept for the filter chips and the search field.
let periodTransactions = [];
let transactionFilter = "ALL";
const transactionSearch = document.querySelector("#transaction-search");
const transactionCount = document.querySelector("#transaction-count");

function transactionRow(transaction, withActions) {
    const row = el("li");
    const title = transaction.description || transaction.category || "ohne Beschreibung";
    const meta = [formatDate(transaction.transactionDate), transaction.description ? transaction.category : ""]
        .filter((part) => part)
        .join(" · ");
    row.append(categoryBadge(transaction.category, transaction.type), itemMain(title, meta || typeLabel(transaction.type)),
        amountElement(transaction.amount, transaction.type));
    if (transaction.recurringItemId !== null) {
        row.querySelector(".item-title").append(" ", el("span", "tag", "wiederkehrend"));
    }
    if (!withActions) return row;
    const actions = el("div", "item-actions");
    if (transaction.recurringItemId !== null) {
        // A paid fixed cost belongs to its recurring item: undoing makes it open again.
        actions.append(makeButton("Rückgängig", () => undoOccurrence(transaction), "btn btn-small btn-danger"));
        row.append(actions);
        return row;
    }
    actions.append(makeButton("Bearbeiten", () => editTransaction(transaction)));
    actions.append(makeButton("Löschen", async () => {
        const name = transaction.description || transaction.category || "diese Buchung";
        if (!(await confirmDialog(`Möchtest du „${name}“ wirklich löschen?`))) return;
        try {
            await request(`/api/transactions/${transaction.id}`, { method: "DELETE" });
            showMessage(transactionMessage, "");
            showToast("Buchung gelöscht.");
            await Promise.all([loadTransactions(), loadOverview()]);
        } catch (error) {
            showMessage(transactionMessage, error.message, true);
        }
    }, "btn btn-small btn-danger"));
    row.append(actions);
    return row;
}

// Takes back "received" or "paid": the booking is removed and the fixed cost is open again.
async function undoOccurrence(transaction) {
    const what = transaction.type === "INCOME" ? "erhalten" : "bezahlt";
    if (!(await confirmDialog(`„${transaction.description}“ vom ${formatDate(transaction.occurrenceDate)} doch nicht ${what}? Die Fälligkeit ist dann wieder offen.`))) return;
    try {
        await request(`/api/recurring-items/${transaction.recurringItemId}/occurrences/${transaction.occurrenceDate}/complete`, {
            method: "DELETE"
        });
        showMessage(transactionMessage, "");
        showToast(`„${transaction.description}“ ist wieder offen.`);
        await Promise.all([loadTransactions(), loadOverview(), loadRecurringItems()]);
    } catch (error) {
        showMessage(transactionMessage, error.message, true);
    }
}

function renderTransactionList() {
    transactionList.replaceChildren();
    const query = transactionSearch.value.trim().toLowerCase();
    const shown = periodTransactions.filter((transaction) =>
        (transactionFilter === "ALL" || transaction.type === transactionFilter)
        && (query === "" || `${transaction.description} ${transaction.category}`.toLowerCase().includes(query)));
    const income = periodTransactions.filter((t) => t.type === "INCOME").reduce((sum, t) => sum + Number(t.amount), 0);
    const expenses = periodTransactions.filter((t) => t.type === "EXPENSE").reduce((sum, t) => sum + Number(t.amount), 0);
    transactionCount.textContent = periodTransactions.length === 0
        ? ""
        : `${periodTransactions.length} ${periodTransactions.length === 1 ? "Buchung" : "Buchungen"} · + ${currency.format(income)} · − ${currency.format(expenses)}`;
    if (periodTransactions.length === 0) {
        transactionList.append(emptyItem(`Für ${periodThis()} gibt es noch keine einzelnen Buchungen.`));
        return;
    }
    if (shown.length === 0) {
        transactionList.append(emptyItem("Keine Buchung passt zu Filter oder Suche."));
        return;
    }
    shown.forEach((transaction) => transactionList.append(transactionRow(transaction, true)));
}

document.querySelectorAll(".chip[data-filter]").forEach((chip) => {
    chip.addEventListener("click", () => {
        transactionFilter = chip.dataset.filter;
        document.querySelectorAll(".chip[data-filter]").forEach((other) => {
            other.setAttribute("aria-pressed", String(other === chip));
        });
        renderTransactionList();
    });
});
transactionSearch.addEventListener("input", renderTransactionList);

async function loadTransactions() {
    if (!overviewPeriod.value) return;
    try {
        const transactions = await request(`/api/transactions?${periodQuery()}`);
        periodTransactions = transactions;
        renderCategoryChart(transactions);
        renderTransactionList();
        // Newest five on the overview.
        recentList.replaceChildren();
        const newest = [...transactions].sort((a, b) => b.transactionDate.localeCompare(a.transactionDate)).slice(0, 5);
        if (newest.length === 0) recentList.append(emptyItem(`Für ${periodThis()} gibt es noch keine einzelnen Buchungen.`));
        newest.forEach((transaction) => recentList.append(transactionRow(transaction, false)));
    } catch (error) {
        showMessage(transactionMessage, error.message, true);
    }
}

transactionForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (!checkForm(transactionForm, "transaction", transactionMessage)) return;
    transactionSubmit.disabled = true;
    const id = transactionId.value;
    const payload = {
        description: document.querySelector("#transaction-description").value,
        // Sent as text so that large amounts keep every digit.
        amount: document.querySelector("#transaction-amount").value,
        category: transactionCategory.value,
        type: transactionType.value,
        transactionDate: document.querySelector("#transaction-date").value
    };

    try {
        await request(id ? `/api/transactions/${id}` : "/api/transactions", {
            method: id ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        showMessage(transactionMessage, "");
        showToast(id ? "Buchung aktualisiert." : "Buchung gespeichert.");
        resetTransactionForm();
        await Promise.all([loadTransactions(), loadOverview()]);
    } catch (error) {
        showFieldErrors(transactionForm, "transaction", error.fieldErrors);
        showMessage(transactionMessage, error.message, true);
    } finally {
        transactionSubmit.disabled = false;
    }
});

transactionCancel.addEventListener("click", resetTransactionForm);

function makeButton(label, action, className = "btn btn-small btn-ghost") {
    const button = document.createElement("button");
    button.type = "button";
    button.className = className;
    button.textContent = label;
    button.addEventListener("click", action);
    return button;
}

function editRecurringItem(item) {
    clearFieldErrors(recurringForm);
    recurringId.value = item.id;
    document.querySelector("#recurring-description").value = item.description;
    document.querySelector("#recurring-amount").value = item.amount;
    // Set the type first so that the matching category list is shown.
    recurringType.value = item.type;
    fillRecurringCategoryOptions(item.category);
    syncSegments();
    document.querySelector("#recurring-heading").textContent = "Position bearbeiten";
    document.querySelector("#recurring-date").value = item.nextOccurrenceDate;
    recurringSubmit.textContent = "Änderungen speichern";
    recurringCancel.hidden = false;
    recurringForm.scrollIntoView({ behavior: "smooth", block: "center" });
}

function resetRecurringForm() {
    recurringForm.reset();
    clearFieldErrors(recurringForm);
    recurringId.value = "";
    fillRecurringCategoryOptions();
    document.querySelector("#recurring-date").value = localDate;
    recurringSubmit.textContent = "Monatliche Position anlegen";
    recurringCancel.hidden = true;
    syncSegments();
    document.querySelector("#recurring-heading").textContent = "Neue monatliche Position";
}

async function loadRecurringItems() {
    try {
        const items = await request("/api/recurring-items");
        recurringList.replaceChildren();
        const monthly = (type) => items.filter((item) => item.active && item.type === type)
            .reduce((sum, item) => sum + Number(item.amount), 0);
        document.querySelector("#recurring-total").textContent = items.length === 0
            ? ""
            : `Pro Monat: + ${currency.format(monthly("INCOME"))} Einnahmen · − ${currency.format(monthly("EXPENSE"))} Fixkosten`;
        if (items.length === 0) {
            recurringList.append(emptyItem("Noch keine wiederkehrenden Positionen angelegt."));
            return;
        }

        items.forEach((item) => {
            const row = el("li");
            const main = itemMain(item.description, `${item.category} · nächste am ${formatDate(item.nextOccurrenceDate)}`);
            if (!item.active) main.querySelector(".item-title").append(" ", el("span", "tag paused", "pausiert"));
            row.classList.toggle("is-paused", !item.active);
            row.append(categoryBadge(item.category, item.type), main, amountElement(item.amount, item.type));
            const actions = el("div", "item-actions");
            row.append(actions);
            actions.append(makeButton("Bearbeiten", () => editRecurringItem(item)));
            actions.append(makeButton(item.active ? "Pausieren" : "Fortsetzen", async () => {
                try {
                    await request(`/api/recurring-items/${item.id}/active?value=${!item.active}`, { method: "PATCH" });
                    await Promise.all([loadRecurringItems(), loadOverview()]);
                } catch (error) {
                    showMessage(recurringMessage, error.message, true);
                }
            }));
            actions.append(makeButton("Löschen", async () => {
                if (!await confirmDialog(`Möchtest du „${item.description}“ wirklich löschen? Bereits bezahlte Monate bleiben als normale Buchungen erhalten.`)) return;
                try {
                    await request(`/api/recurring-items/${item.id}`, { method: "DELETE" });
                    showMessage(recurringMessage, "");
                    showToast("Wiederkehrende Position gelöscht.");
                    await Promise.all([loadRecurringItems(), loadOverview(), loadTransactions()]);
                } catch (error) {
                    showMessage(recurringMessage, error.message, true);
                }
            }, "btn btn-small btn-danger"));
            recurringList.append(row);
        });
    } catch (error) {
        showMessage(recurringMessage, error.message, true);
    }
}

recurringForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (!checkForm(recurringForm, "recurring", recurringMessage)) return;
    recurringSubmit.disabled = true;
    const id = recurringId.value;
    const payload = {
        description: document.querySelector("#recurring-description").value,
        amount: document.querySelector("#recurring-amount").value,
        category: recurringCategory.value,
        type: recurringType.value,
        nextOccurrenceDate: document.querySelector("#recurring-date").value
    };

    try {
        await request(id ? `/api/recurring-items/${id}` : "/api/recurring-items", {
            method: id ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        showMessage(recurringMessage, "");
        showToast(id ? "Position aktualisiert." : "Monatliche Position angelegt.");
        resetRecurringForm();
        await Promise.all([loadRecurringItems(), loadOverview()]);
    } catch (error) {
        showFieldErrors(recurringForm, "recurring", error.fieldErrors);
        showMessage(recurringMessage, error.message, true);
    } finally {
        recurringSubmit.disabled = false;
    }
});

recurringCancel.addEventListener("click", resetRecurringForm);

function editSavingsGoal(goal) {
    clearFieldErrors(savingsForm);
    savingsId.value = goal.id;
    document.querySelector("#savings-name").value = goal.name;
    document.querySelector("#savings-amount").value = goal.targetAmount;
    document.querySelector("#savings-date").value = goal.targetDate;
    savingsSubmit.textContent = "Änderungen speichern";
    savingsCancel.hidden = false;
    savingsForm.scrollIntoView({ behavior: "smooth", block: "center" });
}

function resetSavingsForm() {
    savingsForm.reset();
    clearFieldErrors(savingsForm);
    savingsId.value = "";
    savingsSubmit.textContent = "Sparziel anlegen";
    savingsCancel.hidden = true;
}

// Colour per goal, in a fixed order, so the cards are easy to tell apart.
const goalColors = ["#257de0", "#00b894", "#f47230", "#6a4ce2", "#ee7fac", "#f2a600"];

function progressBar(percent, color, label) {
    const track = el("div", "progress");
    track.setAttribute("role", "progressbar");
    track.setAttribute("aria-valuemin", "0");
    track.setAttribute("aria-valuemax", "100");
    track.setAttribute("aria-valuenow", String(percent));
    track.setAttribute("aria-label", label);
    const fill = el("span");
    fill.style.width = `${Math.max(0, Math.min(100, Number(percent)))}%`;
    fill.style.background = color;
    track.append(fill);
    return track;
}

function renderSavingsGoal(goal, index) {
    const color = goalColors[index % goalColors.length];
    const card = el("li", `goal-card${goal.reached ? " reached" : ""}`);
    card.style.setProperty("--goal", color);
    const head = el("div", "goal-head");
    const title = el("div");
    title.append(el("h3", "", goal.name), el("p", "hint", goal.reached ? "Ziel erreicht! 🎉" : `Ziel bis ${formatDate(goal.targetDate)}`));
    head.append(title, el("span", "goal-percent", `${goal.progressPercent} %`));

    const amounts = el("p", "goal-amounts");
    amounts.append(el("strong", "", currency.format(goal.savedAmount)), ` von ${currency.format(goal.targetAmount)}`);

    const facts = el("dl", "goal-facts");
    const addFact = (label, value) => {
        const group = el("div");
        group.append(el("dt", "", label), el("dd", "", value));
        facts.append(group);
    };
    addFact("Nötig pro Monat", goal.reached ? "–" : currency.format(goal.monthlyAmountNeeded));
    addFact("Fehlt noch", currency.format(goal.remainingAmount ?? Math.max(0, goal.targetAmount - goal.savedAmount)));

    const contributionRow = el("div", "contribution");
    const contribution = document.createElement("input");
    contribution.type = "number";
    contribution.min = "0.01";
    contribution.step = "0.01";
    contribution.className = "contribution-input";
    contribution.placeholder = "Betrag in €";
    contribution.setAttribute("aria-label", `Einzahlung für ${goal.name} in Euro`);
    contributionRow.append(contribution, makeButton("Einzahlen", async () => {
        if (!contribution.reportValidity() || !contribution.value) {
            showMessage(savingsMessage, "Bitte gib einen Betrag für die Einzahlung ein.", true);
            return;
        }
        try {
            await request(`/api/savings-goals/${goal.id}/contributions`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ amount: contribution.value })
            });
            showMessage(savingsMessage, "");
            showToast("Einzahlung erfasst.");
            await Promise.all([loadSavingsGoals(), loadOverview()]);
        } catch (error) {
            showMessage(savingsMessage, Object.values(error.fieldErrors)[0] ?? error.message, true);
        }
    }, "btn btn-primary"));

    const actions = el("div", "item-actions");
    actions.append(makeButton("Bearbeiten", () => editSavingsGoal(goal)));
    actions.append(makeButton("Löschen", async () => {
        if (!(await confirmDialog(`Möchtest du das Sparziel „${goal.name}“ wirklich löschen?`))) return;
        try {
            await request(`/api/savings-goals/${goal.id}`, { method: "DELETE" });
            showMessage(savingsMessage, "");
            showToast("Sparziel gelöscht.");
            await Promise.all([loadSavingsGoals(), loadOverview()]);
        } catch (error) {
            showMessage(savingsMessage, error.message, true);
        }
    }, "btn btn-small btn-danger"));

    card.append(head, amounts, progressBar(goal.progressPercent, color, `Fortschritt ${goal.name}`), facts, contributionRow, actions);
    return card;
}

// Compact list with progress bars on the overview page.
function renderGoalSummary(goals) {
    goalSummary.replaceChildren();
    if (goals.length === 0) {
        goalSummary.append(el("p", "chart-empty", "Noch kein Sparziel angelegt. Leg unter „Sparziele“ dein erstes Ziel an."));
        return;
    }
    goals.forEach((goal, index) => {
        const color = goalColors[index % goalColors.length];
        const item = el("div", "goal-summary-item");
        const head = el("div", "goal-summary-head");
        head.append(el("span", "item-title", goal.name), el("span", "goal-summary-percent", `${goal.progressPercent} %`));
        item.append(
            head,
            progressBar(goal.progressPercent, color, `Fortschritt ${goal.name}`),
            el("span", "item-meta", `${currency.format(goal.savedAmount)} von ${currency.format(goal.targetAmount)}`
                + (goal.reached ? " · erreicht" : ` · bis ${formatDate(goal.targetDate)}`))
        );
        goalSummary.append(item);
    });
}

async function loadSavingsGoals() {
    try {
        const goals = await request("/api/savings-goals");
        savingsList.replaceChildren();
        renderGoalSummary(goals);
        if (goals.length === 0) {
            savingsList.append(el("li", "goal-card empty", "Noch kein Sparziel angelegt. Leg dein erstes Ziel mit dem Formular unten an."));
            return;
        }
        goals.forEach((goal, index) => savingsList.append(renderSavingsGoal(goal, index)));
    } catch (error) {
        showMessage(savingsMessage, error.message, true);
    }
}

savingsForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (!checkForm(savingsForm, "savings", savingsMessage)) return;
    savingsSubmit.disabled = true;
    const id = savingsId.value;
    const payload = {
        name: document.querySelector("#savings-name").value,
        targetAmount: document.querySelector("#savings-amount").value,
        targetDate: document.querySelector("#savings-date").value
    };

    try {
        await request(id ? `/api/savings-goals/${id}` : "/api/savings-goals", {
            method: id ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        showMessage(savingsMessage, "");
        showToast(id ? "Sparziel aktualisiert." : "Sparziel angelegt.");
        resetSavingsForm();
        await Promise.all([loadSavingsGoals(), loadOverview()]);
    } catch (error) {
        showFieldErrors(savingsForm, "savings", error.fieldErrors);
        showMessage(savingsMessage, error.message, true);
    } finally {
        savingsSubmit.disabled = false;
    }
});

savingsCancel.addEventListener("click", resetSavingsForm);
overviewPeriod.addEventListener("change", () => {
    loadOverview();
    loadTransactions();
});

// ---------- CSV import (#14) ----------
// Step 1 reads the file on the server, step 2 maps columns and asks the server
// to check every row, step 3 shows the preview; only confirmed rows are saved.

const importFileForm = document.querySelector("#import-file-form");
const importFile = document.querySelector("#import-file");
const importMessage = document.querySelector("#import-message");
const importMappingCard = document.querySelector("#import-mapping-card");
const importFileInfo = document.querySelector("#import-file-info");
const importMapping = document.querySelector("#import-mapping");
const importPreviewCard = document.querySelector("#import-preview-card");
const importSummary = document.querySelector("#import-summary");
const importPreview = document.querySelector("#import-preview");
const importConfirm = document.querySelector("#import-confirm");
const importCancel = document.querySelector("#import-cancel");
const importBank = document.querySelector("#import-bank");
const importBankName = document.querySelector("#import-bank-name");
const importShowMapping = document.querySelector("#import-show-mapping");
const MAX_IMPORT_BYTES = 5 * 1024 * 1024;

// Field, label, required, and header words used to preselect a column.
const importFields = [
    { key: "date", label: "Datum", required: true, guess: /datum|date|buchungstag|valuta/i },
    { key: "description", label: "Beschreibung", required: true,
        guess: /beschreibung|verwendungszweck|description|zweck|text|empfänger|auftraggeber|name/i },
    { key: "amount", label: "Betrag", required: true, guess: /betrag|amount|summe|umsatz/i }
];

let importData = null;
let previewRows = [];
const importFileName = document.querySelector("#import-file-name");
const importFileNameDefault = importFileName.textContent;

// Marks the current step (1 file, 2 columns, 3 preview) in the step bar.
function setImportStep(step) {
    document.querySelectorAll(".step").forEach((element) => {
        const number = Number(element.dataset.step);
        element.classList.toggle("is-active", number === step);
        element.classList.toggle("is-done", number < step);
    });
}

importFile.addEventListener("change", () => {
    importFileName.textContent = importFile.files[0]?.name ?? importFileNameDefault;
});

function resetImport() {
    importData = null;
    previewRows = [];
    importFileForm.reset();
    clearFieldErrors(importFileForm);
    importMapping.replaceChildren();
    importPreview.replaceChildren();
    importMappingCard.hidden = true;
    importPreviewCard.hidden = true;
    importBank.hidden = true;
    importFileName.textContent = importFileNameDefault;
    setImportStep(1);
}

importFileForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const file = importFile.files[0];
    if (!file) {
        showFieldErrors(importFileForm, "import", { file: "Bitte wähle eine CSV- oder PDF-Datei aus." });
        return;
    }
    if (file.size > MAX_IMPORT_BYTES) {
        showFieldErrors(importFileForm, "import", { file: "Die Datei ist zu groß. Erlaubt ist höchstens 5 MB." });
        return;
    }
    clearFieldErrors(importFileForm);
    showMessage(importMessage, "");
    importPreviewCard.hidden = true;
    importBank.hidden = true;

    const body = new FormData();
    body.append("file", file);
    try {
        const isPdf = file.name.toLowerCase().endsWith(".pdf");
        importData = await request(isPdf ? "/api/imports/pdf" : "/api/imports/csv", { method: "POST", body });
        renderMapping();
        // A recognised bank export or a PDF statement skips step 2. The columns of
        // a bank export can still be changed; a PDF always has date, text, amount.
        if (importData.bank) {
            importMappingCard.hidden = true;
            const count = `${importData.rows.length} ${importData.rows.length === 1 ? "Buchung" : "Buchungen"}`;
            importBankName.textContent = isPdf
                ? `PDF gelesen: ${count} erkannt`
                : `Erkannt: ${importData.bank}`;
            importShowMapping.hidden = isPdf;
            importBank.hidden = false;
        }
        await checkImport();
    } catch (error) {
        importMappingCard.hidden = true;
        showFieldErrors(importFileForm, "import", { file: error.message });
    }
});

function renderMapping() {
    importMapping.replaceChildren();
    importFileInfo.textContent = `${importData.fileName}: ${importData.rows.length} Zeilen, ${importData.columns.length} Spalten`;
    const used = new Set();
    importFields.forEach((field) => {
        const wrapper = el("div", "field");
        const label = el("label", null, field.label);
        const select = document.createElement("select");
        select.id = `import-map-${field.key}`;
        select.dataset.field = field.key;
        label.htmlFor = select.id;
        select.append(new Option("– keine Spalte –", ""));
        importData.columns.forEach((column, index) => select.append(new Option(column, String(index))));
        const preset = importData.mapping ? importData.mapping[field.key] : undefined;
        const guess = preset !== undefined
            ? (preset ?? -1)
            : importData.columns.findIndex((column, index) => !used.has(index) && field.guess.test(column));
        if (guess >= 0) {
            select.value = String(guess);
            used.add(guess);
        }
        select.addEventListener("change", checkImport);
        wrapper.append(label, select);
        importMapping.append(wrapper);
    });
    importMappingCard.hidden = false;
    setImportStep(2);
}

function currentMapping() {
    const mapping = {};
    importMapping.querySelectorAll("select").forEach((select) => {
        mapping[select.dataset.field] = select.value === "" ? null : Number(select.value);
    });
    return mapping;
}

async function checkImport() {
    const mapping = currentMapping();
    const missing = importFields.filter((field) => field.required && mapping[field.key] === null);
    if (missing.length > 0) {
        importPreviewCard.hidden = true;
        showMessage(importMessage, `Bitte ordne noch zu: ${missing.map((field) => field.label).join(", ")}.`, true);
        return;
    }
    showMessage(importMessage, "");
    try {
        const rows = await request("/api/imports/csv/check", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ rows: importData.rows, mapping, firstLine: importData.firstLine })
        });
        renderPreview(rows);
    } catch (error) {
        showMessage(importMessage, Object.values(error.fieldErrors)[0] ?? error.message, true);
    }
}

function categorySelectFor(type, value) {
    const select = document.createElement("select");
    const isIncome = type === "INCOME";
    select.append(new Option(isIncome ? "Keine Kategorie" : "Bitte wählen", ""));
    (isIncome ? categories.income : categories.expense).forEach((name) => select.append(new Option(name, name)));
    select.value = value ?? "";
    return select;
}

// Amount for an edit field: 23.4 -> "23,40".
const editAmountFormat = new Intl.NumberFormat("de-DE", { minimumFractionDigits: 2, maximumFractionDigits: 2 });

function editInput(className, value, label) {
    const input = el("input", className);
    input.type = "text";
    input.value = value;
    input.setAttribute("aria-label", label);
    return input;
}

function renderPreview(rows) {
    importPreview.replaceChildren();
    previewRows = [];
    rows.forEach((row, index) => {
        const state = buildPreviewRow(row, importData.rows[index] ?? []);
        importPreview.append(state.tr);
        previewRows.push(state);
        updatePreviewRow(state, false);
    });
    importPreviewCard.hidden = false;
    setImportStep(3);
    updateImportSummary();
}

// One preview row. Date, description and amount can be corrected (#15); the
// corrected row is checked again by the server. raw is the original file row,
// used when a value could not be recognised.
function buildPreviewRow(row, raw) {
    const mapping = importData.mapping ?? currentMapping();
    const tr = document.createElement("tr");
    const checkbox = document.createElement("input");
    checkbox.type = "checkbox";
    checkbox.setAttribute("aria-label", `Zeile ${row.rowNumber} übernehmen`);
    const typeSelect = document.createElement("select");
    typeSelect.setAttribute("aria-label", `Art in Zeile ${row.rowNumber}`);
    typeSelect.append(new Option("Ausgabe", "EXPENSE"), new Option("Einnahme", "INCOME"));
    typeSelect.value = row.type;
    const dateInput = editInput("edit-date",
        row.transactionDate ? formatDate(row.transactionDate) : (raw[mapping.date] ?? ""),
        `Datum in Zeile ${row.rowNumber}`);
    const descriptionInput = editInput("edit-description",
        row.description || (raw[mapping.description] ?? ""),
        `Beschreibung in Zeile ${row.rowNumber}`);
    descriptionInput.maxLength = 255;
    const amountInput = editInput("edit-amount",
        row.amount !== null ? editAmountFormat.format(row.amount) : (raw[mapping.amount] ?? ""),
        `Betrag in Zeile ${row.rowNumber}`);
    amountInput.inputMode = "decimal";
    const categoryCell = el("td");
    const hint = el("td");
    const state = {
        row,
        raw,
        tr,
        checkbox,
        typeSelect,
        categorySelect: categorySelectFor(row.type, row.category),
        hint,
        hardProblem: row.problem !== null && !row.fixable,
        typeProblem: row.fixable && row.problem.includes("Art „"),
        typeTouched: false,
        categoryTouched: false
    };
    state.categorySelect.setAttribute("aria-label", `Kategorie in Zeile ${row.rowNumber}`);
    categoryCell.append(state.categorySelect);

    typeSelect.addEventListener("change", () => {
        state.typeTouched = true;
        const replacement = categorySelectFor(typeSelect.value, "");
        replacement.setAttribute("aria-label", `Kategorie in Zeile ${row.rowNumber}`);
        replacement.addEventListener("change", () => {
            state.categoryTouched = true;
            updatePreviewRow(state, true);
        });
        state.categorySelect.replaceWith(replacement);
        state.categorySelect = replacement;
        updatePreviewRow(state, true);
    });
    state.categorySelect.addEventListener("change", () => {
        state.categoryTouched = true;
        updatePreviewRow(state, true);
    });
    checkbox.addEventListener("change", updateImportSummary);
    [dateInput, descriptionInput, amountInput].forEach((input) => {
        input.addEventListener("change", () => recheckPreviewRow(state, dateInput, descriptionInput, amountInput));
    });

    const checkboxCell = el("td");
    checkboxCell.append(checkbox);
    const dateCell = el("td");
    dateCell.append(dateInput);
    const descriptionCell = el("td");
    descriptionCell.append(descriptionInput);
    const amountCell = el("td", "numeric");
    amountCell.append(amountInput);
    const typeCell = el("td");
    typeCell.append(typeSelect);
    tr.append(checkboxCell, el("td", null, String(row.rowNumber)), dateCell, descriptionCell, amountCell,
        typeCell, categoryCell, hint);
    if (state.hardProblem) {
        typeSelect.disabled = true;
        state.categorySelect.disabled = true;
    }
    return state;
}

// Checks a corrected row again and replaces it in the table. The amount field
// holds the amount without sign; the sign comes from the type.
async function recheckPreviewRow(state, dateInput, descriptionInput, amountInput) {
    const amountText = amountInput.value.trim().replace(/^[+-]/, "");
    const signed = state.typeSelect.value === "EXPENSE" && amountText !== "" ? `-${amountText}` : amountText;
    try {
        const [row] = await request("/api/imports/csv/check", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                rows: [[dateInput.value.trim(), descriptionInput.value.trim(), signed]],
                mapping: { date: 0, description: 1, amount: 2 },
                firstLine: state.row.rowNumber
            })
        });
        // Keep a category the user already chose.
        const hardProblem = row.problem !== null && !row.fixable;
        if (state.categoryTouched && !hardProblem && row.type === state.typeSelect.value) {
            row.category = state.categorySelect.value;
            row.problem = null;
            row.fixable = false;
            row.suggested = false;
        }
        const raw = [dateInput.value, descriptionInput.value, signed];
        const fresh = buildPreviewRow(row, raw);
        fresh.categoryTouched = state.categoryTouched;
        const index = previewRows.indexOf(state);
        previewRows[index] = fresh;
        state.tr.replaceWith(fresh.tr);
        updatePreviewRow(fresh, true);
    } catch (error) {
        showMessage(importMessage, Object.values(error.fieldErrors ?? {})[0] ?? error.message, true);
    }
}

// A row is ready when it has no hard problem, an expense has a category and
// an unrecognised type was chosen by hand.
function isRowReady(state) {
    if (state.hardProblem) return false;
    if (state.typeProblem && !state.typeTouched) return false;
    return state.typeSelect.value === "INCOME" || state.categorySelect.value !== "";
}

function updatePreviewRow(state, changedByUser) {
    const ready = isRowReady(state);
    state.checkbox.disabled = !ready;
    if (!ready) state.checkbox.checked = false;
    else if (changedByUser || state.row.problem === null) state.checkbox.checked = true;
    state.tr.classList.toggle("invalid", !ready);
    state.hint.className = ready ? "ok" : "problem";
    const suggestedNote = state.row.suggested && !state.categoryTouched && state.categorySelect.value !== ""
        ? " · Kategorie vorgeschlagen"
        : "";
    state.hint.textContent = ready ? `Bereit${suggestedNote}` : (state.row.problem ?? "Bitte Kategorie wählen");
    updateImportSummary();
}

function updateImportSummary() {
    const ready = previewRows.filter(isRowReady).length;
    const selected = previewRows.filter((state) => state.checkbox.checked).length;
    importSummary.textContent = `${previewRows.length} Zeilen: ${ready} bereit, ${previewRows.length - ready} mit Hinweis. `
        + `${selected} ausgewählt.`;
    importConfirm.disabled = selected === 0;
}

importConfirm.addEventListener("click", async () => {
    const selected = previewRows.filter((state) => state.checkbox.checked);
    if (selected.length === 0) return;
    importConfirm.disabled = true;
    try {
        const result = await request("/api/imports/csv/confirm", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                rows: selected.map((state) => ({
                    rowNumber: state.row.rowNumber,
                    transactionDate: state.row.transactionDate,
                    description: state.row.description,
                    amount: state.row.amount,
                    type: state.typeSelect.value,
                    category: state.categorySelect.value
                }))
            })
        });
        const skipped = previewRows.length - result.imported;
        let text = `${result.imported} ${result.imported === 1 ? "Buchung" : "Buchungen"} importiert, ${skipped} übersprungen.`;
        if (result.skipped.length > 0) {
            text += " Nicht gespeichert: "
                + result.skipped.map((row) => `Zeile ${row.rowNumber} (${row.reason})`).join(", ") + ".";
        }
        resetImport();
        showMessage(importMessage, text, result.skipped.length > 0);
        showToast(`${result.imported} ${result.imported === 1 ? "Buchung" : "Buchungen"} importiert.`);
        await Promise.all([loadTransactions(), loadOverview()]);
    } catch (error) {
        showMessage(importMessage, error.message, true);
        importConfirm.disabled = false;
    }
});

importShowMapping.addEventListener("click", () => {
    importMappingCard.hidden = false;
    importShowMapping.hidden = true;
    importMappingCard.scrollIntoView({ behavior: "smooth", block: "start" });
});

importCancel.addEventListener("click", () => {
    resetImport();
    showMessage(importMessage, "Import abgebrochen. Es wurde nichts gespeichert.");
});

loadOpeningBalance();
loadCategories();
loadRecurringItems();
loadSavingsGoals();
loadOverview();
loadTransactions();

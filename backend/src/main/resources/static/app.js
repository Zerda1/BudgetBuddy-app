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
const overviewMonth = document.querySelector("#overview-month");
const overviewMessage = document.querySelector("#overview-message");
const overviewValues = document.querySelector("#overview-values");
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
const flowChart = document.querySelector("#flow-chart");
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
overviewMonth.value = localDate.slice(0, 7);

// ---------- Month picker ----------
// Two selects plus arrows instead of <input type="month">, which Safari and
// Firefox on desktop do not support. The chosen month is kept in the hidden
// field #overview-month as "YYYY-MM"; a "change" event tells the rest of the page.
const monthSelect = document.querySelector("#month-select");
const yearSelect = document.querySelector("#year-select");
const monthNames = Array.from({ length: 12 }, (_, index) =>
    new Intl.DateTimeFormat("de-DE", { month: "long" }).format(new Date(2000, index, 1)));

monthNames.forEach((name, index) => {
    const option = document.createElement("option");
    option.value = String(index + 1).padStart(2, "0");
    option.textContent = name;
    monthSelect.append(option);
});

function ensureYearOption(year) {
    if ([...yearSelect.options].some((option) => option.value === String(year))) return;
    const option = document.createElement("option");
    option.value = String(year);
    option.textContent = String(year);
    const next = [...yearSelect.options].find((existing) => Number(existing.value) > year);
    yearSelect.insertBefore(option, next ?? null);
}

for (let year = today.getFullYear() - 3; year <= today.getFullYear() + 3; year++) ensureYearOption(year);

function syncMonthControls() {
    const [year, month] = overviewMonth.value.split("-");
    ensureYearOption(Number(year));
    yearSelect.value = year;
    monthSelect.value = month;
}

function setSelectedMonth(year, month) {
    const date = new Date(year, month - 1, 1);
    overviewMonth.value = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}`;
    syncMonthControls();
    overviewMonth.dispatchEvent(new Event("change"));
}

function shiftMonth(step) {
    const [year, month] = overviewMonth.value.split("-").map(Number);
    setSelectedMonth(year, month + step);
}

monthSelect.addEventListener("change", () => setSelectedMonth(Number(yearSelect.value), Number(monthSelect.value)));
yearSelect.addEventListener("change", () => setSelectedMonth(Number(yearSelect.value), Number(monthSelect.value)));
document.querySelector("#month-prev").addEventListener("click", () => shiftMonth(-1));
document.querySelector("#month-next").addEventListener("click", () => shiftMonth(1));
syncMonthControls();

const currency = new Intl.NumberFormat("de-DE", { style: "currency", currency: "EUR" });
const dateFormat = new Intl.DateTimeFormat("de-DE", { day: "2-digit", month: "2-digit", year: "numeric" });
const monthFormat = new Intl.DateTimeFormat("de-DE", { month: "long", year: "numeric" });

// "2026-12-24" -> "24.12.2026" (parsed as local date, not UTC).
function formatDate(isoDate) {
    if (!isoDate) return "";
    const [year, month, day] = isoDate.split("-").map(Number);
    return dateFormat.format(new Date(year, month - 1, day));
}

function selectedMonthLabel() {
    const [year, month] = overviewMonth.value.split("-").map(Number);
    return monthFormat.format(new Date(year, month - 1, 1));
}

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
    document.querySelector("#page-eyebrow").textContent = active.dataset.eyebrow;
    document.title = `BudgetBuddy – ${active.dataset.title}`;
}

window.addEventListener("hashchange", () => {
    showView();
    document.querySelector("#content").focus({ preventScroll: true });
    window.scrollTo(0, 0);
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
function setOpeningFormOpen(open) {
    openingForm.hidden = !open;
    openingToggle.setAttribute("aria-expanded", String(open));
    openingToggle.textContent = open ? "Abbrechen" : "Startsaldo ändern";
}

function resetOpeningForm() {
    openingForm.reset();
    clearFieldErrors(openingForm);
    openingDate.value = localDate;
}

async function loadOpeningBalance() {
    try {
        const balance = await request("/api/opening-balance");
        const hasBalance = balance.amount !== null;
        openingSummary.textContent = hasBalance
            ? `${currency.format(balance.amount)} ab ${formatDate(balance.effectiveDate)}`
            : "noch nicht festgelegt";
        openingToggle.hidden = !hasBalance;
        openingIntro.hidden = hasBalance;
        setOpeningFormOpen(!hasBalance);
    } catch (error) {
        showMessage(openingMessage, error.message, true);
    }
}

openingToggle.addEventListener("click", () => {
    const open = openingForm.hidden;
    resetOpeningForm();
    showMessage(openingMessage, "");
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
        showMessage(openingMessage, "Dein Startsaldo wurde gespeichert.");
        await Promise.all([loadOpeningBalance(), loadOverview()]);
    } catch (error) {
        showFieldErrors(openingForm, "opening", error.fieldErrors);
        showMessage(openingMessage, error.message, true);
    }
});

function addSummaryValue(label, value) {
    const group = el("div");
    group.append(el("dt", "", label), el("dd", "", value));
    overviewValues.append(group);
}

// Two horizontal bars (income, expenses), each split into completed and planned.
function renderFlowChart(overview) {
    const rows = [
        { label: "Einnahmen", completed: Number(overview.completedIncome), planned: Number(overview.plannedIncome) },
        { label: "Ausgaben", completed: Number(overview.completedExpenses), planned: Number(overview.plannedExpenses) }
    ];
    const max = Math.max(...rows.map((row) => row.completed + row.planned), 1);
    flowChart.replaceChildren();

    const legend = el("ul", "legend");
    const done = el("li"); done.append(el("span", "swatch"), "abgeschlossen");
    const planned = el("li"); planned.append(el("span", "swatch planned"), "geplant");
    legend.append(done, planned);
    flowChart.append(legend);

    rows.forEach((row) => {
        const wrapper = el("div", "bar-row");
        const head = el("div", "bar-head");
        head.append(el("span", "", row.label), el("strong", "", currency.format(row.completed + row.planned)));
        const track = el("div", "bar-track");
        track.setAttribute("role", "img");
        track.setAttribute(
            "aria-label",
            `${row.label}: ${currency.format(row.completed)} abgeschlossen, ${currency.format(row.planned)} geplant`
        );
        [["bar", row.completed, "abgeschlossen"], ["bar planned", row.planned, "geplant"]].forEach(([cls, value, text]) => {
            if (value <= 0) return;
            const bar = el("span", cls);
            bar.style.width = `${(value / max) * 100}%`;
            bar.title = `${row.label} ${text}: ${currency.format(value)}`;
            track.append(bar);
        });
        const sub = el("p", "bar-sub", `${currency.format(row.completed)} abgeschlossen · ${currency.format(row.planned)} geplant`);
        wrapper.append(head, track, sub);
        flowChart.append(wrapper);
    });
}

// One bar per expense category, largest first.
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
        categoryChart.append(el("p", "hint", "Noch keine einmaligen Ausgaben in diesem Monat. Erfasse sie unter „Buchungen“."));
        return;
    }
    const sorted = [...totals.entries()].sort((a, b) => b[1] - a[1]);
    const sum = sorted.reduce((total, [, value]) => total + value, 0);
    const max = sorted[0][1];
    sorted.forEach(([name, value]) => {
        const wrapper = el("div", "bar-row");
        const head = el("div", "bar-head");
        const share = Math.round((value / sum) * 100);
        head.append(el("span", "", name), el("strong", "", `${currency.format(value)} · ${share} %`));
        const track = el("div", "bar-track");
        track.setAttribute("role", "img");
        track.setAttribute("aria-label", `${name}: ${currency.format(value)}, ${share} Prozent der Ausgaben`);
        const bar = el("span", "bar");
        bar.style.width = `${(value / max) * 100}%`;
        track.append(bar);
        wrapper.append(head, track);
        categoryChart.append(wrapper);
    });
}

// SVG progress ring for a savings goal.
function progressRing(percent, reached, small = false) {
    const svgNs = "http://www.w3.org/2000/svg";
    const radius = 30;
    const circumference = 2 * Math.PI * radius;
    const svg = document.createElementNS(svgNs, "svg");
    svg.setAttribute("viewBox", "0 0 80 80");
    svg.setAttribute("class", `ring${small ? " ring-small" : ""}${reached ? " reached" : ""}`);
    svg.setAttribute("aria-hidden", "true");
    const track = document.createElementNS(svgNs, "circle");
    const value = document.createElementNS(svgNs, "circle");
    [track, value].forEach((circle) => {
        circle.setAttribute("cx", "40");
        circle.setAttribute("cy", "40");
        circle.setAttribute("r", String(radius));
    });
    track.setAttribute("class", "ring-track");
    value.setAttribute("class", "ring-value");
    const clamped = Math.max(0, Math.min(100, Number(percent)));
    value.setAttribute("stroke-dasharray", String(circumference));
    value.setAttribute("stroke-dashoffset", String(circumference * (1 - clamped / 100)));
    if (clamped === 0) value.setAttribute("stroke-opacity", "0");
    const label = document.createElementNS(svgNs, "text");
    label.setAttribute("x", "40");
    label.setAttribute("y", "40");
    label.setAttribute("text-anchor", "middle");
    label.setAttribute("dominant-baseline", "central");
    label.setAttribute("class", "ring-label");
    label.textContent = `${Math.round(clamped)} %`;
    svg.append(track, value, label);
    return svg;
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
            itemMain(occurrence.description, `${formatDate(occurrence.date)} · ${occurrence.category} · ${typeLabel(occurrence.type)}`),
            amountElement(occurrence.amount, occurrence.type)
        );
        if (!occurrence.completable) {
            row.append(el("small", "hint", "Erst die frühere Fälligkeit abschließen"));
            list.append(row);
            return;
        }
        const button = document.createElement("button");
        button.type = "button";
        button.textContent = occurrence.type === "INCOME" ? "Als erhalten markieren" : "Als bezahlt markieren";
        button.className = "btn btn-small btn-outline";
        button.addEventListener("click", async () => {
            button.disabled = true;
            try {
                await request(`/api/recurring-items/${occurrence.recurringItemId}/occurrences/${occurrence.date}/complete`, {
                    method: "POST"
                });
                showMessage(overviewMessage, "Fälligkeit als abgeschlossen erfasst.");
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

async function loadOverview() {
    if (!overviewMonth.value) return;
    try {
        const overview = await request(`/api/overview?month=${encodeURIComponent(overviewMonth.value)}`);
        overviewValues.replaceChildren();
        if (!overview.hasOpeningBalance) {
            balanceValue.textContent = "–";
            balanceNote.textContent = "Noch kein Startsaldo festgelegt. Trag ihn gleich hier darunter ein.";
        } else if (overview.estimatedBalance === null) {
            balanceValue.textContent = "–";
            balanceNote.textContent = `Startsaldo gilt erst ab ${formatDate(overview.openingDate)}`;
        } else {
            balanceValue.textContent = currency.format(overview.estimatedBalance);
            balanceNote.textContent = `Ende ${selectedMonthLabel()} · Startsaldo ab ${formatDate(overview.openingDate)}`;
        }
        addSummaryValue("Einnahmen abgeschlossen", currency.format(overview.completedIncome));
        addSummaryValue("Ausgaben abgeschlossen", currency.format(overview.completedExpenses));
        addSummaryValue("Saldo im Monat", currency.format(overview.completedNet));
        addSummaryValue("Geplante Einnahmen", currency.format(overview.plannedIncome));
        addSummaryValue("Geplante Ausgaben", currency.format(overview.plannedExpenses));
        addSummaryValue("Geplant verbleibend", currency.format(overview.plannedRemaining));
        renderFlowChart(overview);
        showMessage(
            overviewMessage,
            overview.hasMonthlyData
                ? ""
                : "Für diesen Monat gibt es noch keine passenden Buchungen oder geplanten Fälligkeiten."
        );
        if (overview.savingsMonthlyNeeded !== null) {
            showMessage(
                savingsStatus,
                overview.savingsCovered
                    ? `Das geplant Verbleibende deckt die Sparrate für deine Ziele (${currency.format(overview.savingsMonthlyNeeded)} pro Monat).`
                    : `Das geplant Verbleibende reicht nicht für die Sparrate deiner Ziele (${currency.format(overview.savingsMonthlyNeeded)} pro Monat).`,
                !overview.savingsCovered
            );
            savingsStatus.hidden = false;
        } else {
            savingsStatus.hidden = true;
        }
        renderOccurrences(
            plannedList,
            overview.plannedOccurrences,
            "Für diesen Monat sind keine wiederkehrenden Fälligkeiten geplant."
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
}

async function loadTransactions() {
    if (!overviewMonth.value) return;
    try {
        const transactions = await request(
            `/api/transactions?month=${encodeURIComponent(overviewMonth.value)}`
        );
        transactionList.replaceChildren();
        renderCategoryChart(transactions);
        if (transactions.length === 0) {
            transactionList.append(emptyItem("Für diesen Monat gibt es noch keine einzelnen Buchungen."));
            return;
        }

        transactions.forEach((transaction) => {
            const row = el("li");
            const title = transaction.description || transaction.category || "ohne Beschreibung";
            const meta = [formatDate(transaction.transactionDate), transaction.description ? transaction.category : "", typeLabel(transaction.type)]
                .filter((part) => part)
                .join(" · ");
            row.append(itemMain(title, meta), amountElement(transaction.amount, transaction.type));
            const actions = el("div", "item-actions");
            actions.append(makeButton("Bearbeiten", () => editTransaction(transaction)));
            actions.append(makeButton("Löschen", async () => {
                const name = transaction.description || transaction.category || "diese Buchung";
                if (!window.confirm(`Möchtest du „${name}“ wirklich löschen?`)) return;
                try {
                    await request(`/api/transactions/${transaction.id}`, { method: "DELETE" });
                    showMessage(transactionMessage, "Buchung gelöscht.");
                    await Promise.all([loadTransactions(), loadOverview(), loadInsights()]);
                } catch (error) {
                    showMessage(transactionMessage, error.message, true);
                }
            }, "btn btn-small btn-danger"));
            row.append(actions);
            transactionList.append(row);
        });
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
        showMessage(transactionMessage, id ? "Buchung aktualisiert." : "Buchung gespeichert.");
        resetTransactionForm();
        await Promise.all([loadTransactions(), loadOverview(), loadInsights()]);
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
}

async function loadRecurringItems() {
    try {
        const items = await request("/api/recurring-items");
        recurringList.replaceChildren();
        if (items.length === 0) {
            recurringList.append(emptyItem("Noch keine wiederkehrenden Positionen angelegt."));
            return;
        }

        items.forEach((item) => {
            const row = el("li");
            const main = itemMain(item.description, `${item.category} · ${typeLabel(item.type)} · nächste Fälligkeit ${formatDate(item.nextOccurrenceDate)}`);
            main.querySelector(".item-title").append(" ", el("span", `tag${item.active ? "" : " paused"}`, item.active ? "aktiv" : "pausiert"));
            row.append(main, amountElement(item.amount, item.type));
            const actions = el("div", "item-actions");
            row.append(actions);
            actions.append(makeButton("Bearbeiten", () => editRecurringItem(item)));
            actions.append(makeButton(item.active ? "Pausieren" : "Fortsetzen", async () => {
                try {
                    await request(`/api/recurring-items/${item.id}/active?value=${!item.active}`, { method: "PATCH" });
                    await Promise.all([loadRecurringItems(), loadOverview(), loadInsights()]);
                } catch (error) {
                    showMessage(recurringMessage, error.message, true);
                }
            }));
            actions.append(makeButton("Löschen", async () => {
                if (!window.confirm(`Möchtest du „${item.description}“ wirklich löschen?`)) return;
                try {
                    await request(`/api/recurring-items/${item.id}`, { method: "DELETE" });
                    showMessage(recurringMessage, "Wiederkehrende Position gelöscht.");
                    await Promise.all([loadRecurringItems(), loadOverview(), loadInsights()]);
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
        showMessage(recurringMessage, id ? "Position aktualisiert." : "Monatliche Position angelegt.");
        resetRecurringForm();
        await Promise.all([loadRecurringItems(), loadOverview(), loadInsights()]);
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

function renderSavingsGoal(goal) {
    const card = el("li", "goal-card");
    const head = el("div", "goal-head");
    const title = el("div");
    title.append(el("h3", "", goal.name), el("p", "hint", goal.reached ? "Ziel erreicht!" : `Ziel bis ${formatDate(goal.targetDate)}`));
    head.append(progressRing(goal.progressPercent, goal.reached), title);

    const amounts = el("p", "goal-amounts");
    amounts.append(el("strong", "", currency.format(goal.savedAmount)), `von ${currency.format(goal.targetAmount)} gespart (${goal.progressPercent} %)`);

    // Native progress element stays for screen readers; the ring is decorative.
    const progress = document.createElement("progress");
    progress.className = "visually-hidden";
    progress.max = 100;
    progress.value = goal.progressPercent;
    progress.setAttribute("aria-label", `Fortschritt ${goal.name}`);

    const facts = el("dl", "goal-facts");
    const addFact = (label, value) => {
        const group = el("div");
        group.append(el("dt", "", label), el("dd", "", value));
        facts.append(group);
    };
    addFact("Nötig pro Monat", goal.reached ? "–" : currency.format(goal.monthlyAmountNeeded));
    addFact("Zieldatum", formatDate(goal.targetDate));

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
            showMessage(savingsMessage, "Einzahlung erfasst.");
            await Promise.all([loadSavingsGoals(), loadOverview()]);
        } catch (error) {
            showMessage(savingsMessage, Object.values(error.fieldErrors)[0] ?? error.message, true);
        }
    }, "btn btn-primary"));

    const actions = el("div", "item-actions");
    actions.append(makeButton("Bearbeiten", () => editSavingsGoal(goal)));
    actions.append(makeButton("Löschen", async () => {
        if (!window.confirm(`Möchtest du das Sparziel „${goal.name}“ wirklich löschen?`)) return;
        try {
            await request(`/api/savings-goals/${goal.id}`, { method: "DELETE" });
            showMessage(savingsMessage, "Sparziel gelöscht.");
            await Promise.all([loadSavingsGoals(), loadOverview()]);
        } catch (error) {
            showMessage(savingsMessage, error.message, true);
        }
    }, "btn btn-small btn-danger"));

    card.append(head, amounts, progress, facts, contributionRow, actions);
    return card;
}

// Compact list with small rings on the overview page.
function renderGoalSummary(goals) {
    goalSummary.replaceChildren();
    if (goals.length === 0) {
        goalSummary.append(el("p", "hint", "Noch kein Sparziel angelegt."));
        return;
    }
    goals.forEach((goal) => {
        const item = el("div", "goal-summary-item");
        const text = el("div", "item-main");
        text.append(
            el("div", "item-title", goal.name),
            el("div", "item-meta", `${currency.format(goal.savedAmount)} von ${currency.format(goal.targetAmount)}`)
        );
        item.append(progressRing(goal.progressPercent, goal.reached, true), text);
        goalSummary.append(item);
    });
}

async function loadSavingsGoals() {
    try {
        const goals = await request("/api/savings-goals");
        savingsList.replaceChildren();
        renderGoalSummary(goals);
        if (goals.length === 0) {
            savingsList.append(el("li", "goal-card empty", "Noch kein Sparziel angelegt. Lege dein erstes Ziel mit dem Formular an."));
            return;
        }
        goals.forEach((goal) => savingsList.append(renderSavingsGoal(goal)));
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
        showMessage(savingsMessage, id ? "Sparziel aktualisiert." : "Sparziel angelegt.");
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
overviewMonth.addEventListener("change", () => {
    loadOverview();
    loadTransactions();
    loadInsights();
});

// ---------- Hints (#8) ----------
// Recurring payments that are not set up yet and unusually high spending per
// category, compared with the previous month. Each hint can be dismissed.

const insightsList = document.querySelector("#insights-list");
const insightsMessage = document.querySelector("#insights-message");

function addMonths(isoDate, months) {
    const [year, month, day] = isoDate.split("-").map(Number);
    const lastDay = new Date(year, month - 1 + months + 1, 0).getDate();
    const date = new Date(year, month - 1 + months, Math.min(day, lastDay));
    return [date.getFullYear(), String(date.getMonth() + 1).padStart(2, "0"), String(date.getDate()).padStart(2, "0")].join("-");
}

async function dismissInsight(key) {
    try {
        await request("/api/insights/dismissals", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ key })
        });
        await loadInsights();
    } catch (error) {
        showMessage(insightsMessage, error.message, true);
    }
}

// Opens "Wiederkehrend" with the form filled from the detected payment.
function createRecurringFromHint(hint) {
    resetRecurringForm();
    recurringType.value = hint.type;
    fillRecurringCategoryOptions(hint.category || "");
    document.querySelector("#recurring-amount").value = hint.typicalAmount;
    document.querySelector("#recurring-description").value = hint.description;
    document.querySelector("#recurring-date").value = addMonths(hint.lastDate, 1);
    showMessage(recurringMessage, "Aus einem Hinweis übernommen. Prüfe die Angaben und speichere.");
    location.hash = "#wiederkehrend";
}

async function loadInsights() {
    if (!overviewMonth.value) return;
    try {
        const insights = await request(`/api/insights?month=${encodeURIComponent(overviewMonth.value)}`);
        insightsList.replaceChildren();
        showMessage(insightsMessage, "");
        if (!insights.enoughData) {
            insightsList.append(emptyItem("Noch kein Vergleich möglich: Dafür braucht BudgetBuddy Buchungen aus mindestens zwei Monaten."));
            return;
        }
        insights.unusualSpending.forEach((hint) => {
            const row = el("li", "insight warning");
            row.append(itemMain(
                `Mehr für ${hint.category} ausgegeben`,
                `${currency.format(hint.currentMonth)} im ${selectedMonthLabel()}, ${hint.increasePercent} % mehr als im Vormonat (${currency.format(hint.previousMonth)}).`
            ));
            const actions = el("div", "item-actions");
            actions.append(makeButton("Ausblenden", () => dismissInsight(hint.key)));
            row.append(actions);
            insightsList.append(row);
        });
        insights.recurringPayments.forEach((hint) => {
            const row = el("li", "insight");
            row.append(itemMain(
                `„${hint.description}“ wiederholt sich`,
                `${hint.occurrences}× etwa ${currency.format(hint.typicalAmount)}, ungefähr monatlich von ${formatDate(hint.firstDate)} bis ${formatDate(hint.lastDate)}. Noch nicht als wiederkehrend angelegt.`
            ));
            const actions = el("div", "item-actions");
            actions.append(makeButton("Als wiederkehrend anlegen", () => createRecurringFromHint(hint), "btn btn-small btn-outline"));
            actions.append(makeButton("Ausblenden", () => dismissInsight(hint.key)));
            row.append(actions);
            insightsList.append(row);
        });
        if (insightsList.children.length === 0) {
            insightsList.append(emptyItem("Keine Auffälligkeiten in diesem Monat."));
        }
    } catch (error) {
        showMessage(insightsMessage, error.message, true);
    }
}

// ---------- CSV import (#14) and PDF import (#15) ----------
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
const MAX_IMPORT_BYTES = 1024 * 1024;

// Field, label, required, and header words used to preselect a column.
const importFields = [
    { key: "date", label: "Datum", required: true, guess: /datum|date|buchungstag|valuta/i },
    { key: "description", label: "Beschreibung", required: true,
        guess: /beschreibung|verwendungszweck|description|zweck|text|empfänger|auftraggeber|name/i },
    { key: "amount", label: "Betrag", required: true, guess: /betrag|amount|summe|umsatz/i },
    { key: "category", label: "Kategorie (optional)", required: false, guess: /kategorie|category/i },
    { key: "type", label: "Art (optional)", required: false, guess: /^art$|^typ|type|soll.?haben/i }
];

let importData = null;
let previewRows = [];

function resetImport() {
    importData = null;
    previewRows = [];
    importFileForm.reset();
    clearFieldErrors(importFileForm);
    importMapping.replaceChildren();
    importPreview.replaceChildren();
    importMappingCard.hidden = true;
    importPreviewCard.hidden = true;
}

importFileForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const file = importFile.files[0];
    if (!file) {
        showFieldErrors(importFileForm, "import", { file: "Bitte wähle eine CSV- oder PDF-Datei aus." });
        return;
    }
    if (file.size > MAX_IMPORT_BYTES) {
        showFieldErrors(importFileForm, "import", { file: "Die Datei ist zu groß. Erlaubt ist höchstens 1 MB." });
        return;
    }
    clearFieldErrors(importFileForm);
    showMessage(importMessage, "");
    importPreviewCard.hidden = true;

    const body = new FormData();
    body.append("file", file);
    try {
        // PDF statements (#15) are read into the same columns and rows as a CSV file.
        const isPdf = file.name.toLowerCase().endsWith(".pdf");
        importData = await request(isPdf ? "/api/imports/pdf" : "/api/imports/csv", { method: "POST", body });
        renderMapping();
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
        const guess = importData.columns.findIndex((column, index) => !used.has(index) && field.guess.test(column));
        if (guess >= 0) {
            select.value = String(guess);
            used.add(guess);
        }
        select.addEventListener("change", checkImport);
        wrapper.append(label, select);
        importMapping.append(wrapper);
    });
    importMappingCard.hidden = false;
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
            body: JSON.stringify({ rows: importData.rows, mapping })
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

function renderPreview(rows) {
    importPreview.replaceChildren();
    previewRows = rows.map((row) => {
        const tr = document.createElement("tr");
        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.setAttribute("aria-label", `Zeile ${row.rowNumber} übernehmen`);
        const typeSelect = document.createElement("select");
        typeSelect.setAttribute("aria-label", `Art in Zeile ${row.rowNumber}`);
        typeSelect.append(new Option("Ausgabe", "EXPENSE"), new Option("Einnahme", "INCOME"));
        typeSelect.value = row.type;
        const categoryCell = el("td");
        const hint = el("td");
        const state = {
            row,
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

        const checkboxCell = el("td");
        checkboxCell.append(checkbox);
        const typeCell = el("td");
        typeCell.append(typeSelect);
        tr.append(
            checkboxCell,
            el("td", null, String(row.rowNumber)),
            el("td", null, row.transactionDate ? formatDate(row.transactionDate) : "–"),
            el("td", null, row.description || "–"),
            el("td", "numeric", row.amount !== null ? currency.format(row.amount) : "–"),
            typeCell,
            categoryCell,
            hint
        );
        if (state.hardProblem) {
            typeSelect.disabled = true;
            state.categorySelect.disabled = true;
        }
        importPreview.append(tr);
        updatePreviewRow(state, false);
        return state;
    });
    importPreviewCard.hidden = false;
    updateImportSummary();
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
        await Promise.all([loadTransactions(), loadOverview(), loadInsights()]);
    } catch (error) {
        showMessage(importMessage, error.message, true);
        importConfirm.disabled = false;
    }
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
loadInsights();

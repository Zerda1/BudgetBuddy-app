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
const overdueSection = document.querySelector("#overdue-section");
const overdueList = document.querySelector("#overdue-list");
const savingsStatus = document.querySelector("#savings-status");
const savingsForm = document.querySelector("#savings-form");
const savingsId = document.querySelector("#savings-id");
const savingsMessage = document.querySelector("#savings-message");
const savingsList = document.querySelector("#savings-list");
const savingsSubmit = document.querySelector("#savings-submit");
const savingsCancel = document.querySelector("#savings-cancel");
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

const currency = new Intl.NumberFormat("de-DE", { style: "currency", currency: "EUR" });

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

async function loadOpeningBalance() {
    try {
        const balance = await request("/api/opening-balance");
        if (balance.amount !== null) {
            openingAmount.value = balance.amount;
            openingDate.value = balance.effectiveDate;
        }
    } catch (error) {
        showMessage(openingMessage, error.message, true);
    }
}

openingForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (!openingForm.reportValidity()) return;

    try {
        await request("/api/opening-balance", {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                amount: Number(openingAmount.value),
                effectiveDate: openingDate.value
            })
        });
        showMessage(openingMessage, "Dein Startsaldo wurde gespeichert.");
        await loadOverview();
    } catch (error) {
        showMessage(openingMessage, error.message, true);
    }
});

function addSummaryValue(label, value) {
    const term = document.createElement("dt");
    const detail = document.createElement("dd");
    term.textContent = label;
    detail.textContent = value;
    overviewValues.append(term, detail);
}

function renderOccurrences(list, occurrences, emptyText) {
    list.replaceChildren();
    if (occurrences.length === 0) {
        const empty = document.createElement("li");
        empty.textContent = emptyText;
        list.append(empty);
        return;
    }

    occurrences.forEach((occurrence) => {
        const row = document.createElement("li");
        const label = document.createElement("span");
        label.textContent = `${occurrence.date}: ${occurrence.description} · ${occurrence.category} · ${currency.format(occurrence.amount)} · ${typeLabel(occurrence.type)}`;
        row.append(label);
        if (!occurrence.completable) {
            const hint = document.createElement("small");
            hint.textContent = "Erst die frühere Fälligkeit abschließen";
            row.append(hint);
            list.append(row);
            return;
        }
        const button = document.createElement("button");
        button.textContent = occurrence.type === "INCOME" ? "Als erhalten markieren" : "Als bezahlt markieren";
        button.className = "secondary";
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
        addSummaryValue("Einnahmen abgeschlossen", currency.format(overview.completedIncome));
        addSummaryValue("Ausgaben abgeschlossen", currency.format(overview.completedExpenses));
        addSummaryValue("Saldo im Monat", currency.format(overview.completedNet));
        let balanceText = "Noch kein Startsaldo festgelegt";
        if (overview.hasOpeningBalance) {
            balanceText = overview.estimatedBalance === null
                ? `Startsaldo gilt erst ab ${overview.openingDate}`
                : currency.format(overview.estimatedBalance);
        }
        addSummaryValue("Geschätzter Kontostand am Monatsende", balanceText);
        addSummaryValue("Geplante Einnahmen", currency.format(overview.plannedIncome));
        addSummaryValue("Geplante Ausgaben", currency.format(overview.plannedExpenses));
        addSummaryValue("Geplant verbleibend", currency.format(overview.plannedRemaining));
        showMessage(
            overviewMessage,
            overview.hasMonthlyData
                ? ""
                : "Für diesen Monat gibt es noch keine passenden Buchungen oder geplanten Fälligkeiten."
        );
        if (overview.savingsMonthlyNeeded !== null) {
            addSummaryValue("Sparrate für deine Ziele", currency.format(overview.savingsMonthlyNeeded));
            showMessage(
                savingsStatus,
                overview.savingsCovered
                    ? "Das geplant Verbleibende deckt die Sparrate für deine Ziele."
                    : "Das geplant Verbleibende reicht nicht für die Sparrate deiner Ziele.",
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

// Expenses need a category from the fixed list; income may have none.
function fillCategoryOptions() {
    const isIncome = transactionType.value === "INCOME";
    const options = isIncome ? categories.income : categories.expense;
    transactionCategory.replaceChildren();
    const placeholder = document.createElement("option");
    placeholder.value = "";
    placeholder.textContent = isIncome ? "Keine Kategorie" : "Bitte wählen";
    transactionCategory.append(placeholder);
    options.forEach((name) => {
        const option = document.createElement("option");
        option.value = name;
        option.textContent = name;
        transactionCategory.append(option);
    });
    transactionCategory.required = !isIncome;
}

async function loadCategories() {
    try {
        categories = await request("/api/transactions/categories");
        fillCategoryOptions();
    } catch (error) {
        showMessage(transactionMessage, error.message, true);
    }
}

transactionType.addEventListener("change", fillCategoryOptions);

function editTransaction(transaction) {
    clearFieldErrors(transactionForm);
    transactionId.value = transaction.id;
    document.querySelector("#transaction-description").value = transaction.description;
    document.querySelector("#transaction-amount").value = transaction.amount;
    // Set the type first so that the matching category list is shown.
    transactionType.value = transaction.type;
    fillCategoryOptions();
    transactionCategory.value = transaction.category;
    document.querySelector("#transaction-date").value = transaction.transactionDate;
    transactionSubmit.textContent = "Änderungen speichern";
    transactionCancel.hidden = false;
    transactionForm.scrollIntoView({ behavior: "smooth", block: "center" });
}

function resetTransactionForm() {
    transactionForm.reset();
    clearFieldErrors(transactionForm);
    fillCategoryOptions();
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
        if (transactions.length === 0) {
            const empty = document.createElement("li");
            empty.textContent = "Für diesen Monat gibt es noch keine einzelnen Buchungen.";
            transactionList.append(empty);
            return;
        }

        transactions.forEach((transaction) => {
            const row = document.createElement("li");
            const label = document.createElement("span");
            const parts = [transaction.description, transaction.category].filter((part) => part);
            label.textContent = `${transaction.transactionDate}: ${parts.join(" · ") || "ohne Beschreibung"} · ${currency.format(transaction.amount)} · ${typeLabel(transaction.type)}`;
            row.append(label);
            row.append(makeButton("Bearbeiten", () => editTransaction(transaction)));
            row.append(makeButton("Löschen", async () => {
                const name = transaction.description || transaction.category || "diese Buchung";
                if (!window.confirm(`Möchtest du „${name}“ wirklich löschen?`)) return;
                try {
                    await request(`/api/transactions/${transaction.id}`, { method: "DELETE" });
                    showMessage(transactionMessage, "Buchung gelöscht.");
                    await Promise.all([loadTransactions(), loadOverview()]);
                } catch (error) {
                    showMessage(transactionMessage, error.message, true);
                }
            }));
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
        await Promise.all([loadTransactions(), loadOverview()]);
    } catch (error) {
        showFieldErrors(transactionForm, "transaction", error.fieldErrors);
        showMessage(transactionMessage, error.message, true);
    } finally {
        transactionSubmit.disabled = false;
    }
});

transactionCancel.addEventListener("click", resetTransactionForm);

function makeButton(label, action, className = "secondary") {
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
    document.querySelector("#recurring-category").value = item.category;
    document.querySelector("#recurring-type").value = item.type;
    document.querySelector("#recurring-date").value = item.nextOccurrenceDate;
    recurringSubmit.textContent = "Änderungen speichern";
    recurringCancel.hidden = false;
    recurringForm.scrollIntoView({ behavior: "smooth", block: "center" });
}

function resetRecurringForm() {
    recurringForm.reset();
    clearFieldErrors(recurringForm);
    recurringId.value = "";
    document.querySelector("#recurring-date").value = localDate;
    recurringSubmit.textContent = "Monatliche Position anlegen";
    recurringCancel.hidden = true;
}

async function loadRecurringItems() {
    try {
        const items = await request("/api/recurring-items");
        recurringList.replaceChildren();
        if (items.length === 0) {
            const empty = document.createElement("li");
            empty.textContent = "Noch keine wiederkehrenden Positionen angelegt.";
            recurringList.append(empty);
            return;
        }

        items.forEach((item) => {
            const row = document.createElement("li");
            const label = document.createElement("span");
            label.textContent = `${item.description} · ${item.category} · ${currency.format(item.amount)} · ${typeLabel(item.type)} · nächste Fälligkeit ${item.nextOccurrenceDate} · ${item.active ? "aktiv" : "pausiert"}`;
            row.append(label);
            row.append(makeButton("Bearbeiten", () => editRecurringItem(item)));
            row.append(makeButton(item.active ? "Pausieren" : "Fortsetzen", async () => {
                try {
                    await request(`/api/recurring-items/${item.id}/active?value=${!item.active}`, { method: "PATCH" });
                    await Promise.all([loadRecurringItems(), loadOverview()]);
                } catch (error) {
                    showMessage(recurringMessage, error.message, true);
                }
            }));
            row.append(makeButton("Löschen", async () => {
                if (!window.confirm(`Möchtest du „${item.description}“ wirklich löschen?`)) return;
                try {
                    await request(`/api/recurring-items/${item.id}`, { method: "DELETE" });
                    showMessage(recurringMessage, "Wiederkehrende Position gelöscht.");
                    await Promise.all([loadRecurringItems(), loadOverview()]);
                } catch (error) {
                    showMessage(recurringMessage, error.message, true);
                }
            }));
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
        category: document.querySelector("#recurring-category").value,
        type: document.querySelector("#recurring-type").value,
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

function renderSavingsGoal(goal) {
    const row = document.createElement("li");
    const label = document.createElement("span");
    const progress = document.createElement("progress");
    label.textContent = `${goal.name}: ${currency.format(goal.savedAmount)} von ${currency.format(goal.targetAmount)} gespart (${goal.progressPercent} %) · Ziel bis ${goal.targetDate} · `
        + (goal.reached ? "Ziel erreicht!" : `nötig pro Monat: ${currency.format(goal.monthlyAmountNeeded)}`);
    progress.className = "goal-progress";
    progress.max = 100;
    progress.value = goal.progressPercent;
    progress.setAttribute("aria-label", `Fortschritt ${goal.name}`);

    const contribution = document.createElement("input");
    contribution.type = "number";
    contribution.min = "0.01";
    contribution.step = "0.01";
    contribution.className = "contribution-input";
    contribution.placeholder = "Betrag";
    contribution.setAttribute("aria-label", `Einzahlung für ${goal.name} in Euro`);

    row.append(label, progress, contribution);
    row.append(makeButton("Einzahlung erfassen", async () => {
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
    }));
    row.append(makeButton("Bearbeiten", () => editSavingsGoal(goal)));
    row.append(makeButton("Löschen", async () => {
        if (!window.confirm(`Möchtest du das Sparziel „${goal.name}“ wirklich löschen?`)) return;
        try {
            await request(`/api/savings-goals/${goal.id}`, { method: "DELETE" });
            showMessage(savingsMessage, "Sparziel gelöscht.");
            await Promise.all([loadSavingsGoals(), loadOverview()]);
        } catch (error) {
            showMessage(savingsMessage, error.message, true);
        }
    }));
    return row;
}

async function loadSavingsGoals() {
    try {
        const goals = await request("/api/savings-goals");
        savingsList.replaceChildren();
        if (goals.length === 0) {
            const empty = document.createElement("li");
            empty.textContent = "Noch kein Sparziel angelegt.";
            savingsList.append(empty);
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
});

loadOpeningBalance();
loadCategories();
loadRecurringItems();
loadSavingsGoals();
loadOverview();
loadTransactions();

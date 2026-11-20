---
marp: true
theme: default
paginate: true
---

# BudgetBuddy
## MVP · Projektstatus

Stand: 20. November 2026

> Wichtig: Der ausgearbeitete MVP liegt auf `features`; der aktuell ausgecheckte
> Branch `main` enthält diesen Anwendungscode nicht.

Quelle: [Repository main](https://github.com/Zerda1/BudgetBuddy-app/tree/main) ·
[PR #17](https://github.com/Zerda1/BudgetBuddy-app/pull/17)

---

## Problem & Zielgruppe

- **Bedarf:** persönliche Einnahmen und Ausgaben planen und den verfügbaren
  Betrag für einen Monat besser einschätzen.
- **Zielgruppe laut User Stories:** junge Erwachsene, die ihre persönlichen
  Finanzen verwalten.
- **Abgrenzung:** Die Stories belegen den Bedarf als Produktannahme; dokumentierte
  Nutzerinterviews oder Validierungsergebnisse liegen hier nicht vor.

Quelle: [Issue #11](https://github.com/Zerda1/BudgetBuddy-app/issues/11) ·
[Issue #12](https://github.com/Zerda1/BudgetBuddy-app/issues/12) ·
[Issue #13](https://github.com/Zerda1/BudgetBuddy-app/issues/13)

---

## MVP-Ziel & Umfang

**Auf `features` umgesetzt (PR #17):**

- Startsaldo mit Wirksamkeitsdatum
- Monatlich wiederkehrende Einnahmen und Fixkosten
- Monatsübersicht mit abgeschlossenen und geplanten Beträgen

**Nicht Teil dieser Umsetzung:** CSV-Import, Einzelbuchungen und Bankanbindung.

**Branch-Status:** `main` steht bei Commit `913d27d` und enthält README sowie
Teamprofile. PR #17 wurde nach `features` gemergt (Commit `23b4825`).

Quelle: [PR #17](https://github.com/Zerda1/BudgetBuddy-app/pull/17) ·
[main](https://github.com/Zerda1/BudgetBuddy-app/tree/main) ·
[features](https://github.com/Zerda1/BudgetBuddy-app/tree/features) ·
[Issue #14: CSV-Import](https://github.com/Zerda1/BudgetBuddy-app/issues/14)

---

## Startsaldo

- Ein Startbetrag inklusive Null- oder Negativsaldo und Datum erfassen.
- Spätere abgeschlossene Einnahmen und Ausgaben fließen in die Schätzung ein.
- Der Wert ist ausdrücklich eine Schätzung, kein Live-Kontostand der Bank.

Diese Funktion ist im MVP auf `features` enthalten, aber nicht im aktuellen
Checkout `main`.

Quelle: [Issue #11](https://github.com/Zerda1/BudgetBuddy-app/issues/11) ·
[MVP-README auf features](https://github.com/Zerda1/BudgetBuddy-app/blob/features/README.md)

---

## Wiederkehrende Positionen

- Monatliche Einnahmen oder Fixkosten mit Beschreibung, Betrag, Kategorie und
  nächster Fälligkeit erfassen.
- Positionen bearbeiten, pausieren, fortsetzen oder löschen.
- Eine Fälligkeit als erhalten oder bezahlt markieren; sie wird als
  abgeschlossene Buchung erfasst.
- Die nächste Fälligkeit wird für den Folgemonat geplant.

Verhalten laut Story und MVP-Dokumentation auf `features`; auf `main` derzeit
nicht verfügbar.

Quelle: [Issue #12](https://github.com/Zerda1/BudgetBuddy-app/issues/12) ·
[MVP-README auf features](https://github.com/Zerda1/BudgetBuddy-app/blob/features/README.md)

---

## Monatsübersicht

- Monat auswählen und abgeschlossene Einnahmen und Ausgaben getrennt ansehen.
- Geplante wiederkehrende Positionen und den geplanten Restbetrag einbeziehen.
- Geschätzten Kontostand aus Startsaldo und abgeschlossenen Buchungen darstellen.
- Geplante Beträge verändern den geschätzten Kontostand nicht vor der
  Bestätigung.

Die Monatsübersicht gehört zum MVP auf `features`; Einzelbuchungen und
Bankanbindung sind darin nicht enthalten.

Quelle: [Issue #13](https://github.com/Zerda1/BudgetBuddy-app/issues/13) ·
[MVP-README auf features](https://github.com/Zerda1/BudgetBuddy-app/blob/features/README.md)

---

## Technology Stack

- **Java 21** · **Spring Boot 3.4.13** · **Maven**
- PostgreSQL; lokal flüchtiges H2. Spring Boot liefert die HTML-/CSS-/JS-Oberfläche.

## Architecture

- Eine Spring-Boot-Anwendung: Browser → `/api` REST → Services → JPA-Repositories.
- Keine Bankanbindung.

Quelle: [MVP-README](https://github.com/Zerda1/BudgetBuddy-app/blob/features/README.md) ·
[pom.xml](https://github.com/Zerda1/BudgetBuddy-app/blob/features/backend/pom.xml)

---

## Testing

- **5 Tests:** fünf `@Test`-Methoden im Integrationstest manuell gezählt.
- **CI erfolgreich:** `features`, 6.11.2026, Commit `23b4825`.
- CI-Ergebnis für `main`: not available.

Quelle: [Integrationstest](https://github.com/Zerda1/BudgetBuddy-app/blob/features/backend/src/test/java/com/budgetbuddy/openingbalance/OpeningBalanceIntegrationTest.java) ·
[CI-Lauf](https://github.com/Zerda1/BudgetBuddy-app/actions/runs/42292011428)

## KPIs

- Messwerte: **not available** · Zielwerte: **not available**.
- Vorschläge (nicht instrumentiert): Startsaldo gesetzt, Position angelegt,
  Monatsübersicht erneut genutzt.
- Nächste Schritte: MVP nach `main` überführen, KPI-Ziele festlegen,
  CSV-Import (#14) priorisieren.

Quelle: [main](https://github.com/Zerda1/BudgetBuddy-app/tree/main) ·
[Issue #14](https://github.com/Zerda1/BudgetBuddy-app/issues/14)

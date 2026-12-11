---
marp: true
theme: default
paginate: true
lang: de
---

# BudgetBuddy

### [Ein Satz: Was hilft BudgetBuddy Nutzer:innen zu tun?]

[Projektpräsentation · Datum oder Anlass]

**Quelle:** `README.md` — Project Description, Product scope

---

# Für wen und welches Problem?

- **Zielgruppe:** [Aus README.md — Product scope]
- **Bedarf:** [Nur den dokumentierten Produktzweck nennen; keine Nutzerforschung erfinden]
- **Wichtig:** [Eine klare Kernaussage]

**Quelle:** `README.md` — Product scope

---

# Die Lösung und ihr Rahmen

- **BudgetBuddy bietet:** [Persönlicher Monatsbudget-Überblick]
- **Im MVP:** [Manuelle Einnahmen und Ausgaben, Fixkosten, Startsaldo und Übersicht]
- **Nicht im MVP:** [Bankverbindung und gemeinsame Haushaltsbudgets]

**Quelle:** `README.md` — Product scope, One application entry point

---

# So funktioniert der Budget-Überblick

1. [Startsaldo und Datum eintragen]
2. [Einmalige oder wiederkehrende Buchungen erfassen]
3. [Monat auswählen und geplante sowie abgeschlossene Werte ansehen]

**Quelle:** `README.md` — MVP implementation; `backend/src/main/resources/static/index.html`

---

# Was der MVP heute kann

- [Implementierte Funktion 1]
- [Implementierte Funktion 2]
- [Implementierte Funktion 3]

> Nur Funktionen aufführen, die sich im aktuellen Quellcode nachweisen lassen.

**Quelle:** [Aktuelle Frontend- und Backend-Dateien eintragen]

---

# Wie die App aufgebaut ist

- **Oberfläche:** [HTML, CSS und JavaScript; von Spring Boot ausgeliefert]
- **Backend:** [Java- und Spring-Boot-Version aus `backend/pom.xml`]
- **Datenbank:** [Produktionsstandard und lokale Entwicklungsdatenbank]

**Quelle:** `backend/pom.xml`; `backend/src/main/java/com/budgetbuddy/BudgetBuddyApplication.java`; `README.md` — Run locally

---

# Was Zahlen bedeuten — und was nicht

- Der angezeigte Kontostand ist eine **Schätzung**, kein Live-Bankstand.
- Die Berechnung beruht auf den erfassten und bestätigten Buchungen.
- [Lokale Speichergrenze oder weitere bestätigte Einschränkung nennen.]

**Quelle:** `README.md` — Product scope, Run locally; `backend/src/main/java/com/budgetbuddy/overview/MonthlyOverviewService.java`

---

# Was als Nächstes geplant ist

- **Als Nächstes:** [Nur aktuell dokumentierte Roadmap-Punkte]
- **Später:** [Nur ausdrücklich als später markierte Punkte]
- Keine Liefertermine oder Zusagen ergänzen, die nicht dokumentiert sind.

**Quelle:** `README.md` — Next planned features

---

# Team und nächster Schritt

**Team:** [Namen und Rollen aus README.md — Team Members]

### [Kurzer Abschluss oder konkrete Demo-Einladung]

**Quelle:** `README.md` — Team Members

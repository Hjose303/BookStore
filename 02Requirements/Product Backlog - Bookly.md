# Bookly - Product Backlog (Olivo Cultural)

Structured documentation of the Kanban / Scrum board for the **Olivo Cultural** bookstore management system.

## Board Summary

| Column / Status | Card Count | Modules Involved |
| :--- | :---: | :--- |
| **Product Backlog** | 7 | Calculations (`CALC`) |
| **Sprint Backlog** | 4 | Administration (`ADM`), Calculations (`CALC`), Sales (`VEN`) |
| **In Progress** | 3 | Sales (`VEN`) |
| **Testing / Review** | 4 | Inventory (`INV`), Purchases (`COM`) |
| **Done** | 2 | Inventory (`INV`) |
| **Total** | **20** | **5 Modules** |

## Label Conventions

* 🟢 **Green (`CALC`):** Calculations & Business Logic
* 🔵 **Blue (`INV`):** Inventory & Product Management
* 🟠 **Orange (`COM`):** Purchases & Suppliers (Recyclers)
* 🟣 **Purple (`VEN`):** Sales, Customers & Invoicing
* 🔴 **Red (`ADM`):** Security & Administration

---

## 1. Product Backlog (7 Cards)

Prioritized pending tasks for upcoming sprints.

### 🟢 `[CALC-03]` Weekly and Monthly Profit Calculation
* **User Story:** As an administrator, I want to calculate net profit filtered by week and by month, so that I can evaluate financial performance across different time periods.
* **Acceptance Criteria:**
  * [ ] Filter sales and purchases by weekly date range.
  * [ ] Filter sales and purchases by monthly date range.
  * [ ] Calculate net profit for each period.
  * [ ] Verify edge cases across week and month boundaries.

### 🟢 `[CALC-04]` Available Stock Calculation (Inventory Levels)
* **User Story:** As an administrator, I want book and magazine stock levels to update automatically when purchases or sales are recorded (`Stock + Purchases - Sales`), so that I know how many units remain available.
* **Acceptance Criteria:**
  * [ ] Add incoming units when a purchase is recorded.
  * [ ] Subtract sold units when a sale is recorded.
  * [ ] Block or warn if a sale exceeds available stock.
  * [ ] Verify inventory consistency across multiple movements.

### 🟢 `[CALC-05]` Total Sales Income Calculation
* **User Story:** As an administrator, I want to sum total income generated from sales, broken down by payment method (**Cash** and **Bank Transfer**), so that I can reconcile cash and transactions.
* **Acceptance Criteria:**
  * [ ] Sum the total amount of recorded sales.
  * [ ] Group and sum amounts by payment method (cash / transfer).
  * [ ] Filter results by date or period.
  * [ ] Validate that the sum by payment method matches total income.

### 🟢 `[CALC-06]` Total Purchase Expenses Calculation
* **User Story:** As an administrator, I want to calculate the total amount spent on purchases from suppliers (recyclers), so that I can control inventory acquisition costs.
* **Acceptance Criteria:**
  * [ ] Calculate cost per purchase (`Quantity × Unit Cost` or purchase amount).
  * [ ] Sum total expenses for the selected period.
  * [ ] Link expenses to their respective supplier.
  * [ ] Test with book and magazine purchases.

### 🟢 `[CALC-07]` Best-Selling Products Ranking Calculation
* **User Story:** As an administrator, I want to see books and magazines ranked by total units sold, so that I can identify the titles in highest demand.
* **Acceptance Criteria:**
  * [ ] Group sold units by book or magazine.
  * [ ] Sort products from highest to lowest units sold.
  * [ ] Distinguish or filter between books and magazines.
  * [ ] Test with ties in units sold.

### 🟢 `[CALC-08]` Customer Purchase Frequency Calculation
* **User Story:** As an administrator, I want to calculate how frequently each customer buys (for example, every 15 days or every month), so that I can identify repeat customers.
* **Acceptance Criteria:**
  * [ ] Record and query each customer's purchase/visit dates.
  * [ ] Calculate the interval or average days between purchases.
  * [ ] Classify or display frequency (e.g., biweekly, monthly).
  * [ ] Test with single-purchase and repeat customers.

### 🟢 `[CALC-09]` Inventory Movement Balance Calculation
* **User Story:** As an administrator, I want to count how many books or magazines were added and how many were sold over a weekly or monthly period, so that I can summarize inventory movement.
* **Acceptance Criteria:**
  * [ ] Count total units added via purchases/entries in the period.
  * [ ] Count total units outgoing via sales in the period.
  * [ ] Display the net unit balance for the period.
  * [ ] Test with weekly and monthly periods.

---

## 2. Sprint Backlog (4 Cards)

Tasks committed for execution in the current sprint.

### 🔴 `[ADM-01]` Administrator Authentication
* **User Story:** As an administrator, I want to log into the system using a username and password, so that access to inventory, purchases, sales, and financial calculations is restricted exclusively to authorized administration.
* **Acceptance Criteria:**
  * [ ] Build login screen with username and password fields.
  * [ ] Validate credentials against stored administrator account.
  * [ ] Block access to system modules until authentication succeeds.
  * [ ] Display clear error message on invalid credentials.

### 🟢 `[CALC-01]` Sale Subtotal and Total Calculation
* **User Story:** As an administrator, I want the system to calculate the subtotal for each item (`Quantity × Price` based on wholesale or retail pricing) and the total for the Internal Sales Note, so that I get accurate transaction amounts.
* **Acceptance Criteria:**
  * [ ] Calculate line subtotal based on pricing tier (wholesale/retail).
  * [ ] Sum line subtotals to get the total sale amount.
  * [ ] Validate positive quantities and prices.
  * [ ] Test with single-item and multi-item sales.

### 🟣 `[VEN-04]` Generate Sales Report
* **User Story:** As an administrator, I want to generate and view a detailed report of completed sales, so that I can review historical transactions, sold items, and income breakdowns.
* **Acceptance Criteria:**
  * [ ] Query completed sales with date, customer, items sold, payment method, and total.
  * [ ] Support filtering sales report by date range (weekly/monthly).
  * [ ] Display summary totals alongside itemized sales rows.
  * [ ] Verify accuracy against individual Internal Sales Notes.

### 🟢 `[CALC-02]` Net Profit Calculation (Sales vs. Purchases)
* **User Story:** As an administrator, I want to compare total sales against total purchases from suppliers (recyclers) to calculate net profit (`Income - Expenses`), so that I know whether the business is making a profit or a loss.
* **Acceptance Criteria:**
  * [ ] Retrieve total accumulated sales income.
  * [ ] Retrieve total accumulated purchase expenses.
  * [ ] Calculate the difference (`Income - Expenses`).
  * [ ] Test scenarios with positive profit and negative profit (loss).

---

## 3. In Progress (3 Cards)

Tasks currently under active development.

### 🟣 `[VEN-01]` Manage Customers
* **User Story:** As an administrator, I want to register and view basic customer information including their name and visit/purchase dates, so that I can link sales to customers and track repeat visits.
* **Acceptance Criteria:**
  * [ ] Create customer registration fields (name and visit date).
  * [ ] Store customer profile and history of visit dates.
  * [ ] Allow selecting an existing customer or adding a new one during a sale.
  * [ ] Verify customer visit history updates on each transaction.

### 🟣 `[VEN-02]` Record Sale with Selectable Pricing & Payment Method
* **User Story:** As an administrator, I want to record a sale by selecting **wholesale** or **retail** pricing and the payment method (**Cash** or **Bank Transfer**), so that every sale reflects the exact commercial terms applied.
* **Acceptance Criteria:**
  * [ ] Allow adding multiple items (books/magazines) and quantities to a sale.
  * [ ] Add selector for pricing tier (wholesale vs. retail) and payment method (Cash vs. Bank Transfer).
  * [ ] Validate stock availability before confirming the sale.
  * [ ] Save sale record and trigger stock deduction (`CALC-04`).

### 🟣 `[VEN-03]` Generate Internal Sales Note
* **User Story:** As an administrator, I want to generate an Internal Sales Note displaying item number, description, quantity, unit price, total amount, and a customizable **footer note**, so that I can issue a clear receipt for every sale.
* **Acceptance Criteria:**
  * [ ] Format receipt layout with item number, description, quantity, price, and calculated totals (`CALC-01`).
  * [ ] Include customer name, date, and payment method on the receipt.
  * [ ] Add editable footer note field at the bottom of the sales note.
  * [ ] Verify generation/export of the complete sales note.

---

## 4. Testing / Review (4 Cards)

Completed features undergoing validation and quality assurance.

### 🔵 `[INV-02]` Register Journals (Magazines / Comics)
* **User Story:** As an administrator, I want to register magazines and comics with their name, retail price (PVP), and available quantity, so that non-book publications are tracked in the inventory.
* **Acceptance Criteria:**
  * [ ] Create input form/fields for magazine name, retail price (PVP), and quantity.
  * [ ] Validate non-empty name and positive numeric values.
  * [ ] Save magazine record to persistent storage.
  * [ ] Verify magazine appears properly differentiated from books.

### 🔵 `[INV-04]` Search Products by Title and Author
* **User Story:** As an administrator, I want to search and filter books or magazines by **title** or **author**, so that I can quickly check availability and pricing during customer inquiries.
* **Acceptance Criteria:**
  * [ ] Implement case-insensitive partial search by title/name.
  * [ ] Implement case-insensitive partial search by author.
  * [ ] Display matching items with their price, condition, and current stock.
  * [ ] Test with exact matches, partial text, and no-match queries.

### 🟠 `[COM-01]` Manage Suppliers
* **User Story:** As an administrator, I want to register and consult supplier (recycler) information, so that I can track who supplies books and magazines to the bookstore.
* **Acceptance Criteria:**
  * [ ] Create form/interface to register supplier details (name and contact/identifier).
  * [ ] Store supplier records in persistent storage.
  * [ ] Display list of registered suppliers for selection during purchases.
  * [ ] Prevent duplicate supplier entries.

### 🟠 `[COM-02]` Record Supplier Purchase
* **User Story:** As an administrator, I want to record purchases made from suppliers (recyclers) specifying the acquired products, quantities, and acquisition cost, so that incoming inventory and purchase expenses are documented.
* **Acceptance Criteria:**
  * [ ] Select supplier and acquired books/magazines.
  * [ ] Enter purchased quantities and acquisition cost.
  * [ ] Save purchase transaction with date and trigger stock increment (`CALC-04`).
  * [ ] Verify purchase record appears in expense history.

---

## 5. Done (2 Cards)

Completed and verified features.

### 🔵 `[INV-01]` Register Books
* **User Story:** As an administrator, I want to register books with their title, author, retail price (PVP), available quantity, and condition (**New** or **Used**), so that I can maintain an accurate catalog of book inventory.
* **Acceptance Criteria:**
  * [x] Create input form/fields for title, author, retail price (PVP), quantity, and condition (New/Used).
  * [x] Validate required fields and positive numeric values for price and quantity.
  * [x] Save book record to persistent storage.
  * [x] Verify registration of both new and used books.

### 🔵 `[INV-03]` View General Inventory
* **User Story:** As an administrator, I want to consult a complete list of all registered books and magazines along with their current stock levels and prices, so that I can inspect overall inventory availability at a glance.
* **Acceptance Criteria:**
  * [x] Retrieve all books and magazines from storage.
  * [x] Display item type, title/name, author (if applicable), condition, price, and available stock.
  * [x] Handle empty inventory state gracefully.
  * [x] Verify real-time reflection of stock updates.
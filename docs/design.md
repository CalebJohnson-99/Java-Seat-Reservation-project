# Design

## Problem Description
The program is a Java Swing Theater Seat Reservation System for a 30-seat theater. The user can view a grid of all 30 seats, reserve open seats for customers, cancel existing reservations, search by seat ID or customer name, and see live counts for open seats, reserved seats, and total revenue. All reservations are loaded from `data/reservations.txt` when the program starts and saved automatically whenever a seat is reserved or canceled.

## Data Design & Collections
The theater has 30 seats arranged in 5 rows (1–5) and 6 columns (A–F), giving seat IDs from `1A` to `5F`. Each seat has a category and price based on its row:
* Rows 1–2 (`1A`–`2F`): Premium — \$25.00
* Rows 3–4 (`3A`–`4F`): Standard — \$18.00
* Row 5 (`5A`–`5F`): Economy — \$12.00

Each seat is stored as a `Seat` object with fields for `seatId`, `row`, `column`, `category`, `price`, `reserved`, and `customerName`.

I will use a `LinkedHashMap<String, Seat>` to store all 30 seats using the seat ID as the key. This lets me look up any seat directly while keeping the seats in order from `1A` to `5F`. I will also use a `LinkedHashMap<String, JButton>` to update seat buttons on the screen, and an `ArrayList<Seat>` to collect matching seats during customer name searches.

## Class Structure & Key Methods
The program will be organized into three classes:

  1.`Seat`: Represents one theater seat.
`Seat(int row, char column)` — sets the seat ID, assigns the category and price from the row, and sets it as available.
`reserve(String customerName)` — marks the seat reserved and saves the customer's name.
`cancel()` — clears the customer's name and marks the seat available.
`toFileString()` — formats the seat's data as one line for saving to the file.

  2.`ReservationFrame extends JFrame`: Inherits from `JFrame` to build the GUI window and run the reservation logic.
  `initializeSeats()` — creates the 30 `Seat` objects (`1A`–`5F`) and adds them to `seatMap`.
   `loadReservations()` and `saveReservations()` — loads and saves seat data in `data/reservations.txt`.
   `initComponents()` — creates the panels, seat buttons, text boxes, labels, and button click listeners.
   `selectSeat(String seatId)` — highlights the selected seat and displays its info on the side panel.
   `handleReserve()` and `handleCancel()` — checks input, reserves or cancels the selected seat, saves the file, and updates the display.
   `handleSearch()` — searches by seat ID or customer name and highlights matching seats.
   `updateSummary()` and `refreshSeatGrid()` — recalculates seat counts and revenue, and updates button colors and text.

  3.`Main`: Contains `main` to launch `ReservationFrame` on the Swing thread.

## GUI Layout
The main window uses a `BorderLayout` split into four areas:
  Top: A search bar with radio buttons to choose between Seat ID or Customer Name, a search text field, a Search button, and a Reset button.
  Center: A 5×6 grid of buttons representing all 30 seats (`1A`–`5F`), with a stage banner at the top and row tier labels on the side. Open seats are colored green with their seat ID and price, reserved seats are colored red with `[RESERVED]`, and the currently selected seat has a blue border.
  Right: A side panel divided into two sections. The top section displays the selected seat's ID, category, price, status, a customer name text field, and Reserve Seat / Cancel Seat buttons. The bottom section displays the live reservation summary (total seats, reserved seats, available seats, and total revenue).
  Bottom: A status bar label that shows confirmation messages and file load/save updates.

## Program Flow & Workflows
  Program Flow: Start -> Create 30 seats -> Load `data/reservations.txt` -> Build GUI & calculate summary -> Wait for user action -> Update seat & save file -> Refresh GUI & summary -> Repeat until closed.

  Reserve: Click an open seat, enter a customer name, and click Reserve Seat. If a valid seat is selected and the name isn't blank, the seat is reserved, saved to the file, and the grid and summary update.
  Cancel: Click a reserved seat, click Cancel Seat, and confirm. The seat is cleared, saved to the file, and the grid and summary update.
  Search: Choose Seat ID or Customer Name, enter a query, and click Search. Searching by Seat ID highlights that seat and shows its details. Searching by Customer Name highlights all matching reserved seats (case-insensitive, partial match) and lists them. Clicking Reset clears the highlight.
  Summary: Loops through `seatMap` after every change to count reserved seats, calculate available seats (`30 - reserved`), and add up the price of all reserved seats for total revenue.

## File Format (`data/reservations.txt`)
Reservations are saved in `data/reservations.txt` with one seat per line using a pipe (`|`) delimiter so commas or spaces in names don't break the columns.

Format: `seatId|row|category|price|reserved|customerName`

## Exception Handling
  `FileNotFoundException`: If `data/reservations.txt` doesn't exist on startup, catch it, start with all 30 seats open, and show a status message.
  `NumberFormatException`: If a row or price value in the file isn't a valid number, skip that line and show a warning dialog.
  Malformed Records: If a line is missing fields, has an invalid seat ID, or is marked reserved with no customer name, skip the line and warn the user.
  `IOException`: If reading or writing the file fails, catch it and show an error dialog so the user knows the file wasn't saved.

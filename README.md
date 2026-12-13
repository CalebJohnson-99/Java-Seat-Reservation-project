# theater-seat-reservation-system

## Program Description
This program is a Java Swing desktop application for managing seat bookings in a 30-seat theater (`1A`–`5F`). Users can view a color-coded grid of all 30 seats, reserve open seats for customers, cancel existing reservations, search by seat ID or customer name, and view live occupancy and revenue totals. Rows 1–2 are Premium (\$25.00), rows 3–4 are Standard (\$18.00), and row 5 is Economy (\$12.00). All reservations automatically load from `data/reservations.txt` on startup and save whenever a change is made.

## Compiling
1. Open the project folder in IntelliJ IDEA.
2. Open `src/Main.java`.
3. Click the green play button on the left side of the screen.

## File Format (`data/reservations.txt`)
Reservations are saved in `data/reservations.txt` with one seat per line separated by a pipe (`|`) character:
`seatId|row|category|price|reserved|customerName`

## Known Issues
The program relies on the local `data/reservations.txt` file path relative to the project root directory. If `Main` is run from inside the `src` folder instead of the root folder, it will create a separate `src/data/reservations.txt` file.

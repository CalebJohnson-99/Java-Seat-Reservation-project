# Pseudocode

## Main Method
1. Start the application on the Swing event thread.
2. Create a new ReservationFrame window and make it visible on the screen.

## Seat Initialization and Pricing
Method initializeSeats:
1. Create an empty ordered map named seatMap to store seats by their seat ID.
2. Loop row from 1 to 5:
    a. Loop column from 'A' to 'F':
        1. Combine row and column into a seatId string (for example, "1A").
        2. Check the row number to assign category and price:
            - If row is 1 or 2, set category to "Premium" and price to 25.00.
            - Else if row is 3 or 4, set category to "Standard" and price to 18.00.
            - Otherwise (row 5), set category to "Economy" and price to 12.00.
        3. Create a new Seat object with seatId, row, column, category, price, reserved set to false, and customerName set to empty.
        4. Store the seatId and Seat object in seatMap.

## Loading Reservations from File
Method loadReservations (Accepts: filePath string):
1. Try to open the file at filePath for reading:
    a. Initialize a skippedCount counter to 0.
    b. Loop through each line in the file until the end:
        1. Trim extra spaces from the line; if the line is empty, skip to the next line.
        2. Split the line using the "|" character into an array of parts.
        3. If there are fewer than 5 parts, add 1 to skippedCount and skip to the next line.
        4. Extract seatId (converted to uppercase) and try to parse row as an integer and price as a decimal number.
            - If parsing fails (NumberFormatException), add 1 to skippedCount and skip to the next line.
        5. Read the reserved flag ("true" or "false") and the customerName (if present).
        6. Validate the record:
            - If seatId does not exist in seatMap, or if reserved is true while customerName is blank, add 1 to skippedCount and skip to the next line.
        7. Look up the Seat in seatMap using seatId:
            - If reserved is true, call the seat's reserve method with customerName.
            - Otherwise, call the seat's cancel method.
    c. Close the file.
    d. If skippedCount is greater than 0, show a warning message letting the user know malformed lines were skipped.
    e. Update the status bar to show that reservations loaded.
2. Catch FileNotFoundException:
    - Update the status bar to show no save file was found and all 30 seats are starting open.
3. Catch IOException:
    - Show an error message dialog letting the user know the file could not be read.

## Saving Reservations to File
Method saveReservations (Accepts: filePath string):
1. Try to ensure the "data" folder exists and open filePath for writing:
    a. Loop through every Seat object in seatMap:
        1. Format the seat's fields as "seatId|row|category|price|reserved|customerName".
        2. Write the formatted line to the file.
    b. Close the file.
2. Catch IOException:
    - Show an error message dialog letting the user know changes could not be saved to disk.

## Updating the GUI and Selecting a Seat
Method refreshSeatGrid:
1. Loop through every Seat object in seatMap:
    a. Get the matching JButton for that seatId.
    b. If the seat is reserved:
        - Set the button color to red and set its text to show the seatId and "[RESERVED]".
    c. Otherwise (the seat is open):
        - Set the button color to green and set its text to show the seatId and price.
    d. Update the button border:
        - If seatId matches selectedSeatId, give it a blue border.
        - Else if seatId is in the highlighted search list, give it an orange border.
        - Otherwise, use the default border.

Method selectSeat (Accepts: seatId string):
1. Set selectedSeatId to seatId and look up the Seat in seatMap.
2. Display the seat's ID, category, and price in the right-hand details panel.
3. If the seat is reserved:
    - Display "Reserved" and the customerName, disable the Reserve button, and enable the Cancel button.
4. Otherwise:
    - Display "Available", clear the customer name text box, enable the Reserve button, and disable the Cancel button.
5. Call refreshSeatGrid to update button highlights.

## Reserving a Seat
Method handleReserve:
1. Check if selectedSeatId is empty; if so, show a warning message and stop.
2. Look up the selected Seat in seatMap; if it is already reserved, show an error message and stop.
3. Read and trim the text from the customer name input box:
    - If the name is blank, show a warning message and stop.
    - If the name contains the "|" character, show a warning message and stop.
4. Call the seat's reserve method with the customer's name.
5. Call saveReservations to write the updated list to "data/reservations.txt".
6. Call updateSummary and selectSeat to refresh the screen, and update the status bar.

## Canceling a Reservation
Method handleCancel:
1. Check if selectedSeatId is empty; if so, show a warning message and stop.
2. Look up the selected Seat in seatMap; if it is not currently reserved, show an error message and stop.
3. Show a confirmation dialog asking the user to confirm canceling the reservation for that customer and seat:
    - If the user selects No, stop without making changes.
4. Call the seat's cancel method to clear the customer name and mark the seat open.
5. Call saveReservations to write the updated list to "data/reservations.txt".
6. Call updateSummary and selectSeat to refresh the screen, and update the status bar.

## Searching Reservations
Method handleSearch:
1. Read and trim the search query from the search text box; if it is blank, show a warning message and stop.
2. Clear any previous search highlights.
3. Check which search option is selected:
    a. If searching by Seat ID:
        1. Convert the query to uppercase.
        2. If seatMap contains that seatId:
            - Highlight that seat, call selectSeat to display its details, and show a dialog with its status and customer name.
        3. Otherwise:
            - Show an error dialog stating that the seat ID does not exist.
    b. If searching by Customer Name:
        1. Create an empty list named matchingSeats and convert the query to lowercase.
        2. Loop through every Seat in seatMap:
            - If the seat is reserved and its customerName (in lowercase) contains the search query, add the seat to matchingSeats and mark it for highlighting.
        3. Call refreshSeatGrid to highlight all matching seats on the grid.
        4. If matchingSeats is empty, show a message saying no matching reservations were found.
        5. Otherwise, display a dialog listing all matching seats and customer names, and update the status bar.

## Calculating the Summary
Method updateSummary:
1. Set totalSeats to the total count of seats in seatMap (30).
2. Initialize reservedCount to 0 and totalRevenue to 0.00.
3. Loop through every Seat in seatMap:
    a. If the seat is reserved:
        - Add 1 to reservedCount.
        - Add the seat's price to totalRevenue.
4. Calculate availableCount by subtracting reservedCount from totalSeats.
5. Update the summary labels on the screen with totalSeats, reservedCount, availableCount, and formatted totalRevenue.

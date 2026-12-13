# Test Plan

Test 1 (Startup with missing file): Input: Delete `data/reservations.txt` and launch `Main`. Expected result: Program opens without crashing, all 30 seats are green and available, revenue is $0.00, and status bar shows no save file was found. Actual result: Matched expected. Pass

Test 2 (Pricing tiers by row): Input: Click seat `1A` (Row 1), seat `3C` (Row 3), and seat `5F` (Row 5). Expected result: `1A` shows Premium ($25.00), `3C` shows Standard ($18.00), and `5F` shows Economy ($12.00). Actual result: Matched expected. Pass

Test 3 (Reserve an open seat): Input: Select `1A`, enter `"Alice Johnson"`, and click Reserve Seat. Expected result: `1A` turns red (`[RESERVED]`), summary updates to 1 reserved, 29 available, and $25.00 revenue, and `data/reservations.txt` saves the booking. Actual result: Matched expected. Pass

Test 4 (Prevent double-booking): Input: Click reserved seat `1A`. Expected result: Reserve Seat button is disabled and the customer name box is locked so the seat cannot be double-booked. Actual result: Matched expected. Pass

Test 5 (Reject blank or invalid customer name): Input: Select open seat `2B`, leave customer name blank (or include `|`), and click Reserve Seat. Expected result: Warning dialog appears, seat `2B` stays available, and `data/reservations.txt` does not change. Actual result: Matched expected. Pass

Test 6 (Cancel an existing reservation): Input: Select reserved seat `1A`, click Cancel Seat, and click Yes to confirm. Expected result: `1A` turns back to green and available, customer name clears, summary updates to 0 reserved, 30 available, and $0.00 revenue, and `data/reservations.txt` updates. Actual result: Matched expected. Pass

Test 7 (Search by valid Seat ID): Input: Select Seat ID radio button, enter `3d`, and click Search. Expected result: Seat `3D` is highlighted on the grid, selected in the details panel, and a dialog displays its category, price, and status. Actual result: Matched expected. Pass

Test 8 (Search by invalid Seat ID): Input: Select Seat ID radio button, enter `9Z`, and click Search. Expected result: Error dialog appears stating seat `9Z` does not exist (valid range `1A`–`5F`). Actual result: Matched expected. Pass

Test 9 (Search by Customer Name): Input: Reserve `2A` and `4B` for `"Alice Smith"`, select Customer Name radio button, enter `"alice"`, and click Search. Expected result: Both `2A` and `4B` highlight on the grid and a dialog lists both matching reservations. Actual result: Matched expected. Pass

Test 10 (Persistence across restarts): Input: Reserve `1A` ($25.00) and `5A` ($12.00), close the program, and run `Main` again. Expected result: Both seats load back as reserved and red with their customer names, and summary shows 2 reserved, 28 available, and $37.00 revenue. Actual result: Matched expected. Pass

Test 11 (Malformed file record handling): Input: Add a corrupted line (`BAD|99|row` and `2C|2|Premium|badPrice|true|Bob`) to `data/reservations.txt` and run `Main`. Expected result: Program skips the bad lines, displays a warning dialog that malformed records were skipped, and still loads all valid seats cleanly. Actual result: Matched expected. Pass

# Pseudocode

## 1. Seat Initialization & Pricing Assignment
```text
FUNCTION initializeSeats():
    CREATE empty ordered map seatMap
    FOR row FROM 1 TO 5:
        FOR column FROM 'A' TO 'F':
            SET seatId = STRING(row) + STRING(column)
            IF row == 1 OR row == 2:
                SET category = "Premium"
                SET price = 25.00
            ELSE IF row == 3 OR row == 4:
                SET category = "Standard"
                SET price = 18.00
            ELSE:
                SET category = "Economy"
                SET price = 12.00
            END IF

            CREATE Seat object with (seatId, row, column, category, price, reserved = FALSE, customerName = "")
            PUT (seatId, Seat) into seatMap
        END FOR
    END FOR
END FUNCTION
```

## 2. File Loading & Error Handling
```text
FUNCTION loadReservations(filePath):
    TRY:
        OPEN filePath for reading
        SET skippedCount = 0

        FOR EACH line IN file:
            TRIM whitespace from line
            IF line is empty:
                CONTINUE to next line
            END IF

            SPLIT line by "|" INTO parts
            IF length of parts < 5:
                INCREMENT skippedCount
                CONTINUE to next line
            END IF

            SET seatId = TRIM(parts) TO UPPERCASE
            TRY:
                PARSE row = INTEGER(TRIM(parts))
                PARSE price = DOUBLE(TRIM(parts))
            CATCH NumberFormatException:
                INCREMENT skippedCount
                CONTINUE to next line
            END TRY

            SET reservedText = TRIM(parts) TO LOWERCASE
            IF reservedText != "true" AND reservedText != "false":
                INCREMENT skippedCount
                CONTINUE to next line
            END IF
            SET isReserved = (reservedText == "true")

            SET customerName = ""
            IF length of parts >= 6:
                SET customerName = TRIM(parts)
            END IF

            IF seatMap DOES NOT CONTAIN seatId:
                INCREMENT skippedCount
                CONTINUE to next line
            END IF
            IF isReserved == TRUE AND customerName is empty:
                INCREMENT skippedCount
                CONTINUE to next line
            END IF

            GET seat FROM seatMap USING seatId
            IF isReserved == TRUE:
                CALL seat.reserve(customerName)
            ELSE:
                CALL seat.cancel()
            END IF
        END FOR

        CLOSE file
        IF skippedCount > 0:
            DISPLAY warning dialog: skippedCount + " malformed record(s) skipped."
        END IF
        UPDATE status bar: "Reservations loaded."

    CATCH FileNotFoundException:
        UPDATE status bar: "No existing file found. Starting with all 30 seats open."
    CATCH IOException:
        DISPLAY error dialog: "Error reading reservation file."
    END TRY
END FUNCTION
```

## 3. File Saving
```text
FUNCTION saveReservations(filePath):
    TRY:
        ENSURE parent folder ("data/") exists
        OPEN filePath for writing (overwrite)
        FOR EACH seat IN seatMap.values():
            WRITE seat.seatId + "|" + seat.row + "|" + seat.category + "|" +
                  FORMAT_2_DECIMALS(seat.price) + "|" + seat.reserved + "|" + seat.customerName
        END FOR
        CLOSE file
    CATCH IOException:
        DISPLAY error dialog: "Failed to save reservations to file."
    END TRY
END FUNCTION
```

## 4. GUI Refresh & Seat Selection
```text
FUNCTION refreshSeatGrid():
    FOR EACH seat IN seatMap.values():
        GET button FROM buttonMap USING seat.seatId
        IF seat.reserved == TRUE:
            SET button background to RED
            SET button text to seat.seatId + " [RESERVED]"
        ELSE:
            SET button background to GREEN
            SET button text to seat.seatId + " $" + seat.price
        END IF

        IF seat.seatId == selectedSeatId:
            SET button border to BLUE HIGHLIGHT
        ELSE IF seat.seatId IS IN highlightedSearchIds:
            SET button border to ORANGE HIGHLIGHT
        ELSE:
            SET button border to DEFAULT
        END IF
    END FOR
END FUNCTION

FUNCTION selectSeat(seatId):
    SET selectedSeatId = seatId
    GET seat FROM seatMap USING seatId
    DISPLAY seat.seatId, seat.category, seat.price in side details panel
    IF seat.reserved == TRUE:
        DISPLAY "Reserved" and seat.customerName
        DISABLE Reserve button, ENABLE Cancel button
    ELSE:
        DISPLAY "Available" and clear customer input box
        ENABLE Reserve button, DISABLE Cancel button
    END IF
    CALL refreshSeatGrid()
END FUNCTION
```

## 5. Reserving a Seat
```text
FUNCTION handleReserve():
    IF selectedSeatId is empty:
        DISPLAY warning dialog: "Please select a seat first."
        RETURN
    END IF

    GET seat FROM seatMap USING selectedSeatId
    IF seat.reserved == TRUE:
        DISPLAY error dialog: "Seat " + selectedSeatId + " is already reserved."
        RETURN
    END IF

    SET name = TRIM(customerNameField.getText())
    IF name is empty:
        DISPLAY warning dialog: "Please enter a customer name."
        RETURN
    END IF
    IF name CONTAINS "|":
        DISPLAY warning dialog: "Customer name cannot contain '|'."
        RETURN
    END IF

    CALL seat.reserve(name)
    CALL saveReservations("data/reservations.txt")
    CALL updateSummary()
    CALL selectSeat(selectedSeatId)
    UPDATE status bar: "Reserved seat " + selectedSeatId + " for " + name
END FUNCTION
```

## 6. Canceling a Reservation
```text
FUNCTION handleCancel():
    IF selectedSeatId is empty:
        DISPLAY warning dialog: "Please select a seat first."
        RETURN
    END IF

    GET seat FROM seatMap USING selectedSeatId
    IF seat.reserved == FALSE:
        DISPLAY error dialog: "Seat " + selectedSeatId + " is not currently reserved."
        RETURN
    END IF

    ASK confirmation dialog: "Cancel reservation for " + seat.customerName + " at seat " + selectedSeatId + "?"
    IF user chooses NO:
        RETURN
    END IF

    CALL seat.cancel()
    CALL saveReservations("data/reservations.txt")
    CALL updateSummary()
    CALL selectSeat(selectedSeatId)
    UPDATE status bar: "Canceled reservation for seat " + selectedSeatId
END FUNCTION
```

## 7. Searching by Seat ID or Customer Name
```text
FUNCTION handleSearch():
    SET query = TRIM(searchField.getText())
    IF query is empty:
        DISPLAY warning dialog: "Enter a seat ID or customer name to search."
        RETURN
    END IF

    CLEAR highlightedSearchIds

    IF Seat ID radio button is selected:
        SET targetId = query TO UPPERCASE
        IF seatMap CONTAINS targetId:
            ADD targetId TO highlightedSearchIds
            CALL selectSeat(targetId)
            GET seat FROM seatMap USING targetId
            DISPLAY info dialog with seat ID, category, price, status, and customer name
        ELSE:
            DISPLAY error dialog: "Seat ID '" + targetId + "' does not exist (valid: 1A-5F)."
        END IF
    ELSE (Customer Name radio button is selected):
        CREATE empty list matchingSeats
        SET lowerQuery = query TO LOWERCASE
        FOR EACH seat IN seatMap.values():
            IF seat.reserved == TRUE AND seat.customerName TO LOWERCASE CONTAINS lowerQuery:
                ADD seat TO matchingSeats
                ADD seat.seatId TO highlightedSearchIds
            END IF
        END FOR

        CALL refreshSeatGrid()
        IF matchingSeats is empty:
            DISPLAY info dialog: "No reservations found matching '" + query + "'."
        ELSE:
            DISPLAY info dialog listing each matching seat ID, tier, price, and customer name
            UPDATE status bar: "Found " + matchingSeats.size() + " matching seat(s)."
        END IF
    END IF
END FUNCTION
```

## 8. Summary Calculation
```text
FUNCTION updateSummary():
    SET totalSeats = seatMap.size()
    SET reservedCount = 0
    SET totalRevenue = 0.00

    FOR EACH seat IN seatMap.values():
        IF seat.reserved == TRUE:
            INCREMENT reservedCount
            ADD seat.price TO totalRevenue
        END IF
    END FOR

    SET availableCount = totalSeats - reservedCount
    UPDATE summary labels with totalSeats, reservedCount, availableCount, and formatted totalRevenue
END FUNCTION
```

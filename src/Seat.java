public class Seat {
    private final String seatId;
    private final int row;
    private final char column;
    private final String category;
    private final double price;
    private boolean reserved;
    private String customerName;

    public Seat(int row, char column) {
        this.row = row;
        this.column = column;
        this.seatId = String.valueOf(row) + column;

        if (row == 1 || row == 2) {
            this.category = "Premium";
            this.price = 25.00;
        } else if (row == 3 || row == 4) {
            this.category = "Standard";
            this.price = 18.00;
        } else {
            this.category = "Economy";
            this.price = 12.00;
        }

        this.reserved = false;
        this.customerName = "";
    }

    public boolean reserve(String customerName) {
        if (this.reserved || customerName == null || customerName.trim().isEmpty()) {
            return false;
        }
        this.reserved = true;
        this.customerName = customerName.trim();
        return true;
    }

    public boolean cancel() {
        if (!this.reserved) {
            return false;
        }
        this.reserved = false;
        this.customerName = "";
        return true;
    }

    public String toFileString() {
        return String.format("%s|%d|%s|%.2f|%b|%s",
                seatId, row, category, price, reserved, customerName);
    }

    public String getSeatId() {
        return seatId;
    }

    public int getRow() {
        return row;
    }

    public char getColumn() {
        return column;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public boolean isReserved() {
        return reserved;
    }

    public String getCustomerName() {
        return customerName;
    }

    @Override
    public String toString() {
        if (reserved) {
            return String.format("%s (%s - $%.2f) - Reserved by %s",
                    seatId, category, price, customerName);
        }
        return String.format("%s (%s - $%.2f) - Available",
                seatId, category, price);
    }
}

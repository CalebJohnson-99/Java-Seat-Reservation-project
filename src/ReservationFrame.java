import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

public class ReservationFrame extends JFrame {
    private static final String FILE_PATH = "data/reservations.txt";

    private static final Color AVAILABLE_COLOR = new Color(200, 230, 201);
    private static final Color RESERVED_COLOR = new Color(255, 205, 210);
    private static final Border SELECTED_BORDER = BorderFactory.createLineBorder(new Color(25, 118, 210), 3);
    private static final Border SEARCH_BORDER = BorderFactory.createLineBorder(new Color(245, 124, 0), 3);
    private static final Border DEFAULT_BORDER = UIManager.getBorder("Button.border");

    private final Map<String, Seat> seatMap = new LinkedHashMap<>();
    private final Map<String, JButton> buttonMap = new LinkedHashMap<>();
    private final Set<String> highlightedSearchIds = new HashSet<>();

    private String selectedSeatId = null;

    // Search components
    private JRadioButton seatIdRadio;
    private JRadioButton customerNameRadio;
    private JTextField searchField;

    // Selected seat details
    private JLabel selectedSeatLabel;
    private JLabel categoryLabel;
    private JLabel priceLabel;
    private JLabel statusDetailLabel;
    private JTextField customerNameField;
    private JButton reserveButton;
    private JButton cancelButton;

    // Summary labels
    private JLabel totalSeatsLabel;
    private JLabel reservedSeatsLabel;
    private JLabel availableSeatsLabel;
    private JLabel totalRevenueLabel;

    // Bottom status bar
    private JLabel statusBarLabel;

    public ReservationFrame() {
        super("Theater Seat Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 620);
        setMinimumSize(new Dimension(850, 540));
        setLocationRelativeTo(null);

        initializeSeats();
        initComponents();
        loadReservations(FILE_PATH);
        refreshSeatGrid();
        updateSummary();
    }

    private void initializeSeats() {
        seatMap.clear();
        for (int row = 1; row <= 5; row++) {
            for (char col = 'A'; col <= 'F'; col++) {
                Seat seat = new Seat(row, col);
                seatMap.put(seat.getSeatId(), seat);
            }
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        // Search Bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        searchPanel.setBorder(new TitledBorder("Search Reservations"));

        seatIdRadio = new JRadioButton("Seat ID", true);
        customerNameRadio = new JRadioButton("Customer Name");
        ButtonGroup searchGroup = new ButtonGroup();
        searchGroup.add(seatIdRadio);
        searchGroup.add(customerNameRadio);

        searchField = new JTextField(18);
        JButton searchButton = new JButton("Search");
        JButton resetButton = new JButton("Reset");

        searchButton.addActionListener(e -> handleSearch());
        searchField.addActionListener(e -> handleSearch());
        resetButton.addActionListener(e -> handleResetSearch());

        searchPanel.add(new JLabel("Search By:"));
        searchPanel.add(seatIdRadio);
        searchPanel.add(customerNameRadio);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);

        add(searchPanel, BorderLayout.NORTH);

        // Theater Grid
        JPanel centerContainer = new JPanel(new BorderLayout(8, 8));
        centerContainer.setBorder(new EmptyBorder(5, 10, 5, 5));

        JLabel stageLabel = new JLabel("STAGE / SCREEN", SwingConstants.CENTER);
        stageLabel.setOpaque(true);
        stageLabel.setBackground(new Color(55, 71, 79));
        stageLabel.setForeground(Color.WHITE);
        stageLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        stageLabel.setBorder(new EmptyBorder(8, 0, 8, 0));
        centerContainer.add(stageLabel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(5, 7, 6, 6));
        for (int row = 1; row <= 5; row++) {
            String tierText = (row <= 2) ? "Row " + row + " ($25)"
                    : (row <= 4) ? "Row " + row + " ($18)"
                    : "Row " + row + " ($12)";
            JLabel rowLabel = new JLabel(tierText, SwingConstants.CENTER);
            rowLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
            gridPanel.add(rowLabel);

            for (char col = 'A'; col <= 'F'; col++) {
                String seatId = String.valueOf(row) + col;
                JButton seatButton = new JButton(seatId);
                seatButton.setFocusPainted(false);
                seatButton.setOpaque(true);
                seatButton.setFont(new Font("SansSerif", Font.BOLD, 11));
                seatButton.addActionListener(e -> selectSeat(seatId));

                buttonMap.put(seatId, seatButton);
                gridPanel.add(seatButton);
            }
        }
        centerContainer.add(gridPanel, BorderLayout.CENTER);

        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 4));
        legendPanel.add(createLegendBadge("Available", AVAILABLE_COLOR));
        legendPanel.add(createLegendBadge("Reserved", RESERVED_COLOR));
        legendPanel.add(new JLabel("Blue Border = Selected | Orange Border = Search Match"));
        centerContainer.add(legendPanel, BorderLayout.SOUTH);

        add(centerContainer, BorderLayout.CENTER);

        // Seat Summary
        JPanel eastPanel = new JPanel();
        eastPanel.setLayout(new BoxLayout(eastPanel, BoxLayout.Y_AXIS));
        eastPanel.setPreferredSize(new Dimension(290, 0));
        eastPanel.setBorder(new EmptyBorder(5, 5, 5, 10));

        // Details 
        JPanel detailsPanel = new JPanel(new GridLayout(6, 2, 6, 8));
        detailsPanel.setBorder(new TitledBorder("Selected Seat Details"));

        selectedSeatLabel = new JLabel("None");
        categoryLabel = new JLabel("-");
        priceLabel = new JLabel("-");
        statusDetailLabel = new JLabel("-");
        customerNameField = new JTextField();

        reserveButton = new JButton("Reserve Seat");
        cancelButton = new JButton("Cancel Seat");
        reserveButton.setEnabled(false);
        cancelButton.setEnabled(false);

        reserveButton.addActionListener(e -> handleReserve());
        cancelButton.addActionListener(e -> handleCancel());

        detailsPanel.add(new JLabel("Seat ID:"));
        detailsPanel.add(selectedSeatLabel);
        detailsPanel.add(new JLabel("Category:"));
        detailsPanel.add(categoryLabel);
        detailsPanel.add(new JLabel("Price:"));
        detailsPanel.add(priceLabel);
        detailsPanel.add(new JLabel("Status:"));
        detailsPanel.add(statusDetailLabel);
        detailsPanel.add(new JLabel("Customer:"));
        detailsPanel.add(customerNameField);
        detailsPanel.add(reserveButton);
        detailsPanel.add(cancelButton);

        // Summary Card
        JPanel summaryPanel = new JPanel(new GridLayout(4, 2, 6, 8));
        summaryPanel.setBorder(new TitledBorder("Reservation Summary"));

        totalSeatsLabel = new JLabel("30");
        reservedSeatsLabel = new JLabel("0");
        availableSeatsLabel = new JLabel("30");
        totalRevenueLabel = new JLabel("$0.00");

        summaryPanel.add(new JLabel("Total Seats:"));
        summaryPanel.add(totalSeatsLabel);
        summaryPanel.add(new JLabel("Reserved Seats:"));
        summaryPanel.add(reservedSeatsLabel);
        summaryPanel.add(new JLabel("Available Seats:"));
        summaryPanel.add(availableSeatsLabel);
        summaryPanel.add(new JLabel("Total Revenue:"));
        summaryPanel.add(totalRevenueLabel);

        eastPanel.add(detailsPanel);
        eastPanel.add(Box.createVerticalStrut(12));
        eastPanel.add(summaryPanel);
        eastPanel.add(Box.createVerticalGlue());

        add(eastPanel, BorderLayout.EAST);

        // Status Bar
        statusBarLabel = new JLabel("Ready.");
        statusBarLabel.setBorder(new EmptyBorder(4, 10, 6, 10));
        add(statusBarLabel, BorderLayout.SOUTH);
    }

    private JLabel createLegendBadge(String text, Color color) {
        JLabel badge = new JLabel(" " + text + " ");
        badge.setOpaque(true);
        badge.setBackground(color);
        badge.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return badge;
    }

    private void selectSeat(String seatId) {
        Seat seat = seatMap.get(seatId);
        if (seat == null) {
            return;
        }

        selectedSeatId = seatId;
        selectedSeatLabel.setText(seat.getSeatId());
        categoryLabel.setText(seat.getCategory());
        priceLabel.setText(String.format("$%.2f", seat.getPrice()));

        if (seat.isReserved()) {
            statusDetailLabel.setText("Reserved");
            customerNameField.setText(seat.getCustomerName());
            customerNameField.setEditable(false);
            reserveButton.setEnabled(false);
            cancelButton.setEnabled(true);
        } else {
            statusDetailLabel.setText("Available");
            customerNameField.setText("");
            customerNameField.setEditable(true);
            reserveButton.setEnabled(true);
            cancelButton.setEnabled(false);
        }

        refreshSeatGrid();
    }

    private void handleReserve() {
        if (selectedSeatId == null) {
            JOptionPane.showMessageDialog(this, "Please select a seat first.",
                    "No Seat Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Seat seat = seatMap.get(selectedSeatId);
        if (seat.isReserved()) {
            JOptionPane.showMessageDialog(this, "Seat " + selectedSeatId + " is already reserved.",
                    "Seat Unavailable", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String customerName = customerNameField.getText().trim();
        if (customerName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a customer name.",
                    "Missing Name", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (customerName.contains("|")) {
            JOptionPane.showMessageDialog(this, "Customer name cannot contain the '|' character.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        seat.reserve(customerName);
        saveReservations(FILE_PATH);
        updateSummary();
        selectSeat(selectedSeatId);
        statusBarLabel.setText("Reserved seat " + selectedSeatId + " for " + customerName + ".");
    }

    private void handleCancel() {
        if (selectedSeatId == null) {
            JOptionPane.showMessageDialog(this, "Please select a seat first.",
                    "No Seat Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Seat seat = seatMap.get(selectedSeatId);
        if (!seat.isReserved()) {
            JOptionPane.showMessageDialog(this, "Seat " + selectedSeatId + " is not currently reserved.",
                    "Not Reserved", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Cancel reservation for " + seat.getCustomerName() + " at seat " + selectedSeatId + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        seat.cancel();
        saveReservations(FILE_PATH);
        updateSummary();
        selectSeat(selectedSeatId);
        statusBarLabel.setText("Canceled reservation for seat " + selectedSeatId + ".");
    }

    private void handleSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a seat ID or customer name to search.",
                    "Empty Search", JOptionPane.WARNING_MESSAGE);
            return;
        }

        highlightedSearchIds.clear();

        if (seatIdRadio.isSelected()) {
            String targetId = query.toUpperCase();
            Seat seat = seatMap.get(targetId);
            if (seat == null) {
                refreshSeatGrid();
                JOptionPane.showMessageDialog(this,
                        "Seat ID '" + targetId + "' does not exist. Valid seats are 1A through 5F.",
                        "Seat Not Found", JOptionPane.ERROR_MESSAGE);
                return;
            }

            highlightedSearchIds.add(targetId);
            selectSeat(targetId);
            JOptionPane.showMessageDialog(this, seat.toString(),
                    "Seat Search Result", JOptionPane.INFORMATION_MESSAGE);
            statusBarLabel.setText("Found seat " + targetId + ".");
        } else {
            List<Seat> matches = new ArrayList<>();
            String lowerQuery = query.toLowerCase();

            for (Seat seat : seatMap.values()) {
                if (seat.isReserved() && seat.getCustomerName().toLowerCase().contains(lowerQuery)) {
                    matches.add(seat);
                    highlightedSearchIds.add(seat.getSeatId());
                }
            }

            refreshSeatGrid();

            if (matches.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No reservations found matching '" + query + "'.",
                        "No Matches", JOptionPane.INFORMATION_MESSAGE);
                statusBarLabel.setText("No matches found for '" + query + "'.");
            } else {
                StringBuilder sb = new StringBuilder("Matching Reservations:\n\n");
                for (Seat match : matches) {
                    sb.append("• ").append(match.toString()).append("\n");
                }
                selectSeat(matches.get(0).getSeatId());
                JOptionPane.showMessageDialog(this, sb.toString(),
                        "Customer Search Results (" + matches.size() + ")",
                        JOptionPane.INFORMATION_MESSAGE);
                statusBarLabel.setText("Found " + matches.size() + " reservation(s) for '" + query + "'.");
            }
        }
    }

    private void handleResetSearch() {
        searchField.setText("");
        highlightedSearchIds.clear();
        refreshSeatGrid();
        statusBarLabel.setText("Search highlights cleared.");
    }

    private void refreshSeatGrid() {
        for (Seat seat : seatMap.values()) {
            String id = seat.getSeatId();
            JButton btn = buttonMap.get(id);

            if (seat.isReserved()) {
                btn.setBackground(RESERVED_COLOR);
                btn.setText("<html><center>" + id + "<br>[RESERVED]</center></html>");
                btn.setToolTipText(seat.toString());
            } else {
                btn.setBackground(AVAILABLE_COLOR);
                btn.setText(String.format("<html><center>%s<br>$%.0f</center></html>", id, seat.getPrice()));
                btn.setToolTipText(seat.toString());
            }

            if (id.equals(selectedSeatId)) {
                btn.setBorder(SELECTED_BORDER);
            } else if (highlightedSearchIds.contains(id)) {
                btn.setBorder(SEARCH_BORDER);
            } else {
                btn.setBorder(DEFAULT_BORDER);
            }
        }
    }

    private void updateSummary() {
        int totalSeats = seatMap.size();
        int reservedCount = 0;
        double totalRevenue = 0.0;

        for (Seat seat : seatMap.values()) {
            if (seat.isReserved()) {
                reservedCount++;
                totalRevenue += seat.getPrice();
            }
        }

        int availableCount = totalSeats - reservedCount;

        totalSeatsLabel.setText(String.valueOf(totalSeats));
        reservedSeatsLabel.setText(String.valueOf(reservedCount));
        availableSeatsLabel.setText(String.valueOf(availableCount));
        totalRevenueLabel.setText(String.format("$%.2f", totalRevenue));
    }

    private void loadReservations(String filePath) {
        File file = new File(filePath);
        int skippedCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);
                if (parts.length < 5) {
                    skippedCount++;
                    continue;
                }

                String seatId = parts[0].trim().toUpperCase();
                try {
                    Integer.parseInt(parts[1].trim());
                    Double.parseDouble(parts[3].trim());
                } catch (NumberFormatException e) {
                    skippedCount++;
                    continue;
                }

                String reservedText = parts[4].trim().toLowerCase();
                if (!reservedText.equals("true") && !reservedText.equals("false")) {
                    skippedCount++;
                    continue;
                }

                boolean isReserved = Boolean.parseBoolean(reservedText);
                String customerName = (parts.length >= 6) ? parts[5].trim() : "";

                Seat seat = seatMap.get(seatId);
                if (seat == null || (isReserved && customerName.isEmpty())) {
                    skippedCount++;
                    continue;
                }

                if (isReserved) {
                    seat.reserve(customerName);
                } else {
                    seat.cancel();
                }
            }

            if (skippedCount > 0) {
                JOptionPane.showMessageDialog(this,
                        skippedCount + " malformed or incomplete record(s) in " + filePath + " were skipped.",
                        "File Warning", JOptionPane.WARNING_MESSAGE);
            }
            statusBarLabel.setText("Loaded reservations from " + filePath + ".");

        } catch (FileNotFoundException e) {
            statusBarLabel.setText("No existing save file found. Starting with all 30 seats open.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error reading reservation file: " + e.getMessage(),
                    "File Read Error", JOptionPane.ERROR_MESSAGE);
            statusBarLabel.setText("Error reading " + filePath + ".");
        }
    }

    private void saveReservations(String filePath) {
        File file = new File(filePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            for (Seat seat : seatMap.values()) {
                writer.println(seat.toFileString());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to save reservations to " + filePath + ": " + e.getMessage(),
                    "File Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

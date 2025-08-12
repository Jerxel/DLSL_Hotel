import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.TitledBorder;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.border.CompoundBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.ZoneId;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.jdatepicker.impl.JDatePanelImpl;
import org.jdatepicker.impl.JDatePickerImpl;
import org.jdatepicker.impl.UtilDateModel;
import java.util.Calendar;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Random;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.awt.geom.RoundRectangle2D;

class RoundedBorder implements Border {
    private int radius;
    private Color borderColor;

    public RoundedBorder(int radius, Color borderColor) {
        this.radius = radius;
        this.borderColor = borderColor;
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(this.radius + 1, this.radius + 1, this.radius + 1, this.radius + 1);
    }

    @Override
    public boolean isBorderOpaque() {
        return true;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(borderColor);
        g2d.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        g2d.dispose();
    }

    public void setRadius(int radius) {
        this.radius = radius;
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
    }
}

class RoundedButton extends JButton {

    private int arcWidth = 15;
    private int arcHeight = 15;
    private Color originalBackgroundColor;
    private Color pressedColor = new Color(180, 180, 180);
    private Color hoverColor = new Color(230, 230, 230);

    public RoundedButton(String text) {
        super(text);
        init();
    }

    public RoundedButton() {
        super();
        init();
    }

    public RoundedButton(String text, Color bgColor, Color hoverColor, int radius) {
        super(text);
        this.originalBackgroundColor = bgColor;
        this.hoverColor = hoverColor;
        this.arcWidth = radius;
        this.arcHeight = radius;
        init();
        setBackground(bgColor);
    }

    public RoundedButton(String text, Color bgColor, Color hoverColor) {
        super(text);
        this.originalBackgroundColor = bgColor;
        this.hoverColor = hoverColor;
        init();
        setBackground(bgColor);
    }

    private void init() {
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);

        if (originalBackgroundColor == null) {
            originalBackgroundColor = UIManager.getColor("Button.background");
            if (originalBackgroundColor == null) {
                originalBackgroundColor = getBackground();
            }
        }

        setBorder(new RoundedBorder(arcWidth, getBackground().darker()));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(hoverColor);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(originalBackgroundColor);
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(pressedColor);
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (isEnabled()) {
                    if (contains(e.getPoint())) {
                        setBackground(hoverColor);
                    } else {
                        setBackground(originalBackgroundColor);
                    }
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (isEnabled()) {
            g2.setColor(getBackground());
        } else {
            g2.setColor(new Color(220, 220, 220));
        }
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, arcWidth, arcHeight));

        super.paintComponent(g2);
        g2.dispose();
    }

    public void setArcDimensions(int arcWidth, int arcHeight) {
        this.arcWidth = arcWidth;
        this.arcHeight = arcHeight;
        if (getBorder() instanceof RoundedBorder) {
            ((RoundedBorder) getBorder()).setRadius(arcWidth);
        }
        repaint();
    }

    public void setHoverColor(Color hoverColor) {
        this.hoverColor = hoverColor;
    }

    public void setPressedColor(Color pressedColor) {
        this.pressedColor = pressedColor;
    }

    @Override
    public void setBackground(Color bg) {
        if (originalBackgroundColor == null || !bg.equals(getBackground())) {
            originalBackgroundColor = bg;
        }
        super.setBackground(bg);
        if (getBorder() instanceof RoundedBorder) {
            ((RoundedBorder) getBorder()).setBorderColor(bg.darker());
        }
        repaint();
    }
}

class DateLabelFormatter extends JFormattedTextField.AbstractFormatter {
    private final String datePattern = "MM/dd/yyyy";
    private final SimpleDateFormat dateFormatter = new SimpleDateFormat(datePattern);

    @Override
    public Object stringToValue(String text) throws java.text.ParseException {
        return dateFormatter.parse(text);
    }

    @Override
    public String valueToString(Object value) {
        if (value != null) {
            Calendar cal = (Calendar) value;
            return dateFormatter.format(cal.getTime());
        }
        return "";
    }
}

class Client implements Serializable {
    private static final long serialVersionUID = 1L;
    private String clientID;
    private String firstName;
    private String lastName;
    private String address;
    private String contactNumber;
    private String email;

    public Client(String clientID, String firstName, String lastName, String address, String contactNumber, String email) {
        this.clientID = clientID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.contactNumber = contactNumber;
        this.email = email;
    }

    public String getClientID() { return clientID; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getFullName() { return firstName + " " + lastName; }
    public String getAddress() { return address; }
    public String getContactNumber() { return contactNumber; }
    public String getEmail() { return email; }

    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setAddress(String address) { this.address = address; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return clientID + "|" + firstName + "|" + lastName + "|" + address + "|" + contactNumber + "|" + email;
    }

    public static Client fromString(String clientData) {
        String[] parts = clientData.split("\\|");
        if (parts.length == 6) {
            return new Client(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
        }
        System.err.println("Failed to parse client data: " + clientData);
        return null;
    }
}

class RoomTypeConfig implements Serializable {
    private static final long serialVersionUID = 1L;
    private String typeName;
    private double basePricePerUnit;
    private int maxOccupancy;

    public RoomTypeConfig(String typeName, double basePricePerUnit, int maxOccupancy) {
        this.typeName = typeName;
        this.basePricePerUnit = basePricePerUnit;
        this.maxOccupancy = maxOccupancy;
    }

    public String getTypeName() { return typeName; }
    public double getBasePricePerUnit() { return basePricePerUnit; }
    public int getMaxOccupancy() { return maxOccupancy; }

    public void setBasePricePerUnit(double basePricePerUnit) { this.basePricePerUnit = basePricePerUnit; }
    public void setMaxOccupancy(int maxOccupancy) { this.maxOccupancy = maxOccupancy; }

    @Override
    public String toString() {
        return typeName + "," + basePricePerUnit + "," + maxOccupancy;
    }

    public static RoomTypeConfig fromString(String data) {
        String[] parts = data.split(",");
        if (parts.length == 3) {
            try {
                return new RoomTypeConfig(parts[0], Double.parseDouble(parts[1]), Integer.parseInt(parts[2]));
            } catch (NumberFormatException e) {
                System.err.println("Error parsing RoomTypeConfig data: " + e.getMessage());
            }
        }
        System.err.println("Invalid RoomTypeConfig data format: " + data);
        return null;
    }
}

class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status {
        BOOKED, CHECKED_IN, CHECKED_OUT, CANCELLED, CANCELLATION_REQUESTED
    }

    private String reservationID;
    private String clientID;
    private String roomType;
    private int numberOfRooms;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private int numberOfGuests;
    private boolean includesLunch;
    private boolean includesDinner;
    private double totalPrice;
    private double amountPaid;
    private double remainingBalance;
    private Status status;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    public Reservation(String reservationID, String clientID, String roomType, int numberOfRooms,
                       LocalDate checkInDate, LocalDate checkOutDate, int numberOfGuests,
                       boolean includesLunch, boolean includesDinner, double totalPrice, double amountPaid, double remainingBalance, Status status) {
        this.reservationID = reservationID;
        this.clientID = clientID;
        this.roomType = roomType;
        this.numberOfRooms = numberOfRooms;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.numberOfGuests = numberOfGuests;
        this.includesLunch = includesLunch;
        this.includesDinner = includesDinner;
        this.totalPrice = totalPrice;
        this.amountPaid = amountPaid;
        this.remainingBalance = remainingBalance;
        this.status = status;
    }

    public String getReservationID() { return reservationID; }
    public String getClientID() { return clientID; }
    public String getRoomType() { return roomType; }
    public int getNumberOfRooms() { return numberOfRooms; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public int getNumberOfGuests() { return numberOfGuests; }
    public boolean getIncludesLunch() { return includesLunch; }
    public boolean getIncludesDinner() { return includesDinner; }
    public double getTotalPrice() { return totalPrice; }
    public double getAmountPaid() { return amountPaid; }
    public double getRemainingBalance() { return remainingBalance; }
    public Status getStatus() { return status; }

    public void setRoomType(String roomType) { this.roomType = roomType; }
    public void setNumberOfRooms(int numberOfRooms) { this.numberOfRooms = numberOfRooms; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }
    public void setNumberOfGuests(int numberOfGuests) { this.numberOfGuests = numberOfGuests; }
    public void setIncludesLunch(boolean includesLunch) { this.includesLunch = includesLunch; }
    public void setIncludesDinner(boolean includesDinner) { this.includesDinner = includesDinner; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
        this.remainingBalance = totalPrice - amountPaid;
    }
    public void setRemainingBalance(double remainingBalance) { this.remainingBalance = remainingBalance; }
    public void setStatus(Status status) { this.status = status; }

    public String toFileString() {
        return String.join("|",
                reservationID,
                clientID,
                roomType,
                String.valueOf(numberOfRooms),
                checkInDate.format(DATE_FORMATTER),
                checkOutDate.format(DATE_FORMATTER),
                String.valueOf(numberOfGuests),
                String.valueOf(includesLunch),
                String.valueOf(includesDinner),
                String.format("%.2f", totalPrice),
                String.format("%.2f", amountPaid),
                String.format("%.2f", remainingBalance),
                status.name()
        );
    }

    public static Reservation fromString(String reservationData) {
        String[] parts = reservationData.split("\\|");
        if (parts.length == 13) {
            try {
                return new Reservation(
                        parts[0],
                        parts[1],
                        parts[2],
                        Integer.parseInt(parts[3]),
                        LocalDate.parse(parts[4], DATE_FORMATTER),
                        LocalDate.parse(parts[5], DATE_FORMATTER),
                        Integer.parseInt(parts[6]),
                        Boolean.parseBoolean(parts[7]),
                        Boolean.parseBoolean(parts[8]),
                        Double.parseDouble(parts[9]),
                        Double.parseDouble(parts[10]),
                        Double.parseDouble(parts[11]),
                        Status.valueOf(parts[12])
                );
            } catch (DateTimeParseException | IllegalArgumentException e) {
                System.err.println("Error parsing reservation data: " + e.getMessage() + " for data: " + reservationData);
            }
        }
        System.err.println("Invalid reservation data format: " + reservationData);
        return null;
    }
}

class DataManager {
    private static final String CLIENTS_FILE = "CLIENT.txt";
    private static final String RESERVATIONS_FILE = "RESERVE.txt";
    private static final String ROOM_TYPE_CONFIGS_FILE = "ROOM_TYPES.txt";
    private static final String CHECKED_IN_FILE = "CHECKED-IN.txt";
    private static final String CHECKED_OUT_FILE = "CHECKED-OUT.txt";
    private static final String CANCELLED_FILE = "CANCELLED.txt";

    private List<Client> clients;
    private List<Reservation> reservations;
    private List<RoomTypeConfig> roomTypeConfigs;

    public DataManager() {
        clients = new ArrayList<>();
        reservations = new ArrayList<>();
        roomTypeConfigs = new ArrayList<>();
        loadAllData();
    }

    public List<Client> getClients() {
        return new ArrayList<>(clients);
    }

    public List<Reservation> getReservations() {
        return new ArrayList<>(reservations);
    }

    public List<RoomTypeConfig> getRoomTypeConfigs() {
        return new ArrayList<>(roomTypeConfigs);
    }

    public Client getClientByID(String clientID) {
        return clients.stream()
                .filter(c -> c.getClientID().equalsIgnoreCase(clientID))
                .findFirst()
                .orElse(null);
    }

    public Reservation getReservationByID(String reservationID) {
        return reservations.stream()
                .filter(r -> r.getReservationID().equalsIgnoreCase(reservationID))
                .findFirst()
                .orElse(null);
    }

    public void addClient(Client client) {
        clients.add(client);
        saveClients();
    }

    public void addReservation(Reservation reservation) {
        reservations.add(reservation);
        saveReservations();
    }

    public void updateReservation(Reservation updatedReservation) {
        for (int i = 0; i < reservations.size(); i++) {
            if (reservations.get(i).getReservationID().equals(updatedReservation.getReservationID())) {
                reservations.set(i, updatedReservation);
                saveReservations();
                return;
            }
        }
        System.err.println("Attempted to update non-existent reservation: " + updatedReservation.getReservationID());
    }

    public void updateClient(Client updatedClient) {
        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i).getClientID().equals(updatedClient.getClientID())) {
                clients.set(i, updatedClient);
                saveClients();
                return;
            }
        }
        System.err.println("Attempted to update non-existent client: " + updatedClient.getClientID());
    }

    public void updateRoomTypeConfig(RoomTypeConfig updatedConfig) {
        for (int i = 0; i < roomTypeConfigs.size(); i++) {
            if (roomTypeConfigs.get(i).getTypeName().equals(updatedConfig.getTypeName())) {
                roomTypeConfigs.set(i, updatedConfig);
                saveRoomTypeConfigs();
                return;
            }
        }
        System.err.println("Attempted to update non-existent room type config: " + updatedConfig.getTypeName());
    }

    private void loadAllData() {
        loadClients();
        loadRoomTypeConfigs();
        loadReservations();
    }

    public void saveAllData() {
        saveClients();
        saveRoomTypeConfigs();
        saveReservations();
    }

    private void loadClients() {
        clients.clear();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(CLIENTS_FILE))) {
            clients = reader.lines()
                    .map(Client::fromString)
                    .filter(java.util.Objects::nonNull)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Could not load clients from " + CLIENTS_FILE + ": " + e.getMessage());
            try {
                Files.createFile(Paths.get(CLIENTS_FILE));
            } catch (IOException ex) {
                System.err.println("Could not create " + CLIENTS_FILE + ": " + ex.getMessage());
            }
        }
    }

    private void saveClients() {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(CLIENTS_FILE))) {
            for (Client client : clients) {
                writer.write(client.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Could not save clients to " + CLIENTS_FILE + ": " + e.getMessage());
        }
    }

    private void loadRoomTypeConfigs() {
        roomTypeConfigs.clear();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(ROOM_TYPE_CONFIGS_FILE))) {
            roomTypeConfigs = reader.lines()
                    .map(RoomTypeConfig::fromString)
                    .filter(java.util.Objects::nonNull)
                    .collect(Collectors.toList());
            if (roomTypeConfigs.isEmpty()) {
                initializeDefaultRoomTypeConfigs();
                saveRoomTypeConfigs();
            }
        } catch (IOException e) {
            System.err.println("Could not load room type configs from " + ROOM_TYPE_CONFIGS_FILE + ": " + e.getMessage());
            initializeDefaultRoomTypeConfigs();
            saveRoomTypeConfigs();
        }
    }

    private void saveRoomTypeConfigs() {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(ROOM_TYPE_CONFIGS_FILE))) {
            for (RoomTypeConfig config : roomTypeConfigs) {
                writer.write(config.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Could not save room type configs to " + ROOM_TYPE_CONFIGS_FILE + ": " + e.getMessage());
        }
    }

    private void initializeDefaultRoomTypeConfigs() {
        roomTypeConfigs.add(new RoomTypeConfig("Standard", 1500.00, 2));
        roomTypeConfigs.add(new RoomTypeConfig("Deluxe", 2500.00, 3));
        roomTypeConfigs.add(new RoomTypeConfig("Suite", 4000.00, 4));
        System.out.println("Default room type configurations initialized.");
    }

    private void loadReservations() {
        reservations.clear();

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(RESERVATIONS_FILE))) {
            reader.lines()
                    .map(Reservation::fromString)
                    .filter(java.util.Objects::nonNull)
                    .forEach(reservations::add);
        } catch (IOException e) {
            System.err.println("Could not load reservations from " + RESERVATIONS_FILE + ": " + e.getMessage());
            try { Files.createFile(Paths.get(RESERVATIONS_FILE)); } catch (IOException ex) { System.err.println("Could not create " + RESERVATIONS_FILE + ": " + ex.getMessage()); }
        }

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(CHECKED_IN_FILE))) {
            reader.lines()
                    .map(Reservation::fromString)
                    .filter(java.util.Objects::nonNull)
                    .forEach(reservations::add);
        } catch (IOException e) {
            System.err.println("Could not load checked-in reservations from " + CHECKED_IN_FILE + ": " + e.getMessage());
            try { Files.createFile(Paths.get(CHECKED_IN_FILE)); } catch (IOException ex) { System.err.println("Could not create " + CHECKED_IN_FILE + ": " + ex.getMessage()); }
        }

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(CHECKED_OUT_FILE))) {
            reader.lines()
                    .map(Reservation::fromString)
                    .filter(java.util.Objects::nonNull)
                    .forEach(reservations::add);
        } catch (IOException e) {
            System.err.println("Could not load checked-out reservations from " + CHECKED_OUT_FILE + ": " + e.getMessage());
            try { Files.createFile(Paths.get(CHECKED_OUT_FILE)); } catch (IOException ex) { System.err.println("Could not create " + CHECKED_OUT_FILE + ": " + ex.getMessage()); }
        }

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(CANCELLED_FILE))) {
            reader.lines()
                    .map(Reservation::fromString)
                    .filter(java.util.Objects::nonNull)
                    .forEach(reservations::add);
        } catch (IOException e) {
            System.err.println("Could not load cancelled reservations from " + CANCELLED_FILE + ": " + e.getMessage());
            try { Files.createFile(Paths.get(CANCELLED_FILE)); } catch (IOException ex) { System.err.println("Could not create " + CANCELLED_FILE + ": " + ex.getMessage()); }
        }
    }

    private void saveReservations() {
        List<Reservation> bookedAndRequestedReservations = new ArrayList<>();
        List<Reservation> checkedInReservations = new ArrayList<>();
        List<Reservation> checkedOutReservations = new ArrayList<>();
        List<Reservation> cancelledReservations = new ArrayList<>();

        for (Reservation res : reservations) {
            if (res.getStatus() == Reservation.Status.BOOKED || res.getStatus() == Reservation.Status.CANCELLATION_REQUESTED) {
                bookedAndRequestedReservations.add(res);
            } else if (res.getStatus() == Reservation.Status.CHECKED_IN) {
                checkedInReservations.add(res);
            } else if (res.getStatus() == Reservation.Status.CHECKED_OUT) {
                checkedOutReservations.add(res);
            } else if (res.getStatus() == Reservation.Status.CANCELLED) {
                cancelledReservations.add(res);
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(RESERVATIONS_FILE))) {
            for (Reservation res : bookedAndRequestedReservations) {
                writer.write(res.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Could not save booked/requested reservations to " + RESERVATIONS_FILE + ": " + e.getMessage());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(CHECKED_IN_FILE))) {
            for (Reservation res : checkedInReservations) {
                writer.write(res.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Could not save checked-in reservations to " + CHECKED_IN_FILE + ": " + e.getMessage());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(CHECKED_OUT_FILE))) {
            for (Reservation res : checkedOutReservations) {
                writer.write(res.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Could not save checked-out reservations to " + CHECKED_OUT_FILE + ": " + e.getMessage());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(CANCELLED_FILE))) {
            for (Reservation res : cancelledReservations) {
                writer.write(res.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Could not save cancelled reservations to " + CANCELLED_FILE + ": " + e.getMessage());
        }
    }

    public RoomTypeConfig getRoomTypeConfigByName(String typeName) {
        return roomTypeConfigs.stream()
                .filter(rtc -> rtc.getTypeName().equalsIgnoreCase(typeName))
                .findFirst()
                .orElse(null);
    }
}

class EReceiptDialog extends JDialog {
    private static final Color HEADER_GREEN = new Color(107, 196, 65);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font HEADER_FONT = new Font("Arial", Font.BOLD, 18);
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 14);
    private static final Font VALUE_FONT = new Font("Arial", Font.BOLD, 14);

    public EReceiptDialog(Frame owner, Client client, Reservation reservation, RoomTypeConfig roomTypeConfig) {
        super(owner, "E-Receipt", true);
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(owner);

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(HEADER_GREEN);
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 15));
        JLabel titleLabel = new JLabel("DLSL Hotel E-Receipt");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        JLabel reservationHeader = new JLabel("Reservation Details", SwingConstants.CENTER);
        reservationHeader.setFont(HEADER_FONT);
        contentPanel.add(reservationHeader, gbc);

        gbc.gridwidth = 1;

        addRow(contentPanel, gbc, row++, "Reservation ID:", reservation.getReservationID());
        addRow(contentPanel, gbc, row++, "Client Name:", client.getFullName());
        addRow(contentPanel, gbc, row++, "Client ID:", client.getClientID());
        addRow(contentPanel, gbc, row++, "Email:", client.getEmail());
        addRow(contentPanel, gbc, row++, "Contact:", client.getContactNumber());
        addRow(contentPanel, gbc, row++, "Room Type:", reservation.getRoomType());
        addRow(contentPanel, gbc, row++, "Number of Rooms:", String.valueOf(reservation.getNumberOfRooms()));
        addRow(contentPanel, gbc, row++, "Check-in Date:", reservation.getCheckInDate().format(DateTimeFormatter.ofPattern("MMM dd,YYYY")));
        addRow(contentPanel, gbc, row++, "Check-out Date:", reservation.getCheckOutDate().format(DateTimeFormatter.ofPattern("MMM dd,YYYY")));
        addRow(contentPanel, gbc, row++, "Number of Guests:", String.valueOf(reservation.getNumberOfGuests()));
        addRow(contentPanel, gbc, row++, "Breakfast Included:", "Yes (Free)");
        addRow(contentPanel, gbc, row++, "Lunch Included:", reservation.getIncludesLunch() ? "Yes" : "No");
        addRow(contentPanel, gbc, row++, "Dinner Included:", reservation.getIncludesDinner() ? "Yes" : "No");

        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        JLabel priceHeader = new JLabel("Payment Summary", SwingConstants.CENTER);
        priceHeader.setFont(HEADER_FONT);
        contentPanel.add(priceHeader, gbc);
        gbc.gridwidth = 1;

        double numNights = ChronoUnit.DAYS.between(reservation.getCheckInDate(), reservation.getCheckOutDate());
        double roomCost = roomTypeConfig.getBasePricePerUnit() * reservation.getNumberOfRooms() * numNights;
        int maxTotalOccupancy = roomTypeConfig.getMaxOccupancy() * reservation.getNumberOfRooms();
        double extraPersonCharge = 0;
        if (reservation.getNumberOfGuests() > maxTotalOccupancy) {
            extraPersonCharge = (reservation.getNumberOfGuests() - maxTotalOccupancy) * 500.00;
        }

        double lunchCost = reservation.getIncludesLunch() ? (250.00 * reservation.getNumberOfGuests()) : 0;
        double dinnerCost = reservation.getIncludesDinner() ? (350.00 * reservation.getNumberOfGuests()) : 0;

        addRow(contentPanel, gbc, row++, "Room Cost:", String.format("P%.2f", roomCost));
        if (extraPersonCharge > 0) {
            addRow(contentPanel, gbc, row++, "Extra Person Charge:", String.format("P%.2f", extraPersonCharge));
        }
        if (reservation.getIncludesLunch()) {
            addRow(contentPanel, gbc, row++, "Lunch Cost:", String.format("P%.2f", lunchCost));
        }
        if (reservation.getIncludesDinner()) {
            addRow(contentPanel, gbc, row++, "Dinner Cost:", String.format("P%.2f", dinnerCost));
        }

        addRow(contentPanel, gbc, row++, "Total Price:", String.format("P%.2f", reservation.getTotalPrice()));
        addRow(contentPanel, gbc, row++, "Amount Paid:", String.format("P%.2f", reservation.getAmountPaid()));
        addRow(contentPanel, gbc, row++, "Remaining Balance:", String.format("P%.2f", reservation.getRemainingBalance()));
        addRow(contentPanel, gbc, row++, "Payment Status:", reservation.getRemainingBalance() <= 0.01 ? "Paid in Full" : "With Balance");

        add(new JScrollPane(contentPanel), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        RoundedButton closeButton = new RoundedButton("Close", HEADER_GREEN, new Color(85, 157, 52), 10);
        closeButton.setFont(new Font("Arial", Font.BOLD, 16));
        closeButton.setPreferredSize(new Dimension(100, 40));
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, String valueText) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel label = new JLabel(labelText);
        label.setFont(LABEL_FONT);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel value = new JLabel(valueText);
        value.setFont(VALUE_FONT);
        panel.add(value, gbc);
    }
}

class ClientRegistration extends JFrame {

    public static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 18);
    public static final Font SECTION_FONT = new Font("Arial", Font.BOLD, 20);
    public static final Font TEXTFIELD_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Color HEADER_GREEN = new Color(107, 196, 65);
    private static final Color HEADER_TEXT_COLOR = Color.WHITE;
    private static final Color TEXTFIELD_BG = new Color(250, 250, 250);
    private static final Color LINK_COLOR = new Color(0, 0, 139);
    private static final Color SAVE_BUTTON_GREEN = new Color(107, 196, 65);
    private static final Font REGISTRATION_FONT = new Font("Arial", Font.BOLD, 28);
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Font LINK_FONT = new Font("Arial", Font.PLAIN, 14);

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField addressField;
    private JTextField contactNumberField;
    private JTextField emailField;
    private DataManager dataManager;

    public ClientRegistration(DataManager dataManager) {
        this.dataManager = dataManager;
        setTitle("Client Registration");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setUndecorated(true);
        getRootPane().setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));

        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(Color.WHITE);
        setContentPane(contentPane);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_GREEN);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel headerLabel = new JLabel("Client Registration");
        headerLabel.setFont(REGISTRATION_FONT);
        headerLabel.setForeground(HEADER_TEXT_COLOR);
        headerPanel.add(headerLabel, BorderLayout.WEST);

        JLabel closeLabel = new JLabel("X");
        closeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        closeLabel.setForeground(HEADER_TEXT_COLOR);
        closeLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeLabel.setBorder(new EmptyBorder(0, 0, 0, 5));
        closeLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
            }
        });
        JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        closePanel.setOpaque(false);
        closePanel.add(closeLabel);
        headerPanel.add(closePanel, BorderLayout.EAST);

        contentPane.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(30, 50, 30, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        firstNameField = new JTextField(20);
        lastNameField = new JTextField(20);
        applyTextFieldStyle(firstNameField);
        applyTextFieldStyle(lastNameField);

        JPanel namePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        namePanel.setOpaque(false);
        namePanel.add(createLabeledTextFieldPanel("First Name:", firstNameField));
        namePanel.add(createLabeledTextFieldPanel("Last Name:", lastNameField));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(namePanel, gbc);

        addressField = new JTextField(20);
        applyTextFieldStyle(addressField);
        gbc.gridy = 1;
        formPanel.add(createLabeledTextFieldPanel("Address:", addressField), gbc);

        contactNumberField = new JTextField(20);
        applyTextFieldStyle(contactNumberField);
        gbc.gridy = 2;
        formPanel.add(createLabeledTextFieldPanel("Contact Number:", contactNumberField), gbc);

        emailField = new JTextField(20);
        applyTextFieldStyle(emailField);
        gbc.gridy = 3;
        formPanel.add(createLabeledTextFieldPanel("Email Address:", emailField), gbc);

        contentPane.add(formPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(new EmptyBorder(0, 50, 30, 50));

        RoundedButton saveButton = new RoundedButton("Register Client", SAVE_BUTTON_GREEN, new Color(85, 157, 52), 10);
        saveButton.setFont(BUTTON_FONT);
        saveButton.setPreferredSize(new Dimension(200, 50));
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (validateInputs()) {
                    String clientID = generateClientID();
                    String firstName = firstNameField.getText().trim();
                    String lastName = lastNameField.getText().trim();
                    String address = addressField.getText().trim();
                    String contactNumber = contactNumberField.getText().trim();
                    String email = emailField.getText().trim();

                    Client newClient = new Client(clientID, firstName, lastName, address, contactNumber, email);
                    dataManager.addClient(newClient);

                    JOptionPane.showMessageDialog(ClientRegistration.this,
                            "Registration Successful!\nYour Client ID is: " + clientID,
                            "Success", JOptionPane.INFORMATION_MESSAGE);

                    dispose();
                }
            }
        });
        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonWrapper.setOpaque(false);
        buttonWrapper.add(saveButton);
        footerPanel.add(buttonWrapper, BorderLayout.NORTH);

        JLabel loginLink = new JLabel("Already have an account? Login here.", SwingConstants.CENTER);
        loginLink.setFont(LINK_FONT);
        loginLink.setForeground(LINK_COLOR);
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
            }
        });
        footerPanel.add(loginLink, BorderLayout.SOUTH);

        contentPane.add(footerPanel, BorderLayout.SOUTH);
    }

    private JPanel createLabeledTextFieldPanel(String labelText, JComponent component) {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel label = new JLabel(labelText);
        label.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        panel.add(label, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(component, gbc);
        return panel;
    }

    private void applyTextFieldStyle(JTextField textField) {
        textField.setFont(TEXTFIELD_FONT);
        textField.setBackground(TEXTFIELD_BG);
        Border lineBorder = new LineBorder(Color.LIGHT_GRAY);
        Border leftPadding = new EmptyBorder(0, 15, 0, 0);
        textField.setBorder(new CompoundBorder(lineBorder, leftPadding));
        textField.setForeground(Color.DARK_GRAY);
    }

    private boolean validateInputs() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String address = addressField.getText().trim();
        String contact = contactNumberField.getText().trim();
        String email = emailField.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || address.isEmpty() || contact.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!isValidContactNumber(contact)) {
            JOptionPane.showMessageDialog(this, "Contact number must be numeric and up to 11 digits.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private boolean isValidContactNumber(String contact) {
        if (contact == null || contact.trim().isEmpty()) {
            return false;
        }
        Pattern pattern = Pattern.compile("^\\d{1,11}$");
        Matcher matcher = pattern.matcher(contact);
        return matcher.matches();
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        Pattern pattern = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    private String generateClientID() {
        int maxIdNum = 0;
        for (Client client : dataManager.getClients()) {
            String id = client.getClientID();
            if (id.startsWith("CL-")) {
                try {
                    int num = Integer.parseInt(id.substring(3));
                    if (num > maxIdNum) {
                        maxIdNum = num;
                    }
                } catch (NumberFormatException e) {
                }
            }
        }
        return String.format("CL-%04d", maxIdNum + 1);
    }
}

class ClientDetailsPanel extends JPanel {
    private static final Color HEADER_GREEN = new Color(107, 196, 65);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 28);
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Font VALUE_FONT = new Font("Arial", Font.BOLD, 16);

    private JLabel clientIDValue;
    private JLabel fullNameValue;
    private JLabel addressValue;
    private JLabel contactValue;
    private JLabel emailValue;
    private DataManager dataManager;
    private Client client;

    public ClientDetailsPanel(DataManager dataManager, Client client) {
        this.dataManager = dataManager;
        this.client = client;
        setLayout(new BorderLayout(0, 0));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        headerPanel.setBackground(Color.WHITE);
        JLabel titleLabel = new JLabel("My Profile", SwingConstants.CENTER);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(HEADER_GREEN);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridBagLayout());
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        infoPanel.add(createLabel("Client ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        clientIDValue = createValueLabel("");
        infoPanel.add(clientIDValue, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        infoPanel.add(createLabel("Full Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        fullNameValue = createValueLabel("");
        infoPanel.add(fullNameValue, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        infoPanel.add(createLabel("Address:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        addressValue = createValueLabel("");
        infoPanel.add(addressValue, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        infoPanel.add(createLabel("Contact Number:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        contactValue = createValueLabel("");
        infoPanel.add(contactValue, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        infoPanel.add(createLabel("Email Address:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        emailValue = createValueLabel("");
        infoPanel.add(emailValue, gbc);

        add(infoPanel, BorderLayout.CENTER);
        displayClientInfo();
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        return label;
    }

    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(VALUE_FONT);
        return label;
    }

    public void displayClientInfo() {
        if (client != null) {
            clientIDValue.setText(client.getClientID());
            fullNameValue.setText(client.getFullName());
            addressValue.setText(client.getAddress());
            contactValue.setText(client.getContactNumber());
            emailValue.setText(client.getEmail());
        } else {
            clientIDValue.setText("N/A");
            fullNameValue.setText("N/A");
            addressValue.setText("N/A");
            contactValue.setText("N/A");
            emailValue.setText("N/A");
        }
    }
}

class MyReservationsPanel extends JPanel {
    private static final Color HEADER_GREEN = new Color(107, 196, 65);
    private static final Font HEADER_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font TABLE_HEADER_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font TABLE_FONT = new Font("Arial", Font.PLAIN, 12);
    private static final Color BUTTON_COLOR = new Color(70, 130, 180);
    private static final Color BUTTON_HOVER_COLOR = new Color(50, 100, 150);

    private DataManager dataManager;
    private Client loggedInClient;
    private JTable reservationsTable;
    private DefaultTableModel tableModel;

    public MyReservationsPanel(DataManager dataManager, Client client) {
        this.dataManager = dataManager;
        this.loggedInClient = client;
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel titleLabel = new JLabel("My Reservations", SwingConstants.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(HEADER_GREEN);
        add(titleLabel, BorderLayout.NORTH);

        String[] columnNames = {"Reservation ID", "Room Type", "Rooms", "Guests", "Check-in", "Check-out", "Lunch", "Dinner", "Total Price", "Amount Paid", "Balance", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reservationsTable = new JTable(tableModel);
        reservationsTable.setFont(TABLE_FONT);
        reservationsTable.getTableHeader().setFont(TABLE_HEADER_FONT);
        reservationsTable.setRowHeight(25);
        reservationsTable.setFillsViewportHeight(true);
        reservationsTable.setBackground(Color.WHITE);
        reservationsTable.getTableHeader().setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(reservationsTable);
        add(scrollPane, BorderLayout.CENTER);

        populateReservationsTable();
    }

    public void populateReservationsTable() {
        tableModel.setRowCount(0);

        List<Reservation> clientReservations = dataManager.getReservations().stream()
                .filter(r -> r.getClientID().equals(loggedInClient.getClientID()))
                .sorted(Comparator.comparing(Reservation::getCheckInDate).reversed())
                .collect(Collectors.toList());

        for (Reservation res : clientReservations) {
            Object[] rowData = {
                    res.getReservationID(),
                    res.getRoomType(),
                    res.getNumberOfRooms(),
                    res.getNumberOfGuests(),
                    res.getCheckInDate().format(DateTimeFormatter.ofPattern("MMM dd,YYYY")),
                    res.getCheckOutDate().format(DateTimeFormatter.ofPattern("MMM dd,YYYY")),
                    res.getIncludesLunch() ? "Yes" : "No",
                    res.getIncludesDinner() ? "Yes" : "No",
                    String.format("P%.2f", res.getTotalPrice()),
                    String.format("P%.2f", res.getAmountPaid()),
                    String.format("P%.2f", res.getRemainingBalance()),
                    res.getStatus().name().replace("_", " ")
            };
            tableModel.addRow(rowData);
        }
    }
}

class ClientCancellationPanel extends JPanel {
    private static final Color HEADER_GREEN = new Color(107, 196, 65);
    private static final Font HEADER_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font TABLE_HEADER_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font TABLE_FONT = new Font("Arial", Font.PLAIN, 12);
    private static final Color BUTTON_COLOR = new Color(255, 100, 100);
    private static final Color BUTTON_HOVER_COLOR = new Color(200, 80, 80);

    private DataManager dataManager;
    private Client loggedInClient;
    private JTable reservationsTable;
    private DefaultTableModel tableModel;

    public ClientCancellationPanel(DataManager dataManager, Client client) {
        this.dataManager = dataManager;
        this.loggedInClient = client;
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel titleLabel = new JLabel("Request Reservation Cancellation", SwingConstants.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(HEADER_GREEN);
        add(titleLabel, BorderLayout.NORTH);

        String[] columnNames = {"Reservation ID", "Room Type", "Check-in", "Check-out", "Lunch", "Dinner", "Total Price", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reservationsTable = new JTable(tableModel);
        reservationsTable.setFont(TABLE_FONT);
        reservationsTable.getTableHeader().setFont(TABLE_HEADER_FONT);
        reservationsTable.setRowHeight(25);
        reservationsTable.setFillsViewportHeight(true);
        reservationsTable.setBackground(Color.WHITE);
        reservationsTable.getTableHeader().setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(reservationsTable);
        add(scrollPane, BorderLayout.CENTER);

        RoundedButton requestCancellationButton = new RoundedButton("Request Cancellation", BUTTON_COLOR, BUTTON_HOVER_COLOR, 10);
        requestCancellationButton.setForeground(Color.WHITE);
        requestCancellationButton.setFont(new Font("Arial", Font.BOLD, 16));
        requestCancellationButton.setPreferredSize(new Dimension(200, 45));
        requestCancellationButton.addActionListener(e -> requestCancellation());
        requestCancellationButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(requestCancellationButton);
        add(buttonPanel, BorderLayout.SOUTH);

        populateCancellableReservationsTable();
    }

    void populateCancellableReservationsTable() {
        tableModel.setRowCount(0);

        List<Reservation> cancellableReservations = dataManager.getReservations().stream()
                .filter(r -> r.getClientID().equals(loggedInClient.getClientID()) &&
                        (r.getStatus() == Reservation.Status.BOOKED || r.getStatus() == Reservation.Status.CANCELLATION_REQUESTED))
                .sorted(Comparator.comparing(Reservation::getCheckInDate))
                .collect(Collectors.toList());

        for (Reservation res : cancellableReservations) {
            Object[] rowData = {
                    res.getReservationID(),
                    res.getRoomType(),
                    res.getCheckInDate().format(DateTimeFormatter.ofPattern("MMM dd,YYYY")),
                    res.getCheckOutDate().format(DateTimeFormatter.ofPattern("MMM dd,YYYY")),
                    res.getIncludesLunch() ? "Yes" : "No",
                    res.getIncludesDinner() ? "Yes" : "No",
                    String.format("P%.2f", res.getTotalPrice()),
                    res.getStatus().name().replace("_", " ")
            };
            tableModel.addRow(rowData);
        }
    }

    private void requestCancellation() {
        int selectedRow = reservationsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation to request cancellation.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String reservationID = (String) tableModel.getValueAt(selectedRow, 0);
        Reservation reservation = dataManager.getReservationByID(reservationID);

        if (reservation == null) {
            JOptionPane.showMessageDialog(this, "Reservation not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (reservation.getStatus() == Reservation.Status.CANCELLATION_REQUESTED) {
            JOptionPane.showMessageDialog(this, "Cancellation request for this reservation is already pending.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to request cancellation for Reservation ID: " + reservationID + "?",
                "Confirm Cancellation Request", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            reservation.setStatus(Reservation.Status.CANCELLATION_REQUESTED);
            dataManager.updateReservation(reservation);
            dataManager.saveAllData();
            populateCancellableReservationsTable();
            JOptionPane.showMessageDialog(this, "Cancellation request submitted for Reservation ID: " + reservationID + ". Please await manager's approval.", "Request Sent", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}

class ReservePanel extends JPanel {
    private static final Color GREEN = new Color(107, 196, 65);
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 14);
    private static final Font HEADER_FONT = new Font("Arial", Font.BOLD, 16);
    private static final Font SECTION_HEADER_FONT = new Font("Arial", Font.BOLD, 16);
    private static final Color PRICE_PURPLE = new Color(180, 150, 220);
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    private JTextField clientIDTextField;
    private JDatePickerImpl checkInDatePicker;
    private JDatePickerImpl checkOutDatePicker;
    private JComboBox<String> roomTypeComboBox;
    private JTextField numberOfRoomsField;
    private JTextField numberOfGuestsField;
    private JCheckBox lunchCheckBox;
    private JCheckBox dinnerCheckBox;
    private JRadioButton thirtyPercentRadio;
    private JRadioButton fullAmountRadio;
    private ButtonGroup paymentButtonGroup;
    private RoundedButton confirmReservationButton;
    private JLabel estimatedPriceLabel;
    private JLabel totalAmountLabel;
    private JLabel amountToPayLabel;

    private DataManager dataManager;
    private Client loggedInClient;
    private JFrame parentFrame;

    private double currentCalculatedTotal = 0.0;
    private double currentAmountToPay = 0.0;

    public ReservePanel(DataManager dataManager, Client client, JFrame parentFrame) {
        this.dataManager = dataManager;
        this.loggedInClient = client;
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout(20, 20));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(30, 30, 30, 30));
        setMinimumSize(new Dimension(900, 700));
        setPreferredSize(new Dimension(900, 700));

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel headerLabel = new JLabel("New Room Reservation", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 28));
        headerLabel.setForeground(GREEN);
        headerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(headerLabel);
        formPanel.add(Box.createVerticalStrut(20));

        JPanel clientIDPanel = createSectionPanel("Client Information");
        clientIDTextField = new JTextField(loggedInClient.getClientID());
        clientIDTextField.setEditable(false);
        clientIDTextField.setBackground(new Color(240, 240, 240));
        clientIDTextField.setFont(LABEL_FONT);
        clientIDPanel.add(createLabeledPanel("Client ID:", clientIDTextField));
        formPanel.add(clientIDPanel);
        formPanel.add(Box.createVerticalStrut(15));

        JPanel reservationDetailsPanel = createSectionPanel("Reservation Details");
        UtilDateModel checkInModel = new UtilDateModel();
        Properties p = new Properties();
        p.put("text.today", "Today");
        p.put("text.month", "Month");
        p.put("text.year", "Year");
        JDatePanelImpl checkInDatePanel = new JDatePanelImpl(checkInModel, p);
        checkInDatePicker = new JDatePickerImpl(checkInDatePanel, new DateLabelFormatter());

        UtilDateModel checkOutModel = new UtilDateModel();
        JDatePanelImpl checkOutDatePanel = new JDatePanelImpl(checkOutModel, p);
        checkOutDatePicker = new JDatePickerImpl(checkOutDatePanel, new DateLabelFormatter());

        String[] roomTypes = dataManager.getRoomTypeConfigs().stream()
                .map(RoomTypeConfig::getTypeName)
                .toArray(String[]::new);
        roomTypeComboBox = new JComboBox<>(roomTypes);
        roomTypeComboBox.setFont(LABEL_FONT);
        ((JLabel)roomTypeComboBox.getRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

        numberOfRoomsField = new JTextField("1", 5);
        setupNumericValidation(numberOfRoomsField);
        numberOfRoomsField.setFont(LABEL_FONT);

        numberOfGuestsField = new JTextField("1", 5);
        setupNumericValidation(numberOfGuestsField);
        numberOfGuestsField.setFont(LABEL_FONT);

        reservationDetailsPanel.add(createLabeledPanel("Check-in Date:", checkInDatePicker));
        reservationDetailsPanel.add(createLabeledPanel("Check-out Date:", checkOutDatePicker));
        reservationDetailsPanel.add(createLabeledPanel("Room Type:", roomTypeComboBox));
        reservationDetailsPanel.add(createLabeledPanel("Number of Rooms:", numberOfRoomsField));
        reservationDetailsPanel.add(createLabeledPanel("Number of Guests:", numberOfGuestsField));

        formPanel.add(reservationDetailsPanel);
        formPanel.add(Box.createVerticalStrut(15));

        JPanel mealOptionsPanel = createSectionPanel("Meal Options");
        lunchCheckBox = new JCheckBox("Include Lunch (P250.00/person)");
        dinnerCheckBox = new JCheckBox("Include Dinner (P350.00/person)");
        lunchCheckBox.setFont(LABEL_FONT);
        dinnerCheckBox.setFont(LABEL_FONT);
        mealOptionsPanel.add(lunchCheckBox);
        mealOptionsPanel.add(dinnerCheckBox);
        formPanel.add(mealOptionsPanel);
        formPanel.add(Box.createVerticalStrut(15));

        JPanel paymentOptionsPanel = createSectionPanel("Payment Options");
        thirtyPercentRadio = new JRadioButton("30% Reservation Fee");
        fullAmountRadio = new JRadioButton("Pay Full Amount");
        paymentButtonGroup = new ButtonGroup();
        paymentButtonGroup.add(thirtyPercentRadio);
        paymentButtonGroup.add(fullAmountRadio);
        thirtyPercentRadio.setFont(LABEL_FONT);
        fullAmountRadio.setFont(LABEL_FONT);
        fullAmountRadio.setSelected(true);
        paymentOptionsPanel.add(thirtyPercentRadio);
        paymentOptionsPanel.add(fullAmountRadio);
        formPanel.add(paymentOptionsPanel);
        formPanel.add(Box.createVerticalStrut(15));

        JPanel calculationPanel = new JPanel(new GridBagLayout());
        calculationPanel.setBackground(Color.WHITE);
        calculationPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(GREEN), "Calculation Summary",
                TitledBorder.LEFT, TitledBorder.TOP, SECTION_HEADER_FONT, GREEN));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        calculationPanel.add(new JLabel("Estimated Room/Service Price:", JLabel.RIGHT), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        estimatedPriceLabel = new JLabel("P0.00", JLabel.LEFT);
        estimatedPriceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        estimatedPriceLabel.setForeground(PRICE_PURPLE);
        calculationPanel.add(estimatedPriceLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        calculationPanel.add(new JLabel("Total Amount Due:", JLabel.RIGHT), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        totalAmountLabel = new JLabel("P0.00", JLabel.LEFT);
        totalAmountLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalAmountLabel.setForeground(PRICE_PURPLE);
        calculationPanel.add(totalAmountLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        calculationPanel.add(new JLabel("Amount to Pay Now:", JLabel.RIGHT), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        amountToPayLabel = new JLabel("P0.00", JLabel.LEFT);
        amountToPayLabel.setFont(new Font("Arial", Font.BOLD, 16));
        amountToPayLabel.setForeground(GREEN);
        calculationPanel.add(amountToPayLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        confirmReservationButton = new RoundedButton("Confirm Reservation", GREEN, new Color(85, 157, 52), 10);
        confirmReservationButton.addActionListener(e -> confirmReservation());
        confirmReservationButton.setPreferredSize(new Dimension(200, 45));
        calculationPanel.add(confirmReservationButton, gbc);

        formPanel.add(calculationPanel);

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        checkInDatePicker.getModel().addChangeListener(e -> calculateAndDisplayPrice());
        checkOutDatePicker.getModel().addChangeListener(e -> calculateAndDisplayPrice());
        roomTypeComboBox.addActionListener(e -> calculateAndDisplayPrice());
        lunchCheckBox.addActionListener(e -> calculateAndDisplayPrice());
        dinnerCheckBox.addActionListener(e -> calculateAndDisplayPrice());
        thirtyPercentRadio.addActionListener(e -> calculateAndDisplayPrice());
        fullAmountRadio.addActionListener(e -> calculateAndDisplayPrice());

        numberOfRoomsField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { calculateAndDisplayPrice(); }
            public void removeUpdate(DocumentEvent e) { calculateAndDisplayPrice(); }
            public void insertUpdate(DocumentEvent e) { calculateAndDisplayPrice(); }
        });
        numberOfGuestsField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { calculateAndDisplayPrice(); }
            public void removeUpdate(DocumentEvent e) { calculateAndDisplayPrice(); }
            public void insertUpdate(DocumentEvent e) { calculateAndDisplayPrice(); }
        });

        calculateAndDisplayPrice();
    }

    private JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(0, 2, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(GREEN), title,
                TitledBorder.LEFT, TitledBorder.TOP, SECTION_HEADER_FONT, GREEN));
        return panel;
    }

    private JPanel createLabeledPanel(String labelText, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(5, 0));
        panel.setBackground(Color.WHITE);
        JLabel label = new JLabel(labelText);
        label.setFont(LABEL_FONT);
        panel.add(label, BorderLayout.WEST);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private void setupNumericValidation(JTextField field) {
        field.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    e.consume();
                }
            }
        });
    }

    private void calculateAndDisplayPrice() {
        try {
            LocalDate checkIn = ((UtilDateModel) checkInDatePicker.getModel()).getValue() != null ?
                    Instant.ofEpochMilli(((UtilDateModel) checkInDatePicker.getModel()).getValue().getTime())
                            .atZone(ZoneId.systemDefault()).toLocalDate() : null;
            LocalDate checkOut = ((UtilDateModel) checkOutDatePicker.getModel()).getValue() != null ?
                    Instant.ofEpochMilli(((UtilDateModel) checkOutDatePicker.getModel()).getValue().getTime())
                            .atZone(ZoneId.systemDefault()).toLocalDate() : null;

            String selectedRoomType = (String) roomTypeComboBox.getSelectedItem();
            int numberOfRooms = Integer.parseInt(numberOfRoomsField.getText().isEmpty() ? "0" : numberOfRoomsField.getText());
            int numberOfGuests = Integer.parseInt(numberOfGuestsField.getText().isEmpty() ? "0" : numberOfGuestsField.getText());
            boolean includeLunch = lunchCheckBox.isSelected();
            boolean includeDinner = dinnerCheckBox.isSelected();

            if (checkIn == null || checkOut == null || checkIn.isAfter(checkOut) || checkIn.isEqual(checkOut) || numberOfRooms <= 0 || numberOfGuests <= 0) {
                estimatedPriceLabel.setText("P0.00");
                totalAmountLabel.setText("P0.00");
                amountToPayLabel.setText("P0.00");
                currentCalculatedTotal = 0.0;
                currentAmountToPay = 0.0;
                return;
            }

            long numNights = ChronoUnit.DAYS.between(checkIn, checkOut);
            if (numNights <= 0) {
                estimatedPriceLabel.setText("P0.00");
                totalAmountLabel.setText("P0.00");
                amountToPayLabel.setText("P0.00");
                currentCalculatedTotal = 0.0;
                currentAmountToPay = 0.0;
                return;
            }

            RoomTypeConfig roomConfig = dataManager.getRoomTypeConfigByName(selectedRoomType);
            if (roomConfig == null) {
                JOptionPane.showMessageDialog(this, "Selected room type not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double roomCost = roomConfig.getBasePricePerUnit() * numberOfRooms * numNights;

            int maxAllowedGuestsForRooms = roomConfig.getMaxOccupancy() * numberOfRooms;
            double extraPersonCharge = 0.0;
            if (numberOfGuests > maxAllowedGuestsForRooms) {
                extraPersonCharge = (numberOfGuests - maxAllowedGuestsForRooms) * 500.00;
            }

            double mealCost = 0.0;
            if (includeLunch) {
                mealCost += (250.00 * numberOfGuests);
            }
            if (includeDinner) {
                mealCost += (350.00 * numberOfGuests);
            }

            currentCalculatedTotal = roomCost + extraPersonCharge + mealCost;

            if (thirtyPercentRadio.isSelected()) {
                currentAmountToPay = currentCalculatedTotal * 0.30;
            } else {
                currentAmountToPay = currentCalculatedTotal;
            }

            estimatedPriceLabel.setText(String.format("P%.2f", roomCost + extraPersonCharge + mealCost));
            totalAmountLabel.setText(String.format("P%.2f", currentCalculatedTotal));
            amountToPayLabel.setText(String.format("P%.2f", currentAmountToPay));

        } catch (NumberFormatException e) {
            estimatedPriceLabel.setText("P0.00");
            totalAmountLabel.setText("P0.00");
            amountToPayLabel.setText("P0.00");
            currentCalculatedTotal = 0.0;
            currentAmountToPay = 0.0;
        }
    }

    private void confirmReservation() {
        try {
            LocalDate checkIn = ((UtilDateModel) checkInDatePicker.getModel()).getValue() != null ?
                    Instant.ofEpochMilli(((UtilDateModel) checkInDatePicker.getModel()).getValue().getTime())
                            .atZone(ZoneId.systemDefault()).toLocalDate() : null;
            LocalDate checkOut = ((UtilDateModel) checkOutDatePicker.getModel()).getValue() != null ?
                    Instant.ofEpochMilli(((UtilDateModel) checkOutDatePicker.getModel()).getValue().getTime())
                            .atZone(ZoneId.systemDefault()).toLocalDate() : null;

            String selectedRoomType = (String) roomTypeComboBox.getSelectedItem();
            int numberOfRooms = Integer.parseInt(numberOfRoomsField.getText().isEmpty() ? "0" : numberOfRoomsField.getText());
            int numberOfGuests = Integer.parseInt(numberOfGuestsField.getText().isEmpty() ? "0" : numberOfGuestsField.getText());
            boolean includeLunch = lunchCheckBox.isSelected();
            boolean includeDinner = dinnerCheckBox.isSelected();

            if (checkIn == null || checkOut == null) {
                JOptionPane.showMessageDialog(this, "Please select both check-in and check-out dates.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (checkIn.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "Check-in date cannot be in the past.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (checkOut.isBefore(checkIn) || checkOut.isEqual(checkIn)) {
                JOptionPane.showMessageDialog(this, "Check-out date must be after check-in date.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (numberOfRooms <= 0) {
                JOptionPane.showMessageDialog(this, "Number of rooms must be at least 1.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (numberOfGuests <= 0) {
                JOptionPane.showMessageDialog(this, "Number of guests must be at least 1.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            RoomTypeConfig roomConfig = dataManager.getRoomTypeConfigByName(selectedRoomType);
            if (roomConfig == null) {
                JOptionPane.showMessageDialog(this, "Selected room type not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int maxAllowedGuestsForRooms = roomConfig.getMaxOccupancy() * numberOfRooms;
            if (numberOfGuests > maxAllowedGuestsForRooms) {
                int warningConfirm = JOptionPane.showConfirmDialog(this,
                        String.format("The selected room type(s) can accommodate up to %d guests. You have specified %d guests. Additional charges will apply. Do you wish to proceed?",
                                maxAllowedGuestsForRooms, numberOfGuests),
                        "Guest Count Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (warningConfirm == JOptionPane.NO_OPTION) {
                    return;
                }
            }

            calculateAndDisplayPrice();

            String reservationID = generateReservationID();
            double amountPaid = currentAmountToPay;
            double remainingBalance = currentCalculatedTotal - currentAmountToPay;

            Reservation newReservation = new Reservation(
                    reservationID,
                    loggedInClient.getClientID(),
                    selectedRoomType,
                    numberOfRooms,
                    checkIn,
                    checkOut,
                    numberOfGuests,
                    includeLunch,
                    includeDinner,
                    currentCalculatedTotal,
                    amountPaid,
                    remainingBalance,
                    Reservation.Status.BOOKED
            );

            dataManager.addReservation(newReservation);
            dataManager.saveAllData();

            JOptionPane.showMessageDialog(this,
                    "Reservation confirmed successfully!\n" +
                            "Reservation ID: " + reservationID + "\n" +
                            "Total Amount: P" + String.format("%.2f", currentCalculatedTotal) + "\n" +
                            "Amount Paid: P" + String.format("%.2f", amountPaid) + "\n" +
                            "Remaining Balance: P" + String.format("%.2f", remainingBalance),
                    "Reservation Success", JOptionPane.INFORMATION_MESSAGE);

            EReceiptDialog eReceipt = new EReceiptDialog(parentFrame, loggedInClient, newReservation, roomConfig);
            eReceipt.setVisible(true);

            clearForm();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for rooms and guests.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "An error occurred during reservation: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private String generateReservationID() {
        long timestamp = Instant.now().toEpochMilli();
        int randomSuffix = new Random().nextInt(1000);
        return "RES-" + timestamp + "-" + String.format("%03d", randomSuffix);
    }

    private void clearForm() {
        ((UtilDateModel) checkInDatePicker.getModel()).setValue(null);
        ((UtilDateModel) checkOutDatePicker.getModel()).setValue(null);
        roomTypeComboBox.setSelectedIndex(0);
        numberOfRoomsField.setText("1");
        numberOfGuestsField.setText("1");
        lunchCheckBox.setSelected(false);
        dinnerCheckBox.setSelected(false);
        fullAmountRadio.setSelected(true);
        estimatedPriceLabel.setText("P0.00");
        totalAmountLabel.setText("P0.00");
        amountToPayLabel.setText("P0.00");
        currentCalculatedTotal = 0.0;
        currentAmountToPay = 0.0;
    }
}

class PriceTablePanel extends JPanel {
    private static final Color HEADER_GREEN = new Color(107, 196, 65);
    private static final Font HEADER_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font TABLE_HEADER_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font TABLE_FONT = new Font("Arial", Font.PLAIN, 12);
    private static final Color PRICE_PURPLE = new Color(180, 150, 220);

    private DataManager dataManager;
    private JTable roomPriceTable;
    private DefaultTableModel tableModel;

    public PriceTablePanel(DataManager dataManager) {
        this.dataManager = dataManager;
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel titleLabel = new JLabel("Room Price List", SwingConstants.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(HEADER_GREEN);
        add(titleLabel, BorderLayout.NORTH);

        String[] columnNames = {"Room Type", "Max # of Pax", "Price Per Unit"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        roomPriceTable = new JTable(tableModel);
        roomPriceTable.setFont(TABLE_FONT);
        roomPriceTable.getTableHeader().setFont(TABLE_HEADER_FONT);
        roomPriceTable.setRowHeight(25);
        roomPriceTable.setFillsViewportHeight(true);
        roomPriceTable.setBackground(Color.WHITE);
        roomPriceTable.getTableHeader().setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(roomPriceTable);
        add(scrollPane, BorderLayout.CENTER);

        populateRoomPriceListTable();
    }

    public void populateRoomPriceListTable() {
        tableModel.setRowCount(0);
        List<RoomTypeConfig> roomConfigs = dataManager.getRoomTypeConfigs();
        for (RoomTypeConfig config : roomConfigs) {
            Object[] rowData = {
                    config.getTypeName(),
                    config.getMaxOccupancy(),
                    String.format("P%.2f", config.getBasePricePerUnit())
            };
            tableModel.addRow(rowData);
        }
    }
}


class ClientDashboardPanel extends JPanel {

    private static final Color HEADER_GREEN = new Color(107, 196, 65);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font MENU_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Color LIGHT_GRAY = new Color(220, 220, 220);

    private CardLayout contentCardLayout;
    private JPanel contentPanelsContainer;
    private JFrame parentFrame;
    private DataManager dataManager;
    private Client loggedInClient;

    private String activeMenu = "My Profile";

    private MyReservationsPanel myReservationsPanel;
    private ClientDetailsPanel clientDetailsPanel;
    private ReservePanel reservePanel;
    private ClientCancellationPanel clientCancellationPanel;
    private PriceTablePanel priceTablePanel;

    public ClientDashboardPanel(JFrame parentFrame, DataManager dataManager, Client client) {
        this.parentFrame = parentFrame;
        this.dataManager = dataManager;
        this.loggedInClient = client;

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        contentPanelsContainer = new JPanel();
        contentCardLayout = new CardLayout();
        contentPanelsContainer.setLayout(contentCardLayout);
        contentPanelsContainer.setBackground(Color.WHITE);

        clientDetailsPanel = new ClientDetailsPanel(dataManager, loggedInClient);
        myReservationsPanel = new MyReservationsPanel(dataManager, loggedInClient);
        reservePanel = new ReservePanel(dataManager, loggedInClient, parentFrame);
        clientCancellationPanel = new ClientCancellationPanel(dataManager, loggedInClient);
        priceTablePanel = new PriceTablePanel(dataManager);

        contentPanelsContainer.add(clientDetailsPanel, "My Profile");
        contentPanelsContainer.add(myReservationsPanel, "View Reservation");
        contentPanelsContainer.add(reservePanel, "New Reservation");
        contentPanelsContainer.add(clientCancellationPanel, "Request Cancellation");
        contentPanelsContainer.add(priceTablePanel, "Price Table");

        JPanel sideMenuPanel = createSideMenuPanel();
        add(sideMenuPanel, BorderLayout.WEST);
        add(contentPanelsContainer, BorderLayout.CENTER);

        showContentPanel("My Profile");
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_GREEN);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Client Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        RoundedButton logoutButton = new RoundedButton("Logout", new Color(255, 100, 100), new Color(200, 80, 80), 10);
        logoutButton.setFont(new Font("Arial", Font.BOLD, 16));
        logoutButton.setPreferredSize(new Dimension(100, 40));
        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                parentFrame.dispose();
                new Hotel().setVisible(true);
            }
        });
        JPanel logoutWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        logoutWrapper.setOpaque(false);
        logoutWrapper.add(logoutButton);
        headerPanel.add(logoutWrapper, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createSideMenuPanel() {
        JPanel sideMenuPanel = new JPanel();
        sideMenuPanel.setLayout(new BoxLayout(sideMenuPanel, BoxLayout.Y_AXIS));
        sideMenuPanel.setBackground(Color.WHITE);
        sideMenuPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, LIGHT_GRAY),
                new EmptyBorder(30, 20, 30, 20)));
        sideMenuPanel.setMinimumSize(new Dimension(200, 500));
        sideMenuPanel.setPreferredSize(new Dimension(250, 1000));

        addMenuItem(sideMenuPanel, "New Reservation");
        addMenuItem(sideMenuPanel, "View Reservation");
        addMenuItem(sideMenuPanel, "Price Table");
        addMenuItem(sideMenuPanel, "My Profile");
        addMenuItem(sideMenuPanel, "Request Cancellation");

        sideMenuPanel.add(Box.createVerticalGlue());

        return sideMenuPanel;
    }

    private void addMenuItem(JPanel parent, String text) {
        JLabel label = new JLabel(text);
        label.setFont(MENU_FONT);
        label.setBorder(new EmptyBorder(10, 10, 10, 10));
        label.setOpaque(false);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.getAccessibleContext().setAccessibleName(text);

        updateMenuLabelStyle(label, text.equals(activeMenu));

        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!text.equals(activeMenu)) {
                    label.setFont(label.getFont().deriveFont(Font.BOLD));
                    label.setForeground(Color.BLACK);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!text.equals(activeMenu)) {
                    updateMenuLabelStyle(label, false);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                setActiveMenu(text);
                showContentPanel(text);
            }
        });

        parent.add(label);
        parent.add(Box.createVerticalStrut(5));
    }

    private void updateMenuLabelStyle(JLabel label, boolean isActive) {
        if (isActive) {
            label.setFont(label.getFont().deriveFont(Font.BOLD));
            label.setForeground(Color.BLACK);
        } else {
            label.setForeground(Color.DARK_GRAY);
            label.setFont(MENU_FONT);
        }
    }

    public void setActiveMenu(String menuName) {
        this.activeMenu = menuName;

        Component westComp = null;
        if (getLayout() instanceof BorderLayout) {
            westComp = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.WEST);
        }

        if (westComp instanceof JPanel) {
            JPanel sideMenu = (JPanel) westComp;
            for (Component comp : sideMenu.getComponents()) {
                if (comp instanceof JLabel) {
                    JLabel menuItem = (JLabel) comp;
                    updateMenuLabelStyle(menuItem, menuItem.getAccessibleContext().getAccessibleName().equals(menuName));
                }
            }
        }
    }

    private void showContentPanel(String panelName) {
        contentCardLayout.show(contentPanelsContainer, panelName);
        if (panelName.equals("View Reservation") && myReservationsPanel != null) {
            myReservationsPanel.populateReservationsTable();
        } else if (panelName.equals("My Profile") && clientDetailsPanel != null) {
            clientDetailsPanel.displayClientInfo();
        } else if (panelName.equals("Request Cancellation") && clientCancellationPanel != null) {
            clientCancellationPanel.populateCancellableReservationsTable();
        } else if (panelName.equals("Price Table") && priceTablePanel != null) {
            priceTablePanel.populateRoomPriceListTable();
        }
    }
}

class ReceptionistConsole extends JFrame {
    private static final Color HEADER_BLUE = new Color(50, 150, 200);
    private static final Color PRIMARY_BLUE = new Color(70, 130, 180);
    private static final Color ACCENT_BLUE = new Color(100, 170, 220);

    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 28);
    private static final Font MENU_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 16);
    private static final Font TABLE_HEADER_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font TABLE_FONT = new Font("Arial", Font.PLAIN, 12);
    private static final Color LIGHT_GRAY = new Color(220, 220, 220);

    private DataManager dataManager;
    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    private String activeMenu = "All Reservations";

    private JTable allReservationsTable;
    private DefaultTableModel allReservationsTableModel;
    private JTable checkedInTable;
    private DefaultTableModel checkedInDataModel;
    private JTable checkedOutTable;
    private DefaultTableModel checkedOutDataModel;
    private JTable guestLookupTable;
    private DefaultTableModel guestLookupTableModel;

    private JTextField searchField;
    private JComboBox<String> filterComboBox;
    private JComboBox<String> sortComboBox;
    private JTextField checkInIDInputField;
    private JTextField checkOutIDInputField;


    public ReceptionistConsole(DataManager dataManager) {
        this.dataManager = dataManager;
        setTitle("DLSL Hotel - Receptionist Console");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setUndecorated(true);
        getRootPane().setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        setContentPane(mainPanel);

        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel sideMenuPanel = createSideMenuPanel();
        mainPanel.add(sideMenuPanel, BorderLayout.WEST);

        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(Color.WHITE);

        mainContentPanel.add(createAllReservationsPanel(), "AllReservations");
        mainContentPanel.add(createCheckedInGuestsPanel(), "CheckedIn");
        mainContentPanel.add(createCheckedOutHistoryPanel(), "CheckedOut");
        mainContentPanel.add(createGuestLookupPanel(), "GuestLookup");
        mainContentPanel.add(createCheckInPanel(), "CheckIn");
        mainContentPanel.add(createCheckOutPanel(), "CheckOut");

        mainPanel.add(mainContentPanel, BorderLayout.CENTER);

        showContentPanel("All Reservations");
        populateAllTables();
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_BLUE);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Receptionist Console", SwingConstants.CENTER);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        RoundedButton logoutButton = new RoundedButton("Logout", new Color(255, 100, 100), new Color(200, 80, 80), 10);
        logoutButton.setFont(new Font("Arial", Font.BOLD, 16));
        logoutButton.setPreferredSize(new Dimension(100, 40));
        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new Hotel().setVisible(true);
            }
        });
        JPanel logoutWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        logoutWrapper.setOpaque(false);
        logoutWrapper.add(logoutButton);
        headerPanel.add(logoutWrapper, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createSideMenuPanel() {
        JPanel sideMenuPanel = new JPanel();
        sideMenuPanel.setLayout(new BoxLayout(sideMenuPanel, BoxLayout.Y_AXIS));
        sideMenuPanel.setBackground(Color.WHITE);
        sideMenuPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, LIGHT_GRAY),
                new EmptyBorder(30, 20, 30, 20)));
        sideMenuPanel.setMinimumSize(new Dimension(200, 500));
        sideMenuPanel.setPreferredSize(new Dimension(250, 1000));

        addMenuItem(sideMenuPanel, "All Reservations");
        addMenuItem(sideMenuPanel, "Check In");
        addMenuItem(sideMenuPanel, "Check Out");
        addMenuItem(sideMenuPanel, "Guest Look up");

        sideMenuPanel.add(Box.createVerticalGlue());

        return sideMenuPanel;
    }

    private void addMenuItem(JPanel parent, String text) {
        JLabel label = new JLabel(text);
        label.setFont(MENU_FONT);
        label.setBorder(new EmptyBorder(10, 10, 10, 10));
        label.setOpaque(false);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.getAccessibleContext().setAccessibleName(text);

        updateMenuLabelStyle(label, text.equals(activeMenu));

        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!text.equals(activeMenu)) {
                    label.setFont(label.getFont().deriveFont(Font.BOLD));
                    label.setForeground(Color.BLACK);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!text.equals(activeMenu)) {
                    updateMenuLabelStyle(label, false);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                setActiveMenu(text);
                showContentPanel(text);
            }
        });

        parent.add(label);
        parent.add(Box.createVerticalStrut(5));
    }

    private void updateMenuLabelStyle(JLabel label, boolean isActive) {
        if (isActive) {
            label.setFont(label.getFont().deriveFont(Font.BOLD));
            label.setForeground(Color.BLACK);
        } else {
            label.setForeground(Color.DARK_GRAY);
            label.setFont(MENU_FONT);
        }
    }

    public void setActiveMenu(String menuName) {
        this.activeMenu = menuName;

        Component westComp = null;
        if (getContentPane().getLayout() instanceof BorderLayout) {
            westComp = ((BorderLayout) getContentPane().getLayout()).getLayoutComponent(BorderLayout.WEST);
        }

        if (westComp instanceof JPanel) {
            JPanel sideMenu = (JPanel) westComp;
            for (Component comp : sideMenu.getComponents()) {
                if (comp instanceof JLabel) {
                    JLabel menuItem = (JLabel) comp;
                    updateMenuLabelStyle(menuItem, menuItem.getAccessibleContext().getAccessibleName().equals(menuName));
                }
            }
        }
    }

    private void showContentPanel(String panelName) {
        cardLayout.show(mainContentPanel, panelName.replace(" ", ""));
        populateAllTables();
    }

    private JPanel createAllReservationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        controlsPanel.setBackground(Color.WHITE);

        searchField = new JTextField(20);
        searchField.setFont(LABEL_FONT);
        searchField.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(Color.LIGHT_GRAY), "Search by Reservation ID or Client Name", TitledBorder.LEFT, TitledBorder.TOP, LABEL_FONT, Color.DARK_GRAY));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterAndSortReservations(); }
            @Override public void removeUpdate(DocumentEvent e) { filterAndSortReservations(); }
            @Override public void changedUpdate(DocumentEvent e) { filterAndSortReservations(); }
        });
        controlsPanel.add(searchField);

        filterComboBox = new JComboBox<>(new String[]{"All", "With Balance", "Paid in Full", "Checked-In", "Checked-Out", "Cancelled", "Cancellation Requested"});
        filterComboBox.setFont(LABEL_FONT);
        filterComboBox.addActionListener(e -> filterAndSortReservations());
        controlsPanel.add(new JLabel("Filter By:"));
        controlsPanel.add(filterComboBox);

        sortComboBox = new JComboBox<>(new String[]{"None", "Check-in Date (Asc)", "Check-in Date (Desc)", "Client Name (Asc)", "Client Name (Desc)"});
        sortComboBox.setFont(LABEL_FONT);
        sortComboBox.addActionListener(e -> filterAndSortReservations());
        controlsPanel.add(new JLabel("Sort By:"));
        controlsPanel.add(sortComboBox);

        panel.add(controlsPanel, BorderLayout.NORTH);

        String[] columnNames = {"Reservation ID", "Client ID", "Client Name", "Room Type", "Rooms", "Guests", "Check-in", "Check-out", "Lunch", "Dinner", "Total Price", "Amount Paid", "Balance", "Status"};
        allReservationsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        allReservationsTable = new JTable(allReservationsTableModel);
        allReservationsTable.setFont(TABLE_FONT);
        allReservationsTable.getTableHeader().setFont(TABLE_HEADER_FONT);
        allReservationsTable.setRowHeight(25);
        allReservationsTable.setFillsViewportHeight(true);
        allReservationsTable.setBackground(Color.WHITE);
        allReservationsTable.getTableHeader().setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(allReservationsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel actionButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        actionButtonPanel.setBackground(Color.WHITE);

        RoundedButton viewClientInfoButton = new RoundedButton("View Client Info", PRIMARY_BLUE, new Color(50,100,150), 10);
        viewClientInfoButton.setFont(BUTTON_FONT);
        viewClientInfoButton.setPreferredSize(new Dimension(180, 45));
        viewClientInfoButton.addActionListener(e -> viewSelectedClientInfo());
        actionButtonPanel.add(viewClientInfoButton);

        panel.add(actionButtonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCheckedInGuestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        JLabel title = new JLabel("Currently Checked-In Guests", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(PRIMARY_BLUE);
        panel.add(title, BorderLayout.NORTH);

        String[] columnNames = {"Reservation ID", "Client ID", "Client Name", "Room Type", "Rooms", "Guests", "Check-in", "Check-out", "Lunch", "Dinner", "Status"};
        checkedInDataModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        checkedInTable = new JTable(checkedInDataModel);
        checkedInTable.setFont(TABLE_FONT);
        checkedInTable.getTableHeader().setFont(TABLE_HEADER_FONT);
        checkedInTable.setRowHeight(25);
        checkedInTable.setFillsViewportHeight(true);
        checkedInTable.setBackground(Color.WHITE);
        checkedInTable.getTableHeader().setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(checkedInTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCheckedOutHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        JLabel title = new JLabel("Checked-Out History", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(PRIMARY_BLUE);
        panel.add(title, BorderLayout.NORTH);

        String[] columnNames = {"Reservation ID", "Client ID", "Client Name", "Room Type", "Rooms", "Guests", "Check-in", "Check-out", "Lunch", "Dinner", "Status"};
        checkedOutDataModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        checkedOutTable = new JTable(checkedOutDataModel);
        checkedOutTable.setFont(TABLE_FONT);
        checkedOutTable.getTableHeader().setFont(TABLE_HEADER_FONT);
        checkedOutTable.setRowHeight(25);
        checkedOutTable.setFillsViewportHeight(true);
        checkedOutTable.setBackground(Color.WHITE);
        checkedOutTable.getTableHeader().setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(checkedOutTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createGuestLookupPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        JLabel title = new JLabel("Guest Lookup", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(PRIMARY_BLUE);
        panel.add(title, BorderLayout.NORTH);

        JTextField guestLookupField = new JTextField("Search by Client ID or Name...");
        guestLookupField.setFont(LABEL_FONT);
        guestLookupField.setForeground(Color.GRAY);
        guestLookupField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (guestLookupField.getText().equals("Search by Client ID or Name...")) {
                    guestLookupField.setText("");
                    guestLookupField.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (guestLookupField.getText().isEmpty()) {
                    guestLookupField.setText("Search by Client ID or Name...");
                    guestLookupField.setForeground(Color.GRAY);
                }
            }
        });

        guestLookupTableModel = new DefaultTableModel(new String[]{"Client ID", "Full Name", "Address", "Contact", "Email"}, 0);
        guestLookupTable = new JTable(guestLookupTableModel);
        guestLookupTable.setFont(TABLE_FONT);
        guestLookupTable.getTableHeader().setFont(TABLE_HEADER_FONT);
        guestLookupTable.setRowHeight(25);
        guestLookupTable.setFillsViewportHeight(true);
        guestLookupTable.setBackground(Color.WHITE);
        guestLookupTable.getTableHeader().setBackground(new Color(240, 240, 240));

        guestLookupField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filterGuestsForLookup(guestLookupField.getText(), guestLookupTableModel); }
            @Override
            public void removeUpdate(DocumentEvent e) { filterGuestsForLookup(guestLookupField.getText(), guestLookupTableModel); }
            @Override
            public void changedUpdate(DocumentEvent e) { filterGuestsForLookup(guestLookupField.getText(), guestLookupTableModel); }
        });

        JPanel searchPanel = new JPanel(new BorderLayout(5,5));
        searchPanel.add(guestLookupField, BorderLayout.CENTER);
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(guestLookupTable), BorderLayout.CENTER);

        return panel;
    }

    private void filterGuestsForLookup(String searchText, DefaultTableModel model) {
        model.setRowCount(0);
        if (searchText.isEmpty() || searchText.equalsIgnoreCase("search by client id or name...")) {
            return;
        }
        searchText = searchText.toLowerCase();

        for (Client client : dataManager.getClients()) {
            if (client.getClientID().toLowerCase().contains(searchText) ||
                    client.getFullName().toLowerCase().contains(searchText)) {
                model.addRow(new Object[]{
                        client.getClientID(),
                        client.getFullName(),
                        client.getAddress(),
                        client.getContactNumber(),
                        client.getEmail()
                });
            }
        }
    }


    private JPanel createCheckInPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(50, 50, 50, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Check-In Guest", SwingConstants.CENTER);
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_BLUE.darker());
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridy = 1; gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Reservation ID:"), gbc);

        gbc.gridx = 1;
        checkInIDInputField = new JTextField(20);
        checkInIDInputField.setFont(LABEL_FONT);
        panel.add(checkInIDInputField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        RoundedButton checkInButton = new RoundedButton("Perform Check-In", new Color(86, 179, 183), new Color(53, 162, 168), 10);
        checkInButton.setPreferredSize(new Dimension(200, 45));
        checkInButton.setFont(BUTTON_FONT);
        checkInButton.addActionListener(e -> performCheckIn(checkInIDInputField.getText().trim()));
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(checkInButton, gbc);

        return panel;
    }

    private JPanel createCheckOutPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(50, 50, 50, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Check-Out Guest", SwingConstants.CENTER);
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_BLUE.darker());
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridy = 1; gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Reservation ID:"), gbc);

        gbc.gridx = 1;
        checkOutIDInputField = new JTextField(20);
        checkOutIDInputField.setFont(LABEL_FONT);
        panel.add(checkOutIDInputField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        RoundedButton checkOutButton = new RoundedButton("Perform Check-Out", new Color(86, 179, 183), new Color(53, 162, 168), 10);
        checkOutButton.setPreferredSize(new Dimension(200, 45));
        checkOutButton.setFont(BUTTON_FONT);
        checkOutButton.addActionListener(e -> performCheckOut(checkOutIDInputField.getText().trim()));
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(checkOutButton, gbc);

        return panel;
    }

    private void populateAllTables() {
        populateReservationsTable(allReservationsTable, allReservationsTableModel);
        populateFilteredTable(checkedInDataModel, dataManager.getReservations(), Reservation.Status.CHECKED_IN);
        populateFilteredTable(checkedOutDataModel, dataManager.getReservations(), Reservation.Status.CHECKED_OUT);
    }

    private void populateReservationsTable(JTable table, DefaultTableModel model) {
        model.setRowCount(0);

        List<Reservation> allReservations = dataManager.getReservations();

        final String searchText = searchField.getText().trim().toLowerCase();
        final String filterOption = (String) filterComboBox.getSelectedItem();
        final String sortOption = (String) sortComboBox.getSelectedItem();

        List<Reservation> filteredAndSortedList = allReservations.stream()
                .filter(res -> {
                    String clientName = Optional.ofNullable(dataManager.getClientByID(res.getClientID()))
                            .map(Client::getFullName)
                            .orElse("").toLowerCase();
                    return res.getReservationID().toLowerCase().contains(searchText) || clientName.contains(searchText);
                })
                .filter(res -> {
                    switch (filterOption) {
                        case "All": return true;
                        case "With Balance": return res.getRemainingBalance() > 0.01;
                        case "Paid in Full": return res.getRemainingBalance() <= 0.01;
                        case "Checked-In": return res.getStatus() == Reservation.Status.CHECKED_IN;
                        case "Checked-Out": return res.getStatus() == Reservation.Status.CHECKED_OUT;
                        case "Cancelled": return res.getStatus() == Reservation.Status.CANCELLED;
                        case "Cancellation Requested": return res.getStatus() == Reservation.Status.CANCELLATION_REQUESTED;
                        default: return true;
                    }
                })
                .sorted((res1, res2) -> {
                    switch (sortOption) {
                        case "Check-in Date (Asc)": return res1.getCheckInDate().compareTo(res2.getCheckInDate());
                        case "Check-in Date (Desc)": return res2.getCheckInDate().compareTo(res1.getCheckInDate());
                        case "Client Name (Asc)":
                            String name1 = Optional.ofNullable(dataManager.getClientByID(res1.getClientID())).map(Client::getFullName).orElse("");
                            String name2 = Optional.ofNullable(dataManager.getClientByID(res2.getClientID())).map(Client::getFullName).orElse("");
                            return name1.compareToIgnoreCase(name2);
                        case "Client Name (Desc)":
                            String name3 = Optional.ofNullable(dataManager.getClientByID(res1.getClientID())).map(Client::getFullName).orElse("");
                            String name4 = Optional.ofNullable(dataManager.getClientByID(res2.getClientID())).map(Client::getFullName).orElse("");
                            return name4.compareToIgnoreCase(name3);
                        default: return 0;
                    }
                })
                .collect(Collectors.toList());

        for (Reservation res : filteredAndSortedList) {
            Client client = dataManager.getClientByID(res.getClientID());
            String clientName = (client != null) ? client.getFullName() : "N/A";
            Object[] rowData = {
                    res.getReservationID(),
                    res.getClientID(),
                    clientName,
                    res.getRoomType(),
                    res.getNumberOfRooms(),
                    res.getNumberOfGuests(),
                    res.getCheckInDate().format(DateTimeFormatter.ofPattern("MMM dd,YYYY")),
                    res.getCheckOutDate().format(DateTimeFormatter.ofPattern("MMM dd,YYYY")),
                    res.getIncludesLunch() ? "Yes" : "No",
                    res.getIncludesDinner() ? "Yes" : "No",
                    String.format("P%.2f", res.getTotalPrice()),
                    String.format("P%.2f", res.getAmountPaid()),
                    String.format("P%.2f", res.getRemainingBalance()),
                    res.getStatus().name().replace("_", " ")
            };
            model.addRow(rowData);
        }
    }

    private void populateFilteredTable(DefaultTableModel model, List<Reservation> reservations, Reservation.Status statusFilter) {
        model.setRowCount(0);
        List<Reservation> filteredReservations = reservations.stream()
                .filter(res -> res.getStatus() == statusFilter)
                .collect(Collectors.toList());

        for (Reservation res : filteredReservations) {
            Client client = dataManager.getClientByID(res.getClientID());
            String clientName = (client != null) ? client.getFullName() : "N/A";
            Object[] rowData = {
                    res.getReservationID(),
                    res.getClientID(),
                    clientName,
                    res.getRoomType(),
                    res.getNumberOfRooms(),
                    res.getNumberOfGuests(),
                    res.getCheckInDate().format(DateTimeFormatter.ofPattern("MMM dd,YYYY")),
                    res.getCheckOutDate().format(DateTimeFormatter.ofPattern("MMM dd,YYYY")),
                    res.getIncludesLunch() ? "Yes" : "No",
                    res.getIncludesDinner() ? "Yes" : "No",
                    res.getStatus().name().replace("_", " ")
            };
            model.addRow(rowData);
        }
    }

    private void filterAndSortReservations() {
        populateReservationsTable(allReservationsTable, allReservationsTableModel);
    }

    private void performCheckIn(String reservationID) {
        if (reservationID.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Reservation ID to check-in.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Reservation reservation = dataManager.getReservationByID(reservationID);

        if (reservation == null) {
            JOptionPane.showMessageDialog(this, "Reservation not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (reservation.getStatus() == Reservation.Status.CHECKED_IN) {
            JOptionPane.showMessageDialog(this, "Guest is already checked-in.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (reservation.getStatus() == Reservation.Status.CANCELLED) {
            JOptionPane.showMessageDialog(this, "This reservation has been cancelled.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (reservation.getStatus() == Reservation.Status.CHECKED_OUT) {
            JOptionPane.showMessageDialog(this, "This reservation has already been checked out.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (reservation.getStatus() == Reservation.Status.CANCELLATION_REQUESTED) {
            JOptionPane.showMessageDialog(this, "This reservation has a pending cancellation request. It cannot be checked-in.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (reservation.getRemainingBalance() > 0.01) {
            int confirmPayment = JOptionPane.showConfirmDialog(this,
                    String.format("This reservation has a remaining balance of P%.2f. Do you want to proceed with check-in and mark as paid?",
                            reservation.getRemainingBalance()),
                    "Outstanding Balance", JOptionPane.YES_NO_OPTION);

            if (confirmPayment == JOptionPane.YES_OPTION) {
                reservation.setAmountPaid(reservation.getTotalPrice());
            } else {
                return;
            }
        }

        reservation.setStatus(Reservation.Status.CHECKED_IN);
        dataManager.updateReservation(reservation);
        dataManager.saveAllData();

        JOptionPane.showMessageDialog(this, "Reservation ID: " + reservationID + " - Guest Checked-In successfully!", "Check-In Success", JOptionPane.INFORMATION_MESSAGE);
        checkInIDInputField.setText("");
        populateAllTables();
    }

    private void performCheckOut(String reservationID) {
        if (reservationID.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Reservation ID to check-out.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Reservation reservation = dataManager.getReservationByID(reservationID);

        if (reservation == null) {
            JOptionPane.showMessageDialog(this, "Reservation not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (reservation.getStatus() == Reservation.Status.CHECKED_OUT) {
            JOptionPane.showMessageDialog(this, "Guest is already checked-out.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (reservation.getStatus() != Reservation.Status.CHECKED_IN) {
            JOptionPane.showMessageDialog(this, "Only checked-in guests can be checked-out.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;

        }
        if (reservation.getRemainingBalance() > 0.01) {
            int confirmPayment = JOptionPane.showConfirmDialog(this,
                    String.format("This reservation has a remaining balance of P%.2f. Do you want to proceed with check-out and mark as paid?",
                            reservation.getRemainingBalance()),
                    "Outstanding Balance", JOptionPane.YES_NO_OPTION);

            if (confirmPayment == JOptionPane.YES_OPTION) {
                reservation.setAmountPaid(reservation.getTotalPrice());
            } else {
                return;
            }
        }

        reservation.setStatus(Reservation.Status.CHECKED_OUT);
        dataManager.updateReservation(reservation);
        dataManager.saveAllData();

        JOptionPane.showMessageDialog(this, "Reservation ID: " + reservationID + " - Guest Checked-Out successfully!", "Check-Out Success", JOptionPane.INFORMATION_MESSAGE);
        checkOutIDInputField.setText("");
        populateAllTables();
    }

    private void viewSelectedClientInfo() {
        int selectedRow = allReservationsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation to view client info.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String clientID = (String) allReservationsTableModel.getValueAt(selectedRow, 1);
        Client client = dataManager.getClientByID(clientID);

        if (client == null) {
            JOptionPane.showMessageDialog(this, "Client information not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String info = String.format(
                "Client ID: %s\nFull Name: %s %s\nAddress: %s\nContact: %s\nEmail: %s",
                client.getClientID(), client.getFirstName(), client.getLastName(),
                client.getAddress(), client.getContactNumber(), client.getEmail()
        );
        JOptionPane.showMessageDialog(this, info, "Client Information", JOptionPane.INFORMATION_MESSAGE);
    }
}

class ManagerPanel extends JPanel {
    private static final Color HEADER_ORANGE = new Color(255, 140, 0);
    private static final Color PRIMARY_ORANGE = new Color(255, 165, 0);
    private static final Color ACCENT_YELLOW = new Color(255, 215, 0);
    private static final Color BUTTON_HOVER_COLOR = new Color(255, 190, 50);

    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 28);
    private static final Font MENU_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 16);
    private static final Font TABLE_HEADER_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font TABLE_FONT = new Font("Arial", Font.PLAIN, 12);
    private static final Color LIGHT_GRAY = new Color(220, 220, 220);

    private DataManager dataManager;
    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    private String activeMenu = "Client Data";

    private JTable guestDataTable, allReservationsTable, checkedInTable, cancelledTable, pendingCancellationTable, checkedOutTable;
    private DefaultTableModel guestDataModel, allReservationsTableModel, checkedInDataModel, cancelledDataModel, pendingCancellationDataModel, checkedOutDataModel;

    private JTextField cancelApprovalIDField;

    public ManagerPanel(DataManager dataManager) {
        this.dataManager = dataManager;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        JPanel sideMenuPanel = createSideMenuPanel();
        add(sideMenuPanel, BorderLayout.WEST);

        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(Color.WHITE);

        mainContentPanel.add(createClientDataTablePanel(), "ClientData");
        mainContentPanel.add(createAllReservationsTablePanel(), "AllReservations");
        mainContentPanel.add(createCheckedInTablePanel(), "CheckedInClients");
        mainContentPanel.add(createCheckedOutTablePanel(), "CheckedOutClients");
        mainContentPanel.add(createCancelledTablePanel(), "CancelledReservations");
        mainContentPanel.add(createCancellationApprovalPanel(), "PendingCancellations");

        add(mainContentPanel, BorderLayout.CENTER);

        showContentPanel("Client Data");
        populateAllTables();
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_ORANGE);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Manager Console", SwingConstants.CENTER);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        RoundedButton logoutButton = new RoundedButton("Logout", new Color(255, 100, 100), new Color(200, 80, 80), 10);
        logoutButton.setFont(new Font("Arial", Font.BOLD, 16));
        logoutButton.setPreferredSize(new Dimension(100, 40));
        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                SwingUtilities.getWindowAncestor(this).dispose();
                new Hotel().setVisible(true);
            }
        });
        JPanel logoutWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        logoutWrapper.setOpaque(false);
        logoutWrapper.add(logoutButton);
        headerPanel.add(logoutWrapper, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createSideMenuPanel() {
        JPanel sideMenuPanel = new JPanel();
        sideMenuPanel.setLayout(new BoxLayout(sideMenuPanel, BoxLayout.Y_AXIS));
        sideMenuPanel.setBackground(Color.WHITE);
        sideMenuPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, LIGHT_GRAY),
                new EmptyBorder(30, 20, 30, 20)));
        sideMenuPanel.setMinimumSize(new Dimension(200, 500));
        sideMenuPanel.setPreferredSize(new Dimension(250, 1000));

        addMenuItem(sideMenuPanel, "Client Data");
        addMenuItem(sideMenuPanel, "All Reservations");
        addMenuItem(sideMenuPanel, "Checked In Clients");
        addMenuItem(sideMenuPanel, "Checked Out Clients");
        addMenuItem(sideMenuPanel, "Cancelled Reservations");
        addMenuItem(sideMenuPanel, "Pending Cancellations");

        sideMenuPanel.add(Box.createVerticalGlue());

        return sideMenuPanel;
    }

    private void addMenuItem(JPanel parent, String text) {
        JLabel label = new JLabel(text);
        label.setFont(MENU_FONT);
        label.setBorder(new EmptyBorder(10, 10, 10, 10));
        label.setOpaque(false);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.getAccessibleContext().setAccessibleName(text);

        updateMenuLabelStyle(label, text.equals(activeMenu));

        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!text.equals(activeMenu)) {
                    label.setFont(label.getFont().deriveFont(Font.BOLD));
                    label.setForeground(Color.BLACK);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!text.equals(activeMenu)) {
                    updateMenuLabelStyle(label, false);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                setActiveMenu(text);
                showContentPanel(text);
            }
        });

        parent.add(label);
        parent.add(Box.createVerticalStrut(5));
    }

    private void updateMenuLabelStyle(JLabel label, boolean isActive) {
        if (isActive) {
            label.setFont(label.getFont().deriveFont(Font.BOLD));
            label.setForeground(Color.BLACK);
        } else {
            label.setForeground(Color.DARK_GRAY);
            label.setFont(MENU_FONT);
        }
    }

    public void setActiveMenu(String menuName) {
        this.activeMenu = menuName;

        Component westComp = null;
        if (getLayout() instanceof BorderLayout) {
            westComp = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.WEST);
        }

        if (westComp instanceof JPanel) {
            JPanel sideMenu = (JPanel) westComp;
            for (Component comp : sideMenu.getComponents()) {
                if (comp instanceof JLabel) {
                    JLabel menuItem = (JLabel) comp;
                    updateMenuLabelStyle(menuItem, menuItem.getAccessibleContext().getAccessibleName().equals(menuName));
                }
            }
        }
    }

    private void showContentPanel(String panelName) {
        String actualPanelName;
        switch (panelName) {
            case "Client Data": actualPanelName = "ClientData"; break;
            case "All Reservations": actualPanelName = "AllReservations"; break;
            case "Checked In Clients": actualPanelName = "CheckedInClients"; break;
            case "Checked Out Clients": actualPanelName = "CheckedOutClients"; break;
            case "Cancelled Reservations": actualPanelName = "CancelledReservations"; break;
            case "Pending Cancellations": actualPanelName = "PendingCancellations"; break;
            default: actualPanelName = panelName.replace(" ", "");
        }
        cardLayout.show(mainContentPanel, actualPanelName);
        populateAllTables();
    }

    private JPanel createClientDataTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Client Data", SwingConstants.CENTER);
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_ORANGE.darker());
        panel.add(title, BorderLayout.NORTH);

        String[] guestDataColumnNames = {"Client ID", "Full Name", "Address", "Contact Info", "Email"};
        guestDataModel = new DefaultTableModel(guestDataColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        guestDataTable = new JTable(guestDataModel);
        JScrollPane guestDataScrollPane = new JScrollPane(guestDataTable);
        styleTable(guestDataTable, guestDataScrollPane, PRIMARY_ORANGE, Color.WHITE);
        panel.add(guestDataScrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAllReservationsTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("All Reservations", SwingConstants.CENTER);
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_ORANGE.darker());
        panel.add(title, BorderLayout.NORTH);

        String[] reservationColumnNames = {"Reservation ID", "Client ID", "Client Name", "Room Type", "Rooms", "Guests", "Check-in", "Check-out", "Lunch", "Dinner", "Total Price", "Amount Paid", "Balance", "Status"};
        allReservationsTableModel = new DefaultTableModel(reservationColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        allReservationsTable = new JTable(allReservationsTableModel);
        JScrollPane reservationScrollPane = new JScrollPane(allReservationsTable);
        styleTable(allReservationsTable, reservationScrollPane, PRIMARY_ORANGE, Color.WHITE);
        panel.add(reservationScrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCheckedInTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Checked-In Clients", SwingConstants.CENTER);
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_ORANGE.darker());
        panel.add(title, BorderLayout.NORTH);

        String[] checkedInColumnNames = {"Reservation ID", "Client ID", "Client Name", "Room Type", "Rooms", "Guests", "Check-in", "Check-out", "Lunch", "Dinner", "Status"};
        checkedInDataModel = new DefaultTableModel(checkedInColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        checkedInTable = new JTable(checkedInDataModel);
        JScrollPane checkedInScrollPane = new JScrollPane(checkedInTable);
        styleTable(checkedInTable, checkedInScrollPane, PRIMARY_ORANGE, Color.WHITE);
        panel.add(checkedInScrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCheckedOutTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Checked-Out History", SwingConstants.CENTER);
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_ORANGE.darker());
        panel.add(title, BorderLayout.NORTH);

        String[] checkedOutColumnNames = {"Reservation ID", "Client ID", "Client Name", "Room Type", "Rooms", "Guests", "Check-in", "Check-out", "Lunch", "Dinner", "Status"};
        checkedOutDataModel = new DefaultTableModel(checkedOutColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int intColumn) { return false; }
        };
        checkedOutTable = new JTable(checkedOutDataModel);
        JScrollPane checkedOutScrollPane = new JScrollPane(checkedOutTable);
        styleTable(checkedOutTable, checkedOutScrollPane, PRIMARY_ORANGE, Color.WHITE);
        panel.add(checkedOutScrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCancelledTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Cancelled Reservations", SwingConstants.CENTER);
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_ORANGE.darker());
        panel.add(title, BorderLayout.NORTH);

        String[] cancelledColumnNames = {"Reservation ID", "Client ID", "Client Name", "Room Type", "Rooms", "Guests", "Check-in", "Check-out", "Lunch", "Dinner", "Status"};
        cancelledDataModel = new DefaultTableModel(cancelledColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        cancelledTable = new JTable(cancelledDataModel);
        JScrollPane cancelledScrollPane = new JScrollPane(cancelledTable);
        styleTable(cancelledTable, cancelledScrollPane, PRIMARY_ORANGE, Color.WHITE);
        panel.add(cancelledScrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCancellationApprovalPanel() {
        JPanel approvalPanel = new JPanel(new BorderLayout(10, 10));
        approvalPanel.setBackground(Color.WHITE);
        approvalPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel panelTitle = new JLabel("Cancellation Approval", SwingConstants.CENTER);
        panelTitle.setFont(TITLE_FONT);
        panelTitle.setForeground(PRIMARY_ORANGE.darker());
        approvalPanel.add(panelTitle, BorderLayout.NORTH);

        String[] pendingCancellationColumnNames = {"Reservation ID", "Client ID", "Client Name", "Room Type", "Rooms", "Guests", "Check-in", "Check-out", "Lunch", "Dinner", "Status"};
        pendingCancellationDataModel = new DefaultTableModel(pendingCancellationColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        pendingCancellationTable = new JTable(pendingCancellationDataModel);
        JScrollPane pendingCancellationScrollPane = new JScrollPane(pendingCancellationTable);
        styleTable(pendingCancellationTable, pendingCancellationScrollPane, PRIMARY_ORANGE, Color.WHITE);
        approvalPanel.add(pendingCancellationScrollPane, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(PRIMARY_ORANGE.darker()), "Actions", TitledBorder.CENTER, TitledBorder.TOP, LABEL_FONT, PRIMARY_ORANGE.darker()));
        controlPanel.add(new JLabel("Reservation ID:"));
        cancelApprovalIDField = new JTextField(15);
        cancelApprovalIDField.setFont(LABEL_FONT);
        controlPanel.add(cancelApprovalIDField);

        RoundedButton approveButton = new RoundedButton("Approve Cancellation", new Color(215, 75, 46), new Color(255, 97, 64), 10);
        approveButton.setPreferredSize(new Dimension(200, 45));
        approveButton.setFont(BUTTON_FONT);
        approveButton.addActionListener(e -> processCancellationApproval());
        controlPanel.add(approveButton);

        RoundedButton rejectButton = new RoundedButton("Reject Cancellation", new Color(215, 75, 46), new Color(255, 97, 64), 10);
        rejectButton.setPreferredSize(new Dimension(200, 45));
        rejectButton.setFont(BUTTON_FONT);
        rejectButton.addActionListener(e -> processCancellationRejection());
        controlPanel.add(rejectButton);

        approvalPanel.add(controlPanel, BorderLayout.SOUTH);

        return approvalPanel;
    }

    private void styleTable(JTable table, JScrollPane scrollPane, Color headerColor, Color bgColor) {
        table.setFillsViewportHeight(true);
        table.setFont(TABLE_FONT);
        table.getTableHeader().setFont(TABLE_HEADER_FONT);
        table.getTableHeader().setBackground(headerColor.brighter());
        table.getTableHeader().setForeground(Color.WHITE);
        table.setRowHeight(25);
        table.setGridColor(headerColor.darker().darker());
        table.setBackground(bgColor);
        scrollPane.getViewport().setBackground(bgColor);
    }

    private void populateAllTables() {
        populateClientDataTable(guestDataModel, dataManager.getClients());
        populateReservationTable(allReservationsTableModel, dataManager.getReservations());
        populateReservationTable(checkedInDataModel, dataManager.getReservations().stream().filter(r -> r.getStatus() == Reservation.Status.CHECKED_IN).collect(Collectors.toList()));
        populateReservationTable(checkedOutDataModel, dataManager.getReservations().stream().filter(r -> r.getStatus() == Reservation.Status.CHECKED_OUT).collect(Collectors.toList()));
        populateReservationTable(cancelledDataModel, dataManager.getReservations().stream().filter(r -> r.getStatus() == Reservation.Status.CANCELLED).collect(Collectors.toList()));
        populateReservationTable(pendingCancellationDataModel, dataManager.getReservations().stream().filter(r -> r.getStatus() == Reservation.Status.CANCELLATION_REQUESTED).collect(Collectors.toList()));
    }

    private void populateClientDataTable(DefaultTableModel model, List<Client> clients) {
        model.setRowCount(0);
        if (clients.isEmpty()) {
            model.addRow(new Object[]{"No client records found.", "", "", "", ""});
        } else {
            for (Client client : clients) {
                model.addRow(new Object[]{
                        client.getClientID(),
                        client.getFullName(),
                        client.getAddress(),
                        client.getContactNumber(),
                        client.getEmail()
                });
            }
        }
    }

    private void populateReservationTable(DefaultTableModel model, List<Reservation> reservations) {
        model.setRowCount(0);
        if (reservations.isEmpty()) {
            model.addRow(new Object[]{"No records found.", "", "", "", "", "", "", "", "", "", "", "", "", ""});
        } else {
            for (Reservation res : reservations) {
                Client client = dataManager.getClientByID(res.getClientID());
                String clientName = (client != null) ? client.getFullName() : "N/A";

                Object[] rowData = {
                        res.getReservationID(),
                        res.getClientID(),
                        clientName,
                        res.getRoomType(),
                        res.getNumberOfRooms(),
                        res.getNumberOfGuests(),
                        res.getCheckInDate().format(DateTimeFormatter.ofPattern("MMM dd,YYYY")),
                        res.getCheckOutDate().format(DateTimeFormatter.ofPattern("MMM dd,YYYY")),
                        res.getIncludesLunch() ? "Yes" : "No",
                        res.getIncludesDinner() ? "Yes" : "No",
                        String.format("P%.2f", res.getTotalPrice()),
                        String.format("P%.2f", res.getAmountPaid()),
                        String.format("P%.2f", res.getRemainingBalance()),
                        res.getStatus().name().replace("_", " ")
                };
                model.addRow(rowData);
            }
        }
    }

    private void processCancellationApproval() {
        String reservationId = cancelApprovalIDField.getText().trim();
        if (reservationId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Reservation ID.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Reservation reservation = dataManager.getReservationByID(reservationId);
        if (reservation == null) {
            JOptionPane.showMessageDialog(this, "Reservation ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!reservation.getStatus().equals(Reservation.Status.CANCELLATION_REQUESTED)) {
            JOptionPane.showMessageDialog(this, "This reservation is not awaiting cancellation approval.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to APPROVE cancellation for Reservation ID: " + reservationId + "?\n" +
                        "The amount paid will be set to P0.00 (full refund).",
                "Confirm Approval", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            reservation.setStatus(Reservation.Status.CANCELLED);
            reservation.setAmountPaid(0.00); // Set amount paid to 0 for a full refund
            dataManager.updateReservation(reservation);
            dataManager.saveAllData();

            JOptionPane.showMessageDialog(this, "Cancellation for Reservation ID: " + reservationId + " has been APPROVED. Amount Paid set to P0.00.", "Approval Success", JOptionPane.INFORMATION_MESSAGE);
            cancelApprovalIDField.setText("");
            populateAllTables();
        }
    }

    private void processCancellationRejection() {
        String reservationId = cancelApprovalIDField.getText().trim();
        if (reservationId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Reservation ID.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Reservation reservation = dataManager.getReservationByID(reservationId);
        if (reservation == null) {
            JOptionPane.showMessageDialog(this, "Reservation ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!reservation.getStatus().equals(Reservation.Status.CANCELLATION_REQUESTED)) {
            JOptionPane.showMessageDialog(this, "This reservation is not awaiting cancellation approval.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to REJECT cancellation for Reservation ID: " + reservationId + "?\n" +
                        "The reservation status will revert to 'Booked'.",
                "Confirm Rejection", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            reservation.setStatus(Reservation.Status.BOOKED);
            dataManager.updateReservation(reservation);
            dataManager.saveAllData();

            JOptionPane.showMessageDialog(this, "Cancellation for Reservation ID: " + reservationId + " has been REJECTED. Status reverted to 'Booked'.", "Rejection Success", JOptionPane.INFORMATION_MESSAGE);
            cancelApprovalIDField.setText("");
            populateAllTables();
        }
    }
}

public class Hotel extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private DataManager dataManager;

    public Hotel() {
        setTitle("DLSL Hotel Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setUndecorated(true);
        getRootPane().setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));

        dataManager = new DataManager();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        JPanel welcomeScreen = new JPanel(new BorderLayout());
        welcomeScreen.setBackground(Color.WHITE);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(107, 196, 65));
        headerPanel.setPreferredSize(new Dimension(800, 100));
        headerPanel.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel hotelTitle = new JLabel("DLSL Hotel", SwingConstants.CENTER);
        hotelTitle.setFont(new Font("Arial", Font.BOLD, 40));
        hotelTitle.setForeground(Color.WHITE);
        headerPanel.add(hotelTitle, BorderLayout.CENTER);

        JLabel closeLabel = new JLabel("X");
        closeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        closeLabel.setForeground(Color.WHITE);
        closeLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeLabel.setBorder(new EmptyBorder(5, 5, 5, 5));
        closeLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int confirm = JOptionPane.showConfirmDialog(mainPanel, "Are you sure you want to exit?", "Exit Application", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
        JPanel closeWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        closeWrapper.setOpaque(false);
        closeWrapper.add(closeLabel);
        headerPanel.add(closeWrapper, BorderLayout.EAST);

        welcomeScreen.add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel welcomeText = new JLabel("Welcome to DLSL Hotel Reservation System!");
        welcomeText.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        centerPanel.add(welcomeText, gbc);

        gbc.gridwidth = 1;

        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(new Color(240, 240, 240));
        loginPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                new EmptyBorder(20, 20, 20, 20)
        ));
        loginPanel.setPreferredSize(new Dimension(350, 200));

        GridBagConstraints loginGbc = new GridBagConstraints();
        loginGbc.insets = new Insets(5, 5, 5, 5);
        loginGbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel loginHeader = new JLabel("Client Login", SwingConstants.CENTER);
        loginHeader.setFont(ClientRegistration.SECTION_FONT);
        loginGbc.gridx = 0; loginGbc.gridy = 0; loginGbc.gridwidth = 2;
        loginPanel.add(loginHeader, loginGbc);

        loginGbc.gridwidth = 1;
        loginGbc.gridx = 0; loginGbc.gridy = 1;
        loginPanel.add(new JLabel("Client ID:"), loginGbc);
        JTextField clientIDLoginField = new JTextField(15);
        clientIDLoginField.setFont(ClientRegistration.TEXTFIELD_FONT);
        loginGbc.gridx = 1; loginGbc.gridy = 1;
        loginPanel.add(clientIDLoginField, loginGbc);

        RoundedButton loginButton = new RoundedButton("Login", new Color(107, 196, 65), new Color(85, 157, 52), 10);
        loginButton.setFont(ClientRegistration.BUTTON_FONT);
        loginButton.setPreferredSize(new Dimension(150, 45));
        loginGbc.gridx = 0; loginGbc.gridy = 2; loginGbc.gridwidth = 2;
        loginPanel.add(loginButton, loginGbc);

        loginButton.addActionListener(e -> {
            String clientID = clientIDLoginField.getText().trim();
            Client client = dataManager.getClientByID(clientID);
            if (client != null) {
                JOptionPane.showMessageDialog(this, "Login Successful! Welcome, " + client.getFirstName() + ".", "Login Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                JFrame clientDashboardFrame = new JFrame("Client Dashboard");
                clientDashboardFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                clientDashboardFrame.setSize(1200, 800);
                clientDashboardFrame.setLocationRelativeTo(null);
                clientDashboardFrame.setUndecorated(true);
                clientDashboardFrame.getRootPane().setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
                clientDashboardFrame.add(new ClientDashboardPanel(clientDashboardFrame, dataManager, client));
                clientDashboardFrame.setVisible(true);

            } else {
                JOptionPane.showMessageDialog(this, "Invalid Client ID. Please register or try again.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 1;
        centerPanel.add(loginPanel, gbc);

        JPanel registerPanel = new JPanel(new GridBagLayout());
        registerPanel.setBackground(new Color(240, 240, 240));
        registerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                new EmptyBorder(20, 20, 20, 20)
        ));
        registerPanel.setPreferredSize(new Dimension(350, 200));

        GridBagConstraints registerGbc = new GridBagConstraints();
        registerGbc.insets = new Insets(5, 5, 5, 5);
        registerGbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel registerHeader = new JLabel("New Client Registration", SwingConstants.CENTER);
        registerHeader.setFont(ClientRegistration.SECTION_FONT);
        registerGbc.gridx = 0; registerGbc.gridy = 0; registerGbc.gridwidth = 2;
        registerPanel.add(registerHeader, registerGbc);

        registerGbc.gridwidth = 1;
        JLabel registerText = new JLabel("Click below to register as a new client.");
        registerGbc.gridx = 0; registerGbc.gridy = 1; registerGbc.gridwidth = 2;
        registerPanel.add(registerText, registerGbc);

        RoundedButton registerButton = new RoundedButton("Register", new Color(107, 196, 65), new Color(85, 157, 52), 10);
        registerButton.setFont(ClientRegistration.BUTTON_FONT);
        registerButton.setPreferredSize(new Dimension(150, 45));
        registerGbc.gridx = 0; registerGbc.gridy = 2; registerGbc.gridwidth = 2;
        registerPanel.add(registerButton, registerGbc);

        registerButton.addActionListener(e -> {
            ClientRegistration registrationFrame = new ClientRegistration(dataManager);
            registrationFrame.setVisible(true);
        });

        gbc.gridx = 1;
        gbc.gridy = 1;
        centerPanel.add(registerPanel, gbc);

        JPanel employeeLoginPanel = new JPanel(new GridBagLayout());
        employeeLoginPanel.setBackground(new Color(240, 240, 240));
        employeeLoginPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                new EmptyBorder(20, 20, 20, 20)
        ));
        employeeLoginPanel.setPreferredSize(new Dimension(350, 180));

        GridBagConstraints empLoginGbc = new GridBagConstraints();
        empLoginGbc.insets = new Insets(5, 5, 5, 5);
        empLoginGbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel empLoginHeader = new JLabel("Employee Login", SwingConstants.CENTER);
        empLoginHeader.setFont(ClientRegistration.SECTION_FONT);
        empLoginGbc.gridx = 0; empLoginGbc.gridy = 0; empLoginGbc.gridwidth = 2;
        employeeLoginPanel.add(empLoginHeader, empLoginGbc);

        empLoginGbc.gridwidth = 1;
        empLoginGbc.gridx = 0; empLoginGbc.gridy = 1;
        employeeLoginPanel.add(new JLabel("Username:"), empLoginGbc);
        JTextField usernameField = new JTextField(15);
        usernameField.setFont(ClientRegistration.TEXTFIELD_FONT);
        empLoginGbc.gridx = 1; empLoginGbc.gridy = 1;
        employeeLoginPanel.add(usernameField, empLoginGbc);

        empLoginGbc.gridx = 0; empLoginGbc.gridy = 2;
        employeeLoginPanel.add(new JLabel("Password:"), empLoginGbc);
        JPasswordField passwordField = new JPasswordField(15);
        passwordField.setFont(ClientRegistration.TEXTFIELD_FONT);
        empLoginGbc.gridx = 1; empLoginGbc.gridy = 2;
        employeeLoginPanel.add(passwordField, empLoginGbc);

        RoundedButton empLoginButton = new RoundedButton("Login as Employee", new Color(70, 130, 180), new Color(50, 100, 150), 10);
        empLoginButton.setFont(ClientRegistration.BUTTON_FONT);
        empLoginButton.setPreferredSize(new Dimension(200, 45));
        empLoginGbc.gridx = 0; empLoginGbc.gridy = 3; empLoginGbc.gridwidth = 2;
        employeeLoginPanel.add(empLoginButton, empLoginGbc);

        empLoginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            if (username.equals("receptionist") && password.equals("receptionist")) {
                JOptionPane.showMessageDialog(this, "Receptionist Login Successful!", "Login Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new ReceptionistConsole(dataManager).setVisible(true);
            } else if (username.equals("manager") && password.equals("manager")) {
                JOptionPane.showMessageDialog(this, "Manager Login Successful!", "Login Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                JFrame managerFrame = new JFrame("Manager Console");
                managerFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                managerFrame.setSize(1200, 800);
                managerFrame.setLocationRelativeTo(null);
                managerFrame.setUndecorated(true);
                managerFrame.getRootPane().setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
                managerFrame.add(new ManagerPanel(dataManager));
                managerFrame.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password for employee.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        centerPanel.add(employeeLoginPanel, gbc);

        welcomeScreen.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(welcomeScreen, "Welcome");

        add(mainPanel);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Hotel());
    }
}

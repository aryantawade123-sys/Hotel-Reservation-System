import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

// MAIN CLASS - Must be named HotelReservationSystem
public class HotelReservationSystem {

    // --- Data Storage ---
    static ArrayList<Room> rooms = new ArrayList<>();
    static ArrayList<Booking> bookings = new ArrayList<>();
    static int bookingIdCounter = 1001;
    static String currentUser = "Guest";

    // --- UI Colors (WhatsApp Dark Mode Style) ---
    static final Color BG_DARK = new Color(11, 20, 26);
    static final Color CARD_BG = new Color(32, 44, 51);
    static final Color ACCENT = new Color(0, 168, 132);
    static final Color TEXT_WHITE = new Color(241, 241, 242);
    static final Color TEXT_GRAY = new Color(134, 150, 160);

    // --- GUI Components ---
    static JFrame frame;
    static JPanel mainPanel;
    static CardLayout cardLayout;

    public static void main(String[] args) {
        initializeRooms();
        SwingUtilities.invokeLater(() -> setupUI());
    }

    static void initializeRooms() {
        rooms.add(new Room(101, "Standard", 1500));
        rooms.add(new Room(102, "Standard", 1500));
        rooms.add(new Room(201, "Deluxe", 2500));
        rooms.add(new Room(202, "Deluxe", 2500));
        rooms.add(new Room(301, "Suite", 4500));
    }

    static void setupUI() {
        frame = new JFrame("Aero Hotel Reservation");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(450, 700);
        frame.setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(BG_DARK);

        // Screens
        mainPanel.add(createWelcomeScreen(), "WELCOME");
        mainPanel.add(new JPanel(), "ROOMS"); // Dynamic placeholder
        mainPanel.add(new JPanel(), "BOOKING"); // Dynamic placeholder
        mainPanel.add(createMyBookingsScreen(), "MYBOOKINGS");

        frame.add(mainPanel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ================= SCREEN: WELCOME =================
    static JPanel createWelcomeScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_DARK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel title = new JLabel("Aero Hotel");
        title.setFont(new Font("Segoe UI", Font.BOLD, 38));
        title.setForeground(ACCENT);
        gbc.gridy = 0; panel.add(title, gbc);

        JTextField nameField = new JTextField("Enter Name", 15);
        styleField(nameField);
        gbc.gridy = 1; gbc.insets = new Insets(30,10,10,10);
        panel.add(nameField, gbc);

        JButton btn = createPrimaryButton("EXPLORE ROOMS");
        btn.addActionListener(e -> {
            currentUser = nameField.getText();
            showRoomList();
        });
        gbc.gridy = 2; panel.add(btn, gbc);

        return panel;
    }

    // ================= SCREEN: ROOM LIST =================
    static void showRoomList() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CARD_BG);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        JLabel userLbl = new JLabel("Hi, " + currentUser);
        userLbl.setForeground(TEXT_WHITE);
        JButton myBtn = new JButton("My Stays");
        myBtn.setForeground(ACCENT);
        myBtn.setBorderPainted(false);
        myBtn.setContentAreaFilled(false);
        myBtn.addActionListener(e -> showMyBookings());

        header.add(userLbl, BorderLayout.WEST);
        header.add(myBtn, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        // List
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(BG_DARK);
        list.setBorder(new EmptyBorder(10, 10, 10, 10));

        for (Room r : rooms) {
            list.add(createRoomCard(r));
            list.add(Box.createVerticalStrut(10));
        }

        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        mainPanel.add(panel, "ROOMS");
        cardLayout.show(mainPanel, "ROOMS");
    }

    static JPanel createRoomCard(Room r) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(new EmptyBorder(15, 15, 15, 15));
        card.setMaximumSize(new Dimension(420, 90));

        JLabel info = new JLabel("<html><b>Room " + r.number + "</b><br><font color='#8696A0'>" + r.type + "</font></html>");
        info.setForeground(TEXT_WHITE);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JButton bBtn = new JButton(r.isAvailable ? "BOOK" : "FULL");
        bBtn.setBackground(r.isAvailable ? ACCENT : Color.GRAY);
        bBtn.setForeground(Color.WHITE);
        bBtn.setFocusPainted(false);
        bBtn.setPreferredSize(new Dimension(80, 35));

        if (r.isAvailable) {
            bBtn.addActionListener(e -> showBookingForm(r));
        }

        card.add(info, BorderLayout.CENTER);
        card.add(bBtn, BorderLayout.EAST);
        return card;
    }

    // ================= SCREEN: BOOKING =================
    static void showBookingForm(Room r) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_DARK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel head = new JLabel("Confirm Booking");
        head.setForeground(TEXT_WHITE);
        head.setFont(new Font("Segoe UI", Font.BOLD, 22));
        gbc.gridy = 0; panel.add(head, gbc);

        JLabel details = new JLabel("Room " + r.number + " - Rs." + r.price);
        details.setForeground(TEXT_GRAY);
        gbc.gridy = 1; panel.add(details, gbc);

        JButton confirm = createPrimaryButton("PAY & CONFIRM");
        confirm.addActionListener(e -> {
            bookings.add(new Booking(bookingIdCounter++, currentUser, r));
            r.isAvailable = false;
            JOptionPane.showMessageDialog(frame, "Booking Confirmed!");
            showRoomList();
        });
        gbc.gridy = 2; panel.add(confirm, gbc);

        JButton back = new JButton("Cancel");
        back.setForeground(Color.RED);
        back.setContentAreaFilled(false);
        back.addActionListener(e -> showRoomList());
        gbc.gridy = 3; panel.add(back, gbc);

        mainPanel.add(panel, "BOOKING");
        cardLayout.show(mainPanel, "BOOKING");
    }

    // ================= SCREEN: MY BOOKINGS =================
    static JPanel createMyBookingsScreen() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_DARK);
        return p;
    }

    static void showMyBookings() {
        JPanel p = (JPanel) mainPanel.getComponent(3);
        p.removeAll();

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(BG_DARK);
        list.setBorder(new EmptyBorder(20,20,20,20));

        JLabel head = new JLabel("My History");
        head.setFont(new Font("Segoe UI", Font.BOLD, 22));
        head.setForeground(TEXT_WHITE);
        list.add(head);
        list.add(Box.createVerticalStrut(20));

        for (Booking b : bookings) {
            if (b.user.equals(currentUser)) {
                JLabel item = new JLabel("Order #" + b.id + " | Room " + b.room.number);
                item.setForeground(ACCENT);
                list.add(item);
                list.add(Box.createVerticalStrut(10));
            }
        }

        JButton back = createPrimaryButton("BACK TO HOME");
        back.addActionListener(e -> showRoomList());

        p.add(list, BorderLayout.CENTER);
        p.add(back, BorderLayout.SOUTH);
        p.revalidate();
        cardLayout.show(mainPanel, "MYBOOKINGS");
    }

    // --- Helpers ---
    static void styleField(JTextField f) {
        f.setBackground(CARD_BG);
        f.setForeground(TEXT_WHITE);
        f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    static JButton createPrimaryButton(String text) {
        JButton b = new JButton(text);
        b.setPreferredSize(new Dimension(250, 45));
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        return b;
    }
}

// Support Classes
class Room {
    int number, price; String type; boolean isAvailable = true;
    Room(int n, String t, int p) { number = n; type = t; price = p; }
}

class Booking {
    int id; String user; Room room;
    Booking(int i, String u, Room r) { id = i; user = u; room = r; }
}

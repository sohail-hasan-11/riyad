package com.hall.view;

import com.formdev.flatlaf.FlatDarkLaf;
import com.hall.dao.AllotmentDAO;
import com.hall.dao.RoomDAO;
import com.hall.model.Allotment;
import com.hall.model.Room;
import com.hall.util.CSVExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.sql.Date;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Premium Tabbed UI Frame for the Hall Management System.
 */
public class MainFrame extends JFrame {

    private final RoomDAO roomDAO;
    private final AllotmentDAO allotmentDAO;

    // Room Panels UI
    private JTable roomTable;
    private DefaultTableModel roomTableModel;
    private JTextField roomNumField;
    private JTextField blockField;
    private JTextField capacityField;
    private JComboBox<String> roomStatusCombo;
    private JButton addRoomBtn, updateRoomBtn, deleteRoomBtn, clearRoomBtn;
    private JTextField searchRoomField;

    // Allotments Panels UI
    private JTable allotmentTable;
    private DefaultTableModel allotmentTableModel;
    private JTextField allotmentIdField; // Hidden DB primary ID
    private JTextField studentIdField;
    private JTextField studentNameField;
    private JComboBox<String> selectRoomCombo;
    private JTextField allotmentDateField;
    private JComboBox<String> feesCombo;
    private JButton addAllotBtn, updateAllotBtn, deleteAllotBtn, clearAllotBtn;
    private JTextField searchAllotField;

    // Dashboard UI Panels
    private JLabel totalRoomsLabel;
    private JLabel occupiedRoomsLabel;
    private JLabel vacantRoomsLabel;
    private JLabel pendingFeesLabel;
    private OccupancyDonutPanel occupancyChart;

    // Status bar
    private JLabel statusLabel;
    private JLabel countLabel;

    public MainFrame() {
        roomDAO = new RoomDAO();
        allotmentDAO = new AllotmentDAO();

        setTitle("Residentia - Hall & Allotment Console");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1250, 780);
        setMinimumSize(new Dimension(1100, 650));
        setLocationRelativeTo(null);

        initUI();
        checkDbAndLoadData();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(mainPanel);

        // 1. Title Header
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);

        // 2. JTabbedPane Center Workspace
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.addTab("📊 Dashboard Overview", createDashboardPanel());
        tabbedPane.addTab("🚪 Rooms Directory", createRoomsPanel());
        tabbedPane.addTab("🔑 Student Allotments", createAllotmentsPanel());
        tabbedPane.addTab("⚙️ Exporters & Utilities", createToolsPanel());
        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // 3. Status Bar
        mainPanel.add(createStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel titlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(44, 62, 80), getWidth(), 0, new Color(52, 152, 219)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("🏢 Residentia Hall Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);

        JLabel subLabel = new JLabel("Dormitory Occupancy & Tenant Allotment Controller");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(new Color(210, 230, 255));
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(subLabel);

        return titlePanel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);

        // Stats Cards Grid
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 15, 0));
        statsGrid.setOpaque(false);

        totalRoomsLabel = new JLabel("0");
        occupiedRoomsLabel = new JLabel("0");
        vacantRoomsLabel = new JLabel("0");
        pendingFeesLabel = new JLabel("0");

        statsGrid.add(createStatCard("TOTAL HOSTEL ROOMS", totalRoomsLabel, "🚪", new Color(52, 152, 219)));
        statsGrid.add(createStatCard("OCCUPIED ROOMS", occupiedRoomsLabel, "🔑", new Color(231, 76, 60)));
        statsGrid.add(createStatCard("VACANT ROOMS LEFT", vacantRoomsLabel, "🟢", new Color(46, 204, 113)));
        statsGrid.add(createStatCard("PENDING FEES TENANTS", pendingFeesLabel, "⏳", new Color(241, 196, 15)));

        panel.add(statsGrid, BorderLayout.NORTH);

        // Visual Occupancy Donut Chart Container
        JPanel chartWrap = new JPanel(new BorderLayout(10, 10));
        chartWrap.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(60, 63, 65), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel title = new JLabel("Dormitory Room Occupancy Share Rate");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(new Color(200, 215, 230));
        chartWrap.add(title, BorderLayout.NORTH);

        occupancyChart = new OccupancyDonutPanel();
        chartWrap.add(occupancyChart, BorderLayout.CENTER);

        panel.add(chartWrap, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatCard(String headText, JLabel valLbl, String emoji, Color accentColor) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(40, 44, 52));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, 10, getHeight(), 12, 12);
            }
        };
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(15, 25, 15, 15));
        card.setOpaque(false);

        JLabel head = new JLabel(headText);
        head.setFont(new Font("Segoe UI", Font.BOLD, 11));
        head.setForeground(new Color(150, 160, 180));
        card.add(head, BorderLayout.NORTH);

        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valLbl.setForeground(Color.WHITE);
        card.add(valLbl, BorderLayout.CENTER);

        JLabel icon = new JLabel(emoji);
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 32));
        card.add(icon, BorderLayout.EAST);

        return card;
    }

    private JPanel createRoomsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        // Search Bar
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        topPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("🔍 Search Rooms:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        topPanel.add(searchLabel);

        searchRoomField = new JTextField(20);
        searchRoomField.putClientProperty("JTextField.placeholderText", "Search Room Number, Block...");
        searchRoomField.putClientProperty("JTextField.showClearButton", true);
        searchRoomField.putClientProperty("JComponent.roundRect", true);
        searchRoomField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { searchRooms(); }
            @Override public void removeUpdate(DocumentEvent e) { searchRooms(); }
            @Override public void changedUpdate(DocumentEvent e) { searchRooms(); }
        });
        topPanel.add(searchRoomField);
        panel.add(topPanel, BorderLayout.NORTH);

        // Left Form
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.setPreferredSize(new Dimension(340, 0));
        formContainer.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(60, 63, 65), 1, true), new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(80, 80, 80)),
                " ROOM MANAGEMENT ", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13), new Color(150, 180, 220)
        );
        fieldsPanel.setBorder(titledBorder);

        int row = 0;

        addFormLabel("Room Number *:", fieldsPanel, gbc, row);
        roomNumField = new JTextField();
        roomNumField.putClientProperty("JTextField.placeholderText", "e.g. 101-A");
        applyFieldStyle(roomNumField);
        addFormField(roomNumField, fieldsPanel, gbc, row++);

        addFormLabel("Block / Wing *:", fieldsPanel, gbc, row);
        blockField = new JTextField();
        blockField.putClientProperty("JTextField.placeholderText", "e.g. Block A");
        applyFieldStyle(blockField);
        addFormField(blockField, fieldsPanel, gbc, row++);

        addFormLabel("Room Capacity *:", fieldsPanel, gbc, row);
        capacityField = new JTextField();
        applyFieldStyle(capacityField);
        addFormField(capacityField, fieldsPanel, gbc, row++);

        addFormLabel("Status:", fieldsPanel, gbc, row);
        roomStatusCombo = new JComboBox<>(new String[]{"Available", "Full"});
        roomStatusCombo.putClientProperty("JComponent.roundRect", true);
        addFormField(roomStatusCombo, fieldsPanel, gbc, row++);

        formContainer.add(fieldsPanel, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setBorder(new EmptyBorder(15, 0, 0, 0));

        addRoomBtn = new JButton("➕ Add Room");
        addRoomBtn.setBackground(new Color(41, 128, 185));
        addRoomBtn.setForeground(Color.WHITE);
        styleButton(addRoomBtn);
        addRoomBtn.addActionListener(e -> addRoom());

        updateRoomBtn = new JButton("✏️ Update");
        updateRoomBtn.setBackground(new Color(230, 126, 34));
        updateRoomBtn.setForeground(Color.WHITE);
        styleButton(updateRoomBtn);
        updateRoomBtn.setEnabled(false);
        updateRoomBtn.addActionListener(e -> updateRoom());

        deleteRoomBtn = new JButton("🗑️ Delete");
        deleteRoomBtn.setBackground(new Color(192, 57, 43));
        deleteRoomBtn.setForeground(Color.WHITE);
        styleButton(deleteRoomBtn);
        deleteRoomBtn.setEnabled(false);
        deleteRoomBtn.addActionListener(e -> deleteRoom());

        clearRoomBtn = new JButton("🧹 Clear");
        styleButton(clearRoomBtn);
        clearRoomBtn.addActionListener(e -> clearRoomFields());

        btnPanel.add(addRoomBtn);
        btnPanel.add(updateRoomBtn);
        btnPanel.add(deleteRoomBtn);
        btnPanel.add(clearRoomBtn);
        formContainer.add(btnPanel, BorderLayout.SOUTH);

        panel.add(formContainer, BorderLayout.WEST);

        // Right JTable
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBorder(new LineBorder(new Color(60, 63, 65), 1, true));

        String[] columns = {"Room Number", "Block / Wing", "Capacity", "Status"};
        roomTableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        roomTable = new JTable(roomTableModel);
        roomTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        roomTable.setRowHeight(28);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomTable.setFillsViewportHeight(true);

        roomTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = roomTable.getSelectedRow();
                if (r != -1) populateRoomFieldsFromSelection(r);
            }
        });

        JScrollPane scroll = new JScrollPane(roomTable);
        tableContainer.add(scroll, BorderLayout.CENTER);
        panel.add(tableContainer, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createAllotmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        // Search and Print Receipt
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);

        JLabel label = new JLabel("🔑 Room Allotments Directory");
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(Color.WHITE);
        topPanel.add(label, BorderLayout.WEST);

        JPanel actionWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionWrap.setOpaque(false);

        searchAllotField = new JTextField(15);
        searchAllotField.putClientProperty("JTextField.placeholderText", "Search student, room...");
        searchAllotField.putClientProperty("JTextField.showClearButton", true);
        searchAllotField.putClientProperty("JComponent.roundRect", true);
        searchAllotField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { searchAllotments(); }
            @Override public void removeUpdate(DocumentEvent e) { searchAllotments(); }
            @Override public void changedUpdate(DocumentEvent e) { searchAllotments(); }
        });
        actionWrap.add(searchAllotField);

        JButton printReceiptBtn = new JButton("🖨️ Print Rent Receipt");
        printReceiptBtn.putClientProperty("JComponent.roundRect", true);
        printReceiptBtn.setBackground(new Color(142, 68, 173));
        printReceiptBtn.setForeground(Color.WHITE);
        printReceiptBtn.addActionListener(e -> showRentReceiptDialog());
        actionWrap.add(printReceiptBtn);

        topPanel.add(actionWrap, BorderLayout.EAST);
        panel.add(topPanel, BorderLayout.NORTH);

        // Left Form
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.setPreferredSize(new Dimension(340, 0));
        formContainer.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(60, 63, 65), 1, true), new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(80, 80, 80)),
                " ALLOTMENT MANAGEMENT ", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13), new Color(150, 180, 220)
        );
        fieldsPanel.setBorder(titledBorder);

        int row = 0;
        allotmentIdField = new JTextField(); // Hidden

        addFormLabel("Student ID *:", fieldsPanel, gbc, row);
        studentIdField = new JTextField();
        studentIdField.putClientProperty("JTextField.placeholderText", "e.g. STU-2001");
        applyFieldStyle(studentIdField);
        addFormField(studentIdField, fieldsPanel, gbc, row++);

        addFormLabel("Student Name *:", fieldsPanel, gbc, row);
        studentNameField = new JTextField();
        applyFieldStyle(studentNameField);
        addFormField(studentNameField, fieldsPanel, gbc, row++);

        addFormLabel("Allot Room *:", fieldsPanel, gbc, row);
        selectRoomCombo = new JComboBox<>();
        selectRoomCombo.putClientProperty("JComponent.roundRect", true);
        addFormField(selectRoomCombo, fieldsPanel, gbc, row++);

        addFormLabel("Allot Date (YYYY-MM-DD):", fieldsPanel, gbc, row);
        allotmentDateField = new JTextField();
        applyFieldStyle(allotmentDateField);
        addFormField(allotmentDateField, fieldsPanel, gbc, row++);

        addFormLabel("Fees Payment:", fieldsPanel, gbc, row);
        feesCombo = new JComboBox<>(new String[]{"Pending", "Paid"});
        feesCombo.putClientProperty("JComponent.roundRect", true);
        addFormField(feesCombo, fieldsPanel, gbc, row++);

        formContainer.add(fieldsPanel, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setBorder(new EmptyBorder(15, 0, 0, 0));

        addAllotBtn = new JButton("➕ Allot Room");
        addAllotBtn.setBackground(new Color(41, 128, 185));
        addAllotBtn.setForeground(Color.WHITE);
        styleButton(addAllotBtn);
        addAllotBtn.addActionListener(e -> addAllotment());

        updateAllotBtn = new JButton("✏️ Update");
        updateAllotBtn.setBackground(new Color(230, 126, 34));
        updateAllotBtn.setForeground(Color.WHITE);
        styleButton(updateAllotBtn);
        updateAllotBtn.setEnabled(false);
        updateAllotBtn.addActionListener(e -> updateAllotment());

        deleteAllotBtn = new JButton("🗑️ Checkout / Del");
        deleteAllotBtn.setBackground(new Color(192, 57, 43));
        deleteAllotBtn.setForeground(Color.WHITE);
        styleButton(deleteAllotBtn);
        deleteAllotBtn.setEnabled(false);
        deleteAllotBtn.addActionListener(e -> deleteAllotment());

        clearAllotBtn = new JButton("🧹 Clear");
        styleButton(clearAllotBtn);
        clearAllotBtn.addActionListener(e -> clearAllotmentFields());

        btnPanel.add(addAllotBtn);
        btnPanel.add(updateAllotBtn);
        btnPanel.add(deleteAllotBtn);
        btnPanel.add(clearAllotBtn);
        formContainer.add(btnPanel, BorderLayout.SOUTH);

        panel.add(formContainer, BorderLayout.WEST);

        // Right JTable
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBorder(new LineBorder(new Color(60, 63, 65), 1, true));

        String[] columns = {"ID", "Student ID", "Student Name", "Room Number", "Allotment Date", "Fees Status"};
        allotmentTableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        allotmentTable = new JTable(allotmentTableModel);
        allotmentTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        allotmentTable.setRowHeight(28);
        allotmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        allotmentTable.setFillsViewportHeight(true);

        // Hide ID
        allotmentTable.getColumnModel().getColumn(0).setMinWidth(0);
        allotmentTable.getColumnModel().getColumn(0).setMaxWidth(0);
        allotmentTable.getColumnModel().getColumn(0).setWidth(0);

        allotmentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = allotmentTable.getSelectedRow();
                if (r != -1) populateAllotmentFieldsFromSelection(r);
            }
        });

        JScrollPane scroll = new JScrollPane(allotmentTable);
        tableContainer.add(scroll, BorderLayout.CENTER);
        panel.add(tableContainer, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createToolsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        panel.setOpaque(false);

        JPanel card1 = new JPanel(new BorderLayout(10, 10));
        card1.setPreferredSize(new Dimension(300, 160));
        card1.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(80, 80, 80), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel title1 = new JLabel("📤 Export Rooms to CSV");
        title1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        card1.add(title1, BorderLayout.NORTH);

        JLabel desc1 = new JLabel("<html>Export all room configurations, capacity bounds, and occupancy status as a CSV.</html>");
        desc1.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc1.setForeground(new Color(170, 180, 190));
        card1.add(desc1, BorderLayout.CENTER);

        JButton exportRoomsBtn = new JButton("Export Rooms Directory");
        exportRoomsBtn.putClientProperty("JComponent.roundRect", true);
        exportRoomsBtn.setBackground(new Color(46, 204, 113));
        exportRoomsBtn.setForeground(Color.WHITE);
        exportRoomsBtn.addActionListener(e -> exportRooms());
        card1.add(exportRoomsBtn, BorderLayout.SOUTH);

        JPanel card2 = new JPanel(new BorderLayout(10, 10));
        card2.setPreferredSize(new Dimension(300, 160));
        card2.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(80, 80, 80), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel title2 = new JLabel("📤 Export Allotments to CSV");
        title2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        card2.add(title2, BorderLayout.NORTH);

        JLabel desc2 = new JLabel("<html>Export the full list of student room allotments, dates, and fees payment details to CSV.</html>");
        desc2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc2.setForeground(new Color(170, 180, 190));
        card2.add(desc2, BorderLayout.CENTER);

        JButton exportAllotBtn = new JButton("Export Allotments Data");
        exportAllotBtn.putClientProperty("JComponent.roundRect", true);
        exportAllotBtn.setBackground(new Color(52, 152, 219));
        exportAllotBtn.setForeground(Color.WHITE);
        exportAllotBtn.addActionListener(e -> exportAllotments());
        card2.add(exportAllotBtn, BorderLayout.SOUTH);

        panel.add(card1);
        panel.add(card2);

        return panel;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout(10, 0));
        statusBar.setBorder(new EmptyBorder(5, 10, 5, 10));
        statusBar.setOpaque(false);

        statusLabel = new JLabel("Initializing...");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusBar.add(statusLabel, BorderLayout.WEST);

        countLabel = new JLabel("Rooms: 0 | Allotments: 0");
        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusBar.add(countLabel, BorderLayout.EAST);

        return statusBar;
    }

    private void addFormLabel(String text, JPanel panel, GridBagConstraints gbc, int row) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(200, 200, 200));
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        panel.add(label, gbc);
    }

    private void addFormField(JComponent comp, JPanel panel, GridBagConstraints gbc, int row) {
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 0.7;
        panel.add(comp, gbc);
    }

    private void applyFieldStyle(JTextField field) {
        field.putClientProperty("JComponent.roundRect", true);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setMargin(new Insets(4, 8, 4, 8));
    }

    private void styleButton(JButton btn) {
        btn.putClientProperty("JComponent.roundRect", true);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // -------------------------------------------------------------
    // DATABASE METHODS
    // -------------------------------------------------------------

    private void checkDbAndLoadData() {
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                try (java.sql.Connection conn = com.hall.util.DBConnection.getConnection()) {
                    return conn != null;
                } catch (Exception e) {
                    return false;
                }
            }
            @Override
            protected void done() {
                try {
                    boolean ok = get();
                    if (ok) {
                        statusLabel.setText("● Connected to MySQL Database (hall_db)");
                        statusLabel.setForeground(new Color(46, 204, 113));
                        loadRoomData();
                        loadAllotmentData();
                        autoGenerateStudentId();
                    } else {
                        statusLabel.setText("▲ Connection Failed. Running Offline");
                        statusLabel.setForeground(new Color(231, 76, 60));
                        JOptionPane.showMessageDialog(MainFrame.this,
                                "Could not connect to database 'hall_db'.\nPlease run 'sudo ./configure_mysql.sh' first.",
                                "Database offline", JOptionPane.WARNING_MESSAGE);
                    }
                } catch (Exception e) {
                    statusLabel.setText("▲ Error starting application");
                }
            }
        };
        worker.execute();
    }

    private void loadRoomData() {
        SwingWorker<List<Room>, Void> worker = new SwingWorker<>() {
            @Override protected List<Room> doInBackground() throws SQLException {
                return roomDAO.getAllRooms();
            }
            @Override protected void done() {
                try {
                    List<Room> rooms = get();
                    populateRoomTable(rooms);
                    refreshAvailableRoomsCombo(rooms);
                    updateStats();
                } catch (Exception e) {
                    showError("Failed to load rooms", e);
                }
            }
        };
        worker.execute();
    }

    private void loadAllotmentData() {
        SwingWorker<List<Allotment>, Void> worker = new SwingWorker<>() {
            @Override protected List<Allotment> doInBackground() throws SQLException {
                return allotmentDAO.getAllAllotments();
            }
            @Override protected void done() {
                try {
                    List<Allotment> allotments = get();
                    populateAllotmentTable(allotments);
                    updateStats();
                } catch (Exception e) {
                    showError("Failed to load allotments", e);
                }
            }
        };
        worker.execute();
    }

    private void populateRoomTable(List<Room> rooms) {
        roomTableModel.setRowCount(0);
        for (Room r : rooms) {
            roomTableModel.addRow(new Object[]{r.getRoomNumber(), r.getBlock(), r.getCapacity(), r.getStatus()});
        }
    }

    private void populateAllotmentTable(List<Allotment> allotments) {
        allotmentTableModel.setRowCount(0);
        for (Allotment a : allotments) {
            allotmentTableModel.addRow(new Object[]{
                    a.getId(), a.getStudentId(), a.getStudentName(), a.getRoomNumber(), a.getAllotmentDate(), a.getFeesStatus()
            });
        }
    }

    private void refreshAvailableRoomsCombo(List<Room> allRooms) {
        selectRoomCombo.removeAllItems();
        selectRoomCombo.addItem("-- Select Available Room --");
        for (Room r : allRooms) {
            if ("Available".equals(r.getStatus())) {
                selectRoomCombo.addItem(r.getRoomNumber());
            }
        }
    }

    private void updateStats() {
        int roomsCount = roomTable.getRowCount();
        int allotmentsCount = allotmentTable.getRowCount();
        countLabel.setText("Rooms: " + roomsCount + " | Allotments: " + allotmentsCount);

        totalRoomsLabel.setText(String.valueOf(roomsCount));
        occupiedRoomsLabel.setText(String.valueOf(allotmentsCount));
        
        int vacant = Math.max(0, roomsCount - allotmentsCount);
        vacantRoomsLabel.setText(String.valueOf(vacant));

        // Count pending fees
        int pending = 0;
        for (int i = 0; i < allotmentTable.getRowCount(); i++) {
            if ("Pending".equalsIgnoreCase(allotmentTableModel.getValueAt(i, 5).toString())) {
                pending++;
            }
        }
        pendingFeesLabel.setText(String.valueOf(pending));

        occupancyChart.setData(allotmentsCount, vacant);
    }

    private void autoGenerateStudentId() {
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override protected String doInBackground() throws Exception {
                return allotmentDAO.getNextStudentId();
            }
            @Override protected void done() {
                try {
                    studentIdField.setText(get());
                } catch (Exception e) {
                    studentIdField.setText("STU-2001");
                }
            }
        };
        worker.execute();
    }

    // -------------------------------------------------------------
    // ROOM ACTIONS
    // -------------------------------------------------------------

    private void populateRoomFieldsFromSelection(int r) {
        int mr = roomTable.convertRowIndexToModel(r);
        roomNumField.setText(roomTableModel.getValueAt(mr, 0).toString());
        blockField.setText(roomTableModel.getValueAt(mr, 1).toString());
        capacityField.setText(roomTableModel.getValueAt(mr, 2).toString());
        roomStatusCombo.setSelectedItem(roomTableModel.getValueAt(mr, 3).toString());

        roomNumField.setEditable(false);
        addRoomBtn.setEnabled(false);
        updateRoomBtn.setEnabled(true);
        deleteRoomBtn.setEnabled(true);
    }

    private void clearRoomFields() {
        roomNumField.setText("");
        blockField.setText("");
        capacityField.setText("");
        roomStatusCombo.setSelectedIndex(0);

        roomTable.clearSelection();
        roomNumField.setEditable(true);
        addRoomBtn.setEnabled(true);
        updateRoomBtn.setEnabled(false);
        deleteRoomBtn.setEnabled(false);
    }

    private void addRoom() {
        if (!validateRoomFields()) return;

        Room room = new Room(
                roomNumField.getText().trim(),
                blockField.getText().trim(),
                Integer.parseInt(capacityField.getText().trim()),
                roomStatusCombo.getSelectedItem().toString()
        );

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override protected Void doInBackground() throws SQLException {
                roomDAO.addRoom(room);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(MainFrame.this, "Room added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearRoomFields();
                    loadRoomData();
                } catch (Exception e) {
                    showError("Could not add room", e);
                }
            }
        };
        worker.execute();
    }

    private void updateRoom() {
        if (!validateRoomFields()) return;

        Room room = new Room(
                roomNumField.getText().trim(),
                blockField.getText().trim(),
                Integer.parseInt(capacityField.getText().trim()),
                roomStatusCombo.getSelectedItem().toString()
        );

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override protected Void doInBackground() throws SQLException {
                roomDAO.updateRoom(room);
                roomDAO.updateRoomStatus(room.getRoomNumber());
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(MainFrame.this, "Room details updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearRoomFields();
                    loadRoomData();
                    loadAllotmentData();
                } catch (Exception e) {
                    showError("Could not update room", e);
                }
            }
        };
        worker.execute();
    }

    private void deleteRoom() {
        String num = roomNumField.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Deleting room " + num + " will also remove all its allotments. Are you sure?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override protected Void doInBackground() throws SQLException {
                    roomDAO.deleteRoom(num);
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(MainFrame.this, "Room deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearRoomFields();
                        loadRoomData();
                        loadAllotmentData();
                    } catch (Exception e) {
                        showError("Could not delete room", e);
                    }
                }
            };
            worker.execute();
        }
    }

    private void searchRooms() {
        String query = searchRoomField.getText().trim();
        if (query.isEmpty()) {
            loadRoomData();
            return;
        }
        SwingWorker<List<Room>, Void> worker = new SwingWorker<>() {
            @Override protected List<Room> doInBackground() throws SQLException {
                return roomDAO.searchRooms(query);
            }
            @Override protected void done() {
                try {
                    populateRoomTable(get());
                } catch (Exception e) {
                    showError("Search failed", e);
                }
            }
        };
        worker.execute();
    }

    private boolean validateRoomFields() {
        if (roomNumField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Room Number is required.", "Validation Error", JOptionPane.ERROR_MESSAGE); return false;
        }
        if (blockField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Block Wing is required.", "Validation Error", JOptionPane.ERROR_MESSAGE); return false;
        }
        try {
            int cap = Integer.parseInt(capacityField.getText().trim());
            if (cap <= 0) {
                JOptionPane.showMessageDialog(this, "Capacity must be greater than 0.", "Validation Error", JOptionPane.ERROR_MESSAGE); return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Capacity must be a number.", "Validation Error", JOptionPane.ERROR_MESSAGE); return false;
        }
        return true;
    }

    // -------------------------------------------------------------
    // ALLOTMENT ACTIONS
    // -------------------------------------------------------------

    private void populateAllotmentFieldsFromSelection(int r) {
        int mr = allotmentTable.convertRowIndexToModel(r);
        allotmentIdField.setText(allotmentTableModel.getValueAt(mr, 0).toString());
        studentIdField.setText(allotmentTableModel.getValueAt(mr, 1).toString());
        studentNameField.setText(allotmentTableModel.getValueAt(mr, 2).toString());

        String roomNo = allotmentTableModel.getValueAt(mr, 3).toString();
        boolean found = false;
        for (int i = 0; i < selectRoomCombo.getItemCount(); i++) {
            if (roomNo.equals(selectRoomCombo.getItemAt(i))) {
                selectRoomCombo.setSelectedIndex(i);
                found = true;
                break;
            }
        }
        if (!found) {
            selectRoomCombo.addItem(roomNo);
            selectRoomCombo.setSelectedItem(roomNo);
        }

        allotmentDateField.setText(allotmentTableModel.getValueAt(mr, 4).toString());
        feesCombo.setSelectedItem(allotmentTableModel.getValueAt(mr, 5).toString());

        addAllotBtn.setEnabled(false);
        updateAllotBtn.setEnabled(true);
        deleteAllotBtn.setEnabled(true);
    }

    private void clearAllotmentFields() {
        allotmentIdField.setText("");
        autoGenerateStudentId();
        studentNameField.setText("");
        selectRoomCombo.setSelectedIndex(0);
        allotmentDateField.setText(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        feesCombo.setSelectedIndex(0);

        allotmentTable.clearSelection();
        addAllotBtn.setEnabled(true);
        updateAllotBtn.setEnabled(false);
        deleteAllotBtn.setEnabled(false);

        loadRoomData();
    }

    private void addAllotment() {
        if (!validateAllotmentFields()) return;

        Allotment allot = new Allotment(
                studentIdField.getText().trim(),
                studentNameField.getText().trim(),
                selectRoomCombo.getSelectedItem().toString(),
                Date.valueOf(allotmentDateField.getText().trim()),
                feesCombo.getSelectedItem().toString()
        );

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override protected Void doInBackground() throws SQLException {
                allotmentDAO.addAllotment(allot);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(MainFrame.this, "Student allotted to Room!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearAllotmentFields();
                    loadAllotmentData();
                    loadRoomData();
                } catch (Exception e) {
                    showError("Allotment failed", e);
                }
            }
        };
        worker.execute();
    }

    private void updateAllotment() {
        if (allotmentIdField.getText().isEmpty()) return;
        if (!validateAllotmentFields()) return;

        int selectedRow = allotmentTable.getSelectedRow();
        int modelRow = allotmentTable.convertRowIndexToModel(selectedRow);
        String oldRoomNumber = allotmentTableModel.getValueAt(modelRow, 3).toString();

        Allotment allot = new Allotment(
                Integer.parseInt(allotmentIdField.getText()),
                studentIdField.getText().trim(),
                studentNameField.getText().trim(),
                selectRoomCombo.getSelectedItem().toString(),
                Date.valueOf(allotmentDateField.getText().trim()),
                feesCombo.getSelectedItem().toString()
        );

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override protected Void doInBackground() throws SQLException {
                allotmentDAO.updateAllotment(allot, oldRoomNumber);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(MainFrame.this, "Allotment updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearAllotmentFields();
                    loadAllotmentData();
                    loadRoomData();
                } catch (Exception e) {
                    showError("Update failed", e);
                }
            }
        };
        worker.execute();
    }

    private void deleteAllotment() {
        if (allotmentIdField.getText().isEmpty()) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Check out student " + studentNameField.getText() + " and remove allotment?",
                "Confirm Checkout", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = Integer.parseInt(allotmentIdField.getText());
            int selectedRow = allotmentTable.getSelectedRow();
            int modelRow = allotmentTable.convertRowIndexToModel(selectedRow);
            String roomNo = allotmentTableModel.getValueAt(modelRow, 3).toString();

            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override protected Void doInBackground() throws SQLException {
                    allotmentDAO.deleteAllotment(id, roomNo);
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(MainFrame.this, "Checkout successful.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearAllotmentFields();
                        loadAllotmentData();
                        loadRoomData();
                    } catch (Exception e) {
                        showError("Checkout failed", e);
                    }
                }
            };
            worker.execute();
        }
    }

    private void searchAllotments() {
        String query = searchAllotField.getText().trim();
        if (query.isEmpty()) {
            loadAllotmentData();
            return;
        }
        SwingWorker<List<Allotment>, Void> worker = new SwingWorker<>() {
            @Override protected List<Allotment> doInBackground() throws SQLException {
                return allotmentDAO.searchAllotments(query);
            }
            @Override protected void done() {
                try {
                    populateAllotmentTable(get());
                } catch (Exception e) {
                    showError("Search failed", e);
                }
            }
        };
        worker.execute();
    }

    private boolean validateAllotmentFields() {
        if (studentIdField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student ID is required.", "Validation Error", JOptionPane.ERROR_MESSAGE); return false;
        }
        if (studentNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE); return false;
        }
        if (selectRoomCombo.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Please select a room.", "Validation Error", JOptionPane.ERROR_MESSAGE); return false;
        }
        String dateStr = allotmentDateField.getText().trim();
        try {
            Date.valueOf(dateStr);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Date must be YYYY-MM-DD.", "Validation Error", JOptionPane.ERROR_MESSAGE); return false;
        }
        return true;
    }

    // -------------------------------------------------------------
    // EXPORT TOOLS
    // -------------------------------------------------------------

    private void exportRooms() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("rooms_directory.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                CSVExporter.exportToCSV(roomTable, chooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, "Rooms exported to CSV!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                showError("Export failed", e);
            }
        }
    }

    private void exportAllotments() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("allotments_records.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                CSVExporter.exportToCSV(allotmentTable, chooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, "Allotments exported to CSV!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                showError("Export failed", e);
            }
        }
    }

    // -------------------------------------------------------------
    // RENT RECEIPT DIALOG
    // -------------------------------------------------------------

    private void showRentReceiptDialog() {
        int selectedRow = allotmentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an allotment record first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = allotmentTable.convertRowIndexToModel(selectedRow);
        String name = allotmentTableModel.getValueAt(modelRow, 2).toString();
        String stuId = allotmentTableModel.getValueAt(modelRow, 1).toString();
        String room = allotmentTableModel.getValueAt(modelRow, 3).toString();
        String date = allotmentTableModel.getValueAt(modelRow, 4).toString();
        String status = allotmentTableModel.getValueAt(modelRow, 5).toString();

        JDialog dialog = new JDialog(this, "Rent Invoice - " + stuId, true);
        dialog.setSize(440, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel docPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRect(10, 10, getWidth() - 20, getHeight() - 20);
                g2.setColor(new Color(52, 152, 219));
                g2.setStroke(new BasicStroke(3));
                g2.drawRect(15, 15, getWidth() - 30, getHeight() - 30);
            }
        };
        docPanel.setLayout(null);
        docPanel.setOpaque(false);

        JLabel h1 = new JLabel("RESIDENTIA HALLS INC.");
        h1.setFont(new Font("Georgia", Font.BOLD, 18));
        h1.setForeground(new Color(44, 62, 80));
        h1.setBounds(30, 30, 380, 25);
        h1.setHorizontalAlignment(SwingConstants.CENTER);
        docPanel.add(h1);

        JLabel h2 = new JLabel("OFFICIAL RENT STATEMENT / RECEIPT");
        h2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        h2.setForeground(new Color(127, 140, 141));
        h2.setBounds(30, 55, 380, 15);
        h2.setHorizontalAlignment(SwingConstants.CENTER);
        docPanel.add(h2);

        // Divider
        JPanel div = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(189, 195, 199));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        div.setBounds(35, 75, 360, 2);
        docPanel.add(div);

        int startY = 100;
        int rowH = 30;

        addPrintLine("Resident ID:", stuId, startY, docPanel);
        addPrintLine("Resident Name:", name, startY + rowH, docPanel);
        addPrintLine("Room Allocated:", room, startY + 2 * rowH, docPanel);
        addPrintLine("Date of Allotment:", date, startY + 3 * rowH, docPanel);
        addPrintLine("Monthly Rate:", "$150.00 USD", startY + 4 * rowH, docPanel);
        
        String printStatus = "PAID IN FULL";
        if (!"Paid".equalsIgnoreCase(status)) {
            printStatus = "FEES OUTSTANDING";
        }
        addPrintLine("Account Status:", printStatus, startY + 5 * rowH, docPanel);

        // Seal
        JPanel seal = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(46, 204, 113));
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(2, 2, 45, 45);
                g2.setFont(new Font("Georgia", Font.BOLD, 10));
                g2.drawString("PAID", 12, 27);
            }
        };
        seal.setBounds(50, 300, 50, 50);
        seal.setOpaque(false);
        if ("Paid".equalsIgnoreCase(status)) {
            docPanel.add(seal);
        }

        JLabel sign = new JLabel("Accounts Department Signature");
        sign.setFont(new Font("Georgia", Font.ITALIC | Font.BOLD, 10));
        sign.setForeground(new Color(44, 62, 80));
        sign.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(44, 62, 80)));
        sign.setBounds(200, 325, 190, 20);
        sign.setHorizontalAlignment(SwingConstants.CENTER);
        docPanel.add(sign);

        dialog.add(docPanel, BorderLayout.CENTER);

        JButton printBtn = new JButton("Print Invoice");
        printBtn.setBackground(new Color(52, 152, 219));
        printBtn.setForeground(Color.WHITE);
        printBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        printBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(dialog, "Sending document to local printer...", "Printing", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });
        dialog.add(printBtn, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void addPrintLine(String label, String value, int y, JPanel p) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(127, 140, 141));
        lbl.setBounds(40, y, 120, 20);
        p.add(lbl);

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 13));
        val.setForeground(new Color(44, 62, 80));
        val.setBounds(165, y, 240, 20);
        p.add(val);
    }

    private void showError(String msg, Exception e) {
        JOptionPane.showMessageDialog(this, msg + ":\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    // Custom Graphics Donut Chart Panel for Dashboard
    private static class OccupancyDonutPanel extends JPanel {
        private int occupied = 0;
        private int vacant = 0;

        public void setData(int occupied, int vacant) {
            this.occupied = occupied;
            this.vacant = vacant;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int size = Math.min(w, h) - 60;
            int x = (w - size) / 2;
            int y = (h - size) / 2;

            int total = occupied + vacant;
            if (total == 0) total = 1;

            double occupiedAngle = ((double) occupied / total) * 360.0;
            double vacantAngle = 360.0 - occupiedAngle;

            // Occupied Arc (Red)
            g2.setColor(new Color(231, 76, 60));
            g2.fillArc(x, y, size, size, 90, (int) -occupiedAngle);

            // Vacant Arc (Green)
            g2.setColor(new Color(46, 204, 113));
            g2.fillArc(x, y, size, size, (int) (90 - occupiedAngle), (int) -vacantAngle);

            // Cutout donut circle
            g2.setColor(new Color(43, 43, 43));
            int innerSize = size / 2;
            int ix = (w - innerSize) / 2;
            int iy = (h - innerSize) / 2;
            g2.fillOval(ix, iy, innerSize, innerSize);

            // Text inside center
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            String pct = String.format("%.0f%%", ((double) occupied / total) * 100.0);
            int tw = g2.getFontMetrics().stringWidth(pct);
            g2.drawString(pct, w / 2 - tw / 2, h / 2 - 2);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(new Color(170, 180, 190));
            String lbl = "Occupied";
            int lw = g2.getFontMetrics().stringWidth(lbl);
            g2.drawString(lbl, w / 2 - lw / 2, h / 2 + 12);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception e) {
            System.err.println("FlatLaf failed. Using default look.");
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}

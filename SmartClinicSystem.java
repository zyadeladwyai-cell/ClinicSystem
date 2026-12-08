import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

class Patient {
    int id;
    String name;
    int age;
    String diagnosis;
    int priority;

    public Patient(int id, String name, int age, String diagnosis, int priority) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.diagnosis = diagnosis;
        this.priority = priority;
    }

    public String getPriorityLabel() {
        return (priority == 1) ? "EMERGENCY" : "Normal";
    }

    public String toFileString() {
        return id + ";" + name + ";" + age + ";" + diagnosis + ";" + priority;
    }
}

class Node {
    Patient data;
    Node next;

    public Node(Patient data) {
        this.data = data;
        this.next = null;
    }
}

class BSTNode {
    Patient data;
    BSTNode left, right;

    public BSTNode(Patient data) {
        this.data = data;
        this.left = this.right = null;
    }
}

class PatientBST {
    BSTNode root;

    public void insert(Patient p) {
        root = insertRec(root, p);
    }

    private BSTNode insertRec(BSTNode root, Patient p) {
        if (root == null) return new BSTNode(p);
        if (p.id < root.data.id) root.left = insertRec(root.left, p);
        else if (p.id > root.data.id) root.right = insertRec(root.right, p);
        return root;
    }

    public Patient search(int id) {
        return searchRec(root, id);
    }

    private Patient searchRec(BSTNode root, int id) {
        if (root == null) return null;
        if (root.data.id == id) return root.data;
        return (id < root.data.id) ? searchRec(root.left, id) : searchRec(root.right, id);
    }

    public void delete(int id) {
        root = deleteRec(root, id);
    }

    private BSTNode deleteRec(BSTNode root, int id) {
        if (root == null) return null;
        if (id < root.data.id) root.left = deleteRec(root.left, id);
        else if (id > root.data.id) root.right = deleteRec(root.right, id);
        else {
            if (root.left == null) return root.right;
            if (root.right == null) return root.left;
            root.data = minValue(root.right);
            root.right = deleteRec(root.right, root.data.id);
        }
        return root;
    }

    private Patient minValue(BSTNode root) {
        Patient minv = root.data;
        while (root.left != null) {
            minv = root.left.data;
            root = root.left;
        }
        return minv;
    }

    public void fillTableInorder(DefaultTableModel model) {
        inorderRec(root, model);
    }

    private void inorderRec(BSTNode root, DefaultTableModel model) {
        if (root != null) {
            inorderRec(root.left, model);
            Patient p = root.data;
            model.addRow(new Object[]{p.id, p.name, p.age, p.getPriorityLabel(), p.diagnosis});
            inorderRec(root.right, model);
        }
    }
}

class PatientLinkedList {
    Node head;

    public void addPatient(Patient p) {
        Node newNode = new Node(p);
        if (head == null) {
            head = newNode;
            return;
        }
        Node temp = head;
        while (temp.next != null) temp = temp.next;
        temp.next = newNode;
    }

    public boolean deletePatient(int id) {
        if (head == null) return false;
        if (head.data.id == id) {
            head = head.next;
            return true;
        }
        Node temp = head;
        while (temp.next != null && temp.next.data.id != id) temp = temp.next;
        if (temp.next == null) return false;
        temp.next = temp.next.next;
        return true;
    }

    public int countAll() {
        int count = 0;
        Node temp = head;
        while (temp != null) {
            count++;
            temp = temp.next;
        }
        return count;
    }

    public void fillTable(DefaultTableModel model) {
        Node temp = head;
        while (temp != null) {
            Patient p = temp.data;
            model.addRow(new Object[]{p.id, p.name, p.age, p.getPriorityLabel(), p.diagnosis});
            temp = temp.next;
        }
    }

    public void saveToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            Node temp = head;
            while (temp != null) {
                writer.println(temp.data.toFileString());
                temp = temp.next;
            }
        } catch (IOException ignored) {}
    }
}

class PriorityWaitingQueue {
    Node head;

    public void enqueue(Patient p) {
        Node newNode = new Node(p);
        if (head == null || p.priority < head.data.priority) {
            newNode.next = head;
            head = newNode;
            return;
        }
        Node temp = head;
        while (temp.next != null && temp.next.data.priority <= p.priority) temp = temp.next;
        newNode.next = temp.next;
        temp.next = newNode;
    }

    public Patient dequeue() {
        if (head == null) return null;
        Patient p = head.data;
        head = head.next;
        return p;
    }

    public int countWaiting() {
        int c = 0;
        Node temp = head;
        while (temp != null) {
            c++;
            temp = temp.next;
        }
        return c;
    }

    public int countEmergency() {
        int c = 0;
        Node temp = head;
        while (temp != null) {
            if (temp.data.priority == 1) c++;
            temp = temp.next;
        }
        return c;
    }

    public void fillTable(DefaultTableModel model) {
        Node temp = head;
        int pos = 1;
        while (temp != null) {
            Patient p = temp.data;
            model.addRow(new Object[]{pos++, p.id, p.name, p.getPriorityLabel(), p.diagnosis});
            temp = temp.next;
        }
    }
}

class HistoryStack {
    Node top;

    public void push(Patient p) {
        Node newNode = new Node(p);
        newNode.next = top;
        top = newNode;
    }

    public Patient pop() {
        if (top == null) return null;
        Patient p = top.data;
        top = top.next;
        return p;
    }

    public int countCompleted() {
        int c = 0;
        Node temp = top;
        while (temp != null) {
            c++;
            temp = temp.next;
        }
        return c;
    }

    public void fillTable(DefaultTableModel model) {
        Node temp = top;
        while (temp != null) {
            Patient p = temp.data;
            model.addRow(new Object[]{p.id, p.name, p.age, p.getPriorityLabel(), p.diagnosis});
            temp = temp.next;
        }
    }
}

public class SmartClinicSystem extends JFrame {
    static final String FILE_NAME = "patients.txt";

    // Modern Palette
    static final Color BG_MAIN = new Color(238, 242, 247);
    static final Color NAVY_DARK = new Color(18, 38, 72);
    static final Color TEAL_ACCENT = new Color(13, 148, 136);
    static final Color CRIMSON_ACCENT = new Color(220, 38, 38);
    static final Color PURPLE_ACCENT = new Color(124, 58, 237);
    static final Color BLUE_ACCENT = new Color(37, 99, 235);
    static final Color AMBER_ACCENT = new Color(217, 119, 6);

    String[][] doctorsData = {
        {"101", "Dr. Ahmed Hassan", "Internal Medicine", "Available"},
        {"102", "Dr. Sara Mahmoud", "Pediatrics", "Available"},
        {"103", "Dr. Omar Khaled", "Orthopedics", "Available"},
        {"104", "Dr. Mona Ibrahim", "Emergency Care", "On Duty"}
    };

    PatientLinkedList patientRecords = new PatientLinkedList();
    PatientBST patientTree = new PatientBST();
    PriorityWaitingQueue waitingRoom = new PriorityWaitingQueue();
    HistoryStack examHistory = new HistoryStack();

    JTextField txtId, txtName, txtAge, txtDiagnosis, txtSearchId;
    JComboBox<String> cmbPriority;
    JCheckBox chkSortBST;
    DefaultTableModel queueModel, historyModel, recordsModel;
    JLabel lblStatTotal, lblStatWaiting, lblStatEmergency, lblStatDone, lblStatus;

    public SmartClinicSystem() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}
        loadFromFile();
        initUI();
        refreshAllTables();
    }

    private void initUI() {
        setTitle("Smart Clinic Pro Dashboard — Data Structures Project");
        setSize(1280, 790);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(BG_MAIN);

        // 1. Gradient Top Banner + KPI Cards
        JPanel topContainer = new JPanel(new BorderLayout(0, 10));
        topContainer.setBackground(BG_MAIN);

        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 32, 65), getWidth(), 0, new Color(13, 110, 130));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        banner.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel lblTitle = new JLabel("SMART CLINIC PRO — DATA STRUCTURES DASHBOARD");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Integrated Engine: Fixed Array  •  Singly Linked List  •  Priority Queue  •  LIFO Stack  •  Binary Search Tree");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(new Color(186, 230, 253));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 3));
        titleStack.setOpaque(false);
        titleStack.add(lblTitle);
        titleStack.add(lblSub);

        JPanel badgePanel = new JPanel(new GridLayout(2, 1));
        badgePanel.setBackground(new Color(255, 255, 255, 25));
        badgePanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(255, 255, 255, 80), 1, true),
                new EmptyBorder(6, 14, 6, 14)));
        JLabel lblStudentName = new JLabel("Ziad Mohamed El-Adawy", SwingConstants.RIGHT);
        lblStudentName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblStudentName.setForeground(new Color(253, 224, 71));
        JLabel lblStudentId = new JLabel("Student ID: 4241113", SwingConstants.RIGHT);
        lblStudentId.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStudentId.setForeground(Color.WHITE);
        badgePanel.add(lblStudentName);
        badgePanel.add(lblStudentId);

        banner.add(titleStack, BorderLayout.WEST);
        banner.add(badgePanel, BorderLayout.EAST);

        // KPI Stats Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setBackground(BG_MAIN);
        kpiRow.setBorder(new EmptyBorder(0, 14, 0, 14));

        lblStatTotal = new JLabel("0");
        lblStatWaiting = new JLabel("0");
        lblStatEmergency = new JLabel("0");
        lblStatDone = new JLabel("0");

        kpiRow.add(createKpiCard("TOTAL REGISTERED PATIENTS", "Linked List & BST Nodes", lblStatTotal, BLUE_ACCENT));
        kpiRow.add(createKpiCard("WAITING IN QUEUE", "Priority Queue Size", lblStatWaiting, AMBER_ACCENT));
        kpiRow.add(createKpiCard("EMERGENCY CASES", "High Priority (Level 1)", lblStatEmergency, CRIMSON_ACCENT));
        kpiRow.add(createKpiCard("EXAMINATIONS COMPLETED", "History Stack (LIFO)", lblStatDone, TEAL_ACCENT));

        topContainer.add(banner, BorderLayout.NORTH);
        topContainer.add(kpiRow, BorderLayout.CENTER);
        add(topContainer, BorderLayout.NORTH);

        // 2. Left Sidebar (Form + Doctors Table)
        JPanel leftSidebar = new JPanel(new BorderLayout(0, 12));
        leftSidebar.setPreferredSize(new Dimension(350, 0));
        leftSidebar.setBackground(BG_MAIN);
        leftSidebar.setBorder(new EmptyBorder(0, 14, 0, 0));

        JPanel formCard = createCardPanel("NEW PATIENT REGISTRATION", TEAL_ACCENT);
        JPanel fieldsGrid = new JPanel(new GridLayout(0, 1, 5, 5));
        fieldsGrid.setBackground(Color.WHITE);
        fieldsGrid.setBorder(new EmptyBorder(8, 12, 12, 12));

        txtId = styleTextField();
        txtName = styleTextField();
        txtAge = styleTextField();
        txtDiagnosis = styleTextField();
        cmbPriority = new JComboBox<>(new String[]{"1 - EMERGENCY (Immediate)", "2 - Normal (Standard Queue)"});
        cmbPriority.setSelectedIndex(1);
        cmbPriority.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cmbPriority.setBackground(Color.WHITE);

        fieldsGrid.add(createFieldLabel("Patient ID (Unique Numeric Key):"));
        fieldsGrid.add(txtId);
        fieldsGrid.add(createFieldLabel("Patient Full Name:"));
        fieldsGrid.add(txtName);
        fieldsGrid.add(createFieldLabel("Patient Age:"));
        fieldsGrid.add(txtAge);
        fieldsGrid.add(createFieldLabel("Initial Symptoms / Complaint:"));
        fieldsGrid.add(txtDiagnosis);
        fieldsGrid.add(createFieldLabel("Triage Priority Level:"));
        fieldsGrid.add(cmbPriority);

        JButton btnAdd = createModernButton("+ Register & Add to Queue", TEAL_ACCENT);
        btnAdd.addActionListener(e -> registerPatient());
        fieldsGrid.add(Box.createVerticalStrut(4));
        fieldsGrid.add(btnAdd);
        formCard.add(fieldsGrid, BorderLayout.CENTER);

        // Doctors Array Card
        JPanel docCard = createCardPanel("CLINIC DOCTORS (2D FIXED ARRAY)", NAVY_DARK);
        DefaultTableModel docModel = new DefaultTableModel(doctorsData, new String[]{"Room", "Doctor", "Specialty", "Status"}) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblDocs = styleModernTable(new JTable(docModel), NAVY_DARK, false);
        tblDocs.getColumnModel().getColumn(0).setPreferredWidth(45);
        JScrollPane docScroll = new JScrollPane(tblDocs);
        docScroll.setBorder(BorderFactory.createEmptyBorder());
        docCard.add(docScroll, BorderLayout.CENTER);

        leftSidebar.add(formCard, BorderLayout.NORTH);
        leftSidebar.add(docCard, BorderLayout.CENTER);
        add(leftSidebar, BorderLayout.WEST);

        // 3. Center Workspace (Queue + Stack + All Records)
        JPanel centerWork = new JPanel(new GridLayout(2, 1, 12, 12));
        centerWork.setBackground(BG_MAIN);
        centerWork.setBorder(new EmptyBorder(0, 0, 0, 14));

        JPanel upperSplit = new JPanel(new GridLayout(1, 2, 12, 0));
        upperSplit.setOpaque(false);

        // Priority Queue Card
        JPanel queueCard = createCardPanel("1. WAITING ROOM (PRIORITY QUEUE)", CRIMSON_ACCENT);
        queueModel = new DefaultTableModel(new String[]{"Pos", "ID", "Patient Name", "Priority", "Complaint"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblQueue = styleModernTable(new JTable(queueModel), CRIMSON_ACCENT, true);
        tblQueue.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblQueue.getColumnModel().getColumn(1).setPreferredWidth(50);
        queueCard.add(new JScrollPane(tblQueue), BorderLayout.CENTER);

        JPanel queueFooter = new JPanel(new BorderLayout());
        queueFooter.setBackground(Color.WHITE);
        queueFooter.setBorder(new EmptyBorder(6, 8, 8, 8));
        JButton btnCallNext = createModernButton("Call Next Patient (Dequeue -> Push Stack)", BLUE_ACCENT);
        btnCallNext.addActionListener(e -> callNextPatient());
        queueFooter.add(btnCallNext, BorderLayout.CENTER);
        queueCard.add(queueFooter, BorderLayout.SOUTH);

        // History Stack Card
        JPanel historyCard = createCardPanel("2. EXAM HISTORY (STACK - LIFO)", PURPLE_ACCENT);
        historyModel = new DefaultTableModel(new String[]{"ID", "Patient Name", "Age", "Priority", "Final Diagnosis"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblHistory = styleModernTable(new JTable(historyModel), PURPLE_ACCENT, true);
        tblHistory.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblHistory.getColumnModel().getColumn(2).setPreferredWidth(45);
        historyCard.add(new JScrollPane(tblHistory), BorderLayout.CENTER);

        JPanel historyFooter = new JPanel(new BorderLayout());
        historyFooter.setBackground(Color.WHITE);
        historyFooter.setBorder(new EmptyBorder(6, 8, 8, 8));
        JButton btnUndo = createModernButton("Undo Last Exam (Stack Pop -> Re-Queue)", AMBER_ACCENT);
        btnUndo.addActionListener(e -> undoLastExam());
        historyFooter.add(btnUndo, BorderLayout.CENTER);
        historyCard.add(historyFooter, BorderLayout.SOUTH);

        upperSplit.add(queueCard);
        upperSplit.add(historyCard);

        // Master Records Card (Linked List & BST)
        JPanel recordsCard = createCardPanel("3. MASTER PATIENT RECORDS (SINGLY LINKED LIST & BINARY SEARCH TREE)", NAVY_DARK);
        recordsModel = new DefaultTableModel(new String[]{"Patient ID", "Full Name", "Age", "Priority Status", "Medical Diagnosis"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblRecords = styleModernTable(new JTable(recordsModel), NAVY_DARK, true);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        toolbar.setBackground(new Color(248, 250, 252));
        toolbar.setBorder(new MatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));

        JLabel lblSearch = new JLabel("Search / Manage ID:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtSearchId = styleTextField();
        txtSearchId.setPreferredSize(new Dimension(110, 30));

        JButton btnSearch = createModernButton("BST Fast Search O(log n)", BLUE_ACCENT);
        JButton btnDelete = createModernButton("Delete Patient", CRIMSON_ACCENT);
        chkSortBST = new JCheckBox("Sort Ascending by ID (BST Inorder Traversal)");
        chkSortBST.setBackground(new Color(248, 250, 252));
        chkSortBST.setFont(new Font("Segoe UI", Font.BOLD, 12));
        chkSortBST.setForeground(NAVY_DARK);

        btnSearch.addActionListener(e -> searchPatientBST());
        btnDelete.addActionListener(e -> deletePatientRecord());
        chkSortBST.addActionListener(e -> refreshRecordsTable());

        toolbar.add(lblSearch);
        toolbar.add(txtSearchId);
        toolbar.add(btnSearch);
        toolbar.add(btnDelete);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(chkSortBST);

        JPanel recordsBody = new JPanel(new BorderLayout());
        recordsBody.add(toolbar, BorderLayout.NORTH);
        recordsBody.add(new JScrollPane(tblRecords), BorderLayout.CENTER);
        recordsCard.add(recordsBody, BorderLayout.CENTER);

        centerWork.add(upperSplit);
        centerWork.add(recordsCard);
        add(centerWork, BorderLayout.CENTER);

        // 4. Bottom Status Bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(NAVY_DARK);
        statusBar.setBorder(new EmptyBorder(6, 16, 6, 16));
        lblStatus = new JLabel("System Ready • Auto-sync enabled with " + FILE_NAME);
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(Color.WHITE);
        JLabel lblTech = new JLabel("Java Swing • Custom Data Structures Implementation");
        lblTech.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblTech.setForeground(new Color(148, 163, 184));
        statusBar.add(lblStatus, BorderLayout.WEST);
        statusBar.add(lblTech, BorderLayout.EAST);
        add(statusBar, BorderLayout.SOUTH);
    }

    private JPanel createKpiCard(String title, String subtitle, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 5, 0, 0, accent),
                new EmptyBorder(10, 14, 10, 14)));

        JPanel textCol = new JPanel(new GridLayout(2, 1, 0, 2));
        textCol.setBackground(Color.WHITE);
        JLabel lblT = new JLabel(title);
        lblT.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblT.setForeground(new Color(100, 116, 139));
        JLabel lblS = new JLabel(subtitle);
        lblS.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblS.setForeground(new Color(148, 163, 184));
        textCol.add(lblT);
        textCol.add(lblS);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(accent);

        card.add(textCol, BorderLayout.CENTER);
        card.add(valueLabel, BorderLayout.EAST);
        return card;
    }

    private JPanel createCardPanel(String headerTitle, Color headerColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(new Color(203, 213, 225), 1));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        header.setBackground(headerColor);
        JLabel lbl = new JLabel(headerTitle);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(Color.WHITE);
        header.add(lbl);

        card.add(header, BorderLayout.NORTH);
        return card;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(51, 65, 85));
        return lbl;
    }

    private JTextField styleTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1),
                new EmptyBorder(4, 8, 4, 8)));
        return tf;
    }

    private JButton createModernButton(String text, Color baseColor) {
        JButton btn = new JButton(text);
        btn.setBackground(baseColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color hoverColor = baseColor.darker();
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hoverColor); }
            public void mouseExited(MouseEvent e) { btn.setBackground(baseColor); }
        });
        return btn;
    }

    private JTable styleModernTable(JTable table, Color headerAccent, boolean highlightPriority) {
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(NAVY_DARK);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(headerAccent);
        header.setPreferredSize(new Dimension(0, 30));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                if (!isSel) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                setForeground(new Color(30, 41, 59));
                setFont(new Font("Segoe UI", Font.PLAIN, 13));

                if (highlightPriority && val != null) {
                    String s = val.toString();
                    if (s.equals("EMERGENCY")) {
                        c.setBackground(new Color(254, 226, 226));
                        setForeground(new Color(185, 28, 28));
                        setFont(new Font("Segoe UI", Font.BOLD, 12));
                    } else if (s.equals("Normal")) {
                        c.setBackground(new Color(220, 252, 231));
                        setForeground(new Color(21, 128, 61));
                        setFont(new Font("Segoe UI", Font.BOLD, 12));
                    }
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
        return table;
    }

    private void registerPatient() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            if (patientTree.search(id) != null) {
                JOptionPane.showMessageDialog(this, "Patient ID " + id + " already exists!", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String name = txtName.getText().trim();
            int age = Integer.parseInt(txtAge.getText().trim());
            String diag = txtDiagnosis.getText().trim();
            if (name.isEmpty() || diag.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all patient details.", "Missing Info", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int priority = (cmbPriority.getSelectedIndex() == 0) ? 1 : 2;

            Patient p = new Patient(id, name, age, diag, priority);
            patientRecords.addPatient(p);
            patientTree.insert(p);
            waitingRoom.enqueue(p);
            patientRecords.saveToFile(FILE_NAME);

            txtId.setText("");
            txtName.setText("");
            txtAge.setText("");
            txtDiagnosis.setText("");
            refreshAllTables();
            lblStatus.setText("Registered Patient: " + name + " (ID: " + id + ") • Priority: " + p.getPriorityLabel());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Patient ID and Age must be valid numbers!", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void callNextPatient() {
        Patient nextP = waitingRoom.dequeue();
        if (nextP == null) {
            JOptionPane.showMessageDialog(this, "No patients waiting in queue.", "Queue Empty", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String finalDiag = JOptionPane.showInputDialog(this,
                "Calling Patient: " + nextP.name + " [" + nextP.getPriorityLabel() + "]\nEnter Doctor's Final Diagnosis:",
                nextP.diagnosis);
        if (finalDiag != null && !finalDiag.trim().isEmpty()) {
            nextP.diagnosis = finalDiag.trim();
        }
        examHistory.push(nextP);
        patientRecords.saveToFile(FILE_NAME);
        refreshAllTables();
        lblStatus.setText("Completed Exam for: " + nextP.name + " -> Pushed onto History Stack (LIFO)");
    }

    private void undoLastExam() {
        Patient last = examHistory.pop();
        if (last == null) {
            JOptionPane.showMessageDialog(this, "Exam History Stack is empty. Nothing to undo.", "Stack Empty", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        waitingRoom.enqueue(last);
        refreshAllTables();
        lblStatus.setText("Undo Action: Popped " + last.name + " from Stack -> Returned to Priority Queue");
    }

    private void searchPatientBST() {
        try {
            int id = Integer.parseInt(txtSearchId.getText().trim());
            Patient found = patientTree.search(id);
            if (found != null) {
                JOptionPane.showMessageDialog(this,
                        "Patient Located via Binary Search Tree O(log n):\n\n" +
                        "• ID: " + found.id + "\n• Name: " + found.name + "\n• Age: " + found.age +
                        "\n• Priority: " + found.getPriorityLabel() + "\n• Diagnosis: " + found.diagnosis,
                        "BST Search Result", JOptionPane.INFORMATION_MESSAGE);
                lblStatus.setText("BST Search O(log n) located Patient ID: " + id);
            } else {
                JOptionPane.showMessageDialog(this, "No patient found with ID: " + id, "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric ID.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePatientRecord() {
        try {
            int id = Integer.parseInt(txtSearchId.getText().trim());
            if (patientRecords.deletePatient(id)) {
                patientTree.delete(id);
                patientRecords.saveToFile(FILE_NAME);
                refreshAllTables();
                lblStatus.setText("Deleted Patient ID " + id + " from Linked List, BST & Storage File");
            } else {
                JOptionPane.showMessageDialog(this, "Patient ID not found.", "Delete Failed", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric ID.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshAllTables() {
        queueModel.setRowCount(0);
        waitingRoom.fillTable(queueModel);

        historyModel.setRowCount(0);
        examHistory.fillTable(historyModel);

        refreshRecordsTable();

        lblStatTotal.setText(String.valueOf(patientRecords.countAll()));
        lblStatWaiting.setText(String.valueOf(waitingRoom.countWaiting()));
        lblStatEmergency.setText(String.valueOf(waitingRoom.countEmergency()));
        lblStatDone.setText(String.valueOf(examHistory.countCompleted()));
    }

    private void refreshRecordsTable() {
        recordsModel.setRowCount(0);
        if (chkSortBST.isSelected()) {
            patientTree.fillTableInorder(recordsModel);
        } else {
            patientRecords.fillTable(recordsModel);
        }
    }

    private void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 5) {
                    Patient p = new Patient(
                            Integer.parseInt(parts[0]),
                            parts[1],
                            Integer.parseInt(parts[2]),
                            parts[3],
                            Integer.parseInt(parts[4])
                    );
                    patientRecords.addPatient(p);
                    patientTree.insert(p);
                }
            }
        } catch (IOException ignored) {}
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SmartClinicSystem().setVisible(true));
    }
}
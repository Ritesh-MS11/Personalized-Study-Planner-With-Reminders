package com.studyplanner;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;


public class StudyPlannerApp extends JFrame {
    private JTabbedPane tabbedPane;
    private DatabaseManager dbManager;
    private DashboardPanel dashboardPanel;
    private TopicPanel topicPanel;
    private SessionPanel sessionPanel;
    private ReminderPanel reminderPanel;
    private ResourcePanel resourcePanel;
    private AchievementPanel achievementPanel;

    public StudyPlannerApp() {
        setTitle("Study Planner Pro - Interview Preparation");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Initialize database
        dbManager = new DatabaseManager();

        // Set Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.TAB_FONT);

        // Initialize panels (now as inner classes, they automatically 
        // have access to 'dbManager' and 'this' (the StudyPlannerApp))
        dashboardPanel = new DashboardPanel();
        topicPanel = new TopicPanel();
        sessionPanel = new SessionPanel();
        reminderPanel = new ReminderPanel();
        resourcePanel = new ResourcePanel();
        achievementPanel = new AchievementPanel();

        // Add tabs
        tabbedPane.addTab("Dashboard", dashboardPanel);
        tabbedPane.addTab("Topics", topicPanel);
        tabbedPane.addTab("Sessions", sessionPanel);
        tabbedPane.addTab("Reminders", reminderPanel);
        tabbedPane.addTab("Resources", resourcePanel);
        tabbedPane.addTab("Achievements", achievementPanel);

        add(tabbedPane);
        setVisible(true);
    }

    public void refreshAllPanels() {
        dashboardPanel.refresh();
        topicPanel.refresh();
        sessionPanel.refresh();
        reminderPanel.refresh();
        resourcePanel.refresh();
        achievementPanel.refresh();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudyPlannerApp());
    }

    // ============================================
    // STATIC HELPER & DATA CLASSES (INNER)
    // ============================================

    /**
     * New utility class to hold all styling constants
     */
    static class UITheme {
        public static final Color APP_BACKGROUND = new Color(240, 242, 245);
        public static final Color PANEL_BACKGROUND = Color.WHITE;
        public static final Color BORDER_COLOR = new Color(200, 200, 200);
        
        // Button Colors
        public static final Color PRIMARY_COLOR = new Color(79, 70, 229); // Topic, Reminder
        public static final Color SECONDARY_COLOR = new Color(139, 92, 246); // Session
        public static final Color ACCENT_COLOR = new Color(236, 72, 153); // Resource
        
        // Achievement Colors
        public static final Color ACHIEVEMENT_BG = new Color(254, 249, 195);
        public static final Color ACHIEVEMENT_BORDER = new Color(251, 191, 36);
        
        // Fonts
        public static final Font TAB_FONT = new Font("Arial", Font.BOLD, 14);
        public static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
        public static final Font HEADER_FONT = new Font("Arial", Font.BOLD, 18);
        public static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 14);
        public static final Font TABLE_HEADER_FONT = new Font("Arial", Font.BOLD, 12);
        public static final Font BODY_FONT = new Font("Arial", Font.PLAIN, 12);
        public static final Font STAT_VALUE_FONT = new Font("Arial", Font.BOLD, 32);
        public static final Font STAT_TITLE_FONT = new Font("Arial", Font.PLAIN, 14);
    }
    
    /**
     * BASE CLASS - DEMONSTRATES INHERITANCE (CO2)
     */
    static abstract class LibraryItem {
        protected int id;
        protected String title;
        protected String category;
        protected boolean completed;

        public LibraryItem(int id, String title, String category, boolean completed) {
            this.id = id;
            this.title = title;
            this.category = category;
            this.completed = completed;
        }

        // Abstract method - to be implemented by subclasses (Polymorphism)
        public abstract String getDisplayInfo();

        // Getters and Setters
        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getCategory() { return category; }
        public boolean isCompleted() { return completed; }
        public void setCompleted(boolean completed) { this.completed = completed; }
    }

    /**
     * TOPIC CLASS - INHERITANCE FROM LibraryItem
     */
    static class Topic extends LibraryItem {
        private int targetHours;
        private int completedHours;
        private int progress;
        private String priority;

        public Topic(int id, String title, String category, int targetHours,
                     int completedHours, int progress, String priority) {
            super(id, title, category, false);
            this.targetHours = targetHours;
            this.completedHours = completedHours;
            this.progress = progress;
            this.priority = priority;
        }

        @Override
        public String getDisplayInfo() {
            return String.format("%s - %d%% complete (%d/%d hours) - Priority: %s",
                               title, progress, completedHours, targetHours, priority);
        }

        public int getTargetHours() { return targetHours; }
        public int getCompletedHours() { return completedHours; }
        public int getProgress() { return progress; }
        public String getPriority() { return priority; }

        public void updateProgress(int additionalHours) {
            this.completedHours += additionalHours;
            this.progress = Math.min(100, (completedHours * 100) / targetHours);
        }
    }

    /**
     * RESOURCE CLASS - INHERITANCE FROM LibraryItem
     */
    static class Resource extends LibraryItem {
        private String type;
        private String url;
        private String notes;

        public Resource(int id, String title, String type, String url, String notes, boolean completed) {
            super(id, title, type, completed);
            this.type = type;
            this.url = url;
            this.notes = notes;
        }

        @Override
        public String getDisplayInfo() {
            String status = completed ? "[✓] " : "[ ] ";
            return status + title + " (" + type + ")";
        }

        public String getType() { return type; }
        public String getUrl() { return url; }
        public String getNotes() { return notes; }
    }

    /**
     * SESSION CLASS
     */
    static class Session {
        private int id;
        private int topicId;
        private String date;
        private double duration;
        private String notes;

        public Session(int id, int topicId, String date, double duration, String notes) {
            this.id = id;
            this.topicId = topicId;
            this.date = date;
            this.duration = duration;
            this.notes = notes;
        }

        public int getId() { return id; }
        public int getTopicId() { return topicId; }
        public String getDate() { return date; }
        public double getDuration() { return duration; }
        public String getNotes() { return notes; }
    }

    /**
     * REMINDER CLASS
     */
    static class Reminder {
        private int id;
        private String title;
        private String date;
        private String time;
        private String description;

        public Reminder(int id, String title, String date, String time, String description) {
            this.id = id;
            this.title = title;
            this.date = date;
            this.time = time;
            this.description = description;
        }

        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getDate() { return date; }
        public String getTime() { return time; }
        public String getDescription() { return description; }
    }


    // ============================================
    // DATABASE & UI CLASSES (INNER)
    // ============================================

    /**
     * DATABASE MANAGER - SIMULATES JDBC (CO4)
     * As an inner class, this can use the handleException method
     * from the outer StudyPlannerApp.
     */
    class DatabaseManager {
        private Connection connection;
        private static final String DB_URL = "jdbc:sqlite:studyplanner.db";

        public DatabaseManager() {
            try {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(DB_URL);
                createTables();
                insertSampleData();
            } catch (Exception e) {
                System.err.println("Database initialization error: " + e.getMessage());
                e.printStackTrace();
            }
        }

        private void createTables() throws SQLException {
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("CREATE TABLE IF NOT EXISTS topics (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, category TEXT, targetHours INTEGER, completedHours INTEGER DEFAULT 0, progress INTEGER DEFAULT 0, priority TEXT)");
                stmt.execute("CREATE TABLE IF NOT EXISTS sessions (id INTEGER PRIMARY KEY AUTOINCREMENT, topicId INTEGER, date TEXT, duration REAL, notes TEXT, FOREIGN KEY(topicId) REFERENCES topics(id))");
                stmt.execute("CREATE TABLE IF NOT EXISTS reminders (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, date TEXT, time TEXT, description TEXT)");
                stmt.execute("CREATE TABLE IF NOT EXISTS resources (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, type TEXT, url TEXT, notes TEXT, completed INTEGER DEFAULT 0)");
                stmt.execute("CREATE TABLE IF NOT EXISTS achievements (id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT, topic TEXT, title TEXT, date TEXT)");
            }
        }
        
        private void insertSampleData() throws SQLException {
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM topics")) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return; // Data already exists
                }
            }
            addTopic("Data Structures & Algorithms", "Technical", 40, "High");
            addTopic("Java OOP Concepts", "Technical", 30, "High");
            addTopic("System Design", "Technical", 50, "Medium");
            addTopic("Database Management", "Technical", 25, "Medium");
            addTopic("Aptitude & Reasoning", "Aptitude", 20, "High");
        }

        // CRUD Operations for Topics
        public void addTopic(String title, String category, int targetHours, String priority) {
            String sql = "INSERT INTO topics (title, category, targetHours, priority) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, title);
                pstmt.setString(2, category);
                pstmt.setInt(3, targetHours);
                pstmt.setString(4, priority);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                handleException("Error adding topic", e);
            }
        }

        public List<Topic> getAllTopics() {
            List<Topic> topics = new ArrayList<>();
            String sql = "SELECT * FROM topics";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    topics.add(new Topic(rs.getInt("id"), rs.getString("title"), rs.getString("category"), rs.getInt("targetHours"), rs.getInt("completedHours"), rs.getInt("progress"), rs.getString("priority")));
                }
            } catch (SQLException e) {
                handleException("Error fetching topics", e);
            }
            return topics;
        }

        public void deleteTopic(int id) {
            try (PreparedStatement pstmt = connection.prepareStatement("DELETE FROM topics WHERE id = ?")) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                handleException("Error deleting topic", e);
            }
        }

        // CRUD Operations for Sessions
        public void addSession(int topicId, String date, double duration, String notes) {
            String sql = "INSERT INTO sessions (topicId, date, duration, notes) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, topicId);
                pstmt.setString(2, date);
                pstmt.setDouble(3, duration);
                pstmt.setString(4, notes);
                pstmt.executeUpdate();
                updateTopicProgress(topicId, duration);
            } catch (SQLException e) {
                handleException("Error adding session", e);
            }
        }
        
        private void updateTopicProgress(int topicId, double additionalHours) throws SQLException {
            String sql = "UPDATE topics SET completedHours = completedHours + ?, progress = MIN(100, (completedHours * 100.0 / targetHours)) WHERE id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setDouble(1, additionalHours);
                pstmt.setInt(2, topicId);
                pstmt.executeUpdate();
            }
            checkAndAddAchievements(topicId);
        }

        private void checkAndAddAchievements(int topicId) throws SQLException {
            String sql = "SELECT title, progress FROM topics WHERE id = " + topicId;
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    String topicName = rs.getString("title");
                    int progress = rs.getInt("progress");
                    if (progress >= 50) addAchievementIfNotExists("halfway", topicName, "Halfway There!");
                    if (progress >= 100) addAchievementIfNotExists("complete", topicName, "Topic Mastered!");
                }
            }
        }

        private void addAchievementIfNotExists(String type, String topic, String title) throws SQLException {
            String checkSql = "SELECT COUNT(*) FROM achievements WHERE type = ? AND topic = ?";
            try (PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
                checkStmt.setString(1, type);
                checkStmt.setString(2, topic);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        String insertSql = "INSERT INTO achievements (type, topic, title, date) VALUES (?, ?, ?, ?)";
                        try (PreparedStatement insertStmt = connection.prepareStatement(insertSql)) {
                            insertStmt.setString(1, type);
                            insertStmt.setString(2, topic);
                            insertStmt.setString(3, title);
                            insertStmt.setString(4, LocalDate.now().toString());
                            insertStmt.executeUpdate();
                        }
                    }
                }
            }
        }

        public List<Session> getAllSessions() {
            List<Session> sessions = new ArrayList<>();
            String sql = "SELECT * FROM sessions ORDER BY date DESC";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    sessions.add(new Session(rs.getInt("id"), rs.getInt("topicId"), rs.getString("date"), rs.getDouble("duration"), rs.getString("notes")));
                }
            } catch (SQLException e) {
                handleException("Error fetching sessions", e);
            }
            return sessions;
        }

        public void deleteSession(int id) {
            try (PreparedStatement pstmt = connection.prepareStatement("DELETE FROM sessions WHERE id = ?")) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                handleException("Error deleting session", e);
            }
        }

        // CRUD Operations for Reminders
        public void addReminder(String title, String date, String time, String description) {
            String sql = "INSERT INTO reminders (title, date, time, description) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, title);
                pstmt.setString(2, date);
                pstmt.setString(3, time);
                pstmt.setString(4, description);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                handleException("Error adding reminder", e);
            }
        }

        public List<Reminder> getAllReminders() {
            List<Reminder> reminders = new ArrayList<>();
            String sql = "SELECT * FROM reminders ORDER BY date, time";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    reminders.add(new Reminder(rs.getInt("id"), rs.getString("title"), rs.getString("date"), rs.getString("time"), rs.getString("description")));
                }
            } catch (SQLException e) {
                handleException("Error fetching reminders", e);
            }
            return reminders;
        }

        public void deleteReminder(int id) {
            try (PreparedStatement pstmt = connection.prepareStatement("DELETE FROM reminders WHERE id = ?")) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                handleException("Error deleting reminder", e);
            }
        }

        // CRUD Operations for Resources
        public void addResource(String title, String type, String url, String notes) {
            String sql = "INSERT INTO resources (title, type, url, notes) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, title);
                pstmt.setString(2, type);
                pstmt.setString(3, url);
                pstmt.setString(4, notes);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                handleException("Error adding resource", e);
            }
        }

        public List<Resource> getAllResources() {
            List<Resource> resources = new ArrayList<>();
            String sql = "SELECT * FROM resources";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    resources.add(new Resource(rs.getInt("id"), rs.getString("title"), rs.getString("type"), rs.getString("url"), rs.getString("notes"), rs.getInt("completed") == 1));
                }
            } catch (SQLException e) {
                handleException("Error fetching resources", e);
            }
            return resources;
        }

        public void toggleResourceComplete(int id) {
            String sql = "UPDATE resources SET completed = 1 - completed WHERE id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                handleException("Error toggling resource", e);
            }
        }

        public void deleteResource(int id) {
            try (PreparedStatement pstmt = connection.prepareStatement("DELETE FROM resources WHERE id = ?")) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                handleException("Error deleting resource", e);
            }
        }

        // Get Achievements
        public List<Map<String, String>> getAllAchievements() {
            List<Map<String, String>> achievements = new ArrayList<>();
            String sql = "SELECT * FROM achievements ORDER BY id DESC";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    Map<String, String> achievement = new HashMap<>();
                    achievement.put("id", String.valueOf(rs.getInt("id")));
                    achievement.put("type", rs.getString("type"));
                    achievement.put("topic", rs.getString("topic"));
                    achievement.put("title", rs.getString("title"));
                    achievement.put("date", rs.getString("date"));
                    achievements.add(achievement);
                }
            } catch (SQLException e) {
                handleException("Error fetching achievements", e);
            }
            return achievements;
        }

        // Statistics
        public double getTotalStudyHours() {
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT SUM(duration) FROM sessions")) {
                if (rs.next()) return rs.getDouble(1);
            } catch (SQLException e) {
                handleException("Error calculating total hours", e);
            }
            return 0;
        }

        public int getAverageProgress() {
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT AVG(progress) FROM topics")) {
                if (rs.next()) return rs.getInt(1);
            } catch (SQLException e) {
                handleException("Error calculating average progress", e);
            }
            return 0;
        }

        public String getTopicNameById(int id) {
            String sql = "SELECT title FROM topics WHERE id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) return rs.getString("title");
                }
            } catch (SQLException e) {
                handleException("Error fetching topic name", e);
            }
            return "Unknown";
        }

        // Exception Handling Method (CO3)
        private void handleException(String message, Exception e) {
            JOptionPane.showMessageDialog(StudyPlannerApp.this, message + ": " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    } // End of DatabaseManager class


    /**
     * New abstract class to remove UI duplication.
     * As an inner class, it can directly access 'dbManager'
     * and 'StudyPlannerApp.this'
     */
    abstract class AbstractCrudPanel extends JPanel {
        protected DefaultTableModel tableModel;
        protected JTable table;

        public AbstractCrudPanel(String title, String addButtonText, Color addButtonColor) {
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            setBackground(UITheme.APP_BACKGROUND);

            // Header
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(UITheme.PANEL_BACKGROUND);
            headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(UITheme.TITLE_FONT);

            JButton addButton = new JButton(addButtonText);
            addButton.setFont(UITheme.BUTTON_FONT);
            addButton.setBackground(addButtonColor);
            addButton.setForeground(Color.WHITE);
            addButton.setFocusPainted(false);
            addButton.addActionListener(e -> showAddDialog());

            headerPanel.add(titleLabel, BorderLayout.WEST);
            headerPanel.add(addButton, BorderLayout.EAST);
            add(headerPanel, BorderLayout.NORTH);

            // Table
            tableModel = new DefaultTableModel(getColumnNames(), 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            table = new JTable(tableModel);
            table.setRowHeight(30);
            table.getTableHeader().setFont(UITheme.TABLE_HEADER_FONT);
            table.setFont(UITheme.BODY_FONT);

            JScrollPane scrollPane = new JScrollPane(table);
            add(scrollPane, BorderLayout.CENTER);

            // Buttons Panel
            JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonsPanel.setBackground(UITheme.APP_BACKGROUND);
            
            // Hook for subclasses to add more buttons
            addSouthButtons(buttonsPanel);

            JButton deleteButton = new JButton("Delete Selected");
            deleteButton.addActionListener(e -> deleteSelectedItem());
            buttonsPanel.add(deleteButton);
            
            add(buttonsPanel, BorderLayout.SOUTH);

            refresh();
        }

        // Abstract methods to be implemented by subclasses
        protected abstract String[] getColumnNames();
        protected abstract void refreshTableData();
        protected abstract void showAddDialog();
        protected abstract void deleteSelectedItem();

        /** Hook for subclasses to add extra buttons (e.g., "Toggle Complete") */
        protected void addSouthButtons(JPanel panel) { }

        // Final refresh method
        public final void refresh() {
            tableModel.setRowCount(0);
            refreshTableData();
        }
    } // End of AbstractCrudPanel class

    
    /**
     * DashboardPanel (shorter due to UITheme)
     */
    class DashboardPanel extends JPanel {
        private JLabel totalHoursLabel;
        private JLabel avgProgressLabel;
        private JLabel achievementsLabel;
        private JPanel progressPanel;
        private JPanel remindersPanel;
        
        public DashboardPanel() {
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            setBackground(UITheme.APP_BACKGROUND);
            
            add(createHeaderPanel(), BorderLayout.NORTH);
            
            JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 20));
            contentPanel.setOpaque(false);
            
            progressPanel = createTitledPanel("Progress Overview");
            contentPanel.add(progressPanel);
            
            remindersPanel = createTitledPanel("Upcoming Reminders");
            contentPanel.add(remindersPanel);
            
            add(contentPanel, BorderLayout.CENTER);
            refresh();
        }
        
        private JPanel createHeaderPanel() {
            JPanel panel = new JPanel(new GridLayout(1, 3, 20, 0));
            panel.setBackground(UITheme.PANEL_BACKGROUND);
            panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            ));
            
            JPanel hoursPanel = createStatCard("Total Study Hours", "0h");
            totalHoursLabel = (JLabel) hoursPanel.getComponent(1);
            panel.add(hoursPanel);
            
            JPanel progressCard = createStatCard("Average Progress", "0%");
            avgProgressLabel = (JLabel) progressCard.getComponent(1);
            panel.add(progressCard);
            
            JPanel achievementsCard = createStatCard("Achievements", "0");
            achievementsLabel = (JLabel) achievementsCard.getComponent(1);
            panel.add(achievementsCard);
            
            return panel;
        }
        
        private JPanel createStatCard(String title, String value) {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setBackground(UITheme.PANEL_BACKGROUND);
            
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(UITheme.STAT_TITLE_FONT);
            titleLabel.setForeground(Color.GRAY);
            titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            JLabel valueLabel = new JLabel(value);
            valueLabel.setFont(UITheme.STAT_VALUE_FONT);
            valueLabel.setForeground(UITheme.PRIMARY_COLOR);
            valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            panel.add(Box.createVerticalStrut(10));
            panel.add(valueLabel);
            panel.add(Box.createVerticalStrut(5));
            panel.add(titleLabel);
            panel.add(Box.createVerticalStrut(10));
            
            return panel;
        }
        
        // Helper to reduce repetition between Progress and Reminder panels
        private JPanel createTitledPanel(String title) {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(UITheme.PANEL_BACKGROUND);
            panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(UITheme.HEADER_FONT);
            panel.add(titleLabel, BorderLayout.NORTH);
            
            JPanel listPanel = new JPanel();
            listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
            listPanel.setBackground(UITheme.PANEL_BACKGROUND);
            
            JScrollPane scrollPane = new JScrollPane(listPanel);
            scrollPane.setBorder(null);
            panel.add(scrollPane, BorderLayout.CENTER);
            
            return panel;
        }
        
        public void refresh() {
            // dbManager is accessed from the outer class
            totalHoursLabel.setText(String.format("%.1fh", dbManager.getTotalStudyHours()));
            avgProgressLabel.setText(dbManager.getAverageProgress() + "%");
            achievementsLabel.setText(String.valueOf(dbManager.getAllAchievements().size()));
            
            refreshProgressBars();
            refreshRemindersList();
        }

        private void refreshProgressBars() {
            JScrollPane scrollPane = (JScrollPane) progressPanel.getComponent(1);
            JPanel barsPanel = (JPanel) scrollPane.getViewport().getView();
            barsPanel.removeAll();
            
            for (Topic topic : dbManager.getAllTopics()) {
                barsPanel.add(createProgressBar(topic));
                barsPanel.add(Box.createVerticalStrut(10));
            }
            barsPanel.revalidate();
            barsPanel.repaint();
        }
        
        private void refreshRemindersList() {
            JScrollPane reminderScroll = (JScrollPane) remindersPanel.getComponent(1);
            JPanel remindersList = (JPanel) reminderScroll.getViewport().getView();
            remindersList.removeAll();
            
            List<Reminder> reminders = dbManager.getAllReminders();
            for (int i = 0; i < Math.min(5, reminders.size()); i++) {
                remindersList.add(createReminderCard(reminders.get(i)));
                remindersList.add(Box.createVerticalStrut(8));
            }
            
            if (reminders.isEmpty()) {
                JLabel noReminders = new JLabel("No upcoming reminders");
                noReminders.setForeground(Color.GRAY);
                remindersList.add(noReminders);
            }
            remindersList.revalidate();
            remindersList.repaint();
        }

        private JPanel createProgressBar(Topic topic) {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setBackground(UITheme.PANEL_BACKGROUND);
            panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            
            JPanel labelPanel = new JPanel(new BorderLayout());
            labelPanel.setBackground(UITheme.PANEL_BACKGROUND);
            JLabel nameLabel = new JLabel(topic.getTitle());
            nameLabel.setFont(new Font("Arial", Font.BOLD, 13));
            JLabel percentLabel = new JLabel(topic.getProgress() + "%");
            percentLabel.setFont(UITheme.BODY_FONT);
            labelPanel.add(nameLabel, BorderLayout.WEST);
            labelPanel.add(percentLabel, BorderLayout.EAST);
            
            JProgressBar progressBar = new JProgressBar(0, 100);
            progressBar.setValue(topic.getProgress());
            progressBar.setStringPainted(false);
            progressBar.setForeground(UITheme.PRIMARY_COLOR);
            progressBar.setBackground(new Color(229, 231, 235));
            
            panel.add(labelPanel);
            panel.add(Box.createVerticalStrut(5));
            panel.add(progressBar);
            return panel;
        }
        
        private JPanel createReminderCard(Reminder reminder) {
            JPanel panel = new JPanel(new BorderLayout(10, 0));
            panel.setBackground(new Color(238, 242, 255));
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            
            JLabel titleLabel = new JLabel(reminder.getTitle());
            titleLabel.setFont(new Font("Arial", Font.BOLD, 13));
            
            JLabel dateLabel = new JLabel(reminder.getDate() + " at " + reminder.getTime());
            dateLabel.setFont(new Font("Arial", Font.PLAIN, 11));
            dateLabel.setForeground(Color.GRAY);
            
            JPanel textPanel = new JPanel();
            textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
            textPanel.setOpaque(false);
            textPanel.add(titleLabel);
            textPanel.add(dateLabel);
            
            panel.add(textPanel, BorderLayout.CENTER);
            return panel;
        }
    } // End of DashboardPanel class

    
    /**
     * TopicPanel (now extends AbstractCrudPanel)
     */
    class TopicPanel extends AbstractCrudPanel {

        public TopicPanel() {
            super("Study Topics", "+ Add Topic", UITheme.PRIMARY_COLOR);
        }

        @Override
        protected String[] getColumnNames() {
            return new String[]{"ID", "Title", "Category", "Target Hours", "Completed", "Progress", "Priority"};
        }

        @Override
        protected void refreshTableData() {
            for (Topic topic : dbManager.getAllTopics()) {
                tableModel.addRow(new Object[]{
                    topic.getId(),
                    topic.getTitle(),
                    topic.getCategory(),
                    topic.getTargetHours(),
                    topic.getCompletedHours(),
                    topic.getProgress() + "%",
                    topic.getPriority()
                });
            }
        }

        @Override
        protected void showAddDialog() {
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Topic", true);
            dialog.setLayout(new GridLayout(5, 2, 10, 10));
            dialog.setSize(400, 250);
            dialog.setLocationRelativeTo(this);
            
            JTextField titleField = new JTextField();
            JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Technical", "Aptitude", "Soft Skills", "Projects"});
            JTextField hoursField = new JTextField();
            JComboBox<String> priorityBox = new JComboBox<>(new String[]{"High", "Medium", "Low"});
            
            dialog.add(new JLabel("Topic Name:"));
            dialog.add(titleField);
            dialog.add(new JLabel("Category:"));
            dialog.add(categoryBox);
            dialog.add(new JLabel("Target Hours:"));
            dialog.add(hoursField);
            dialog.add(new JLabel("Priority:"));
            dialog.add(priorityBox);
            
            JButton saveButton = new JButton("Add Topic");
            saveButton.addActionListener(e -> {
                try {
                    String title = titleField.getText();
                    if (title.isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "Please enter a topic name");
                        return;
                    }
                    // dbManager is accessed from the outer class
                    dbManager.addTopic(title, (String) categoryBox.getSelectedItem(), 
                                       Integer.parseInt(hoursField.getText()), 
                                       (String) priorityBox.getSelectedItem());
                    refresh();
                    // Call the outer class's refresh method
                    StudyPlannerApp.this.refreshAllPanels();
                    dialog.dispose();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Please enter valid hours");
                }
            });
            
            JButton cancelButton = new JButton("Cancel");
            cancelButton.addActionListener(e -> dialog.dispose());
            
            dialog.add(saveButton);
            dialog.add(cancelButton);
            dialog.setVisible(true);
        }

        @Override
        protected void deleteSelectedItem() {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to delete this topic?", "Confirm Delete", 
                    JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    dbManager.deleteTopic(id);
                    refresh();
                    StudyPlannerApp.this.refreshAllPanels();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a topic to delete");
            }
        }
    } // End of TopicPanel class

    
    /**
     * SessionPanel (now extends AbstractCrudPanel)
     */
    class SessionPanel extends AbstractCrudPanel {

        public SessionPanel() {
            super("Study Sessions", "+ Log Session", UITheme.SECONDARY_COLOR);
        }

        @Override
        protected String[] getColumnNames() {
            return new String[]{"ID", "Topic", "Date", "Duration (hrs)", "Notes"};
        }

        @Override
        protected void refreshTableData() {
            for (Session session : dbManager.getAllSessions()) {
                tableModel.addRow(new Object[]{
                    session.getId(),
                    dbManager.getTopicNameById(session.getTopicId()),
                    session.getDate(),
                    session.getDuration(),
                    session.getNotes()
                });
            }
        }

        @Override
        protected void showAddDialog() {
            List<Topic> topics = dbManager.getAllTopics();
            if (topics.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please add topics first!");
                return;
            }
            
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Log Study Session", true);
            dialog.setLayout(new GridLayout(5, 2, 10, 10));
            dialog.setSize(400, 250);
            dialog.setLocationRelativeTo(this);
            
            JComboBox<String> topicBox = new JComboBox<>();
            for (Topic topic : topics) {
                topicBox.addItem(topic.getId() + " - " + topic.getTitle());
            }
            
            JTextField dateField = new JTextField(java.time.LocalDate.now().toString());
            JTextField durationField = new JTextField();
            JTextField notesField = new JTextField();
            
            dialog.add(new JLabel("Topic:"));
            dialog.add(topicBox);
            dialog.add(new JLabel("Date (YYYY-MM-DD):"));
            dialog.add(dateField);
            dialog.add(new JLabel("Duration (hours):"));
            dialog.add(durationField);
            dialog.add(new JLabel("Notes:"));
            dialog.add(notesField);
            
            JButton saveButton = new JButton("Log Session");
            saveButton.addActionListener(e -> {
                try {
                    String topicStr = (String) topicBox.getSelectedItem();
                    int topicId = Integer.parseInt(topicStr.split(" - ")[0]);
                    
                    dbManager.addSession(topicId, dateField.getText(), 
                                         Double.parseDouble(durationField.getText()), 
                                         notesField.getText());
                    refresh();
                    StudyPlannerApp.this.refreshAllPanels();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "Session logged successfully!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Please enter valid data: " + ex.getMessage());
                }
            });
            
            JButton cancelButton = new JButton("Cancel");
            cancelButton.addActionListener(e -> dialog.dispose());
            
            dialog.add(saveButton);
            dialog.add(cancelButton);
            dialog.setVisible(true);
        }

        @Override
        protected void deleteSelectedItem() {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                dbManager.deleteSession(id);
                refresh();
                StudyPlannerApp.this.refreshAllPanels();
            } else {
                JOptionPane.showMessageDialog(this, "Please select a session to delete");
            }
        }
    } // End of SessionPanel class

    
    /**
     * ReminderPanel (now extends AbstractCrudPanel)
     */
    class ReminderPanel extends AbstractCrudPanel {

        public ReminderPanel() {
            super("Reminders", "+ Add Reminder", UITheme.PRIMARY_COLOR);
        }

        @Override
        protected String[] getColumnNames() {
            return new String[]{"ID", "Title", "Date", "Time", "Description"};
        }

        @Override
        protected void refreshTableData() {
            for (Reminder reminder : dbManager.getAllReminders()) {
                tableModel.addRow(new Object[]{
                    reminder.getId(),
                    reminder.getTitle(),
                    reminder.getDate(),
                    reminder.getTime(),
                    reminder.getDescription()
                });
            }
        }

        @Override
        protected void showAddDialog() {
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Reminder", true);
            dialog.setLayout(new GridLayout(5, 2, 10, 10));
            dialog.setSize(400, 250);
            dialog.setLocationRelativeTo(this);
            
            JTextField titleField = new JTextField();
            JTextField dateField = new JTextField(java.time.LocalDate.now().toString());
            JTextField timeField = new JTextField("09:00");
            JTextField descField = new JTextField();
            
            dialog.add(new JLabel("Title:"));
            dialog.add(titleField);
            dialog.add(new JLabel("Date (YYYY-MM-DD):"));
            dialog.add(dateField);
            dialog.add(new JLabel("Time (HH:MM):"));
            dialog.add(timeField);
            dialog.add(new JLabel("Description:"));
            dialog.add(descField);
            
            JButton saveButton = new JButton("Create Reminder");
            saveButton.addActionListener(e -> {
                String title = titleField.getText();
                if (title.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please enter a title");
                    return;
                }
                dbManager.addReminder(title, dateField.getText(), timeField.getText(), descField.getText());
                refresh();
                dialog.dispose();
            });
            
            JButton cancelButton = new JButton("Cancel");
            cancelButton.addActionListener(e -> dialog.dispose());
            
            dialog.add(saveButton);
            dialog.add(cancelButton);
            dialog.setVisible(true);
        }

        @Override
        protected void deleteSelectedItem() {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                dbManager.deleteReminder(id);
                refresh();
            } else {
                JOptionPane.showMessageDialog(this, "Please select a reminder to delete");
            }
        }
    } // End of ReminderPanel class

    
    /**
     * ResourcePanel (now extends AbstractCrudPanel)
     */
    class ResourcePanel extends AbstractCrudPanel {

        public ResourcePanel() {
            super("Learning Resources", "+ Add Resource", UITheme.ACCENT_COLOR);
        }

        @Override
        protected String[] getColumnNames() {
            return new String[]{"ID", "Title", "Type", "URL", "Notes", "Completed"};
        }

        @Override
        protected void refreshTableData() {
            for (Resource resource : dbManager.getAllResources()) {
                tableModel.addRow(new Object[]{
                    resource.getId(),
                    resource.getTitle(),
                    resource.getType(),
                    resource.getUrl(),
                    resource.getNotes(),
                    resource.isCompleted() ? "✓" : ""
                });
            }
        }

        @Override
        protected void showAddDialog() {
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Resource", true);
            dialog.setLayout(new GridLayout(5, 2, 10, 10));
            dialog.setSize(400, 250);
            dialog.setLocationRelativeTo(this);
            
            JTextField titleField = new JTextField();
            JComboBox<String> typeBox = new JComboBox<>(new String[]{
                "Course", "Book", "Article", "Video", "Practice Problem", "Documentation"
            });
            JTextField urlField = new JTextField();
            JTextField notesField = new JTextField();
            
            dialog.add(new JLabel("Title:"));
            dialog.add(titleField);
            dialog.add(new JLabel("Type:"));
            dialog.add(typeBox);
            dialog.add(new JLabel("URL:"));
            dialog.add(urlField);
            dialog.add(new JLabel("Notes:"));
            dialog.add(notesField);
            
            JButton saveButton = new JButton("Add Resource");
            saveButton.addActionListener(e -> {
                String title = titleField.getText();
                if (title.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please enter a title");
                    return;
                }
                dbManager.addResource(title, (String) typeBox.getSelectedItem(), urlField.getText(), notesField.getText());
                refresh();
                dialog.dispose();
            });
            
            JButton cancelButton = new JButton("Cancel");
            cancelButton.addActionListener(e -> dialog.dispose());
            
            dialog.add(saveButton);
            dialog.add(cancelButton);
            dialog.setVisible(true);
        }

        @Override
        protected void deleteSelectedItem() {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                dbManager.deleteResource(id);
                refresh();
            } else {
                JOptionPane.showMessageDialog(this, "Please select a resource to delete");
            }
        }
        
        // Override the hook to add the "Toggle Complete" button
        @Override
        protected void addSouthButtons(JPanel panel) {
            JButton toggleButton = new JButton("Toggle Complete");
            toggleButton.addActionListener(e -> toggleSelectedResource());
            // Add at index 0 to place it *before* the delete button
            panel.add(toggleButton, 0); 
        }
        
        private void toggleSelectedResource() {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                dbManager.toggleResourceComplete(id);
                refresh();
            } else {
                JOptionPane.showMessageDialog(this, "Please select a resource");
            }
        }
    } // End of ResourcePanel class

    
    /**
     * AchievementPanel (shorter due to UITheme)
     */
    class AchievementPanel extends JPanel {
        private JPanel achievementsContainer;
        
        public AchievementPanel() {
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            setBackground(UITheme.APP_BACKGROUND);
            
            // Header
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(UITheme.PANEL_BACKGROUND);
            headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            JLabel titleLabel = new JLabel("Your Achievements");
            titleLabel.setFont(UITheme.TITLE_FONT);
            headerPanel.add(titleLabel, BorderLayout.WEST);
            add(headerPanel, BorderLayout.NORTH);
            
            // Achievements Container
            achievementsContainer = new JPanel();
            achievementsContainer.setLayout(new GridLayout(0, 3, 15, 15));
            achievementsContainer.setBackground(UITheme.APP_BACKGROUND);
            
            JScrollPane scrollPane = new JScrollPane(achievementsContainer);
            scrollPane.setBorder(null);
            add(scrollPane, BorderLayout.CENTER);
            
            refresh();
        }
        
        public void refresh() {
            achievementsContainer.removeAll();
            List<Map<String, String>> achievements = dbManager.getAllAchievements();
            
            if (achievements.isEmpty()) {
                // Display a message if no achievements
                JPanel emptyPanel = new JPanel();
                emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
                emptyPanel.setBackground(UITheme.PANEL_BACKGROUND);
                emptyPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
                
                JLabel icon = new JLabel("🏆", SwingConstants.CENTER);
                icon.setFont(new Font("Arial", Font.PLAIN, 64));
                icon.setAlignmentX(Component.CENTER_ALIGNMENT);
                
                JLabel message = new JLabel("Complete study sessions to earn achievements!");
                message.setFont(new Font("Arial", Font.PLAIN, 16));
                message.setForeground(Color.GRAY);
                message.setAlignmentX(Component.CENTER_ALIGNMENT);
                
                emptyPanel.add(icon);
                emptyPanel.add(Box.createVerticalStrut(20));
                emptyPanel.add(message);
                achievementsContainer.add(emptyPanel);
            } else {
                for (Map<String, String> achievement : achievements) {
                    achievementsContainer.add(createAchievementCard(achievement));
                }
            }
            achievementsContainer.revalidate();
            achievementsContainer.repaint();
        }
        
        private JPanel createAchievementCard(Map<String, String> achievement) {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setBackground(UITheme.ACHIEVEMENT_BG);
            panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.ACHIEVEMENT_BORDER, 2),
                BorderFactory.createEmptyBorder(20, 15, 20, 15)
            ));
            
            JLabel icon = new JLabel("🏆", SwingConstants.CENTER);
            icon.setFont(new Font("Arial", Font.PLAIN, 48));
            icon.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            JLabel title = new JLabel(achievement.get("title"), SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 16));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            JLabel topic = new JLabel(achievement.get("topic"), SwingConstants.CENTER);
            topic.setFont(new Font("Arial", Font.PLAIN, 14));
            topic.setForeground(Color.GRAY);
            topic.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            JLabel date = new JLabel(achievement.get("date"), SwingConstants.CENTER);
            date.setFont(new Font("Arial", Font.PLAIN, 12));
            date.setForeground(Color.GRAY);
            date.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            panel.add(icon);
            panel.add(Box.createVerticalStrut(10));
            panel.add(title);
            panel.add(Box.createVerticalStrut(5));
            panel.add(topic);
            panel.add(Box.createVerticalStrut(5));
            panel.add(date);
            
            return panel;
        }
    } // End of AchievementPanel class

} // End of the ONE public class StudyPlannerApp
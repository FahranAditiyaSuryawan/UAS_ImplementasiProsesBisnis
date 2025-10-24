import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*; // Import tambahan untuk database
// import DatabaseConnector; // Pastikan Anda meng-import kelas DatabaseConnector yang sudah dibuat
// import CaptureUtil; // Pastikan Anda meng-import kelas CaptureUtil yang sudah dibuat

public class MainFrame extends JFrame {
    // Komponen UI
    private JPanel mainPanel, formPanel, buttonPanel;
    private JTextField idField, nameField, emailField, bgColorField;
    private JButton saveButton, updateButton, deleteButton, clearButton, reportButton;
    private JTable studentTable;
    private DefaultTableModel tableModel;

    public MainFrame() {
        setTitle("Student Master Project");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Panel Utama dengan background
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.LIGHT_GRAY); // Warna default
        add(mainPanel);

        // Form Input
        formPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        formPanel.setOpaque(false); // Transparan agar background mainPanel terlihat
        idField = new JTextField();
        idField.setEditable(false);
        nameField = new JTextField();
        emailField = new JTextField();
        bgColorField = new JTextField("#FFFFFF"); // Berikan nilai default

        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Background Color (Hex):"));
        formPanel.add(bgColorField);

        mainPanel.add(formPanel, BorderLayout.NORTH);

        // Tabel untuk menampilkan data
        String[] columnNames = {"ID", "Name", "Email", "BG Color"};
        tableModel = new DefaultTableModel(columnNames, 0);
        studentTable = new JTable(tableModel);
        mainPanel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        // Tombol-tombol Aksi
        buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        saveButton = new JButton("Save New");
        updateButton = new JButton("Update Selected");
        deleteButton = new JButton("Delete Selected");
        clearButton = new JButton("Clear Form");
        reportButton = new JButton("Generate Report");

        buttonPanel.add(saveButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(reportButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // =============================================================
        // LOKASI PENAMBAHAN LOGIKA DAN PEMANGGILAN METHOD DI CONSTRUCTOR
        // =============================================================

        // Event Listener untuk tombol
        saveButton.addActionListener(e -> saveStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearForm());
        // reportButton.addActionListener(e -> generateReport()); // Uncomment jika Anda memiliki method ini

        // Event Listener untuk tabel (mengubah background saat baris dipilih)
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && studentTable.getSelectedRow() != -1) {
                int selectedRow = studentTable.getSelectedRow();
                idField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                nameField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                emailField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                String bgColorHex = tableModel.getValueAt(selectedRow, 3).toString();
                bgColorField.setText(bgColorHex);

                // Ubah warna background panel utama
                try {
                    mainPanel.setBackground(Color.decode(bgColorHex));
                } catch (NumberFormatException ex) {
                    mainPanel.setBackground(Color.LIGHT_GRAY); // Fallback
                }
            }
        });

        // Muat data saat aplikasi pertama kali dijalankan
        // INI ADALAH LOKASI PEMANGGILAN METHOD loadStudentData()
        loadStudentData();
        clearForm(); // Panggil juga clearForm() untuk memastikan form bersih saat awal
    } // Akhir dari constructor MainFrame()

    // =============================================================
    // DEFINISI SEMUA METHOD TAMBAHAN
    // =============================================================

    /** Method untuk memuat data dari DB ke tabel */
    private void loadStudentData() {
        tableModel.setRowCount(0); // Kosongkan tabel sebelum memuat
        String sql = "SELECT student_id, name, email, background_color FROM students";
        try (Connection conn = DatabaseConnector.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("student_id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                String bgColor = rs.getString("background_color");
                tableModel.addRow(new Object[]{id, name, email, bgColor});
            }
        } catch (SQLException e) {
            System.err.println("Gagal memuat data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Method untuk membersihkan form */
    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        bgColorField.setText("#FFFFFF");
        studentTable.clearSelection();
        mainPanel.setBackground(Color.LIGHT_GRAY); // Kembalikan ke warna default
    }

    /** Method untuk menyimpan data baru (Create) */
    private void saveStudent() {
        String sql = "INSERT INTO students (name, email, background_color) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nameField.getText());
            pstmt.setString(2, emailField.getText());
            pstmt.setString(3, bgColorField.getText());
            pstmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data saved successfully!");
            // CaptureUtil.takeScreenshot(this, "Create"); // Uncomment jika kelas ini ada
            loadStudentData();
            clearForm();
        } catch (SQLException e) {
            System.err.println("Gagal menyimpan data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Method untuk memperbarui data (Update) */
    private void updateStudent() {
        if (idField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a student to update.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql = "UPDATE students SET name = ?, email = ?, background_color = ? WHERE student_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nameField.getText());
            pstmt.setString(2, emailField.getText());
            pstmt.setString(3, bgColorField.getText());
            pstmt.setInt(4, Integer.parseInt(idField.getText()));
            pstmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data updated successfully!");
            // CaptureUtil.takeScreenshot(this, "Update"); // Uncomment jika kelas ini ada
            loadStudentData();
            clearForm();
        } catch (SQLException e) {
            System.err.println("Gagal memperbarui data: " + e.getMessage());
            e.printStackTrace();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID is not a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Method untuk menghapus data (Delete) */
    private void deleteStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete.");
            return;
        }

        // Ambil ID dari model tabel, bukan dari idField untuk menghindari error
        int studentId = (int) tableModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete ID " + studentId + "?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM students WHERE student_id = ?";
            try (Connection conn = DatabaseConnector.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, studentId);
                pstmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Data deleted successfully!");
                // CaptureUtil.takeScreenshot(this, "Delete"); // Uncomment jika kelas ini ada
                loadStudentData();
                clearForm();
            } catch (SQLException e) {
                System.err.println("Gagal menghapus data: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
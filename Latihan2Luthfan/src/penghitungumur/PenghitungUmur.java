package penghitungumur;

import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.awt.event.*;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeEvent;

public class PenghitungUmur extends JFrame {
    private JDateChooser dateChooser;
    private JTextField txtTahun;
    private JTextField txtBulan;
    private JTextField txtHari;
    private JTextField txtUlangTahun;
    private JTextArea txtPeristiwa;
    
    // Define colors and fonts
    private final Color BACKGROUND_COLOR = new Color(255, 192, 203); // Pink
    private final Color COMPONENT_COLOR = new Color(30, 144, 255);   // Blue
    private final Color TEXT_COLOR = Color.WHITE;                    // White text
    private final Font BOLD_FONT = new Font("Arial", Font.BOLD, 12); // Bold font
    
    public PenghitungUmur() {
        // Setup frame
        setTitle("Penghitung Umur");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Panel utama dengan GridBagLayout
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Komponen untuk tanggal lahir
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel lblTanggalLahir = new JLabel("Tanggal Lahir:");
        lblTanggalLahir.setForeground(COMPONENT_COLOR);
        lblTanggalLahir.setFont(BOLD_FONT);
        mainPanel.add(lblTanggalLahir, gbc);
        
        gbc.gridx = 1;
        dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("dd-MM-yyyy");
        dateChooser.setBackground(BACKGROUND_COLOR);
        dateChooser.setFont(BOLD_FONT);
        mainPanel.add(dateChooser, gbc);
        
        // Tombol Hitung
        gbc.gridx = 1;
        gbc.gridy = 1;
        JButton btnHitung = new JButton("Hitung Umur");
        btnHitung.setBackground(COMPONENT_COLOR);
        btnHitung.setForeground(TEXT_COLOR);
        btnHitung.setFocusPainted(false);
        btnHitung.setFont(BOLD_FONT);
        mainPanel.add(btnHitung, gbc);
        
        // Panel untuk hasil perhitungan
        JPanel hasilPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        hasilPanel.setBackground(BACKGROUND_COLOR);
        hasilPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(COMPONENT_COLOR),
            "Umur Anda",
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            BOLD_FONT,
            COMPONENT_COLOR
        ));
        
        // Labels dan TextFields untuk hasil
        JLabel[] labels = {
            new JLabel("Tahun:"),
            new JLabel("Bulan:"),
            new JLabel("Hari:")
        };
        JTextField[] textFields = {
            txtTahun = new JTextField(),
            txtBulan = new JTextField(),
            txtHari = new JTextField()
        };
        
        for (int i = 0; i < labels.length; i++) {
            labels[i].setForeground(COMPONENT_COLOR);
            labels[i].setFont(BOLD_FONT);
            hasilPanel.add(labels[i]);
            
            textFields[i].setEditable(false);
            textFields[i].setBackground(Color.WHITE);
            textFields[i].setForeground(COMPONENT_COLOR);
            textFields[i].setFont(BOLD_FONT);
            hasilPanel.add(textFields[i]);
        }
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        mainPanel.add(hasilPanel, gbc);
        
        // Panel untuk ulang tahun berikutnya
        gbc.gridy = 3;
        JPanel ulangTahunPanel = new JPanel(new BorderLayout(5, 5));
        ulangTahunPanel.setBackground(BACKGROUND_COLOR);
        ulangTahunPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(COMPONENT_COLOR),
            "Ulang Tahun Berikutnya",
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            BOLD_FONT,
            COMPONENT_COLOR
        ));
        txtUlangTahun = new JTextField();
        txtUlangTahun.setEditable(false);
        txtUlangTahun.setBackground(Color.WHITE);
        txtUlangTahun.setForeground(COMPONENT_COLOR);
        txtUlangTahun.setFont(BOLD_FONT);
        ulangTahunPanel.add(txtUlangTahun, BorderLayout.CENTER);
        mainPanel.add(ulangTahunPanel, gbc);
        
        // Panel untuk peristiwa penting
        gbc.gridy = 4;
        JPanel peristiwaPanel = new JPanel(new BorderLayout(5, 5));
        peristiwaPanel.setBackground(BACKGROUND_COLOR);
        peristiwaPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(COMPONENT_COLOR),
            "Peristiwa Penting pada Tanggal Lahir Anda",
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            BOLD_FONT,
            COMPONENT_COLOR
        ));
        txtPeristiwa = new JTextArea(4, 20);
        txtPeristiwa.setEditable(false);
        txtPeristiwa.setLineWrap(true);
        txtPeristiwa.setWrapStyleWord(true);
        txtPeristiwa.setBackground(Color.WHITE);
        txtPeristiwa.setForeground(COMPONENT_COLOR);
        txtPeristiwa.setFont(BOLD_FONT);
        JScrollPane scrollPane = new JScrollPane(txtPeristiwa);
        scrollPane.getViewport().setBackground(Color.WHITE);
        peristiwaPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(peristiwaPanel, gbc);
        
        // Menambahkan panel utama ke frame
        add(mainPanel);
        
        // Event Listener untuk tombol Hitung
        btnHitung.addActionListener(e -> hitungUmur());
        
        // PropertyChangeListener untuk JDateChooser
        dateChooser.addPropertyChangeListener("date", evt -> {
            if (evt.getNewValue() != null) {
                hitungUmur();
            }
        });
    }
    
    private void hitungUmur() {
        try {
            Date birthDate = dateChooser.getDate();
            if (birthDate == null) {
                JOptionPane.showMessageDialog(this,
                    "Silakan pilih tanggal lahir!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            LocalDate tanggalLahir = birthDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
            LocalDate sekarang = LocalDate.now();
            
            Period period = Period.between(tanggalLahir, sekarang);
            
            txtTahun.setText(String.valueOf(period.getYears()));
            txtBulan.setText(String.valueOf(period.getMonths()));
            txtHari.setText(String.valueOf(period.getDays()));
            
            LocalDate ulangTahunBerikutnya = tanggalLahir
                .withYear(sekarang.getYear());
            if (ulangTahunBerikutnya.isBefore(sekarang) || ulangTahunBerikutnya.isEqual(sekarang)) {
                ulangTahunBerikutnya = ulangTahunBerikutnya.plusYears(1);
            }
            long hariKeUlangTahun = ChronoUnit.DAYS.between(sekarang, ulangTahunBerikutnya);
            txtUlangTahun.setText(String.format("%d hari lagi menuju ulang tahun ke-%d",
                hariKeUlangTahun, period.getYears() + 1));
            
            tampilkanPeristiwa(tanggalLahir);
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Terjadi kesalahan dalam perhitungan: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void tampilkanPeristiwa(LocalDate tanggalLahir) {
        StringBuilder peristiwa = new StringBuilder();
        peristiwa.append("Pada tahun ").append(tanggalLahir.getYear()).append(":\n");
        
        if (tanggalLahir.getYear() >= 1945 && tanggalLahir.getYear() <= 1949) {
            peristiwa.append("- Masa Revolusi Kemerdekaan Indonesia\n");
        }
        if (tanggalLahir.getYear() >= 1966 && tanggalLahir.getYear() <= 1998) {
            peristiwa.append("- Era Orde Baru di Indonesia\n");
        }
        if (tanggalLahir.getYear() >= 1999) {
            peristiwa.append("- Era Reformasi Indonesia\n");
        }
        
        txtPeristiwa.setText(peristiwa.toString());
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new PenghitungUmur().setVisible(true);
        });
    }
}
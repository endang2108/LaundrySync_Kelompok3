package view;

import controller.LayananController;
import controller.TransaksiController;
import websocket.WebSocketClient;
import com.google.gson.JsonParser;
import java.awt.*;
import javax.swing.*;

public class MainFrame extends JFrame {

    private JPanel contentPanel;

    // WebSocket Client
    private WebSocketClient webSocketClient;

    // View yang sedang aktif
    private LayananView layananView;
    private TransaksiView transaksiView;

    // Controller layanan
    private LayananController layananController;
    private TransaksiController transaksiController;

    private final Color navy = new Color(20, 45, 78);
    private final Color blue = new Color(37, 99, 235);
    private final Color background = new Color(241, 245, 249);

    public MainFrame() {

        setTitle("LaundrySync - Sistem Manajemen Laundry");
        setSize(1100, 650);
        setMinimumSize(new Dimension(850, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setBackground(navy);
        sidebar.setPreferredSize(new Dimension(220, 0));

        sidebar.setLayout(
            new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        sidebar.setBorder(
            BorderFactory.createEmptyBorder(25, 15, 20, 15)
        );

        JLabel logo = new JLabel("LaundrySync");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 25));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(10));

        JLabel subtitle = new JLabel("MANAGEMENT SYSTEM");
        subtitle.setForeground(new Color(180, 200, 225));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 11));

        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(40));

        JButton dashboard = menuButton("Dashboard");
        JButton layanan = menuButton("Manajemen Layanan");
        JButton transaksi = menuButton("Manajemen Transaksi");

        sidebar.add(dashboard);
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(layanan);
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(transaksi);
        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("LaundrySync 2026");
        footer.setForeground(Color.LIGHT_GRAY);
        sidebar.add(footer);

        add(sidebar, BorderLayout.WEST);

        // Panel utama
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(background);

        add(contentPanel, BorderLayout.CENTER);

        dashboard.addActionListener(e ->
            showPage(
                "Dashboard",
                "Selamat datang di LaundrySync"
            )
        );

        layanan.addActionListener(e ->
            showPage(
                "Manajemen Layanan",
                "Modul 3 - Manajemen Layanan Laundry"
            )
        );

        transaksi.addActionListener(e ->
            showPage(
                "Manajemen Transaksi",
                "Modul 4 - Manajemen Transaksi Laundry"
            )
        );

        showPage(
            "Dashboard",
            "Selamat datang di LaundrySync"
        );

        // Menghubungkan aplikasi ke WebSocket Server
        setupWebSocket();
    }

    // Koneksi WebSocket
    private void setupWebSocket() {

        webSocketClient = new WebSocketClient(message -> {

            try {

                String type = JsonParser.parseString(message)
                    .getAsJsonObject()
                    .get("type")
                    .getAsString();

                if ("layanan_updated".equals(type)) {

                    System.out.println(
                        "Real-time: Data layanan diperbarui"
                    );

                    // Refresh langsung melalui controller
                    if (layananController != null) {
                        layananController.loadData();
                    }
                }

                if ("transaksi_updated".equals(type)) {

                    System.out.println(
                        "Real-time: Data transaksi diperbarui"
                    );

                    if (transaksiController != null) {
                        transaksiController.loadData();
                    }
                }

            } catch (Exception e) {

                System.out.println(
                    "Notifikasi tidak valid: " + e.getMessage()
                );
            }
        });

        webSocketClient.connect();
    }

    private JButton menuButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(blue);
        button.setForeground(Color.WHITE);

        button.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 45)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setHorizontalAlignment(
            SwingConstants.LEFT
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private void showPage(String title, String description) {

        contentPanel.removeAll();

        // Reset halaman dan controller aktif
        layananView = null;
        transaksiView = null;
        layananController = null;
        transaksiController = null;
        
        JPanel header = new JPanel();
        header.setBackground(Color.WHITE);
        header.setLayout(new BorderLayout());

        header.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel heading = new JLabel(title);

        heading.setFont(
            new Font("SansSerif", Font.BOLD, 25)
        );

        heading.setForeground(navy);

        header.add(heading, BorderLayout.CENTER);

        JLabel admin = new JLabel("Administrator");

        header.add(admin, BorderLayout.EAST);

        contentPanel.add(header, BorderLayout.NORTH);

        if (title.equals("Manajemen Layanan")) {

            layananView = new LayananView();

            layananController =
                new LayananController(layananView);

            contentPanel.add(
                layananView,
                BorderLayout.CENTER
            );

        } else if (title.equals("Manajemen Transaksi")) {

            transaksiView = new TransaksiView();

            transaksiController =
                new TransaksiController(transaksiView);

            contentPanel.add(
                transaksiView,
                BorderLayout.CENTER
            );

        } else {

            JLabel label = new JLabel(
                description,
                SwingConstants.CENTER
            );

            label.setFont(
                new Font("SansSerif", Font.PLAIN, 20)
            );

            label.setForeground(navy);

            contentPanel.add(
                label,
                BorderLayout.CENTER
            );
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }
}
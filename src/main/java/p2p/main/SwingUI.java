package p2p.main;

import network.*;
import util.*;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SwingUI extends JFrame {
    private final DiscoveryListener listener;
    private final FileServer server;
    private final Path storageDir;
    private final String deviceName;

    private JList<String> peersList;
    private DefaultListModel<String> peersModel;
    private JList<String> filesList;
    private DefaultListModel<String> filesModel;
    private JList<String> searchResultsList;
    private DefaultListModel<String> searchResultsModel;
    private JTextArea statusArea;
    private JButton uploadBtn, downloadBtn, refreshBtn, refreshFilesBtn;
    private JButton searchBtn, clearSearchBtn;
    private JTextField searchField;
    private JLabel storageLabel, deviceLabel;
    private String selectedPeerName = null;
    private String selectedPeerIP = null;
    private int selectedPeerPort = 0;
    private Map<String, DiscoveryListener.PeerInfo> searchResultDevices = new HashMap<>();

    public SwingUI(String deviceName, Path storageDir, int tcpPort, int udpPort) throws Exception {
        this.deviceName = deviceName;
        this.storageDir = storageDir;
        this.listener = new DiscoveryListener(udpPort);
        this.server = new FileServer(tcpPort, storageDir);

        setTitle("Mini-Xender - P2P File Sharing | Device: " + deviceName);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(true);

        // Header Panel
        JPanel headerPanel = createHeaderPanel();

        // Main Content Panel
        JPanel mainPanel = createMainPanel();

        // Footer Panel
        JPanel footerPanel = createFooterPanel();

        // Add panels to frame
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        // Start server and broadcaster threads
        startNetworkServices(deviceName, tcpPort, udpPort);

        // Start periodic peer updates
        startPeerUpdateThread();
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        headerPanel.setBackground(new Color(240, 240, 240));
        headerPanel.setBorder(BorderFactory.createTitledBorder("Device Information"));

        deviceLabel = new JLabel("📱 Device: " + deviceName);
        deviceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        headerPanel.add(deviceLabel);

        storageLabel = new JLabel("💾 Storage: " + storageDir.toAbsolutePath());
        storageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        headerPanel.add(storageLabel);

        return headerPanel;
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Search Section (Top)
        JPanel searchPanel = createSearchPanel();

        // Peers Section
        JPanel peersPanel = createPeersPanel();

        // Files Section
        JPanel filesPanel = createFilesPanel();

        // Control Section
        JPanel controlPanel = createControlPanel();

        // Status Section
        JPanel statusPanel = createStatusPanel();

        // Left-Center area with peers and files
        JPanel leftCenterPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        leftCenterPanel.add(peersPanel);
        leftCenterPanel.add(filesPanel);

        // Top area with search results
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(searchPanel, BorderLayout.NORTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(leftCenterPanel, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.EAST);
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBorder(new TitledBorder("🔍 Search Files"));

        // Search input and buttons
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        
        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 12));
        searchField.addActionListener(e -> performSearch());

        searchBtn = new JButton("🔍 Search");
        searchBtn.setFont(new Font("Arial", Font.BOLD, 12));
        searchBtn.setBackground(new Color(156, 39, 176));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.addActionListener(e -> performSearch());

        clearSearchBtn = new JButton("✕ Clear");
        clearSearchBtn.setFont(new Font("Arial", Font.PLAIN, 11));
        clearSearchBtn.addActionListener(e -> clearSearch());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        buttonPanel.add(searchBtn);
        buttonPanel.add(clearSearchBtn);

        inputPanel.add(searchField, BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.EAST);

        // Search results
        searchResultsModel = new DefaultListModel<>();
        searchResultsList = new JList<>(searchResultsModel);
        searchResultsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        searchResultsList.setFont(new Font("Monospaced", Font.PLAIN, 10));
        searchResultsList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && searchResultsList.getSelectedIndex() != -1) {
                handleSearchResultSelection();
            }
        });

        JScrollPane scrollPane = new JScrollPane(searchResultsList);
        scrollPane.setPreferredSize(new Dimension(800, 80));

        searchPanel.add(inputPanel, BorderLayout.NORTH);
        searchPanel.add(scrollPane, BorderLayout.CENTER);

        return searchPanel;
    }

    private void performSearch() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a filename to search for.", "Empty Search", JOptionPane.WARNING_MESSAGE);
            return;
        }

        searchResultsModel.clear();
        searchResultDevices.clear();
        appendStatus("🔍 Searching for: \"" + searchTerm + "\" on all devices...");

        final String finalSearchTerm = searchTerm;
        new Thread(() -> {
            try {
                Map<String, DiscoveryListener.PeerInfo> peers = listener.getPeersSnapshot();
                final int[] found = {0};
                final int[] searched = {0};

                for (Map.Entry<String, DiscoveryListener.PeerInfo> entry : peers.entrySet()) {
                    DiscoveryListener.PeerInfo peer = entry.getValue();
                    searched[0]++;

                    try {
                        List<FileClient.FileInfo> files = FileClient.searchFiles(peer.ip, peer.port, finalSearchTerm);
                        
                        if (!files.isEmpty()) {
                            for (FileClient.FileInfo file : files) {
                                String resultText = peer.name + " (" + peer.ip + ":" + peer.port + ") - " + file.toString();
                                searchResultsModel.addElement(resultText);
                                searchResultDevices.put(resultText, peer);
                                found[0]++;
                            }
                        }
                    } catch (Exception e) {
                        // Peer might be offline, continue searching others
                    }
                }

                SwingUtilities.invokeLater(() -> {
                    if (found[0] == 0) {
                        searchResultsModel.addElement("(No results found on any device)");
                        appendStatus("❌ File \"" + finalSearchTerm + "\" not found on any device. Searched " + searched[0] + " device(s).");
                    } else {
                        appendStatus("✅ Found \"" + finalSearchTerm + "\" on " + found[0] + " file(s) across " + getPeerCountWithResults() + " device(s).");
                    }
                });
            } catch (Exception e) {
                appendStatus("❌ Search error: " + e.getMessage());
            }
        }).start();
    }

    private int getPeerCountWithResults() {
        return (int) searchResultDevices.values().stream().distinct().count();
    }

    private void handleSearchResultSelection() {
        String selected = searchResultsList.getSelectedValue();
        if (selected != null && searchResultDevices.containsKey(selected)) {
            DiscoveryListener.PeerInfo peer = searchResultDevices.get(selected);
            
            // Extract filename from result text
            String[] parts = selected.split(" - ");
            if (parts.length > 1) {
                String fileInfo = parts[1];
                String filename = fileInfo.substring(0, fileInfo.lastIndexOf(" ("));
                
                // Show download dialog
                int result = JOptionPane.showConfirmDialog(
                    this,
                    "Download \"" + filename + "\" from " + peer.name + "?",
                    "Confirm Download",
                    JOptionPane.YES_NO_OPTION
                );
                
                if (result == JOptionPane.YES_OPTION) {
                    downloadFileFromPeer(peer.name, filename);
                }
            }
        }
    }

    private void clearSearch() {
        searchField.setText("");
        searchResultsModel.clear();
        searchResultDevices.clear();
        appendStatus("🗑️ Search cleared.");
    }

    private JPanel createPeersPanel() {
        JPanel peersPanel = new JPanel(new BorderLayout());
        peersPanel.setBorder(new TitledBorder("Online Peers"));

        peersModel = new DefaultListModel<>();
        peersList = new JList<>(peersModel);
        peersList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        peersList.setFont(new Font("Monospaced", Font.PLAIN, 11));
        
        // Add listener to load files when a peer is selected
        peersList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && peersList.getSelectedIndex() != -1) {
                String selected = peersList.getSelectedValue();
                loadPeerInfo(selected);
                loadRemoteFiles();
            }
        });

        JScrollPane scrollPane = new JScrollPane(peersList);
        scrollPane.setPreferredSize(new Dimension(250, 300));

        refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.addActionListener(e -> updatePeersList());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.add(refreshBtn);

        peersPanel.add(scrollPane, BorderLayout.CENTER);
        peersPanel.add(btnPanel, BorderLayout.SOUTH);

        return peersPanel;
    }

    private JPanel createFilesPanel() {
        JPanel filesPanel = new JPanel(new BorderLayout());
        filesPanel.setBorder(new TitledBorder("Remote Files"));

        filesModel = new DefaultListModel<>();
        filesList = new JList<>(filesModel);
        filesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        filesList.setFont(new Font("Monospaced", Font.PLAIN, 11));

        JScrollPane scrollPane = new JScrollPane(filesList);
        scrollPane.setPreferredSize(new Dimension(250, 300));

        refreshFilesBtn = new JButton("🔄 Refresh Files");
        refreshFilesBtn.addActionListener(e -> loadRemoteFiles());
        refreshFilesBtn.setEnabled(false);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.add(refreshFilesBtn);

        filesPanel.add(scrollPane, BorderLayout.CENTER);
        filesPanel.add(btnPanel, BorderLayout.SOUTH);

        return filesPanel;
    }

    private void loadPeerInfo(String selected) {
        if (selected == null || selected.equals("(No peers found)")) {
            selectedPeerName = null;
            selectedPeerIP = null;
            selectedPeerPort = 0;
            refreshFilesBtn.setEnabled(false);
            filesModel.clear();
            return;
        }
        
        // Extract peer name and address from "DeviceName (IP:Port)"
        int idx = selected.lastIndexOf(" (");
        if (idx > 0) {
            selectedPeerName = selected.substring(0, idx);
            String address = selected.substring(idx + 2, selected.length() - 1);
            String[] parts = address.split(":");
            selectedPeerIP = parts[0];
            selectedPeerPort = Integer.parseInt(parts[1]);
            refreshFilesBtn.setEnabled(true);
        }
    }

    private void loadRemoteFiles() {
        if (selectedPeerIP == null || selectedPeerPort == 0) {
            appendStatus("❌ No peer selected.");
            return;
        }

        refreshFilesBtn.setEnabled(false);
        new Thread(() -> {
            try {
                appendStatus("📋 Fetching files from " + selectedPeerName + "...");
                var fileList = FileClient.listFiles(selectedPeerIP, selectedPeerPort);
                
                SwingUtilities.invokeLater(() -> {
                    filesModel.clear();
                    if (fileList.isEmpty()) {
                        filesModel.addElement("(No files available)");
                    } else {
                        for (FileClient.FileInfo file : fileList) {
                            filesModel.addElement(file.toString());
                        }
                    }
                    refreshFilesBtn.setEnabled(true);
                    appendStatus("✅ Files loaded from " + selectedPeerName);
                });
            } catch (Exception e) {
                appendStatus("❌ Failed to load files: " + e.getMessage());
                SwingUtilities.invokeLater(() -> refreshFilesBtn.setEnabled(true));
            }
        }).start();
    }

    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new GridLayout(8, 1, 10, 10));
        controlPanel.setBorder(new TitledBorder("Actions"));

        uploadBtn = new JButton("📤 Upload File/Folder");
        uploadBtn.setFont(new Font("Arial", Font.BOLD, 12));
        uploadBtn.setBackground(new Color(76, 175, 80));
        uploadBtn.setForeground(Color.WHITE);
        uploadBtn.addActionListener(e -> handleUpload());

        downloadBtn = new JButton("📥 Download File");
        downloadBtn.setFont(new Font("Arial", Font.BOLD, 12));
        downloadBtn.setBackground(new Color(33, 150, 243));
        downloadBtn.setForeground(Color.WHITE);
        downloadBtn.addActionListener(e -> handleDownload());

        JButton downloadSelectedBtn = new JButton("⬇️ Download Selected");
        downloadSelectedBtn.setFont(new Font("Arial", Font.BOLD, 12));
        downloadSelectedBtn.setBackground(new Color(255, 152, 0));
        downloadSelectedBtn.setForeground(Color.WHITE);
        downloadSelectedBtn.addActionListener(e -> handleDownloadSelected());

        JButton openStorageBtn = new JButton("📂 Open Storage Folder");
        openStorageBtn.setFont(new Font("Arial", Font.PLAIN, 11));
        openStorageBtn.addActionListener(e -> openStorageFolder());

        JButton settingsBtn = new JButton("⚙️ Settings");
        settingsBtn.setFont(new Font("Arial", Font.PLAIN, 11));
        settingsBtn.addActionListener(e -> showSettings());

        JButton clearStatusBtn = new JButton("🗑️ Clear Status");
        clearStatusBtn.setFont(new Font("Arial", Font.PLAIN, 11));
        clearStatusBtn.addActionListener(e -> statusArea.setText(""));

        JButton exitBtn = new JButton("❌ Exit");
        exitBtn.setFont(new Font("Arial", Font.BOLD, 11));
        exitBtn.setForeground(Color.RED);
        exitBtn.addActionListener(e -> System.exit(0));

        controlPanel.add(uploadBtn);
        controlPanel.add(downloadBtn);
        controlPanel.add(downloadSelectedBtn);
        controlPanel.add(openStorageBtn);
        controlPanel.add(settingsBtn);
        controlPanel.add(clearStatusBtn);
        controlPanel.add(new JLabel());
        controlPanel.add(exitBtn);

        return controlPanel;
    }

    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(new TitledBorder("Status & Logs"));

        statusArea = new JTextArea();
        statusArea.setEditable(false);
        statusArea.setFont(new Font("Monospaced", Font.PLAIN, 10));
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(statusArea);
        scrollPane.setPreferredSize(new Dimension(800, 150));

        statusPanel.add(scrollPane, BorderLayout.CENTER);

        appendStatus("✅ Mini-Xender started successfully!");
        appendStatus("🎯 Searching for peers...");

        return statusPanel;
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(new Color(240, 240, 240));
        footerPanel.setBorder(BorderFactory.createTitledBorder(""));

        JLabel infoLabel = new JLabel("Mini-Xender - P2P File Sharing Application | Java Swing UI");
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        footerPanel.add(infoLabel);

        return footerPanel;
    }

    private void handleUpload() {
        if (peersList.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Please select a peer to upload to.", "No Peer Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selectedPeer = peersList.getSelectedValue();
        String peerName = selectedPeer.split(" \\(")[0];

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        fileChooser.setDialogTitle("Select File or Folder to Upload");

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            Path source = fileChooser.getSelectedFile().toPath();
            uploadFileToPeer(peerName, source);
        }
    }

    private void uploadFileToPeer(String targetPeerName, Path source) {
        new Thread(() -> {
            try {
                Map<String, DiscoveryListener.PeerInfo> peers = listener.getPeersSnapshot();
                DiscoveryListener.PeerInfo targetPeer = null;

                for (DiscoveryListener.PeerInfo p : peers.values()) {
                    if (p.name.equalsIgnoreCase(targetPeerName)) {
                        targetPeer = p;
                        break;
                    }
                }

                if (targetPeer == null) {
                    appendStatus("❌ Peer not found: " + targetPeerName);
                    return;
                }

                appendStatus("📤 Uploading to " + targetPeerName + "...");

                if (Files.isDirectory(source)) {
                    appendStatus("📦 Folder detected. Compressing...");
                    Path zipFile = Paths.get(source.getFileName().toString() + ".zip");
                    ZipUtil.zip(source, zipFile);

                    boolean ok = FileClient.upload(targetPeer.ip, targetPeer.port, zipFile);
                    Files.deleteIfExists(zipFile);

                    if (ok) {
                        appendStatus("✅ Folder uploaded successfully: " + source.getFileName());
                    } else {
                        appendStatus("❌ Upload failed.");
                    }
                } else {
                    boolean ok = FileClient.upload(targetPeer.ip, targetPeer.port, source);
                    if (ok) {
                        appendStatus("✅ File uploaded successfully: " + source.getFileName());
                    } else {
                        appendStatus("❌ Upload failed.");
                    }
                }
            } catch (Exception e) {
                appendStatus("❌ Upload error: " + e.getMessage());
            }
        }).start();
    }

    private void handleDownload() {
        if (peersList.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Please select a peer to download from.", "No Peer Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selectedPeer = peersList.getSelectedValue();
        String peerName = selectedPeer.split(" \\(")[0];

        String filename = JOptionPane.showInputDialog(this, "Enter filename to download:", "");
        if (filename != null && !filename.isEmpty()) {
            downloadFileFromPeer(peerName, filename);
        }
    }

    private void downloadFileFromPeer(String sourcePeerName, String filename) {
        new Thread(() -> {
            try {
                Map<String, DiscoveryListener.PeerInfo> peers = listener.getPeersSnapshot();
                DiscoveryListener.PeerInfo sourcePeer = null;

                for (DiscoveryListener.PeerInfo p : peers.values()) {
                    if (p.name.equalsIgnoreCase(sourcePeerName)) {
                        sourcePeer = p;
                        break;
                    }
                }

                if (sourcePeer == null) {
                    appendStatus("❌ Peer not found: " + sourcePeerName);
                    return;
                }

                appendStatus("📥 Downloading from " + sourcePeerName + "...");

                boolean ok = FileClient.download(sourcePeer.ip, sourcePeer.port, filename, storageDir);
                if (ok) {
                    appendStatus("✅ File downloaded successfully: " + filename);
                } else {
                    appendStatus("❌ Download failed.");
                }
            } catch (Exception e) {
                appendStatus("❌ Download error: " + e.getMessage());
            }
        }).start();
    }

    private void handleDownloadSelected() {
        if (filesList.getSelectedIndex() == -1 || selectedPeerIP == null) {
            JOptionPane.showMessageDialog(this, "Please select a file from the remote file list.", "No File Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selected = filesList.getSelectedValue();
        if (selected == null || selected.equals("(No files available)")) {
            JOptionPane.showMessageDialog(this, "Please select a valid file.", "Invalid Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Extract filename from "filename (size)"
        int idx = selected.lastIndexOf(" (");
        String filename = idx > 0 ? selected.substring(0, idx) : selected;

        downloadFileFromPeer(selectedPeerName, filename);
    }

    private void openStorageFolder() {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(storageDir.toFile());
            } else {
                appendStatus("❌ Desktop operations not supported on this system.");
            }
        } catch (IOException e) {
            appendStatus("❌ Cannot open storage folder: " + e.getMessage());
        }
    }

    private void showSettings() {
        JDialog settingsDialog = new JDialog(this, "Settings", true);
        settingsDialog.setSize(400, 300);
        settingsDialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel deviceNameLabel = new JLabel("Device Name:");
        JTextField deviceNameField = new JTextField(deviceName);
        deviceNameField.setEditable(false);

        JLabel storageDirLabel = new JLabel("Storage Directory:");
        JTextField storageDirField = new JTextField(storageDir.toAbsolutePath().toString());
        storageDirField.setEditable(false);

        JLabel info1 = new JLabel("Application Settings");
        JLabel info2 = new JLabel("");

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> settingsDialog.dispose());

        panel.add(info1);
        panel.add(info2);
        panel.add(deviceNameLabel);
        panel.add(deviceNameField);
        panel.add(storageDirLabel);
        panel.add(storageDirField);
        panel.add(new JLabel(""));
        panel.add(closeBtn);

        settingsDialog.add(panel);
        settingsDialog.setVisible(true);
    }

    private void updatePeersList() {
        SwingUtilities.invokeLater(() -> {
            Map<String, DiscoveryListener.PeerInfo> peers = listener.getPeersSnapshot();
            peersModel.clear();

            if (peers.isEmpty()) {
                peersModel.addElement("(No peers found)");
            } else {
                for (DiscoveryListener.PeerInfo p : peers.values()) {
                    peersModel.addElement(p.name + " (" + p.ip + ":" + p.port + ")");
                }
            }
        });
    }

    private void startPeerUpdateThread() {
        Thread updateThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(2000); // Update every 2 seconds
                    updatePeersList();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        updateThread.setDaemon(true);
        updateThread.start();
    }

    private void startNetworkServices(String deviceName, int tcpPort, int udpPort) throws IOException {
        // Start broadcaster
        new Thread(new DiscoveryBroadcaster(deviceName, tcpPort, udpPort, 3000)).start();

        // Start listener
        new Thread(listener).start();

        // Start server
        new Thread(() -> {
            try {
                server.start();
            } catch (Exception e) {
                appendStatus("❌ Server error: " + e.getMessage());
            }
        }).start();

        appendStatus("🚀 Network services started!");
    }

    private synchronized void appendStatus(String message) {
        SwingUtilities.invokeLater(() -> {
            statusArea.append(message + "\n");
            // Auto-scroll to bottom
            statusArea.setCaretPosition(statusArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) throws Exception {
        String deviceName = args.length > 0 ? args[0] : java.net.InetAddress.getLocalHost().getHostName();
        Path storageDir = Paths.get(args.length > 1 ? args[1] : "storage");
        int tcpPort = args.length > 2 ? Integer.parseInt(args[2]) : 9000;
        int udpPort = args.length > 3 ? Integer.parseInt(args[3]) : 8888;

        // Create storage directory
        if (!Files.exists(storageDir)) {
            Files.createDirectories(storageDir);
        }

        // Create and show UI
        SwingUtilities.invokeLater(() -> {
            try {
                SwingUI frame = new SwingUI(deviceName, storageDir, tcpPort, udpPort);
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error: " + e.getMessage(), "Startup Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

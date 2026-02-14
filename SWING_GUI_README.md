# Mini-Xender Swing GUI

A beautiful graphical user interface for the Mini-Xender P2P file sharing application built with Java Swing.

## Features

### 📱 Device Information Panel
- Displays your device name
- Shows storage directory location
- Real-time status updates

### 🔍 Peer Discovery
- Automatic peer detection and listing
- Live updates showing all online devices
- IP address and port information for each peer
- Manual refresh button for immediate updates

### 📤 File Upload
- Browse and select files or folders to upload
- Automatic folder compression (ZIP format)
- Upload progress and status feedback
- One-click upload to any discovered peer

### 📥 File Download
- Download files from any discovered peer
- Simple filename input dialog
- Downloaded files saved to storage directory
- Real-time download status

### 📂 Storage Management
- Quick access to storage folder
- One-click folder opening in system explorer
- View downloaded files directly from the interface

### ⚙️ Settings
- View application configuration
- Device name and storage directory info
- Settings dialog for future customization

### 📊 Status & Logs
- Real-time status messages
- Upload/download progress
- Error notifications
- Clear logs button for a fresh view

## Installation & Usage

### Prerequisites
- Java 8 or higher
- Direct compilation with `javac` (no special build system needed)

### Running the Swing GUI

#### On Linux/Mac:
```bash
chmod +x run-swing.sh
./run-swing.sh [deviceName] [storageDir] [tcpPort] [udpPort]
```

#### On Windows:
```cmd
run-swing.bat [deviceName] [storageDir] [tcpPort] [udpPort]
```

#### Or directly with Java:
```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out p2p.main.SwingUI [deviceName] [storageDir] [tcpPort] [udpPort]
```

### Default Parameters (if not specified)
- **deviceName**: Your computer's hostname
- **storageDir**: `./storage`
- **tcpPort**: `9000`
- **udpPort**: `8888`

### Example:
```bash
./run-swing.sh "MyDevice" "/home/user/p2p-storage" 9000 8888
```

## How to Use

### 1. **View Online Peers**
   - The peer list updates automatically every 2 seconds
   - Click "🔄 Refresh" to manually update the list
   - Peers are displayed as: `DeviceName (IP:Port)`

### 2. **Upload a File or Folder**
   - Select a peer from the list
   - Click "📤 Upload File/Folder"
   - Browse and select the file or folder
   - Folders are automatically compressed before upload
   - Check the status area for upload progress

### 3. **Download a File**
   - Select a peer from the list
   - Click "📥 Download File"
   - Enter the filename to download
   - Files are saved to your storage directory
   - Check the status area for download progress

### 4. **View Downloaded Files**
   - Click "📂 Open Storage Folder"
   - Your system file explorer opens to the storage directory

### 5. **Access Settings**
   - Click "⚙️ Settings" to view configuration details
   - Shows device name and storage location

### 6. **Clear Logs**
   - Click "🗑️ Clear Status" to clear the status area
   - Useful for keeping logs organized

### 7. **Exit Application**
   - Click "❌ Exit" to close the application
   - Server continues running until process ends

## UI Components Overview

```
┌─────────────────────────────────────────────────────┐
│  📱 Device: MyDevice  💾 Storage: /home/user/storage │  ← Header
├───────────────────┬──────────────────┬──────────────┤
│  Online Peers     │   Actions       │                │
│ ───────────────   │ ──────────────── │                │
│ Device1 (IP:Port) │ 📤 Upload       │                │
│ Device2 (IP:Port) │ 📥 Download     │                │
│ Device3 (IP:Port) │ 📂 Open Storage │  Status & Logs │
│                   │ ⚙️ Settings     │                │
│ [🔄 Refresh]      │ 🗑️ Clear Status │                │
│                   │ ❌ Exit         │                │
├───────────────────┼──────────────────┼──────────────┤
│             Status Bar - Mini-Xender              │
└─────────────────────────────────────────────────────┘
```

## Network Configuration

- **UDP Port**: Used for peer discovery (broadcasts)
- **TCP Port**: Used for file transfer
- **Broadcast**: Automatic every 3 seconds
- **Peer Update**: Every 2 seconds in UI

## File Types Supported

- **Files**: Any file type (max limited by network/storage)
- **Folders**: Automatically compressed to ZIP
- **ZIP Files**: Can upload/download pre-compressed files

## Error Handling

- **Peer not found**: Device went offline or wrong name
- **Network errors**: Check connectivity and firewall
- **Storage issues**: Ensure storage directory exists and is writable
- **File access**: Check file permissions

## Performance Tips

1. Use localhost for testing multiple devices
2. Adjust refresh rate by modifying sleep interval in code
3. Close unused windows to reduce memory usage
4. Use compression for large folders

## Troubleshooting

### No peers appear
- Check network connectivity
- Ensure UDP port 8888 is not blocked by firewall
- Try clicking "🔄 Refresh"

### Upload/Download fails
- Verify peer is still online
- Check file path and permissions
- Ensure storage directory is writable

### Port already in use
- Change TCP/UDP ports when launching
- Stop other instances on same machine

## Architecture

```
SwingUI (Main GUI Class)
├── Header Panel (Device Info)
├── Main Panel
│   ├── Peers Panel (List & Refresh)
│   ├── Control Panel (Buttons)
│   └── Status Panel (Logs)
└── Footer Panel (Info)

Background Threads:
├── DiscoveryBroadcaster (UDP broadcasts every 3s)
├── DiscoveryListener (UDP receives peer info)
├── FileServer (TCP server for file transfers)
└── Peer Update Thread (GUI updates every 2s)
```

## Source Code

- **SwingUI.java**: Main GUI application
- Created: [Your Date Here]
- Compatible with existing P2P network components

## License

Same as Mini-Xender project

## Notes

- All threads run as daemon threads or are managed properly
- GUI remains responsive during network operations
- Status updates are thread-safe with SwingUtilities.invokeLater()
- Peer list updates automatically without blocking UI

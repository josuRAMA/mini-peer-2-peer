# File Browser & Remote File Browsing - Update Guide

## 🆕 New Feature: Browse and Download from Remote Devices

Your Mini-Xender Swing GUI has been enhanced with powerful file browsing capabilities! You can now:

✅ **See online peers** (already existed)  
✅ **Browse files on remote devices** (NEW!)  
✅ **View file sizes** (NEW!)  
✅ **Download files by clicking them** (NEW!)  

---

## 🎯 How to Use the New Features

### 1. **Start the Application**
```bash
./run-swing.sh "MyDevice" "storage" 9001 8889
```

### 2. **View Online Peers**
The **Online Peers** panel on the left shows all available devices:
```
- Device1 (192.168.1.100:9001)
- Device2 (192.168.1.101:9001)
```

### 3. **Browse Remote Files** (NEW!)
When you **click on a peer**, the **Remote Files** panel automatically loads:
- Shows all files available on that device
- Displays file sizes in human-readable format
- Auto-refreshes when you switch peers
- Shows "(No files available)" if the device has no files

### 4. **Download Selected File** (NEW!)
**Either:**
- Select a file and click **⬇️ Download Selected** (quickest!)
- Or manually enter filename with **📥 Download File**

---

## 📋 Interface Layout

```
┌─────────────────────────────────────────────────────┐
│  📱 Device: MyDevice  💾 Storage: /home/user/storage │
├──────────────────┬──────────────────┬──────────────┤
│  Online Peers    │  Remote Files    │   Actions    │
│ ──────────────── │ ──────────────── │ ──────────── │
│ Device1 (IP:Po) │ file1.pdf (2MB) │ 📤 Upload   │
│ Device2 (IP:Po) │ doc.txt (50KB)  │ 📥 Download │
│ Device3 (IP:Po) │ image.png (3MB) │ ⬇️ Selected │
│                 │                  │ 📂 Storage  │
│ [🔄 Refresh]    │ [🔄 Refresh]    │ ⚙️ Settings │
│                 │                  │ 🗑️ Clear    │
│                 │                  │ ❌ Exit     │
├──────────────────┴──────────────────┴──────────────┤
│  Status & Logs:                                     │
│  ✅ Mini-Xender started successfully!              │
│  📋 Fetching files from Device1...                 │
│  ✅ Files loaded from Device1                      │
└─────────────────────────────────────────────────────┘
```

---

## 🆕 New Panels & Buttons

### Remote Files Panel (Center)
- **Shows:**
  - List of all files on the selected peer
  - File size for each file
  - "(No files available)" if empty

- **Actions:**
  - Click a file to select it
  - Click **🔄 Refresh Files** to update the list
  - Auto-updates when you select a different peer

### Download Selected Button (NEW!)
```
⬇️ Download Selected
```
- **What it does:** Downloads the file you selected in the Remote Files list
- **Why use it:** Faster than typing the filename manually
- **How:** Select a file → Click button → Done!
- **Where it goes:** Your storage directory (📂 Open Storage Folder to view)

---

## 💡 Step-by-Step Example

### Scenario: Download a presentation from your laptop

**Steps:**
1. Open Swing GUI on desktop PC
2. See "Laptop (192.168.1.50:9001)" in Online Peers
3. **Click on "Laptop"** → Remote Files panel shows:
   ```
   presentation.pptx (4.5 MB)
   document.pdf (2.1 MB)
   photo.jpg (856 KB)
   ```
4. **Click on "presentation.pptx (4.5 MB)"** to select it
5. **Click ⬇️ Download Selected**
6. Status shows: "📥 Downloading from Laptop..."
7. Status shows: "✅ File downloaded successfully: presentation.pptx"
8. File appears in your storage folder!

---

## 🔧 How It Works (Technical Details)

### New Network Protocol

**LIST Command:**
- Client sends: `"LIST"`
- Server responds with:
  - Number of files
  - For each file: name + size
  - No file transfer, just metadata

**File Download:**
- Select from list with proper filename
- Same as manual download
- Ensures case-sensitive filename matching

### New Classes & Methods

**FileServer.java:**
```java
handleList(DataOutputStream out, String peer)
  ↓
Lists all files in storage directory
```

**FileClient.java:**
```java
FileClient.listFiles(String host, int port)
  ↓
Returns List<FileInfo>
  ↓
FileInfo class with: name, size, getSizeFormatted()
```

**SwingUI.java:**
```java
loadRemoteFiles()
  ↓
Fetches via FileClient.listFiles()
  ↓
Updates filesPanel with FileInfo
  ↓
User selects & clicks Download Selected
  ↓
handleDownloadSelected() extracts filename
  ↓
Calls downloadFileFromPeer()
```

---

## 📊 File Size Format

Files are displayed with human-readable sizes:

| Size Range | Format |
|-----------|--------|
| < 1 KB | `123 B` (bytes) |
| < 1 MB | `456.78 KB` |
| < 1 GB | `12.34 MB` |
| ≥ 1 GB | `1.23 GB` |

**Examples:**
```
file1.txt (512 B)
video.mp4 (145.23 MB)
archive.zip (2.5 GB)
document.pdf (256 KB)
```

---

## 🎨 UI Features

### Auto-Refresh
- **Remote Files updates automatically** when you select a new peer
- **Manual refresh** available via 🔄 button
- **No refresh needed** for downloads - just select and click!

### Smart Selection
- **Radio-style selection** in both panels
- Select peer → files load automatically
- Select file → ready to download

### Status Updates
All operations logged in Status & Logs:
- "📋 Fetching files from Device..."
- "✅ Files loaded from Device"
- "📥 Downloading from Device..."
- "✅ File downloaded successfully"
- "❌ Failed to load files: [error message]"

---

## 🚀 Quick Reference

| Task | Steps |
|------|-------|
| **See files on a peer** | 1. Look at Online Peers<br>2. Click a device<br>3. Remote Files panel updates |
| **Download a file** | 1. Select peer<br>2. Select file<br>3. Click ⬇️ Download Selected |
| **Find a specific file** | 1. Select peer<br>2. Look in Remote Files list<br>3. Files auto-update if peer changes |
| **Check download complete** | 1. Click 📂 Open Storage Folder<br>2. File should appear there |
| **Refresh file list** | 1. Click 🔄 Refresh Files<br>2. Or select different peer |

---

## ⚠️ Important Notes

### File Naming
- **Case-sensitive** on Linux/Mac
- **Case-insensitive** on Windows
- Use exact filename from the list for downloads

### Network Protocol
- Uses **TCP** for file transfer (same as before)
- Uses **separate connection** for file listing
- Fast and lightweight - just metadata, no files

### Limitations
- Only shows **files**, not folders
- Cannot rename or modify files via GUI
- File sizes shown are exact, not rounded

---

## 🐛 Troubleshooting

| Problem | Solution |
|---------|----------|
| Remote Files panel empty | Device might have no files, or<br>Try clicking 🔄 Refresh Files |
| "Failed to load files" error | Peer might be offline<br>Check network connection<br>Try clicking Refresh Peers first |
| Download fails | File might have been deleted<br>Try Refresh Files<br>Check filename spelling (case-sensitive) |
| Remote Files not updating | Try clicking 🔄 Refresh Files<br>Or select different peer then back |
| Slow file listing | Network lag - normal for slow connections |

---

## 🎓 What's Different from Before

### Old Way (Still Works)
```
1. Select peer
2. Click "📥 Download File"
3. Type filename manually
4. Click OK
5. Download starts
```

### New Way (Faster!)
```
1. Select peer (files load automatically!)
2. See list of available files
3. Click on file you want
4. Click "⬇️ Download Selected"
5. Download starts
```

**Benefit:** No more guessing filenames! See what's available before downloading.

---

## 🔐 Security Notes

- **File listing is plain-text** (no encryption)
- **Same security as file transfer** (uses TCP)
- **No authentication** (LAN assumed trusted)
- Consider using VPN for remote networks

---

## 📝 Version Info

- **Update Version:** 2.0
- **New Features:** File browsing, remote file listing
- **Compatibility:** Works with existing file sharing code
- **Tested On:** Java 8+

---

## 🎉 Enjoy!

You now have a complete P2P file sharing system with:
- ✅ Peer discovery
- ✅ File upload/download
- ✅ **Automatic file browsing** (NEW!)
- ✅ Easy file selection (NEW!)
- ✅ Real-time status updates

Happy file sharing! 🚀

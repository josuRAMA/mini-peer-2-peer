# 📚 Mini-Xender Complete Documentation Index

## Project Overview

**Mini-Xender** is a peer-to-peer (P2P) file sharing application built with Java. It allows devices on the same network to discover each other, browse files, upload/download, and **search globally for files**.

---

## 🆕 Latest Update: Global File Search (v2.1)

**NEW FEATURES:**
- 🔍 Search for files across ALL devices simultaneously
- 📋 See which devices have a specific file
- ⬇️ One-click download from search results

---

## 📖 User Documentation

### Quick Start Guides
1. [SWING_QUICKSTART.md](SWING_QUICKSTART.md) - Get GUI running in 2 minutes
2. [SEARCH_QUICK_START.md](SEARCH_QUICK_START.md) - Search feature overview

### Feature Guides
1. [SWING_GUI_README.md](SWING_GUI_README.md) - Complete GUI documentation
2. [FILE_BROWSER_UPDATE.md](FILE_BROWSER_UPDATE.md) - File browsing feature
3. [FILE_BROWSER_VISUAL_GUIDE.md](FILE_BROWSER_VISUAL_GUIDE.md) - UI layout & visuals
4. [SEARCH_FEATURE_GUIDE.md](SEARCH_FEATURE_GUIDE.md) - Global search guide
5. [CONSOLE_VS_GUI.md](CONSOLE_VS_GUI.md) - Compare console vs GUI

### Release Notes
- [FILE_BROWSER_CHANGES.md](FILE_BROWSER_CHANGES.md) - File browser release
- [SEARCH_IMPLEMENTATION_SUMMARY.md](SEARCH_IMPLEMENTATION_SUMMARY.md) - Search release

---

## 🔧 Technical Documentation

### Architecture & Design
- [SEARCH_TECHNICAL_DOCS.md](SEARCH_TECHNICAL_DOCS.md) - Deep technical dive
- Protocol specifications
- Class documentation
- Performance analysis

### Source Code Files

#### Network Layer (`network/` package)
- **FileServer.java** - TCP server for file transfers & search
- **FileClient.java** - TCP client with upload, download, search
- **DiscoveryBroadcaster.java** - UDP broadcaster for peer discovery
- **DiscoveryListener.java** - UDP listener for peer detection

#### UI Layer (`p2p/main/` package)
- **SwingUI.java** - Main graphical interface (with search!)
- **Main.java** - Console-based interface (original)

#### Utilities (`util/` package)
- **ZipUtil.java** - Folder compression utilities

---

## 🚀 Getting Started

### Installation
```bash
cd /home/rama/Downloads/p2p
```

### Compilation
```bash
javac -d out $(find src/main/java -name "*.java")
```

### Running GUI
```bash
java -cp out p2p.main.SwingUI "MyDevice" "storage" 9001 8889
# Or: ./run-swing.sh
```

### Running Console
```bash
java -cp out p2p.main.Main "MyDevice" "storage" 9000 8888
# Or: ./run.sh
```

---

## 📋 Features by Version

### Version 2.1 (Current - Global Search)
- ✅ Peer discovery (UDP broadcast)
- ✅ File upload/download
- ✅ Individual device file browsing
- ✅ **Global file search** ← NEW
- ✅ **One-click search download** ← NEW
- ✅ Real-time status logging
- ✅ Full Swing GUI

### Version 2.0 (File Browser)
- ✅ Peer discovery
- ✅ File upload/download
- ✅ Individual device browsing (LIST command)
- ✅ File size display
- ✅ Swing GUI

### Version 1.0 (Original)
- ✅ Peer discovery
- ✅ File upload/download
- ✅ Console interface

---

## 🎯 Common Tasks

### Search for Files
```markdown
See: SEARCH_QUICK_START.md
1. Type filename in search field
2. Press ENTER
3. Click result → Download
```

### Upload Files
```markdown
1. Select a peer from "Online Peers"
2. Click "📤 Upload File/Folder"
3. Choose file/folder
4. Done! Auto-compresses folders
```

### Download Files
```markdown
Option A (Recommended):
1. Select peer
2. Select file from "Remote Files"
3. Click "⬇️ Download Selected"

Option B (Manual):
1. Click "📥 Download File"
2. Type filename
3. Click OK
```

### Search Across All Devices
```markdown
1. Type filename in search box
2. Press ENTER
3. See all matches with device names
4. Click match to download
```

### Browse Single Device
```markdown
1. Click device in "Online Peers"
2. Files appear in "Remote Files"
3. Select and download
```

---

## 🔐 Security Considerations

- **LAN-based:** Designed for trusted local networks
- **No encryption:** Uses plain text protocols
- **No authentication:** Assumes network is trusted
- **For remote:** Use VPN to secure connections

---

## 📊 Network Protocol

### Commands

| Command | Purpose | Parties |
|---------|---------|---------|
| UPLOAD | Send file to server | Client ↔ Server |
| DOWNLOAD | Retrieve file from server | Client ↔ Server |
| LIST | Get all files on server | Client ↔ Server |
| SEARCH | Find files matching pattern | Client ↔ Server |

### Discovery (UDP)

```
Broadcaster: Sends device info every 3 seconds
Listener: Receives and collects peer info
Port: 8888 (default)
```

### Transfer (TCP)

```
Port: 9000 (default) or custom
Protocol: Custom binary (see docs)
Chunk size: 64KB buffers
Checksums: SHA-256 for verification
```

---

## 🎨 UI Components

### Swing GUI Panels
- **Header Panel:** Device info
- **Search Panel:** File search box + results (NEW!)
- **Peers Panel:** Online devices list
- **Files Panel:** Remote files on selected device
- **Actions Panel:** Upload, download, settings
- **Status Panel:** Real-time logs

### Panel Interactions
```
Search → Find files → Select device → Select file → Download
Select Peer → Files load → Select file → Download
Manual input → Download by filename
```

---

## 📈 Performance

### Fast Search
- **Speed:** < 1 second typical (LAN)
- **Devices:** Searches all simultaneously
- **Scaling:** Linear with device count

### Efficient Transfer
- **Speed:** Network-limited (not CPU)
- **Local LAN:** 100+ Mbps typical
- **Optimization:** 64KB chunking

### Responsive UI
- **Non-blocking:** Background threads
- **Async search:** Updates while live
- **EDT-safe:** All UI updates properly scheduled

---

## 🐛 Troubleshooting

### No Peers Appear
```
Problem: Peer discovery not working
Solution:
1. Check network connectivity
2. Verify UDP port 8888 is open
3. Run on same network/subnet
4. Click Refresh button
```

### Search Returns Nothing
```
Problem: File not found
Solutions:
1. File doesn't exist on any device
2. Search term too specific
3. File on offline device
4. Check status for error messages
```

### Download Fails
```
Problem: Transfer error
Solutions:
1. Peer went offline
2. File was deleted
3. Network problem
4. Try again or search again
```

### Port Already in Use
```
Problem: Can't start application
Solution:
Run with different ports:
./run-swing.sh "Device" "storage" 9001 8889
```

---

## 💻 System Requirements

- **Java:** 8 or higher
- **OS:** Linux, Windows, Mac
- **Network:** Local network (LAN) or VPN
- **Display:** For GUI (or headless for console)
- **Memory:** 100MB+

---

## 📦 Project Structure

```
/home/rama/Downloads/p2p/
├── src/main/java/
│   ├── p2p/
│   │   ├── main/
│   │   │   ├── Main.java (console)
│   │   │   └── SwingUI.java (GUI)
│   │   └── network/
│   │       ├── DiscoveryBroadcaster.java
│   │       ├── DiscoveryListener.java
│   │       ├── FileServer.java (+ SEARCH)
│   │       └── FileClient.java (+ SEARCH)
│   └── util/
│       └── ZipUtil.java
├── out/ (compiled classes)
├── storage/ (default file storage)
├── run.sh (console launcher)
├── run-swing.sh (GUI launcher)
├── run-swing.bat (Windows GUI launcher)
└── *.md (documentation)
```

---

## 🆕 What's New in v2.1

### Search Feature
- Type filename → See all matches across all devices
- Show device name, IP, port, file size
- One-click download from results
- Case-insensitive substring matching
- Parallel device searching (fast!)

### New Protocol Command
- `SEARCH` command in TCP protocol
- Same efficiency as file listing
- Minimal network overhead

### Documentation
- SEARCH_QUICK_START.md - Quick reference
- SEARCH_FEATURE_GUIDE.md - Complete guide
- SEARCH_TECHNICAL_DOCS.md - Technical details
- SEARCH_IMPLEMENTATION_SUMMARY.md - Release notes

---

## 📚 Reading Order (Recommended)

1. **Start Here:** SEARCH_QUICK_START.md (5 min)
2. **How to Use:** SEARCH_FEATURE_GUIDE.md (15 min)
3. **Advanced:** SEARCH_TECHNICAL_DOCS.md (30 min)
4. **Reference:** Keep all .md files handy

---

## 🎓 Learning Paths

### For Users
```
SEARCH_QUICK_START.md
    ↓
SEARCH_FEATURE_GUIDE.md
    ↓
FILE_BROWSER_VISUAL_GUIDE.md
    ↓
SWING_GUI_README.md
```

### For Developers
```
SEARCH_TECHNICAL_DOCS.md
    ↓
Source code (network/*.java)
    ↓
CONSOLE_VS_GUI.md
    ↓
Modify and extend!
```

### For Architects
```
SEARCH_IMPLEMENTATION_SUMMARY.md
    ↓
Protocol specs in SEARCH_TECHNICAL_DOCS.md
    ↓
Design patterns in source code
    ↓
Performance notes
```

---

## ✅ Feature Checklist

### Search Feature
- [x] Search across all devices
- [x] Case-insensitive matching
- [x] Show device info with results
- [x] Display file sizes
- [x] One-click download
- [x] Parallel searching
- [x] Responsive UI
- [x] Status messages

### File Browser
- [x] List files on device
- [x] Show file sizes
- [x] Auto-update on peer select
- [x] Manual refresh button
- [x] Download selected file

### File Transfer
- [x] Upload files
- [x] Download files  
- [x] Upload folders (auto-zip)
- [x] Download with verification
- [x] Progress feedback

### Peer Discovery
- [x] UDP broadcast discovery
- [x] Auto peer detection
- [x] Real-time updates
- [x] Manual refresh

### GUI
- [x] Modern Swing interface
- [x] Responsive design
- [x] Status logging
- [x] Settings panel
- [x] File browser integration
- [x] Search integration

---

## 🔗 Quick Links

| Document | Purpose | Time |
|----------|---------|------|
| SEARCH_QUICK_START.md | 1-minute overview | 1 min |
| SEARCH_FEATURE_GUIDE.md | Complete guide | 15 min |
| SEARCH_TECHNICAL_DOCS.md | Technical deep dive | 30 min |
| FILE_BROWSER_VISUAL_GUIDE.md | UI reference | 10 min |
| SWING_GUI_README.md | Full GUI docs | 20 min |
| CONSOLE_VS_GUI.md | Which to use | 5 min |

---

## 🚀 Next Steps

1. **Try it:** `./run-swing.sh`
2. **Search:** Type filename
3. **Download:** Click result
4. **Share:** Use with friends/family
5. **Extend:** Modify source as needed

---

## 📞 Support

### Self-Help
1. Check Status panel in GUI
2. Review relevant .md file
3. Check troubleshooting section
4. Examine source code

### Common Issues
- See: Troubleshooting section
- See: SEARCH_TECHNICAL_DOCS.md
- Check: Error messages in Status

---

## 🎉 Enjoy!

You now have a complete, feature-rich P2P file sharing system with:
- Global file search
- Easy file browsing
- One-click downloads
- Automatic peer discovery
- Modern GUI

**Happy file sharing! 🚀**

---

## 📝 Document Versions

As of February 14, 2026:
- Mini-Xender v2.1
- Search Feature v1.0
- GUI v2.0
- Protocol v2.1

---

**Last Updated:** February 14, 2026  
**Version:** 2.1  
**Status:** Production Ready ✅

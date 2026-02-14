# Quick Start Guide - Mini-Xender Swing GUI

## 🚀 Get Started in 2 Minutes

### Step 1: Compile the Project
```bash
./run-swing.sh
```

The script automatically compiles and runs the application. No separate compilation needed!

### Step 2: Start Using

1. **See your peers** - The list updates automatically
2. **Send files** - Select a peer and click "Upload File/Folder"
3. **Get files** - Select a peer and click "Download File"

---

## 📋 Key Shortcuts

| Action | Button | Keyboard |
|--------|--------|----------|
| Upload | 📤 Upload File/Folder | Select peer + Click |
| Download | 📥 Download File | Select peer + Click |
| Refresh | 🔄 Refresh | Manual refresh |
| Open Storage | 📂 Open Storage Folder | - |
| Settings | ⚙️ Settings | - |
| Clear Logs | 🗑️ Clear Status | - |
| Exit | ❌ Exit | Ctrl+Q or Close Window |

---

## 🎯 Common Tasks

### Upload a File
1. Select a peer from the "Online Peers" list
2. Click "📤 Upload File/Folder"
3. Choose your file
4. Done! Status shows upload progress

### Upload a Folder
1. Same as above, but select a **folder**
2. The app automatically compresses it to ZIP
3. Uploads the ZIP file
4. Check status for completion

### Download a File
1. Select the peer with the file
2. Click "📥 Download File"
3. Type the filename (e.g., `document.pdf`)
4. Done! File appears in storage folder

### Access Your Downloads
1. Click "📂 Open Storage Folder"
2. Your system file explorer opens
3. All downloaded files are here

---

## ⚙️ Configuration

### Change Port Numbers
```bash
# Custom ports: TCP=9001, UDP=8889
./run-swing.sh "MyDevice" "storage" 9001 8889
```

### Change Storage Folder
```bash
# Store files in /var/p2p-files
./run-swing.sh "MyDevice" "/var/p2p-files" 9000 8888
```

### Change Device Name
```bash
# Use custom name instead of hostname
./run-swing.sh "Desktop-PC" "storage" 9000 8888
```

---

## 🔍 Understanding the Window

### Top (Header)
- Shows your device name
- Shows where files are stored

### Left (Peers)
- List of all online devices
- 🔄 Refresh button to update manually

### Middle (Actions)
- All action buttons stacked
- Most used: Upload & Download

### Bottom (Status)
- Real-time logs of everything
- 🗑️ Clear button to clean up logs

---

## 💡 Tips

✅ **Best Practices**
- Keep devices on same network for reliable discovery
- Give meaningful device names (e.g., "Laptop", "Desktop")
- Check status logs for any errors

❌ **Common Issues**
- "No peers found?" → Check network, click Refresh
- Upload fails? → Verify peer is online, file exists
- Port in use? → Use different port numbers

---

## 🆘 Troubleshooting

| Problem | Solution |
|---------|----------|
| Peers not showing | Click Refresh, check network |
| Can't upload | Select a peer first |
| Upload slow | Check network speed |
| File not found | Check filename exactly |
| Port error | Use different port numbers |

---

## 📞 Support

For detailed info, see **SWING_GUI_README.md**

Enjoy sharing files! 🎉

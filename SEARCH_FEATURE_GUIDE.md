# 🔍 File Search Feature - Complete Guide

## Overview

Your Mini-Xender application now has **global file search** capabilities! Type a filename and instantly see which devices have that file.

---

## ✨ New Feature: Search Across All Devices

### What Can You Do?

1. **Search by filename** - Type a filename (or part of it)
2. **See all matches** - Find which devices have that file
3. **View file sizes** - See size of each matching file
4. **One-click download** - Download directly from search results

---

## 🎯 How to Use

### Step 1: Type a Filename
```
Search Field: "presentation" ← Type here
```

### Step 2: Click Search (or Press Enter)
```
Button: 🔍 Search
or
Just press ENTER key
```

### Step 3: View Results
```
Search Results show:
  Device1 (192.168.1.100:9001) - presentation.pptx (4.5 MB)
  Device2 (192.168.1.101:9001) - presentation_v2.pptx (3.2 MB)
  Laptop (192.168.1.50:9001) - my_presentation.pdf (2.1 MB)
```

### Step 4: Download from Results
```
1. Click on a result
2. Dialog asks: "Download file from device?"
3. Click YES
4. File downloads!
```

---

## 📋 Search Features

### Case-Insensitive Search
- Search for "PRESENTATION"
- Search for "presentation" 
- Both find "Presentation.pptx" 🎯

### Partial Matching
- Search "pdf" finds:
  - report.pdf
  - document.pdf
  - presentation.pdf
  - any_file.pdf
  
### Real-Time Status Updates
```
Status shows:
  🔍 Searching for: "video" on all devices...
  ✅ Found "video" on 3 file(s) across 2 device(s).
```

### Search Across All Connected Devices
- Automatically searches **every peer** on the network
- Devices that are offline are skipped (no error)
- Results only show devices with matching files

---

## 🎨 UI Layout

```
┌──────────────────────────────────────────────────────────────┐
│                       Mini-Xender v2.1                       │
├──────────────────────────────────────────────────────────────┤
│  📱 Device: MyDevice    💾 Storage: /home/user/storage        │
├──────────────────────────────────────────────────────────────┤
│ 🔍 Search Files                                              │
│ ┌───────────────────────────────────────────┬──────────────┐ │
│ │ [Type filename: "presentation"_________] │ 🔍   ✕ Clear│ │
│ ├───────────────────────────────────────────────────────── │ │
│ │ Device1 (192.168.1.100:9001) - presentation.pptx (4MB)  │ │
│ │ Device2 (192.168.1.101:9001) - presentation_v2.pptx     │ │
│ │ Laptop (192.168.1.50:9001) - my_presentation.pdf        │ │
│ └───────────────────────────────────────────────────────── │ │
├──────────────────────────────────────────────────────────────┤
│  Online Peers          │  Remote Files        │  Actions    │
│  ─────────────────────────────────────────────────────────  │
│  Device1               │  file1.pdf (2MB)    │ 📤 Upload   │
│  Device2               │  file2.txt (50KB)   │ 📥 Download │
│  Laptop 🔍            │  image.png (3.2MB)  │ ⬇️ Selected │
│  [🔄 Refresh]         │  [🔄 Refresh]       │ 📂 Storage  │
├──────────────────────────────────────────────────────────────┤
│  Status Logs           │ (more available below)              │
│  ✅ Search found 3 matching files                            │
└──────────────────────────────────────────────────────────────┘
```

---

## 💡 Usage Examples

### Example 1: Find All Videos
```
Search: "video"

Results:
  ✓ Device1 - video1.mp4 (450 MB)
  ✓ Device2 - video_tutorial.mp4 (280 MB)
  ✓ Device3 - family_video.avi (1.2 GB)
  
Status: Found "video" on 3 file(s) across 3 device(s)
```

### Example 2: Find Specific Document
```
Search: "resume.pdf"

Results:
  ✓ Desktop - resume.pdf (125 KB)
  ✓ Laptop - resume.pdf (125 KB)
  
Status: Found "resume.pdf" on 2 file(s) across 2 device(s)
```

### Example 3: Search That Finds Nothing
```
Search: "unknown_file.xyz"

Results:
  (No results found on any device)
  
Status: ❌ File not found. Searched 5 device(s)
```

### Example 4: Quick Download from Search
```
1. Search: "presentation"
2. See results: "Device1 - presentation.pptx (4.5 MB)"
3. Click on it
4. "Download from Device1?" → Click YES
5. File downloads immediately!
```

---

## 🔧 How It Works (Technical Details)

### New SEARCH Command

**Client sends:**
```
"SEARCH"
"presentation" ← search term (case-insensitive)
```

**Server responds:**
```
5 ← number of matching files
"presentation.pptx" ← filename 1
4500000 ← file size 1
"presentation_v2.pptx"
3200000
[... more files ...]
```

### Search Algorithm

1. **User types search term** (e.g., "pdf")
2. **UI sends SEARCH command to ALL peers**
3. **Each peer searches locally** (lowercase matching)
4. **Receives results per device**
5. **Combines all results** in UI
6. **Displays with device info** (name, IP, port)

### Code Changes

**FileServer.java:**
```java
handleSearch(in, out, peer)
  ↓
Reads search pattern
  ↓
Lists all files matching (case-insensitive)
  ↓
Sends count + filename+size pairs
```

**FileClient.java:**
```java
searchFiles(host, port, pattern)
  ↓
Sends SEARCH command
  ↓
Receives matching files
  ↓
Returns List<FileInfo>
```

**SwingUI.java:**
```java
performSearch()
  ↓
Searches all online peers
  ↓
Collects results
  ↓
Displays in results panel
  ↓
One-click download on selection
```

---

## 🎓 Advanced Features

### Parallel Search
- Searches multiple devices **simultaneously**
- Fast results even with many peers
- Doesn't block UI during search

### Device Information
Results show complete device details:
```
Device1 (192.168.1.100:9001) - file.pdf (2 MB)
↑       ↑                    ↑             ↑
Name    IP       Port        Filename      Size
```

### Search State Management
- Search results persist until new search
- Click "✕ Clear" to reset
- Select different result for direct download

### Smart Status Messages

| Situation | Message |
|-----------|---------|
| Search succeeds | ✅ Found "X" on Y file(s) across Z device(s) |
| No results | ❌ File not found. Searched N device(s) |
| Search in progress | 🔍 Searching for: "X" on all devices... |
| Error occurred | ❌ Search error: [message] |

---

## 📊 Performance

### Search Speed
- Typical search: < 1 second (LAN)
- Multiple devices: Still very fast (parallel)
- Large device list: Seamless

### Network Usage
- Minimal - just sends search pattern + receives metadata
- No file content transferred (just names and sizes)
- Same efficiency as file listing

### UI Responsiveness
- Main window stays responsive
- Search runs in background thread
- Can browse while searching

---

## ⚠️ Important Notes

### Search Behavior
- **Case-insensitive** - Find files regardless of case
- **Partial match** - "pdf" finds "document.pdf", "form.pdf", etc.
- **Exact display** - Results show actual filename
- **File-only** - Searches files only, not folder names

### Limitations
- Cannot search **within file content** (metadata only)
- Cannot search by **modification date** or **type**
- Cannot use **wildcards** or **regex** (simple substring match)
- Cannot search **root permissions** areas

### Network Requirements
- All devices must be **reachable** on LAN
- Offline devices are **skipped** (no timeout)
- Search is **fast** due to metadata-only approach

---

## 🐛 Troubleshooting

| Problem | Solution |
|---------|----------|
| Search returns no results | File might not exist on any device |
| Wrong results appearing | Search is case-insensitive, adjust search term |
| Search takes too long | Network lag - wait or reduce peer count |
| Can't download from result | File was deleted, try again |
| Search field empty? | Click search box first, then type |

---

## 🚀 Workflow Examples

### Workflow 1: Find and Download
```
1. Need a file: "tax_document"
2. Type in search field
3. Press Enter or click Search
4. See results: "Main PC (X.X.X.X) - tax_2024.pdf"
5. Click result
6. Confirm download
7. Done! File appears in storage
```

### Workflow 2: Multiple Versions
```
1. Search: "report"
2. See: report_v1.doc, report_v2.doc, report_final.doc
3. Compare sizes: v2 is 50MB, v1 is 40MB
4. Download the version you need
5. Check others later if needed
```

### Workflow 3: Quick Browse
```
1. Curious what documents are available?
2. Search: "doc"
3. Scroll through results
4. See all Word documents on all devices
5. No need to open device by device!
```

---

## 💾 Storage Tips

### Organizing Downloads
After search download, files go to storage folder:
```
storage/
├── presentation.pptx
├── report.pdf
├── video.mp4
└── ...
```

### Naming Conflicts
If you download same filename twice:
```
- First: presentation.pptx
- Second: presentation.pptx (from Device 2)
```
The newer file replaces the old one. Consider:
1. Rename before re-downloading
2. Use different storage locations
3. Check modification dates

---

## 🔐 Security Notes

- Search queries are **plain text** (no encryption)
- Match results are **metadata only** (file names, sizes)
- No authentication (LAN assumed trusted)
- Same security model as file browsing

---

## 📈 What's New in This Version

| Feature | Status |
|---------|--------|
| Peer discovery | ✅ Existing |
| File browsing | ✅ Existing |
| Download by click | ✅ Existing |
| **Global search** | ✅ **NEW!** |
| **Cross-device results** | ✅ **NEW!** |
| **One-click search download** | ✅ **NEW!** |

---

## 🎉 Summary

You now have a complete P2P file sharing system with:

✅ Peer discovery  
✅ File upload/download  
✅ File browsing on single device  
✅ **Global file search across all devices** ← NEW!  
✅ **One-click download from search results** ← NEW!  

Your network is now fully searchable! 🔍🚀

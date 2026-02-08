# SubutAntiCheat - Quick Start Guide

## ⚡ Fastest Way to Get the JAR (No Installation Required!)

### Method 1: GitHub Actions (100% Online - EASIEST!)

1. **Create a GitHub account** (if you don't have one): https://github.com/signup
2. **Create a new repository**:
   - Click the "+" icon → "New repository"
   - Name it "SubutAntiCheat"
   - Click "Create repository"

3. **Upload the plugin files**:
   - Click "uploading an existing file"
   - Drag and drop ALL the SubutAntiCheat files
   - Scroll down and click "Commit changes"

4. **The plugin will build automatically!**
   - Go to the "Actions" tab
   - Wait for the green checkmark (takes ~2 minutes)
   - Click on the workflow run
   - Download "SubutAntiCheat-JAR" from the Artifacts section
   - Extract the ZIP to get your JAR file!

**That's it! No software installation needed!**

---

## 💻 Building on Your Computer

### Windows Users (Double-click method):
1. Install Java 21: https://adoptium.net/temurin/releases/?version=21
2. Install Maven: https://maven.apache.org/download.cgi
   - Extract to `C:\maven`
   - Add `C:\maven\bin` to your PATH
3. Double-click `build.bat`
4. Get your JAR from the `target` folder!

### Mac/Linux Users:
```bash
# Install dependencies (if not already installed)
# Ubuntu/Debian:
sudo apt install openjdk-21-jdk maven

# macOS:
brew install openjdk@21 maven

# Build the plugin
./build.sh

# Your JAR is in: target/SubutAntiCheat-1.0.0.jar
```

---

## 📦 Installing the Plugin

1. **Copy** `SubutAntiCheat-1.0.0.jar` to your server's `plugins` folder
2. **Restart** your server
3. **Configure** the plugin in `plugins/SubutAntiCheat/config.yml`
4. **Reload** with `/subutac reload` (or restart server)

---

## 🎮 Using the Plugin

### Commands (all require `subutanticheat.admin` permission):
```
/subutac reload              - Reload configuration
/subutac stats <player>      - View player violations  
/subutac toggle esp          - Toggle ESP protection
/subutac toggle freecam      - Toggle Freecam protection
/subutac reset <player>      - Reset player violations
```

### Permissions:
- `subutanticheat.admin` - Access to all commands (default: OP)
- `subutanticheat.bypass` - Bypass all checks (default: false)

---

## ⚙️ Basic Configuration

Edit `plugins/SubutAntiCheat/config.yml`:

```yaml
anti-esp:
  enabled: true
  max-wall-distance: 32    # How far to check through walls
  hide-distance: 48        # Hide players beyond this distance

anti-freecam:
  enabled: true
  kick-threshold: 10       # Violations before kick
```

---

## ❓ Troubleshooting

**"Can't download the JAR from GitHub Actions?"**
- Make sure you're logged into GitHub
- Click on the workflow run, then scroll to "Artifacts"
- Download and extract the ZIP file

**"Maven not found" error?**
- Make sure Maven is installed and in your PATH
- Restart your terminal/command prompt after installation

**"Build failed" error?**
- Make sure you have Java 21 installed (not Java 8, 11, or 17)
- Check that all files are in the correct folders

**Plugin not working?**
- Make sure you're using Paper 1.21+ (not Spigot or Bukkit)
- Check the server console for errors
- Verify the JAR is in the `plugins` folder

---

## 🆘 Need More Help?

See the full guide: `HOW_TO_BUILD.md`

---

**Recommended: Use the GitHub Actions method if you don't want to install anything!**

# How to Get the SubutAntiCheat JAR File

Since the server environment can't download dependencies, here are **3 easy ways** to get your plugin JAR:

## Option 1: Use GitHub Actions (EASIEST - No software needed!)

1. Create a GitHub account at https://github.com
2. Create a new repository
3. Upload all the SubutAntiCheat files to your repository
4. Create a file `.github/workflows/build.yml` with this content:

```yaml
name: Build Plugin

on:
  push:
    branches: [ main ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v3
    - name: Set up JDK 21
      uses: actions/setup-java@v3
      with:
        java-version: '21'
        distribution: 'temurin'
    - name: Build with Maven
      run: mvn clean package
    - name: Upload artifact
      uses: actions/upload-artifact@v3
      with:
        name: SubutAntiCheat
        path: target/SubutAntiCheat-1.0.0.jar
```

5. Go to "Actions" tab in your repository
6. Click "Build Plugin" and "Run workflow"
7. Download the JAR from the artifacts section!

## Option 2: Build Locally with Maven (RECOMMENDED)

### Windows:
1. Download and install Java 21: https://adoptium.net/
2. Download Maven: https://maven.apache.org/download.cgi
3. Extract Maven to C:\maven
4. Add to PATH: `C:\maven\bin`
5. Open Command Prompt in the SubutAntiCheat folder
6. Run: `mvn clean package`
7. Get JAR from: `target\SubutAntiCheat-1.0.0.jar`

### Mac/Linux:
1. Install Java 21: `sudo apt install openjdk-21-jdk` (Ubuntu) or `brew install openjdk@21` (Mac)
2. Install Maven: `sudo apt install maven` (Ubuntu) or `brew install maven` (Mac)
3. Open terminal in the SubutAntiCheat folder
4. Run: `./build.sh` or `mvn clean package`
5. Get JAR from: `target/SubutAntiCheat-1.0.0.jar`

## Option 3: Use an Online IDE

### Replit (Free):
1. Go to https://replit.com
2. Create a new Java Repl
3. Upload all SubutAntiCheat files
4. In the Shell, run:
   ```bash
   curl -s "https://get.sdkman.io" | bash
   source "$HOME/.sdkman/bin/sdkman-init.sh"
   sdk install maven
   mvn clean package
   ```
5. Download `target/SubutAntiCheat-1.0.0.jar`

### Gitpod (Free):
1. Push code to GitHub
2. Go to https://gitpod.io/#YOUR_GITHUB_REPO_URL
3. In terminal: `mvn clean package`
4. Download the JAR from `target/` folder

## After Building

Once you have `SubutAntiCheat-1.0.0.jar`:

1. Copy it to your server's `plugins` folder
2. Restart your server
3. Configure in `plugins/SubutAntiCheat/config.yml`
4. Use `/subutac` commands to manage the plugin

## Need Help?

If you're stuck, the **GitHub Actions method (Option 1)** is the easiest - it builds the plugin for you automatically in the cloud, no software installation required!

## Quick Verification

After building, your JAR should be approximately 20-30 KB in size and contain these files:
- plugin.yml
- config.yml
- All compiled .class files

You can verify by opening it with any ZIP program - JAR files are just ZIP archives!

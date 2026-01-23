# ...existing code...
## 📦 Spark Environment Management

The repository includes scripts to manage local Spark installations easily (macOS/Zsh).

### `spark_config.zsh`
Downloads, installs, and switches the active Spark version.

**Usage:**
```zsh
# Make executable first
chmod +x spark_config.zsh

# Switch/Install specific version
./spark_config.zsh --ver 3.4.1

# Switch/Install default version
./spark_config.zsh
```

**What it does:**
- Downloads the specified Spark version from the Apache archive.
- Extracts the downloaded tarball.
- Installs Spark to `/usr/local/` by default, versioned by the Spark version.
- Creates or updates a symbolic link at `/usr/local/spark` pointing to the installed version.
- Updates the `SPARK_HOME` environment variable to point to the installed Spark directory.
- Adds Spark's `bin` directory to the system `PATH`.
- Refreshes the command hash to recognize new Spark commands.
- Displays the installed Spark version using `spark-shell --version`.

**Note:** 
- Requires `curl`, `tar`, and `sudo` access for installation.
- Ensure no conflicting Spark installations exist in the system `PATH` before running the script.
- For version 3.4.1 and above, Hadoop 3 is bundled. For earlier versions, Hadoop 2.7 is bundled.

---

## 🛑 Troubleshooting VS Code

If you see **"Unresolved compilation problems"** (e.g., `SparkSession cannot be resolved`) when clicking Run:

1.  **Initialize Dependencies:** The IDE might not have downloaded the Spark JARs yet. Run this once in your terminal:
    ```bash
    cd spark-app
    mvn clean install
    ```
2.  **Update Project:**
    *   Open `pom.xml`.
    *   Right-click specifically on `pom.xml` > **Update Project** (or "Reload Project").
    *   Or execute **Java: Clean Java Language Server Workspace** from the Command Palette (`Cmd+Shift+P`).

---

## 🚀 Running the Application
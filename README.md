# Java Spark Project with Java 17+ Support

This repository contains a Java-based Apache Spark application configured to run on modern Java versions (Java 17+). It handles the specific module encapsulation issues introduced in Java 9.

## 🛠 Prerequisites

*   **Java JDK:** 17 or higher
*   **Apache Maven:** 3.6+
*   **Apache Spark:** 3.4.x (Managed via included scripts)
*   **Shell:** Zsh (preferred) or Bash
*   **VS Code Extensions:**
    *   [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack) (Recommended for the "Run" button to work)

---

## 🚀 Running the Application

### Option 1: Via VS Code (Recommended)
A launch configuration is provided in `.vscode/launch.json`.
1.  Open `spark-app/src/main/java/com/weijiechen/App.java`.
2.  Click the **Run** or **Debug** button in the editor.
3.  The IDE automatically applies the required `vmArgs`.

### Option 2: Via Command Line (Maven)
Special configuration is used to pass JVM flags and construct the runtime classpath. You must run the following chain of commands from the `spark-app` directory:

```bash
cd spark-app
mvn compile dependency:build-classpath exec:exec
```

---

## ⚙️ Technical Configuration

### The Issue: Java 17+ vs Spark
When running Spark 3.x on Java 17+, you may encounter the following error:
```
java.lang.IllegalAccessError: class org.apache.spark.storage.StorageUtils$ ... cannot access class sun.nio.ch.DirectBuffer ... because module java.base does not export sun.nio.ch to unnamed module
```
**Why?** Java 9 introduced the Java Module System, which strongly encapsulates internal JDK APIs. Spark's `StorageUtils` tries to access `sun.nio.ch.DirectBuffer` (an internal API) for efficient memory access, which is blocked by default in newer Java versions.

### The Resolution
To fix this, we must explicitly "open" and "export" these internal packages to the application (the unnamed module) at runtime.

#### 1. JVM Flags
We pass these arguments to the JVM:
```text
--add-exports=java.base/sun.nio.ch=ALL-UNNAMED
--add-opens=java.base/sun.nio.ch=ALL-UNNAMED
```

#### 2. Maven Build (`pom.xml`)
Standard `mvn exec:java` runs inside the Maven process, making isolation difficult. We resolved this by:
1.  **`maven-dependency-plugin`**: explicitly calculates the `runtime` classpath and stores it in `${exec.classpath}`.
2.  **`exec-maven-plugin` (Goal: `exec`)**:
    *   Uses `exec` instead of `java` to spawn a fresh process.
    *   Injects the JVM flags before the application starts.
    *   Builds the classpath manually from the calculated property.

#### 3. VS Code Config (`launch.json`)
The `vmArgs` property injects the module flags directly into the debugger:

```json
"vmArgs": "--add-exports=java.base/sun.nio.ch=ALL-UNNAMED --add-opens=java.base/sun.nio.ch=ALL-UNNAMED"
```

---

## 📦 Spark Environment Management

The repository includes scripts to manage local Spark installations easily.

### `spark_config.sh`
Downloads, installs, and switches the active Spark version.

**Usage:**
```bash
# Switch/Install specific version
./spark_config.sh --ver 3.4.1

# Switch/Install default version
./spark_config.sh
```

**What it does:**
1.  Downloads the specified Spark binary tarball.
2.  Installs it to `/usr/local/spark-<version>`.
3.  Updates the `/usr/local/spark` symlink to point to the active version.
4.  Sets `SPARK_HOME` and updates `PATH`.

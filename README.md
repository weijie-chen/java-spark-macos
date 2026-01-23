# Config Guide for Java Spark Application with Java 17+ Support in MacOS
This repository contains a Java-based Apache Spark application configured to run on modern Java versions (Java 17+). It serves as a reference template to run Spark applications with Java 17+ in MacOS while addressing common issues related to Java's module system and VS Code integration.

---

## 🛠 Prerequisites

1.  **Java JDK:** 17 or higher (**Pinned:** `OpenJDK 17.0.17`).
2.  **Apache Maven:** 3.6+.
3.  **Apache Spark:** 3.5.x (**Pinned:** `3.5.4`).
4.  **VS Code Extension:** [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack).

---

## 📦 Spark Environment Management (macOS/Zsh)

A helper script is included to manage local Spark installations (e.g., for `spark-shell`).

### `spark_config.zsh`
Downloads, installs, and symlinks Spark to `/usr/local/spark`.

**Usage:**
```zsh
# Make executable
chmod +x spark_config.zsh

# Install specific version (downloads, extracts, and updates PATH)
./spark_config.zsh --ver 3.5.4
```

**What it does:**
1.  Downloads Spark binary from Apache archives.
2.  Installs to `/usr/local/spark-<version>`.
3.  Updates the `/usr/local/spark` symlink.
4.  Refreshes `SPARK_HOME` and system `PATH`.

---

## 📝 Step-by-Step Reproduction & Setup

Follow these steps to set up the environment and run the application.

### Step 1: Initialize Dependencies
To fix IDE compilation errors, we must ensure Maven downloads all dependencies and generates any necessary sources.

```bash
cd spark-app
mvn clean install
```
*After running this, if VS Code still shows errors, right-click `pom.xml` and select "Update Project".*

### Step 2: Running via VS Code (Click & Run)
We created a specific launch configuration that injects the required JVM flags into the debugger.

1.  Open `src/main/java/com/weijiechen/App.java`.
2.  Click the **Run** or **Debug** button appearing above the `main` method.
3.  *Under the hood:* This uses `.vscode/launch.json` to apply:
    ```json
    "vmArgs": "--add-exports=java.base/sun.nio.ch=ALL-UNNAMED --add-opens=java.base/sun.nio.ch=ALL-UNNAMED"
    ```

### Step 3: Running via Maven CLI
To run from the command line, we use a specific chain of commands to generate the classpath path and execute the external process.

```bash
cd spark-app
mvn compile dependency:build-classpath exec:exec
```

*   `dependency:build-classpath`: Calculates the runtime paths and saves them to `${exec.classpath}`.
*   `exec:exec`: Launches `java` as a new process with the module flags and the calculated classpath.

---

## 🧐 Technical Challenges & Theory

During the development of this project, we encountered two specific classes of problems. Here is the breakdown of why they happened and how we solved them.

### 1. The Java Module Encapsulation Issue
**The Symptom:**
Runtime crashes with `java.lang.IllegalAccessError` referencing `sun.nio.ch.DirectBuffer`.

**The Theory:**
*   **Background:** Apache Spark relies heavily on internal JDK APIs (specifically `sun.*` packages) for high-performance off-heap memory management and networking.
*   **The Change:** Starting with Java 9 (and strictly enforced in Java 16/17), the **Java Platform Module System (JPMS)** strongly encapsulates these internal APIs. They are no longer visible to application code by default.
*   **The Conflict:** When Spark (running on the classpath) tries to access these internal members of the `java.base` module, the JVM blocks it for security and stability reasons.

**The Solution:**
We must explicitly grant permission to the "unnamed module" (application classpath) to access these internals via JVM arguments:
*   `--add-exports`: Makes a package accessible for compilation/runtime.
*   `--add-opens`: Allows deep reflection (setAccessible(true)) on the package.

### 2. The IDE Classpath & Build Method Issue
**The Symptom:**
*   VS Code shows "Unresolved compilation problems" (e.g., `SparkSession cannot be resolved`) despite the code being correct.
*   `mvn exec:java` failed because it runs inside the Maven process, making environment isolation difficult.

**The Theory:**
*   **Maven Execution:** Standard `exec:java` shares the JVM with Maven. Passing complex module flags to a running JVM is tricky. We moved to `exec:exec` to spawn a completely separate process where we have full control over the startup flags.
*   **IDE Resolution:** VS Code's Java server relies on the `pom.xml` structure to calculate the classpath. If plugins like `maven-compiler-plugin` are hidden inside `<pluginManagement>` without being declared in the active `<plugins>` section, the IDE might not correctly infer the project structure or download dependencies.

package uiFM;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class TerminalWrapper {
    private AppGUI mainApp;
    private TextArea outputArea;
    private TextField inputField;

    // Para Apps Java (Legacy)
    private PrintStream originalOut;
    private InputStream originalIn;
    private PipedOutputStream pos;
    private PipedInputStream pis;

    // Para Apps C (Processos Externos)
    private Process activeProcess;
    private OutputStream processInputWriter; // Para escrevermos para o C

    public TerminalWrapper(AppGUI mainApp) {
        this.mainApp = mainApp;
        this.originalOut = System.out;
        this.originalIn = System.in;
    }

    public BorderPane getView() {
        BorderPane layout = new BorderPane();

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setStyle("-fx-control-inner-background: black; -fx-text-fill: lightgreen; -fx-font-family: 'Consolas'; -fx-font-size: 14px;");

        inputField = new TextField();
        inputField.setStyle("-fx-background-color: #333; -fx-text-fill: white; -fx-font-family: 'Consolas';");
        inputField.setPromptText("Command...");

        // HYBRID INPUT LOGIC
        inputField.setOnAction(e -> handleUserInput());

        Button btnBack = new Button("Back to Menu");
        btnBack.setOnAction(e -> {
            stopRunningApps(); // Ensures we kill the process if we exit midway
            mainApp.showMainMenu();
        });

        VBox bottomControls = new VBox(inputField, btnBack);
        layout.setCenter(outputArea);
        layout.setBottom(bottomControls);

        return layout;
    }

    // --- MODE 1: JAVA LEGACY ---
    public void startJavaLegacyApp(Runnable appLogic) {
        setupJavaIOStreams();
        processInputWriter = null; // Not in external process mode

        Thread t = new Thread(() -> {
            try {
                appLogic.run();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                Platform.runLater(() -> outputArea.appendText("\n--- Java App Terminated ---\n"));
                restoreSystemIO();
            }
        });
        t.setDaemon(true);
        t.start();
    }

    // --- MODE 2: EXTERNAL C PROCESS ---
    public void runExternalCApp(String pathToExecutable) {
        Thread t = new Thread(() -> {
            try {
                ProcessBuilder pb = new ProcessBuilder(pathToExecutable);
                pb.redirectErrorStream(true); // Mix errors with normal output

                // Start C process
                activeProcess = pb.start();

                // Save the process input stream to write to C
                processInputWriter = activeProcess.getOutputStream();

                // READ WHAT C WRITES (STDOUT)
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(activeProcess.getInputStream(), StandardCharsets.UTF_8))) {

                    String line;
                    while ((line = reader.readLine()) != null) {
                        String finalLine = line;
                        Platform.runLater(() -> outputArea.appendText(finalLine + "\n"));
                    }
                }

                // When the loop ends, the process died
                int exitCode = activeProcess.waitFor();
                Platform.runLater(() -> outputArea.appendText("\n--- C Process terminated (Exit: " + exitCode + ") ---\n"));

            } catch (Exception e) {
                Platform.runLater(() -> outputArea.appendText("\nCRITICAL ERROR LAUNCHING C: " + e.getMessage()));
                e.printStackTrace();
            }
        });
        t.setDaemon(true);
        t.start();
    }

    // --- MODE 3: EXECUTE SHELL COMMAND (WITH ARGUMENTS) ---
    public void runShellCommand(String workingDirectory, String... command) {
        // ...existing code... (keep original method for future use)
        Thread t = new Thread(() -> {
            try {
                String fullCommand = String.join(" ", command);
                ProcessBuilder pb = new ProcessBuilder("bash", "-l", "-c", fullCommand);
                pb.directory(new File(workingDirectory));
                pb.redirectErrorStream(false);

                var env = pb.environment();
                env.put("TERM", "xterm-256color");
                env.put("LINES", "24");
                env.put("COLUMNS", "80");

                Platform.runLater(() -> outputArea.appendText(">> Executing: " + fullCommand + "\n"));
                Platform.runLater(() -> outputArea.appendText(">> In directory: " + workingDirectory + "\n\n"));

                activeProcess = pb.start();
                processInputWriter = activeProcess.getOutputStream();

                Thread stdoutThread = new Thread(() -> {
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(activeProcess.getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            String finalLine = line;
                            Platform.runLater(() -> outputArea.appendText(finalLine + "\n"));
                        }
                    } catch (IOException e) {
                        // Stream closed, process terminated
                    }
                });
                stdoutThread.setDaemon(true);
                stdoutThread.start();

                Thread stderrThread = new Thread(() -> {
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(activeProcess.getErrorStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            String finalLine = line;
                            Platform.runLater(() -> outputArea.appendText("[ERR] " + finalLine + "\n"));
                        }
                    } catch (IOException e) {
                        // Stream closed, process terminated
                    }
                });
                stderrThread.setDaemon(true);
                stderrThread.start();

                int exitCode = activeProcess.waitFor();
                stdoutThread.join(1000);
                stderrThread.join(1000);

                Platform.runLater(() -> {
                    if (exitCode != 0) {
                        outputArea.appendText("\n[WARNING] Process terminated with error (Exit Code: " + exitCode + ")\n");
                        outputArea.appendText("Check if the .elf is compiled and if config.txt exists.\n");
                    } else {
                        outputArea.appendText("\n--- Process terminated (Exit Code: " + exitCode + ") ---\n");
                    }
                });

            } catch (Exception e) {
                Platform.runLater(() -> outputArea.appendText("\nERROR EXECUTING COMMAND: " + e.getMessage() + "\n"));
                e.printStackTrace();
            }
        });
        t.setDaemon(true);
        t.start();
    }

    // --- MODE 4: OPEN NATIVE TERMINAL (HYBRID) ---
    public void runInNativeTerminal(String workingDirectory, String... command) {
        try {
            // Build command to execute in terminal
            String fullCommand = String.join(" ", command);

            // Detect operating system
            String os = System.getProperty("os.name").toLowerCase();
            ProcessBuilder pb;

            if (os.contains("win")) {
                // Windows - opens default WSL (Ubuntu) and executes command
                // Convert Windows path to WSL path format
                // C:\GitRepository\... -> /mnt/c/GitRepository/...
                String wslPath = convertWindowsPathToWSL(workingDirectory);

                // Build the command to execute in WSL
                String bashCommand = "cd '" + wslPath + "' && " + fullCommand + "; exec bash";

                // Use cmd.exe with start to force opening a new visible window
                pb = new ProcessBuilder("cmd.exe", "/c", "start", "wsl.exe", "bash", "-l", "-c", bashCommand);
            } else if (os.contains("nix") || os.contains("nux") || os.contains("mac")) {
                // Linux/Unix/Mac - try various common terminals
                String bashCommand = "cd " + workingDirectory + " && " + fullCommand + "; exec bash";

                // Try x-terminal-emulator (generic alternative for Debian/Ubuntu/Mint)
                if (isCommandAvailable("x-terminal-emulator")) {
                    pb = new ProcessBuilder("x-terminal-emulator", "-e", "bash -l -c '" + bashCommand + "'");
                }
                // Try mate-terminal (Linux Mint MATE Edition)
                else if (isCommandAvailable("mate-terminal")) {
                    pb = new ProcessBuilder("mate-terminal", "-e", "bash -l -c '" + bashCommand + "'");
                }
                // Try xfce4-terminal (Linux Mint Xfce Edition)
                else if (isCommandAvailable("xfce4-terminal")) {
                    pb = new ProcessBuilder("xfce4-terminal", "-e", "bash -l -c '" + bashCommand + "'");
                }
                // Try gnome-terminal (Ubuntu/Cinnamon)
                else if (isCommandAvailable("gnome-terminal")) {
                    pb = new ProcessBuilder("gnome-terminal", "--", "bash", "-l", "-c", bashCommand);
                }
                // Try konsole (KDE)
                else if (isCommandAvailable("konsole")) {
                    pb = new ProcessBuilder("konsole", "-e", "bash", "-l", "-c", bashCommand);
                }
                // Try xterm (basic, always available)
                else if (isCommandAvailable("xterm")) {
                    pb = new ProcessBuilder("xterm", "-e", "bash -l -c '" + bashCommand + "'");
                }
                else {
                    throw new Exception("No terminal found. Install x-terminal-emulator, mate-terminal, xfce4-terminal or gnome-terminal.");
                }
            } else {
                throw new Exception("Unsupported operating system: " + os);
            }

            pb.start();

            Platform.runLater(() -> {
                outputArea.appendText("═══════════════════════════════════════════════════════════\n");
                outputArea.appendText("   STATION MANAGEMENT - NATIVE TERMINAL OPENED\n");
                outputArea.appendText("═══════════════════════════════════════════════════════════\n\n");

                // Operating system specific information
                if (os.contains("win")) {
                    outputArea.appendText("⚠ WARNING - WINDOWS SYSTEM:\n");
                    outputArea.appendText("  This application requires QEMU RISC-V 32-bit to execute.\n");
                    outputArea.appendText("  A Windows Terminal with Ubuntu WSL was opened.\n\n");
                    outputArea.appendText("  Requirements (must be installed in Ubuntu WSL):\n");
                    outputArea.appendText("  • WSL with Ubuntu distribution installed and configured\n");
                    outputArea.appendText("  • qemu-riscv32 installed in Ubuntu WSL\n");
                    outputArea.appendText("  • RISC-V 32-bit toolchain configured in Ubuntu WSL\n\n");
                    outputArea.appendText("  Note: Make sure all tools are installed in your Ubuntu WSL,\n");
                    outputArea.appendText("  not in Windows itself.\n\n");
                } else {
                    outputArea.appendText("⚠ REQUIREMENTS - LINUX SYSTEM:\n");
                    outputArea.appendText("  This application requires RISC-V 32-bit support.\n\n");
                    outputArea.appendText("  Requirements:\n");
                    outputArea.appendText("  • qemu-riscv32 installed\n");
                    outputArea.appendText("  • System enabled to run RISC-V 32-bit programs\n");
                    outputArea.appendText("  • Check: which qemu-riscv32\n\n");
                }

                outputArea.appendText("✓ The terminal was opened in a separate window.\n\n");
                outputArea.appendText("Command executed:\n");
                outputArea.appendText("  " + fullCommand + "\n\n");
                outputArea.appendText("Directory:\n");
                outputArea.appendText("  " + workingDirectory + "\n\n");
                outputArea.appendText("Operating System:\n");
                outputArea.appendText("  " + System.getProperty("os.name") + "\n\n");
                outputArea.appendText("───────────────────────────────────────────────────────────\n\n");
                outputArea.appendText("INSTRUCTIONS:\n");
                outputArea.appendText("• Interact with the C application in the native terminal\n");
                outputArea.appendText("• When finished, close the terminal or press Ctrl+C\n");
                outputArea.appendText("• Click 'Back to Menu' below to return\n\n");
                outputArea.appendText("───────────────────────────────────────────────────────────\n");
            });

        } catch (Exception e) {
            Platform.runLater(() -> {
                outputArea.appendText("\n[ERROR] Could not open native terminal.\n");
                outputArea.appendText("Details: " + e.getMessage() + "\n\n");
                outputArea.appendText("═══════════════════════════════════════════════════════════\n");
                outputArea.appendText("   SYSTEM REQUIREMENTS\n");
                outputArea.appendText("═══════════════════════════════════════════════════════════\n\n");
                outputArea.appendText("This application requires RISC-V 32-bit support.\n\n");

                String osName = System.getProperty("os.name").toLowerCase();
                if (osName.contains("win")) {
                    outputArea.appendText("🪟 WINDOWS:\n");
                    outputArea.appendText("  1. Install WSL 2 with Ubuntu:\n");
                    outputArea.appendText("     wsl --install -d Ubuntu\n");
                    outputArea.appendText("  2. Install Windows Terminal (recommended):\n");
                    outputArea.appendText("     Available in Microsoft Store or:\n");
                    outputArea.appendText("     winget install Microsoft.WindowsTerminal\n");
                    outputArea.appendText("  3. In Ubuntu WSL, install qemu-riscv32:\n");
                    outputArea.appendText("     wsl -d Ubuntu\n");
                    outputArea.appendText("     sudo apt update\n");
                    outputArea.appendText("     sudo apt install qemu-user qemu-user-static\n");
                    outputArea.appendText("  4. Configure RISC-V 32-bit toolchain in Ubuntu WSL\n\n");
                } else {
                    outputArea.appendText("🐧 LINUX:\n");
                    outputArea.appendText("  1. Terminal:\n");
                    outputArea.appendText("     • Linux Mint: comes pre-installed by default\n");
                    outputArea.appendText("     • If needed: sudo apt install mate-terminal\n");
                    outputArea.appendText("     • Alternative: sudo apt install xfce4-terminal\n");
                    outputArea.appendText("     • Or: sudo apt install xterm\n\n");
                    outputArea.appendText("  2. RISC-V 32-bit support:\n");
                    outputArea.appendText("     • Install QEMU: sudo apt install qemu-user qemu-user-static\n");
                    outputArea.appendText("     • Check: which qemu-riscv32\n");
                    outputArea.appendText("     • Enable binfmt: sudo apt install binfmt-support\n\n");
                }

                outputArea.appendText("───────────────────────────────────────────────────────────\n");
                outputArea.appendText("After installing the requirements, restart the application.\n");
            });
            e.printStackTrace();
        }
    }

    // Helper method to convert Windows path to WSL format
    // Example: C:\GitRepository\... -> /mnt/c/GitRepository/...
    private String convertWindowsPathToWSL(String windowsPath) {
        // If the path already starts with /, it's already a Linux path
        if (windowsPath.startsWith("/")) {
            return windowsPath;
        }

        // Replace backslashes with forward slashes
        String path = windowsPath.replace("\\", "/");

        // Convert drive letter (C: -> /mnt/c)
        if (path.length() >= 2 && path.charAt(1) == ':') {
            char driveLetter = Character.toLowerCase(path.charAt(0));
            path = "/mnt/" + driveLetter + path.substring(2);
        }

        return path;
    }

    // Helper method to check if a command is available
    private boolean isCommandAvailable(String command) {
        try {
            ProcessBuilder pb = new ProcessBuilder("which", command);
            Process process = pb.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            return false;
        }
    }

    // --- INTELLIGENT INPUT HANDLING ---
    private void handleUserInput() {
        String text = inputField.getText();
        inputField.clear();
        outputArea.appendText("> " + text + "\n"); // Local echo

        // If C Process
        if (activeProcess != null && activeProcess.isAlive() && processInputWriter != null) {
            try {
                processInputWriter.write((text + System.lineSeparator()).getBytes());
                processInputWriter.flush();
            } catch (IOException ex) {
                outputArea.appendText("[Error sending to C]\n");
            }
        }
        // If Java App (Pipes)
        else if (pos != null) {
            try {
                pos.write((text + "\n").getBytes());
                pos.flush();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void stopRunningApps() {
        // If there's a C process running, kill it
        if (activeProcess != null && activeProcess.isAlive()) {
            activeProcess.destroy();
        }
        restoreSystemIO();
    }

    // ... (Keep setupJavaIOStreams and restoreSystemIO methods from previous code) ...
    private void setupJavaIOStreams() {
        OutputStream out = new OutputStream() {
            @Override public void write(int b) {
                Platform.runLater(() -> outputArea.appendText(String.valueOf((char) b)));
            }
        };
        System.setOut(new PrintStream(out, true));
        try {
            pos = new PipedOutputStream();
            pis = new PipedInputStream(pos);
            System.setIn(pis);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void restoreSystemIO() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }
}
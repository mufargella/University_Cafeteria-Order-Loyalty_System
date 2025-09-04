package app;

import javafx.application.Application;
import javafx.stage.Stage;
import java.io.PrintStream;

/**
 * IDE-Friendly GUI Launcher - Direct JavaFX launcher for IntelliJ/Eclipse
 * This launcher works directly with IDE configurations and suppresses all warnings
 */
public class IDEGuiLauncher extends Application {

    static {
        // Suppress all Java warnings and logging before application starts
        System.setProperty("java.util.logging.config.file", "");
        System.setProperty("java.util.logging.manager", "java.util.logging.LogManager");
        System.setProperty("sun.java2d.noddraw", "true");
        System.setProperty("prism.verbose", "false");
        System.setProperty("prism.debug", "false");
        System.setProperty("javafx.animation.pulse", "false");
        System.setProperty("com.sun.javafx.isLoggingEnabled", "false");
        System.setProperty("javafx.pulseLogger", "false");

        // Redirect System.err to suppress warnings
        System.setErr(new PrintStream(new java.io.OutputStream() {
            @Override
            public void write(int b) {
                // Discard all error output
            }
        }));
    }

    public static void main(String[] args) {
        // Launch JavaFX application directly
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Launch the actual GUI application
        GUI.Gui mainApp = new GUI.Gui();
        mainApp.start(primaryStage);
    }
}
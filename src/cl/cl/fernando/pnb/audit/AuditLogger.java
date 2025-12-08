package cl.fernando.pnb.audit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class AuditLogger {

    private static final Path LOG_FILE = Path.of("login-audit.log");
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AuditLogger() {}

    public static void log(String username, boolean success, String detail) {
        String line = String.format(
                "%s | user=%s | success=%s | %s%n",
                LocalDateTime.now().format(FMT),
                username,
                success ? "YES" : "NO",
                detail
        );

        try {
            if (!Files.exists(LOG_FILE)) {
                Files.createFile(LOG_FILE);
            }
            Files.writeString(
                    LOG_FILE,
                    line,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            // Para este proyecto basta con imprimir el error.
            e.printStackTrace();
        }
    }
}

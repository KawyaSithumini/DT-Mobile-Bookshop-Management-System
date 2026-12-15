package lk.ijse.dtmobilebookshop.db;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

public class DatabaseBackupService {

    private static final String MYSQL_BIN =
            "C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\";

    private final DBConnection dbConnection;

    public DatabaseBackupService() throws SQLException {
        dbConnection = DBConnection.getInstance();
    }

    private String[] getDatabaseDetails() {

        String url = dbConnection.DB_URL;

        String address = url.substring(
                "jdbc:mysql://".length()
        );

        String[] parts = address.split("/", 2);

        String hostPort = parts[0];
        String database = parts[1].split("\\?")[0];

        String[] hostParts = hostPort.split(":");

        String host = hostParts[0];

        String port = hostParts.length > 1
                ? hostParts[1] : "3306";

        return new String[]{
            host,
            port,
            database
        };
    }


    public void backupDatabase(File backupFile)
            throws IOException, InterruptedException {

        String[] details = getDatabaseDetails();

        File mysqldump = new File(
                MYSQL_BIN + "mysqldump.exe"
        );

        if (!mysqldump.exists()) {
            throw new IOException(
                    "mysqldump.exe not found. Check MySQL path."
            );
        }

        List<String> command = List.of(
                mysqldump.getAbsolutePath(),
                "--host=" + details[0],
                "--port=" + details[1],
                "--user=" + dbConnection.DB_USERNAME,
                "--single-transaction",
                "--routines",
                "--triggers",
                "--events",
                details[2]
        );

        ProcessBuilder builder =
                new ProcessBuilder(command);

        builder.environment().put(
                "MYSQL_PWD",
                dbConnection.DB_PASSWORD
        );

        Path errorFile = Files.createTempFile(
                "mysql-backup-error", ".txt"
        );

        builder.redirectOutput(backupFile);
        builder.redirectError(errorFile.toFile());

        try {

            Process process = builder.start();

            int exitCode = process.waitFor();

            if (exitCode != 0) {

                String error = Files.readString(errorFile);

                Files.deleteIfExists(backupFile.toPath());

                throw new IOException(
                        "Backup failed: " + error
                );
            }

        } finally {
            Files.deleteIfExists(errorFile);
        }
    }


    public void restoreDatabase(File backupFile)
            throws IOException, InterruptedException {

        if (backupFile == null || !backupFile.isFile()) {
            throw new IOException(
                    "Backup file not found."
            );
        }

        String[] details = getDatabaseDetails();

        File mysql = new File(
                MYSQL_BIN + "mysql.exe"
        );

        if (!mysql.exists()) {
            throw new IOException(
                    "mysql.exe not found. Check MySQL path."
            );
        }

        List<String> command = List.of(
                mysql.getAbsolutePath(),
                "--host=" + details[0],
                "--port=" + details[1],
                "--user=" + dbConnection.DB_USERNAME,
                details[2]
        );

        ProcessBuilder builder =
                new ProcessBuilder(command);

        builder.environment().put(
                "MYSQL_PWD",
                dbConnection.DB_PASSWORD
        );

        Path errorFile = Files.createTempFile(
                "mysql-restore-error", ".txt"
        );

        builder.redirectInput(backupFile);
        builder.redirectError(errorFile.toFile());

        try {

            Process process = builder.start();

            int exitCode = process.waitFor();

            if (exitCode != 0) {

                String error = Files.readString(errorFile);

                throw new IOException(
                        "Restore failed: " + error
                );
            }

        } finally {
            Files.deleteIfExists(errorFile);
        }
    }
}

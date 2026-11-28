import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.*;

// safety net: replays scenario.txt line by line, compares with the baseline
// usage: java scripts/CharacterizationTest.java record|check <classpath> <mainClass>
public class CharacterizationTest {

    static final Path SCENARIO = Paths.get("scripts/baseline/scenario.txt");
    static final Path EXPECTED = Paths.get("scripts/baseline/expected-output.txt");
    static final long DELAY_MS = 150;

    public static void main(String[] args) throws Exception {
        if (args.length != 3) {
            System.out.println("usage: record|check <classpath> <mainClass>");
            System.exit(2);
        }
        String mode = args[0];
        String output = normalize(run(args[1], args[2]));

        if (mode.equals("record")) {
            Files.writeString(EXPECTED, output, StandardCharsets.UTF_8);
            System.out.println("Baseline recorded in " + EXPECTED);
            return;
        }

        String expected = Files.readString(EXPECTED, StandardCharsets.UTF_8).replace("\r\n", "\n");
        if (expected.equals(output)) {
            System.out.println("OK: output identical to baseline");
        } else {
            Path actual = Paths.get("scripts/baseline/actual-output.txt");
            Files.writeString(actual, output, StandardCharsets.UTF_8);
            printFirstDifference(expected, output);
            System.out.println("FAIL: behaviour changed (full output saved in " + actual + ")");
            System.exit(1);
        }
    }

    static String run(String classpath, String mainClass) throws Exception {
        Path workDir = Files.createTempDirectory("redbus-run");
        String javaBin = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
        ProcessBuilder pb = new ProcessBuilder(javaBin, "-Duser.timezone=UTC", "-Duser.language=en", "-Duser.country=US", "-cp",
                new File(classpath).getAbsolutePath(), mainClass);
        pb.directory(workDir.toFile());
        Process process = pb.start();

        StringBuffer out = new StringBuffer();
        StringBuffer err = new StringBuffer();
        Thread outReader = reader(process.getInputStream(), out);
        Thread errReader = reader(process.getErrorStream(), err);

        String today = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        try (Writer in = new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8)) {
            for (String line : Files.readAllLines(SCENARIO, StandardCharsets.UTF_8)) {
                if (line.startsWith("#")) {
                    continue;
                }
                Thread.sleep(DELAY_MS);
                line = line.replace("{TODAY}", today).replace("{LAST_TICKET_ID}", lastTicketId(out));
                in.write(line + "\n");
                in.flush();
            }
            Thread.sleep(DELAY_MS * 4);
        } catch (IOException processAlreadyEnded) {
            // app already stopped
        }

        if (!process.waitFor(20, java.util.concurrent.TimeUnit.SECONDS)) {
            process.destroyForcibly();
            out.append("\n<<TIMEOUT: the app did not exit>>\n");
        }
        outReader.join();
        errReader.join();
        return out + "\n--- STDERR ---\n" + err;
    }

    static Thread reader(InputStream stream, StringBuffer target) {
        Thread t = new Thread(() -> {
            try (Reader r = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                char[] buf = new char[1024];
                int n;
                while ((n = r.read(buf)) != -1) {
                    target.append(buf, 0, n);
                }
            } catch (IOException ignored) {
            }
        });
        t.start();
        return t;
    }

    static String lastTicketId(StringBuffer out) {
        Matcher m = Pattern.compile("Ticket ID:\\s*([0-9.]+)").matcher(out);
        String id = "0";
        while (m.find()) {
            id = m.group(1);
        }
        return id;
    }

    // hide values that change every run
    static String normalize(String text) {
        String today = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        StringBuilder sb = new StringBuilder();
        for (String line : text.replace("\r\n", "\n").split("\n", -1)) {
            if (line.startsWith("Picked up JAVA_TOOL_OPTIONS") || line.startsWith("Requested : ") || line.equals("Request Accepted")
                    || line.startsWith("UPI payment of Rs.")) {
                continue;
            }
            line = line.replaceAll("[A-Z][a-z]{2} [A-Z][a-z]{2} \\d{2} \\d{2}:\\d{2}:\\d{2} \\S+ \\d{4}", "<DATE>")
                    .replaceAll("Ticket ID:\\s*[0-9.]+", "Ticket ID:<ID>")
                    .replaceAll("Ticket ID [0-9.]+", "Ticket ID <ID>")
                    .replaceAll("Time remaining \\(hours\\): -?\\d+", "Time remaining (hours): <N>")
                    .replaceAll("Difference in hours \\(Travel - Current\\): -?\\d+", "Difference in hours (Travel - Current): <N>")
                    .replace(today, "<TODAY>");
            sb.append(line).append("\n");
        }
        return sb.toString();
    }

    static void printFirstDifference(String expected, String actual) {
        String[] e = expected.split("\n", -1);
        String[] a = actual.split("\n", -1);
        for (int i = 0; i < Math.max(e.length, a.length); i++) {
            String el = i < e.length ? e[i] : "<end>";
            String al = i < a.length ? a[i] : "<end>";
            if (!el.equals(al)) {
                System.out.println("First difference at line " + (i + 1) + ":");
                System.out.println("  expected: " + el);
                System.out.println("  actual  : " + al);
                return;
            }
        }
    }
}

import java.util.*;
import java.util.stream.Collectors;

public class FlakyDetector {

    private Set<String> setStatus(List<String> run, String status) {
        Set<String> tests = new HashSet<>();
        for (String test: run) {
            String[] strings = test.split("\\|");
            if (strings[1].trim().equals(status)) {
                tests.add(strings[0]);
            }
        }
        return tests;
    }

    private Set<String> failed(List<String> run) {
        return setStatus(run, "FAILED");
    }

    private Set<String> passed(List<String> run) {
        return setStatus(run, "PASSED");
    }

    public List<String> flaky(List<String> run1, List<String> run2) {
        Set<String> flakyTests = new HashSet<>(failed(run1));
        flakyTests.retainAll(passed(run2));

        Set<String> passedThenFailed = new HashSet<>(passed(run1));
        passedThenFailed.retainAll(failed(run2));

        flakyTests.addAll(passedThenFailed);
        return new ArrayList<>(flakyTests);
    }

    public Map<String, Long> statusSummary(List<String> run) {
        return new HashMap<>(run.stream()
                .map(line -> line.split("\\|")[1].trim())
                .collect(Collectors.groupingBy(status -> status, Collectors.counting()))
        );
    }

    public static void main(String[] args) {
        List<String> run1 = List.of(
                "LoginTest|PASSED",
                "CreateTaskTest|FAILED",
                "CommentTest|FAILED",
                "LogoutTest|PASSED",
                "StatsTest|FAILED");
        List<String> run2 = List.of(
                "LoginTest|PASSED",
                "CreateTaskTest|PASSED",
                "CommentTest|FAILED",
                "LogoutTest|PASSED",
                "StatsTest|PASSED");

        FlakyDetector detector = new FlakyDetector();
        System.out.println("Flaky-кандидаты: " + detector.flaky(run1, run2));
        System.out.println("Прогон 1, сводка: " + detector.statusSummary(run1));
        System.out.println("Прогон 2, сводка: " + detector.statusSummary(run2));
    }
}

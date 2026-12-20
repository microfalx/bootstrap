package net.microfalx.bootstrap.demo.health;

import lombok.extern.slf4j.Slf4j;
import net.microfalx.argus.api.Issue;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import static net.microfalx.lang.FileUtils.getFileName;

@Component
@Slf4j
public class IssueGenerator extends AbstractGenerator {

    @Scheduled(fixedRate = 60_000)
    public void run() {
        Issue.create(Issue.Type.CONNECTIVITY, faker.internet().domainName()).withSeverity(getRandomSeverity())
                .withModule("Database").withDescription("Database is not reachable").register();
        Issue.create(Issue.Type.STABILITY, faker.internet().domainName()).withSeverity(getRandomSeverity())
                .withModule("Database").withDescription("Maximum connections reached").register();
        if (random.nextFloat() < 0.3) {
            Issue.create(Issue.Type.DOS, faker.internet().domainName()).withModule("Registration")
                    .withDescription("Denial of service attack detected").register();
        }
        Issue.create(Issue.Type.DATA_INTEGRITY, getFileName(faker.file().fileName())).withModule("Parser")
                .withDescription("Failed to parse the file, invalid format").register();
    }

    private static Issue.Severity getRandomSeverity() {
        double random = Math.random();
        if (random < 0.3) return Issue.Severity.LOW;
        if (random < 0.6) return Issue.Severity.MEDIUM;
        if (random < 0.8) return Issue.Severity.HIGH;
        return Issue.Severity.CRITICAL;
    }
}

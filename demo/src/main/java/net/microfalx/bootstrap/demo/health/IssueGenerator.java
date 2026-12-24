package net.microfalx.bootstrap.demo.health;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class IssueGenerator extends AbstractGenerator {

    private static final int MAXIMUM_ISSUES_PER_RUN = 4;

    @Scheduled(fixedRate = 60_000)
    public void run() {
        List<IssueScenario> scenarios = new ArrayList<>(IssueScenario.ALL);
        Collections.shuffle(scenarios);
        int count = random.nextInt(1, MAXIMUM_ISSUES_PER_RUN + 1);
        for (IssueScenario scenario : scenarios.subList(0, count)) {
            scenario.createIssue().register();
        }
    }
}

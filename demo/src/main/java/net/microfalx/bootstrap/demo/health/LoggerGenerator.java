package net.microfalx.bootstrap.demo.health;

import lombok.extern.slf4j.Slf4j;
import net.microfalx.lang.JvmUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static net.microfalx.lang.TimeUtils.FIVE_MINUTE;
import static net.microfalx.lang.TimeUtils.millisSince;

@Component
@Slf4j
public class LoggerGenerator extends AbstractGenerator {

    private static final int MAXIMUM_EVENTS_PER_RUN = 3;

    @Scheduled(fixedRate = 30_000)
    public void run() {
        if (millisSince(JvmUtils.getStartupTime()) < FIVE_MINUTE) return;
        if (random.nextFloat() < 0.5) return;
        List<LoggerScenario> scenarios = new ArrayList<>(LoggerScenario.ALL);
        Collections.shuffle(scenarios);
        int count = random.nextInt(1, MAXIMUM_EVENTS_PER_RUN + 1);
        scenarios.subList(0, count).forEach(LoggerScenario::log);
    }
}

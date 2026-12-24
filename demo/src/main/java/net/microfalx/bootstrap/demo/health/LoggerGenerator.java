package net.microfalx.bootstrap.demo.health;

import lombok.extern.slf4j.Slf4j;
import net.microfalx.lang.JvmUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.sql.SQLTransientException;
import java.util.concurrent.ThreadLocalRandom;

import static net.microfalx.lang.TimeUtils.FIVE_MINUTE;
import static net.microfalx.lang.TimeUtils.millisSince;

@Component
@Slf4j
public class LoggerGenerator extends AbstractGenerator {

    @Scheduled(fixedRate = 30_000)
    public void run() {
        if (millisSince(JvmUtils.getStartupTime()) < FIVE_MINUTE) return;
        if (random.nextFloat() < 0.5) return;
        Logger logger = LoggerFactory.getLogger(LoggerGenerator.class);
        logger.error(getErrorMessage(), createException());
        logger.warn(faker.famousLastWords().lastWords());
        if (random.nextFloat() < 0.5) {
            logger.error(faker.lebowski().quote(), createException());
        }
    }

    private static String getErrorMessage() {
        return random.nextFloat() < 0.5 ? faker.slackEmoji().activity() : faker.slackEmoji().travelAndPlaces();
    }

    private static Throwable createException() {
        String errorMsg = "Unable to " + faker.hacker().verb() + " the " + faker.hacker().noun()
                + " " + faker.hacker().adjective();
        try {
            return (Throwable) EXCEPTION_TYPES[ThreadLocalRandom.current().nextInt(EXCEPTION_TYPES.length)]
                    .getDeclaredConstructor(String.class).newInstance(errorMsg);
        } catch (Exception e) {
            return null;
        }
    }

    private static final Class<?>[] EXCEPTION_TYPES = new Class<?>[]{
            RuntimeException.class,
            IllegalArgumentException.class,
            IllegalStateException.class,
            NullPointerException.class,
            IndexOutOfBoundsException.class,
            SecurityException.class,
            SQLTransientException.class
    };
}

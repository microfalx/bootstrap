package net.microfalx.bootstrap.logger;

import lombok.extern.slf4j.Slf4j;
import net.microfalx.argus.api.Alert;
import net.microfalx.argus.api.LoggerSettings;
import net.microfalx.bootstrap.core.utils.ApplicationContextSupport;
import net.microfalx.bootstrap.store.StoreService;
import net.microfalx.lang.EnumUtils;
import net.microfalx.lang.TextUtils;
import net.microfalx.service.api.ServiceLocator;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;

@Slf4j
@Service
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LoggerService extends ApplicationContextSupport implements InitializingBean {

    @Autowired private LoggerProperties properties;
    @Autowired private StoreService storeService;

    @Override
    public void afterPropertiesSet() throws Exception {
        initSettings();
        dumpLogger();
    }

    /**
     * Returns the application alerts for a given time interval.
     *
     * @param start the start time
     * @param end   the end time
     * @return a non-null instance
     */
    public Collection<Alert> getAlerts(LocalDateTime start, LocalDateTime end) {
        return getIssueService().getAlerts(start, end);
    }

    /**
     * Returns an alert by its identifier.
     *
     * @param id the alert identifier
     * @return the alert, null if it does not exist
     */
    public Alert getAlert(String id) {
        return getIssueService().getAlert(id);
    }

    /**
     * Clears all alerts.
     *
     * @return the number of removed alerts
     */
    public long clearAlerts() {
        return getIssueService().clearAlerts();
    }

    /**
     * Acknowledges pending alerts.
     *
     * @return the number of acknowledged alerts
     */
    public long acknowledgeAlerts() {
        return getIssueService().acknowledgeAlerts();
    }

    /**
     * Acknowledges an alert.
     *
     * @param id the alert identifier
     * @return {@code true} if the alert was acknowledged, {@code false} if it does not exist or it was already
     * acknowledged
     */
    public boolean acknowledgeAlert(String id) {
        return getIssueService().acknowledgeAlert(id);
    }

    private void initSettings() {
        LoggerSettings.Protocol protocol = EnumUtils.fromName(LoggerSettings.Protocol.class, properties.getGelf().getProtocol().name(), LoggerSettings.Protocol.UDP);
        LoggerSettings.Gelf gelf = new LoggerSettings.Gelf()
                .withHostname(properties.getGelf().getHostname())
                .withPort(properties.getGelf().getPort())
                .withFacility(properties.getGelf().getFacility())
                .withProtocol(protocol)
                .withOnlyAlerts(properties.getGelf().isOnlyAlerts());
        protocol = EnumUtils.fromName(LoggerSettings.Protocol.class, properties.getSyslog().getProtocol().name(), LoggerSettings.Protocol.UDP);
        LoggerSettings.Syslog syslog = new LoggerSettings.Syslog()
                .withHostname(properties.getSyslog().getHostname())
                .withPort(properties.getSyslog().getPort())
                .withFacility(properties.getSyslog().getFacility())
                .withProtocol(protocol)
                .withOnlyAlerts(properties.getSyslog().isOnlyAlerts());
        LoggerSettings settings = new LoggerSettings()
                .withApplication(properties.getApplication())
                .withProcess(properties.getProcess())
                .withDebug(properties.isDebug())
                .withDirectory(properties.getDirectory())
                .withFileCount(properties.getFileCount())
                .withFileSize(properties.getFileSize())
                .withTrace(properties.isTrace())
                .withGelf(gelf)
                .withSyslog(syslog);
        getLoggerService().setSettings(settings);
    }

    private net.microfalx.argus.api.LoggerService getLoggerService() {
        return net.microfalx.argus.api.LoggerService.getInstance();
    }

    private net.microfalx.argus.api.IssueService getIssueService() {
        return net.microfalx.argus.api.IssueService.getInstance();
    }

    private void dumpLogger() {
        ServiceLocator serviceLocator = ServiceLocator.current();
        String log = serviceLocator.getLog();
        LOGGER.debug("Logger storage is at {}", storeService.getDirectory());
        LOGGER.info("Pre-initialization logs:\n{}", TextUtils.insertSpacesWithBlock(log, 10));
        // disable quiet mode, so that the logger service can log to the console
        serviceLocator.setQuiet(false);
    }
}

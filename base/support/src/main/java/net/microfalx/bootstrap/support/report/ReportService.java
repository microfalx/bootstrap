package net.microfalx.bootstrap.support.report;

import lombok.extern.slf4j.Slf4j;
import net.microfalx.argus.api.HealthService;
import net.microfalx.argus.api.HealthSettings;
import net.microfalx.argus.api.Issue;
import net.microfalx.argus.report.Fragment;
import net.microfalx.argus.report.Report;
import net.microfalx.argus.report.ReportSettings;
import net.microfalx.argus.report.Template;
import net.microfalx.bootstrap.application.Application;
import net.microfalx.bootstrap.core.utils.ApplicationContextSupport;
import net.microfalx.lang.ClassUtils;
import net.microfalx.lang.EnumUtils;
import net.microfalx.lang.ObjectUtils;
import net.microfalx.lang.StringUtils;
import net.microfalx.lang.annotation.Provider;
import net.microfalx.resource.Resource;
import net.microfalx.threadpool.ThreadPool;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

import static java.util.Collections.unmodifiableCollection;
import static net.microfalx.lang.ArgumentUtils.requireNonNull;

@Service
@Slf4j
public class ReportService implements InitializingBean {

    @Autowired private Application application;
    @Autowired private ReportConfiguration configuration;
    @Autowired private ThreadPool threadPool;
    @Autowired private ApplicationContext applicationContext;

    private final Collection<ReportingListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * Returns the configuration controlling the reporting service.
     *
     * @return a non-null instance
     */
    public ReportConfiguration getConfiguration() {
        return configuration;
    }

    /**
     * Returns whether the given token is valid.
     * <p>
     * If the reporting service is not configured with a secret token, this method will always return {@code true}.
     *
     * @param token the key to be validated
     * @return {@code true} if the key is valid, {@code false} otherwise
     */
    public boolean isValid(String token) {
        if (StringUtils.isEmpty(configuration.getReportToken())) return true;
        return ObjectUtils.equals(configuration.getReportToken(), token);
    }

    /**
     * Returns registered providers.
     *
     * @return a non-null instance
     */
    public Collection<Fragment.Provider> getProviders() {
        return unmodifiableCollection(getReportService().getProviders());
    }

    /**
     * Returns registered issues.
     *
     * @return a non-null instance
     */
    public Collection<Issue> getIssues() {
        return getReportService().getIssues();

    }

    /**
     * Returns the number of issues with the given severity or higher.
     *
     * @param severity the severity
     * @return the number of issues
     */
    public int getIssueCount(Issue.Severity severity) {
        return getReportService().getIssueCount(severity);
    }

    /**
     * Creates a report by aggregating all fragments from the providers.
     *
     * @return a non-null instance
     */
    public Report createReport() {
        return getReportService().createReport();
    }

    /**
     * Returns the metadata of all reports sent by the service (still available in the store).
     * <p>
     * The content of the reports is not loaded, use {@link #getContent(String)}.
     *
     * @return a non-null instance
     */
    public Collection<Report.Metadata> getReports() {
        return getReportService().getReports();
    }

    /**
     * Returns the metadata of a report sent by the service.
     *
     * @param id the identifier of the report
     * @return the metadata, empty if the report does not exist (anymore)
     */
    public Optional<Report.Metadata> getReport(String id) {
        requireNonNull(id);
        return getReportService().getReport(id);
    }

    /**
     * Returns the content (the summary and the full report) of a report sent by the service.
     *
     * @param id the identifier of the report
     * @return the content, empty if the report or its content does not exist (anymore)
     */
    public Optional<Report.Content> getContent(String id) {
        requireNonNull(id);
        return getReportService().getContent(id);
    }

    /**
     * Returns the archive (the encrypted zip, or the full report if no password is configured) attached
     * to a report sent by the service.
     *
     * @param id the identifier of the report
     * @return the archive, empty if the report or its archive does not exist (anymore)
     */
    public Optional<Resource> getArchive(String id) {
        requireNonNull(id);
        return getReportService().getArchive(id);
    }

    /**
     * Sends a report about the system, using the given duration as the report time interval.
     *
     * @param interval the reporting interval
     */
    public void send(Duration interval) {
        send(interval, null);
    }

    /**
     * Sends a report about the system, using the given duration as the report time interval.
     *
     * @param interval the reporting interval
     * @param suffix   a suffix added to the title, to signal a special case
     */
    public void send(Duration interval, String suffix) {
        requireNonNull(interval);
        getReportService().send(interval, suffix);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        loadListeners();
        reload(true);
        initListeners();
        initApplicationContext();
        initSettings();
    }

    private void loadListeners() {
        LOGGER.debug("Loading reporting listeners");
        Collection<ReportingListener> loadedListeners = ClassUtils.resolveProviderInstances(ReportingListener.class);
        for (ReportingListener loadedProvider : loadedListeners) {
            LOGGER.debug(" - {}", ClassUtils.getName(loadedProvider));
            if (loadedProvider instanceof ApplicationContextAware applicationContextAware) {
                applicationContextAware.setApplicationContext(applicationContext);
            }
            listeners.add(loadedProvider);
        }
        LOGGER.info("Loaded {} reporting listeners", listeners.size());
    }

    private void reload(boolean onStartup) {
        initConfiguration();
    }

    private void initListeners() {
        configuration.addListener(event -> {
            LOGGER.info("Settings changed for group '{}', reload", event.getKey());
            reload(false);
        });
    }

    private void initConfiguration() {

    }

    private void initApplicationContext() {
        getReportService().getProviders().forEach(provider -> {
            if (provider instanceof ApplicationContextAware applicationContextAware) {
                applicationContextAware.setApplicationContext(applicationContext);
            }
        });
        getReportService().getListeners().forEach(listener -> {
            if (listener instanceof ApplicationContextAware applicationContextAware) {
                applicationContextAware.setApplicationContext(applicationContext);
            }
        });
    }

    private void initSettings() {
        HealthSettings healthSettings = getHealthService().getSettings()
                .withReportToken(configuration.getReportToken());
        getHealthService().setSettings(healthSettings);

        ReportSettings reportSettings = getReportService().getSettings()
                .withEnabled(configuration.isEnabled())
                .withOnBoot(configuration.isOnBoot())
                .withSystemName(application.getName())
                .withSystemVersion(application.getVersion())
                .withPassword(configuration.getPassword())
                .withRecipients(configuration.getRecipients())
                .withOnNotice(configuration.isOnNotice())
                .withReportTheme(EnumUtils.fromName(Report.Theme.class, configuration.getReportTheme(), Report.Theme.LIGHT))
                .withSummaryTheme(EnumUtils.fromName(Report.Theme.class, configuration.getSummaryTheme(), Report.Theme.DARK))
                .withCriticalIssuesThreshold(configuration.getCriticalIssuesThreshold())
                .withHighIssuesThreshold(configuration.getHighIssuesThreshold())
                .withDailySchedule(configuration.getDailySchedule())
                .withWithIssuesSchedule(configuration.getWithIssuesSchedule());
        getReportService().setSettings(reportSettings);

    }

    private HealthService getHealthService() {
        return HealthService.getInstance();
    }

    private net.microfalx.argus.report.ReportService getReportService() {
        return net.microfalx.argus.report.ReportService.getInstance();
    }

    @Provider
    public static final class ArgusReportListener extends ApplicationContextSupport
            implements net.microfalx.argus.report.ReportingListener {

        @Override
        public void update(Template template) {
            for (ReportingListener listener : getListeners()) {
                listener.update(template);
            }
        }

        @Override
        public Set<String> getDestinations() {
            Set<String> destinations = new HashSet<>();
            for (ReportingListener listener : getListeners()) {
                destinations.addAll(listener.getDestinations());
            }
            return destinations;
        }

        @Override
        public Collection<Issue> getIssues() {
            Collection<Issue> issues = new ArrayList<>();
            for (ReportingListener listener : getListeners()) {
                issues.addAll(listener.getIssues());
            }
            return issues;
        }

        @Override
        public boolean send(Set<String> destinations, String title,
                            Resource summary, Resource fullReport,
                            Optional<Resource> attachment) {
            boolean sent = false;
            for (ReportingListener listener : getListeners()) {
                sent |= listener.send(destinations, title, summary, fullReport, attachment);
            }
            return sent;
        }

        private Collection<ReportingListener> getListeners() {
            return getBean(ReportService.class).listeners;
        }
    }

}

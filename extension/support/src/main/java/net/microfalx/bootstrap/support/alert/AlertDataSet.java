package net.microfalx.bootstrap.support.alert;

import net.microfalx.argus.api.IssueService;
import net.microfalx.bootstrap.dataset.DataSetFactory;
import net.microfalx.bootstrap.dataset.PojoDataSet;
import net.microfalx.bootstrap.model.Filter;
import net.microfalx.bootstrap.model.Metadata;
import net.microfalx.bootstrap.model.PojoField;
import net.microfalx.lang.annotation.Provider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Provider
public class AlertDataSet extends PojoDataSet<Alert, PojoField<Alert>, String> {

    private static final int HISTORY_DAYS = 1;

    public AlertDataSet(DataSetFactory<Alert, PojoField<Alert>, String> factory, Metadata<Alert, PojoField<Alert>, String> metadata) {
        super(factory, metadata);
    }

    @Override
    protected Optional<Alert> doFindById(String id) {
        try {
            return Optional.ofNullable(Alert.from(getIssueService().getAlert(id)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    @Override
    protected Page<Alert> doFindAll(Pageable pageable, Filter filterable) {
        IssueService issueService = getIssueService();
        LocalDateTime now = LocalDateTime.now();
        // active alerts take precedence over the stored ones with the same identifier
        Map<String, net.microfalx.argus.api.Alert> alertsById = Stream.concat(
                        issueService.getAlerts(now.minusDays(HISTORY_DAYS), now).stream(),
                        issueService.getActiveAlerts().stream())
                .collect(Collectors.toMap(net.microfalx.argus.api.Alert::getId, alert -> alert,
                        (stored, active) -> active, LinkedHashMap::new));
        List<Alert> alerts = alertsById.values().stream().map(Alert::from).collect(Collectors.toList());
        return getPage(alerts, pageable, filterable);
    }

    private IssueService getIssueService() {
        return IssueService.getInstance();
    }
}

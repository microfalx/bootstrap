package net.microfalx.bootstrap.support.issue;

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
public class IssueDataSet extends PojoDataSet<Issue, PojoField<Issue>, String> {

    private static final int HISTORY_DAYS = 1;

    public IssueDataSet(DataSetFactory<Issue, PojoField<Issue>, String> factory,
                        Metadata<Issue, PojoField<Issue>, String> metadata) {
        super(factory, metadata);
    }

    @Override
    protected Optional<Issue> doFindById(String id) {
        try {
            return Optional.ofNullable(Issue.from(getIssueService().getIssue(id)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    @Override
    protected Page<Issue> doFindAll(Pageable pageable, Filter filterable) {
        IssueService issueService = getIssueService();
        LocalDateTime now = LocalDateTime.now();
        // active issues take precedence over the stored ones with the same identifier
        Map<String, net.microfalx.argus.api.Issue> issuesById = Stream.concat(
                        issueService.getIssues(now.minusDays(HISTORY_DAYS), now).stream(),
                        issueService.getActiveIssues().stream())
                .collect(Collectors.toMap(net.microfalx.argus.api.Issue::getId, issue -> issue,
                        (stored, active) -> active, LinkedHashMap::new));
        List<Issue> issues = issuesById.values().stream().map(Issue::from).collect(Collectors.toList());
        return getPage(issues, pageable, filterable);
    }

    private IssueService getIssueService() {
        return IssueService.getInstance();
    }
}

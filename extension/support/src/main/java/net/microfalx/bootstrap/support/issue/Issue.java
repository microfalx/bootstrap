package net.microfalx.bootstrap.support.issue;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import net.microfalx.bootstrap.dataset.Alert;
import net.microfalx.bootstrap.dataset.annotation.Formattable;
import net.microfalx.bootstrap.dataset.annotation.OrderBy;
import net.microfalx.bootstrap.dataset.model.Formatters;
import net.microfalx.bootstrap.dataset.model.IdentityAware;
import net.microfalx.bootstrap.model.Field;
import net.microfalx.bootstrap.support.util.AcknowledgedAtTooltip;
import net.microfalx.lang.ClassUtils;
import net.microfalx.lang.annotation.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

/**
 * A model for an {@link net.microfalx.argus.api.Issue}.
 * <p>
 * The columns follow the Issues dashboard in Spring Boot Admin (Argus), except that the name, description and
 * attributes are kept as separate columns, so they can be filtered individually.
 */
@Getter
@Setter
@ToString
@Name("Issues")
@ReadOnly
public class Issue extends IdentityAware<String> {

    @Position(1)
    @Description("The type (category) of the issue")
    @Width("100px")
    private net.microfalx.argus.api.Issue.Type type;

    @Position(2)
    @Description("The severity of the issue")
    @Width("80px")
    @OrderBy(OrderBy.Direction.DESC)
    @Formattable(alert = SeverityAlertProvider.class)
    private net.microfalx.argus.api.Issue.Severity severity;

    @Position(3)
    @Description("The module which reported the issue")
    @Width("100px")
    private String module;

    @Position(4)
    @Name
    @Label("Description")
    @Description("The description of the issue")
    @Width("50%")
    private String name;

    @Position(20)
    @Label(value = "Pending", group = "Occurrences")
    @Description("The number of times the issue was detected since the last acknowledgement")
    @Width("70px")
    @Formattable(unit = Formattable.Unit.COUNT)
    private int pendingOccurrences;

    @Position(21)
    @Label(value = "Total", group = "Occurrences")
    @Description("The total number of times the issue was detected")
    @Width("70px")
    @Formattable(unit = Formattable.Unit.COUNT)
    private int totalOccurrences;

    @Position(30)
    @Label(value = "First", group = "Detected")
    @Description("The time when the issue was detected for the first time")
    @Width("80px")
    @CreatedDate
    @CreatedAt
    @Formattable(tooltip = Formatters.CreatedAtTooltip.class, elapsed = true)
    private LocalDateTime createdAt;

    @Position(31)
    @Label(value = "Last", group = "Detected")
    @Description("The last time when the issue was detected")
    @Width("80px")
    @OrderBy(OrderBy.Direction.DESC)
    @Formattable(tooltip = Formatters.ModifiedAtTooltip.class, elapsed = true)
    @LastModifiedDate
    @ModifiedAt
    @Timestamp
    private LocalDateTime modifiedAt;

    @Position(40)
    @Label("Last Ack.")
    @Description("The last time when the issue was acknowledged")
    @Width("100px")
    @Formattable(tooltip = AcknowledgedAtTooltip.class, elapsed = true, nullValue = AcknowledgedAtTooltip.NEVER)
    private LocalDateTime acknowledgedAt;

    @Position(200)
    @Label("Ack.")
    @Description("Indicates whether the issue has been acknowledged")
    @Visible(modes = Visible.Mode.VIEW)
    private boolean acknowledged;

    @Position(201)
    @Label("Exception Class")
    @Description("The class of the exception which caused the issue, if any")
    @Visible(modes = Visible.Mode.VIEW)
    private String throwableClass;

    @Position(500)
    @Description("The description of the issue")
    @Width("30%")
    @Visible(false)
    private String description;

    @Position(501)
    @Description("The attributes associated with the issue")
    @Width("20%")
    @Visible(false)
    private String attributes;

    public static Issue from(net.microfalx.argus.api.Issue issue) {
        if (issue == null) return null;
        Issue model = new Issue();
        model.setId(issue.getId());
        model.setName(issue.getName());
        model.setModule(issue.getModule());
        model.setType(issue.getType());
        model.setSeverity(issue.getSeverity());
        model.setAcknowledged(issue.isAcknowledged());
        model.setAcknowledgedAt(issue.getAcknowledgedAt());
        model.setPendingOccurrences(issue.getPendingOccurrences());
        model.setTotalOccurrences(issue.getTotalOccurrences());
        model.setDescription(issue.getDescription());
        model.setThrowableClass(issue.getThrowableClass() != null
                ? ClassUtils.getCompactName(issue.getThrowableClass()) : null);
        model.setCreatedAt(issue.getCreatedAt());
        model.setModifiedAt(issue.getModifiedAt());
        model.setAttributes(issue.getAttributesDescription());
        return model;
    }

    /**
     * Colors the severity the same way as the Issues dashboard in Spring Boot Admin.
     */
    public static class SeverityAlertProvider implements Formattable.AlertProvider<Issue, Field<Issue>,
            net.microfalx.argus.api.Issue.Severity> {

        @Override
        public Alert provide(net.microfalx.argus.api.Issue.Severity value, Field<Issue> field, Issue model) {
            if (value == null) return Alert.builder().type(Alert.Type.LIGHT).build();
            Alert.Type type = switch (value) {
                case CRITICAL, HIGH -> Alert.Type.DANGER;
                case MEDIUM -> Alert.Type.WARNING;
                case LOW -> Alert.Type.INFO;
                case NOTICE -> Alert.Type.SECONDARY;
            };
            return Alert.builder().type(type).build();
        }
    }
}

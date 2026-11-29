package net.microfalx.bootstrap.support.alert;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import net.microfalx.argus.api.LoggerEvent;
import net.microfalx.bootstrap.dataset.annotation.Formattable;
import net.microfalx.bootstrap.dataset.annotation.OrderBy;
import net.microfalx.bootstrap.dataset.model.Formatters;
import net.microfalx.bootstrap.dataset.model.IdentityAware;
import net.microfalx.bootstrap.model.Field;
import net.microfalx.bootstrap.support.issue.AcknowledgedAtTooltip;
import net.microfalx.lang.ClassUtils;
import net.microfalx.lang.annotation.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

/**
 * A model for an {@link net.microfalx.argus.api.Alert}.
 * <p>
 * The columns follow the Alerts dashboard in Spring Boot Admin (Argus).
 */
@Getter
@Setter
@ToString
@Name("Alerts")
@ReadOnly
public class Alert extends IdentityAware<String> {

    @Position(1)
    @Label("Failure Type")
    @Description("The type of the failure which triggered the alert")
    @Width("100px")
    @Formattable(tooltip = FailureClassTooltip.class)
    private String failureType;

    @Position(2)
    @Description("The severity of the alert")
    @Width("80px")
    @OrderBy(OrderBy.Direction.DESC)
    @Formattable(alert = SeverityAlertProvider.class)
    private net.microfalx.argus.api.Alert.Severity severity;

    @Position(3)
    @Name
    @Description("The message associated with the alert")
    @Width("50%")
    private String message;

    @Position(20)
    @Label(value = "Pending", group = "Occurrences")
    @Description("The number of times the alert fired since the last acknowledgement")
    @Width("70px")
    @Formattable(unit = Formattable.Unit.COUNT)
    private int pendingOccurrences;

    @Position(21)
    @Label(value = "Total", group = "Occurrences")
    @Description("The total number of times the alert fired")
    @Width("70px")
    @Formattable(unit = Formattable.Unit.COUNT)
    private int totalOccurrences;

    @Position(30)
    @Label(value = "First", group = "Detected")
    @Description("The time when the alert started to fire")
    @Width("80px")
    @CreatedDate
    @CreatedAt
    @Formattable(tooltip = Formatters.CreatedAtTooltip.class, elapsed = true)
    private LocalDateTime createdAt;

    @Position(31)
    @Label(value = "Last", group = "Detected")
    @Description("The last time when the alert fired")
    @Width("80px")
    @OrderBy(OrderBy.Direction.DESC)
    @Formattable(tooltip = Formatters.ModifiedAtTooltip.class, elapsed = true)
    @LastModifiedDate
    @ModifiedAt
    @Timestamp
    private LocalDateTime modifiedAt;

    @Position(40)
    @Label("Last Acknowledged")
    @Description("The last time when the alert was acknowledged")
    @Width("100px")
    @Formattable(tooltip = AcknowledgedAtTooltip.class, elapsed = true, nullValue = AcknowledgedAtTooltip.NEVER)
    private LocalDateTime acknowledgedAt;

    @Position(200)
    @Label("Ack.")
    @Description("Indicates whether the alert has been acknowledged")
    @Visible(modes = Visible.Mode.VIEW)
    private boolean acknowledged;

    @Position(201)
    @Label("Exception Class")
    @Description("The class of the exception which triggered the alert, if any")
    @Visible(modes = Visible.Mode.VIEW)
    private String failureClass;

    @Position(202)
    @Description("The logger level of the event which triggered the alert")
    @Visible(false)
    private LoggerEvent.Level level;

    @Position(203)
    @Visible(false)
    private String failureStackTrace;

    public static Alert from(net.microfalx.argus.api.Alert alert) {
        if (alert == null) return null;
        Alert model = new Alert();
        model.setId(alert.getId());
        model.setCreatedAt(alert.getCreatedAt());
        model.setModifiedAt(alert.getModifiedAt());
        model.setLevel(alert.getLevel());
        model.setSeverity(alert.getLevel() != null ? alert.getSeverity() : net.microfalx.argus.api.Alert.Severity.INFO);
        model.setMessage(alert.getMessage());
        model.setAcknowledged(alert.isAcknowledged());
        model.setAcknowledgedAt(alert.getAcknowledgedAt());
        model.setFailureType(alert.getFailureType());
        model.setFailureClass(ClassUtils.getCompactName(alert.getFailureClass()));
        model.setFailureStackTrace(alert.getFailureStackTrace());
        model.setPendingOccurrences(alert.getPendingOccurrences());
        model.setTotalOccurrences(alert.getTotalOccurrences());
        return model;
    }

    /**
     * Shows the class of the failure when hovering over the failure type.
     */
    public static class FailureClassTooltip implements Formattable.TooltipProvider<Alert, Field<Alert>, String> {

        @Override
        public String provide(String value, Field<Alert> field, Alert model) {
            return model.getFailureClass();
        }
    }

    /**
     * Colors the severity the same way as the Alerts dashboard in Spring Boot Admin.
     */
    public static class SeverityAlertProvider implements Formattable.AlertProvider<Alert, Field<Alert>,
            net.microfalx.argus.api.Alert.Severity> {

        @Override
        public net.microfalx.bootstrap.dataset.Alert provide(net.microfalx.argus.api.Alert.Severity value,
                                                             Field<Alert> field, Alert model) {
            net.microfalx.bootstrap.dataset.Alert.Type type = switch (value != null ? value
                    : net.microfalx.argus.api.Alert.Severity.INFO) {
                case ERROR -> net.microfalx.bootstrap.dataset.Alert.Type.DANGER;
                case WARN -> net.microfalx.bootstrap.dataset.Alert.Type.WARNING;
                case INFO -> net.microfalx.bootstrap.dataset.Alert.Type.SECONDARY;
            };
            return net.microfalx.bootstrap.dataset.Alert.builder().type(type).build();
        }
    }
}

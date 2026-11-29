package net.microfalx.bootstrap.support.issue;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import net.microfalx.bootstrap.dataset.annotation.Formattable;
import net.microfalx.bootstrap.dataset.annotation.OrderBy;
import net.microfalx.bootstrap.dataset.model.Formatters;
import net.microfalx.bootstrap.dataset.model.IdentityAware;
import net.microfalx.lang.ClassUtils;
import net.microfalx.lang.annotation.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@Name("Issues")
@ReadOnly
public class Issue extends IdentityAware<String> {

    @Position(3)
    @Name
    @Description("The name of the issue")
    @Width("20%")
    private String name;

    @Position(5)
    @Description("The module which reported the issue")
    @Width("100px")
    private String module;

    @Position(10)
    @Description("The type (category) of the issue")
    @Width("100px")
    private net.microfalx.argus.api.Issue.Type type;

    @Position(11)
    @Description("The severity of the issue")
    @Width("70px")
    private net.microfalx.argus.api.Issue.Severity severity;

    @Position(15)
    @Label(value = "Ack.")
    @Description("Indicates whether the issue has been acknowledged")
    @Width("60px")
    private boolean acknowledged;

    @Position(20)
    @Description("The number of times the issue was detected")
    @Width("80px")
    @Formattable(unit = Formattable.Unit.COUNT)
    private int occurrences;

    @Position(31)
    @Label(value = "Exception Class")
    @Description("The class of the exception which caused the issue, if any")
    @Width("120px")
    private String throwableClass;

    @Position(100)
    @Label(value = "First Detected")
    @Description("The time when the issue was detected for the first time")
    @Width("80px")
    @CreatedDate
    @CreatedAt
    @Formattable(tooltip = Formatters.CreatedAtTooltip.class, elapsed = true)
    private LocalDateTime createdAt;

    @Position(101)
    @Label(value = "Last Detected")
    @Description("The last time when the issue was detected")
    @Width("80px")
    @OrderBy(OrderBy.Direction.DESC)
    @Formattable(tooltip = Formatters.ModifiedAtTooltip.class, elapsed = true)
    @LastModifiedDate
    @ModifiedAt
    @Timestamp
    private LocalDateTime modifiedAt;

    @Position(300)
    @Description("The description of the issue")
    @Width("20%")
    private String description;

    @Position(200)
    @Visible(value = false)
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
        model.setOccurrences(issue.getOccurrences());
        model.setDescription(issue.getDescription());
        model.setThrowableClass(issue.getThrowableClass() != null
                ? ClassUtils.getCompactName(issue.getThrowableClass()) : null);
        model.setCreatedAt(issue.getCreatedAt());
        model.setModifiedAt(issue.getModifiedAt());
        model.setAttributes(issue.getAttributesDescription());
        return model;
    }
}

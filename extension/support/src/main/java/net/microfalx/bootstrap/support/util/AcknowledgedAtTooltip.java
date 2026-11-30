package net.microfalx.bootstrap.support.util;

import net.microfalx.bootstrap.dataset.annotation.Formattable;
import net.microfalx.bootstrap.model.Field;
import net.microfalx.lang.FormatterUtils;

import java.time.LocalDateTime;

import static net.microfalx.lang.FormatterUtils.formatElapsed;

/**
 * A tooltip for the time when an issue or an alert was last acknowledged.
 *
 * @param <M> the model type
 */
public class AcknowledgedAtTooltip<M> implements Formattable.TooltipProvider<M, Field<M>, LocalDateTime> {

    /**
     * The text displayed when an issue or alert was never acknowledged.
     */
    public static final String NEVER = "Never";

    @Override
    public String provide(LocalDateTime value, Field<M> field, M model) {
        if (value == null) return "Never acknowledged";
        return "Acknowledged <b>" + formatElapsed(value, null, true) + "</b> <i>("
                + FormatterUtils.formatDateTime(value) + ")</i>";
    }
}

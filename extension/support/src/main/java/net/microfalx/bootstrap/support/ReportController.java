package net.microfalx.bootstrap.support;

import net.microfalx.argus.report.Report;
import net.microfalx.argus.spring.report.ReportHelper;
import net.microfalx.bootstrap.security.SecurityContext;
import net.microfalx.bootstrap.support.report.ReportService;
import net.microfalx.bootstrap.web.application.ApplicationService;
import net.microfalx.bootstrap.web.application.Theme;
import net.microfalx.bootstrap.web.application.annotation.SystemTheme;
import net.microfalx.bootstrap.web.controller.AnonymousController;
import net.microfalx.bootstrap.web.controller.PageController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

/**
 * Renders the current report (or one of its fragments); the request mappings are inherited from
 * {@link net.microfalx.argus.spring.report.ReportController}.
 */
@Controller
@RequestMapping(value = net.microfalx.argus.spring.report.ReportController.PATH)
@SystemTheme
public class ReportController extends PageController implements AnonymousController,
        net.microfalx.argus.spring.report.ReportController {

    @Autowired private ReportService reportService;
    @Autowired private ApplicationService applicationService;

    private final ReportHelper helper = new ReportHelper(this::createReport, this::checkToken);

    @Override
    public ResponseEntity<StreamingResponseBody> home(boolean dynamic, boolean secure, String token, String theme,
                                                      String navTheme, boolean navCollapsed) {
        return helper.home(dynamic, secure, token, theme, navTheme, navCollapsed);
    }

    @Override
    public ResponseEntity<StreamingResponseBody> fragment(String id, boolean dynamic, boolean secure, String token) {
        return helper.fragment(id, dynamic, secure, token);
    }

    private void checkToken(String token) {
        // admins can access the report without a token
        if (SecurityContext.get().hasRole("admin")) return;
        // everybody else needs a valid secret key
        if (!reportService.isValid(token)) {
            throw new SecurityException("Invalid secret key provided");
        }
    }

    private Report createReport() {
        Report report = reportService.createReport();
        Theme theme = applicationService.getCurrentTheme();
        report.setTheme(theme.isLight() ? Report.Theme.LIGHT : Report.Theme.DARK);
        return report;
    }
}

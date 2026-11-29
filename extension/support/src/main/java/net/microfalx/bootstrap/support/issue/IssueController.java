package net.microfalx.bootstrap.support.issue;

import net.microfalx.argus.api.IssueService;
import net.microfalx.bootstrap.dataset.DataSetService;
import net.microfalx.bootstrap.dataset.annotation.DataSet;
import net.microfalx.bootstrap.help.annotation.Help;
import net.microfalx.bootstrap.model.Field;
import net.microfalx.bootstrap.web.component.*;
import net.microfalx.bootstrap.web.dataset.DataSetController;
import net.microfalx.bootstrap.web.util.JsonResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import static net.microfalx.lang.StringUtils.isNotEmpty;

@Controller
@RequestMapping(value = "/support/issue")
@DataSet(model = Issue.class, viewTemplate = "support/view_issue", viewClasses = "modal-xl",
        defaultQuery = "acknowledged = false")
@Help("support/issue")
public class IssueController extends DataSetController<Issue, String> {

    public IssueController(DataSetService dataSetService) {
        super(dataSetService);
    }

    @PostMapping("acknowledge")
    @ResponseBody
    public JsonResponse<?> acknowledge() {
        long count = getIssueService().acknowledgeIssues();
        return JsonResponse.success(count + " issues have been acknowledged");
    }

    @PostMapping("{id}/acknowledge")
    @ResponseBody
    public JsonResponse<?> acknowledge(@PathVariable("id") String id) {
        boolean acknowledged = getIssueService().acknowledgeIssue(id);
        return JsonResponse.success(acknowledged ? "Issue has been acknowledged"
                : "Issue does not exist or it was already acknowledged");
    }

    @PostMapping("clear")
    @ResponseBody
    public JsonResponse<?> clear() {
        long count = getIssueService().clearIssues();
        return JsonResponse.success(count + " issues have been removed");
    }

    @Override
    protected void beforeView(net.microfalx.bootstrap.dataset.DataSet<Issue, Field<Issue>, String> dataSet,
                              Model controllerModel, Issue dataSetModel) {
        super.beforeView(dataSet, controllerModel, dataSetModel);
        if (dataSetModel == null) return;
        controllerModel.addAttribute("issueClass", getIssueClass(dataSetModel.getSeverity()));
        net.microfalx.argus.api.Issue issue = getIssueService().getIssue(dataSetModel.getId());
        if (issue == null) return;
        controllerModel.addAttribute("issue", issue);
        if (!issue.getAttributes().isEmpty()) controllerModel.addAttribute("attributes", issue.getAttributes());
        if (isNotEmpty(issue.getDescription())) controllerModel.addAttribute("description", issue.getDescription());
    }

    @Override
    protected void updateToolbar(Toolbar toolbar) {
        super.updateToolbar(toolbar);
        toolbar.add(new Button().setAction("issue.acknowledge").setText("Acknowledge").setIcon("fa-solid fa-thumbs-up")
                .setDescription("Acknowledges all active issues"));
        toolbar.add(new Button().setAction("issue.clear").setText("Clear").setIcon("fa-solid fa-broom")
                .setDescription("Removes all issues"));
    }

    @Override
    protected void updateActions(Menu menu) {
        super.updateActions(menu);
        menu.add(new Item().setAction("dataset.view").setText("View").setIcon("fa-solid fa-eye")
                .setDescription("Views the issue"));
        menu.add(new Separator());
        menu.add(new Item().setAction("issue.acknowledge_one").setText("Acknowledge").setIcon("fa-solid fa-thumbs-up")
                .setDescription("Acknowledges the issue"));
    }

    private String getIssueClass(net.microfalx.argus.api.Issue.Severity severity) {
        if (severity == null) return "alert-secondary";
        return switch (severity) {
            case CRITICAL, HIGH -> "alert-danger";
            case MEDIUM -> "alert-warning";
            case LOW -> "alert-info";
            case NOTICE -> "alert-secondary";
        };
    }

    private IssueService getIssueService() {
        return IssueService.getInstance();
    }
}

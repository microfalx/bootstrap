package net.microfalx.bootstrap.support.alert;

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

import static net.microfalx.lang.TextUtils.abbreviate;

@Controller
@RequestMapping(value = "/support/alert")
@DataSet(model = Alert.class, viewTemplate = "support/view_alert", viewClasses = "modal-xl", defaultQuery = "acknowledged = false")
@Help("support/alert")
public class AlertController extends DataSetController<Alert, String> {

    private static final int MESSAGE_MAX_LENGTH = 100;

    public AlertController(DataSetService dataSetService) {
        super(dataSetService);
    }

    @PostMapping("acknowledge")
    @ResponseBody
    public JsonResponse<?> acknowledge() {
        long count = getIssueService().acknowledgeAlerts();
        return JsonResponse.success(count + " alerts have been acknowledged");
    }

    @PostMapping("{id}/acknowledge")
    @ResponseBody
    public JsonResponse<?> acknowledge(@PathVariable("id") String id) {
        boolean acknowledged = getIssueService().acknowledgeAlert(id);
        return JsonResponse.success(acknowledged ? "Alert has been acknowledged"
                : "Alert does not exist or it was already acknowledged");
    }

    @PostMapping("clear")
    @ResponseBody
    public JsonResponse<?> clear() {
        long count = getIssueService().clearAlerts();
        return JsonResponse.success(count + " alerts have been removed");
    }

    @Override
    protected void beforeView(net.microfalx.bootstrap.dataset.DataSet<Alert, Field<Alert>, String> dataSet, Model controllerModel, Alert dataSetModel) {
        super.beforeView(dataSet, controllerModel, dataSetModel);
        if (dataSetModel == null) return;
        boolean error = dataSetModel.getSeverity() == net.microfalx.argus.api.Alert.Severity.ERROR;
        controllerModel.addAttribute("alertClass", error ? "alert-danger" : "alert-warning");
        net.microfalx.argus.api.Alert alert = getIssueService().getAlert(dataSetModel.getId());
        if (alert == null) return;
        controllerModel.addAttribute("alert", alert);
        controllerModel.addAttribute("message", abbreviate(alert.getMessage(), MESSAGE_MAX_LENGTH));
        controllerModel.addAttribute("stackTrace", alert.getFailureStackTrace());
    }

    @Override
    protected void updateToolbar(Toolbar toolbar) {
        super.updateToolbar(toolbar);
        toolbar.add(new Button().setAction("alert.acknowledge").setText("Acknowledge").setIcon("fa-solid fa-thumbs-up")
                .setDescription("Acknowledges all pending alerts"));
        toolbar.add(new Button().setAction("alert.clear").setText("Clear").setIcon("fa-solid fa-broom")
                .setDescription("Removes all alerts"));
    }

    @Override
    protected void updateActions(Menu menu) {
        super.updateActions(menu);
        menu.add(new Item().setAction("dataset.view").setText("View").setIcon("fa-solid fa-eye")
                .setDescription("Views the alert"));
        menu.add(new Separator());
        menu.add(new Item().setAction("alert.acknowledge_one").setText("Acknowledge").setIcon("fa-solid fa-thumbs-up")
                .setDescription("Acknowledges the alert"));
    }

    private IssueService getIssueService() {
        return IssueService.getInstance();
    }
}

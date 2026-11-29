Application.bind("alert.acknowledge", function () {
    DataSet.post("acknowledge", {}, function (json) {
        Application.showInfoAlert("Alerts", json.message);
        Utils.defer(DataSet.refresh, 2000);
    }, {dataType: "json"});
});

Application.bind("alert.acknowledge_one", function () {
    DataSet.post(DataSet.getId() + "/acknowledge", {}, function (json) {
        Application.showInfoAlert("Alerts", json.message);
        Utils.defer(DataSet.refresh, 2000);
    }, {dataType: "json"});
});

Application.bind("alert.clear", function () {
    Application.question("Alerts", "Are you sure you want to clear all alerts?", function () {
        DataSet.post("clear", {}, function (json) {
            Application.showInfoAlert("Alerts", json.message);
            Utils.defer(DataSet.refresh, 2000);
        }, {dataType: "json"});
    });
});

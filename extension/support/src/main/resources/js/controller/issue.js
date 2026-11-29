Application.bind("issue.acknowledge", function () {
    DataSet.post("acknowledge", {}, function (json) {
        Application.showInfoAlert("Issues", json.message);
        Utils.defer(DataSet.refresh, 2000);
    }, {dataType: "json"});
});

Application.bind("issue.acknowledge_one", function () {
    DataSet.post(DataSet.getId() + "/acknowledge", {}, function (json) {
        Application.showInfoAlert("Issues", json.message);
        Utils.defer(DataSet.refresh, 2000);
    }, {dataType: "json"});
});

Application.bind("issue.clear", function () {
    Application.question("Issues", "Are you sure you want to clear all issues?", function () {
        DataSet.post("clear", {}, function (json) {
            Application.showInfoAlert("Issues", json.message);
            Utils.defer(DataSet.refresh, 2000);
        }, {dataType: "json"});
    });
});

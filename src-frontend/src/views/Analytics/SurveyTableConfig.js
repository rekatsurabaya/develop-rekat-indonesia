export const columns = [
  {
    dataField: "action",
    text: "Action",
    sort: false,
  },
  {
    dataField: "userId",
    text: "Applicant ID",
    sort: true,
  },
  {
    dataField: "caseId",
    text: "Survey ID",
    sort: true,
    sortFunc: (a, b, order) => {
      if (order === "asc") {
        return a - b;
      } else {
        return b - a;
      }
    },
  },
  // {
  //   dataField: "userName",
  //   text: "User Name",
  //   sort: true,
  // },
  {
    dataField: "healthWorkerUserName",
    text: "Health Worker User Name",
    sort: true,
  },
  {
    dataField: "healthWorkerId",
    text: "HealthWorker ID",
    sort: true,
  },
  {
    dataField: "createdDate",
    text: "Created Date",
    sort: true,
  },
  {
    dataField: "surveyName",
    text: "Survey Name",
    sort: true,
  },
  {
    dataField: "channelType",
    text: "Channel Type",
    sort: true,
  },

  {
    dataField: "viewmore",
    text: "View More",
  },
];

export const surveyTableModal = [
  {
    dataField: "queName",
    text: "Survey Question",
  },

  {
    dataField: "queResp",
    text: "Survey Response",
  },
];

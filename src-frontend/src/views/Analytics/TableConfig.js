import React from "react";
import { Trans } from "react-i18next";
// export const columns = [
//     {
//         dataField: 'caseId',
//         text: <Trans>Case ID</Trans>,
//         sort: true
//     },
//     {
//         dataField: 'userId',
//         text: <Trans>Applicant ID</Trans>,
//         sort: true
//     },
//     {
//         dataField: 'createdDate',
//         text: <Trans>Created Date</Trans>,
//         sort: true
//     },
//     {
//         dataField: 'serviceName',
//         text: <Trans>Service Name</Trans>,
//         sort: true
//     },
// ];

export const columns = [
  {
    dataField: "caseId",
    text: "Case ID",
    sort: true,
  },
  {
    dataField: "userId",
    text: "Applicant ID",
    sort: true,
  },
  {
    dataField: "healthWorkerUsername",
    text: "HealthWorker Username",
    sort: true,
  },
  {
    dataField: "healthWorkerId",
    text: "HealthWorker ID",
    sort: true,
  },
  /*{
        dataField: 'createdDate',
        text: 'Created Date',
        sort: true
    },*/
  {
    dataField: "createdDate",
    text: "Reported Date",
    sort: true,
  },
  {
    dataField: "validationdate",
    text: "Validation Date",
    sort: true,
  },
  {
    dataField: "caseclosuredate",
    text: "Case Closure Date",
    sort: true,
  },
  // {
  //   dataField: "serviceName",
  //   text: "Service Name",
  //   sort: true,
  // },
  {
    dataField: "channelType",
    text: "Channel Type",
    sort: true,
  },
];

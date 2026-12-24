import * as URL from "../../services/urls";
import API from "../../services";
import { columns } from "./AttendanceReportConfig";
import moment from "moment";

const getAttendanceReportData = (
  UUID,
  globalData,
  setAttendanceReportData,
  setLoading,
  flag
) => {
  let requestParam = {
    communityId: UUID,
    limitFrom: flag == "LoadAll" ? null : 0,
    limitTo: flag == "LoadAll" ? null : 99,
    fromDate: globalData?.dateFilter?.from
      ? globalData?.dateFilter?.from + "T00:00:00"
      : null,
    toDate: globalData?.dateFilter?.toDate
      ? globalData?.dateFilter?.toDate + "T23:59:59"
      : null,
  };
  API.post(URL.AttendanceReport, requestParam)
    .then((response) => {
      setLoading(false);
      setAttendanceReportData(response.data);
    })
    .catch(() => {
      setLoading(false);
      setAttendanceReportData([]);
    });
};

const tConvertcols = (t, p_cols) => {
  return p_cols.map((e) => {
    return { ...e, text: t(e.text) };
  });
};

const renderTableColumn = (t) => {
  let updatedColumns = [];
  let aCols = tConvertcols(t, columns.slice());
  updatedColumns = columns.map((col, index) => {
    if (
      col.dataField === "userCheckedIn" ||
      col.dataField === "userCheckedOut"
    ) {
      const format1 = "DD-MMM-YYYY HH:mm a";
      return {
        ...col,
        formatter: (cell, row, rowIndex, formatExtraData) => {
          return cell != null ? t(moment(cell).format(format1)) : "NA";
        },
      };
    }
    if (
      col.dataField === "checkinAddress" ||
      col.dataField === "checkoutAddress"
    ) {
      return {
        ...col,
        formatter: (cell, row, rowIndex, formatExtraData) => {
          return cell != null ? t(cell) : "NA";
        },
      };
    }

    return col;
  });

  return updatedColumns;
};

export const AttendanceReportUtils = {
  getAttendanceReportData: getAttendanceReportData,
  renderTableColumn: renderTableColumn,
};

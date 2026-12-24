import * as URL from "../../services/urls";
import API from "../../services";
import { columns } from "./ReportStatisticsConfig";

const getReportStatisticData = (
    UUID,
    globalData,
    setReportStatisticData,
    setLoading,
    flag) => {
    let requestParam = {
        communityId: UUID,
        globalFilters:{ 
            dateFilter:{ 
                from: globalData?.dateFilter?.from ? globalData?.dateFilter?.from + "T00:00:00" : null, 
                to: globalData?.dateFilter?.toDate ? globalData?.dateFilter?.toDate + "T23:59:59" : null
            },
        },
        limitFrom: flag=="LoadAll" ? null : 0,
        limitTo: flag=="LoadAll" ? null : 99,
        roleType: [ 
            "Admin", 
            "Health Worker", 
            "SuperAdmin"
        ] 
    }
    API.post(URL.assistedUserSurveyCount, requestParam)
    .then(
        (response) => {
            setLoading(false)
            setReportStatisticData(response.data.data)
        }
    ).catch((e) => {
        setLoading(false);
        setReportStatisticData([])
    })
}

const tConvertcols = (t, p_cols) => {
    return p_cols.map((e) => {
        return { ...e, text: t(e.text) };
    });
};

const renderTableColumn = (t) => {
    let updatedColumns = [];
    let aCols = tConvertcols(t, columns.slice())
    updatedColumns = columns.map((col, index) => {
        return col;
    });

    return updatedColumns;
};


export const ReportStatisticUtils = {
    getReportStatisticData: getReportStatisticData,
    renderTableColumn: renderTableColumn
}
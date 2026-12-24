import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import { Trans, useTranslation } from "react-i18next";
import { Card, CardBody } from "reactstrap";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import API from "../../../services";
import { columns } from "./config";
import * as URL from "../../../services/urls";
import Loader from "../../../components/loaders/loader";
import { showAlert } from "../../../components/core/errorhandling";

const { ExportCSVButton } = CSVExport;
const { SearchBar } = Search;

const Applicants = ({ UUID, RoleName, languageId }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  const [noDataText, setnoDataText] = useState("No data found");
  const [openModal, setopenModal] = useState(false);
  const [tableData, settableData] = useState([]);
  const [seletedUser, setseletedUser] = useState("");
  const [UpdateUserModal, setUpdateModal] = useState(false);

  useEffect(() => {
    loadData();
  }, [UUID]);

  const loadData = () => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
    };

    let applicantAPI = API.post(URL.getReportedUserList, oRequest);
    let forumChatAPI = API.post(URL.getForumChatGroupByCommunityId, oRequest);

    Promise.all([applicantAPI, forumChatAPI])
      .then(([applicants, forumChat]) => {
        let data =
          applicants && applicants.data && Array.isArray(applicants.data.data)
            ? applicants.data.data
            : [];
        let forumData =
          forumChat && forumChat.data && Array.isArray(forumChat.data.data)
            ? forumChat.data.data
            : [];
        let tempArray = [];
        let txt = "";

        data.forEach((d) => {
          let grpName = forumData.filter((x) => x.id === parseInt(d.groupName));
          let object = {
            id: d.userId ? d.userId : "N/A",
            email: d.userName ? d.userName : "N/A",
            reports: d.reportedCount ? d.reportedCount : "N/A",
            reportedMessage: d.reportedMessage ? d.reportedMessage : "N/A",
            reportedBy: d.reportedByList
              ? d.reportedByList.join("\r\n")
              : "N/A",
            groupName: grpName
              ? grpName[0]
                ? grpName[0].groupName
                : "N/A"
              : "N/A",
            groupStatus: d.groupStatus ? d.groupStatus : "N/A",
          };
          tempArray.push(object);
        });
        settableData(tempArray);

        setLoading(false);
      })
      .catch((e) => {
        showAlert(e);
      });
  };

  const sizePerPageOptionRenderer = ({ text, page, onSizePerPageChange }) => (
    <li key={text} role="presentation" className="dropdown-item">
      {
        <a
          href="#"
          tabIndex="-1"
          role="menuitem"
          data-page={page}
          onMouseDown={(e) => {
            e.preventDefault();
            onSizePerPageChange(page);
          }}
        >
          {text}
        </a>
      }
    </li>
  );

  const paginationOption = {
    page: 1, // which page you want to show as default
    sizePerPageList: [
      {
        text: "50",
        value: 50,
      },
      {
        text: "100",
        value: 100,
      },
      {
        text: "All",
        value: tableData.length,
      },
    ], // you can change the dropdown list for size per page
    sizePerPage: 20, // which size per page you want to locate as default
    pageStartIndex: 1, // where to start counting the pages
    paginationSize: 3, // the pagination bar size.
    prePageText: t("Prev"), // Previous page button text
    nextPageText: t("Next"), // Next page button text
    firstPageText: t("First"), // First page button text
    lastPageText: t("Last"), // Last page button text
    showTotal: true,
    sizePerPageOptionRenderer,
  };

  const renderTableColumn = () => {
    let updatedColumns = [];
    updatedColumns = columns.map((col, index) => {
      return col;
    });
    return updatedColumns;
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4">
        <div className="row">
          <div className="col-12">
            <Card>
              <CardBody className="table_react_bootstrap responsive_table">
                <ToolkitProvider
                  keyField="username"
                  data={tableData}
                  columns={renderTableColumn()}
                  search
                >
                  {(props) => (
                    <div>
                      <div>
                        <div sm="6">
                          <h3 className="text-white">Reported Users</h3>
                          {/* <p className="text-white">
                            Brief instructions to team about how to approve
                            applicants and add them as new users.
                          </p> */}
                        </div>
                        <div sm="6" className="text-right">
                          <SearchBar {...props.searchProps} />
                        </div>
                      </div>
                      <BootstrapTable
                        {...props.baseProps}
                        bootstrap4
                        noDataIndication={<Trans>{noDataText}</Trans>}
                        pagination={paginationFactory(paginationOption)}
                        striped
                        hover
                        responsive
                        defaultSorted={defaultSorted}
                        wrapperClasses="table-responsive"
                        keyField="username"
                      />
                    </div>
                  )}
                </ToolkitProvider>
              </CardBody>
            </Card>
          </div>
        </div>
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    RoleName: communityData.roleName ? communityData.roleName : "",
    languageId: selectedLang ? selectedLang.languageId : 1,
  };
};

export default connect(mapStateToProps, null)(Applicants);

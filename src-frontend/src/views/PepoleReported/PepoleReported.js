import React, { useEffect, useState } from "react";
import * as URL from "../../services/urls";
import { logError } from "../../helper/auth";
import API from "../../services";
import { connect } from "react-redux";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import { useTranslation } from "react-i18next";
import { Container, Row } from "reactstrap";
import ToolkitProvider from "react-bootstrap-table2-toolkit";
import { columns } from "./config";
import Loader from "../../components/loaders/loader";

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId,
    languageId: selectedLang.languageId,
  };
};

const PepoleReported = ({ UUID, languageId }) => {
  const tConvertcols = (p_cols) => {
    return p_cols.map((e) => {
      return { ...e, text: t(e.text) };
    });
  };
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  const [dataNotAvaliable, setDataNotAvaliable] = useState("");
  const [aCols, setaCols] = useState(tConvertcols(columns.slice()));
  const [peopleReported, setPeopleReported] = useState([]);

  useEffect(() => {
    setLoading(true);

    let oRequest = {
      communityId: UUID,
      languageId,
    };

    let applicantAPI = API.post(URL.getReportedUserList, oRequest);
    let forumChatAPI = API.post(URL.getForumChatGroupByCommunityId, oRequest);

    Promise.all([applicantAPI, forumChatAPI])
      .then(([applicants, forumChat]) => {
        let data =
          applicants && applicants.data && Array.isArray(applicants.data.data)
            ? applicants.data.data
            : [];
        if (!data.length >= 0) {
          setDataNotAvaliable("No Data available");
        }
        let forumData =
          forumChat && forumChat.data && Array.isArray(forumChat.data.data)
            ? forumChat.data.data
            : [];
        let tempArray = [];
        let txt = "";

        data.forEach((d, index) => {
          let grpName = forumData.filter((x) => x.id === parseInt(d.groupName));
          let object = {
            id: index,
            applicantId: d.userId ? d.userId : "N/A",
            reports: d.reportedCount ? d.reportedCount : "N/A",
            reportedMessage: d.reportedMessage ? d.reportedMessage : "N/A",
            reportedBy: d.reportedByList ? d.reportedByList.join(",") : "N/A",
            groupName: grpName && grpName[0] ? grpName[0].groupName : "N/A",
            email: d.userName ? d.userName : "N/A",
          };
          tempArray.push(object);
        });
        setPeopleReported(...peopleReported, tempArray);
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        setDataNotAvaliable("Something is wrong");
        const errorObj = {
          component: "PepoleReported",
          method: "useEffect",
          error: e,
        };
        logError(errorObj);
      });
  }, []);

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
        text: "5",
        value: 5,
      },
      {
        text: "10",
        value: 10,
      },
      {
        text: "All",
        value: peopleReported.length,
      },
    ], // you can change the dropdown list for size per page
    sizePerPage: 10, // which size per page you want to locate as default
    pageStartIndex: 1, // where to start counting the pages
    paginationSize: 3, // the pagination bar size.
    prePageText: t("Prev"), // Previous page button text
    nextPageText: t("Next"), // Next page button text
    firstPageText: t("First"), // First page button text
    lastPageText: t("Last"), // Last page button text
    showTotal: true,
    sizePerPageOptionRenderer,
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Container className="pepole-reported">
        <Row className="pepole-reported-row">
          <div className="table_react_bootstrap responsive_table p-0px w-100">
            <ToolkitProvider
              keyField="id"
              data={peopleReported}
              columns={aCols}
            >
              {(props) => (
                <div>
                  <BootstrapTable
                    classes="pepole-reported-table"
                    key={Math.random() * 9999}
                    {...props.baseProps}
                    bootstrap4
                    noDataIndication={t(dataNotAvaliable)}
                    pagination={paginationFactory(paginationOption)}
                    striped
                    hover
                    responsive
                    defaultSorted={defaultSorted}
                    wrapperClasses="table-responsive"
                    exportCSV
                  />
                </div>
              )}
            </ToolkitProvider>
          </div>
        </Row>
      </Container>
    </>
  );
};

export default connect(mapStateToProps)(PepoleReported);

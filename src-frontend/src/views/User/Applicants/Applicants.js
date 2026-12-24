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
import { columns1 } from "./config";
import { columns2 } from "./config2";
import * as URL from "../../../services/urls";
import Loader from "../../../components/loaders/loader";
import { showAlert } from "../../../components/core/errorhandling";
import UpdateModal from "./UpdateModal";
import ComputServiceTab from "../../Indicators/ComputServiceTab";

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
      registrationInfoFlag: true,
      roleType: ["Applicant", "EU", "TGF"],
    };

    let applicantAPI = API.post(URL.getApplicantByCommunityId, oRequest);
    Promise.all([applicantAPI])
      .then(([applicants]) => {
        let data =
          applicants && applicants.data && Array.isArray(applicants.data.data)
            ? applicants.data.data
            : [];
        let tempArray = [];
        data.forEach((d) => {
          if (
            d.registrationInfoList.registrationInfo &&
            d.registrationInfoList.registrationInfo.length > 4
          ) {
            let object = {
              id: d.id,
              isUserApproved: d.isUserApproved,
              isUserDecline: d.isUserDecline,
            };
            d.registrationInfoList.registrationInfo.forEach((r) => {
              // If there is only one value for the field
              if (Object.values(r.optionMap).length === 0) {
                object[r.name] = r.response[0];
              }
              // If there are multiple values for the field
              else {
                object[r.name] = r.optionMap[r.response];
              }
            });
            tempArray.push(object);
          }
        });
        settableData(tempArray);

        setLoading(false);
      })
      .catch((e) => {
        showAlert(e);
      });
  };
  const updateStatus = (cell, row, rowIndex, formatExtraData) => {
    setseletedUser(row);
    setopenModal(!openModal);
    setUpdateModal(true);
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
    prePageText: "Prev", // Previous page button text
    nextPageText: "Next", // Next page button text
    firstPageText: "First", // First page button text
    lastPageText: "Last", // Last page button text
    showTotal: true,
    sizePerPageOptionRenderer,
  };

  const renderTableColumn = () => {
    let updatedColumns = [];
    var columns =
      UUID == "04f3a1d75961dc94d6cf2a32744aacc9" ? columns1 : columns2;
    updatedColumns = columns.map((col, index) => {
      if (col.dataField === "action") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <>
                <button
                  disabled={row.isUserApproved || row.isUserDecline}
                  className="btn btn-info"
                  onClick={() =>
                    updateStatus(cell, row, rowIndex, formatExtraData)
                  }
                >
                  Update Status
                </button>
              </>
            );
          },
        };
      }

      if (col.dataField === "status") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <label>
                {!row.isUserApproved
                  ? row.isUserDecline
                    ? "Declined"
                    : "In Review"
                  : "Registered"}
              </label>
            );
          },
        };
      }
      return col;
    });
    return updatedColumns;
  };

  const HandledUpdateModal = () => {
    setUpdateModal(false);
    setopenModal((prev) => !prev);
  };

  const updateUser = (p_val) => {
    if (
      p_val &&
      (seletedUser["What email can we use to reach you?"] ||
        seletedUser["What email can we use to reach you? "] ||
        seletedUser["Email"])
    ) {
      let oRequest = {
        userId: seletedUser["id"],
        isgnpUser: UUID == "04f3a1d75961dc94d6cf2a32744aacc9" ? true : false,
      };
      if (p_val.value == "Approved")
        oRequest["userName"] =
          seletedUser["What email can we use to reach you?"] ||
          seletedUser["What email can we use to reach you? "] ||
          seletedUser["Email"];
      let approveUser = API.post(
        p_val.value == "Approved" ? URL.approveUser : URL.declineUser,
        oRequest
      );
      Promise.all([approveUser])
        .then(([response]) => {
          setopenModal(false);
          // HandledUpdateModal();
          loadData();
        })
        .catch((e) => {
          console.log(e);
        });
    }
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
                          <h3 className="text-white">
                            {UUID == "04f3a1d75961dc94d6cf2a32744aacc9"
                              ? "Applicants to Voice+"
                              : "Applicants"}
                          </h3>
                          <p className="text-white">
                            Brief instructions to team about how to approve
                            applicants and add them as new users.
                          </p>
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
      <UpdateModal
        isOpen={openModal}
        HandledUpdateModal={HandledUpdateModal}
        updateUser={updateUser}
      />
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

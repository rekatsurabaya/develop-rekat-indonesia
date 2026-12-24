import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import { Trans } from "react-i18next";
import { Button, Card, CardBody } from "reactstrap";
import ToolkitProvider, { Search } from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import { columns } from "./SuperUserApprovalConfig";
import Loader from "../../../../components/loaders/loader";
import UpdateModal from "../../Applicants/UpdateModal";
import { logError } from "../../../../helper/auth";
import { successAlert } from "../../../../components/core/errorhandling";
const { SearchBar } = Search;

const SuperUserApproval = ({ UUID }) => {
  const [loading, setLoading] = useState(false);
  const [noDataText, setnoDataText] = useState("No Data Found");
  const [userInfo, setUserInfo] = useState([]);
  const [cols, setCols] = useState(columns);
  const [openModal, setopenModal] = useState(false);
  const [seletedUser, setseletedUser] = useState("");

  useEffect(() => {
    loadData(true);
  }, [UUID]);

  const loadData = (initalRender = false) => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      limitToApply: true,
      limitFrom: 0,
      limitTo: 1000,
    };

    API.post(URL.getRegAdminByCommunityId, oRequest)
      .then(({ data }) => {
        const usersData = data.data;
        const allColumns = [];
        if (usersData.length > 0) {
          const userDetailInfo = usersData.map((user) => {
            const regInfos =
              user?.registrationInfoList?.registrationInfoList
                ?.registrationInfo || [];
            const regInformation = {
              superUserId: user.id,
              superUserType: user.registrationInfoList.userType,
              email: user.userName,
              isUserApproved: user.isUserApproved,
              isUserDecline: user.isUserDecline,
            };
            regInfos.forEach((s) => {
              const recurssion = (regInfo) => {
                const responseValue =
                  regInfo.optionMap[regInfo.response[0]] || regInfo.response[0];
                regInformation[regInfo.name] = responseValue;
                if (
                  !allColumns.some(
                    (column) => column.dataField === regInfo.name
                  )
                ) {
                  allColumns.push({
                    text: regInfo.name,
                    dataField: regInfo.name,
                    sort: true,
                  });
                }
                if (regInfo.dependentQuestionsList) {
                  regInfo.dependentQuestionsList.forEach((d) => {
                    recurssion(d);
                  });
                }
              };
              recurssion(s);
            });

            return regInformation;
          });

          setUserInfo(userDetailInfo);
          if (initalRender) {
            const statusUpdate = cols.slice(3, 6);
            const remainingCols = cols.slice(0, 3);
            setCols([...remainingCols, ...allColumns, ...statusUpdate]);
          }
        } else {
          setnoDataText("No Data Found");
        }
        setLoading(false);
      })
      .catch((error) => {
        setLoading(false);
        const errorObj = {
          component: "Admin Approval",
          method: "loadData",
          error,
        };
        logError(errorObj);
        setnoDataText("Something Went Wrong");
      });
  };

  const updateStatus = (cell, row, rowIndex, formatExtraData) => {
    setseletedUser(row);
    setopenModal(!openModal);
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
        value: userInfo.length,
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
    const updatedColumns = cols.map((col, index) => {
      if (col.dataField === "action") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <>
                <Button
                  disabled={row.isUserApproved || row.isUserDecline}
                  variant="primary"
                  className="btn btn-info admin-approve-update-button"
                  onClick={() =>
                    updateStatus(cell, row, rowIndex, formatExtraData)
                  }
                >
                  Update Status
                </Button>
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
                  : "Approved"}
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
    setopenModal((prev) => !prev);
  };

  const updateUser = (p_val) => {
    let oRequest = {
      userId: seletedUser.superUserId,
      isgnpUser: false,
      userName: seletedUser.email,
    };

    API.post(
      p_val.value == "Approved" ? URL.approveUser : URL.declineUser,
      oRequest
    )
      .then(({ data }) => {
        successAlert(data.message);
        HandledUpdateModal();
        loadData();
      })
      .catch((error) => {
        const errorObj = {
          component: "Admin Approval",
          method: "updateUser",
          error,
        };
        logError(errorObj);
      });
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
                  data={userInfo}
                  columns={renderTableColumn()}
                  search
                >
                  {(props) => (
                    <div>
                      <div>
                        <div sm="6">
                          <h3 className="admin-approval-heading">
                            Super User Approval
                          </h3>
                          <p className="admin-approval-heading">
                            Brief instructions to team about how to approve
                            Super-User and add them as new Super User.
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
                        keyField="superUserApproval"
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

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
  };
};

export default connect(mapStateToProps, null)(SuperUserApproval);

import React, { useState, useEffect } from "react";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import Loader from "../../../../components/loaders/loader";
import { connect } from "react-redux";
import { Card, CardBody, CustomInput } from "reactstrap";
import { Row, Col, Button } from "react-bootstrap";
import ToolkitProvider, { Search } from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import { useTranslation } from "react-i18next";
import { columns } from "./config";
// import AddforumModal from './AddforumModal';
import { showAlert } from "../../../../components/core/errorhandling";
import AddSchedularModal from "./AddSchedularModal";
import EditSchedularModal from "./EditSchedularModal";
// import pinfilled from "../../../../assets/images/icons/pinfilled.svg";
// import pinoutlined from "../../../../assets/images/icons/pinoutlined.svg";
const { SearchBar } = Search;

const SchedularManagement = ({ communityData, languageId, UUID }) => {
  const [loading, setLoading] = useState(true);
  const [tableData, settableData] = useState([]);
  const [pinData, setPinData] = useState([]);
  const [noDataText, setnoDataText] = useState("Loading");
  const [isOpen, setisOpen] = useState(false);
  const [currentGroup, setcurrentGroup] = useState(null);
  const [currentGroupUsers, setcurrentGroupUsers] = useState([]);
  const [isEdit, setIsEdit] = useState(false);
  const [enableModerator, setModerator] = useState(false);
  const [enableDisableLable, setEnableDisableLable] =
    useState("Enable Moderator");
  const [t] = useTranslation();
  const [addSchedularModal, setaddSchedularModal] = useState(false);
  const [schedularData, setSchedularData] = useState("");

  useEffect(() => {
    loadScheduleList();
  }, [UUID]);

  useEffect(() => {
    loadForumPageData();
  }, [communityData, languageId]);

  const loadScheduleList = () => {
    let oRequest = {
      communityId: UUID,
    };
    API.post(URL.getAutomatedRemainderWithQuestionnaire, oRequest)
      .then((response) => {
        let arr = [];
        let data = response.data.data;
        if (response.data.data.length > 0) {
          // arr.forEach((e) => {
          //   aTable.push({ schedularId: e.id, forumname: e.groupName, description: '', status: e.isactive ? t('Active') : t('Inactive'), ...e })
          // });
          data.forEach((e) => {
            arr.push({
              schedularId: e.id,
              message: e.remainderDescription,
              status: e.isActive ? t("Active") : t("Inactive"),
              ...e,
            });
          });
          settableData(arr);
        }
        // new array
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
      });
  };

  const loadForumPageData = () => {
    // let columns = []
    // setLoading(true)
    // let oRequest = {
    //   communityId: communityData.communityId,
    //   // isactive: true,
    //   languageId: languageId
    // }
    // API.post(URL.getForumChatGroupByCommunityId, oRequest).then(({ data }) => {
    //   let aData = data.data ? data.data : [],
    //     aTable = [];
    //   aData.forEach((e) => {
    //     aTable.push({ forumid: e.id, forumname: e.groupName, description: '', status: e.isactive ? t('Active') : t('Inactive'), ...e })
    //   });
    //   settableData(aTable);
    //   setPinData(aTable)
    //   setnoDataText(t('No data found'));
    //   setLoading(false);
    // }).catch(e => {
    //   console.log(e);
    //   setLoading(false);
    //   showAlert(e);
    // })
  };
  const sizePerPageOptionRenderer = ({ text, page, onSizePerPageChange }) => (
    <li key={text} role="presentation" className="dropdown-item">
      {
        // eslint-disable-next-line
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

  const editForumDetail = (row, rowIndex) => {
    setLoading(true);
    setcurrentGroup(row);
    setIsEdit(true);
    let oRequest = {
      communityId: communityData.communityId,
      forumchatid: row.forumid,
    };
    API.post(URL.getForumChatGroupUsersByForumChatId, oRequest)
      .then(({ data }) => {
        let oTempData = data.data.forumChatGroupUsers.forumChatGroupUsers;
        if (Array.isArray(oTempData)) {
          setcurrentGroupUsers(oTempData);
        } else {
          setcurrentGroupUsers([]);
        }
        toggleModal();
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        showAlert();
      });
  };

  const updatePinRow = (arr) => {
    let oRequest = {
      id: arr.forumid,
      isPinned: !arr.isPinned,
    };
    API.post(URL.updatePinnedCmsData, oRequest)
      .then(({ data }) => {
        loadForumPageData();
      })
      .catch((e) => {
        showAlert();
      });
  };

  const modeldata = (data) => {
    // setaddQuestionModal((prev) => !prev);
    toggleSchedularModal();

    setSchedularData(data);
  };

  const toggleSchedularModal = () => {
    setaddSchedularModal((prev) => !prev);
  };

  const renderTableColumn = () => {
    let updatedColumns = [];
    updatedColumns = columns.map((col, index) => {
      if (col.dataField === "action") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <button
                className="btn btn-info addShecduleBtn"
                onClick={() =>
                  // editForumDetail(row, rowIndex)
                  {
                    modeldata(row);
                  }
                }
              >
                {t("Edit Schedular")}
              </button>
            );
          },
        };
      }

      if (col.dataField === "pinnedaction") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <p>
                {/* <img src={row.isPinned ? pinfilled : pinoutlined} className="pinnedimage" onClick={() => updatePinRow(row)}/> */}
              </p>
            );
          },
        };
      }
      return col;
    });
    return updatedColumns;
  };

  const addForumGroup = () => {
    toggleModal();
  };

  useEffect(() => {
    if (!isOpen) {
      resetForumPage();
    }
  }, [isOpen]);
  const toggleModal = () => {
    setisOpen((prev) => !prev);
  };
  const onSubmit = ({
    groupName,
    description,
    groupMembers,
    groupIcon,
    isActive,
    isModeratorRequired,
    moderatorSelector,
    isPinned,
  }) => {
    let forumUserId = [];
    if (moderatorSelector) {
      [moderatorSelector].forEach((e) => {
        forumUserId.push({ id: e.id });
      });
    }

    if (isEdit) {
      let oRequest = {
        communityId: communityData.communityId,
        forumChatGroupUsers: groupMembers,
        groupCreatedBy: communityData.userId,
        groupName: groupName,
        iconUrl: groupIcon,
        id: currentGroup.id,
        isactive: isActive,
        label: groupName,
        languageId: languageId,
        isModeratorRequired: isModeratorRequired,
        moderatorRoleId: isModeratorRequired ? moderatorSelector["roleId"] : "",
        moderatorRoleType: isModeratorRequired
          ? moderatorSelector["roleType"]
          : "",
        moderatorName: isModeratorRequired ? moderatorSelector["userName"] : "",
        moderatorUserId: isModeratorRequired ? moderatorSelector["id"] : "",
        // isPinned: currentGroup.isPinned
        //forumChatGroupUsers: forumUserId
      };

      API.put(URL.updateForumChatGroup, oRequest)
        .then(({ data }) => {
          toggleModal();
          loadForumPageData();
        })
        .catch((e) => {
          toggleModal();
          showAlert();
        });
    } else {
      let oRequest = {
        communityId: communityData.communityId,
        forumChatGroupUsers: groupMembers,
        groupCreatedBy: communityData.userId,
        groupName: groupName,
        iconUrl: groupIcon,
        isactive: isActive,
        label: groupName,
        languageId: languageId,
        isModeratorRequired: isModeratorRequired,
        forumChatGroupUsers: forumUserId,
        moderatorRoleId: isModeratorRequired ? moderatorSelector["roleId"] : "",
        moderatorRoleType: isModeratorRequired
          ? moderatorSelector["roleType"]
          : "",
        moderatorName: isModeratorRequired ? moderatorSelector["userName"] : "",
        moderatorUserId: isModeratorRequired ? moderatorSelector["id"] : "",
        isPinned: false,
      };

      API.post(URL.addForumChatGroup, oRequest)
        .then(({ data }) => {
          toggleModal();
          loadForumPageData();
        })
        .catch((e) => {
          toggleModal();
          showAlert();
        });
    }
  };

  const resetForumPage = () => {
    setcurrentGroup(null);
    setcurrentGroupUsers([]);
    setIsEdit(false);
  };

  const handleSubmit = (val) => {
    setLoading(true);
    let oRequest = {
      communityId: communityData.communityId,
      isactive: val,
      languageId: languageId,
    };
    API.post(URL.disableModeratorForAllForumByCommunityId, oRequest)
      .then(({ data }) => {
        setModerator(val);
        if (val) {
          setEnableDisableLable("Disable Moderator");
          loadForumPageData();
        } else {
          setEnableDisableLable("Enable Moderator");
          loadForumPageData();
        }
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
        showAlert();
      });
  };

  const filterTable = (val) => {
    if (val == "pin") {
      let filterArr = pinData && pinData.filter((val) => val.isPinned == true);
      settableData(filterArr);
    }

    if (val == "unpin") {
      let filterArr = pinData && pinData.filter((val) => val.isPinned == false);
      settableData(filterArr);
    }
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Card className="border-0 m-3">
        <CardBody className="table_react_bootstrap responsive_table">
          <ToolkitProvider
            keyField="forumid"
            data={tableData}
            columns={renderTableColumn()}
            search
          >
            {(props) => (
              <div>
                <Row>
                  <Col sm="6" className="text-left">
                    <SearchBar {...props.searchProps} />
                  </Col>
                </Row>
                <div className="py-3 text-center"></div>
                <BootstrapTable
                  {...props.baseProps}
                  bootstrap4
                  noDataIndication={t(noDataText)}
                  pagination={paginationFactory(paginationOption)}
                  striped
                  hover
                  responsive
                  defaultSorted={defaultSorted}
                  wrapperClasses="table-responsive"
                  keyField="forumid"
                />
              </div>
            )}
          </ToolkitProvider>
        </CardBody>
      </Card>
      {addSchedularModal && (
        <EditSchedularModal
          data={schedularData}
          isOpen={addSchedularModal}
          toggleModal={toggleSchedularModal}
        />
      )}
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    communityData: communityData,
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
  };
};

export default connect(mapStateToProps, null)(SchedularManagement);

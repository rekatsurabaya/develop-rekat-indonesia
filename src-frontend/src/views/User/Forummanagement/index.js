import React, { useState, useEffect } from "react";
import API from "../../../services";
import * as URL from "../../../services/urls";
import Loader from "../../../components/loaders/loader";
import { connect } from "react-redux";
import { Card, CardBody, CustomInput } from "reactstrap";
import { Row, Col, Button } from "react-bootstrap";
import ToolkitProvider, { Search } from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import { useTranslation } from "react-i18next";
import { columns } from "./config";
import AddforumModal from "./AddforumModal";
import { showAlert } from "../../../components/core/errorhandling";
import pinfilled from "../../../assets/images/icons/pinfilled.svg";
import pinoutlined from "../../../assets/images/icons/pinoutlined.svg";
const { SearchBar } = Search;

const ForumManagement = ({ communityData, languageId }) => {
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
  useEffect(() => {
    loadForumPageData();
  }, [communityData, languageId]);

  const loadForumPageData = () => {
    setLoading(true);
    let oRequest = {
      communityId: communityData.communityId,
      // isactive: true,
      // languageId: languageId
    };
    API.post(URL.getForumChatGroupByCommunityId, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [],
          aTable = [];
        aData.forEach((e) => {
          aTable.push({
            forumid: e.id,
            forumname: t(e.groupName),
            description: "",
            status: e.isactive ? t("Active") : t("Inactive"),
            ...e,
          });
        });
        settableData(aTable);
        setPinData(aTable);
        setnoDataText(t("No data found"));
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
        showAlert(e);
      });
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
        console.log(data);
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
    console.log("updatePinRow", arr);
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

  const renderTableColumn = () => {
    let updatedColumns = [];
    updatedColumns = columns.map((col, index) => {
      if (col.dataField === "action") {
        col.text = t("Action");
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <button
                className="btn btn-info"
                onClick={() => editForumDetail(row, rowIndex)}
              >
                {t("Edit")}
              </button>
            );
          },
        };
      }

      if (col.dataField === "pinnedaction") {
        col.text = t("Pin / Unpin Content");
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <p>
                <img
                  src={row.isPinned ? pinfilled : pinoutlined}
                  className="pinnedimage"
                  onClick={() => updatePinRow(row)}
                />
              </p>
            );
          },
        };
      }
      if (col.dataField === "forumid") {
        col.text = t("Forum Id");
      }
      if (col.dataField === "forumname") {
        col.text = t("Forum Name");
      }
      if (col.dataField === "status") {
        col.text = t("Status");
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
    isAudioSwitchEnabled,
    isModeratorRequired,
    moderatorSelector,
    pollEnable,
    isPinned,
    selecorg,
  }) => {
    let forumUserId = [];
    // console.log("moderatorSelector", currentGroup.isPinned)
    if (moderatorSelector) {
      [moderatorSelector].forEach((e) => {
        forumUserId.push({ id: e.id });
      });
    }

    console.log(forumUserId);
    if (isEdit) {
      let oRequest = {
        communityId: communityData.communityId,
        forumChatGroupUsers: groupMembers,
        groupCreatedBy: communityData.userId,
        groupName: groupName,
        iconUrl: groupIcon,
        id: currentGroup.id,
        isactive: isActive,
        isVoiceNoteEnabled: isAudioSwitchEnabled,
        label: groupName,
        languageId: languageId,
        isModeratorRequired: isModeratorRequired,
        moderatorRoleId: isModeratorRequired ? moderatorSelector["roleId"] : "",
        moderatorRoleType: isModeratorRequired
          ? moderatorSelector["roleType"]
          : "",
        moderatorName: isModeratorRequired ? moderatorSelector["userName"] : "",
        moderatorUserId: isModeratorRequired ? moderatorSelector["id"] : "",
        pollEnable: pollEnable,
        // isPinned: currentGroup.isPinned
        //forumChatGroupUsers: forumUserId
        organisation:selecorg.value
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
        forumChatGroupUsers: [...groupMembers],
        groupCreatedBy: communityData.userId,
        groupName: groupName,
        iconUrl: groupIcon,
        isactive: isActive,
        label: groupName,
        languageId: languageId,
        isVoiceNoteEnabled: isAudioSwitchEnabled,
        isModeratorRequired: isModeratorRequired,
        // forumChatGroupUsers: forumUserId,
        moderatorRoleId: isModeratorRequired ? moderatorSelector["roleId"] : "",
        moderatorRoleType: isModeratorRequired
          ? moderatorSelector["roleType"]
          : "",
        moderatorName: isModeratorRequired ? moderatorSelector["userName"] : "",
        moderatorUserId: isModeratorRequired ? moderatorSelector["id"] : "",
        isPinned: false,
        pollEnable: pollEnable,
        organisation:selecorg.value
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
      <Card className="border-0 m-3 forum-section">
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
                  <Col sm="6">
                    <Button onClick={addForumGroup}>{t("Add Forum")}</Button>
                  </Col>
                  <Col sm="6" className="text-right">
                    <SearchBar {...props.searchProps} />
                  </Col>
                </Row>
                <Row className="pt-3">
                  <Col sm="5" className="text-right"></Col>
                  <Col sm="7" className="text-right">
                    <Button
                      className="mr-10px"
                      onClick={() => filterTable("pin")}
                    >
                      {t("Show Pinned Content")}
                    </Button>
                    <Button className="" onClick={() => filterTable("unpin")}>
                      {t("Show Un-Pinned Content")}
                    </Button>
                    {/* <Button className='mr-10px'>{t('Pin All')}</Button>
                  <Button className=''>{t('Un-Pin All')}</Button> */}
                  </Col>
                </Row>
                {/* <Row>
                  <Col sm="12">
                    <div className="form-group  float-right">
                      <label>{t(enableDisableLable)}</label>
                      <CustomInput
                        type="switch"
                        id="ModeratorCustomSwitch_1"
                        name="moderatorCustomswitch"
                        checked={enableModerator}
                        onChange={({ target }) => { handleSubmit(target.checked) }}
                      />
                    </div>
                  </Col>
                </Row> */}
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
      {isOpen && (
        <AddforumModal
          isOpen={isOpen}
          toggleModal={toggleModal}
          onSubmit={onSubmit}
          UUID={communityData.communityId}
          isEdit={isEdit}
          currentGroup={currentGroup}
          currentGroupUsers={currentGroupUsers}
        />
      )}
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return { communityData: communityData, languageId: selectedLang.languageId };
};

export default connect(mapStateToProps, null)(ForumManagement);

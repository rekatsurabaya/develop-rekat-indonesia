import React, { useState, useEffect } from "react";
import firebase from "firebase/app";
import { connect } from "react-redux";
import { Trans, useTranslation } from "react-i18next";
import _ from "lodash";
import { Card, CardBody, Button, ButtonGroup, CustomInput } from "reactstrap";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import Select from "react-select";
import API from "../../../services";
import { columns } from "./BroadcastConfig";
import * as URL from "../../../services/urls";
import Loader from "../../../components/loaders/loader";
import UserDetailModal from "./UserDetailModal";
import BroadCastModal from "./BroadCastModal";
import { BroadCastMessage } from "../../../services/fcm";
import {
  showAlert,
  successWarning,
} from "../../../components/core/errorhandling";
import IntiateSurveyModal from "./IntiateSurveyModal";
import { logError } from "../../../helper/auth";

const { ExportCSVButton } = CSVExport;
const { SearchBar } = Search;

const CommunityBroadcast = ({ UUID, languageId }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  const [noDataText, setnoDataText] = useState("No data found");
  const [openModal, setopenModal] = useState(false);
  const [actionType, setactionType] = useState("add");
  const [roleTypeOption, setroleTypeOption] = useState([]);
  const [seletedRoleType, setseletedRoleType] = useState(null);
  const [tableData, settableData] = useState([]);
  const [seletedUser, setseletedUser] = useState("");
  const [checkedUser, setcheckedUser] = useState([]);

  const [broadCastModal, setbroadCastModal] = useState(false);
  const [selectAllClicked, setselectAllClicked] = useState(false);
  const [regionList, setregionList] = useState([]);
  const [facilityList, setfacilityList] = useState([]);

  const [initiateModal, setinitiateModal] = useState(false);
  const [surveyList, setsurveyList] = useState([]);

  useEffect(() => {
    setLoading(true);
    let dataRegion = [],
      facilityData = [];
    let oGetRoleTypeRequest = {
        communityId: UUID,
      },
      oNearmeListRequest = {
        communityId: UUID,
        isactive: 1,
        languageId: languageId,
      };
    let roletype = API.post(URL.getCommunitywiseRoleList, oGetRoleTypeRequest),
      regionType = API.post(URL.getCommunityRegions, oGetRoleTypeRequest),
      oNearMeList = API.post(URL.getNearmeByCommunityId, oNearmeListRequest);
    Promise.all([roletype, regionType, oNearMeList])
      .then(([resroletype, regionsType, aNearMeList]) => {
        console.log("resroletype>>", resroletype, regionsType, aNearMeList);
        setRoleTypeFilter(resroletype.data.data);
        let regionListData = regionsType.data.data ? regionsType.data.data : [];
        let facilityListData = aNearMeList.data.data
          ? aNearMeList.data.data
          : [];

        facilityListData.forEach((i) => {
          var obj = {};
          obj.value = i.id;
          obj.label = i.name;
          facilityData.push({ ...i, value: i.id, label: i.name });
        });

        console.log(facilityData);
        setfacilityList(facilityData);
        if (regionListData.length > 0) {
          regionListData.forEach((i) => {
            var obj = {};
            obj.value = i.regionId;
            obj.label = i.regionName;
            dataRegion.push(obj);
          });
        }

        setregionList(dataRegion);

        let allUserType = resroletype.data.data.map((ele) => {
          return ele.masterRoleType.roleType;
        });
        getUserList(allUserType);
        // setLoading(false);
      })
      .catch((e) => {
        showAlert(e);
      });
  }, [UUID]);

  const getUserList = (roletype) => {
    setLoading(true);
    settableData([]);
    setcheckedUser([]);
    let oGetUserListRequest = {
      communityId: UUID,
      roleType: Array.isArray(roletype) ? roletype : [roletype],
    };
    API.post(URL.getApplicantByCommunityId, oGetUserListRequest)
      .then((res) => {
        console.log("getUserList>>", res);
        if (res.data.data == null) {
          settableData([]);
        } else {
          let aData = res.data.data,
            aTab = aData.map((e, Ind) => {
              return { ...e, index: Ind, isselected: false };
            });
          settableData(aTab);
        }

        setLoading(false);
      })
      .catch((err) => {
        settableData([]);
        setLoading(false);
        showAlert();
      });
  };

  const setRoleTypeFilter = (roletypearr) => {
    let option = [
      {
        value: null,
        label: "All",
      },
    ];
    roletypearr.map((roleobj, index) => {
      if (index == 0) {
        setseletedRoleType({
          value: null,
          label: "All",
        });
      }
      option.push({
        value: roleobj.roleId,
        label: roleobj.masterRoleType.roleType,
      });
    });
    setroleTypeOption(option);
  };

  const addUserForCommunity = (params) => {
    setLoading(true);

    let oAddUserRequest = params;
    API.post(URL.addUserForCommunity, oAddUserRequest)
      .then((res) => {
        console.log("getUserList>>", res);
        handleSelect("roleType", seletedRoleType);
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
      });
  };

  const updateUserRole = (params) => {
    setLoading(true);
    let oUpdateUserRole = params;
    API.post(URL.updateUserRole, oUpdateUserRole)
      .then((res) => {
        console.log("updateUserRole>>", res);
        handleSelect("roleType", seletedRoleType);
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
      });
  };

  const inactiveUser = (params) => {
    setLoading(true);
    let oInactiveUser = params;
    API.post(URL.inactiveUser, oInactiveUser)
      .then((res) => {
        console.log("inactiveUser>>", res);
        if (res.status == 200) {
          successWarning(res.data.data, "");
        }
        handleSelect("roleType", seletedRoleType);
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
      });
  };

  const handleSelect = (field, option) => {
    setseletedRoleType(option);
    if (option.value == null) {
      let allUserType = roleTypeOption.map((ele) => {
        return ele.label;
      });
      getUserList(allUserType);
    } else {
      getUserList(option.label);
    }
  };

  const addNewUser = () => {
    console.log("addNewUser");
    setactionType("add");
    setopenModal(!openModal);
  };

  const resetModalParent = (status) => {
    setopenModal(status);
  };

  const editUserDetail = (cell, row, rowIndex, formatExtraData) => {
    console.log("editUserDetail>>", cell, row, rowIndex, formatExtraData);
    setactionType("edit");
    setseletedUser(row);
    setopenModal(!openModal);
  };

  const setAddUserRequest = (form) => {
    console.log("setAddUserRequest>>", form);
    let communityData = [];
    if (
      form.regionFlag &&
      form["roleType"]["label"] != "Health Worker" &&
      form["roleType"]["label"] != "Responder"
    ) {
      form.communityRegionList.forEach((i) => {
        communityData.push(i.value);
      });
    }

    let oAddUserRequest = {
      communityId: UUID,
      roleId: form.roleType.value,
      roleType: form.roleType.label,
      userName: form.userName,
      regionFlag: form.regionFlag,
      socialMediaFlag: form.socialMediaFlag,
      phoneNumber: form.socialMediaFlag ? form.phoneNumber : "",
      socialChannelDetails: form.socialMediaFlag
        ? {
            facebook: form.facebook,
            telegram: form.telegram,
          }
        : {},
      communityRegionIdList: form.regionFlag ? communityData : [],
      nearmeDetails: form.regionFlag ? form.nearmeDetails : {},
    };
    console.log("setAddUserRequest11>>", oAddUserRequest);
    addUserForCommunity(oAddUserRequest);
  };

  const setUpdateUserRequest = (form) => {
    console.log("setUpdateUserRequest>>", form);
    let communityData = [];
    if (
      form.regionFlag &&
      form["roleType"]["label"] != "Health Worker" &&
      form["roleType"]["label"] != "Responder"
    ) {
      form.communityRegionList.forEach((i) => {
        communityData.push(i.value);
      });
    }
    let oUpdateUserRequest = {
      communityId: UUID,
      fcmId: form.fcmId,
      roleId: form.roleType.value,
      roleType: form.roleType.label,
      regionFlag: form.regionFlag,
      socialMediaFlag: form.socialMediaFlag,
      userId: form.id,
      userName: form.userName,
      phoneNumber: form.socialMediaFlag ? form.phoneNumber : "",
      socialChannelDetails: form.socialMediaFlag
        ? {
            facebook: form.facebook,
            telegram: form.telegram,
          }
        : {},
      communityRegionIdList: form.regionFlag ? communityData : [],
      nearmeDetails: form.regionFlag ? form.nearmeDetails : {},
    };
    // console.log("oUpdateUserRequest>>", oUpdateUserRequest);
    updateUserRole(oUpdateUserRequest);
  };

  const setToggleActive = (cell, row, rowIndex, formatExtraData) => {
    //console.log("setToggleActive>>", cell, row, rowIndex, formatExtraData);
    let oInactiveUserReq = {
      communityId: UUID,
      isactive: !tableData[row.index].isactive,
      userId: row.id,
    };
    // console.log("oInactiveUserReq>>", oInactiveUserReq);
    inactiveUser(oInactiveUserReq);
  };

  const handleCheckedUsers = (userlist) => {
    let tempList = [];
    userlist.map((ele) => {
      if (ele.isselected) {
        tempList.push(ele);
      }
    });

    console.log(tempList, "tempList");
    setcheckedUser(tempList);
  };

  const seletedRow = (cell, row, rowIndex, formatExtraData) => {
    console.log("seletedRow>>", cell, row, rowIndex, formatExtraData);
    // let tempList = _.cloneDeep(checkedUser)
    rowIndex = row.index;
    let aTableData = tableData.slice();
    settableData([]);
    let updatedTableData = [];
    aTableData.forEach((row) => {
      updatedTableData.push({ ...row });
    });
    // let updatedTableData = [...tableData];
    /* let updatedTableData = [...tableData].map((obj) => {
      return { ...obj };
    }); */
    /* if (!updatedTableData[rowIndex].hasOwnProperty("isselected")) {
      updatedTableData[rowIndex]["isselected"] = false;
    } */
    updatedTableData[rowIndex]["isselected"] =
      !updatedTableData[rowIndex]["isselected"];
    setTimeout(() => {
      handleCheckedUsers(updatedTableData);
      settableData(updatedTableData);
    }, 0);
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

  const renderTableColumn = () => {
    /**
     * ADD EDIT BUTTON TO TABLE
     */
    let updatedColumns = [];
    updatedColumns = columns.map((col, index) => {
      if (col.dataField === "action") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <button
                disabled={checkedUser.length > 0}
                className="btn btn-info"
                onClick={() =>
                  editUserDetail(cell, row, rowIndex, formatExtraData)
                }
              >
                Edit
              </button>
            );
          },
        };
      }

      if (col.dataField === "active") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <CustomInput
                key={`exampleCustomSwitch${rowIndex}`}
                type="switch"
                id={`exampleCustomSwitch${rowIndex}`}
                name={`customSwitch${rowIndex}`}
                checked={row.isactive}
                onChange={() =>
                  setToggleActive(cell, row, rowIndex, formatExtraData)
                }
              />
            );
          },
        };
      }

      if (col.dataField === "check") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <CustomInput
                className="zindex-0"
                key={`exampleCustomCheckbox${rowIndex}`}
                type="checkbox"
                id={`exampleCustomCheckbox${rowIndex}`}
                name={`customCheckbox${rowIndex}`}
                checked={row.isselected}
                onChange={() =>
                  seletedRow(cell, row, rowIndex, formatExtraData)
                }
              />
            );
          },
          headerFormatter: selectallFormatter,
        };
      }

      return col;
    });
    /**
     *
     */
    return updatedColumns;
  };

  function selectallFormatter(column, colIndex) {
    return (
      <CustomInput
        className="zindex-0"
        key={`exampleCustomCheckbox~${colIndex}`}
        type="checkbox"
        id={`exampleCustomCheckbox~${colIndex}`}
        name={`customCheckbox~${colIndex}`}
        checked={selectAllClicked}
        onChange={({ target }) => {
          console.log(target);
          setselectAllClicked((prev) => !prev);
          renderAllSelectedTableColumn(target.checked);
        }}
      />
    );
  }

  const renderAllSelectedTableColumn = (p_bool) => {
    let aTableData = tableData.slice();
    settableData([]);
    let tempTableList = [];
    aTableData.forEach((row) => {
      row.isselected = p_bool;
      tempTableList.push(row);
    });

    setTimeout(() => {
      handleCheckedUsers(tempTableList);
      settableData(tempTableList);
    }, 10);
  };

  // useEffect(() => {
  //   window.recaptchaVerifier = new firebase.auth.RecaptchaVerifier(
  //     "recaptcha-container",
  //     {
  //       size: "invisible",
  //       callback: function (response) {
  //         submitPhoneNumberAuth();
  //         // signupfromemail();
  //       },
  //     }
  //   );
  // }, []);

  const signupfromemail = () => {
    firebase
      .auth()
      .createUserWithEmailAndPassword("asd1@nasjd.aklsj", UUID)
      .then((res) => {
        console.log("signupfromemail>>", res);

        //This function runs everytime the auth state changes. Use to verify if the user is logged in
        firebase.auth().onAuthStateChanged(function (user) {
          if (user) {
            console.log("USER LOGGED IN", user);
          } else {
            // No user is signed in.
            console.log("USER NOT LOGGED IN", user);
          }
        });
      })
      .catch((err) => {
        const errorObj = {
          component: "CommunityBroadcast",
          method: "signupfromemail",
          error: err,
        };
        logError(errorObj);
      });
  };

  const sendBraodCast = () => {
    setbroadCastModal(true);
  };

  const sendIVRSurvey = () => {
    let aphoneNumbers = checkedUser.map(({ phoneNumber }) => phoneNumber);
    let phoneNumbers = [];
    if (Array.isArray(aphoneNumbers)) {
      aphoneNumbers.forEach((p) => {
        if (p != null || p != undefined) {
          phoneNumbers.push(p);
        }
      });
    }
    let oIVRSurveyRequest = {
      communityId: UUID,
      phoneNumbers: phoneNumbers,
    };
    API.post(URL.callSurvey, oIVRSurveyRequest)
      .then((res) => {
        if (res.status == 200) {
          successWarning(res.data.message, "");
        } else {
          successWarning("Please add IVR configuration and phone number", "");
        }
      })
      .catch((error) => {});
  };

  const handleBroadCastModal = () => {
    setbroadCastModal(false);
  };
  const submitBroadCast = (p_val) => {
    setbroadCastModal(false);
    let aFcmIds = checkedUser
        .filter(({ fcmId }) => fcmId)
        .map(({ fcmId }) => fcmId),
      aUserIds = checkedUser.map(({ id }) => id);
    let oBroadCastRequest = {
        message: p_val,
        fcmId: aFcmIds,
        users: checkedUser,
      },
      oRequest = {
        communityId: UUID,
        message: p_val,
        userIdList: aUserIds,
      };
    API.post(URL.broadcastNotificationsviaSocialMediaChannels, oRequest).then(
      ({ data }) => {
        console.log(data);
      }
    );
    if (aFcmIds.length > 0) {
      BroadCastMessage(oBroadCastRequest);
    }
  };

  const toggleInitiationModal = () => {
    setinitiateModal((prev) => !prev);
  };

  return (
    <>
      <Loader isLoading={loading} />
      {initiateModal && (
        <IntiateSurveyModal
          isOpen={initiateModal}
          toggleModal={toggleInitiationModal}
          surveyList={surveyList}
        />
      )}
      <div className="container-fluid my-4 cmbroadcastpage">
        <div className="row">
          <div className="col-12">
            <Card>
              <CardBody className="table_react_bootstrap responsive_table">
                <div className="row">
                  <div className="col-6">
                    <label>Filter</label>
                    <Select
                      name="userrole"
                      className="flex-fill p-0"
                      placeholder={t("Please select user type")}
                      options={roleTypeOption}
                      onChange={(e) => handleSelect("type", e)}
                      value={seletedRoleType}
                    />
                  </div>
                  <div className="col-6">
                    <ButtonGroup className="float-right">
                      {/* {UUID !== "cdffd21706695921b986e1277255e599" && (
                        <Button
                          disabled={!checkedUser.length}
                          color="info"
                          onClick={() => sendIVRSurvey()}
                        >
                          <Trans>IVR survey</Trans>
                        </Button>
                      )} */}
                      <Button
                        color="primary"
                        className="mr-2"
                        onClick={() => toggleInitiationModal()}
                      >
                        <Trans>Initiate User Onboarding</Trans>
                      </Button>
                      <Button
                        disabled={!checkedUser.length}
                        color="danger"
                        onClick={() => sendBraodCast()}
                      >
                        <Trans>Broadcast Message</Trans>
                      </Button>
                      {/* <Button
                        disabled={checkedUser.length > 0}
                        // className="float-right"
                        color="info"
                        onClick={() => addNewUser()}
                      >
                        <Trans>Add New User</Trans>
                      </Button> */}
                    </ButtonGroup>
                  </div>
                </div>
              </CardBody>
            </Card>
          </div>
          <div className="col-12">
            <Card>
              <CardBody className="table_react_bootstrap responsive_table">
                <ToolkitProvider
                  keyField="username"
                  data={tableData}
                  columns={renderTableColumn()}
                  // exportCSV={{
                  //   fileName: `LineList_(${date}).csv`,
                  //   onlyExportFiltered: true,
                  //   exportAll: false,
                  // }}
                  search
                >
                  {(props) => (
                    <div>
                      {/* <ExportCSVButton {...props.csvProps}>
                        <Trans>Export CSV!!</Trans>
                      </ExportCSVButton> */}
                      <SearchBar {...props.searchProps} />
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
                        // expandRow={ expandRow }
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
      <UserDetailModal
        actionType={actionType}
        openModal={openModal}
        roleTypeOption={roleTypeOption}
        regionList={regionList}
        facilityList={facilityList}
        seletedUser={seletedUser}
        resetModalParent={(status) => resetModalParent(status)}
        submitForm={(form) => setAddUserRequest(form)}
        updateForm={(form) => setUpdateUserRequest(form)}
      />
      {broadCastModal && checkedUser.length > 0 && (
        <BroadCastModal
          isOpen={broadCastModal}
          handleBroadCastModal={handleBroadCastModal}
          submitBroadCast={submitBroadCast}
        />
      )}
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang ? selectedLang.languageId : 1,
  };
};

export default connect(mapStateToProps, null)(CommunityBroadcast);

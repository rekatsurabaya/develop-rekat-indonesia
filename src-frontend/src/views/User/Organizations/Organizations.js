import React, { useState, useEffect } from "react";
import firebase from "firebase/app";
import { connect } from "react-redux";
import { Trans, useTranslation } from "react-i18next";
import _, { isArray } from "lodash";
import { Card, CardBody, Button, ButtonGroup, CustomInput } from "reactstrap";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import Select from "react-select";
import API from "../../../services";
import { columns } from "./config";
import * as URL from "../../../services/urls";
import Loader from "../../../components/loaders/loader";
import UserDetailModal from "./UserDetailModal";
import { BroadCastMessage } from "../../../services/fcm";
import {
  showAlert,
  successWarning,
} from "../../../components/core/errorhandling";
const { ExportCSVButton } = CSVExport;
const { SearchBar } = Search;

const Organizations = ({ UUID, RoleName, languageId }) => {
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
  const [isSuperAdmin, setSuperAdmin] = useState(false);

  useEffect(() => {
    setLoading(true);
    if (RoleName === "SuperAdmin") {
      setSuperAdmin(true);
    } else {
      setSuperAdmin(false);
    }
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

        setfacilityList(facilityData);
        if (isArray(regionListData)) {
          regionListData.forEach((i) => {
            var obj = {};
            obj.value = i.id;
            obj.label = i.name;
            dataRegion.push(obj);
          });
        } else {
          regionListData.regionList.forEach((i) => {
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
    setLoading(false);
    settableData([]);
    setcheckedUser([]);
    let oGetUserListRequest = {
      communityId: UUID,
    };
    API.post(URL.getOrganizationForCommunity, oGetUserListRequest)
      .then((res) => {
        if (res.data.data == null) {
          settableData([]);
        } else {
          let aData = res.data.data.masterOrganizationList;
          settableData(aData);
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
        label: roleobj.roleName,
      });
    });
    setroleTypeOption(option);
  };

  const addUserForCommunity = (params) => {
    setLoading(true);
    let oAddUserRequest = params;
    oAddUserRequest["isActive"] = true;
    API.post(URL.addOrganizationForCommunity, oAddUserRequest)
      .then((res) => {
        if (res.data.message == "Organization Added Successfully")
          getUserList();
        else successWarning("Orgnization already present");
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
      });
  };

  const updateUserRole = (params) => {
    setLoading(true);
    let oUpdateUserRole = {
      communityId: params.communityId,
      id: params.id,
      isActive: params.isActive,
      logoURL: params.logo ? params.logo : params.logoURL,
      name: params.name,
      website: params.website,
    };
    API.post(URL.updateOrganizationForCommunity, oUpdateUserRole)
      .then((res) => {
        if (res.data.message == "Organization Updated Successfully")
          getUserList();
        else successWarning("Orgnization with same name already present");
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
    setactionType("add");
    setopenModal(!openModal);
  };

  const resetModalParent = (status) => {
    setopenModal(status);
  };

  const editUserDetail = (cell, row, rowIndex, formatExtraData) => {
    setactionType("edit");
    setseletedUser(row);
    setopenModal(!openModal);
  };

  const unblockUser = (cell, row, rowIndex, formatExtraData) => {
    setLoading(true);
    let oRequest = {
      communityId: row.communityId,
      userId: row.id,
    };
    API.post(URL.unblockUserForCommunity, oRequest)
      .then((res) => {
        let allUserType = roleTypeOption.map((ele) => {
          return ele.label;
        });
        getUserList(allUserType);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const setAddUserRequest = (form) => {
    form.communityId = UUID;
    addUserForCommunity(form);
  };

  const setUpdateUserRequest = (form) => {
    form.communityId = UUID;
    updateUserRole(form);
  };

  const setToggleActive = (cell, row, rowIndex, formatExtraData) => {
    return;
    let oInactiveUserReq = {
      communityId: UUID,
      isActive: !tableData[row.index].isActive,
      userId: row.id,
    };
    inactiveUser(oInactiveUserReq);
  };

  const handleCheckedUsers = (userlist) => {
    let tempList = [];
    userlist.map((ele) => {
      if (ele.isselected) {
        tempList.push(ele);
      }
    });

    setcheckedUser(tempList);
  };

  const seletedRow = (cell, row, rowIndex, formatExtraData) => {
    rowIndex = row.index;
    let aTableData = tableData.slice();
    settableData([]);
    let updatedTableData = [];
    aTableData.forEach((row) => {
      updatedTableData.push({ ...row });
    });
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
              <>
                <button
                  disabled={checkedUser.length > 0}
                  className="btn btn-info"
                  onClick={() =>
                    editUserDetail(cell, row, rowIndex, formatExtraData)
                  }
                >
                  Edit
                </button>
                {row.isUserBlocked && (
                  <button
                    className="btn btn-danger ml-2"
                    onClick={() =>
                      unblockUser(cell, row, rowIndex, formatExtraData)
                    }
                  >
                    Unblock
                  </button>
                )}
              </>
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
                checked={row.isActive}
                onChange={() =>
                  setToggleActive(cell, row, rowIndex, formatExtraData)
                }
              />
            );
          },
        };
      }

      if (col.dataField === "logo") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <div className="text-center">
                <img
                  alt=""
                  src={
                    row.logo ? row.logo : "../../../assets/images/no-image.png"
                  }
                  className="img-responsive noImage w-25"
                  onError={(e) => {
                    e.target.src = require("../../../assets/images/no-image.png");
                  }}
                />
              </div>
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
        console.log("signupfromemaile err>>", err);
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
      ({ data }) => {}
    );
    if (aFcmIds.length > 0) {
      BroadCastMessage(oBroadCastRequest);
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
                <div className="row">
                  <div className="col-6"></div>
                  <div className="col-6">
                    <ButtonGroup className="float-right">
                      <Button
                        disabled={checkedUser.length > 0}
                        // className="float-right"
                        color="info"
                        onClick={() => addNewUser()}
                      >
                        <Trans>Add New Organization</Trans>
                      </Button>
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

export default connect(mapStateToProps, null)(Organizations);

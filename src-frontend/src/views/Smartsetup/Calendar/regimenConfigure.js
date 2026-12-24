import React, { useState, useEffect } from "react";
import firebase from "firebase/app";
import { connect } from "react-redux";
import { Trans } from "react-i18next";
import _ from "lodash";
import { Card, CardBody, Button, ButtonGroup, CustomInput } from "reactstrap";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import API from "../../../services";
import { columndata } from "./config";
import * as URL from "../../../services/urls";
import Loader from "../../../components/loaders/loader";
import UserDetailModal from "./regimenModal";
import { useTranslation } from "react-i18next";
import {
  successWarning,
  showErrorMessage,
} from "../../../components/core/errorhandling";
import { logError } from "../../../helper/auth";

const { ExportCSVButton } = CSVExport;
const { SearchBar } = Search;

const UserManagement = ({ UUID }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  const [noDataText, setnoDataText] = useState("Loading");
  const [openModal, setopenModal] = useState(false);
  const [actionType, setactionType] = useState("add");
  const [roleTypeOption, setroleTypeOption] = useState([]);
  const [temproleTypeOption, settemproleTypeOption] = useState([]);
  const [seletedRoleType, setseletedRoleType] = useState(null);
  const [tableData, settableData] = useState([]);
  const [seletedUser, setseletedUser] = useState("");
  const [checkedUser, setcheckedUser] = useState([]);
  const [tableColumn, settableColumn] = useState([]);

  const [broadCastModal, setbroadCastModal] = useState(false);
  const [selectAllClicked, setselectAllClicked] = useState(false);

  useEffect(() => {
    // setLoading(true);
    let oGetRoleTypeRequest = {
      communityId: UUID,
    };
    let roletype = API.post(URL.getTreatmentList, oGetRoleTypeRequest);
    let tablefordata = API.post(URL.getRegimentList);
    Promise.all([roletype, tablefordata]).then(
      ([resroletype, gettablefordata]) => {
        setRoleTypeFilter(resroletype.data.data);
        var regimentdataret = gettablefordata;
        if (gettablefordata.data.status == 200) {
          if (gettablefordata.data.data == null) {
            settableData([]);
          } else {
            let temparray = [];
            let aData = gettablefordata.data.data,
              aTab = aData.map((e, Ind) => {
                var obj = {};
                obj.regimentName = e.regimenName;

                return { ...e, index: Ind };
              });
            console.log(aTab);
            let aData1 = gettablefordata.data.data;
            Object.entries(aData1).map(([key1, value1]) => {
              Object.entries(value1.treatmentList).map(([key2, value2]) => {
                console.log(key2, value2);
                var obj = {};
                obj.value = value2.treamentId;
                obj.label = value2.treatmentName;
                temparray.push(obj);
              });
            });
            console.log(aData1);

            /*  var output = aData1.reduce(function(o, cur) {
             
           
            // If the name is found,
            
              
              cur.treatmentList.map((i,v) =>{
                var occurs = o.reduce(function(n, item, i) {
                  console.log(item)
                  console.log(cur)
                  return (item.id == cur.regimentId) ? i : n;
                }, -1);
                console.log(occurs)
                console.log(cur)
            if (occurs >= 0) {
              console.log(occurs)
              console.log(o,cur)
             
                 
                o[occurs].treatmentId = o[occurs].treatmentId.concat(i.treamentId);
                o[occurs].treatmentName = o[occurs].treatmentName.concat(i.treatmentName );
              
             
            } else {
                var obj = {
                  regimentName: cur.regimenName,
                  regimentId:cur.id,
                  treatmentId: [i.treamentId],
                  treatmentName: [i.treatmentName ],
                   
                  };
                  o = o.concat([obj]);
                }
              })
            return o;
          
          }, []);*/

            var output = aData1.reduce(function (o, cur) {
              // If the name is found,
              cur.treatmentList.map((i, v) => {
                var occurs = o.reduce(function (n, item, i) {
                  return item.regimentId == cur.id ? i : n;
                }, -1);
                if (occurs >= 0) {
                  o[occurs].treatmentName = o[occurs].treatmentName.concat(
                    i.treatmentName + " "
                  );
                  o[occurs].treatmentId = o[occurs].treatmentId.concat(
                    i.treamentId
                  );
                } else {
                  var obj = {
                    regimentName: cur.regimenName,
                    regimentId: cur.id,
                    treatmentId: [i.treamentId],
                    treatmentName: [i.treatmentName + " "],
                  };
                  o = o.concat([obj]);
                }
              });
              return o;
            }, []);

            console.log(temparray);
            setseletedRoleType(temparray);
            settableData(output);
          }
        }

        // setLoading(false);
      }
    );
  }, [UUID]);

  const getUserList = () => {
    setLoading(true);
    settableData([]);
    setcheckedUser([]);
    let oGetRoleTypeRequest = {
      communityId: UUID,
    };
    let roletype = API.post(URL.getTreatmentList, oGetRoleTypeRequest);
    let tablefordata = API.post(URL.getRegimentList);
    Promise.all([roletype, tablefordata]).then(
      ([resroletype, gettablefordata]) => {
        setRoleTypeFilter(resroletype.data.data);
        if (gettablefordata.data.data == null) {
          settableData([]);
        } else {
          let temparray = [];
          let aData = gettablefordata.data.data,
            aTab = aData.map((e, Ind) => {
              var obj = {};
              obj.regimentName = e.regimenName;

              return { ...e, index: Ind };
            });
          console.log(aTab);
          let aData1 = gettablefordata.data.data;
          Object.entries(aData1).map(([key1, value1]) => {
            Object.entries(value1.treatmentList).map(([key2, value2]) => {
              console.log(key2, value2);
              var obj = {};
              obj.value = value2.treamentId;
              obj.label = value2.treatmentName;
              temparray.push(obj);
            });
          });
          console.log(aData1);

          var output = aData1.reduce(function (o, cur) {
            // If the name is found,
            cur.treatmentList.map((i, v) => {
              var occurs = o.reduce(function (n, item, i) {
                return item.regimentId == cur.id ? i : n;
              }, -1);
              if (occurs >= 0) {
                o[occurs].treatmentName = o[occurs].treatmentName.concat(
                  i.treatmentName
                );
                o[occurs].treatmentId = o[occurs].treatmentId.concat(
                  i.treamentId + " "
                );
              } else {
                var obj = {
                  regimentName: cur.regimenName,
                  regimentId: cur.id,
                  treatmentId: [i.treamentId],
                  treatmentName: [i.treatmentName + " "],
                };
                o = o.concat([obj]);
              }
            });
            return o;
          }, []);

          console.log(output);
          setseletedRoleType(temparray);
          settableData(output);
        }

        // setLoading(false);
      }
    );
  };

  const setRoleTypeFilter = (roletypearr) => {
    console.log(roletypearr);
    let option = [];
    roletypearr.map((roleobj, index) => {
      console.log(roleobj);
      var obj = {};
      obj.value = roleobj.id;
      obj.label = roleobj.treatmentName;
      option.push(obj);
    });
    let ids = option.map((o) => o.label);
    let filtered = option.filter(
      ({ label }, index) => !ids.includes(label, index + 1)
    );
    console.log(filtered);
    setroleTypeOption(filtered);
  };

  const addUserForCommunity = (params) => {
    //setLoading(true);
    let oAddUserRequest = params;
    API.post(URL.addRegiment, oAddUserRequest).then((res) => {
      if (res.data.status == 200) {
        successWarning(t("Data added successfully"), "");
        handleSelect("roleType", seletedRoleType);
        setLoading(false);
      } else {
        showErrorMessage(t("Please check field before submitting"), () => {
          setLoading(false);
        });
      }
    });
  };

  const updateUserRole = (params) => {
    //setLoading(true);
    let oUpdateUserRole = params;
    API.put(URL.updateRegiment, oUpdateUserRole).then((res) => {
      if (res.data.status == 200) {
        successWarning(t("Data updated successfully"), "");
        handleSelect("roleType", seletedRoleType);
        setLoading(false);
      } else {
        showErrorMessage(t("Please check field before updating"), () => {
          setLoading(false);
        });
      }
    });
  };

  const inactiveUser = (params) => {
    //setLoading(true);
    let oInactiveUser = params;
    API.post(URL.inactiveUser, oInactiveUser).then((res) => {
      handleSelect("roleType", seletedRoleType);
      setLoading(false);
    });
  };

  const handleSelect = (field, option) => {
    setseletedRoleType(option);
    if (option.value == null) {
      let allUserType = roleTypeOption.map((ele) => {
        return ele.label;
      });
      getUserList();
    } else {
      getUserList();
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

    var temparray = [];
    row.treatmentName.map((e, f) => {
      row.treatmentId.map((a, b) => {
        console.log(e, f);
        var obj = {};
        obj.label = e;
        obj.value = a;
        temparray.push(obj);
      });
    });

    var result = [];
    var result = row.treatmentName.reduce(function (p, c, i) {
      if (row.treatmentId.indexOf(c) !== -1) {
        p.push({ label: row.treatmentName[i], value: row.treatmentId[i] });
      } else {
        p.push({ label: row.treatmentName[i], value: row.treatmentId[i] });
      }
      return p;
    }, []);
    setseletedUser(row);
    settemproleTypeOption(result);
    setopenModal(!openModal);
  };

  const setAddUserRequest = (form) => {
    let oAddUserRequest = {
      regimenName: form.regimentName,
      treatmentList: [],
    };

    form.roleType.map((role, index) => {
      var obj = {};
      obj.treamentId = role.value;
      obj.treatmentName = role.label;
      oAddUserRequest.treatmentList.push(obj);
    });
    addUserForCommunity(oAddUserRequest);
  };

  const setUpdateUserRequest = (form) => {
    let oUpdateUserRequest = {
      regimenName: form.regimentName,
      regimenId: form.regimentId,
      treatmentList: [],
    };

    form.roleType.map((role, index) => {
      var obj = {};
      obj.treamentId = role.value;
      obj.treatmentName = role.label;
      oUpdateUserRequest.treatmentList.push(obj);
    });
    updateUserRole(oUpdateUserRequest);
  };

  const setToggleActive = (cell, row, rowIndex, formatExtraData) => {
    let oInactiveUserReq = {
      communityId: UUID,
      isactive: !tableData[row.index].isactive,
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
    // let tempList = _.cloneDeep(checkedUser)
    rowIndex = row.index;
    let updatedTableData = [...tableData];
    if (!updatedTableData[rowIndex].hasOwnProperty("isselected")) {
      updatedTableData[rowIndex]["isselected"] = false;
    }
    updatedTableData[rowIndex]["isselected"] =
      !updatedTableData[rowIndex]["isselected"];
    handleCheckedUsers(updatedTableData);
    settableData(updatedTableData);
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
    updatedColumns = columndata.map((col, index) => {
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

  function selectallFormatter(
    column,
    colIndex,
    { sortElement, filterElement }
  ) {
    return (
      <CustomInput
        className="zindex-0"
        key={`exampleCustomCheckbox${colIndex}`}
        type="checkbox"
        id={`exampleCustomCheckbox${colIndex}`}
        name={`customCheckbox${colIndex}`}
        onChange={() => renderAllSelectedTableColumn()}
      />
    );
  }

  const renderAllSelectedTableColumn = () => {
    let aTableData = tableData.slice();
    settableData([]);
    let tempTableList = [];
    aTableData.forEach((row) => {
      row.isselected = !row.isselected;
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
        console.log("signupfromemaile err>>", err);
        const errorObj = {
          component: "UserManagement",
          method: "signupfromemail",
          error: err,
        };
        logError(errorObj);
      });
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

  const selectAllUser = () => {};

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4">
        <div className="row">
          <div className="col-12">
            <Card>
              <CardBody className="table_react_bootstrap responsive_table">
                <ButtonGroup className="float-left">
                  <Button
                    disabled={checkedUser.length > 0}
                    // className="float-right"
                    color="info"
                    onClick={() => addNewUser()}
                  >
                    <Trans>Add New Regimen</Trans>
                  </Button>
                </ButtonGroup>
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
        temproleTypeOption={temproleTypeOption}
        seletedUser={seletedUser}
        resetModalParent={(status) => resetModalParent(status)}
        submitForm={(form) => setAddUserRequest(form)}
        updateForm={(form) => setUpdateUserRequest(form)}
      />
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
  };
};

export default connect(mapStateToProps, null)(UserManagement);

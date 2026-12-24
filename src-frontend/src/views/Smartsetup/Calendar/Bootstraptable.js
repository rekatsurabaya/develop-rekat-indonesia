import React, { useState, useEffect } from "react";
import firebase from "firebase/app";
import { connect } from "react-redux";
import { Trans } from "react-i18next";
import _ from "lodash";
import {
  Card,
  CardBody,
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
  InputGroup,
  InputGroupAddon,
  Input,
  Button,
  ButtonGroup,
  CustomInput,
} from "reactstrap";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import { useTranslation } from "react-i18next";
import {
  showAlert,
  successWarning,
  showErrorMessage,
} from "../../../components/core/errorhandling";
import Select from "react-select";
import API from "../../../services";
import { columns } from "./config";
import * as URL from "../../../services/urls";
import Loader from "../../../components/loaders/loader";
import BootsrapModal from "./BootsrapModal";
import TimePicker from "react-time-picker";
const { ExportCSVButton } = CSVExport;
const { SearchBar } = Search;

const Bootstraptable = ({ UUID, productsdata }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  const [noDataText, setnoDataText] = useState("Loading");
  const [openModal, setopenModal] = useState(false);
  const [actionType, setactionType] = useState("add");
  const [roleTypeOption, setroleTypeOption] = useState([]);
  const [seletedRoleType, setseletedRoleType] = useState(null);
  const [tableData, settableData] = useState([]);
  const [seletedUser, setseletedUser] = useState("");
  const [checkedUser, setcheckedUser] = useState([]);
  const [tableColumn, settableColumn] = useState([]);
  const [showtableData, setshowtableData] = useState([]);

  const [broadCastModal, setbroadCastModal] = useState(false);
  const [selectAllClicked, setselectAllClicked] = useState(false);

  useEffect(() => {
    setLoading(false);
    let oGetRoleTypeRequest = {
      communityId: UUID,
    };
    /* let roletype = API.post(URL.getCommunitywiseRoleList, oGetRoleTypeRequest);
      Promise.all([roletype]).then(([resroletype]) => {
        console.log("resroletype>>", resroletype);
        setRoleTypeFilter(resroletype.data.data);
  
        let allUserType = resroletype.data.data.map((ele) => {
          return ele.masterRoleType.roleType;
        });
        getUserList(allUserType);
        // setLoading(false);
      });*/
    getUserList();
  }, [UUID]);

  const getUserList = () => {
    //  setLoading(true);
    settableData([]);
    setcheckedUser([]);

    API.post(URL.getTreatmentList)
      .then((res) => {
        if (res.data.data == null) {
          settableData([]);
        } else {
          let aData = res.data.data;
          let aData1 = res.data.data;
          var output = aData1.reduce(function (o, cur) {
            // If the name is found,
            cur.configurationList.map((i, v) => {
              var occurs = o.reduce(function (n, item, i) {
                return item.treatmentId == cur.id ? i : n;
              }, -1);
              if (occurs >= 0) {
                o[occurs].medicineName = o[occurs].medicineName.concat(
                  i.medicineName + ", "
                );
                o[occurs].frequency = o[occurs].frequency.concat(
                  i.frequency + ", "
                );
                o[occurs].medicineType = o[occurs].medicineType.concat(
                  i.medicineType + ", "
                );
              } else {
                var obj = {
                  treatmentName: cur.treatmentName,
                  treatmentId: cur.id,
                  medicineName: [i.medicineName + ", "],
                  frequency: [i.frequency + ", "],
                  medicineType: [i.medicineType + ", "],
                  disease: cur.disease,
                };
                o = o.concat([obj]);
              }
            });
            return o;
          }, []);

          let temparray = [];
          aData.map((e, Ind) => {
            console.log(e);
            Object.entries(e.configurationList).map(([key1, value1]) => {
              console.log(value1);
              var obj = {
                medicineId: value1.medicineId,
                medicineName: value1.medicineName,
                medicineType: value1.medicineType,
                numberOfDayspre: e.numberOfDays,
                numberOfDays: value1.numberOfDays,
                timeDuration: value1.timeDuration,
                frequency: value1.frequency,
                disease: e.disease,
                treatmentId: e.id,
                treatmentName: e.treatmentName,
              };
              //return { ...j, index: Ind1 }

              temparray.push(obj);
            });
          });

          settableData(temparray);
          setshowtableData(output);
          console.log(tableData);
        }

        setLoading(false);
      })
      .catch((err) => {
        settableData([]);
        setLoading(false);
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
    // setLoading(true);
    let oAddUserRequest = params;
    console.log(params);
    API.post(URL.addTreatmentConfiguration, oAddUserRequest).then((res) => {
      if (res.data.status == 200) {
        successWarning(t("Data added successfully"), "");
        getUserList();
        setLoading(false);
        setopenModal(!openModal);
      } else {
        showErrorMessage(t("Please check field before submitting"), () => {
          setLoading(false);
        });
      }
    });
  };

  const updateUserRole = (params) => {
    // setLoading(true);
    let oUpdateUserRole = params[0];
    console.log(params);
    API.put(URL.updateTreatmentConfiguration, oUpdateUserRole).then((res) => {
      if (res.data.status == 200) {
        successWarning(t("Data updated successfully"), "");
        getUserList();
        setopenModal(!openModal);
        setLoading(false);
      } else {
        showErrorMessage(t("Please check field before updating"), () => {
          setLoading(false);
        });
      }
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
    var tempdatarray = [];
    var data = tableData.map((i, v) => {
      console.log(i.treatmentId, row.treatmentId);
      if (i.treatmentId == row.treatmentId) {
        tempdatarray.push(i);
      }
    });
    console.log(data);
    setseletedUser(tempdatarray);
    setopenModal(!openModal);
  };

  const setAddUserRequest = (form) => {
    let oAddUserRequest = {
      // communityId: UUID,
      // roleId: form.roleType.value,
      // roleType: form.roleType.label,
      // userName: form.userName,
    };
    addUserForCommunity(form);
  };

  const setUpdateUserRequest = (form, form1) => {
    var obj = {
      configurationList: [],
      cronExpression: "",
      disease: typeof form1 == "object" ? form1[0].disease : form1.disease,
      isactive: true,
      numberOfDays: 0,
      treatmentName:
        typeof form1 == "object" ? form1[0].treatmentName : form1.treatmentName,
      treatmentId:
        typeof form1 == "object" ? form1[0].treatmentId : form1.treatmentId,
      numberOfDays:
        typeof form1 == "object" ? form1[0].numberOfDays : form1.numberOfDays,
    };
    var arrytoforward = [];
    form.map((data, index) => {
      var dataobj = {};
      dataobj.medicineId = data.medicineId;
      dataobj.medicineName = data.medicineName;
      dataobj.medicineType =
        data.medicinestype != null && data.medicinestype != " "
          ? data.medicinestype
          : data.medicineType;
      dataobj.timeDuration = data.timeDuration;
      dataobj.numberOfDays = data.numberOfDays;
      dataobj.frequency = data.frequency;
      dataobj.cronExpression = "";
      dataobj.quantity = data.quantity;
      dataobj.unit = data.unit;
      obj.configurationList.push(dataobj);
    });
    arrytoforward.push(obj);
    updateUserRole(arrytoforward);

    /* if(form.medicineName != undefined){
        obj["configurationList"][0]["medicineId"] = typeof form.medicineName != "object" ? form.medicineId : form.medicineName.value;
        obj["configurationList"][0]["medicineName"] = typeof form.medicineName != "object" ? form.medicineName : form.medicineName.label;
      }
        obj["configurationList"][0]["medicineType"] = form.medicineType;
        obj["configurationList"][0]["timeDuration"] = form.timeDuration;
        obj["configurationList"][0]["frequency"] = form.frequency;
        updateUserRole(obj);*/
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
        text: t("All"),
        value: tableData.length,
      },
    ], // you can change the dropdown list for size per page
    sizePerPage: 5, // which size per page you want to locate as default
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

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4">
        <div className="row">
          <div className="col-12 hide">
            <Card>
              <CardBody className="table_react_bootstrap responsive_table">
                <div className="row">
                  <div className="col-6">
                    <ButtonGroup className="float-right">
                      <Button
                        disabled={checkedUser.length > 0}
                        // className="float-right"
                        color="info"
                        onClick={() => addNewUser()}
                      >
                        <Trans>Add New Treatment</Trans>
                      </Button>
                    </ButtonGroup>
                  </div>
                  <div className="col-6">
                    <ButtonGroup className="float-right">
                      <Button
                        disabled={checkedUser.length > 0}
                        // className="float-right"
                        color="info"
                        onClick={() => addNewUser()}
                      >
                        <Trans>Add New Regimen</Trans>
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
                <ButtonGroup className="float-left">
                  <Button
                    disabled={checkedUser.length > 0}
                    // className="float-right"
                    color="info"
                    onClick={() => addNewUser()}
                  >
                    <Trans>Add New Treatment</Trans>
                  </Button>
                </ButtonGroup>
                <ToolkitProvider
                  keyField="username"
                  // data={tableData}
                  data={showtableData}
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
      <BootsrapModal
        actionType={actionType}
        openModal={openModal}
        roleTypeOption={roleTypeOption}
        seletedUser={seletedUser}
        resetModalParent={(status) => resetModalParent(status)}
        submitForm={(form) => setAddUserRequest(form)}
        updateForm={(form, form1) => setUpdateUserRequest(form, form1)}
        productsdata={productsdata}
      />
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
  };
};

export default connect(mapStateToProps, null)(Bootstraptable);

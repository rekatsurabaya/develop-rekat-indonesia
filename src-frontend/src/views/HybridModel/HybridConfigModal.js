import React, { useState, useEffect } from "react";
import _, { random } from "lodash";
import {
  Modal,
  ModalHeader,
  ModalBody,
  Button,
  Input,
  ModalFooter,
  Nav,
  NavItem,
  NavLink,
  TabContent,
  TabPane,
  Card,
  CardBody,
} from "reactstrap";
import { Tree } from "antd";
import { Trans, useTranslation } from "react-i18next";
import * as URL from "../../services/urls";
import { useSelector } from "react-redux";
import API from "../../services";
import { Accordion, Row, Col } from "react-bootstrap";
import { dummyDashboardData, dummyMobileData, testObj } from "./hybridUtils";
import Loader from "../../components/loaders/loader";
import InputComponent from "../../components/Custom/InputComponent";
import {
  showErrorMessage,
  successAlert,
  successWarning,
} from "../../components/core/errorhandling";
import Collapse from "react-bootstrap/Collapse";
const filterPreferenceTab = [
  "Location",
  // "Registration",
  "Mobile Menu",
  // "Dashboard"
  // 'Service'
];

const HybridConfigModal = ({
  openModal,
  closeModal,
  componentMenuType,
  selectedReqQuesMenuList,
  selectedServiceMenuList,
  selectedLocationMenuList,
  actionType,
  componentSelectedSubmit,
  updateForm,
  aServiceOptions,
  aRegOptions,
  otherLanguageMasterData,
  formattedOtherLanguageMasterData,
  formattedServiceOtherLanguageMasterData,
  aLocationOptions,
  selectedComponentMenuList,
  getLocationByCommunityId,
  ...props
}) => {
  const [openConfig, setOpenConfig] = useState(false);
  const UUID = useSelector((state) => state.communityData.communityId);
  const [t] = useTranslation();
  const [activeTab, setactiveTab] = useState("Location");
  const [expandedKeys, setExpandedKeys] = useState(["0-0-0", "0-0-1"]);
  const [servicecheckedkeys, setservicecheckedkeys] = useState(["0-0-0"]);
  const [regquescheckedkeys, setregquescheckedkeys] = useState(["0-0-0"]);
  const [dashboardcheckedkeys, setdashboardcheckedkeys] = useState(["0-0-0"]);
  const [locationcheckedkeys, setlocationcheckedkeys] = useState(["0-0-0"]);

  const [selectedServiceKeys, setselectedServiceKeys] = useState([]);
  const [selectedRegQuesKeys, setselectedRegQuesKeys] = useState([]);
  const [selectedLocationKeys, setselectedLocationKeys] = useState([]);

  const [selectedMobileKeys, setselectedMobileKeys] = useState([]);
  const [mobilecheckedkeys, setmobilecheckedkeys] = useState(["0-0-0-0"]);

  const [autoExpandParent, setAutoExpandParent] = useState(true);

  const [serviceMenu, setserviceMenu] = useState([]);
  const [regQuesMenu, setregQuesMenu] = useState([]);
  const [locMenu, setlocMenu] = useState([]);
  const [loading, setLoading] = useState(false);

  const [filteredSelectedServiceMenuList, setfilteredSelectedServiceMenuList] =
    useState([]);
  const [filteredSelectedReqQuesMenuList, setfilteredSelectedReqQuesMenuList] =
    useState([]);
  const [
    filteredSelectedLocationMenuList,
    setfilteredSelectedLocationMenuList,
  ] = useState([]);
  const [dashboardList, setdashboardList] = useState([]);
  const [mobileList, setmobileList] = useState([]);
  const [countryArr, setCountryArr] = useState([]);
  const [provinceArr, setProvinceArr] = useState([]);
  const [districtArr, setDistrictArr] = useState([]);
  const [configList, setConfigList] = useState();

  // ================Mobile Menu======================
  const [mobileCheckedKeys, setMobileCheckedKeys] = useState(["0-0-0"]);
  const [selectedKeys, setSelectedKeys] = useState([]);
  const [
    filteredSelectedComponentMenuList,
    setfilteredSelectedComponentMenuList,
  ] = useState([]);
  const [componentMenu, setComponentMenu] = useState([]);
  const [mobileMenuId, setmobileMenuId] = useState();
  const [configurationName, setConfigurationName] = useState();
  const [editConfigAllData, setEditConfigAllData] = useState([]);

  useEffect(() => {
    setfilteredSelectedComponentMenuList(mobileList);
    let list = computeComponentMenu(mobileList);
    let filteredList = list.filter(comp => comp.name == "Get Access" || 
    comp.name == "Get Involved" || 
    comp.name == "Survey"
    );
    let finalFilteredList = filteredList.map(({className, ...rest}) => {
      return rest;
    });
    setComponentMenu(finalFilteredList);
    computeActiveComponent(mobileList);
    setMobileCheckedKeys(mobileList);
  }, [mobileList]);

  useEffect(() => {
    getComponentHierarchy();
    getListOfHybridLocation();
  }, [UUID]);

  // useEffect(() => {
  //   setfilteredSelectedServiceMenuList(aServiceOptions);
  //   let list = computeComponentMenu(aServiceOptions);
  //   setserviceMenu(list);
  //   computeActiveServiceComponent(selectedServiceMenuList);
  // }, [aServiceOptions, openModal]);

  // useEffect(() => {
  //   setfilteredSelectedReqQuesMenuList(aRegOptions);
  //   let list = computeComponentMenu(aRegOptions);
  //   setregQuesMenu(list);
  //   computeActiveRegQuesComponent(aRegOptions);
  // }, [aRegOptions, openModal]);

  useEffect(() => {
    setfilteredSelectedLocationMenuList(aLocationOptions);
    let list = computeLocationComponentMenu(aLocationOptions);
    let finalList = handleModificationType(list);
    setlocMenu(list);
    computeActiveLocationComponent(aLocationOptions);
    setlocationcheckedkeys(selectedLocationMenuList);
  }, [aLocationOptions, openModal]);

  const handleModificationType = (aLocationOptions) => {
    if (aLocationOptions) {
      aLocationOptions.map((ele1, index) => {
        ele1["type"] = "country";
        ele1.children.map((ele2, index) => {
          ele2["type"] = "province";
          ele2.children.map((ele3, index) => {
            ele3["type"] = "district";
          });
        });
      });
      return aLocationOptions;
    }
  };
  // ===========Use this for service option=========

  // const computeComponentMenu = (aServiceOptions) => {
  //   let updateMenuList = [];
  //   updateMenuList = aServiceOptions.map((e, index) => {
  //     let { label, value, children, optionkey, parentname } = e;
  //     if (children && children.length > 0) {
  //       return {
  //         ...e,
  //         key: `${label}${value}`,
  //         title: label,
  //         parent: parentname,
  //         children: computeComponentMenu(children)
  //       };
  //     }

  //     return {
  //       ...e,
  //       key: `${label}${value}`,
  //       id: value,
  //       title: label,
  //       optionkey: optionkey,
  //       parent: parentname
  //     };
  //   });

  //   return updateMenuList;
  // };

  const computeActiveServiceComponent = (selectedServiceMenuList) => {
    let checkedcomp = [];
    const recurFunc = (selectedServiceMenuList) => {
      selectedServiceMenuList.map((e, index) => {
        let { label, value, children, childs, isactive } = e;
        if (childs && childs.length > 0) {
          return recurFunc(childs);
        }
        if (isactive) {
          checkedcomp.push(`${label}${value}`);
        }
      });
    };
    recurFunc(selectedServiceMenuList);
    setservicecheckedkeys(checkedcomp);
  };

  const computeLocationComponentMenu = (aServiceOptions) => {
    let updateMenuList = [];
    updateMenuList = aServiceOptions.map((e, index) => {
      let { label, value, children, optionkey, parentname } = e;
      if (children && children.length > 0) {
        return {
          ...e,
          key: value,
          title: label,
          parent: parentname,
          children: computeLocationComponentMenu(children),
        };
      }

      return {
        ...e,
        key: value,
        id: value,
        title: label,
        optionkey: optionkey,
        parent: parentname,
      };
    });

    return updateMenuList;
  };

  const computeActiveLocationComponent = (locmenu) => {
    let checkedcomp = [];
    const recurFunc = (locmenu) => {
      locmenu.map((e, index) => {
        // let { componentId, name, path, isactive, childs } = e;
        let { label, value, children, childs, isactive, testData } = e;
        if (children && children.length > 0) {
          return recurFunc(children);
        }
        if (isactive) {
          checkedcomp.push(`${value}`);
        }
      });
    };
    recurFunc(locmenu);
    setlocationcheckedkeys(checkedcomp);
  };

  const computeActiveRegQuesComponent = (selectedReqQuesMenuList1) => {
    let checkedcomp = [];
    const recurFunc = (selectedReqQuesMenuList1) => {
      selectedReqQuesMenuList1.map((e, index) => {
        // let { componentId, name, path, isactive, childs } = e;
        let { label, value, children, childs, isactive } = e;
        if (children && children.length > 0) {
          return recurFunc(children);
        }
        if (isactive) {
          checkedcomp.push(`${label}${value}`);
        }
      });
    };
    recurFunc(selectedReqQuesMenuList1);
    setregquescheckedkeys(checkedcomp);
  };

  const toggleModal = () => {
    closeModal(!openModal);
  };

  const cancelModal = () => {
    toggleModal(!openModal);
  };

  const handleSubmit = (e) => {
    let regQuesComponent = _.cloneDeep(filteredSelectedReqQuesMenuList);
    let serviceComponent = _.cloneDeep(filteredSelectedServiceMenuList);
    let locationComponent = _.cloneDeep(filteredSelectedLocationMenuList);

    e.preventDefault();
    e.stopPropagation();

    /** SUBMIT REGISTRATION FILTER */
    let checkedcomp = [];
    let finalregarr = [];
    const recurFunc = (regQuesComponent) => {
      regQuesComponent.map((e, index) => {
        let {
          label,
          value,
          children,
          childs,
          isactive,
          type,
          parentid,
          optionkey,
          leveloneparentid,
        } = e;
        if (children && children.length > 0) {
          return recurFunc(children);
        }
        if (isactive) {
          checkedcomp.push(e);
          if (type == "o") {
            finalregarr.push({
              questionId: parentid,
              option: label,
              optionkey: optionkey,
              additionalParam: {
                dependentquestionid: leveloneparentid,
              },
            });
          }
        }
      });
    };
    recurFunc(regQuesComponent);

    let otherparams = [];
    formattedOtherLanguageMasterData.forEach((olmd) => {
      const recurFunc = (olmd) => {
        olmd.map((e, index) => {
          let {
            label,
            value,
            children,
            childs,
            isactive,
            type,
            parentid,
            optionkey,
            leveloneparentid,
          } = e;
          if (children && children.length > 0) {
            return recurFunc(children);
          }

          let selectedoption = finalregarr.find(
            (o) =>
              o.additionalParam &&
              o.additionalParam.dependentquestionid == leveloneparentid &&
              o.optionkey == optionkey
          );

          if (selectedoption) {
            if (type == "o") {
              otherparams.push({
                questionId: parentid,
                option: label,
                optionkey: optionkey,
                additionalParam: {
                  dependentquestionid: leveloneparentid,
                },
              });
            }
          }
        });
      };
      recurFunc(olmd);
    });

    /**SUBMIT LOCATION FILTER */
    let loccheckedcomp = [];
    let locfinalarr = [];
    let locobj = {};
    // return
    locationComponent
      .filter((x) => x.isactive)
      .forEach((x) => {
        let cName = x.label;
        locobj[cName] = {};
        if (x.children.length == x.children.filter((x) => x.isactive).length) {
          return;
        }
        (x.children || [])
          .filter((x) => x.isactive)
          .forEach((c) => {
            let pName = c.label;
            locobj[cName][pName] = [];
            (c.children || [])
              .filter((x) => x.isactive)
              .forEach((pc) => {
                locobj[cName][pName].push(pc.label);
              });
          });
        locfinalarr.push(locobj);
      });

    let finalComponent = {
      registrationquestion: [...finalregarr, ...otherparams],
      geoLocationFilter: locobj,
      locationcheckedkeys: locationcheckedkeys,
    };

    componentSelectedSubmit(finalComponent);
    toggleModal();
  };

  const computeLocationSelection = (locationcheckedkeys1, nodeObjP) => {
    let tempComp = _.cloneDeep(locMenu);
    // Get the selected nodes
    let selectedNodes = locationcheckedkeys1.checked;

    let countryNewArr = [];
    let provinceNewArr = [];
    let districtNewArr = [];
    let emptyString = [""];
    let alteredNodeObj;

    // if( Object.keys(nodeObj).includes("type") == false){
    //   if (nodeObj) {
    //     nodeObj.checkedNodes.map((ele1, index) => {
    //       ele1["type"] = "country";
    //       ele1?.children?.map((ele2, index) => {
    //         ele2["type"] = "province";
    //         ele2?.children?.map((ele3, index) => {
    //           ele3["type"] = "district";
    //         });
    //       });
    //     });
    //     // return nodeObj;
    //   }
    // }else{
    //   return nodeObj
    // }

    nodeObjP &&
      nodeObjP.checkedNodes &&
      nodeObjP.checkedNodes.filter((selectedLocation) => {
        if (selectedLocation.type == "country") {
          countryNewArr.push(selectedLocation?.finalAliceName);
        }
      });
    setCountryArr(countryNewArr);

    nodeObjP &&
      nodeObjP.checkedNodes &&
      nodeObjP.checkedNodes.filter((selectedLocation) => {
        if (selectedLocation.type == "province") {
          provinceNewArr.push(selectedLocation?.finalAliceName);
        }
      });
    setProvinceArr(provinceNewArr);

    nodeObjP &&
      nodeObjP.checkedNodes &&
      nodeObjP.checkedNodes.filter((selectedLocation) => {
        if (selectedLocation.type == "district") {
          districtNewArr.push(selectedLocation?.finalAliceName);
        }
      });
    setDistrictArr(districtNewArr.length > 0 ? districtNewArr : emptyString);

    // If nodeObjP is provided and it has halfCheckedKeys, add them to selectedNodes
    if (nodeObjP && nodeObjP.halfCheckedKeys) {
      selectedNodes = selectedNodes && selectedNodes.concat(nodeObjP.halfCheckedKeys);
    }

    tempComp.forEach(function iter(a) {
      if (selectedNodes && selectedNodes.includes(a.key)) {
        a.isactive = true;
      } else {
        a.isactive = false;
      }
      Array.isArray(a.children) && a.children.forEach(iter);
    });
    setfilteredSelectedLocationMenuList(tempComp);
  };

  const computeServiceSelection = (servicecheckedkeys, nodeObj) => {
    let tempComp = _.cloneDeep(serviceMenu);
    let selectedNode = _.concat(servicecheckedkeys, nodeObj.halfCheckedKeys);

    tempComp.forEach(function iter(a) {
      if (selectedNode.includes(a.key)) {
        a.isactive = true;
      } else {
        a.isactive = false;
      }
      Array.isArray(a.children) && a.children.forEach(iter);
    });

    setfilteredSelectedServiceMenuList(tempComp);
  };

  const computeRegQuesSelection = (regquescheckedkeys, nodeObj) => {
    let tempComp = _.cloneDeep(regQuesMenu);
    let selectedNode = _.concat(regquescheckedkeys, nodeObj.halfCheckedKeys);

    tempComp.forEach(function iter(a) {
      if (selectedNode.includes(a.key)) {
        a.isactive = true;
      } else {
        a.isactive = false;
      }
      Array.isArray(a.children) && a.children.forEach(iter);
    });

    setfilteredSelectedReqQuesMenuList(tempComp);
  };

  const onExpand = (expandedKeys) => {
    setExpandedKeys(expandedKeys);
    setAutoExpandParent(false);
  };

  const onLocationCheck = (checkedKeys, nodeObj) => {
    setlocationcheckedkeys(checkedKeys);
    computeLocationSelection(checkedKeys, nodeObj);
  };

  const onServiceCheck = (checkedKeys, nodeObj) => {
    setservicecheckedkeys(checkedKeys);
    computeServiceSelection(checkedKeys, nodeObj);
  };

  const onRegQuesCheck = (checkedKeys, nodeObj) => {
    setregquescheckedkeys(checkedKeys);
    computeRegQuesSelection(checkedKeys, nodeObj);
  };

  const onSelectLocation = (selectedLocationKeys, info) => {
    setselectedLocationKeys(selectedLocationKeys);
  };

  const onSelectMobile = (selectedMobileKeys, info) => {
    setselectedMobileKeys(selectedMobileKeys);
  };

  const onSelectService = (selectedServiceKeys, info) => {
    setselectedServiceKeys(selectedServiceKeys);
  };

  const onSelectRegQues = (selectedRegQuesKeys, info) => {
    setselectedRegQuesKeys(selectedRegQuesKeys);
  };

  const computeNavLinks = () => {
    return filterPreferenceTab.map((filterby, i) => {
      return (
        <NavItem key={Math.random() * i}>
          <NavLink
            onClick={() => setactiveTab(filterby)}
            className={`${activeTab === filterby ? "active" : ""}`}
          >
            {t(filterby)}
          </NavLink>
        </NavItem>
      );
    });
  };

  const getComponentHierarchy = (p_reload) => {
    let oComponentListReq = {
      communityId: UUID,
    };
    let componentListAPI = API.post(URL.getComponentList, oComponentListReq)
      .then(({ data }) => {
        let { componentList } = data.data,
          { dashboardSections, mobileSections } = componentList;
        setdashboardList(dashboardSections);
        setmobileList(mobileSections);
        //   if (p_reload) {
        //     let oCommunityData = { ...communityData, componentList };
        //     lsencryption.set('community', JSON.stringify(oCommunityData));
        //     setUserDetail(oCommunityData);
        //   }
        //   setLoading(false);
      })
      .catch((err) => {
        // showAlert(err);
      });
  };

  const renderAccordion = (p_childs, p_id, p_parent = "", section = "") => {
    const oAccord = p_childs.map((e, index) => {
      let { componentId, contentList, name, hasChild, childs } = e;
      return (
        <Card key={componentId}>
          <Accordion.Toggle
            as={Card.Header}
            eventKey={componentId}
            // onClick={accordionToggle}
            data-id={componentId}
            data-haschild={hasChild}
            data-childloaded={childs !== undefined}
            data-parent={p_id}
          >
            {name}
            <div className="float-right">
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Add Content")}
                // onClick={(evt) => onAddClick(evt, e, section, p_parent)}
              >
                <i className="fa fa-plus"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Edit Content")}
                // onClick={(evt) => onEditClick(evt, e, section, p_parent)}
              >
                <i className="fa fa-pencil-alt"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent mx-1"
                type="button"
                title={t("Delete Content")}
                // onClick={(evt) => onArchiveQuestion(evt, e, section, p_parent)}
              >
                <i className="fa fa-trash-alt"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent"
                type="button"
                title={t("Move Content Down")}
                // onClick={(evt) =>
                //   onMoveQuestion(evt, e, p_parent, section, index, index + 1, p_childs)
                // }
              >
                <i className="fa fa-long-arrow-alt-down"></i>
              </button>
              <button
                className="btn btn-sm btn-custom bg-transparent"
                type="button"
                title={t("Move Content Up")}
                // onClick={(evt) =>
                //   onMoveQuestion(evt, e, p_parent, section, index, index - 1, p_childs)
                // }
              >
                <i className="fa fa-long-arrow-alt-up"></i>
              </button>
            </div>
          </Accordion.Toggle>
          {childs && childs.length > 0 && (
            <Accordion.Collapse eventKey={componentId} data-id={componentId}>
              <Card.Body>
                {/* <div className="my-3">
                {contentList.map(
                  ({ shortDesc, title, description, longDesc }) => {
                    return (
                      <div key={contentName}>
                        
                        <div
                          className="mb-2"
                          dangerouslySetInnerHTML={{ __html: shortDesc }}
                        ></div>
                        <div
                          className="mb-2"
                          dangerouslySetInnerHTML={{ __html: longDesc }}
                        ></div>
                        <div
                          className="mb-2"
                          dangerouslySetInnerHTML={{ __html: description }}
                        ></div>
                      </div>
                    );
                  }
                )}
              </div> */}
                {childs &&
                  childs.length > 0 &&
                  renderAccordion(childs, componentId, e, section)}
              </Card.Body>
            </Accordion.Collapse>
          )}
        </Card>
      );
    });
    return <Accordion key={p_id}>{oAccord}</Accordion>;
  };

  const handleSubmitAddHybridLoc = async () => {
    if(configList.length >= 5){
      successWarning("", t("Configuration limit reached"));
      return;
    }
    if (!configurationName) {
      successWarning("", t("Please add configuration name"));
      return;
    }
    if (!countryArr || !provinceArr || !districtArr || !mobileMenuId) {
      successWarning("", t("Please select configuration"));
      return;
    }
    setLoading(true);
    try {
      const reqParam = {
        communityId: UUID,
        componentData: mobileMenuId,
        hybridLocationComponentName: configurationName,
        isActive: true,
        locationFilters: {
          country: countryArr,
          province: provinceArr,
          district: districtArr,
        },
      };

      const editReqParam = {
        communityId: UUID,
        componentData: mobileMenuId,
        hybridLocationComponentName: configurationName,
        isActive: true,
        id: editConfigAllData?.id,
        locationFilters: {
          country: countryArr,
          province: provinceArr,
          district: districtArr,
        },
      };

      const { data } = await API.post(
        URL.addHybridLocationComponent,
        editConfigAllData ? editReqParam : reqParam
      );
      if (data.status !== 200) {
        showErrorMessage(data.message);
        setConfigurationName("");
      } else {
        successAlert(data.message, (willDelete) => {});
        getListOfHybridLocation();
        getLocationByCommunityId();
        getComponentHierarchy();
        setConfigurationName("");
        setEditConfigAllData("");
      }
      setLoading(false);
    } catch (err) {
      setLoading(false);
      // showAlert(err);
    }
  };

  const getListOfHybridLocation = async (id) => {
    setLoading(true);
    try {
      const reqParam = {
        communityId: UUID,
      };

      // const reqParamWithId = {
      //   communityId: UUID,
      //   id : id
      // };

      const { data } = await API.post(URL.getHybridLocationComponent, reqParam);
      if (data.status == 200) {
        setConfigList(data.data.hybridLocationComponentList);
      }

      setLoading(false);
    } catch (err) {
      setLoading(false);
      // showAlert(err);
    }
  };

  const getEditListOfHybridLocation = async (id) => {
    setLoading(true);
    try {
      const reqParamWithId = {
        communityId: UUID,
        id: id,
      };
      const { data } = await API.post(
        URL.getHybridLocationComponent,
        reqParamWithId
      );
      if (data.status == 200) {
        getListOfHybridLocation();
      }
      setLoading(false);
    } catch (err) {
      setLoading(false);
      // showAlert(err);
    }
  };

  const computeComponentMenu = (mobileListEle) => {
    let updateMenuList = [];
    updateMenuList = mobileListEle.map((e, index) => {
      let { componentId, name, path, childs } = e;
      // -----------This code is to show the childs inside mobile component-----------------------------------------------

      // if (childs && childs.length > 0) {
      //   return {
      //     ...e,
      //     key: `${componentId}${index}${path}`,
      //     title: name,
      //     id: componentId,
      //     children: computeComponentMenu(childs),
      //   };
      // }

      return {
        ...e,
        key: `${componentId}${index}${path}`,
        id: componentId,
        title: name,
      };
    });
    return updateMenuList;
  };

  const computeActiveComponent = (mobileListP) => {
    let checkedcomp = [];
    const recurFunc = (mobileListP) => {
      mobileListP.map((e, index) => {
        let { componentId, name, path, isactive, childs } = e;
        if (childs && childs.length > 0) {
          return recurFunc(childs);
        }
        if (isactive) {
          checkedcomp.push(`${componentId}${index}${path}`);
        }
      });
    };
    recurFunc(mobileListP);
    setMobileCheckedKeys(checkedcomp);
  };

  let selectedMobileMenuArr = [];
  const computeComponentSelection = (checkedKeys, nodeObj) => {
    nodeObj &&
      nodeObj.checkedNodes &&
      nodeObj.checkedNodes.filter((selectedComponent) => {
        selectedMobileMenuArr.push({
          componentId: selectedComponent?.id,
          isActive: true,
        });
      });
    setmobileMenuId(selectedMobileMenuArr);

    let tempComp = _.cloneDeep(mobileList);
    let selectedNode = _.concat(checkedKeys, nodeObj.halfCheckedKeys);

    tempComp.forEach(function iter(a) {
      if (selectedNode.includes(a.key)) {
        a.isactive = true;
      } else {
        a.isactive = false;
      }
      Array.isArray(a.children) && a.children.forEach(iter);
    });

    setfilteredSelectedComponentMenuList(tempComp);
  };

  const onCheck = (checkedKeys, nodeObj) => {
    setMobileCheckedKeys(checkedKeys);
    computeComponentSelection(checkedKeys, nodeObj);
  };

  const onSelect = (selectedKeys, info) => {
    setSelectedKeys(selectedKeys);
  };

  const handleEditConfig =(data)=>{
    document.getElementById("TopSectDiv").scrollIntoView();
    setOpenConfig(true)
    setEditConfigAllData(data)
    setConfigurationName(data?.hybridLocationComponentName)
    setmobileMenuId(data?.componentData)
    setCountryArr(data?.locationFilters?.country)
    setProvinceArr(data?.locationFilters?.province)
    setDistrictArr(data?.locationFilters?.district)

    let selectedLocConfigArr= [];
    let tempLocArr=[];
    let selectedMobileMenuArr = [];
    let tempMobArr = [];

    Object.keys(data.locationFilters).forEach((locationItem) => {
      selectedLocConfigArr = [
        ...selectedLocConfigArr,
        ...data.locationFilters[locationItem],
      ];
    });

    selectedLocConfigArr.forEach((aliceItem, index) => {
      locMenu &&
        locMenu.map((ele1) => {
          if (ele1.finalAliceName == aliceItem) {
            tempLocArr = [...tempLocArr, ele1.value];
          }
          ele1 &&
            ele1.children.map((ele2) => {
              if (ele2.finalAliceName == aliceItem) {
                tempLocArr = [...tempLocArr, ele2.value];
              }
              ele2 &&
                ele2.children.map((ele3) => {
                  if (ele3.finalAliceName == aliceItem) {
                    tempLocArr = [...tempLocArr, ele3.value];
                  }
                });
            });
        });
    });

    let tempLocObj = {
      checked: tempLocArr,
      halfChecked: [],
    };
    setlocationcheckedkeys(tempLocObj);

    data.componentData.map((mobileItem) => {
      selectedMobileMenuArr = [
        ...selectedMobileMenuArr,
        mobileItem.componentId,
      ];
    });

    selectedMobileMenuArr.forEach((id, index) => {
      componentMenu &&
        componentMenu.map((ele1) => {
          if (ele1.componentId == id) {
            tempMobArr.push(ele1.key);
          }
          return (
            ele1 &&
            ele1.childs?.map((ele2) => {
              if (ele2.componentId == id) {
                tempMobArr.push(ele2.key);
              }
            })
          );
        });
    });


    let tempMobFinalArr= [...componentMenu, ...tempMobArr]
    setMobileCheckedKeys(tempMobFinalArr)
  }

  const handleClearConfiguration=async()=>{
    setCountryArr("");
    setProvinceArr("");
    setDistrictArr("");
    await getListOfHybridLocation();
    await getLocationByCommunityId();
    await getComponentHierarchy();
    setConfigurationName("")
    setEditConfigAllData("")
  }

  return (
    <>
      <Loader isLoading={loading} />
      <div className="form-group row InputSectWrapper" id="TopSectDiv">
        <div className="actionButtonsWrapper">
          <button onClick={() => setOpenConfig(!openConfig)} class="btn btn-info addConfiBtn">{openConfig ? "Close" : "Add Configuration"}</button>
          {openConfig && <button onClick={() => handleClearConfiguration()} class="btn btn-info addConfiBtn">Clear Configuration</button>}
        </div>
        <Collapse in={openConfig}>
          <div id="example-collapse-text">
            <div className="card topSectCard">
              <div className="row innerRowWrapper">
                <div className="lablewrapper">
                  <label htmlFor={`rolename`} className="col-form-label">
                    <Trans>{t(`Configuration Name`)}</Trans>
                  </label>
                </div>
                <div className="inputWrapper">
                  <div className="input-group">
                    <InputComponent
                      // disabled={editForm}
                      required
                      type="text"
                      className={`form-control`}
                      id={`roleName`}
                      name={`roleName`}
                      placeholder={t("Enter configuration ...")}
                      value={configurationName}
                      onChange={(e) => setConfigurationName(e.target.value)}                    
                    />
                  </div>
                </div>
                <div>
                  <div className="hybridConfigBtn">
                    <Button
                      color="primary"
                      size="md"
                      onClick={handleSubmitAddHybridLoc}
                    >
                      {t(`Save Configuration`)}
                    </Button>{" "}
                  </div>
                </div>
              </div>

              {/* ---------------------Tabs Section-------------------------------- */}
              <div className="container hybridModalContainer">
                <div className="row">
                  <Nav tabs>{computeNavLinks()}</Nav>
                </div>
                <div className="row">
                  <div className="col">
                    <TabContent id="rolebase-filter-tab" activeTab={activeTab}>
                      {/* <TabPane tabId={"Registration"} key={`tabpane-Registration}`}>
                    <Tree
                      checkable
                      onExpand={onExpand}
                      expandedKeys={expandedKeys}
                      autoExpandParent={autoExpandParent}
                      onCheck={(checkedKeys, nodeObj) =>
                        onRegQuesCheck(checkedKeys, nodeObj)
                      }
                      checkedKeys={regquescheckedkeys}
                      onSelect={(e) => onSelectRegQues(e)}
                      selectedKeys={selectedRegQuesKeys}
                      treeData={regQuesMenu}
                    />
                  </TabPane> */}

                      <TabPane tabId={"Location"} key={`tabpane-Location}`}>
                        <div className="treeWrapper">
                          <Tree
                            checkable
                            onExpand={onExpand}
                            expandedKeys={expandedKeys}
                            autoExpandParent={autoExpandParent}
                            onCheck={(checkedKeys, nodeObj) =>
                              onLocationCheck(checkedKeys, nodeObj)
                            }
                            checkedKeys={locationcheckedkeys}
                            defaultCheckedKeys={locationcheckedkeys}
                            onSelect={(e) => onSelectLocation(e)}
                            selectedKeys={selectedLocationKeys}
                            treeData={locMenu}
                            checkStrictly={true}
                          />
                        </div>
                        <div className="NextBtnWrapper">
                          <Button
                            className="nextBtn"
                            onClick={() => setactiveTab("Mobile Menu")}
                          >
                            {t(`Save and next`)}
                          </Button>
                        </div>
                      </TabPane>

                      <TabPane tabId={"Mobile Menu"} key={`tabpane-Mobile}`} className="treeWrapper">
                        <Tree
                          checkable
                          onExpand={onExpand}
                          expandedKeys={expandedKeys}
                          autoExpandParent={autoExpandParent}
                          onCheck={(checkedKeys, nodeObj) =>
                            onCheck(checkedKeys, nodeObj)
                          }
                          checkedKeys={mobileCheckedKeys}
                          defaultCheckedKeys={mobileCheckedKeys}
                          onSelect={(e) => onSelect(e)}
                          selectedKeys={selectedKeys}
                          treeData={componentMenu}
                          checkStrictly={true}
                        />
                        {/* <div className="hybridConfigBtn">
                          <Button color="primary" size="md" onClick={handleSubmitAddHybridLoc}>
                            Done
                          </Button>{" "}
                        </div> */}
                      </TabPane>

                      {/* <TabPane tabId={"Dashboard"} key={`tabpane-Dashboard}`}>
                    <Tree
                      checkable
                      onExpand={onExpand}
                      expandedKeys={expandedKeys}
                      autoExpandParent={autoExpandParent}
                      onCheck={(checkedKeys, nodeObj) =>
                        onServiceCheck(checkedKeys, nodeObj)
                      }
                      checkedKeys={servicecheckedkeys}
                      onSelect={(e) => onSelectService(e)}
                      selectedKeys={dashboardcheckedkeys}
                      treeData={dummyDashboardData}
                    />
                  </TabPane> */}
                    </TabContent>
                    {/* <div className="hybridConfigBtn">
                      <Button color="primary" size="md" onClick={handleSubmitAddHybridLoc}>
                        Done
                      </Button>{" "}
                    </div> */}
                  </div>
                </div>
              </div>
              {/* ---------------------Tabs Section-------------------------------- */}
            </div>
          </div>
        </Collapse>
      </div>

      {/* -----------------Table Code--------------------- */}

      <div className="row configurationTable">
        <div className="col-12">
          <Card>
            <CardBody className="table_react_bootstrap responsive_table">
              {/* <label for="search-bar-0" class="search-label"><span id="search-bar-0-label" class="sr-only">Search this table</span><input id="search-bar-0" type="text" aria-labelledby="search-bar-0-label" class="form-control " placeholder="Search" value="" /></label> */}
              <div class="react-bootstrap-table table-responsive">
                <table class="table table-striped table-hover table-bordered">
                  <thead>
                    <tr>
                      <th
                        tabindex="0"
                        aria-label="Id sortable"
                        class="sortable"
                      >
                        {t(`Id`)}
                      </th>
                      <th
                        tabindex="0"
                        aria-label="Config name sortable"
                        class="sortable"
                      >
                        {t(`Config name`)}
                      </th>
                      <th
                        tabindex="0"
                        aria-label="Edit config sortable"
                        class="sortable w-20percent"
                      >
                        {t(`Edit config`)}
                      </th>
                      {/* <th tabindex="0" aria-label="Edit config sortable" class="sortable w-20percent">Edit config<span class="order-4"></span></th> */}
                    </tr>
                  </thead>
                  <tbody>
                    {configList &&
                      configList.map((data, index) => {
                        return (
                          <tr key={index}>
                            <td>{data?.id}</td>
                            <td>{data?.hybridLocationComponentName}</td>
                            <td>
                              <button
                                class="btn btn-info"
                                onClick={(e) => handleEditConfig(data)}
                              >
                                {t(`Edit`)}
                              </button>
                            </td>
                            {/* <td><button class="btn btn-info">delete</button></td> */}
                          </tr>
                        );
                      })}
                    {/* <tr>
                      <td>GuestUser</td>
                      <td>GuestUser</td>
                      <td><button class="btn btn-info">Edit</button></td>
                      <td><button class="btn btn-info">Edit</button></td>
                    </tr> */}
                  </tbody>
                </table>
              </div>
            </CardBody>
          </Card>
        </div>
      </div>

      {/* -----------------Table Code--------------------- */}
    </>
  );
};

export default HybridConfigModal;

import React, { useState, useEffect } from "react";
import _ from "lodash";
import {
  Modal,
  ModalHeader,
  ModalBody,
  Button,
  ModalFooter,
  Nav,
  NavItem,
  NavLink,
  TabContent,
  TabPane,
} from "reactstrap";
import { Tree } from "antd";
import { useTranslation } from "react-i18next";
import { CheckPicker } from "rsuite";
import "rsuite/dist/rsuite.min.css";

const filterPreferenceTab = [
  "Registration",
  "Location",
  "Service",
  "Survey",
  "Escalated",
  "CMS",
];

const MasterDataSelectionModal = ({
  openModal,
  closeModal,
  selectedLocationMenuList,
  actionType,
  componentSelectedSubmit,
  updateForm,
  serviceOptions,
  surveyOptions,
  escalatedOptions,
  aRegOptions,
  otherLanguageMasterData,
  formattedOtherLanguageMasterData,
  aLocationOptions,
  cmsDataList,
  cmsSelectedMenuList,
  resetFilter,
  ...props
}) => {
  const [t] = useTranslation();
  const [modal, setModal] = useState(false);
  const [editForm, seteditForm] = useState(false);
  const [activeTab, setactiveTab] = useState("Registration");
  const [expandedKeys, setExpandedKeys] = useState(["0-0-0", "0-0-1"]);
  const [servicecheckedkeys, setservicecheckedkeys] = useState(["0-0-0"]);
  const [regquescheckedkeys, setregquescheckedkeys] = useState(["0-0-0"]);
  const [locationcheckedkeys, setlocationcheckedkeys] = useState(["0-0-0"]);
  const [surveycheckedkeys, setSurveycheckedkeys] = useState(["0-0-0"]);
  const [cmsCheckedKeys, setCmsCheckedKeys] = useState(["0-0-0"]);
  const [escalatedcheckedkeys, setEscalatedcheckedkeys] = useState([]);

  const [selectedServiceKeys, setselectedServiceKeys] = useState([]);
  const [selectedSurveyKeys, setSelectedSurveyKeys] = useState([]);
  const [selectedRegQuesKeys, setselectedRegQuesKeys] = useState([]);
  const [selectedLocationKeys, setselectedLocationKeys] = useState([]);
  const [selectedCMSKeys, setSelectedCMSKeys] = useState([]);

  const [autoExpandParent, setAutoExpandParent] = useState(true);

  const [serviceMenu, setserviceMenu] = useState([]);
  const [surveyMenu, setSurveyMenu] = useState([]);
  const [regQuesMenu, setregQuesMenu] = useState([]);
  const [locMenu, setlocMenu] = useState([]);
  const [cmsComponent, setCmsComponent] = useState([]);

  const [filteredSelectedServiceMenuList, setfilteredSelectedServiceMenuList] =
    useState([]);
  const [filteredSelectedSurveyMenuList, setFilteredSelectedSurveyMenuList] =
    useState([]);
  const [filteredSelectedReqQuesMenuList, setfilteredSelectedReqQuesMenuList] =
    useState([]);
  const [
    filteredSelectedLocationMenuList,
    setfilteredSelectedLocationMenuList,
  ] = useState([]);

  const [filteredCMSMenuList, setfilteredCMSMenuList] = useState([]);

  useEffect(() => {
    if (escalatedOptions.length > 0) {
      setEscalatedcheckedkeys(escalatedOptions);
    }
  }, [escalatedOptions]);

  useEffect(() => {
    const { activeIdList, activeValueList } =
      getActiveIdAndValue(serviceOptions);
    setfilteredSelectedServiceMenuList(activeIdList);
    setserviceMenu(serviceOptions);
    setservicecheckedkeys(activeValueList);
  }, [serviceOptions, openModal]);

  useEffect(() => {
    const { activeIdList, activeValueList } =
      getActiveIdAndValue(surveyOptions);
    setFilteredSelectedSurveyMenuList(activeIdList);
    let filterDuplicate = removeDuplicateObj(surveyOptions, (item) => item.id);
    setSurveyMenu(filterDuplicate);
    setSurveycheckedkeys(activeValueList);
  }, [surveyOptions, openModal]);

  useEffect(() => {
    setfilteredSelectedReqQuesMenuList(aRegOptions);
    let list = computeComponentMenu(aRegOptions);
    setregQuesMenu(list);
    computeActiveRegQuesComponent(aRegOptions);
  }, [aRegOptions, openModal]);

  useEffect(() => {
    if (Object.keys(cmsDataList).length > 0) {
      let cmsList = computeCmsComponentMenu(cmsDataList);
      setCmsComponent(cmsList);
      setCmsCheckedKeys(cmsSelectedMenuList);
    }
  }, [cmsDataList, openModal]);

  useEffect(() => {
    setfilteredSelectedLocationMenuList(aLocationOptions);
    let list = computeLocationComponentMenu(aLocationOptions);
    setlocMenu(list);
    computeActiveLocationComponent(aLocationOptions);
    setlocationcheckedkeys(selectedLocationMenuList);
  }, [aLocationOptions, openModal]);

  useEffect(() => {
    setEscalatedcheckedkeys([]);
  }, [resetFilter]);

  const removeDuplicateObj = (data, key) => {
    return [...new Map(data.map((x) => [key(x), x])).values()];
  };

  const escalatedList = [
    {
      label: "Resolved",
      value: "Resolved",
      title: "Resolved",
    },
    {
      label: "Declined",
      value: "Declined",
      title: "Declined",
    },
    {
      label: "Escalated",
      value: "Escalated",
      title: "Escalated",
    },
  ];

  const computeComponentMenu = (aServiceOptions) => {
    let updateMenuList = [];
    updateMenuList = aServiceOptions.map((e, index) => {
      let { label, value, children, optionkey, parentname } = e;
      if (children && children.length > 0) {
        return {
          ...e,
          key: `${label}${value}`,
          title: label,
          parent: parentname,
          children: computeComponentMenu(children),
        };
      }

      return {
        ...e,
        key: `${label}${value}`,
        id: value,
        title: label,
        optionkey: optionkey,
        parent: parentname,
      };
    });

    return updateMenuList;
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

  const computeCmsComponentMenu = (aCmsOptions, firstLevel = true) => {
    let cmsData = firstLevel ? aCmsOptions.childContents : aCmsOptions;
    let updateMenuList = [];
    updateMenuList = cmsData.map((e, index) => {
      let {
        label,
        value,
        childContents,
        optionkey,
        parentname,
        contentName,
        contentId,
      } = e;
      let children = childContents;
      if (children && children.length > 0) {
        return {
          ...e,
          key: contentId,
          title: contentName,
          parent: parentname,
          children: computeCmsComponentMenu(children, false),
          contentId: contentId,
          value: contentId,
        };
      }

      return {
        ...e,
        key: contentId,
        id: value,
        title: contentName,
        optionkey: optionkey,
        parent: parentname,
        contentId: contentId,
        value: contentId,
      };
    });

    return updateMenuList;
  };

  const computeActiveLocationComponent = (locmenu) => {
    let checkedcomp = [];
    const recurFunc = (locmenu) => {
      locmenu.map((e, index) => {
        // let { componentId, name, path, isactive, childs } = e;
        let { label, value, children, childs, isactive } = e;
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

  const computeCmsComponent = (locmenu) => {
    let checkedcomp = [];
    const recurFunc = (locmenu) => {
      locmenu.map((e, index) => {
        // let { componentId, name, path, isactive, childs } = e;
        let { label, value, children, childs, isactive } = e;
        if (children && children.length > 0) {
          return recurFunc(children);
        }
      });
    };
    recurFunc(locmenu);
    setCmsCheckedKeys(checkedcomp);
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

  const getActiveIdAndValue = (activeLists) => {
    const { activeIdList, activeValueList } = activeLists.reduce(
      (result, e) => {
        if (e.isactive) {
          result.activeIdList.push(e.value);
          result.activeValueList.push(e.label);
        }
        return result;
      },
      { activeIdList: [], activeValueList: [] }
    );
    return { activeIdList, activeValueList };
  };

  const toggleModal = () => {
    closeModal(!openModal);
  };

  const cancelModal = () => {
    setEscalatedcheckedkeys([]);
    toggleModal(!openModal);
  };

  const handleSubmit = (e) => {
    let regQuesComponent = _.cloneDeep(filteredSelectedReqQuesMenuList);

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
      serviceIds: filteredSelectedServiceMenuList,
      surveyIds: filteredSelectedSurveyMenuList,
      caseStatusFilters: escalatedcheckedkeys,
      cmsFilterList: filteredCMSMenuList,
    };
    componentSelectedSubmit(finalComponent);
    toggleModal();
  };

  const computeLocationSelection = (locationcheckedkeys1, nodeObj) => {
    let tempComp = _.cloneDeep(locMenu);
    // removed nodeObj.halfCheckedKeys from concat. If we again enable cascaded selection
    //removed .checked from "locationcheckedkeys1.checked"
    // add nodeObj.halfCheckedKeys in concat
    let selectedNode = _.concat(locationcheckedkeys1.checked);
    tempComp.forEach(function iter(a) {
      if (selectedNode.includes(a.key)) {
        a.isactive = true;
      } else {
        a.isactive = false;
      }
      Array.isArray(a.children) && a.children.forEach(iter);
    });
    setfilteredSelectedLocationMenuList(tempComp);
  };

  // cms computation code
  const computeCmsSelection = (cmsCheckedKeys, nodeObj) => {
    let selectedKeys = [];
    nodeObj.checkedNodes.forEach((item) => {
      selectedKeys = [...selectedKeys, item.contentId];
    });
    setfilteredCMSMenuList(selectedKeys);
  };

  const computeServiceSelection = (servicecheckedkeys, nodeObj) => {
    let tempComp = _.cloneDeep(serviceMenu);
    let selectedNode = _.concat(servicecheckedkeys, nodeObj.halfCheckedKeys);

    const actieKeyId = tempComp
      .filter((temp) => selectedNode.includes(temp.key))
      .map((temp) => temp.id);
    setfilteredSelectedServiceMenuList(actieKeyId);
  };

  const computeSurveySelection = (nodeObj) => {
    let tempComp = _.cloneDeep(surveyMenu);
    const checkNodeValues = nodeObj.checkedNodes.map(
      (checkNode) => checkNode.value
    );
    const activeKeyValue = tempComp.reduce((result, temp) => {
      if (checkNodeValues.includes(temp.value)) {
        result.push(temp.value);
      }
      return result;
    }, []);
    setFilteredSelectedSurveyMenuList(activeKeyValue);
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

  const handleEscalatedChange = (value) => {
    setEscalatedcheckedkeys(value);
  };

  const onSurveyCheck = (checkedKeys, nodeObj) => {
    setSurveycheckedkeys(checkedKeys);
    computeSurveySelection(nodeObj);
  };

  const onCMSCheck = (checkedKeys, nodeObj) => {
    computeCmsSelection(checkedKeys, nodeObj);
    setCmsCheckedKeys(checkedKeys);
  };

  const onRegQuesCheck = (checkedKeys, nodeObj) => {
    setregquescheckedkeys(checkedKeys);
    computeRegQuesSelection(checkedKeys, nodeObj);
  };

  const onSelectLocation = (selectedLocationKeys, info) => {
    setselectedLocationKeys(selectedLocationKeys);
  };

  const onSelectService = (selectedServiceKeys, info) => {
    setselectedServiceKeys(selectedServiceKeys);
  };

  const onSelectSurvey = (selectedSurveyKeys, info) => {
    setSelectedSurveyKeys(selectedSurveyKeys);
  };

  const onSelectCMS = (selectedCMSKeys, info) => {
    setSelectedCMSKeys(selectedCMSKeys);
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

  return (
    <Modal
      id="menu-selection-modal"
      isOpen={openModal}
      toggle={toggleModal}
      size="lg"
      scrollable="true"
    >
      <ModalHeader toggle={toggleModal}>
        {t("Configure filter")}
        <Button variant="primary" onClick={cancelModal}>
          <i className="fa fa-window-close"></i>
        </Button>
      </ModalHeader>
      <ModalBody className="p-3">
        <div className="container">
          <div className="row">
            <Nav className="configuration-filter" tabs>
              {computeNavLinks()}
            </Nav>
          </div>
          <div className="row">
            <div className="col">
              <TabContent
                className="escalated-tab"
                id="rolebase-filter-tab"
                activeTab={activeTab}
              >
                <TabPane tabId={"Registration"} key={`tabpane-Registration}`}>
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
                </TabPane>
                <TabPane tabId={"Location"} key={`tabpane-Location}`}>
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
                </TabPane>
                <TabPane tabId={"CMS"} key={`tabpane-CMS}`}>
                  <Tree
                    checkable
                    onExpand={onExpand}
                    expandedKeys={expandedKeys}
                    autoExpandParent={autoExpandParent}
                    onCheck={(checkedKeys, nodeObj) =>
                      onCMSCheck(checkedKeys, nodeObj)
                    }
                    checkedKeys={cmsCheckedKeys}
                    defaultCheckedKeys={cmsCheckedKeys}
                    onSelect={(e) => onSelectCMS(e)}
                    selectedKeys={selectedCMSKeys}
                    treeData={cmsComponent}
                  />
                </TabPane>
                <TabPane tabId={"Service"} key={`tabpane-Service}`}>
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
                    selectedKeys={selectedServiceKeys}
                    treeData={serviceMenu}
                  />
                </TabPane>
                <TabPane tabId={"Survey"} key={`tabpane-Survey}`}>
                  <Tree
                    checkable
                    onExpand={onExpand}
                    expandedKeys={expandedKeys}
                    autoExpandParent={autoExpandParent}
                    onCheck={(checkedKeys, nodeObj) =>
                      onSurveyCheck(checkedKeys, nodeObj)
                    }
                    checkedKeys={surveycheckedkeys}
                    onSelect={(e) => onSelectSurvey(e)}
                    selectedKeys={selectedSurveyKeys}
                    treeData={surveyMenu}
                  />
                </TabPane>
                <TabPane tabId={"Escalated"} key={`tabpane-Escalated}`}>
                  <CheckPicker
                    data={escalatedList}
                    searchable={false}
                    value={escalatedcheckedkeys}
                    style={{ width: "100%" }}
                    onChange={handleEscalatedChange}
                    placeholder="Select without search"
                  />
                </TabPane>
              </TabContent>
            </div>
          </div>
        </div>
      </ModalBody>
      <ModalFooter>
        <Button color="primary" size="md" onClick={(e) => handleSubmit(e)}>
          {t("Done")}
        </Button>{" "}
        <Button color="secondary" size="md" onClick={() => cancelModal()}>
          {t("Cancel")}
        </Button>
      </ModalFooter>
    </Modal>
  );
};

export default MasterDataSelectionModal;

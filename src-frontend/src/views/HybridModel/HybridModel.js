import React, { useState, useEffect } from "react";
import _ from "lodash";
import { connect } from "react-redux";
import { Trans, useTranslation } from "react-i18next";
import paginationFactory from "react-bootstrap-table2-paginator";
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
  Nav,
  NavItem,
  NavLink,
} from "reactstrap";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import Select from "react-select";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
// import { columns } from "./tableconfig";
// import MenuSelectionModal from "./MenuSelectionModal";
// import MasterDataSelectionModal from "./MasterDataSelectionModal";
import { showAlert } from "../../components/core/errorhandling";
import InputComponent from "../../components/Custom/InputComponent";
import {
  filterData,
  filterServiceData,
  computeLocationFilters,
  getCountryNameCode,
} from "../../helper";
import HybridConfigModal from "./HybridConfigModal";
// import {RoleManagementUtils} from "./RoleManagementUtils"

const componentTypeDashboard = "dashboardSections";
const componentTypeMobile = "mobileSections";
const actionTypeAdd = "add";
const actionTypeEdit = "edit";
const { SearchBar } = Search;

const HybridModel = ({
  UUID,
  communityLanguageLinking,
  selectedLanguageId,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  const [openModal, setopenModal] = useState(false);
  const [openMasterDataModal, setopenMasterDataModal] = useState(false);
  const [noDataText, setnoDataText] = useState("No data foundoading");
  const [tableData, settableData] = useState([]);
  let [form, setform] = useState({});
  const [seletedRoleType, setseletedRoleType] = useState({});
  const [componentMenuType, setcomponentMenuType] = useState({});
  const [componentMenuList, setcomponentMenuList] = useState({});
  const [selectedComponentMenuList, setselectedComponentMenuList] = useState(
    []
  );
  const [masterRoleList, setmasterRoleList] = useState([]);
  const [submittedMenuList, setsubmittedMenuList] = useState({});
  const [submittedFilterList, setsubmittedFilterList] = useState(null);
  const [actionType, setactionType] = useState(actionTypeAdd);
  const [editForm, seteditForm] = useState(false);
  const [selectedRoleDetail, setselectedRoleDetail] = useState({});
  const [masterDataOfAllLanguage, setmasterDataOfAllLanguage] = useState(null);
  const [aRegOptions, setaRegOptions] = useState([]);
  const [aServiceOptions, setaServiceOptions] = useState([]);
  const [selectedReqQuesMenuList, setselectedReqQuesMenuList] = useState([]);
  const [selectedServiceMenuList, setselectedServiceMenuList] = useState([]);
  const [selectedLocationMenuList, setselectedLocationMenuList] = useState([]);

  const [selectedLanguageMasterData, setselectedLanguageMasterData] = useState(
    []
  );
  const [otherLanguageMasterData, setotherLanguageMasterData] = useState([]);
  const [
    formattedOtherLanguageMasterData,
    setformattedOtherLanguageMasterData,
  ] = useState(null);
  const [
    formattedServiceOtherLanguageMasterData,
    setformattedServiceOtherLanguageMasterData,
  ] = useState(null);
  const [aLocationOptions, setaLocationOptions] = useState([]);
  const [loc, setloc] = useState([]);
  const [locationByCommunityId, setlocationByCommunityId] = useState({});
  const [componentMenu, setComponentMenu] = useState([]);

  useEffect(() => {
    if (UUID) {
      getLocationByCommunityId();
    }
  }, [UUID]);

  useEffect(() => {
    if (UUID && locationByCommunityId) {
      getCommunitywiseRoleList();
      getComponentList();
      getMasterRoleTypeList();
      getMasterRegion();
    }
  }, [UUID, locationByCommunityId]);

  useEffect(() => {
    if (UUID && communityLanguageLinking) {
      getMasterDataAllLanguage();
    }
  }, [UUID, communityLanguageLinking]);

  useEffect(() => {
    if (masterDataOfAllLanguage) {
      // console.log('masterDataOfAllLanguage>>', masterDataOfAllLanguage)
      computeFilterMasterData();
    }
  }, [masterDataOfAllLanguage]);

  useEffect(() => {
    if (aRegOptions && aRegOptions.length && selectedRoleDetail) {
      // console.log('masterDataOfAllLanguage>>', masterDataOfAllLanguage)
      if (selectedRoleDetail.roleSpecificFilters) {
        computefilterdata(selectedRoleDetail.roleSpecificFilters);
      }
      if (
        selectedRoleDetail.roleSpecificFilters &&
        selectedRoleDetail.roleSpecificFilters.geoLocationFilter
      ) {
        computefilterlocationdata(
          selectedRoleDetail.roleSpecificFilters.geoLocationFilter
        );
      }
    }
  }, [selectedRoleDetail]);

  const getLocationByCommunityId = () => {
    let oReqLocationMasterList = {
      communityId: UUID,
      countryIds: [],
      levelId: 1,
    };
    API.post(
      URL.getMasterLocationDataUsingCommunityId,
      oReqLocationMasterList
    ).then((res) => {
      let masterLocationByCommunityId = {};
      if (res && res.data && res.data.data) {
        if (res.data.data[0]) {
          masterLocationByCommunityId = res.data.data[0];
          Object.keys(masterLocationByCommunityId).forEach((o) => {
            if (
              o.includes("World") ||
              o.includes("WORLD") ||
              o.includes("world")
            ) {
              delete masterLocationByCommunityId[o];
            }
          });
        }
        setlocationByCommunityId([masterLocationByCommunityId]);

        let aLocOptions = [];
        ([masterLocationByCommunityId] || []).forEach((e) => {
          computeLocationOptionsNewFormat(aLocOptions, e);
        });
        setaLocationOptions(aLocOptions);
      }
    });
  };

  const getMasterRegion = () => {
    // API.post("/master/getMasterLocationDataByCountryIds", {
    //   countryIds: [],
    // }).then((res) => {
    //   console.log("getMasterRegion>>", res);
    // });
  };

  // const getAllLangFilter = () => {
  //   var tempallLangFilter = [];
  //   for (let i = 0; i < communityLanguageLinking.length; i++) {
  //     let oRequest = {
  //       communityId: UUID,
  //       languageId: communityLanguageLinking[i].languageId,
  //     };
  //     API.post(URL.getGlobalFiltersForCommunity, oRequest).then(({ data }) => {
  //       tempallLangFilter.push({response: data.data, languageid: communityLanguageLinking[i].languageId});
  //     });
  //   }
  //   setallLangFilter(tempallLangFilter);
  // };

  const getMasterDataAllLanguage = () => {
    setLoading(true);
    let p = [];
    let masterdataofalllanguage = [];
    communityLanguageLinking.map((langobj) => {
      let oRequest = {
        communityId: UUID,
        languageId: langobj.languageId,
      };
      p.push(API.post(URL.getGlobalFiltersForCommunity, oRequest));
    });

    Promise.all([...p]).then((res) => {
      // console.log('getMasterDataAllLanguage>>', res)
      res.map((o) => {
        masterdataofalllanguage.push(o.data.data);
      });
      setmasterDataOfAllLanguage(masterdataofalllanguage);
      setLoading(false);
    });
  };

  const computeGeoLocationOptions = (p_data, p_loc) => {
    return new Promise(async (resolve, reject) => {
      if (Array.isArray(p_loc)) {
        p_loc.forEach((e) => {
          if (p_data == e) {
            // return true
            resolve(true);
          }
          // p_data.push({ value: e, label: e });
        });
      } else {
        for (let i in p_loc) {
          // let oTemp = { value: i, label: i, children: [] };
          if (p_data.label == i) {
            // return true
            resolve(true);
          }
          await computeGeoLocationOptions(i, p_loc[i]);
        }
      }
    });
  };

  function computeComponentMenu(menuoption, geolocation) {
    return new Promise(async (resolve, reject) => {
      let updateMenuList = [];
      updateMenuList = menuoption.map(async (e, index) => {
        let { label, value, children, optionkey, parentname } = e;
        if (children && children.length > 0) {
          let found = await computeGeoLocationOptions(e, geolocation),
            isactive = false;
          if (found) {
            isactive = true;
          }

          return {
            ...e,
            key: `${label}${value}`,
            title: label,
            parent: parentname,
            isactive: isactive,
            children: await computeComponentMenu(children),
            // children: [],
          };
        }

        let found = await computeGeoLocationOptions(e, geolocation),
          isactive = false;
        if (found) {
          isactive = true;
        }

        return {
          ...e,
          key: `${label}${value}`,
          id: value,
          title: label,
          optionkey: optionkey,
          isactive: isactive,
          parent: parentname,
          // children: []
        };
      });

      updateMenuList.map((res) => {
        res.then((res1) => {});
      });
      // return updateMenuList;
      // resolve(updateMenuList);
    });
  }

  const computefilterlocationdata = (geolocationfilter) => {
    // let list = computeComponentMenu(aLocationOptions, geolocationfilter[0]);
    // console.log("computefilterlocationdata>>11", list);
    // computeComponentMenu(aLocationOptions, geolocationfilter)
    // .then(res => {
    //   console.log('aLocationOptions>>', res)
    // })
    // setserviceMenu(list);
  };

  const computeServiceDD = (p_aOptions, p_aQues, serviceId = 0) => {
    p_aQues.forEach((e) => {
      let {
          dependentQuestionsList,
          question,
          title,
          id,
          optionMap,
          subQuestionId,
        } = e,
        oOption = {
          label: question,
          value: subQuestionId ? `${id}~${subQuestionId}` : id,
          type: "q",
        };
      if (optionMap && Object.keys(optionMap).length) {
        oOption.children = [];
        for (let k in optionMap) {
          let oTempOption = {
              value: subQuestionId
                ? `${id}~${subQuestionId}~${k}`
                : `${id}~${k}`,
              label: optionMap[k],
              type: "o",
            },
            aDeps = [];
          if (dependentQuestionsList && dependentQuestionsList.length > 0) {
            aDeps = dependentQuestionsList.filter(
              ({ selectedOption }) => (selectedOption || []).indexOf(k) > -1
            );
            if (aDeps.length > 0) {
              oTempOption.children = [];
              computeServiceDD(oTempOption.children, aDeps, serviceId);
            }
          }
          oOption.children.push(oTempOption);
        }
      }
      p_aOptions.push(oOption);
    });
  };

  const computeRegistrationDD = (p_aOptions, p_aQues) => {
    p_aQues.forEach((e) => {
      let {
          dependentQuestionsList,
          question,
          name,
          questionId,
          id,
          optionMap,
          subQuestionId,
        } = e,
        oOption = {
          label: question,
          value: subQuestionId ? `${questionId}~${subQuestionId}` : questionId,
          type: "q",
          currentId: id,
          leveloneparentid: subQuestionId ? subQuestionId : questionId,
          toplevelquestionid: questionId,
        };
      if (optionMap && Object.keys(optionMap).length) {
        oOption.children = [];
        for (let k in optionMap) {
          oOption.children.push({
            value: subQuestionId
              ? `${questionId}~${subQuestionId}~${optionMap[k]}`
              : `${questionId}~${optionMap[k]}`,
            label: optionMap[k],
            type: "o",
            parentid: questionId,
            optionkey: k,
            currentId: id,
            leveloneparentid: subQuestionId ? subQuestionId : questionId,
            toplevelquestionid: questionId,
          });
        }
      }
      if (dependentQuestionsList && dependentQuestionsList.length > 0) {
        if (!oOption.children) {
          oOption.children = [];
        }
        computeRegistrationDD(oOption.children, dependentQuestionsList);
      }
      p_aOptions.push(oOption);
    });
  };

  const computeLocationOptionsNewFormat = (p_data, p_loc, parentname) => {
    if (Array.isArray(p_loc)) {
      p_loc.forEach((e) => {
        let splitName = e.split("@#");
        let name = splitName[0];
        let code = splitName[1];
        let aliceName = splitName[2];
        p_data.push({
          value: code,
          label: name,
          parentname: parentname,
          finalAliceName: aliceName,
        });
      });
    } else {
      for (let i in p_loc) {
        let splitName = i.split("@#");
        let name = splitName[0];
        let code = splitName[1];
        let aliceName = splitName[2];
        let oTemp = {
          value: code,
          label: name,
          children: [],
          parentname: parentname,
          finalAliceName: aliceName,
        };
        computeLocationOptionsNewFormat(oTemp.children, p_loc[i], code);
        p_data.push(oTemp);
      }
    }
  };

  const computeLocationOptions = (p_data, p_loc, parentname) => {
    if (Array.isArray(p_loc)) {
      p_loc.forEach((e) => {
        p_data.push({ value: e, label: e, parentname: parentname });
      });
    } else {
      for (let i in p_loc) {
        let oTemp = {
          value: i,
          label: i,
          children: [],
          parentname: parentname,
        };
        computeLocationOptions(oTemp.children, p_loc[i], i);
        p_data.push(oTemp);
      }
    }
  };

  const computeFilterMasterData = () => {
    // let masterdataofselectedlang = masterDataOfAllLanguage[0]
    let masterdataofselectedlang = masterDataOfAllLanguage.find(
      (ol, i) => ol?.languageId == selectedLanguageId
    );

    let otherLanguages = masterDataOfAllLanguage.filter(
      (ol, i) => ol?.languageId !== selectedLanguageId
    );

    setselectedLanguageMasterData(masterdataofselectedlang);
    setotherLanguageMasterData(otherLanguages);

    // let {
    //   registrationQuestionsFilters
    // } = masterdataofselectedlang

    let {
        registrationQuestionsFilters,
        serviceFilters,
        surveyFilters,
        nearmeFilters,
        locationFilters,
      } = masterdataofselectedlang ? masterdataofselectedlang : {},
      aOptions = [],
      aRegQuestions = (registrationQuestionsFilters || []).map((e) => {
        return e.questionList[0];
      });

    computeRegistrationDD(aOptions, aRegQuestions);
    setaRegOptions(aOptions);

    let formattedotherlangarr = [];
    let formattedserviceotherlangarr = [];
    otherLanguages.forEach((ol) => {
      if (ol !== null) {
        let { registrationQuestionsFilters, serviceFilters } = ol ? ol : {},
          otherlangarr = [],
          aRegQuestions1 = (registrationQuestionsFilters || []).map((e) => {
            return e.questionList[0];
          });
        computeRegistrationDD(otherlangarr, aRegQuestions1);
        formattedotherlangarr.push(otherlangarr);

        let aServiceQs = (serviceFilters || []).map((e) => {
          let aList = e.serviceQuestions.length > 0 ? e.serviceQuestions : [];
          if (e.serviceQuestions.length > 0) {
            let oTemp = {
              serviceId: e.serviceQuestions[0].serviceId,
              name: e.serviceQuestions[0].serviceName
                ? e.serviceQuestions[0].serviceName
                : "",
              questionnaire: [],
            };
            aList.forEach((e) => {
              oTemp.questionnaire.push(e.questionnaire[0]);
            });
            return oTemp;
          }
        });
        let records = aServiceQs.filter((x) => x !== undefined);
        let aServ = [];
        records.forEach((e) => {
          let { name, serviceId, questionnaire } = e,
            oOption = {
              label: name,
              value: serviceId,
              //label: name,
              children: [],
            };
          computeServiceDD(oOption.children, questionnaire, serviceId);
          aServ.push(oOption);
        });

        formattedserviceotherlangarr.push(aServ);
      }
    });

    setformattedOtherLanguageMasterData(formattedotherlangarr);
    setformattedServiceOtherLanguageMasterData(formattedserviceotherlangarr);

    let aServiceQs = (serviceFilters || []).map((e) => {
      let aList = e.serviceQuestions.length > 0 ? e.serviceQuestions : [];
      if (e.serviceQuestions.length > 0) {
        let oTemp = {
          serviceId: e.serviceQuestions[0].serviceId,
          name: e.serviceQuestions[0].serviceName
            ? e.serviceQuestions[0].serviceName
            : "",
          questionnaire: [],
        };
        aList.forEach((e) => {
          oTemp.questionnaire.push(e.questionnaire[0]);
        });
        return oTemp;
      }
    });

    let records = aServiceQs.filter((x) => x !== undefined);
    let aServ = [];
    records.forEach((e) => {
      let { name, serviceId, questionnaire } = e,
        oOption = {
          label: name,
          value: serviceId,
          //label: name,
          children: [],
        };
      computeServiceDD(oOption.children, questionnaire, serviceId);
      aServ.push(oOption);
    });
    setaServiceOptions(aServ);

    /*  */

    let aLocOptions = [];

    // (locationByCommunityId || locationFilters || []).forEach((e) => {
    locationByCommunityId &&
      locationByCommunityId.length > 0 &&
      locationByCommunityId.forEach((e) => {
        computeLocationOptionsNewFormat(aLocOptions, e);
      });
    const locationFinalData = handleModificationType(aLocOptions);
    setaLocationOptions(locationFinalData);

    /*  */
  };

  const getMasterRoleTypeList = () => {
    setLoading(true);
    API.post(URL.getMasterRoleTypeList)
      .then((res) => {
        let temprolelist = res.data.data.map((ele) => {
          return { value: ele.id, label: ele.roleType };
        });
        setmasterRoleList(temprolelist);
        setLoading(false);
      })
      .catch((e) => {
        showAlert(e);
      });
  };

  const getCommunitywiseRoleList = () => {
    setLoading(true);
    let oRoleListRequest = {
      communityId: UUID,
      isHybrid: true,
    };
    API.post(URL.getCommunitywiseRoleList, oRoleListRequest)
      .then((res) => {
        if (res.data.data == null) {
          settableData([]);
        } else {
          let updatedTable = res.data.data.map((ele) => {
            return { ...ele, roleType: ele.masterRoleType.roleType };
          });
          settableData(updatedTable);
        }
        setLoading(false);
      })
      .catch((err) => {
        settableData([]);
        setLoading(false);
        showAlert();
      });
  };

  const getComponentList = () => {
    setLoading(true);
    let getComponentListRequest = {
      communityId: UUID,
    };
    API.post(URL.getComponentList, getComponentListRequest)
      .then((res) => {
        if (res.data.data == null) {
          setcomponentMenuList({});
        } else {
          setcomponentMenuList(res.data.data);
          setsubmittedMenuList(res.data.data.componentList);
        }
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
  };

  const getRoleDetails = (params) => {
    setLoading(true);
    let getRoleDetailsRequest = params;
    API.post(URL.getRoleDetails, getRoleDetailsRequest)
      .then((res) => {
        setform({
          roleName: res.data.data.roleName,
          roleType: {
            value: res.data.data.roleType.id,
            label: res.data.data.roleType.roleType,
          },
        });
        setsubmittedFilterList(res.data.data.roleSpecificFilters);
        setseletedRoleType({
          label: res.data.data.roleType.roleType,
          value: res.data.data.roleType.id,
        });
        setselectedRoleDetail(res.data.data);

        if (
          res.data.data.roleSpecificFilters &&
          res.data.data.roleSpecificFilters.geoLocationFilter
        ) {
          let selectedloc = [];
          res.data.data.roleSpecificFilters.geoLocationFilter.map((o) => {
            let formattedmasterloc = locationByCommunityId[0];
            computeSelectedLocation(selectedloc, o, "", formattedmasterloc);
            setloc((loc) => [...loc, ...selectedloc]);
          });
        }
        setsubmittedMenuList(res.data.data.componentList);
        // setselectedReqQuesMenuList(res.data.data.roleSpecificFilters.registrationInfoFilter)
        // setselectedServiceMenuList(res.data.data.roleSpecificFilters.serviceFilters)
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
  };

  const computeSelectedLocation = (
    selectedloc,
    p_loc,
    parentname,
    formattedmasterloc
  ) => {
    if (Array.isArray(p_loc)) {
      let masterloccode = formattedmasterloc.map(
        (d) => getCountryNameCode(d).code
      );
      selectedloc.push(...masterloccode);
    } else {
      for (let g in p_loc) {
        for (const m in formattedmasterloc) {
          let { name, code } = getCountryNameCode(m);
          if (g == name) {
            if (Object.keys(p_loc[g]).length == 0) {
              selectedloc.push(code);
            } else {
              computeSelectedLocation(
                selectedloc,
                p_loc[g],
                code,
                formattedmasterloc[m]
              );
            }
          }
        }
      }
    }
  };

  const computefilterdata = async (roleSpecificFilters) => {
    let { registrationInfoFilter } = roleSpecificFilters;
    let temparr = [];
    // registrationInfoFilter.map(k => {
    // aRegOptions.forEach(p => {
    //   let found = registrationInfoFilter.find(o => o.questionId == p.value)
    //   if(found) {
    //     temparr.push({
    //       ...p,
    //       isactive: true
    //     })
    //   } else {
    //     temparr.push({
    //       ...p,
    //       isactive: false
    //     })
    //   }
    // })
    // })
    let finalregarr = [];
    // console.log('computeActiveRegQuesComponent>>', selectedReqQuesMenuList)
    // const recurFunc = (aRegOptions) => {
    //   aRegOptions.map((e, index) => {
    //     // let { componentId, name, path, isactive, childs } = e;
    //     let { label, value, children, childs, isactive, type, parentid } = e;
    //     if (children && children.length > 0) {
    //       return recurFunc(children);
    //     }

    //     let found = registrationInfoFilter.find(o => o.questionId == parentid && o.option == label)
    //     let isactivestatus = false
    //     if(found) {
    //       isactivestatus = true
    //     }
    //     // if (isactive) {
    //       finalregarr.push({
    //         ...e,
    //         isactive: isactivestatus
    //       });
    //     // }
    //   });
    // };
    // recurFunc(aRegOptions);
    // console.log('checkedcomp>>>', checkedcomp, finalregarr);

    const recurFunc = (aRegOptions) => {
      let updateMenuList = [];
      updateMenuList = aRegOptions.map((e, index) => {
        let { label, value, children, parentid } = e;

        if (children && children.length > 0) {
          let found = registrationInfoFilter
            ? registrationInfoFilter.find((o) => o.questionId == value)
            : false;
          let isactivestatus = false;
          if (found) {
            isactivestatus = true;
          }

          return {
            ...e,
            key: `${label}${value}`,
            title: label,
            isactive: isactivestatus,
            children: recurFunc(children),
            // children: [],
          };
        }

        let cfound = registrationInfoFilter
          ? registrationInfoFilter.find(
              (o) => o.questionId == parentid && o.option == label
            )
          : false;
        let cisactivestatus = false;
        if (cfound) {
          cisactivestatus = true;
        }

        return {
          ...e,
          key: `${label}${value}`,
          id: value,
          title: label,
          isactive: cisactivestatus,
          // children: []
        };
      });

      return updateMenuList;
    };
    // let list = []
    // if(aRegOptions && registrationInfoFilter) {
    let list = await recurFunc(aRegOptions);
    // }

    setaRegOptions(list);
  };

  const addRole = (params) => {
    setLoading(true);
    let addRoleReq = params;
    API.post(URL.addRole, addRoleReq)
      .then((res) => {
        getCommunitywiseRoleList();
        resetForm();
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
  };

  const updateRole = (params) => {
    setLoading(true);
    let updateRoleReq = params;
    API.put(URL.updateRole, updateRoleReq)
      .then((res) => {
        getCommunitywiseRoleList();
        resetForm();
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
  };

  const openMenuComponent = (componenttype) => {
    setcomponentMenuType(componenttype);
    // setselectedComponentMenuList(submittedMenuList["mobileSections"]);
    // let list = computeComponentMenu(submittedMenuList["mobileSections"])
    // setComponentMenu(list);
    setopenModal(true);
  };

  const openMasterDataComponent = (componenttype) => {
    // setcomponentMenuType(componenttype);
    // setselectedComponentMenuList(submittedMenuList[componenttype]);
    setopenMasterDataModal(true);
  };

  const handleInputChange = (field, val, langid) => {
    let updatedForm = Object.assign({}, form);
    updatedForm = {
      ...form,
      [field]: val,
    };
    setform(updatedForm);
  };

  const handleSelect = (field, option, langid) => {
    let updatedForm = Object.assign({}, form);
    updatedForm = {
      ...form,
      [field]: option,
    };
    setseletedRoleType(option);
    setform(updatedForm);
  };

  const handleSubmitComponentSelected = (menulist) => {
    let menuObj = Object.assign({}, submittedMenuList);
    menuObj[componentMenuType] = menulist;
    setsubmittedMenuList(menuObj);
  };

  //   const handleSubmitMasterDataSelected = (menulist) => {
  //     console.log("handleSubmitMasterDataSelected>>", menulist);
  //     let menuObj = Object.assign({}, submittedFilterList);
  //     // return
  //     if (menulist["registrationquestion"])
  //       menuObj["registrationInfoFilter"] = menulist["registrationquestion"];

  //     if (menulist["geoLocationFilter"])
  //       if(menulist["geoLocationFilter"] &&
  //       (Array.isArray(menulist["geoLocationFilter"]) ||
  //       Object.keys(menulist["geoLocationFilter"]).length)
  //       ) {
  //         menuObj["geoLocationFilter"] = [menulist["geoLocationFilter"]];
  //       } else {
  //         menuObj["geoLocationFilter"] = null
  //       }

  //     if(menulist["locationcheckedkeys"]) {
  //       // let filteredLoc = computeLocationFilters([menulist["locationcheckedkeys"]])
  //       // menuObj["locationcheckedkeys"] = [menulist["locationcheckedkeys"]];
  //       // console.log('filteredLoc>>>>', filteredLoc)
  //       setloc(menulist["locationcheckedkeys"])
  //     }
  //     // if(menulist['service'])
  //     // menuObj['serviceFilters'] = menulist['service'];
  //     let registrationBasedFilterNewFormat = RoleManagementUtils.transformFilterData(menuObj)
  //     menuObj['userRegistrationFilterData'] = {userRegQuestionOptionData: registrationBasedFilterNewFormat}
  //     console.log("handleSubmitComponentSelected>>", menuObj);
  //     // return
  //     setsubmittedFilterList(menuObj);
  //   };

  const handleSubmit = (e) => {
    e.preventDefault();
    e.stopPropagation();

    let reqParam = {
      communityId: UUID,
      componentList: submittedMenuList,
      roleName: form.roleName,
      roleType: {
        id: form.roleType.value,
        roleType: form.roleType.label,
      },
      roleSpecificFilters: submittedFilterList,
    };

    addRole(reqParam);
  };

  const updateRoleReq = (e) => {
    e.preventDefault();
    e.stopPropagation();

    let updateReqParam = {
      ...selectedRoleDetail,
      componentList: submittedMenuList,
      roleName: form.roleName,
      roleType: {
        id: form.roleType.value,
        roleType: form.roleType.label,
      },
      roleSpecificFilters: submittedFilterList,
    };

    updateRole(updateReqParam);
  };

  const resetForm = () => {
    setform({});
    // setactionType(actionTypeAdd);
    seteditForm(!editForm);
    setsubmittedMenuList(componentMenuList.componentList);
    setseletedRoleType({});
  };

  const editRoleDetail = (cell, row, rowIndex, formatExtraData) => {
    setactionType(actionTypeEdit);
    seteditForm(!editForm);
    setloc([]);
    getRoleDetails({
      communityId: UUID,
      roleId: row.roleId,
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

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4 rolemgmtpage">
        <div className="row">
          <div className="col-12">
            <Card>
              <CardBody className="table_react_bootstrap responsive_table">
                <HybridConfigModal
                  openModal={openModal}
                  closeModal={() => setopenModal(!openModal)}
                  // componentMenuType={componentMenuType}
                  // selectedComponentMenuList={selectedComponentMenuList}
                  selectedReqQuesMenuList={selectedReqQuesMenuList}
                  selectedServiceMenuList={selectedServiceMenuList}
                  selectedLocationMenuList={loc}
                  aRegOptions={aRegOptions}
                  aServiceOptions={aServiceOptions}
                  aLocationOptions={aLocationOptions}
                  otherLanguageMasterData={otherLanguageMasterData}
                  formattedOtherLanguageMasterData={
                    formattedOtherLanguageMasterData
                  }
                  formattedServiceOtherLanguageMasterData={
                    formattedServiceOtherLanguageMasterData
                  }
                  getLocationByCommunityId={getLocationByCommunityId}
                  handleModificationType={handleModificationType}
                  // componentSelectedSubmit={(menulist) =>
                  //   handleSubmitMasterDataSelected(menulist)
                  // }
                />
              </CardBody>
            </Card>
          </div>
        </div>

        {/* <div className="row">
          <div className="col-12">
            <Card>
              <CardBody className="table_react_bootstrap responsive_table">
                <label for="search-bar-0" class="search-label"><span id="search-bar-0-label" class="sr-only">Search this table</span><input id="search-bar-0" type="text" aria-labelledby="search-bar-0-label" class="form-control " placeholder="Search" value="" /></label>
                <div class="react-bootstrap-table table-responsive">
                  <table class="table table-striped table-hover table-bordered">
                    <thead>
                      <tr>
                        <th tabindex="0" aria-label="Role name sortable" class="sortable">Role name<span class="order-4"></span>
                        </th>
                        <th tabindex="0" aria-label="Role type sortable" class="sortable">Role type<span class="order-4"></span>
                        </th>
                        <th tabindex="0" aria-label="Action sortable" class="sortable w-20percent">Action<span class="order-4"></span></th>
                        <th tabindex="0" aria-label="Action sortable" class="sortable w-20percent">Configure Filters<span class="order-4"></span></th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr>
                        <td>Applicant</td>
                        <td>Applicant</td>
                        <td><button class="btn btn-info">Edit</button></td>
                        <td><button class="btn btn-info">Edit</button></td>
                      </tr>
                      <tr>
                        <td>GuestUser</td>
                        <td>GuestUser</td>
                        <td><button class="btn btn-info">Edit</button></td>
                        <td><button class="btn btn-info">Edit</button></td>
                      </tr>
                      <tr>
                        <td>responder</td>
                        <td>SuperAdmin</td>
                        <td><button class="btn btn-info">Edit</button></td>
                        <td><button class="btn btn-info">Edit</button></td>
                      </tr>
                      <tr>
                        <td>accountability</td>
                        <td>SuperAdmin</td>
                        <td><button class="btn btn-info">Edit</button></td>
                        <td><button class="btn btn-info">Edit</button></td>
                      </tr>
                      <tr>
                        <td>SuperAdmin</td>
                        <td>SuperAdmin</td>
                        <td><button class="btn btn-info">Edit</button></td>
                        <td><button class="btn btn-info">Edit</button></td>
                      </tr>
                    
                    </tbody>
                  </table>
                </div>
              </CardBody>
            </Card>
          </div>
        </div> */}
      </div>
      {/* <HybridConfigModal
        openModal={openModal}
        closeModal={() => setopenModal(!openModal)}
        componentMenuType={componentMenuType}
        selectedComponentMenuList={selectedComponentMenuList}
        componentSelectedSubmit={(menulist) =>
          handleSubmitComponentSelected(menulist)
        }
      /> */}
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  // console.log('rolemanagement>>>', communityData)
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    communityLanguageLinking: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : null,
    selectedLanguageId: selectedLang.languageId,
  };
};

export default connect(mapStateToProps, null)(HybridModel);

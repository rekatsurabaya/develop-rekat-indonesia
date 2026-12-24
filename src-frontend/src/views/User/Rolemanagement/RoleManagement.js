import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import { Trans, useTranslation } from "react-i18next";
import paginationFactory from "react-bootstrap-table2-paginator";
import { Card, CardBody } from "reactstrap";
import ToolkitProvider, { Search } from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import { Form } from "react-bootstrap";
import Select from "react-select";
import API from "../../../services";
import * as URL from "../../../services/urls";
import Loader from "../../../components/loaders/loader";
import { columns } from "./tableconfig";
import MenuSelectionModal from "./MenuSelectionModal";
import MasterDataSelectionModal from "./MasterDataSelectionModal";
import { showAlert } from "../../../components/core/errorhandling";
import InputComponent from "../../../components/Custom/InputComponent";
import { getCountryNameCode } from "../../../helper";
import { RoleManagementUtils } from "./RoleManagementUtils";

const componentTypeDashboard = "dashboardSections";
const componentTypeMobile = "mobileSections";
const actionTypeAdd = "add";
const actionTypeEdit = "edit";
const { SearchBar } = Search;

const RoleManagement = ({
  UUID,
  communityLanguageLinking,
  selectedLanguageId,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  const [openModal, setopenModal] = useState(false);
  const [openMasterDataModal, setopenMasterDataModal] = useState(false);
  const [noDataText, setnoDataText] = useState("No data found");
  const [tableData, settableData] = useState([]);
  let [form, setform] = useState({});
  const [seletedRoleType, setseletedRoleType] = useState({});
  const [componentMenuType, setcomponentMenuType] = useState({});
  const [componentMenuList, setcomponentMenuList] = useState({});
  const [cmsList, setCMSList] = useState({});
  const [selectedComponentMenuList, setselectedComponentMenuList] = useState(
    []
  );
  const [masterRoleList, setmasterRoleList] = useState([]);
  const [submittedMenuList, setsubmittedMenuList] = useState({});
  const [cmsSelectedMenuList, setCMSSelectedMenuList] = useState({});
  const [submittedFilterList, setsubmittedFilterList] = useState(null);
  const [actionType, setactionType] = useState(actionTypeAdd);
  const [editForm, seteditForm] = useState(false);
  const [selectedRoleDetail, setselectedRoleDetail] = useState({});
  const [masterDataOfAllLanguage, setmasterDataOfAllLanguage] = useState(null);
  const [aRegOptions, setaRegOptions] = useState([]);
  const [aServiceOptions, setaServiceOptions] = useState([]);
  const [surveyOptions, setSurveyOptions] = useState([]);
  const [serviceInitialOptionList, setServiceInitialOptionList] = useState([]);
  const [surveyInitialOptionList, setSurveyInitialOptionList] = useState([]);
  const [selectedLocationMenuList, setselectedLocationMenuList] = useState([]);
  const [otherLanguageMasterData, setotherLanguageMasterData] = useState([]);
  const [
    formattedOtherLanguageMasterData,
    setformattedOtherLanguageMasterData,
  ] = useState(null);
  const [aLocationOptions, setaLocationOptions] = useState([]);
  const [loc, setloc] = useState([]);
  const [locationByCommunityId, setlocationByCommunityId] = useState({});
  const [resetFilter, setResetFilter] = useState(false);
  const [escalatedOptions, setEscalatedOptions] = useState([]);

  useEffect(() => {
    if (UUID) {
      getLocationByCommunityId();
      getCmscomponentList();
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
      computeFilterMasterData();
    }
  }, [masterDataOfAllLanguage]);

  useEffect(() => {
    if (aRegOptions && aRegOptions.length && selectedRoleDetail) {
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
            resolve(true);
          }
          // p_data.push({ value: e, label: e });
        });
      } else {
        for (let i in p_loc) {
          // let oTemp = { value: i, label: i, children: [] };
          if (p_data.label == i) {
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
    // computeComponentMenu(aLocationOptions, geolocationfilter)
    // .then(res => {
    //   console.log('aLocationOptions>>', res)
    // })
    // setserviceMenu(list);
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
        p_data.push({ value: code, label: name, parentname: parentname });
      });
    } else {
      for (let i in p_loc) {
        let splitName = i.split("@#");
        let name = splitName[0];
        let code = splitName[1];
        let oTemp = {
          value: code,
          label: name,
          children: [],
          parentname: parentname,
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
    } = masterdataofselectedlang ? masterdataofselectedlang : {};
    let aOptions = [],
      aRegQuestions = (registrationQuestionsFilters || []).map((e) => {
        return e.questionList[0];
      }),
      aFilteredServiceQuestions = (serviceFilters || []).filter((e) => {
        return e.serviceQuestions.length > 0;
      }),
      aServiceQuestions = (aFilteredServiceQuestions || []).map((e) => ({
        value: e.serviceQuestions[0]?.serviceId,
        label: e.serviceQuestions[0]?.serviceName,
        title: e.serviceQuestions[0]?.serviceName,
        id: e.serviceQuestions[0]?.serviceId,
        key: e.serviceQuestions[0]?.serviceName,
        isactive: false,
      })),
      aFilteredSurevyeQuestions = (surveyFilters || []).filter((e) => {
        return e.surveyQuestions.length > 0;
      }),
      aSurveyQuestions = (aFilteredSurevyeQuestions || []).map((e) => ({
        value: e.surveyQuestions[0]?.surveyId,
        label: e.surveyQuestions[0]?.surveyName,
        title: e.surveyQuestions[0]?.surveyName,
        id: e.surveyQuestions[0]?.surveyId,
        key: e.surveyQuestions[0]?.surveyName,
        isactive: false,
      }));
    const initialServiceOptionList = [...aServiceQuestions];
    const initialSurevyOptionList = [...aSurveyQuestions];
    setServiceInitialOptionList(initialServiceOptionList);
    setSurveyInitialOptionList(initialSurevyOptionList);
    setaServiceOptions(aServiceQuestions);
    setSurveyOptions(aSurveyQuestions);

    computeRegistrationDD(aOptions, aRegQuestions);
    setaRegOptions(aOptions);

    let formattedotherlangarr = [];
    let formattedserviceotherlangarr = [];
    otherLanguages.forEach((ol) => {
      if (ol !== null) {
        let { registrationQuestionsFilters } = ol ? ol : {},
          otherlangarr = [],
          aRegQuestions1 = (registrationQuestionsFilters || []).map((e) => {
            return e.questionList[0];
          });
        computeRegistrationDD(otherlangarr, aRegQuestions1);
        formattedotherlangarr.push(otherlangarr);
      }
    });

    setformattedOtherLanguageMasterData(formattedotherlangarr);

    let aLocOptions = [];

    // (locationByCommunityId || locationFilters || []).forEach((e) => {
    locationByCommunityId &&
      locationByCommunityId.length > 0 &&
      locationByCommunityId.forEach((e) => {
        computeLocationOptionsNewFormat(aLocOptions, e);
      });
    setaLocationOptions(aLocOptions);
  
  }
    

    /*  */
  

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

  const getCmscomponentList = () => {
    setLoading(true);
    let getComponentListRequest = {
      communityId: UUID,
      contentId: 1,
      languageId: selectedLanguageId,
    };
    API.post(URL.getContentHierarchyForFilterList, getComponentListRequest)
      .then((res) => {
        if (res.data.data) {
          setCMSList(res.data.data);
          // setsubmittedMenuList(res.data.data.componentList);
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
          adminRegistrationRole: res.data.data.adminRegRole,
          escalatedRole: res.data.data.levelBased,
        });
        setsubmittedFilterList(res.data.data.roleSpecificFilters);
        setseletedRoleType({
          label: res.data.data.roleType.roleType,
          value: res.data.data.roleType.id,
        });
        setselectedRoleDetail(res.data.data);
        if (
          res.data.data.roleSpecificFilters &&
          res.data.data.roleSpecificFilters.caseStatusFiltersforadmins
        ) {
          setEscalatedOptions(
            res.data.data.roleSpecificFilters.caseStatusFiltersforadmins
          );
        }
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
        setCMSSelectedMenuList(
          res.data.data.cmsRoleSpecificFilters?.contentIds
        );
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
    let { registrationInfoFilter, serviceIds, surveyIds } = roleSpecificFilters;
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

    const serviceList = aServiceOptions.map((o) => {
      if (serviceIds?.includes(o.value)) {
        o.isactive = true;
        return o;
      }
      o.isactive = false;
      return o;
    });

    const surveyList = surveyOptions.map((o) => {
      if (surveyIds?.includes(o.value)) {
        o.isactive = true;
        return o;
      }
      o.isactive = false;
      return o;
    });

    setaServiceOptions(serviceList);
    setSurveyOptions(surveyList);
  };

  const addRole = (params) => {
    setLoading(true);
    API.post(URL.addRole, params)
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
    API.put(URL.updateRole, params)
      .then((res) => {
        getCommunitywiseRoleList();
        resetForm();
        seteditForm(!editForm);
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        showAlert();
      });
  };

  const openMenuComponent = (componenttype) => {
    setcomponentMenuType(componenttype);
    setselectedComponentMenuList(submittedMenuList[componenttype]);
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

  const handleSubmitMasterDataSelected = (menulist) => {
    let menuObj = Object.assign({}, submittedFilterList);
    // return
    if (menulist["registrationquestion"])
      menuObj["registrationInfoFilter"] = menulist["registrationquestion"];

    if (menulist["geoLocationFilter"])
      if (
        menulist["geoLocationFilter"] &&
        (Array.isArray(menulist["geoLocationFilter"]) ||
          Object.keys(menulist["geoLocationFilter"]).length)
      ) {
        menuObj["geoLocationFilter"] = [menulist["geoLocationFilter"]];
      } else {
        menuObj["geoLocationFilter"] = null;
      }

    if (menulist["locationcheckedkeys"]) {
      // let filteredLoc = computeLocationFilters([menulist["locationcheckedkeys"]])
      // menuObj["locationcheckedkeys"] = [menulist["locationcheckedkeys"]];
      setloc(menulist["locationcheckedkeys"]);
    }
    if (menulist["serviceIds"]) {
      menuObj["serviceIds"] = menulist["serviceIds"];
    }
    if (menulist["surveyIds"]) {
      menuObj["surveyIds"] = menulist["surveyIds"];
    }
    if (menulist["caseStatusFilters"]) {
      menuObj["caseStatusFiltersforadmins"] = menulist["caseStatusFilters"];
    }

    if (menulist["cmsFilterList"]) {
      menuObj["cmsFilterList"] = menulist["cmsFilterList"];
    }

    // if(menulist['service'])
    // menuObj['serviceFilters'] = menulist['service'];
    let registrationBasedFilterNewFormat =
      RoleManagementUtils.transformFilterData(menuObj, true);
    menuObj["userRegistrationFilterData"] = {
      userRegQuestionOptionData: registrationBasedFilterNewFormat,
    };
    // return
    setsubmittedFilterList(menuObj);
  };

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
      adminRegRole: form.adminRegistrationRole,
      levelBased: form.escalatedRole,
      roleSpecificFilters: submittedFilterList,
      cmsRoleSpecificFilters: {
        contentIds: submittedFilterList.cmsFilterList,
      },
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
      adminRegRole: form.adminRegistrationRole,
      levelBased: form.escalatedRole,
      roleSpecificFilters: submittedFilterList,
      cmsRoleSpecificFilters: {
        contentIds: submittedFilterList.cmsFilterList,
      },
    };
    updateRole(updateReqParam);
  };

  const resetForm = () => {
    setform({});
    setsubmittedMenuList(componentMenuList.componentList);
    setseletedRoleType({});
    const initialSurveyLists = resetSurveyAndService(surveyInitialOptionList);
    const initialServiceLists = resetSurveyAndService(serviceInitialOptionList);
    setSurveyOptions(initialSurveyLists);
    setaServiceOptions(initialServiceLists);
    setResetFilter(!resetFilter);
  };

  const resetAllData = () => {
    resetForm();
    seteditForm(!editForm);
  };

  const resetSurveyAndService = (initialOptions) => {
    return initialOptions.map((initialOption) => {
      return { ...initialOption, isactive: false };
    });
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

  const renderTableColumn = () => {
    /**
     * ADD EDIT BUTTON TO TABLE
     */
    let updatedColumns = [];

    updatedColumns = columns.map((col, index) => {
      if (col.dataField == "action") {
        col.text = t("Action");
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <button
                className="btn btn-info"
                onClick={() =>
                  editRoleDetail(cell, row, rowIndex, formatExtraData)
                }
              >
                {t("Edit")}
              </button>
            );
          },
        };
      }
      if (col.dataField == "roleType") {
        col.text = t("Role type");
      }
      if (col.dataField == "roleName") {
        col.text = t("Role name");
      }
      return col;
    });

    return updatedColumns;
  };
  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4 rolemgmtpage mainrolepage">
        <div className="row">
          <div className="col-12">
            <Card>
              <CardBody className="table_react_bootstrap responsive_table">
                <form onSubmit={handleSubmit}>
                  <div className="form-group row">
                    <div className="col-lg-3 col-md-6 col-sm-12 col">
                      <label htmlFor={`rolename`} className="col-form-label">
                        <Trans>Role Name</Trans>
                      </label>
                    </div>
                    <div className="col-lg-4 col-md-6 col-sm-12">
                      <div className="input-group">
                        <InputComponent
                          // disabled={editForm}
                          required
                          type="text"
                          className={`form-control`}
                          id={`roleName`}
                          name={`roleName`}
                          placeholder={t("Enter rolename ...")}
                          value={form["roleName"] ? form["roleName"] : ""}
                          onChange={({ target }) =>
                            handleInputChange("roleName", target.value)
                          }
                        />
                      </div>
                    </div>
                  </div>
                  <div className="form-group row">
                    <div className="col-lg-3 col-md-6 col-sm-12 col">
                      <label htmlFor={`roletype`} className="col-form-label">
                        <Trans>Select role type</Trans>
                      </label>
                    </div>
                    <div className="col-lg-4 col-md-6 col-sm-12">
                      <div className="input-group">
                        <Select
                          isDisabled={editForm}
                          name="roletype"
                          className="flex-fill p-0"
                          placeholder={t("Please select role type")}
                          options={masterRoleList}
                          onChange={(e) => handleSelect("roleType", e)}
                          value={seletedRoleType}
                        />
                      </div>
                    </div>
                  </div>
                  <div className="form-group row">
                    <Form.Check
                      type="checkbox"
                      id={`checkbox~adminRegistrationRole`}
                      custom
                      style={{ paddingLeft: "2.25rem" }}
                    >
                      <Form.Check.Input
                        type="checkbox"
                        name="adminRegistrationRole"
                        disabled={form["escalatedRole"] ? true : false}
                        checked={
                          form["adminRegistrationRole"]
                            ? form["adminRegistrationRole"]
                            : ""
                        }
                        onChange={({ target }) =>
                          handleInputChange(
                            "adminRegistrationRole",
                            target.checked
                          )
                        }
                      />
                      <Form.Check.Label>
                        {t("Admin Registration Role")}
                      </Form.Check.Label>
                    </Form.Check>
                    <Form.Check
                      type="checkbox"
                      id={`checkbox~levelBased`}
                      custom
                      style={{ paddingLeft: "2.25rem" }}
                    >
                      <Form.Check.Input
                        type="checkbox"
                        name="escalatedRole"
                        disabled={form["adminRegistrationRole"] ? true : false}
                        checked={
                          form["escalatedRole"] ? form["escalatedRole"] : ""
                        }
                        onChange={({ target }) =>
                          handleInputChange("escalatedRole", target.checked)
                        }
                      />
                      <Form.Check.Label>{t("Escalated Role")}</Form.Check.Label>
                    </Form.Check>
                  </div>
                  <div className="form-group row">
                    <div className="col-lg-3 col-md-6 col-sm-12">
                      <div className="input-group">
                        <button
                          type="button"
                          //   disabled={!this.state.formValid}
                          className="mt-3 btn btn-primary btn-md"
                          onClick={(e) =>
                            openMenuComponent(componentTypeDashboard)
                          }
                        >
                          <Trans>Select dasboard component</Trans>{" "}
                        </button>
                      </div>
                    </div>
                    <div className="col-lg-3 col-md-6 col-sm-12">
                      <div className="input-group">
                        <button
                          type="button"
                          //   disabled={!this.state.formValid}
                          className="mt-3 btn btn-primary btn-md"
                          onClick={(e) =>
                            openMenuComponent(componentTypeMobile)
                          }
                        >
                          <Trans>Select mobile component</Trans>{" "}
                        </button>
                      </div>
                    </div>
                    <div className="col-lg-3 col-md-6 col-sm-12">
                      <div className="input-group">
                        <button
                          type="button"
                          //   disabled={!this.state.formValid}
                          className="mt-3 btn btn-primary btn-md"
                          onClick={(e) => openMasterDataComponent()}
                        >
                          <Trans>Select Filters</Trans>{" "}
                        </button>
                      </div>
                    </div>
                  </div>

                  {!editForm && (
                    <button
                      type="submit"
                      //   disabled={!this.state.formValid}
                      className="mt-3 btn btn-primary btn-md yellowbtn"
                    >
                      <Trans>Add</Trans>{" "}
                    </button>
                  )}
                  {editForm && (
                    <>
                      <button
                        className="mt-3 mr-2 btn btn-primary btn-md"
                        onClick={(e) => updateRoleReq(e)}
                      >
                        <Trans>Update</Trans>{" "}
                      </button>
                      <button
                        type="button"
                        //   disabled={!this.state.formValid}
                        className="mt-3 btn btn-danger btn-md"
                        onClick={resetAllData}
                      >
                        <Trans>Cancel</Trans>{" "}
                      </button>
                    </>
                  )}
                </form>
              </CardBody>
            </Card>
          </div>
        </div>
        <div className="row">
          <div className="col-12">
            <Card>
              <CardBody className="table_react_bootstrap responsive_table">
                {/* <div className="row"> */}
                <ToolkitProvider
                  keyField="roleName"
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
                        keyField="roleName"
                      />
                    </div>
                  )}
                </ToolkitProvider>
                {/* </div> */}
              </CardBody>
            </Card>
          </div>
        </div>
      </div>
      <MenuSelectionModal
        openModal={openModal}
        closeModal={() => setopenModal(!openModal)}
        componentMenuType={componentMenuType}
        selectedComponentMenuList={selectedComponentMenuList}
        componentSelectedSubmit={(menulist) =>
          handleSubmitComponentSelected(menulist)
        }
      />
      <MasterDataSelectionModal
        openModal={openMasterDataModal}
        closeModal={() => setopenMasterDataModal(!openMasterDataModal)}
        selectedLocationMenuList={loc}
        aRegOptions={aRegOptions}
        serviceOptions={aServiceOptions}
        surveyOptions={surveyOptions}
        escalatedOptions={escalatedOptions}
        aLocationOptions={aLocationOptions}
        cmsDataList={cmsList}
        cmsSelectedMenuList={cmsSelectedMenuList}
        otherLanguageMasterData={otherLanguageMasterData}
        formattedOtherLanguageMasterData={formattedOtherLanguageMasterData}
        componentSelectedSubmit={(menulist) =>
          handleSubmitMasterDataSelected(menulist)
        }
        resetFilter={resetFilter}
      />
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    communityLanguageLinking: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : null,
    selectedLanguageId: selectedLang.languageId,
  };
};

export default connect(mapStateToProps, null)(RoleManagement);

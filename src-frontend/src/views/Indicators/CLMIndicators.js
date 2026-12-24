import React, { useState, useEffect } from "react";
import {
  TabContent,
  TabPane,
  Nav,
  NavItem,
  NavLink,
  Row,
  Col,
  Container,
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
  Button,
  Alert,
} from "reactstrap";
import { connect } from "react-redux";
/* import Reportingdashboard from './Reportingdashboard';
import Privacy from './Privacy'; */
import Loader from "../../components/loaders/loader";
import ComputServiceTab from "./ComputServiceTab";
import API from "../../services";
import * as URL from "../../services/urls";
import FilterDropdown from "../Inbox/FilterDropdown";

import { useTranslation } from "react-i18next";
import { showAlert } from "../../components/core/errorhandling";

let defaultId = 0;
let defaultName = "";

const CLMIndicators = ({ UUID, languageId, componentId }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [activeTab, setactiveTab] = useState("");

  const [ageOptions, setageOptions] = useState([]);
  const [age, setAge] = useState(null);
  const [ageDD, setageDD] = useState(false);

  const [genderOptions, setgenderOptions] = useState([]);
  const [gender, setgender] = useState(null);
  const [genderDD, setgenderDD] = useState(false);

  const [keypopOptions, setkeypopOptions] = useState([]);
  const [keypop, setkeypop] = useState(null);
  const [keypopDD, setkeypopDD] = useState(false);

  const [facilityOptions, setfacilityOptions] = useState([]);
  const [facility, setfacility] = useState(null);
  const [facilityDD, setfacilityDD] = useState(false);

  const [locationData, setlocationData] = useState(null);
  const [locationLevelId, setlocationLevelId] = useState(4);
  const [showFilters, setshowFilters] = useState(false);

  const [countryOptions, setcountryOptions] = useState([]);
  const [country, setcountry] = useState(null);
  const [countryDD, setcountryDD] = useState(false);

  const [provinceOptions, setprovinceOptions] = useState([]);
  const [province, setprovince] = useState(null);
  const [provinceDD, setprovinceDD] = useState(false);

  const [districtOptions, setdistrictOptions] = useState([]);
  const [district, setdistrict] = useState(null);
  const [districtDD, setdistrictDD] = useState(false);

  const [listOfServices, setListOfServices] = useState([]);
  const [caselist, setCaseList] = useState([]);

  const [questionBank, setquestionBank] = useState(null);

  const computeOptions = (p_optionMap, p_id) => {
    let i,
      aTemp = [];
    for (i in p_optionMap) {
      aTemp.push({ text: i, label: p_optionMap[i], questionId: p_id });
    }
    return aTemp;
  };

  useEffect(() => {
    let oServiceListRequest = { communityId: UUID, languageId: 1 };
    API.post(URL.getServiceByCommunityId, oServiceListRequest)
      .then(({ data }) => {
        let oServ = data.data;
        let aServ = Array.isArray(oServ) ? oServ : [];
        if (aServ.length > 0) {
          defaultId = aServ[0].id;
          defaultName = aServ[0].name;
          loadData(defaultId, defaultName);
        }
        setListOfServices(aServ);
        setLoading(false);
      })
      .catch((e) => {
        showAlert(e);
      });
  }, []);

  const loadData = (id, defaultTab) => {
    let oConfigFilter = {
      communityId: UUID,
      componentId: componentId,
      languageId: languageId,
    };
    API.post(URL.getConfiguredPageDetails, oConfigFilter)
      .then(({ data }) => {
        let { filterCriteria } = data.data ? data.data : {},
          { locationCriteria } = filterCriteria ? filterCriteria : {},
          { questionList } = filterCriteria ? filterCriteria : {},
          nLevelId =
            locationCriteria && locationCriteria[0]
              ? locationCriteria[0].levelId
              : 4,
          questionListconfig = questionList ? questionList : [];
        setlocationLevelId(nLevelId);
        setshowFilters(!!data.data);
        let oRequest = {
            communityId: UUID,
            languageId: languageId,
            contentId: 73,
          },
          oLocationFilterReq = {
            communityId: UUID,
            levelId: nLevelId,
          },
          //  oServiceListRequest = { communityId: UUID, languageId: 1 },
          oCaseListRequest = {
            caseHistoryFlag: false,
            communityId: UUID,
            dependentQuestionResponseFlag: true,
            languageId: languageId,
            locationDetailsFlag: false,
            networkDataFlag: false,
            parentQuestionResponseFlag: true,
            questionResponseAnalysisFlag: true,
            serviceId: id,
            townshipDataFlag: false,
          },
          oStaticContent = API.post(URL.getStaticContent, oRequest),
          // oServiceList = API.post(URL.getServiceByCommunityId, oServiceListRequest),
          oCaseList = API.post(
            URL.getServiceAnalysisByCommunityId,
            oCaseListRequest
          ),
          oLocationFilter = API.post(
            URL.getFilerByLocationForCommunityId,
            oLocationFilterReq
          );

        Promise.all([oStaticContent, oCaseList, oLocationFilter])
          .then(([contentList, caselist, locations]) => {
            let oData = contentList.data.data
                ? contentList.data.data.contentList[0]
                : {},
              { questionList } = oData,
              aLocation = locations.data ? locations.data.data : [],
              oProvince = {};
            if (questionList) {
              questionList.forEach((e) => {
                let { questionId, optionMap, name } = e,
                  oMap = computeOptions(optionMap, questionId);
                if (questionListconfig.indexOf(questionId) > -1) {
                  if (name === "age") {
                    setageOptions(oMap);
                  } else if (name === "gender") {
                    setgenderOptions(oMap);
                  } else if (name === "keypop") {
                    setkeypopOptions(oMap);
                  } else if (name === "facility") {
                    setfacilityOptions(oMap);
                  }
                }
              });
            }
            //;
            let aCaselist = Array.isArray(caselist.data.data)
              ? caselist.data.data
              : [];

            //;
            aLocation.forEach((e) => {
              for (let p in e) {
                oProvince[p] = e[p];
              }
            });
            setlocationData(oProvince);
            let oPro = computeOptions(Object.keys(oProvince));
            if (nLevelId === 2) {
              setcountryOptions(oPro);
            } else {
              setprovinceOptions(oPro);
            }
            //;
            /* Declined cases removed */
            aCaselist = aCaselist.filter(
              ({ caseStatus }) => caseStatus !== "Declined"
            );
            /*  */

            setCaseList(aCaselist);
            setactiveTab(defaultTab);
            loadQuestions(id);
          })
          .catch((err) => {
            setLoading(false);
          });
      })
      .catch((e) => {
        showAlert(e);
      });
  };
  useEffect(() => {
    // let oConfigFilter = {
    //   communityId: UUID,
    //   componentId: componentId,
    //   languageId: languageId
    // };
    // API.post(URL.getConfiguredPageDetails, oConfigFilter).then(({ data }) => {
    //   let { filterCriteria } = data.data ? data.data : {},
    //     { locationCriteria } = filterCriteria ? filterCriteria : {},
    //     { questionList } = filterCriteria ? filterCriteria : {},
    //     nLevelId = locationCriteria && locationCriteria[0] ? locationCriteria[0].levelId : 4,
    //     questionListconfig = questionList ? questionList : [];
    //   setlocationLevelId(nLevelId);
    //   setshowFilters(!!data.data)
    //   let oRequest = {
    //     communityId: UUID,
    //     languageId: languageId,
    //     contentId: 73,
    //   },
    //     oLocationFilterReq = {
    //       communityId: UUID,
    //       levelId: nLevelId,
    //     },
    //     //  oServiceListRequest = { communityId: UUID, languageId: 1 },
    //     oCaseListRequest = {
    //       "caseHistoryFlag": false,
    //       "communityId": UUID,
    //       "dependentQuestionResponseFlag": true,
    //       "languageId": 1,
    //       "locationDetailsFlag": false,
    //       "networkDataFlag": false,
    //       "parentQuestionResponseFlag": true,
    //       "questionResponseAnalysisFlag": true,
    //       "serviceId": defaultId,
    //       "townshipDataFlag": false
    //     },
    //     oStaticContent = API.post(URL.getStaticContent, oRequest),
    //     // oServiceList = API.post(URL.getServiceByCommunityId, oServiceListRequest),
    //     oCaseList = API.post(
    //       URL.getServiceAnalysisByCommunityId,
    //       oCaseListRequest
    //     ),
    //     oLocationFilter = API.post(
    //       URL.getFilerByLocationForCommunityId,
    //       oLocationFilterReq
    //     );
    //   Promise.all([oStaticContent, oCaseList, oLocationFilter])
    //     .then(([contentList, caselist, locations]) => {
    //       let oData = contentList.data.data
    //         ? contentList.data.data.contentList[0]
    //         : {},
    //         { questionList } = oData,
    //         aLocation = locations.data ? locations.data.data : [],
    //         oProvince = {};
    //       if (questionList) {
    //         questionList.forEach((e) => {
    //           let { questionId, optionMap, name } = e,
    //             oMap = computeOptions(optionMap, questionId);
    //           if (questionListconfig.indexOf(questionId) > -1) {
    //             if (name === 'age') {
    //               setageOptions(oMap);
    //             } else if (name === 'gender') {
    //               setgenderOptions(oMap);
    //             } else if (name === 'keypop') {
    //               setkeypopOptions(oMap);
    //             } else if (name === 'facility') {
    //               setfacilityOptions(oMap);
    //             }
    //           }
    //         });
    //       }
    //       //;
    //       let aCaselist = Array.isArray(caselist.data.data)
    //         ? caselist.data.data
    //         : [],
    //         sActive = defaultName,
    //         nId = defaultId;
    //       //;
    //       aLocation.forEach((e) => {
    //         for (let p in e) {
    //           oProvince[p] = e[p];
    //         }
    //       });
    //       setlocationData(oProvince);
    //       let oPro = computeOptions(Object.keys(oProvince));
    //       if (nLevelId === 2) {
    //         setcountryOptions(oPro);
    //       } else {
    //         setprovinceOptions(oPro);
    //       }
    //       //;
    //       /* Declined cases removed */
    //       aCaselist = aCaselist.filter(({ caseStatus }) => caseStatus !== 'Declined');
    //       /*  */
    //       setCaseList(aCaselist);
    //       setactiveTab(sActive);
    //       loadQuestions(nId);
    //     })
    //     .catch((err) => {
    //       setLoading(false);
    //     });
    // }).catch(e => {
    //   showAlert(e);
    // });
  }, [UUID]);

  useEffect(() => {
    setprovince(null);
    if (country) {
      let sCountry = country.label,
        oProvince = computeOptions(Object.keys(locationData[sCountry]));
      setprovinceOptions(oProvince);
    }
  }, [country]);

  useEffect(() => {
    setdistrict(null);
    if (province) {
      let sProvince = province.label,
        sCountry = country ? country.label : "",
        nOptions =
          locationLevelId === 4
            ? locationData[sProvince]
            : locationData[sCountry][sProvince],
        oDist = computeOptions(nOptions);
      setdistrictOptions(oDist);
    }
  }, [province]);

  useEffect(() => {
    if (
      age ||
      gender ||
      keypop ||
      facility ||
      district ||
      province ||
      country
    ) {
      reloadData();
    }
  }, [UUID, age, gender, keypop, facility, district, province, country]);

  const reloadData = (p_clear) => {
    setLoading(true);
    let oCaseListRequest = { communityId: UUID, languageId: 1 },
      aFilters = [],
      oLocationFilter = {};
    if (!p_clear) {
      if (age) {
        aFilters.push({ options: [age.text], questionId: age.questionId });
      }
      if (gender) {
        aFilters.push({
          options: [gender.text],
          questionId: gender.questionId,
        });
      }
      if (keypop) {
        aFilters.push({
          options: [keypop.text],
          questionId: keypop.questionId,
        });
      }
      if (facility) {
        aFilters.push({
          options: [facility.text],
          questionId: facility.questionId,
        });
      }
      if (aFilters.length > 0) {
        oCaseListRequest.filterList = aFilters;
      }
      if (country) {
        oLocationFilter.country = [country.label];
      }
      if (province) {
        oLocationFilter.province = [province.label];
      }
      if (district) {
        oLocationFilter.district = [district.label];
      }
      if (province || district || country) {
        oCaseListRequest.locationWiseFilterList = oLocationFilter;
      }
    }
    API.post(URL.getServiceAnalysisByCommunityId, oCaseListRequest)
      .then(({ data }) => {
        let aCaselist = data.data ? data.data : [];
        aCaselist = aCaselist.filter(
          ({ caseStatus }) => caseStatus !== "Declined"
        );
        setCaseList(aCaselist);
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
        showAlert();
      });
  };

  const onClear = () => {
    setAge(null);
    setgender(null);
    setkeypop(null);
    setfacility(null);
    setcountry(null);
    setprovince(null);
    setdistrict(null);
    reloadData(true);
  };

  const loadQuestions = (p_id) => {
    setLoading(true);
    let oServiceChildRequest = {
      communityId: UUID,
      languageId: languageId,
      serviceId: p_id,
    };
    let oServiceChild = API.post(
      URL.getQuestionsByServiceId,
      oServiceChildRequest
    );
    Promise.all([oServiceChild])
      .then(([resservicechild]) => {
        let servicechildResponse = resservicechild.data.data,
          oTemp = questionBank;
        if (!oTemp) {
          oTemp = {};
        }
        oTemp[p_id] = servicechildResponse[0];
        console.log("oTemp", oTemp);
        setquestionBank(oTemp);
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        showAlert();
      });
  };

  const handleTabchange = (p_name, p_id) => {
    // setactiveTab(p_name);
    // if (questionBank && !questionBank[p_id]) {
    // loadQuestions(p_id);
    loadData(p_id, p_name);
    //}
  };

  const computeNavLinks = () => {
    return listOfServices.map(({ name, id }) => {
      return (
        <NavItem key={id}>
          <NavLink
            onClick={() => handleTabchange(name, id)}
            className={`${activeTab === name ? "active" : ""}`}
          >
            {t(name)}
          </NavLink>
        </NavItem>
      );
    });
  };

  const computeTabPane = () => {
    return listOfServices.map(({ name, id }) => {
      return (
        <TabPane tabId={name} key={`tabpane-${id}`}>
          <Row>
            <Col>
              {activeTab === name && questionBank && questionBank[id] ? (
                <ComputServiceTab
                  questionData={questionBank[id]}
                  caselist={caselist.filter(
                    ({ serviceId }) => id === serviceId
                  )}
                  tabname={name}
                />
              ) : null}
            </Col>
          </Row>
        </TabPane>
      );
    });
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Container className="mt-2">
        {UUID !== "f7200cdc978c93c69e6fcb0861bfab4c" && showFilters && (
          <Row className="my-3">
            {ageOptions.length > 0 && (
              <Col className="my-2">
                <Dropdown
                  isOpen={ageDD}
                  toggle={() => {
                    setageDD((prev) => !prev);
                  }}
                  name="age"
                >
                  <DropdownToggle caret outline color="light">
                    {age ? age.label : t("Select Age")}
                  </DropdownToggle>
                  <DropdownMenu>
                    {ageOptions.map((ele, ind) => (
                      <DropdownItem key={ind} onClick={(e) => setAge(ele)}>
                        {ele.label}
                      </DropdownItem>
                    ))}
                  </DropdownMenu>
                </Dropdown>
              </Col>
            )}
            {genderOptions.length > 0 && (
              <Col className="my-2">
                <Dropdown
                  isOpen={genderDD}
                  toggle={() => {
                    setgenderDD((prev) => !prev);
                  }}
                  name="gender"
                >
                  <DropdownToggle caret outline color="light">
                    {gender ? gender.label : t("Select Gender")}
                  </DropdownToggle>
                  <DropdownMenu>
                    {genderOptions.map((ele, ind) => (
                      <DropdownItem key={ind} onClick={(e) => setgender(ele)}>
                        {ele.label}
                      </DropdownItem>
                    ))}
                  </DropdownMenu>
                </Dropdown>
              </Col>
            )}
            {keypopOptions.length > 0 && (
              <Col className="my-2">
                <Dropdown
                  isOpen={keypopDD}
                  toggle={() => {
                    setkeypopDD((prev) => !prev);
                  }}
                  name="keypop"
                >
                  <DropdownToggle caret outline color="light">
                    {keypop ? keypop.label : t("Select Key Population")}
                  </DropdownToggle>
                  <DropdownMenu>
                    {keypopOptions.map((ele, ind) => (
                      <DropdownItem key={ind} onClick={(e) => setkeypop(ele)}>
                        {ele.label}
                      </DropdownItem>
                    ))}
                  </DropdownMenu>
                </Dropdown>
              </Col>
            )}
            {facilityOptions.length > 0 && (
              <Col className="my-2">
                <Dropdown
                  isOpen={facilityDD}
                  toggle={() => {
                    setfacilityDD((prev) => !prev);
                  }}
                  name="facility"
                >
                  <DropdownToggle caret outline color="light">
                    {facility ? facility.label : t("Select Facility")}
                  </DropdownToggle>
                  <DropdownMenu>
                    {facilityOptions.map((ele, ind) => (
                      <DropdownItem key={ind} onClick={(e) => setfacility(ele)}>
                        {ele.label}
                      </DropdownItem>
                    ))}
                  </DropdownMenu>
                </Dropdown>
              </Col>
            )}
            {locationLevelId === 2 && countryOptions.length > 0 && (
              <Col className="p-0 my-2">
                <FilterDropdown
                  name="Country"
                  text="Select Country"
                  options={countryOptions}
                  isOpen={countryDD}
                  value={country}
                  setValue={setcountry}
                  setopen={setcountryDD}
                />
              </Col>
            )}
            {provinceOptions.length > 0 && (
              <Col className="p-0 my-2">
                <FilterDropdown
                  name="Province"
                  text="Select Province"
                  options={provinceOptions}
                  isOpen={provinceDD}
                  value={province}
                  setValue={setprovince}
                  setopen={setprovinceDD}
                />
              </Col>
            )}
            {districtOptions.length > 0 && (
              <Col className="p-0 my-2">
                <FilterDropdown
                  name="district"
                  text="Select District"
                  options={districtOptions}
                  isOpen={districtDD}
                  disabled={!province}
                  value={district}
                  setValue={setdistrict}
                  setopen={setdistrictDD}
                />
              </Col>
            )}
            <Col className="text-right my-2">
              <Button color="danger" onClick={onClear}>
                {t("Clear")}
              </Button>
            </Col>
          </Row>
        )}
        {caselist.length > 0 ? (
          <>
            <Nav tabs fill className="mb-3">
              {computeNavLinks()}
            </Nav>
            <TabContent activeTab={activeTab}>{computeTabPane()}</TabContent>
          </>
        ) : (
          <Alert color="warning" className="text-center">
            {t("No cases raised!")}
          </Alert>
        )}
      </Container>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang ? selectedLang.languageId : 1,
  };
};

export default connect(mapStateToProps, null)(CLMIndicators);

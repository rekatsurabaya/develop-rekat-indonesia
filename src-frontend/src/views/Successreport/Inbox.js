import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import { ButtonGroup, Button } from "react-bootstrap";
import Select from "react-select";
import { Trans, useTranslation } from "react-i18next";
import { Row, Col } from "reactstrap";
import Loader from "../../components/loaders/loader";
import API from "../../services";
import * as URL from "../../services/urls";
import Inboxtab from "./Inboxtab";
import { reloadPage } from "../../actions";
import IMGURL from "../../assets/images/imgurl";
import FilterDropdown from "./FilterDropdown";
import Userchat from "./Userchat";
import { showAlert } from "../../components/core/errorhandling";
import { useLocation } from "react-router-dom";
import { final_config } from "../../services/firebase";

const Inbox = ({ UUID, reloadPage, appState, languageId, componentId }) => {
  const [t] = useTranslation();
  const location = useLocation();
  const [loading, setLoading] = useState(true);
  const [tabData, setTabdata] = useState(null);

  const [serviceTypes, setServiceTypes] = useState([]);
  const [selectedTypes, setSelectedTypes] = useState([]);
  const [currentCases, setCurrentCases] = useState(null);
  const [bShowServiceFilter, setbShowServiceFilter] = useState(false);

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

  const [facilityOptions, setfacilityOptions] = useState([]);
  const [facility, setfacility] = useState(null);
  const [facilityDD, setfacilityDD] = useState(false);

  const [tbNumberOptions, settbNumberOptions] = useState([]);
  const [tbNumber, settbNumber] = useState(null);
  const [tbNumberDD, settbNumberDD] = useState(false);
  const [chatModal, setchatModal] = useState(false);

  const [questionData, setquestionData] = useState([]);
  const [questionDropdwnOptions, setquestionDropdwnOptions] = useState([]);
  const [questionNumber, setquestionNumber] = useState([]);
  const [questionNumberDD, setquestionNumberDD] = useState(false);

  const [questionDropdwnValue, setquestionDropdwnValue] = useState([]);
  const [questionDropdwnNumber, setquestionDropdwnNumber] = useState(null);
  const [questionDropdwnNumberDD, setquestionDropdwnNumberDD] = useState(false);

  const [questionDataInfo, setquestionDataInfo] = useState([]);

  const [getdashboardCount, setgetdashboardCount] = useState([]);

  useEffect(() => {
    console.log(location.state);
  }, [location]);

  const computeOptions = (p_optionMap, p_id, p_name, p_questionName) => {
    let i,
      aTemp = [];
    for (i in p_optionMap) {
      let oTemp = { text: i, label: p_optionMap[i], questionId: p_id };
      if (p_name && p_questionName) {
        oTemp.name = p_name;
        oTemp.questionName = p_questionName;
      }
      aTemp.push(oTemp);
    }
    return aTemp;
  };

  useEffect(() => {
    let oConfigFilter = {
        communityId: UUID,
        componentId: componentId,
        languageId: languageId,
      },
      oServiceReq = {
        communityId: UUID,
        languageId: languageId,
      },
      oConfig = API.post(URL.getConfiguredPageDetails, oConfigFilter),
      oServiceByComId = API.post(URL.getServiceByCommunityId, oServiceReq),
      oDicussionCount = API.get(
        `${final_config.databaseURL}/${UUID}/discussionboard.json`,
        { isFirebase: true }
      );

    Promise.all([oConfig, oServiceByComId, oDicussionCount])
      .then(([config, list, countvalue]) => {
        let datacountvalue = countvalue.data ? countvalue.data : [];
        var obj = {};
        Object.keys(datacountvalue).map((i, v) => {
          obj[i] = {
            name: "",
            data: [],
          };
          Object.keys(datacountvalue[i]).map((j, v) => {
            obj[i].name = i;
            obj[i].data.push(parseInt(datacountvalue[i][j].adminunread));
          });
        });
        let arraytemp = [];
        Object.keys(obj).map((i, v) => {
          var a = obj[i].data;
          var sum = a.reduce(function (a, b) {
            return a + b;
          }, 0);
          return (obj[i].y = sum);
        });
        setgetdashboardCount(obj);

        let oRequest = {
            communityId: UUID,
            languageId: languageId,
            contentId: 73,
          },
          oLocationFilterReq = {
            communityId: UUID,
            levelId: 4,
          },
          oLocationFilterAns = {
            communityId: UUID,
            languageId: languageId,
            contentId: 0,
          };
        /*  */
        let { filterCriteria } = config.data.data ? config.data.data : {},
          { serviceIdList } = filterCriteria ? filterCriteria : {},
          { locationCriteria } = filterCriteria ? filterCriteria : {},
          { questionList } = filterCriteria ? filterCriteria : {},
          aServiceData = list.data.data ? list.data.data : [],
          aOptions = [],
          nLevelId =
            locationCriteria && locationCriteria[0]
              ? locationCriteria[0].levelId
              : 4;
        oLocationFilterReq.levelId = nLevelId;
        questionList = questionList ? questionList : [];
        setlocationLevelId(nLevelId);
        setshowFilters(!!config.data.data);
        aServiceData.forEach(({ name, id }) => {
          if (Array.isArray(serviceIdList) && serviceIdList.length > 0) {
            if (serviceIdList.indexOf(id) > -1) {
              aOptions.push({
                value: name,
                label: name,
              });
            }
          } else {
            aOptions.push({
              value: name,
              label: name,
            });
          }
        });
        setSelectedTypes(Array.isArray(aOptions) ? aOptions : []);
        setServiceTypes(aOptions);
        setbShowServiceFilter(
          Array.isArray(serviceIdList) && serviceIdList.length > 0
        );
        /*  */
        // let oStaticCont = API.post(URL.registrationQuestionFilterList,oRequest),
        let oStaticCont = API.post(
            URL.getRegistrationQuestionsForDashboard,
            oRequest
          ),
          oLocationFilter = API.post(
            URL.getFilerByLocationForCommunityId,
            oLocationFilterReq
          ),
          oTextAnswer = API.post(
            URL.registrationQuestionFilterList,
            oLocationFilterAns
          );
        Promise.all([oStaticCont, oLocationFilter, oTextAnswer])
          .then(([{ data }, locations, answ]) => {
            let oData = data.data ? data.data : {},
              { formQuestionForFilterList } = oData,
              aLocation = locations.data ? locations.data.data || [] : [],
              oProvince = {};
            let drpdwnarray = [];
            let drpdwnarraydata = [];
            let answerdata = answ.data
              ? answ.data.data.formQuestionForFilterList
              : [];
            console.log(answerdata);
            console.log("%c Location == ", "background:#f0f", questionList);
            oData.map((data, index) => {
              console.log(data);
              data.questionList.map((data1, index1) => {
                console.log(data1);
                questionList.map((i, v) => {
                  if (data1.questionId == i) {
                    console.log(data1);
                    drpdwnarray.push({
                      value: data1.questionId,
                      label: data1.question,
                    });
                    drpdwnarraydata.push(data1);
                  }
                });
              });
            });
            // console.log(drpdwnarraydata)
            answerdata.filter((i, v) => {
              drpdwnarraydata.map((a, b) => {
                // console.log(a)
                if (i.questionId == a.questionId && a.type == "text") {
                  // console.log(a.optionMap)
                  // console.log(i)
                  return (a.optionMap = Object.assign({}, i.response)); // {0:"a", 1:"b", 2:"c"}
                }
              });
              //console.log(i)
            });
            //console.log(drpdwnarraydata)
            setquestionDropdwnOptions(drpdwnarray);
            setquestionData(drpdwnarraydata);
            if (formQuestionForFilterList) {
              formQuestionForFilterList.questionList[0].forEach((e) => {
                console.log(e);
                let {
                  questionId,
                  optionMap,
                  name,
                  questionName,
                  questionType,
                  response,
                } = e;
                if (questionType === "text") {
                  optionMap = {};
                  response.forEach((e, i) => {
                    optionMap[i] = e;
                  });
                }
                let oMap = computeOptions(
                  optionMap,
                  questionId,
                  name,
                  questionName
                );
                if (oMap.length > 0 && questionList.indexOf(questionId) > -1) {
                  if (name === "facility") {
                    oMap.unshift({
                      text: null,
                      label: "All Facilities",
                      questionId: questionId,
                    });
                    setfacilityOptions(oMap);
                  }
                  if (name === "tbnumber") {
                    oMap.unshift({
                      text: null,
                      label: "Select TB Number",
                      questionId: questionId,
                    });
                    settbNumberOptions(oMap);
                  }
                }
              });
            }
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
            // loadInboxList();
          })
          .catch((e) => {
            console.log(e);
            setLoading(false);
          });
      })
      .catch((e) => {
        console.log(e);
        showAlert();
        setLoading(false);
      });
  }, [UUID]);

  useEffect(() => {
    if (appState) {
      loadInboxList();
    }
  }, [appState]);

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

  /* useEffect(() =>{
    setquestionDropdwnValue(null);
    console.log(questionNumber)
    let questionListArray = [];
    if(questionNumber){
      var questionList = questionData.filter((i,v) => {
        console.log(i)
        if(i.questionId == questionNumber.value){
         console.log(i.optionMap)
         for (var item in i.optionMap) {
         console.log(i.optionMap[item])
         questionListArray.push({
           value:i.optionMap[item],
           label:i.optionMap[item]
         })
      }
        
        }
      });
       console.log(questionListArray)
       setquestionDropdwnValue(questionListArray);
       setquestionDropdwnNumber(null);
      //setquestionDropdwnValue(oProvince);
    }
  },[questionNumber])*/

  useEffect(() => {
    loadInboxList();
  }, [facility, province, district, tbNumber, country, questionNumber]);

  const loadInboxList = () => {
    setLoading(true);
    let requestOptions = { communityId: UUID, selectedLanguage: languageId },
      oLocationFilter = {},
      aFilterTypes = [];
    console.log(questionNumber);
    if (questionNumber) {
      /*var questionList = questionData.filter((i,v) => {
            console.log(i)
            if(i.questionId == questionNumber.value){
              return i;
            }
          });
          console.log(questionList)
          if(questionList.length != 0){
            aFilterTypes.push({"responseOptions": [
              {}
            ],options:[questionDropdwnNumber.value],questionId:questionList[0].questionId,name:questionList[0].name,questionName:questionList[0].question});
          }
         */
      console.log(aFilterTypes);
      var filtered = questionNumber.filter(function (el) {
        return el != null;
      });
      aFilterTypes = filtered;
    }

    /* if(facility && facility.text){
      if(facility){
        aFilterTypes.push({options:[facility.text],questionId:facility.questionId,name:facility.name,questionName:facility.questionName});
      }
    }
    console.log(questionNumber)
    if(tbNumber && tbNumber.text){
      if(tbNumber){
        aFilterTypes.push({responseOptions:[tbNumber.label],questionId:tbNumber.questionId,name:tbNumber.name,questionName:tbNumber.questionName});
      }
    }
    if(aFilterTypes.length > 0){
      requestOptions.filterList = aFilterTypes;
    }*/
    if (aFilterTypes.length > 0) {
      requestOptions.filterList = aFilterTypes;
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
      requestOptions.locationWiseFilterList = oLocationFilter;
    }
    
    API.post(URL.getCaseListForInbox, requestOptions)
      .then(({ data }) => {
        let oServiceData = data.data.serviceCaseList;
        if (
          UUID === "04f3a1d75961dc94d6cf2a32744aacc9" &&
          oServiceData["Report an Issue"]
        ) {
          delete oServiceData["Report an Issue"];
        }
        setTabdata(oServiceData);
        setLoading(false);
        reloadPage(false);
      })
      .catch((error) => {
        setLoading(false);
        reloadPage(false);
      });
  };

  const handleSelectChange = (selectedOptions) => {
    setCurrentCases([]);
    setSelectedTypes(selectedOptions);
  };

  useEffect(() => {
    let oCurrent = {};
    if (tabData) {
      (selectedTypes || []).forEach(({ value }) => {
        let oCases = tabData[value],
          j;

        for (j in oCases) {
          if (!oCurrent[j]) {
            oCurrent[j] = [...oCases[j]];
          } else {
            oCurrent[j] = oCurrent[j].concat(oCases[j]);
          }
        }
      });

      for (var i in oCurrent) {
        Object.keys(getdashboardCount).map((j, k) => {
          oCurrent[i].forEach((a, b) => {
            if (a.caseId == j) {
              a.y = getdashboardCount[j].y;
            }
          });
        });
      }

      for (let k in oCurrent) {
        oCurrent[k] = oCurrent[k].sort((a, b) => b.caseId - a.caseId);
      }

      setCurrentCases(oCurrent);
    }
  }, [selectedTypes, tabData]);

  const onClear = () => {
    setcountry(null);
    setprovince(null);
    setdistrict(null);
    setfacility(null);
    settbNumber(null);
    setquestionNumber([]);
    //setquestionDropdwnNumber(null);
  };

  const handleResolutionProtocol = () => {
    setLoading(true);
    API.post(URL.downloadResolutionProtocolExcel, { communityId: UUID })
      .then(({ data }) => {
        console.log(data);
        let sPath = data.data.path,
          sFilename = sPath ? sPath.split("/resolutionprotocolexcel")[1] : "",
          sFinalUrl = "";
        if (sFilename) {
          sFinalUrl = `${URL.baseUrl}/resolutionprotocolexcel${sFilename}`;
          window.open(sFinalUrl);
        }
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
        console.log(e);
      });
  };

  const toggleChatModal = () => {
    setchatModal((prev) => !prev);
  };

  const handleDrpChange = (data, key) => {
    //console.log(data,key)
    let questionListArray = [];
    for (var item in data) {
      questionListArray.push({
        value: data[item],
        label: data[item],
      });
    }

    return questionListArray;
  };

  const questionDataInfofn = (e, p_key) => {
    questionDataInfo[p_key] = !questionDataInfo[p_key];
    //  console.log(e,p_key)
    setquestionDataInfo([...questionDataInfo]);
  };

  const questionInfofn = (e, p_key, data) => {
    let temparray = questionNumber.slice();
    // console.log(temparray)
    if (temparray[p_key] == null || temparray[p_key] == undefined) {
      temparray[p_key] = {};
    }
    //console.log(data)
    temparray[p_key].optionsshow = [e.value];
    if (data.type == "text") {
      temparray[p_key].responseOptions = [e.value];
    } else {
      Object.keys(data.optionMap).map((i, v) => {
        // console.log(i,data.optionMap[i])
        if (data.optionMap[i] == e.value) {
          temparray[p_key].options = [i];
        }
      });
    }

    temparray[p_key].questionId = data.questionId;
    temparray[p_key].name = data.name;
    temparray[p_key].questionName = data.question;

    // console.log(temparray)

    setquestionNumber(temparray);
  };

  // console.log(questionNumber)

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid mt-3 inbox">
        {serviceTypes.length > 0 || facility || tbNumber ? (
          <>
            {bShowServiceFilter && (
              <div className="row my-2">
                <div className="col-3 m-auto">
                  <div className="row">
                    <label className="text-white font-weight-bold">
                      <Trans>Filters : </Trans>
                    </label>
                  </div>
                </div>
                <div className="col-9 p-0">
                  <Select
                    classNamePrefix="inbox_service_dd"
                    isMulti={true}
                    placeholder={t("Please Select Service Type")}
                    value={selectedTypes}
                    onChange={handleSelectChange}
                    options={serviceTypes}
                  />
                </div>
              </div>
            )}
            {showFilters && (
              <Row className="my-2">
                {locationLevelId === 2 && countryOptions.length > 0 && (
                  <Col className="p-0">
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
                  <Col className="p-0">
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
                  <Col className="p-0">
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
                {facilityOptions.length > 0 && (
                  <Col className="p-0">
                    <FilterDropdown
                      name="facility"
                      text="Select Facility"
                      options={facilityOptions}
                      isOpen={facilityDD}
                      value={facility}
                      setValue={setfacility}
                      setopen={setfacilityDD}
                    />
                  </Col>
                )}
                {tbNumberOptions.length > 0 && (
                  <Col className="p-0">
                    <FilterDropdown
                      name="tbNumber"
                      text="Select TB Number"
                      options={tbNumberOptions}
                      isOpen={tbNumberDD}
                      value={tbNumber}
                      setValue={settbNumber}
                      setopen={settbNumberDD}
                    />
                  </Col>
                )}
                {questionData != undefined &&
                  questionData.map((data, key) => (
                    <Col className="p-0">
                      <FilterDropdown
                        name={"Questiondrp-" + key}
                        text={data.question}
                        options={handleDrpChange(data.optionMap, key)}
                        isOpen={
                          questionDataInfo[key] ? questionDataInfo[key] : false
                        }
                        value={
                          questionNumber[key]
                            ? {
                                label: questionNumber[key].optionsshow[0],
                                value: questionNumber[key].optionsshow[0],
                              }
                            : null
                        }
                        setValue={(e) => {
                          questionInfofn(e, key, data);
                        }}
                        setopen={(e) => {
                          questionDataInfofn(e, key);
                        }}
                      />
                    </Col>
                  ))}
                <Col className="text-right my-2">
                  <Button variant="danger" onClick={onClear}>
                    {t("Clear")}
                  </Button>
                </Col>
              </Row>
            )}
            <Row className="mb-2">
              {/* <a type="button" href={IMGURL.resolutionProtocol} target="_blank" className="btn btn-primary text-white font-weight-bold">
                <Trans>Resolution Protocol</Trans>
              </a> */}
              <Col sm="6">
                <Button variant="primary" onClick={handleResolutionProtocol}>
                  <Trans>Resolution Protocol</Trans>
                </Button>
              </Col>
              <Col sm="6" className="text-right">
                <Button variant="primary" onClick={toggleChatModal}>
                  {t("User Chat")}
                </Button>
              </Col>
            </Row>
            <div className="row">
              {selectedTypes.length > 0 ? (
                <div className="col-12">
                  {selectedTypes.length > 0 && currentCases && (
                    <Inboxtab
                      data={currentCases}
                      UUID={UUID}
                      notificationState={location.state}
                    />
                  )}
                </div>
              ) : (
                <div className="col-12">
                  <div className="alert alert-warning text-center" role="alert">
                    <Trans>No cases raised!</Trans>
                  </div>
                </div>
              )}
            </div>
          </>
        ) : (
          <div className="col-12">
            <div className="alert alert-warning text-center" role="alert">
              <Trans>No cases raised!</Trans>
            </div>
          </div>
        )}
      </div>
      {chatModal && (
        <Userchat isOpen={chatModal} toggleModal={toggleChatModal} />
      )}
    </>
  );
};
const mapStateToProps = ({ communityData, appState, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang ? selectedLang.languageId : 1,
    appState: appState,
  };
};

export default connect(mapStateToProps, { reloadPage })(Inbox);

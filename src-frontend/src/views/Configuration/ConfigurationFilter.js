import React, { useState, useEffect } from "react";
import { Row, Col, Form, Button } from "react-bootstrap";
import Select from "react-select";
import API from "../../services";
import * as URL from "../../services/urls";
import { useTranslation } from "react-i18next";
import { connect } from "react-redux";
import { reloadPage } from "../../actions";
import Card from "react-bootstrap/Card";
import { showAlert, successWarning } from "../../components/core/errorhandling";

const ConfigurationFilter = ({ UUID, communityData }) => {
  const [trendPeriod, setTrendPeriod] = useState([]);
  const [ServiceBased, setServiceBased] = useState([]);
  const [serviceValues, setserviceValues] = useState([]);
  const [regsiterValues, setregsiterValues] = useState([]);
  const [regsiterValues1, setregsiterValues1] = useState([]);
  const [servicebasedfiltercheckbox, setservicebasedfiltercheckbox] = useState(
    []
  );
  const [componentValue, setcomponentValue] = useState();
  const [locationcriteriavalue, setlocationCriteria] = useState();
  const [locationcriteriabasedvalue, setlocationcriteriabasedvalue] =
    useState();
  const [checkedvalueforradio, setcheckedvalueforradio] = useState();
  const [surveyCheck, setsurveyCheck] = useState(false);
  const [surveyCheckheder, setsurveyCheckheader] = useState(false);
  const [locationfilterprefilled, setlocationfilterprefilled] = useState(false);
  const [levelfilterprefilled, setlevelfilterprefilled] = useState([]);
  const [isOpened, setIsOpened] = useState(true);
  const [isOpenedrc, setisOpenedrc] = useState(true);
  const [isOpenedheadrcontent, setisOpenedheadrcontent] = useState(true);
  const [headrcontent, setheadrcontent] = useState([]);

  const [t] = useTranslation();
  let servicebadearray = [];

  const registrationbasedfilter = (e, userdetailobj) => {
    var tempservice = regsiterValues,
      checkboxcheccked = e.target.checked,
      oSurveyCheck = JSON.parse(JSON.stringify(surveyCheck)) || {};

    if (checkboxcheccked) {
      if (tempservice.indexOf(userdetailobj.questionId) === -1) {
        tempservice.push(userdetailobj.questionId);
      }
    } else {
      let nIndex = tempservice.indexOf(userdetailobj.questionId);
      tempservice.splice(nIndex, 1);
    }
    oSurveyCheck[userdetailobj.name] = checkboxcheccked;
    setsurveyCheck(oSurveyCheck);
    setregsiterValues(tempservice);
  };

  const headerbasedfilter = (e, userdetailobj) => {
    var tempservice = regsiterValues1,
      checkboxcheccked = e.target.checked,
      oHeader = headrcontent ? { ...headrcontent } : {};
    if (checkboxcheccked) {
      if (tempservice.indexOf(userdetailobj.name) === -1) {
        tempservice.push(userdetailobj.name);
      }
    } else {
      let nIndex = tempservice.indexOf(userdetailobj.name);
      tempservice.splice(nIndex, 1);
    }
    oHeader[userdetailobj.name] = checkboxcheccked;
    setheadrcontent(oHeader);
    setregsiterValues1(tempservice);
  };

  const servicebassedfilter = (e, userdetailobj) => {
    var tempservice = serviceValues;
    var checkboxcheccked = e.target.checked;
    if (checkboxcheccked) {
      tempservice.push(userdetailobj.id);
      var obj = {};
      ServiceBased.map((e) => {
        if (e.id != userdetailobj.id) {
          let prevstate = servicebasedfiltercheckbox;

          if (prevstate != undefined) {
            if (prevstate[e.name]) {
              obj[e.name] = true;
            }
          }
        } else {
          let prevstate = servicebasedfiltercheckbox;

          if (prevstate != undefined) {
            if (prevstate[e.name]) {
              obj[e.name] = true;
            }
          }
        }
      });

      setservicebasedfiltercheckbox(obj);
    } else {
      var index = tempservice.indexOf(userdetailobj.id);
      if (index !== -1) {
        tempservice.splice(index, 1);
      }

      var obj = {};
      ServiceBased.map((e) => {
        if (e.id != userdetailobj.id) {
          let prevstate = servicebasedfiltercheckbox;

          if (prevstate != undefined) {
            if (prevstate[e.name]) {
              obj[e.name] = true;
            }
          }
        } else {
          let prevstate = servicebasedfiltercheckbox;

          if (prevstate != undefined) {
            obj[e.name] = false;
          }
        }
      });

      setservicebasedfiltercheckbox(obj);
    }
    setserviceValues(tempservice);
  };

  const pagebaseddropdown = (e) => {
    if (e.label == "Inbox") {
      setIsOpened(true);
      setisOpenedheadrcontent(false);
      setisOpenedrc(true);
      setlocationfilterprefilled(false);
      setsurveyCheck(false);
      setservicebasedfiltercheckbox(false);
      setheadrcontent(false);
    } else if (e.label == "Reported Challenges") {
      setIsOpened(true);
      setisOpenedheadrcontent(false);
      setisOpenedrc(false);
      setlocationfilterprefilled(false);
      setsurveyCheck(false);
      setservicebasedfiltercheckbox(false);
      setheadrcontent(false);
    } else if (e.label == "Community Demographics") {
      setIsOpened(false);
      setisOpenedheadrcontent(true);
      setisOpenedrc(false);
      setlocationfilterprefilled(false);
      setsurveyCheck(false);
      setservicebasedfiltercheckbox(false);
      setheadrcontent(false);
    } else if (e.label == "Analytics") {
      setIsOpened(true);
      setisOpenedheadrcontent(false);
      setisOpenedrc(true);
      setlocationfilterprefilled(false);
      setsurveyCheck(false);
      setservicebasedfiltercheckbox(false);
      setheadrcontent(false);
    }

    setcomponentValue(e);
    configuredPageDetails(e);
  };

  const locationbaseddropdown = (e) => {
    setlocationCriteria(e);
  };

  const locationbasedradio = (e, data) => {
    var checkboxcheccked = e.target.checked;
    var obj = {};
    if (checkboxcheccked) {
      var prevstate = locationfilterprefilled;
      if (prevstate != data) {
        obj[data] = true;
      } else {
        obj[data] = false;
      }
    }
    setlocationfilterprefilled(obj);
    setcheckedvalueforradio(data);
    setlocationcriteriabasedvalue(data);
  };

  const submit = () => {
    var headerarray = [],
      aQuestions = (trendPeriod || []).map(({ questionList }) => {
        return questionList[0];
      }),
      oNames = {};
    aQuestions.forEach(({ name, questionId, sequenceId }) => {
      oNames[name] = { key: questionId, sequenceId };
    });

    regsiterValues1.map((e) => {
      var obj = {
        Label: e,
        key: oNames[e] ? oNames[e].key : null,
        sequenceId: oNames[e] ? oNames[e].sequenceId : null,
      };
      headerarray.push(obj);
    });

    let oRequest = {
      communityId: UUID,
      componentId: componentValue.value,
      componentName: componentValue.label,
      filterCriteria: {
        locationCriteria: [],
        questionList: regsiterValues,
        serviceIdList: serviceValues,
      },
      headerParameters: headerarray,
    };
    if (locationcriteriavalue) {
      oRequest.filterCriteria.locationCriteria = [
        {
          levelId: locationcriteriavalue.value,
          locationName: locationcriteriavalue.label,
          type: locationcriteriabasedvalue,
        },
      ];
    }
    const pageconfigure = API.post(URL.configurePage, oRequest);
    Promise.all([pageconfigure])
      .then(([data]) => {
        successWarning(t("Data updated"), "");
        // window.location.reload();
      })
      .catch((e) => {
        showAlert();
      });
  };

  const configuredPageDetails = (e) => {
    let questionListtemp = {};
    let questionarraylist = [];
    let headerarraylist = {};
    let headerarraylistdata = [];
    let servicearraylist = [];
    let servicearraylistdata = [];
    let typeoption = "";
    let requestconfiguredPageDetails = {
      communityId: UUID,
      componentId: e.value,
      languageId: 1,
    };
    const pageconfiguredPageDetails = API.post(
      URL.getConfiguredPageDetails,
      requestconfiguredPageDetails
    );
    Promise.all([pageconfiguredPageDetails])
      .then(([value]) => {
        if (value.data.data != null) {
          let { headerParameters } = value.data.data || [],
            { filterCriteria } = value.data.data || {},
            { questionList, serviceIdList } = filterCriteria;
          typeoption = value.data.data.filterCriteria.locationCriteria[0];
          trendPeriod.map((attachment, key) => {
            let oQuestion = attachment.questionList[0] || {};
            questionList.map((i, v) => {
              if (oQuestion.questionId == i) {
                questionListtemp[oQuestion.name] = true;
                questionarraylist.push(oQuestion.questionId);
              }
            });
          });

          ServiceBased.map((attachment, key) => {
            serviceIdList.map((i, v) => {
              if (attachment.id == i) {
                servicearraylist[attachment.name] = true;
                servicearraylistdata.push(i);
              }
            });
          });

          headerParameters.filter(x => x !== null).forEach(({ label }) => {
            headerarraylistdata.push(label);
            headerarraylist[label] = true;
          });

          questionList.filter(x => x !== null).forEach(({ label }) => {
            questionarraylist.push(label);
            questionListtemp[label] = true;
          });

          setserviceValues(servicearraylistdata);
          setservicebasedfiltercheckbox(servicearraylist);
          setregsiterValues(questionarraylist);
          setregsiterValues1(headerarraylistdata);
          setheadrcontent(headerarraylist);
          setsurveyCheck(questionListtemp);
          setlocationcriteriabasedvalue(typeoption.type);
          setlocationfilterprefilled({ [typeoption.type]: true });
          setlevelfilterprefilled({
            label: typeoption.locationName,
            value: typeoption.levelId,
          });
          setlocationCriteria({
            label: typeoption.locationName,
            value: typeoption.levelId,
          });
        } else {
          setsurveyCheck(false);
          setlocationfilterprefilled(false);
          setlevelfilterprefilled();
          setlocationCriteria();
        }
      })
      .catch((e) => {
        showAlert();
      });
  };

  var testArray = [
    {
      componentName: "Inbox",
    },
    {
      componentName: "Reported Challenges",
    },
    {
      componentName: "Community Demographics",
    },
    {
      componentName: "Analytics",
    },
  ];
  var componentdropdown = [];
  
  testArray = testArray.filter((f) => {
    communityData.componentList.dashboardSections.map((e) => {
      e.childs !== null ??
      e.childs.filter(x => x.visible === true).map((g) => {
        if (g.name == f.componentName) {
          componentdropdown.push({
            componentId: g.componentId,
            componentName: f.componentName,
          });
        }
      });
    });
  });

  var locationArray = [
    {
      levelId: 2,
      levelName: "Country",
    },
    {
      levelId: 4,
      levelName: "Province",
    },
  ];

  useEffect(() => {
    let oDashboardStatRequest = {
      communityId: UUID,
      languageId: 1,
      contentId: 73,
    },
      oTrendRequest = {
        communityId: UUID,
        languageId: 1,
      },
      // oMap = API.post(URL.registrationWise, oDashboardStatRequest),
      oMap = API.post(
        URL.getRegistrationQuestionsForDashboard,
        oDashboardStatRequest
      ),
      oTrend = API.post(URL.serviceList, oTrendRequest);
    Promise.all([oMap, oTrend])
      .then(([casestats, mapData]) => {
        /* let aData =
        casestats.data && casestats.data.data
          ? casestats.data.data.contentList[0].questionList || []
          : []; */
        let aData =
          casestats.data && casestats.data.data
            ? casestats.data.data || []
            : [];
        setTrendPeriod(aData);
        setServiceBased(mapData.data.data);
      })
      .catch((e) => {
        showAlert();
      });
  }, [UUID]);


  return (
    <div className="configfilter-page">
      <Row className="my-3">
        <Col xs={12}>
          <Card>
            <Card.Body className="p-0">
              <Col sm="12" className="mb-4">
                <Row className="pb-3 pt-3 border-bottom-blue">
                  <Col xs={2} className="d-flex align-items-center">
                    <h4 className="color-white">{t("Manage Page")}</h4>
                  </Col>
                  <Col xs={4}>
                    <Select
                      name="contentType"
                      classNamePrefix={"my-custom-react-select"}
                      isMulti={false}
                      placeholder={t("Please Select Page")}
                      onChange={(e) => pagebaseddropdown(e)}
                      options={componentdropdown.map((e) => {
                        return {
                          value: e.componentId,
                          label: e.componentName,
                        };
                      })}
                    />
                  </Col>
                </Row>
              </Col>
              <Col sm="12">
                <Card>
                  <Card.Header>{t("Location Based Filter")}</Card.Header>
                  <Card.Body>
                    <Card.Text>
                      <Form.Check
                        type="radio"
                        id={`radio`}
                        // label={radioOption}
                        checked={checkedvalueforradio === "CaseBasedLocations"}
                        custom
                      >
                        <Form.Check.Input
                          type="radio"
                          checked={
                            locationfilterprefilled["CaseBasedLocations"]
                          }
                          name="checkbased"
                          onChange={(e) =>
                            locationbasedradio(e, "CaseBasedLocations")
                          }
                        />
                        <Form.Check.Label>
                          {t("Case Based Locations")}
                        </Form.Check.Label>
                      </Form.Check>
                      <Form.Check
                        type="radio"
                        id={`radio~1`}
                        // label={radioOption}
                        checked={
                          checkedvalueforradio === "RegistrationBasedLocations"
                        }
                        custom
                      >
                        <Form.Check.Input
                          type="radio"
                          checked={
                            locationfilterprefilled[
                            "RegistrationBasedLocations"
                            ]
                          }
                          name="checkbased"
                          onChange={(e) =>
                            locationbasedradio(e, "RegistrationBasedLocations")
                          }
                        />
                        <Form.Check.Label>
                          {t("Registration Based Locations")}
                        </Form.Check.Label>
                      </Form.Check>
                    </Card.Text>
                    <Card.Text>
                      <div className="borderdiv">
                        <Select
                          name="contentType"
                          isMulti={false}
                          classNamePrefix={"my-custom-react-select"}
                          placeholder={t("Please select Page")}
                          onChange={(e) => locationbaseddropdown(e)}
                          options={locationArray.map((e) => {
                            return {
                              value: e.levelId,
                              label: e.levelName,
                            };
                          })}
                          value={levelfilterprefilled}
                        />
                      </div>
                    </Card.Text>
                  </Card.Body>
                </Card>
              </Col>
              {isOpened && (
                <Col sm="12">
                  <Card>
                    <Card.Header>{t("Registration Based Filter")}</Card.Header>
                    <Card.Body>
                      <Card.Text>
                        {trendPeriod.map(({ questionList }, index) => {
                          let oQuestion = questionList[0];
                          return (
                            <Form.Check
                              disabled
                              type="checkbox"
                              // label={checkboxOption}
                              // checked={checked}
                              id={`checkbox~${index}`}
                              custom
                            >
                              <Form.Check.Input
                                type="checkbox"
                                checked={surveyCheck[oQuestion.name]}
                                onChange={(e) =>
                                  registrationbasedfilter(e, oQuestion)
                                }
                              />
                              <Form.Check.Label>
                                {oQuestion.name}
                              </Form.Check.Label>
                            </Form.Check>
                          );
                        })}
                      </Card.Text>
                    </Card.Body>
                  </Card>
                </Col>
              )}
              {isOpenedrc && (
                <Col sm="12">
                  <Card>
                    <Card.Header>{t("Service Based Filter")}</Card.Header>
                    <Card.Body>
                      <Card.Text>
                        {ServiceBased.map((userdetailobj, index) => {
                          return (
                            <Form.Check
                              disabled
                              type="checkbox"
                              // label={checkboxOption}
                              // checked={checked}

                              id={`checkbox~${index}~1`}
                              custom
                            >
                              <Form.Check.Input
                                type="checkbox"
                                checked={
                                  servicebasedfiltercheckbox[userdetailobj.name]
                                }
                                onChange={(e) =>
                                  servicebassedfilter(e, userdetailobj)
                                }
                              />
                              <Form.Check.Label>
                                {userdetailobj.name}
                              </Form.Check.Label>
                            </Form.Check>
                          );
                        })}
                      </Card.Text>
                    </Card.Body>
                  </Card>
                </Col>
              )}
              {isOpenedheadrcontent && (
                <Col sm="12">
                  <Card>
                    <Card.Header>{t("Header Content")}</Card.Header>
                    <Card.Body>
                      <Card.Text>
                        {trendPeriod.map(({ questionList }, index) => {
                          let oQuestion = questionList[0];
                          return (
                            <Form.Check
                              disabled
                              type="checkbox"
                              // label={checkboxOption}
                              // checked={checked}

                              id={`checkbox~${index}~11`}
                              custom
                            >
                              <Form.Check.Input
                                type="checkbox"
                                checked={headrcontent[oQuestion.name]}
                                onChange={(e) =>
                                  headerbasedfilter(e, oQuestion)
                                }
                              />
                              <Form.Check.Label>
                                {oQuestion.name}
                              </Form.Check.Label>
                            </Form.Check>
                          );
                        })}
                      </Card.Text>
                    </Card.Body>
                  </Card>
                </Col>
              )}
            </Card.Body>
            <Card.Footer className="bg-transparent text-center border-top-blue">
              <Button variant="primary" onClick={(e) => submit()}>
                Submit
              </Button>
            </Card.Footer>
          </Card>
        </Col>
      </Row>
    </div>
  );
};

const mapStateToProps = ({ communityData, appState }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    communityData: communityData,
    appState: appState,
  };
};

export default connect(mapStateToProps, { reloadPage })(ConfigurationFilter);

import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import moment from "moment";
import { Card, Button, Row, Col, InputGroup, Form } from "react-bootstrap";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  TabContent,
  TabPane,
  Nav,
  NavItem,
  NavLink,
} from "reactstrap";
import InputComponent from "../../../../components/Custom/InputComponent";
import {
  successWarning,
  showAlert,
} from "../../../../components/core/errorhandling";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import { baseUrl } from "../../../../services/urls";
import swal from "sweetalert";
import { TimePicker } from "react-ios-time-picker";
import TimezonePicker from "react-timezone";
import TimezoneSelect from 'react-timezone-select'
import BootstrapSwitchButton from "bootstrap-switch-button-react";
import Select from "react-select";

const AddSectionModal = ({
  UUID,
  languageId,
  languageList,
  isOpen,
  toggleModal,
  addSection,
  currentSection,
  editSection,
  optionWeightageEnable,
  data,
}) => {
  const [t] = useTranslation();
  const [activeTab, setactiveTab] = useState(1);
  const [SectionData, setSectionData] = useState({});
  const [isWeightageEnabled, setisWeightageEnabled] = useState(false);
  const [appMessage, setappMessage] = useState("");
  const [schedularActive, setSchedularActive] = useState(false);
  const [loading, setLoading] = useState(true);
  const [fromDate, setFromDate] = useState("");
  const [toDate, setToDate] = useState("");
  const [selectedTimezone, setSelectedTimezone] = useState({})

  const [value, setValue] = useState("10:00");
  const [reminderType,setReminderType] = useState([])
  const [reminderUnit,setReminderUnit] = useState([])

  useEffect(() => {
      console.log("URL",URL)
  },[])

  useEffect(() => {
    if (currentSection) {
      let oSurvey = {};
      currentSection.forEach(
        ({ languageId, name, description, sectionScoreFlag }) => {
          oSurvey[languageId] = { name, description, sectionScoreFlag };
          setisWeightageEnabled(sectionScoreFlag);
        }
      );
      setSectionData(oSurvey);
    }
  }, [currentSection]);

  const handleTrue = (data) => {
    console.log(data);
    setSchedularActive(data);
  };

  const onChange = (timeValue) => {
    setValue(timeValue);
    console.log("timeValue", typeof timeValue, timeValue);
  };

  const onZoneChange = (timeValue) => {
    setSelectedTimezone(timeValue)
    console.log("onZoneChange", typeof timeValue, timeValue);
  };

  const setCall = () => {
    let oRequest = {
      communityId: UUID,
      fromDate: moment(fromDate).format(),
      isActive: schedularActive,
      languageId: languageId,
      remainderDescription:appMessage,
      remainderQuestionnaire: {
        remainderQuestionnaireType: "Survey",
        sectionId: data.id,
        //   serviceId: 0,
        surveyId: data.surveyId,
      },
      remainderType: reminderType.value,
      time:value,
      timezone: [`${selectedTimezone.value}_${selectedTimezone.label}`],
      toDate: moment(toDate).format(),
    };


    console.log("oRequestAdd", oRequest);
    API.post(URL.addAutomatedRemainderWithQuestionnaire, oRequest)
      .then((response) => {
        console.log("response", response);
        if (response.status == 200) {
          swal({
            title: response.data.message,
            icon: "success",
            button: "OK",
          });

          if(reminderType.value !== 'Every 15 days'){
          addRemindercall()
          }
        }
        // new array
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
      });
   
  };

  const addRemindercall = () => {

    let oReuestobj = [{
      communityId: UUID,
      startDate: moment(fromDate).format('DD/MM/YYYY'),
      isActive: schedularActive,
      languageId: languageId,
      description:appMessage,
      title:appMessage,
      isCommunity:true,
      unit:reminderUnit.value,
      timeDuration:[`${value}`],
      // timezone: [`${selectedTimezone.value}_${selectedTimezone.label}`],
      endDate: moment(toDate).format('DD/MM/YYYY')
    }]


    
        console.log("oRequestAddTwo", oReuestobj,baseUrl+URL.addReminder);
        API.post(baseUrl+URL.addReminder, oReuestobj)
        
        .then((response) => {
          console.log("responseTwo", response.data);
          if (response.status == 200) {
            swal({
              title: response.data.message,
              icon: "success",
              button: "OK",
            });
          }
          // new array
          setLoading(false);
        })
        .catch((e) => {
          showAlert();
        });
      
  }

  const handleInputChange = (p_val, p_name, p_id) => {
    let oData = { ...SectionData };
    if (!oData[p_id]) {
      oData[p_id] = {};
    }
    oData[p_id][p_name] = p_val;
    setSectionData(oData);
  };
  const computeNavLinks = () => {
    return languageList.map(({ languageName, languageId }) => {
      return (
        <NavItem key={languageId}>
          <NavLink
            onClick={() => setactiveTab(languageId)}
            className={`${activeTab === languageId ? "active" : ""}`}
          >
            {t(languageName)}
          </NavLink>
        </NavItem>
      );
    });
  };
  const computeTabPane = () => {
    return languageList.map(({ languageName, languageId }) => {
      return (
        <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
          <Form.Group className="hideLable">
            <Form.Label>{t("Section ID")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "name", languageId)
              }
              // value={SectionData[languageId] ? SectionData[languageId].name : ''}
              value={data.id}
            />
          </Form.Group>
          <Form.Group className="hideLable">
            <Form.Label>{t("Survey Id")}</Form.Label>
            <InputComponent
              onChange={({ target }) =>
                handleInputChange(target.value, "description", languageId)
              }
              // value={SectionData[languageId] ? SectionData[languageId].description : ''}
              value={data.surveyId}
            />
          </Form.Group>
          <Form.Group>
            <Form.Label>
              {t("Would you like to inform this update to your users?")}
            </Form.Label>
            <InputComponent
              className="form-control"
              onChange={({ target }) => setappMessage(target.value)}
              value={appMessage}
              placeholder={t(
                'Enter your message that you would like to broadcast for example e.g, "Check out our new information available!"'
              )}
            />
          </Form.Group>

          <Row className="col-12">
            <Row className="col-12 fromDateSection">
              <Form.Group>
                <Form.Label>{t("From:")}&nbsp;</Form.Label>
                <Form.Control
                  type="date"
                  name="fromdate"
                  value={fromDate}
                  onChange={({ target }) => {
                    console.log(
                      "date",
                      target.value,
                      moment(target.value).format()
                    );
                    setFromDate(target.value);
                  }}
                />
              </Form.Group>
              <Form.Group>
                <Form.Label>{t("To:")}&nbsp;</Form.Label>
                <Form.Control
                  type="date"
                  name="todate"
                  value={toDate}
                  onChange={({ target }) => {
                    setToDate(target.value);
                  }}
                />
              </Form.Group>
            </Row>
          </Row>

          <Row className="col-12">
          <Row className="col-12 timeZoneContainer">
            <Form.Group className="timeContainer">
              <Form.Label>{t("Time:")}</Form.Label>&nbsp;
              <div className="timePicker">
                <TimePicker onChange={onChange} value={value} />
              </div>
            </Form.Group>

            <Form.Group className="timeZoneContainer">
              <Form.Label>{t("Time-Zone:")}</Form.Label>&nbsp;
              <div className="timeZonePicker">
                {/* <TimezonePicker
                  value="Asia/Yerevan"
                  onChange={(timezone) =>
                    console.log("New Timezone Selected:", timezone)
                  }
                  inputProps={{
                    placeholder: "Select Timezone...",
                    name: "timezone",
                  }}
                /> */}
                <TimezoneSelect
                    value={selectedTimezone}
                    onChange={onZoneChange}
                />
              </div>
            </Form.Group>
            </Row>
          </Row>

          <Row className="col-12 typeSelector">
                <Col sm="7">
                  <div className="form-group ">
                    <label className="control-label">{t('Reminder Type:')}</label>
                        <Select
                          name="forumusers"
                          value={reminderType}
                          onChange={e => setReminderType(e)}
                          options={[
                            {value: "Daily", label: "Daily"},
                            {value: "Weekly", label: "Weekly"},
                            {value: "Every 15 days", label: "Every 15 days"},
                          ]}
                      />
                  </div>
                </Col>
                <Col sm="5">
                  <div className="form-group ">
                    <label className="control-label">{t('Unit:')}</label>
                        <Select
                          name="forumusers"
                          value={reminderUnit}
                          onChange={e => setReminderUnit(e)}
                          options={[
                            {value: "AM", label: "AM"},
                            {value: "PM", label: "PM"} 
                          ]}
                      />
                  </div>
                </Col>
          </Row>

          

          <Form.Group>
            <BootstrapSwitchButton
              onChange={(e) => handleTrue(e, "schedulerFlag")}
              //checked={confId != undefined ? confId.schedulerFlag : true}
              size="xs"
            />
          </Form.Group>
        </TabPane>
      );
    });
  };

  return (
    <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
      <ModalHeader toggle={toggleModal}>
        {t("Add Schedular")}

        <Button variant="primary" onClick={toggleModal}>
          <i className=" fa fa-window-close "></i>
        </Button>
      </ModalHeader>
      <ModalBody>
        <Card className="border-0 text-black">
          <Card.Body>
            {/* {!optionWeightageEnable &&
                            <>
                                <div className="my-2">
                                    <Form.Check
                                        disabled
                                        type="checkbox"
                                        id='is_weightage_checkbox'
                                    >
                                        <Form.Check.Input type="checkbox" checked={isWeightageEnabled} onChange={({ target }) => setisWeightageEnabled(target.checked)} />
                                        <Form.Check.Label>{t('Enable Weightage for Section')}</Form.Check.Label>
                                    </Form.Check>
                                </div>
                            </>
                        } */}
            {/* <Nav tabs>
                            {computeNavLinks()}
                        </Nav> */}
            <TabContent activeTab={activeTab}>{computeTabPane()}</TabContent>
          </Card.Body>
        </Card>
      </ModalBody>
      <ModalFooter>
        {currentSection ? (
          <Button variant="primary" onClick={(e) => editSection(SectionData)}>
            {t("Save")}
          </Button>
        ) : (
          <Button variant="primary" onClick={setCall}>
            {t("Add")}
          </Button>
        )}
      </ModalFooter>
    </Modal>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
  };
};
export default connect(mapStateToProps, null)(AddSectionModal);

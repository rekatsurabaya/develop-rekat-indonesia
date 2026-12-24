import React, { useEffect, useState } from "react";
import { Col, Row, Form, Button } from "react-bootstrap";
import { useSelector } from "react-redux";
import {
  Card,
  CardBody,
  CardHeader,
  FormGroup,
  Label,
  Input,
} from "reactstrap";
import imgurl from "../../assets/images/imgurl";
import Select from "react-select";
import TextareaAutosize from "react-textarea-autosize";

import { MeReportUtil } from "../MEReports/MeReportUtils";
import { MeInputFields } from "../MEReports/MeInputFields";
import {
  profileFields,
  inputSectionFields,
  processSectionFields,
  resultSectionFields,
  outcomeSectionFields,
  storiesSectionFields,
  challengesSectionFields,
  commentsSectionFields,
  options,
  headerFields,
  keyAchievement,
} from "../MEReports/MeReportsConstants";
import Loader from "../../components/loaders/loader";
import PdfLoader from "../../components/loaders/PdfLoader";
import { useTranslation } from "react-i18next";

function MEReport() {
  const [t] = useTranslation();
  const [brandingDetails, setBrandingDetails] = useState(null);
  const [qauterlyData, setQuaterlyData] = useState({
    baselinereport: {},
    // quater2: {},
    quater3: {},
    quater4: {},
  });
  const [formValue, setFormValue] = useState({});
  const [selectedQuater, setSelectedQuater] = useState({
    value: "baselinereport",
    label: t("Baseline Report"),
  });
  const [currentDataId, setCurrentDataId] = useState(0);
  const [loading, setLoading] = useState(false);

  const UUID = useSelector((state) =>
    state.communityData.communityId ? state.communityData.communityId : null
  );
  // const languageId = useSelector(state => state.selectedLang.languageId ? state.selectedLang.languageId : null)
  // const roleId = useSelector((state) =>
  //   state.communityData.roleId ? state.communityData.roleId : ""
  // );

  const tprofileFields = profileFields.map((profileField) => {
    return { ...profileField, label: `${t(profileField.label)}:` };
  });

  const theaderFields = headerFields.map((headerField) => {
    return { ...headerField, placeholder: `${t(headerField.placeholder)}*` };
  });

  const toptions = options.map((option) => {
    return { ...option, label: `${t(option.label)}` };
  });

  const tkeyAchievement = keyAchievement.map((keyAchievement) => {
    return {
      ...keyAchievement,
      placeholder: `${t(keyAchievement.placeholder)}`,
    };
  });

  const tinputSectionFields = inputSectionFields.map((option) => {
    return { ...option, label: `${t(option.label)}` };
  });

  const tstoriesSectionFields = storiesSectionFields.map((profileField) => {
    return { ...profileField, label: `${t(profileField.label)}` };
  });

  const tprocessSectionFields = processSectionFields.map((profileField) => {
    return { ...profileField, label: `${t(profileField.label)}` };
  });

  const tresultSectionFields = resultSectionFields.map((resultSectionField) => {
    return { ...resultSectionField, label: `${t(resultSectionField.label)}` };
  });

  const toutcomeSectionFields = outcomeSectionFields.map(
    (outcomeSectionField) => {
      return {
        ...outcomeSectionField,
        label: `${t(outcomeSectionField.label)}`,
      };
    }
  );

  useEffect(() => {
    MeReportUtil.retieveFormData(UUID, setQuaterlyData, setCurrentDataId);
  }, []);

  useEffect(() => {
    setFormValue(
      qauterlyData[selectedQuater.value] != undefined
        ? Object.keys(qauterlyData[selectedQuater.value]).length > 0
          ? qauterlyData[selectedQuater.value]
          : { quater: selectedQuater }
        : formValue
    );

    // if(!qauterlyData.hasOwnProperty("resultSection1")) {
    //   MeReportUtil.getResultSectionDefaultValue(formValue,setFormValue, UUID, languageId, roleId)
    // } else {
    // }
  }, [selectedQuater, qauterlyData]);

  useEffect(() => {
    MeReportUtil.getBrandingDetails(UUID, setBrandingDetails);

    let formDataObjectClone = formValue;
    formDataObjectClone["quater"] = {
      value: "baselinereport",
      label: t("Baseline Report"),
    };
    let formValues = { ...formValue, ...formDataObjectClone };
    setSelectedQuater({
      value: "baselinereport",
      label: t("Baseline Report"),
    });
    setFormValue(formValues);
  }, []);

  const stopDownloadPdf = (loadingFlag) => {
    setLoading(loadingFlag);
  };

  return (
    <>
      <PdfLoader isLoading={loading} />
      <div className="mapdivholder">
        <div className="row cltableholdermain">
          <div
            id="mereport"
            className="col-12 linelisttabsmainholder mt-5 mereport"
          >
            {/* Main Section */}
            <Card className="border-0">
              <CardHeader>
                <div className="first-section">
                  {/* <img
                    className="navbar-brand-full stoptblogo"
                    src={imgurl.stoptblogouser}
                    alt="StopTB Logo"
                  /> */}
                  <span className="main-logos">
                    {/* <img
                      className="navbar-brand-full"
                      src={imgurl.impactlogo}
                      height="52"
                      alt="OneImpact Logo"
                    /> */}
                    <h4 className="text-white mt-2">
                      {t("Monitoring and Evaluation Report")}
                    </h4>
                  </span>
                  {/* <img
                    className="navbar-brand-full"
                    src={
                      brandingDetails?.communityBranding?.brandingDetails[3]
                        ?.icon
                    }
                    height="52"
                    alt="Org Logo"
                  /> */}
                </div>
                <Row className="mt-3 country-inputs">
                  <MeInputFields
                    fieldDetails={theaderFields}
                    setFormValue={setFormValue}
                    formValue={formValue}
                    qauterlyData={qauterlyData}
                    labelGrid={12}
                    fieldGrid={12}
                    showRowElement={false}
                  />
                  <Col lg={4} className="mt-10px">
                    <Select
                      options={toptions}
                      value={selectedQuater}
                      getOptionLabel={(options) => options.label}
                      getOptionValue={(options) => options.value}
                      openMenuOnFocus={true}
                      onChange={(e) =>
                        MeReportUtil.dropDownChange(
                          setFormValue,
                          formValue,
                          "quater",
                          e,
                          setSelectedQuater,
                          qauterlyData
                        )
                      }
                    />
                  </Col>
                </Row>
              </CardHeader>
              <CardBody className="">
                <div className="main-subsection">
                  {/* First Section */}
                  <Row>
                    <Col lg={12}>
                      <Row>
                        <Col lg={6}>
                          <h5 className="mb-4">{t("ORGANIZATION PROFILE")}</h5>
                          <MeInputFields
                            fieldDetails={tprofileFields}
                            setFormValue={setFormValue}
                            formValue={formValue}
                            qauterlyData={qauterlyData}
                            labelGrid={5}
                            fieldGrid={7}
                          />
                        </Col>
                        <Col lg={6}>
                          <h5>{t("Key Achievements")}</h5>
                          <Card className="card text-center border-0 rounded-0 shadow mt-4 bg-greyish">
                            {/* <div class="card-icon position-absolute last-100 translate-middle text-light rounded-circle p-3">
                              <img src={imgurl.usericon}></img>
                            </div> */}

                            <CardBody className="profile-card mb-1 mt-lg-n1">
                              <MeInputFields
                                fieldDetails={tkeyAchievement}
                                setFormValue={setFormValue}
                                formValue={formValue}
                                qauterlyData={qauterlyData}
                                labelGrid={12}
                                fieldGrid={12}
                              />
                            </CardBody>
                          </Card>
                        </Col>
                      </Row>
                    </Col>
                  </Row>

                  {/* Second Section */}
                  <div>
                    <div className="mt-4 second-section">
                      <div className="d-flex justify-content-start align-items-center mb-2 second-subtitle">
                        <img src={imgurl.inputlogo}></img>
                        <h5 className="mx-3 mb-0">1. {t("INPUT")}</h5>
                      </div>

                      <h6>
                        {t(
                          "To meet your scale up and institutionalization targets"
                        )}
                      </h6>
                    </div>
                    <div>
                      <MeInputFields
                        fieldDetails={tinputSectionFields}
                        setFormValue={setFormValue}
                        formValue={formValue}
                        qauterlyData={qauterlyData}
                        labelGrid={6}
                        fieldGrid={6}
                      />
                    </div>
                  </div>
                  <div>
                    <div className="mt-5">
                      <div className="d-flex justify-content-start align-items-center mb-2 second-subtitle">
                        <img src={imgurl.processlogo}></img>
                        <h5 className="mx-3 mb-0">2. {t("PR0CESS")}</h5>
                      </div>
                    </div>
                    <div>
                      <MeInputFields
                        fieldDetails={tprocessSectionFields}
                        setFormValue={setFormValue}
                        formValue={formValue}
                        qauterlyData={qauterlyData}
                        labelGrid={6}
                        fieldGrid={6}
                      />
                    </div>
                  </div>
                  <div>
                    <div className="mt-5">
                      <div className="d-flex justify-content-start align-items-center mb-2 second-subtitle">
                        <img src={imgurl.resultlogo}></img>
                        <h5 className="mx-3 mb-0">3. {t("OUTPUT")}</h5>
                      </div>
                    </div>
                    <div>
                      <MeInputFields
                        fieldDetails={tresultSectionFields}
                        setFormValue={setFormValue}
                        formValue={formValue}
                        qauterlyData={qauterlyData}
                        labelGrid={6}
                        fieldGrid={6}
                      />
                    </div>
                  </div>

                  {/* outcomeSection */}
                  <div>
                    <div className="mt-5">
                      <div className="d-flex justify-content-start align-items-center mb-2 second-subtitle">
                        <img src={imgurl.outcomelogo}></img>
                        <h5 className="mx-3 mb-0">4. {t("OUTCOME")}</h5>
                      </div>
                    </div>
                    <div>
                      <MeInputFields
                        fieldDetails={toutcomeSectionFields}
                        setFormValue={setFormValue}
                        formValue={formValue}
                        qauterlyData={qauterlyData}
                        labelGrid={6}
                        fieldGrid={6}
                      />
                    </div>
                  </div>

                  {/* Third Section */}
                  <div className="mt-5">
                    <div className="d-flex justify-content-start align-items-center mb-2 second-subtitle">
                      <img src={imgurl.storieslogo}></img>
                      <h5 className="mx-3 mb-0">{t("ONEIMPACT STORIES")}​</h5>
                    </div>

                    <div className="stories-section">
                      <MeInputFields
                        fieldDetails={tstoriesSectionFields}
                        setFormValue={setFormValue}
                        formValue={formValue}
                        qauterlyData={qauterlyData}
                        labelGrid={6}
                        fieldGrid={6}
                      />
                    </div>
                  </div>

                  {/* Fourth section */}
                  <Row className="fourth-section">
                    <Col lg={6} className="last-section">
                      <div className="mt-4">
                        <h5 className="">
                          {t(
                            "Please describe any of your challenges implementing CLM"
                          )}
                        </h5>
                        <MeInputFields
                          fieldDetails={challengesSectionFields}
                          setFormValue={setFormValue}
                          formValue={formValue}
                          qauterlyData={qauterlyData}
                          labelGrid={12}
                          fieldGrid={12}
                        />
                      </div>
                    </Col>
                    <Col lg={6}>
                      <div className="mt-4">
                        <h5>{t("ADDITIONAL COMMENTS")}</h5>
                        <MeInputFields
                          fieldDetails={commentsSectionFields}
                          setFormValue={setFormValue}
                          formValue={formValue}
                          qauterlyData={qauterlyData}
                          labelGrid={12}
                          fieldGrid={12}
                          className="m-2"
                        />
                      </div>
                    </Col>
                  </Row>
                </div>
              </CardBody>
            </Card>
            <div className="d-flex justify-content-end align-items-center mt-4 mx-5">
              <Button
                variant="primary"
                className="text-white btn-save mx-4"
                onClick={() => {
                  setLoading(true);
                  MeReportUtil.exportPDF(
                    qauterlyData,
                    formValue,
                    selectedQuater,
                    stopDownloadPdf
                  );
                }}
              >
                Download Report
              </Button>
            </div>
          </div>
        </div>
        <div className="save-div">
          {" "}
          <Button
            variant="primary"
            className="text-white btn-save btn-report"
            onClick={() =>
              MeReportUtil.saveFormData(
                formValue,
                qauterlyData,
                UUID,
                selectedQuater,
                currentDataId,
                qauterlyData
              )
            }
          >
            <i class="fa fa-save" aria-hidden="true"></i>
            Save
          </Button>
        </div>
      </div>
    </>
  );
}

export default MEReport;

import React, { useState, useEffect } from "react";
import * as URL from "../../../services/urls";
import API from "../../../services";
import { connect } from "react-redux";
import { Row, Col, Form, Button } from "react-bootstrap";
import Select from "react-select";
/* import {
    Dropdown,
    DropdownToggle,
    DropdownMenu,
    DropdownItem,
} from "reactstrap"; */
import { useTranslation } from "react-i18next";
import Loader from "../../../components/loaders/loader";
import {
  showAlert,
  successWarning,
} from "../../../components/core/errorhandling";
import Container from "reactstrap/lib/Container";

const CloneCommunity = ({ UUID, languageId, goToNext, nextTab }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [selectedCommunity, setSelectedCommunity] = useState(null);
  const [communityList, setcommunityList] = useState([]);
  const [contentData, setcontentData] = useState(null);

  const [avataarCheck, setavataarCheck] = useState(false);
  const [forumCheck, setforumCheck] = useState(false);
  const [nearmeCheck, setnearmeCheck] = useState(false);
  const [contentmngCheck, setcontentmngCheck] = useState(false);
  const [contentType, setcontentType] = useState([]);
  const [servicesCheck, setservicesCheck] = useState(false);
  const [serviceList, setserviceList] = useState([]);
  const [surveyCheck, setsurveyCheck] = useState(false);
  const [surveyList, setsurveyList] = useState([]);
  useEffect(() => {
    let oRequest = {
      communityId: UUID,
      isActive: true,
    };
    API.post(URL.communityListForCloning, oRequest)
      .then(({ data }) => {
        setcommunityList(data.data ? data.data : []);
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        showAlert();
        setLoading(false);
      });
  }, [UUID]);

  useEffect(() => {
    if (selectedCommunity) {
      resetClonePage();
      setLoading(true);
      let oRequest = {
        communityId: selectedCommunity.value,
        languageId: languageId,
      };
      API.post(URL.CloningDataListByCommunityId, oRequest)
        .then(({ data }) => {
          if (data.data) {
            setcontentData(data.data);
            setClonePage(data.data);
          } else {
            successWarning(t("Data not available"), "");
          }
          setLoading(false);
        })
        .catch((e) => {
          showAlert();
          setLoading(false);
        });
    }
  }, [selectedCommunity, languageId]);

  const setClonePage = (p_data) => {
    setavataarCheck(true);
    setforumCheck(true);
    setnearmeCheck(true);
    setcontentmngCheck(true);
    /*  */
    let aContentData = p_data.contentTypeList
      ? p_data.contentTypeList.map((e) => {
        return {
          value: e,
          label: e,
        };
      })
      : [];
    setcontentType(aContentData);
    /*  */
    setservicesCheck(true);
    /*  */
    let aServices = p_data
      ? p_data.serviceList.map(({ serviceId, serviceName }) => {
        return {
          value: serviceId,
          label: serviceName,
        };
      })
      : [];
    setserviceList(aServices);
    /*  */
    setsurveyCheck(true);
    /*  */
    let aSurveyList = p_data
      ? p_data.surveyList.map(({ surveyId, surveyName }) => {
        return {
          value: surveyId,
          label: surveyName,
        };
      })
      : [];
    setsurveyList(aSurveyList);
    /*  */
  };

  const resetClonePage = () => {
    setcontentData(null);
    setavataarCheck(false);
    setforumCheck(false);
    setnearmeCheck(false);
    setcontentmngCheck(false);
    setcontentType([]);
    setservicesCheck(false);
    setserviceList([]);
    setsurveyCheck(false);
    setsurveyList([]);
  };

  const cloneCommunity = () => {
    successWarning(
      t("Clone"),
      t(
        "If you have previously cloned/created this community, then all the previous data will be lost."
      ),
      (willDelete) => {
        if (willDelete) {
          setLoading(true);
          let oRequest = {
            avtaar: avataarCheck,
            communityId: selectedCommunity.value,
            contentMgmt: contentmngCheck,
            contentTypeList: contentType.map((e) => e.value),
            defaultLanguageId: languageId,
            forumGroup: forumCheck,
            nearme: nearmeCheck,
            serviceIdList: serviceList.map((e) => e.value),
            services: servicesCheck,
            survey: surveyCheck,
            surveyIdList: surveyList.map((e) => e.value),
            targetCommunityId: UUID,
            targetLanguageId: languageId,
          };
          if (
            !(
              avataarCheck ||
              contentmngCheck ||
              forumCheck ||
              nearmeCheck ||
              servicesCheck ||
              surveyCheck
            )
          ) {
            successWarning(t("Please check options to clone"), "");
          } else {
            API.post(URL.cloneCommunityData, oRequest)
              .then(({ data }) => {
                setLoading(false);
                // goToNext(nextTab)
                successWarning(
                  t("Clone"),
                  t("Community Data Cloned Successfully!"),
                  (willDelete) => {
                    if (willDelete) {
                      window.open(
                        `${URL.baseUrl}/product/nextgenapp?comunityId=${UUID}`
                      );
                    }
                    goToNext(nextTab);
                  },
                  [t("Continue"), t("Visit App URL")]
                );
              })
              .catch((e) => {
                console.log(e);
                showAlert();
                setLoading(false);
              });
          }
        }
      }
    );
  };

  const skipCommunity = () => {
    goToNext(nextTab);
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Container className="mx-0 text-white">
        <Row className="my-3">
          <Col md="8">
            <Select
              name="Communityclone"
              styles={{
                menu: (provided) => ({ ...provided, zIndex: 9999 }),
              }}
              placeholder={t("Select Community to Clone")}
              value={selectedCommunity}
              onChange={(e) => setSelectedCommunity(e)}
              options={communityList.map(({ communityId, communityName }) => {
                return {
                  value: communityId,
                  label: communityName,
                };
              })}
            />
          </Col>
        </Row>
        <Row>
          <Col>
            <h5 className="text-white">{t("Check option below to clone")}</h5>
          </Col>
        </Row>
        <Row className="my-3">
          <Col sm="12" className="my-2">
            <Form.Check
              type="checkbox"
              id={`checkbox~contentmanagement`}
              custom
            >
              <Form.Check.Input
                type="checkbox"
                checked={contentmngCheck}
                onChange={(e) => {
                  setcontentType([]);
                  setcontentmngCheck((prev) => !prev);
                }}
              />
              <Form.Check.Label>{t("Content Management")}</Form.Check.Label>
            </Form.Check>
          </Col>
          <Col sm="6">
            <Select
              name="contentType"
              isMulti={true}
              isDisabled={!contentmngCheck}
              styles={{
                menu: (provided) => ({ ...provided, zIndex: 9999 }),
              }}
              placeholder={t("Please select content type")}
              value={contentType}
              onChange={(e) => setcontentType(e)}
              options={
                contentData
                  ? contentData.contentTypeList.map((e) => {
                    return {
                      value: e,
                      label: e,
                    };
                  })
                  : []
              }
            />
          </Col>
        </Row>
        <Row className="my-3">
          <Col sm="12" className="my-2">
            <Form.Check type="checkbox" id={`checkbox~servicelist`} custom>
              <Form.Check.Input
                type="checkbox"
                checked={servicesCheck}
                onChange={(e) => {
                  setserviceList([]);
                  setservicesCheck((prev) => !prev);
                }}
              />
              <Form.Check.Label>{t("Services")}</Form.Check.Label>
            </Form.Check>
          </Col>
          <Col sm="6">
            <Select
              name="serviceType"
              isMulti={true}
              isDisabled={!servicesCheck}
              styles={{
                menu: (provided) => ({ ...provided, zIndex: 9999 }),
              }}
              placeholder={t("Please select services")}
              value={serviceList}
              onChange={(e) => setserviceList(e)}
              options={
                contentData
                  ? contentData.serviceList.map(
                    ({ serviceId, serviceName }) => {
                      return {
                        value: serviceId,
                        label: serviceName,
                      };
                    }
                  )
                  : []
              }
            />
          </Col>
        </Row>
        <Row className="my-3">
          <Col sm="12" className="my-2">
            <Form.Check type="checkbox" id={`checkbox~surveylist`} custom>
              <Form.Check.Input
                type="checkbox"
                checked={surveyCheck}
                onChange={(e) => {
                  setsurveyList([]);
                  setsurveyCheck((prev) => !prev);
                }}
              />
              <Form.Check.Label>{t("Surveys")}</Form.Check.Label>
            </Form.Check>
          </Col>
          <Col sm="6">
            <Select
              name="surveyType"
              isMulti={true}
              isDisabled={!surveyCheck}
              styles={{
                menu: (provided) => ({ ...provided, zIndex: 9999 }),
              }}
              placeholder={t("Please select surveys")}
              value={surveyList}
              onChange={(e) => setsurveyList(e)}
              options={
                contentData
                  ? contentData.surveyList.map(({ surveyId, surveyName }) => {
                    return {
                      value: surveyId,
                      label: surveyName,
                    };
                  })
                  : []
              }
            />
          </Col>
        </Row>
        <Row className="my-3">
          <Col>
            <Form.Check type="checkbox" id={`checkbox~avataar`} custom>
              <Form.Check.Input
                type="checkbox"
                checked={avataarCheck}
                onChange={(e) => setavataarCheck((prev) => !prev)}
              />
              <Form.Check.Label>
                {t("Do you need avatars from other communities?")}
              </Form.Check.Label>
            </Form.Check>
          </Col>
          <Col>
            <Form.Check type="checkbox" id={`checkbox~forum`} custom>
              <Form.Check.Input
                type="checkbox"
                checked={forumCheck}
                onChange={(e) => setforumCheck((prev) => !prev)}
              />
              <Form.Check.Label>
                {t("Do you need forums from other communities?")}
              </Form.Check.Label>
            </Form.Check>
          </Col>
          <Col>
            <Form.Check type="checkbox" id={`checkbox~nearme`} custom>
              <Form.Check.Input
                type="checkbox"
                checked={nearmeCheck}
                onChange={(e) => setnearmeCheck((prev) => !prev)}
              />
              <Form.Check.Label>
                {t("Do you need health facilities from other communities?")}
              </Form.Check.Label>
            </Form.Check>
          </Col>
        </Row>
        <Row>
          <Col>
            <Button
              disabled={!contentData}
              variant="primary"
              onClick={(e) => cloneCommunity()}
            >
              {t("Clone Community Data")}
            </Button>
          </Col>
        </Row>
        <Row>
          <Col>
            <Button
              className="float-right"
              variant="primary"
              onClick={(e) => skipCommunity()}
            >
              {t("Skip")}
            </Button>
          </Col>
          <Col></Col>
        </Row>
      </Container>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId,
    languageId: selectedLang.languageId,
  };
};
export default connect(mapStateToProps, null)(CloneCommunity);

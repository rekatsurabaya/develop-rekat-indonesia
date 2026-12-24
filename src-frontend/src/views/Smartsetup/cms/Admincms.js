import React, { useState, useEffect } from "react";
import Loader from "../../../components/loaders/loader";
import * as URL from "../../../services/urls";
import API from "../../../services";
import { useTranslation } from "react-i18next";
import { connect } from "react-redux";
import {
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
} from "reactstrap";
import { Button, Card, Row, Col } from "react-bootstrap";
import Registrationform from "./Registrationform";
import Termsnconditions from "./Termsnconditions";
import Welcomepage from "./Welcomepage";
import Tourguide from "./Tourguide";
import CloneAdditionalModal from "./CloneAdditionalModal";
import { showAlert } from "../../../components/core/errorhandling";
import InfoModal from "../GetInformation/InfoModal";

const Admincms = ({ communityData, languageId, isCloningAVailable }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [contTypelist, setcontTypelist] = useState([]);
  const [contentType, setcontentType] = useState(null);
  const [contentDropdown, setcontentDropdown] = useState(false);
  const [cloneModal, setcloneModal] = useState(false);
  const [addModal, setaddModal] = useState(false);
  const [currentNode, setcurrentNode] = useState({});
  const [reinit, setreinit] = useState(false);
  const [selectedLang, setselectedLang] = useState(
    communityData.communityLanguageLinking[0]
  );

  useEffect(() => {
    setLoading(true);
    let oRequest = {
      communityId: communityData.communityId,
    };
    API.post(URL.contentListByCommunityId, oRequest)
      .then(({ data }) => {
        let aData = data.data.contentTypeList || [];
        aData = aData.filter(
          (e) => e.isactive && e.contentName !== "Applicant Registration Form"
        );
        /* let indexOf = aData.findIndex(i => i.contentName === 'Applicant Registration Form');
            if (aData.length > 1 && indexOf > -1) {
                aData.splice(indexOf, 1);
            } */
        setcontTypelist(aData);
        setLoading(false);
        setcurrentNode(data.data);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  }, [contentType, reinit]);

  useEffect(() => {
    setLoading(false);
  }, [contentType]);

  const renderComponent = () => {
    let oComponent = null,
      nCid = contentType ? contentType.contentId : "";
    switch (nCid) {
      case 73:
        oComponent = <Registrationform content={contentType} />;
        break;
      case 74:
        //TOS
        oComponent = (
          <Termsnconditions content={contentType} addText="Add Tos" />
        );
        break;
      case 75:
        //Tour guide
        oComponent = (
          <Tourguide content={contentType} addText="Add Tour Guide" />
        );
        break;
      case 76:
        //{Welcomepage
        oComponent = <Welcomepage content={contentType} />;
        break;
      case 77:
        //{privacy policy}
        oComponent = (
          <Termsnconditions
            content={contentType}
            addText="Add Privacy Policy"
          />
        );
        break;
      default:
        oComponent = contentType ? (
          <Termsnconditions
            content={contentType}
            addText={contentType.contentName}
          />
        ) : (
          ""
        );
        break;
    }
    return oComponent;
  };

  const toggleCloneModal = () => {
    setcloneModal((prev) => !prev);
  };

  const toggleAddModal = () => {
    setaddModal((prev) => !prev);
  };

  const cloneContent = (p_data) => {
    let aList = [];
    for (let i in p_data) {
      for (let j in p_data[i]) {
        if (p_data[i][j]) {
          aList.push({ communityId: j, contentType: i });
        }
      }
    }
    let oRequest = {
      addictionalCloneContentList: aList,
      languageId: languageId,
      targetCommunityId: communityData.communityId,
    };
    if (aList.length > 0) {
      setLoading(true);
      API.post(URL.cloneAdditionalContents, oRequest)
        .then(({ data }) => {
          setLoading(false);
          setcontentType(null);
        })
        .catch((e) => {
          setLoading(false);
          showAlert();
        });
    }
    toggleCloneModal();
  };

  const generateRandom = (ids) => {
    var id = Math.floor(Math.random() * 100 + 1);
    if (ids.includes(id)) {
      generateRandom(ids);
    } else {
      return id;
    }
  };

  const handleModal = (p_child) => {
    setLoading(true);

    let oData = {},
      nParent = undefined,
      aPaths = [];

    var ids = contTypelist.map((c) => {
      return c.contentId;
    });
    var random = generateRandom(ids);
    let {
        title,
        shortdesc,
        sourceLabel,
        sourceURL,
        longdesc,
        logoUrl,
        logoName,
        description,
        backgroundImage,
        infographics,
        socialMediaLike,
        socialMediaComment,
        contentType,
      } = p_child,
      oRequest = {
        id: null,
        communityId: communityData.communityId,
        contentId: parseInt(random),
        parentId: 0,
        contentName: title,
        contentList: [],
        hasChild: false,
        contentType: contentType,
        copyToOtherLanguages: true,
        childs: [],
        languageId: selectedLang.languageId,
        likeEnable:socialMediaLike,
        commentEnable:socialMediaComment
      };
    API.post(URL.addContentFromDashboard, oRequest)
      .then(({ data }) => {
        let oNewRequest = {
          communityId: communityData.communityId,
          contentId: data.data.contentId,
          isactive: false,
          languageId: selectedLang.languageId,
        };
        API.put(URL.updateContentListByContentId, oNewRequest)
          .then(({ data }) => {
            setLoading(false);
            toggleAddModal();
            setreinit((prev) => !prev);
          })
          .catch((e) => {
            console.log(e);
            setLoading(false);
          });
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  return (
    <>
      <Loader isLoading={loading} />
      {cloneModal && (
        <CloneAdditionalModal
          isOpen={cloneModal}
          toggleModal={toggleCloneModal}
          cloneContent={cloneContent}
        />
      )}
      {isCloningAVailable && (
        <Row>
          <Col sm="6" className="text-left my-3">
            <Button variant="primary" onClick={toggleCloneModal}>
              {t("Clone Content")}
            </Button>
          </Col>
        </Row>
      )}
      <Row>
        <Col>
          <Dropdown
            isOpen={contentDropdown}
            toggle={() => setcontentDropdown((prev) => !prev)}
            className=" mr-3"
          >
            <DropdownToggle caret outline color="light" className="bgwhite">
              {contentType ? contentType.contentName : t("Select Content Type")}
            </DropdownToggle>
            <DropdownMenu>
              {contTypelist.map((ele, ind) => (
                <DropdownItem
                  key={ind}
                  onClick={(e) => {
                    setTimeout(() => {
                      if (
                        !contentType ||
                        ele.contentId !== contentType.contentId
                      ) {
                        setLoading(true);
                        setcontentType(ele);
                      }
                    }, 1);
                  }}
                >
                  {t(ele.contentName)}
                </DropdownItem>
              ))}
            </DropdownMenu>
          </Dropdown>
        </Col>
        <Col sm="6" className="text-right my-3">
          <Button variant="primary" onClick={toggleAddModal}>
            {t("Add Content")}
          </Button>
        </Col>
      </Row>
      <Row className="addinfolangselectrow">
        <Col>{!loading && renderComponent()}</Col>
      </Row>
      {addModal ? (
        <InfoModal
          isOpen={addModal}
          handleModal={handleModal}
          toggleModal={toggleAddModal}
          currentNode={currentNode}
          isEdit={false}
          UUID={communityData.communityId}
          addInfo={true}
        />
      ) : (
        ""
      )}
    </>
  );
};

const mapStateToProps = ({ communityData, isCloningAVailable }) => {
  return { communityData: communityData, languageId: 1, isCloningAVailable };
};

export default connect(mapStateToProps, null)(Admincms);

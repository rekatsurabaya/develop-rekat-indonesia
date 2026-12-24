import React, { useState, useEffect } from "react";
import {
  Modal,
  ModalBody,
  ModalHeader,
  ModalFooter,
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
  CustomInput,
} from "reactstrap";
import { connect } from "react-redux";
import { Card, Button, Row, Col, Form } from "react-bootstrap";
import { useTranslation } from "react-i18next";
// import { CKEditor } from "@ckeditor/ckeditor5-react";
// import ClassicEditor from "@ckeditor/ckeditor5-build-classic";
import { CKEditor } from "ckeditor4-react";
import API from "../../../services";
import * as URL from "../../../services/urls";
import CloudinaryService from "../../../services/cloudinary";
import Loader from "../../../components/loaders/loader";
import AddInfographics from "./AddInfographics";
import { successWarning } from "../../../components/core/errorhandling";
import InputComponent from "../../../components/Custom/InputComponent";
import TextArea from "../../../components/Custom/TextArea";
const LOGO = "../../../assets/images/no-image.png";
const InfoGraphicsOption = [
  { text: "Images", value: "image" },
  { text: "PDF", value: "pdf" },
  { text: "Videos", value: "video" },
];
const InfoModal = ({
  isOpen,
  handleModal,
  currentNode,
  isEdit,
  UUID,
  toggleModal,
  addInfo,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  const [title, setTitle] = useState("");
  const [shortdesc, setShortdesc] = useState("");
  const [sourceLabel, setSourceLabel] = useState("");
  const [sourceURL, setSourceURL] = useState("");
  const [country, setCountry] = useState("");
  const [organisationName, setOrganisationName] = useState("");
  const [longdesc, setLongdesc] = useState("");
  const [description, setDescription] = useState("");
  const [video, setVideo] = useState("");
  const [logoUrl, setlogoUrl] = useState("");
  const [logoName, setLogoName] = useState("");
  const [backgroundImage, setbackgroundImage] = useState("");
  const [socialMediaLike, setsocialMediaLike] = useState(true);
  const [socialMediaComment, setsocialMediaComment] = useState(true);
  const [contentType, setcontentType] = useState("");

  const getIntialVals = () => {
    let oFinal = { video: [], pdf: [], image: [] };
    if (currentNode) {
      let { contentList } = currentNode,
        infographics = contentList[0] ? contentList[0].infographics : {},
        { video, pdf, image } = infographics ? infographics : {};
      oFinal = {
        video: video ? video : [],
        pdf: pdf ? pdf : [],
        image: image ? image : [],
      };
    }
    return oFinal;
  };

  const [infoDD, setinfoDD] = useState(false);
  const [infographics, setinfographics] = useState(null);
  const [infographicsContent, setinfographicsContent] = useState({
    video: [],
    pdf: [],
    image: [],
  });

  useEffect(() => {
    if (isEdit && currentNode) {
      let { contentName, contentList, likeEnable, commentEnable } = currentNode;
      setTitle(contentName);
      if (contentList && contentList[0]) {
        let {
          logoURL,
          shortDesc,
          sourceLabel,
          sourceURL,
          organisationName,
          country,
          longDesc,
          description,
          logo,
          backgroundImage,
        } = contentList[0];
        setShortdesc(shortDesc || "");
        setSourceLabel(sourceLabel || "");
        setSourceURL(sourceURL || "");
        setOrganisationName(organisationName || "");
        setCountry(country || "");
        setLongdesc(longDesc || "");
        setlogoUrl(logoURL || "");
        setDescription(description || "");
        setLogoName(logo || "");
        setbackgroundImage(backgroundImage || "");
        setinfographicsContent(getIntialVals());
        setsocialMediaLike(likeEnable || false);
        setsocialMediaComment(commentEnable || false);
      }
    }
  }, [isEdit, currentNode]);

  const uploadLogo = ({ target }, p_isBg) => {
    setLoading(true);
    let imgwidth = 0;
    let imgheight = 0;
    let oRequest = {
        communityid: UUID,
      },
      oFile = target.files[0];
    var _URL = window.URL || window.webkitURL;
    let img = new Image();
    img.src = _URL.createObjectURL(oFile);
    img.onload = function () {
      imgwidth = this.width;
      imgheight = this.height;

      API.post(URL.getDashboardConfigurationByCommunityId, oRequest)
        .then(({ data }) => {
          let oCommData = data.data;
          if (oFile) {
            let cloundName = oCommData.cloudinaryCloudName,
              cloundPreset = oCommData.cloudinaryPreset;

            const dataForm = new FormData();
            dataForm.append("upload_preset", cloundPreset);
            dataForm.append("file", oFile);

            if (!p_isBg) {
              setLogoName(oFile.name);
            }
            CloudinaryService.post(`/${cloundName}/upload`, dataForm)
              .then(({ data }) => {
                if (p_isBg == true) {
                  setbackgroundImage(data.secure_url);
                } else {
                  setlogoUrl(data.secure_url);
                }
                setLoading(false);
              })
              .catch((error) => {
                setLoading(false);
              });
          } else {
            setLoading(false);
          }
        })
        .catch((error) => {
          setLoading(false);
        });
    };
  };

  const handleInfographics = (p_val, p_type) => {
    let oInfo = { ...infographicsContent };
    oInfo[p_type] = p_val;
    setinfographicsContent(oInfo);
  };

  const onSubmit = () => {
    let oContent = {
      title,
      shortdesc,
      sourceLabel,
      sourceURL,
      organisationName,
      country,
      longdesc,
      description,
      logoUrl,
      backgroundImage,
      logoName,
      infographics: infographicsContent,
      socialMediaLike,
      socialMediaComment,
      contentType,
    };

    handleModal(oContent);
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
        <ModalHeader toggle={toggleModal}>
          {isEdit ? t("Edit") : t("Add")}

          <Button variant="primary" onClick={toggleModal}>
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <Card className="border-0 text-black">
            <Card.Body>
              <div className="row">
                <div className="col-12 col-md-6">
                  <div className="form-group">
                    <label className="control-label">{t("Title")}</label>
                    <InputComponent
                      type="text"
                      name="title"
                      placeholder={t("Enter title")}
                      className="form-control"
                      value={title}
                      onChange={({ target }) => setTitle(target.value)}
                    />
                  </div>
                </div>

                {addInfo && (
                  <div className="col-12 col-md-6">
                    <div className="form-group">
                      <label className="control-label">
                        {t("Content type")}
                      </label>
                      <InputComponent
                        type="text"
                        name="shortdesc"
                        placeholder={t("Enter content type")}
                        className="form-control"
                        value={contentType}
                        onChange={({ target }) => setcontentType(target.value)}
                      />
                    </div>
                  </div>
                )}
                {!addInfo && (
                  <>
                    <div className="col-12 col-md-6">
                      <div className="form-group">
                        <label className="control-label">
                          {t("Short Description")}
                        </label>
                        <InputComponent
                          type="text"
                          name="shortdesc"
                          placeholder={t("Enter short description")}
                          className="form-control"
                          value={shortdesc}
                          onChange={({ target }) => setShortdesc(target.value)}
                        />
                      </div>
                    </div>
                    <div className="col-12">
                      <div className="form-group">
                        <label className="control-label">
                          {t("Long Description")}
                        </label>
                        <TextArea
                          type="text"
                          name="longdesc"
                          placeholder={t("Enter long description")}
                          className="form-control"
                          value={longdesc}
                          onChange={({ target }) => setLongdesc(target.value)}
                        />
                      </div>
                    </div>
                    <div className="col-12 col-md-6">
                      <div className="form-group">
                        <label className="control-label">
                          {t("Source Label")}
                        </label>
                        <InputComponent
                          type="text"
                          name="source"
                          placeholder={t("Enter Source Label")}
                          className="form-control"
                          value={sourceLabel}
                          onChange={({ target }) =>
                            setSourceLabel(target.value)
                          }
                        />
                      </div>
                    </div>
                    <div className="col-12 col-md-6">
                      <div className="form-group">
                        <label className="control-label">
                          {t("Source Url")}
                        </label>
                        <InputComponent
                          type="text"
                          name="source"
                          placeholder={t("Enter Source Url")}
                          className="form-control"
                          value={sourceURL}
                          onChange={({ target }) => setSourceURL(target.value)}
                        />
                      </div>
                    </div>
                    <div className="col-12 col-md-6">
                      <div className="form-group">
                        <label className="control-label">
                          {t("Organisation Name")}
                        </label>
                        <InputComponent
                          type="text"
                          name="enterOrganisationName"
                          placeholder={t("Enter Organisation Name")}
                          className="form-control"
                          value={organisationName}
                          onChange={({ target }) =>
                            setOrganisationName(target.value)
                          }
                        />
                      </div>
                    </div>
                    <div className="col-12 col-md-6">
                      <div className="form-group">
                        <label className="control-label">
                          {t("Country Name")}
                        </label>
                        <InputComponent
                          type="text"
                          name="enterCountry"
                          placeholder={t("Enter Country Name")}
                          className="form-control"
                          value={country}
                          onChange={({ target }) => setCountry(target.value)}
                        />
                      </div>
                    </div>
                    <div className="col-12">
                      <div className="form-group">
                        <label className="control-label">{t("Summary")}</label>
                        <CKEditor
                          activeClass="editor"
                          data={description}
                          onInstanceReady={(e) => {
                            let sVal = description;
                            sVal = sVal ? sVal : "";
                            e.editor.setData(sVal);

                            e.editor.filter.addTransformations([
                              [
                                {
                                  element: "a",
                                  left: function (el) {
                                    el.attributes.onclick = `window.open('${el.attributes.href}', '_system'); return false;`;
                                  },
                                },
                              ],
                            ]);
                          }}
                          onChange={(e, editor) => {
                            if (e && e.editor) {
                              setDescription(e.editor.getData());
                            } else if (editor) {
                              setDescription(editor.getData());
                            }
                          }}
                        />
                      </div>
                    </div>
                    <Col sm="12">
                      <Form.Group>
                        <Form.Label>{t("Enable Like")}</Form.Label>
                        <CustomInput
                          type="switch"
                          id="customeSwitchLike"
                          name="toggle"
                          checked={socialMediaLike}
                          onChange={() => setsocialMediaLike((prev) => !prev)}
                        />
                      </Form.Group>
                    </Col>
                    <Col sm="12">
                      <Form.Group>
                        <Form.Label>{t("Enable Comments")}</Form.Label>
                        <CustomInput
                          type="switch"
                          id="customeSwitchComment"
                          name="toggle"
                          checked={socialMediaComment}
                          onChange={() =>
                            setsocialMediaComment((prevs) => !prevs)
                          }
                        />
                      </Form.Group>
                    </Col>
                    <div className="col-12 col-md-3">
                      <div className="form-group">
                        <label className="control-label">
                          {t("Section Image")}
                        </label>
                        <InputComponent
                          type="file"
                          name="logo"
                          className="communityLogo_fileupload form-control-file"
                          accept=".jpg, .jpeg, .png"
                          onChange={(e) => uploadLogo(e, "logo")}
                        />
                        <Button variant="link" onClick={(e) => setlogoUrl("")}>
                          {t("Clear")}
                        </Button>
                      </div>
                    </div>
                    <div className="col-md-3 logoThumbnails text-right">
                      <img
                        alt=""
                        src={
                          logoUrl
                            ? logoUrl
                            : "../../../assets/images/no-image.png"
                        }
                        className="img-responsive noImage"
                        onError={(e) => {
                          e.target.src = require("../../../assets/images/no-image.png");
                        }}
                      />
                    </div>
                    <div className="col-12 col-md-3">
                      <div className="form-group">
                        <label className="control-label">
                          {t("Section Background Image")}
                        </label>
                        <InputComponent
                          type="file"
                          name="backgroundimage"
                          className="communityLogo_fileupload form-control-file"
                          accept=".jpg, .jpeg, .png"
                          onChange={(e) => uploadLogo(e, true)}
                        />
                        <Button
                          variant="link"
                          onClick={(e) => setbackgroundImage("")}
                        >
                          {t("Clear")}
                        </Button>
                      </div>
                    </div>
                    <div className="col-md-3 logoThumbnails text-right">
                      <img
                        alt=""
                        src={
                          backgroundImage
                            ? backgroundImage
                            : "../../../assets/images/no-image.png"
                        }
                        className="img-responsive noImage"
                        onError={(e) => {
                          e.target.src = require("../../../assets/images/no-image.png");
                        }}
                      />
                    </div>
                  </>
                )}
              </div>
              {!addInfo && (
                <>
                  <Row>
                    <Col>
                      <Dropdown
                        isOpen={infoDD}
                        toggle={() => {
                          setinfoDD((prev) => !prev);
                        }}
                        name="infographics"
                        className="cms-media-files"
                      >
                        <DropdownToggle caret outline color="light">
                          {infographics
                            ? t(infographics.text)
                            : t("Select media files")}
                        </DropdownToggle>
                        <DropdownMenu>
                          {InfoGraphicsOption.map((ele, ind) => (
                            <DropdownItem
                              key={ind}
                              onClick={(e) => setinfographics(ele)}
                            >
                              {t(ele.text)}
                            </DropdownItem>
                          ))}
                        </DropdownMenu>
                      </Dropdown>
                    </Col>
                  </Row>
                  <Row>
                    <Col>
                      {InfoGraphicsOption.map(({ value }, index) => {
                        return (infographics && infographics.value) ===
                          value ? (
                          <AddInfographics
                            key={index}
                            type={value}
                            value={infographicsContent[value]}
                            UUID={UUID}
                            handleInfographics={handleInfographics}
                          />
                        ) : null;
                      })}
                    </Col>
                  </Row>
                </>
              )}
            </Card.Body>
          </Card>
        </ModalBody>
        <ModalFooter>
          <Button variant="danger" onClick={toggleModal}>
            {t("Cancel")}
          </Button>
          <Button variant="primary" disabled={!title} onClick={onSubmit}>
            {isEdit ? t("Save") : t("Add")}
          </Button>
        </ModalFooter>
      </Modal>
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return { languagelist: communityData.communityLanguageLinking };
};

export default connect(mapStateToProps, null)(InfoModal);

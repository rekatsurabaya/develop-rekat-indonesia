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
} from "reactstrap";
import { Card, Button, Row, Col } from "react-bootstrap";
import { useTranslation } from "react-i18next";
import { CKEditor } from "@ckeditor/ckeditor5-react";
import ClassicEditor from "@ckeditor/ckeditor5-build-classic";
import Loader from "../../../components/loaders/loader";
import CloudinaryService from "../../../services/cloudinary";
import * as URL from "../../../services/urls";
import API from "../../../services";
import {
  successWarning,
  showAlert,
} from "../../../components/core/errorhandling";
import InputComponent from "../../../components/Custom/InputComponent";
import TextArea from "../../../components/Custom/TextArea";
// import {FontColor} from '@ckeditor/ckeditor5-font/src/fontcolor';

const TourModal = ({
  isOpen,
  isEdit,
  toggleModal,
  currentNode,
  handleModal,
  UUID,
  mobilesections,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  const [title, setTitle] = useState("");
  const [icon, seticon] = useState("");
  const [description, setdescription] = useState("");
  const [extension, setextension] = useState("");
  const [componentDD, setcomponentDD] = useState("");
  const [component, setcomponent] = useState("");

  useEffect(() => {
    if (isEdit && currentNode) {
      let { title, description, icon, extension } = currentNode;
      setTitle(title);
      setdescription(description);
      seticon(icon || "");
      setextension(extension || {});
    }
  }, [isEdit, currentNode]);

  const onSubmit = () => {
    let oContent = { title, description, icon, extension };
    handleModal(oContent);
  };

  const uploadLogo = ({ target }) => {
    setLoading(true);
    let oRequest = {
        communityid: UUID,
      },
      oFile = target.files[0];
    API.post(URL.getDashboardConfigurationByCommunityId, oRequest)
      .then(({ data }) => {
        let oCommData = data.data;
        if (oFile) {
          let cloundName = oCommData.cloudinaryCloudName,
            cloundPreset = oCommData.cloudinaryPreset;

          const dataForm = new FormData();
          dataForm.append("upload_preset", cloundPreset);
          dataForm.append("file", oFile);

          CloudinaryService.post(`/${cloundName}/upload`, dataForm)
            .then(({ data }) => {
              seticon(data.secure_url);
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
        showAlert();
      });
  };

  const handleExtension = (p_val) => {
    let oTemp = { ...extension };
    oTemp[component] = p_val;
    setextension(oTemp);
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
        <ModalHeader toggle={toggleModal}>
          {isEdit ? t("Edit") : t("Add")}
        </ModalHeader>
        <ModalBody>
          <Card className="border-0 text-black">
            <Card.Body
              style={{
                maxHeight: "400px",
                overflowY: "auto",
                overflowX: "hidden",
              }}
            >
              <Row>
                <Col sm="12">
                  <div className="form-group">
                    <label className="control-label">{t("Title")}</label>
                    <CKEditor
                      activeClass="editor"
                      editor={ClassicEditor}
                      onInstanceReady={(e) => {
                        let sVal = description;
                        sVal = sVal ? sVal : "";
                        e.editor.setData(sVal);
                        e.editor.filter.addTransformations([
                          [
                            {
                              element: "a",
                              left: function (el) {
                                //console.log(el);

                                el.attributes.onclick = `window.open('${el.attributes.href}', '_system'); return false;`;
                              },
                            },
                          ],
                        ]);
                      }}
                      data={title}
                      onChange={(e, editor) => {
                        if(e && e.editor) {
                          setTitle(e.editor.getData());
                        } else if(editor) {
                          setTitle(editor.getData());
                        }
                      }}
                    />
                  </div>
                </Col>
                <Col sm="12">
                  <div className="form-group">
                    <label className="control-label">{t("Description")}</label>
                    <CKEditor
                      activeClass="editor"
                      editor={ClassicEditor}
                      onInstanceReady={(e) => {
                        let sVal = description;
                        sVal = sVal ? sVal : "";
                        e.editor.setData(sVal);
                        e.editor.filter.addTransformations([
                          [
                            {
                              element: "a",
                              left: function (el) {
                                //console.log(el);

                                el.attributes.onclick = `window.open('${el.attributes.href}', '_system'); return false;`;
                              },
                            },
                          ],
                        ]);
                      }}
                      data={description}
                      onChange={(e, editor) => {
                        if(e && e.editor) {
                          setdescription(e.editor.getData());
                        } else if(editor) {
                          setdescription(editor.getData());
                        }
                      }}
                    />
                  </div>
                </Col>
                <Col sm="12">
                  <div className="form-group">
                    <label className="control-label">{t("Component")}</label>
                    <Dropdown
                      isOpen={componentDD}
                      toggle={() => setcomponentDD((prev) => !prev)}
                      className=" mr-3"
                    >
                      <DropdownToggle caret outline color="light">
                        {component ? component : t("Select Component")}
                      </DropdownToggle>
                      <DropdownMenu>
                        {mobilesections.map((ele, ind) => (
                          <DropdownItem
                            key={ind}
                            onClick={(e) => setcomponent(ele)}
                          >
                            {t(ele)}
                          </DropdownItem>
                        ))}
                      </DropdownMenu>
                    </Dropdown>
                  </div>
                </Col>
                <Col sm="12">
                  <div className="form-group">
                    <label className="control-label">{t("Guide")}</label>
                    <TextArea
                      type="text"
                      name="extension"
                      placeholder={t("Enter Guide")}
                      className="form-control"
                      value={extension[component] || ""}
                      onChange={({ target }) => handleExtension(target.value)}
                    />
                  </div>
                </Col>
                {/*<Col sm="12" md="6">
                                    <div className="form-group">
                                        <label className="control-label">{t('Icon')}</label>
                                        <InputComponent type="file" name="icon"  
                                            className="communityLogo_fileupload form-control-file" 
                                            accept=".jpg, .jpeg, .png"
                                            onChange={e => uploadLogo(e,true)}
                                        />
                                        <Button variant="link" onClick={e =>seticon('')}>{t('Clear')}</Button>
                                    </div>
                                            </Col>
                                <Col sm="12" md="3">
                                    <img alt="" src={icon ? icon : '../../../assets/images/no-image.png'} className="img-responsive noImage"
                                        onError={(e) => {
                                            e.target.src = require('../../../assets/images/no-image.png') 
                                        }}
                                    />
                                </Col>*/}
              </Row>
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

export default TourModal;

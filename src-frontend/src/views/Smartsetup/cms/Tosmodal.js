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
import { showAlert } from "../../../components/core/errorhandling";
import InputComponent from "../../../components/Custom/InputComponent";
// import {FontColor} from '@ckeditor/ckeditor5-font/src/fontcolor';

const Tosmodal = ({
  isOpen,
  isEdit,
  toggleModal,
  currentNode,
  handleModal,
  UUID,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  const [title, setTitle] = useState("");
  const [icon, seticon] = useState("");
  const [shortDesc, setshortDesc] = useState("");

  useEffect(() => {
    if (isEdit && currentNode) {
      let { title, shortDesc, icon } = currentNode;
      setTitle(title);
      setshortDesc(shortDesc);
      seticon(icon || "");
    }
  }, [isEdit, currentNode]);

  const onSubmit = () => {
    let oContent = { title, shortDesc, icon };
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
                    <InputComponent
                      type="text"
                      name="title"
                      placeholder={t("Enter Title")}
                      className="form-control"
                      value={title}
                      onChange={({ target }) => setTitle(target.value)}
                    />
                  </div>
                </Col>
                <Col sm="12">
                  <div className="form-group">
                    <label className="control-label">{t("Short Desc")}</label>
                    <CKEditor
                      activeClass="editor"
                      editor={ClassicEditor}
                      onInstanceReady={(e) => {
                        let sVal = shortDesc;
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
                      data={shortDesc}
                      onChange={(e, editor) => {
                        if(e && e.editor) {
                          setshortDesc(e.editor.getData());
                        } else if(editor) {
                          setshortDesc(editor.getData());
                        }
                      }}
                    />
                  </div>
                </Col>
                <Col sm="12" md="6">
                  <div className="form-group">
                    <label className="control-label">{t("Icon")}</label>
                    <InputComponent
                      type="file"
                      name="icon"
                      className="communityLogo_fileupload form-control-file"
                      accept=".jpg, .jpeg, .png"
                      onChange={(e) => uploadLogo(e, true)}
                    />
                    <Button variant="link" onClick={(e) => seticon("")}>
                      {t("Clear")}
                    </Button>
                  </div>
                </Col>
                <Col sm="12" md="3">
                  <img
                    alt=""
                    src={icon ? icon : "../../../assets/images/no-image.png"}
                    className="img-responsive noImage"
                    onError={(e) => {
                      e.target.src = require("../../../assets/images/no-image.png");
                    }}
                  />
                </Col>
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

export default Tosmodal;

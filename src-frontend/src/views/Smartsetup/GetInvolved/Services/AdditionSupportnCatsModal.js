import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Card, Button, Row, Col, Form } from "react-bootstrap";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  CustomInput,
} from "reactstrap";
import Select from "react-select";
import * as URL from "../../../../services/urls";
import API from "../../../../services";
import Loader from "../../../../components/loaders/loader";
import {
  showAlert,
  successAlert,
} from "../../../../components/core/errorhandling";

const AdditionSupportnCatsModal = ({
  UUID,
  languageId,
  isOpen,
  toggleModal,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [supportOptions, setsupportOptions] = useState([]);
  const [categoryOptions, setcategoryOptions] = useState([]);
  const [categories, setcategories] = useState([]);
  const [supports, setsupports] = useState([]);

  useEffect(() => {
    let oRequest = {
        communityId: UUID,
      },
      oMasterCategoryList = API.post(URL.getMasterCategoryList, oRequest),
      oMasterSupportList = API.post(URL.getMasterSupportList, oRequest),
      oSupportList = API.post(URL.getCommunitySupportList, oRequest),
      oCatList = API.post(URL.getCommunityCategoryList, oRequest);
    Promise.all([
      oMasterCategoryList,
      oMasterSupportList,
      oCatList,
      oSupportList,
    ])
      .then(([oCats, oSupport, ocatList, oSupList]) => {
        let acats = oCats.data.data ? oCats.data.data : [],
          asup = oSupport.data.data ? oSupport.data.data : [];
        setsupportOptions(
          asup.map((e) => {
            return {
              ...e,
              value: e.id,
              label: t(e.supportName),
            };
          })
        );
        setcategoryOptions(
          acats.map((e) => {
            return {
              ...e,
              value: e.id,
              label: t(e.categoryName),
            };
          })
        );
        console.log(ocatList, oSupList);
        let aCatList = ocatList.data.data ? ocatList.data.data : [],
          asupList = oSupList.data.data ? oSupList.data.data : [];
        setcategories(
          aCatList.map((e) => {
            return {
              ...e,
              value: e.categoryId,
              label: t(e.categoryName),
            };
          })
        );
        setsupports(
          asupList.map((e) => {
            return {
              ...e,
              value: e.supportId,
              label: t(e.supportName),
            };
          })
        );

        setLoading(false);
      })
      .catch((e) => {
        showAlert();
        setLoading(false);
      });
  }, [UUID]);

  const handleSubmit = () => {
    console.log(categories, supports);
    setLoading(true);
    let oRequestCat = {
        categoryList: categories.map((e) => {
          return {
            categoryDescription: e.categoryDescription,
            categoryId: e.value,
            categoryName: e.categoryName,
          };
        }),
        communityId: UUID,
      },
      oRequestSupport = {
        communityId: UUID,
        supportList: supports.map((e) => {
          return {
            supportDescription: e.supportDescription,
            supportId: e.value,
            supportName: e.supportName,
          };
        }),
      };
    let oCatListSave = API.post(URL.saveCommunityCategoryList, oRequestCat),
      oSupListSave = API.post(URL.saveCommunitySupportList, oRequestSupport);
    Promise.all([oCatListSave, oSupListSave])
      .then(([oCats, oSupport]) => {
        setLoading(false);
        successAlert(t("Support and Categories Added Successfully"), () => {
         // toggleModal();
        });
      })
      .catch((e) => {
        showAlert();
        setLoading(false);
      });
  };

  return (
    <>
      <Loader isLoading={loading} />
      {/*<Modal isOpen={isOpen} toggle={toggleModal} size="lg">
        <ModalHeader toggle={toggleModal}>
          {t("Support and Category Addition")}
        </ModalHeader>
        <ModalBody>
          <Card className="border-0 text-black">
            <Card.Body>
              <Row className="text-white">
                <Col sm="6">
                  <Form.Group>
                    <Form.Label>{t("Supports")}</Form.Label>
                    <Select
                      isMulti={true}
                      name="supports"
                      value={supports}
                      placeholder={t("Select Supports")}
                      onChange={(e) => setsupports(e)}
                      options={supportOptions}
                    />
                  </Form.Group>
                </Col>
                <Col>
                  <Form.Group>
                    <Form.Label>{t("Categories")}</Form.Label>
                    <Select
                      name="categories"
                      isMulti={true}
                      value={categories}
                      onChange={(e) => setcategories(e)}
                      options={categoryOptions}
                      placeholder={t("Select Categories")}
                    />
                  </Form.Group>
                </Col>
              </Row>
              <Row>
                <Col>
                </Col>
              </Row>
            </Card.Body>
          </Card>
        </ModalBody>
        <ModalFooter>
          <Button variant="primary" onClick={handleSubmit}>
            {t("Save")}
          </Button>
        </ModalFooter>
  </Modal>*/}
    <Row className="text-white">
                <Col sm="6">
                  <Form.Group>
                    <Form.Label>{t("Supports")}</Form.Label>
                    <Select
                      isMulti={true}
                      name="supports"
                      value={supports}
                      placeholder={t("Select Supports")}
                      onChange={(e) => setsupports(e)}
                      options={supportOptions}
                    />
                  </Form.Group>
                </Col>
                <Col>
                  <Form.Group>
                    <Form.Label>{t("Categories")}</Form.Label>
                    <Select
                      name="categories"
                      isMulti={true}
                      value={categories}
                      onChange={(e) => setcategories(e)}
                      options={categoryOptions}
                      placeholder={t("Select Categories")}
                    />
                  </Form.Group>
                </Col>
                <hr />
                <Col sm={12}>
                  <div className="d-flex justify-content-end">
                <Button variant="primary" onClick={handleSubmit}>
            {t("Save")}
           
          </Button>
          </div>
                </Col>
              </Row>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
  };
};
export default connect(mapStateToProps, null)(AdditionSupportnCatsModal);

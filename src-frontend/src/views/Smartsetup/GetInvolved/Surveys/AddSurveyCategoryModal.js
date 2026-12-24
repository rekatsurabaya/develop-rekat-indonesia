import React, { useEffect, useState } from "react";
import { Button, Form, Table } from "react-bootstrap";
import { useTranslation } from "react-i18next";
import { useSelector } from "react-redux";
import { Modal, ModalBody, ModalFooter, ModalHeader } from "reactstrap";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import InputComponent from "../../../../components/Custom/InputComponent";
import Loader from "../../../../components/loaders/loader";
import {
  showErrorMessage,
  successWarning,
} from "../../../../components/core/errorhandling";

const AddSurveyCategoryModal = (props) => {
  const { AddCategorySurveyToggle, toggleAddCategorySurvey } = props;
  const [surveyCategoryName, setSurveyCategoryName] = useState("");
  const [allCategoriesData, setAllCategoriesData] = useState("");
  const [loading, setLoading] = useState(false);
  const [allEditedData, setAllEditedData] = useState("");
  const [categoryStates, setCategoryStates] = useState({});
  const [t] = useTranslation();
  const UUID = useSelector((state) =>
    state.communityData.communityId ? state.communityData.communityId : null
  );
  useEffect(() => {
    getAllSurveyCategory();
  }, []);

  const getAllSurveyCategory = () => {
    // setLoading(true)
    let oRequest = {
      communityId: UUID,
    };
    let componentListAPI = API.post(URL.getSurveyCategories, oRequest)
      .then(({ data }) => {
        setAllCategoriesData(data.data);
      })
      .catch((err) => {
        // setLoading(false)
      });
  };

  const handleAddSurveyCategory = async () => {
    setLoading(true);
    if (!surveyCategoryName) {
      successWarning("", t("Please enter survey category name."));
      return;
    }
    try {
      setLoading(true);
      const reqParam = {
        communityId: UUID,
        category: surveyCategoryName,
        isActive: true,
      };
      const editReqParam = {
        communityId: UUID,
        category: surveyCategoryName,
        isActive: allEditedData?.isActive,
        id: allEditedData?.id,
      };
      const { data } = await API.post(
        URL.addUpdateSurveyCategory,
        allEditedData ? editReqParam : reqParam
      );

      if (data.status == 200) {
        getAllSurveyCategory();
        setSurveyCategoryName("");
        setAllEditedData("");
        setAllCategoriesData("");
      }
      if (data.status == 400) {
        showErrorMessage(data.message);
      }
    } catch (err) {
      setLoading(false);
    } finally {
      setLoading(false);
    }
  };

  const handleToggleCategoryState = async (
    id,
    surveyCategoryName,
    isActive
  ) => {
    setLoading(true);
    try {
      const reqParam = {
        communityId: UUID,
        category: surveyCategoryName,
        isActive: !isActive,
        id: id,
      };

      const { data } = await API.post(URL.addUpdateSurveyCategory, reqParam);

      if (data.status === 200) {
        getAllSurveyCategory();
        setCategoryStates((prevState) => ({
          ...prevState,
          [id]: !isActive,
        }));
      }
    } catch (err) {
      // Handle error
      setLoading(false);
    } finally {
      setLoading(false);
    }
  };

  const handleEditAction = (editedData) => {
    document.getElementById("TopSectDiv").scrollIntoView();
    setAllEditedData(editedData);
    setSurveyCategoryName(editedData?.surveyCategory);
  };

  const handleClearData = () => {
    getAllSurveyCategory();
    setSurveyCategoryName("");
    setAllEditedData("");
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Modal
        isOpen={AddCategorySurveyToggle}
        toggle={toggleAddCategorySurvey}
        size="lg"
        className="masterSurvey surveycategory"
      >
        <ModalHeader toggle={toggleAddCategorySurvey}>
          {t("Add Survey Category")}
          <Button variant="primary" onClick={toggleAddCategorySurvey}>
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <div className="row p-3 mt-3 categorySurvey">
            <div className="col-lg-6" id="TopSectDiv">
              <Form.Group className="mb-3">
                <Form.Label>Survey Category</Form.Label>
                <div className="categorySurveytopSection">
                  <InputComponent
                    required
                    type="text"
                    className={`form-control`}
                    id={`surveyCategory`}
                    name={`surveyCategory`}
                    placeholder={t("Enter")}
                    value={surveyCategoryName}
                    onChange={(e) => setSurveyCategoryName(e.target.value)}
                  />
                  <Button
                    variant="primary"
                    onClick={handleAddSurveyCategory}
                    className="submitbtn"
                  >
                    {allEditedData ? t("Update") : t("Add")}
                  </Button>
                  <Button
                    variant="primary"
                    onClick={handleClearData}
                    className="submitbtn"
                  >
                    {t("Clear")}
                  </Button>
                </div>
              </Form.Group>
            </div>
          </div>

          <div className="row p-3 mt-3">
            <div className="col-lg-12">
              <Table striped bordered hover>
                <thead>
                  <tr>
                    <th>Survey Category</th>
                    <th>Active/InActive</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {allCategoriesData &&
                    allCategoriesData.map((data, index) => {
                      return (
                        <tr key={index}>
                          <td>{data?.surveyCategory}</td>
                          <td>
                            <Form>
                              <Form.Check
                                type="switch"
                                id={`custom-switch-${index}`}
                                onChange={() => {
                                  handleToggleCategoryState(
                                    data?.id,
                                    data?.surveyCategory,
                                    data?.isActive
                                  );
                                }}
                                checked={data?.isActive === true ? true : false}
                                // checked={categoryStates[data?.id] || false}
                              />
                            </Form>
                          </td>
                          <td>
                            <button
                              className="btn btn-info"
                              onClick={() => handleEditAction(data)}
                            >
                              Edit
                            </button>
                          </td>
                        </tr>
                      );
                    })}
                </tbody>
              </Table>
            </div>
          </div>
        </ModalBody>
      </Modal>
    </>
  );
};

export default AddSurveyCategoryModal;

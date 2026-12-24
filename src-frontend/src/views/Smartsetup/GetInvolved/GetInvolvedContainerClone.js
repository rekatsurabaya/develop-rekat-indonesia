import React, { Component, useState } from "react";
import {
  TabContent,
  TabPane,
  Nav,
  NavItem,
  NavLink,
  Card,
  Button,
  CardTitle,
  CardText,
  Row,
  Col,
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter
} from "reactstrap";
import classnames from "classnames";
import {useTranslation} from 'react-i18next'
// import Services from "./Service/Services";
// import Services from "./Services";
import Servicesclone from "./Services/Servicesclone";
// import Survey from "./Survey/Survey";
import Surveyclone from "./Surveys/Surveyclone";
import AdditionaConf from './Additionalconf'
import Useronboarding from './UserOnboarding'
import CommunityService from './CommunityService'
import { CardBody } from "reactstrap/lib";
import Dropzone from "react-dropzone";
import API from "../../../services";
import { successAlert, showErrorMessage, showAlert } from "../../../components/core/errorhandling";
import * as URL from "../../../services/urls";
import { connect } from "react-redux";
import SchedularManagement from "./Surveys/SchedularManagement";

const GetInvolvedContainerClone = ({components,UUID, languageId}) => {
  console.log("components",components)
  const [t] = useTranslation();
  const [isLoading, setisLoading] = useState(false);
  // const [activeTab, setActiveTab] = useState(1);
  const [activeTab, setActiveTab] = useState(components[1] ? components[1].name : '');

  const [uploadToggle, setUploadToggle] = useState(false);

  const toggle = (selectedtab) => {
    setActiveTab(selectedtab);
  };

  const toggleActive = (activetab) => {
    console.log(activetab);
    setActiveTab(activetab);
  };

  const getTabContent = (p_name) =>{
    switch (p_name) {
        case 'Service':
            return (
              activeTab === p_name && <Servicesclone  />
            )
        case 'Survey':
            return (
              activeTab === p_name &&  <Surveyclone/>
            )
        case 'Schedular Management':
          return (
            activeTab === p_name &&  <SchedularManagement/>
          )
          
        default:
        return null
    }
  }


  // Function to convert base 64 API into string
  const base64ToUint8Array = (string) => {
    let raw = window.atob(string);
    let rawLength = raw.length;
    let array = new Uint8Array(new ArrayBuffer(rawLength));
    for (var i = 0; i < rawLength; i += 1) {
      array[i] = raw.charCodeAt(i);
    }
    return array;
  };
  const toggleUploadModal = () => {
    setUploadToggle((prev) => !prev)
  }

  const onDrop = (files) => {
    console.log("onDrop>>", files);
    const dataForm = new FormData();
    dataForm.append("bulkUploadUserServiceDataExcelFile", files[0]);
    dataForm.append("communityId", UUID);
    dataForm.append("langaugeId", languageId);
    console.log("dataForm>>", files);
    API.post(URL.bulkUploadUserServiceDataByExcel, dataForm, { headers: { "Content-Type": "multipart/form-data" } }).then(({ data }) => {
      console.log('file upload>>', data)
      if (data.status == 500) {
        showErrorMessage(t("Please upload your file in the correct format."));
      } else {
        toggleUploadModal();
        successAlert(data.message, (willDelete) => {
        });
      }
    }).catch(e => {
      showAlert();
    });
  }

  const download = () => {
    let oRequest = {
      communityId: UUID,
      languageId: languageId
    };
    console.log(oRequest,"oRequest")
    let oFileDownload = API.post(URL.downloadExcelForBulkUpload, oRequest);
    Promise.all([oFileDownload]).then(([downloadurl]) => {
      let excelContent = downloadurl.data.data.responseObject.fileData;
      const fileBlob = new Blob(
        [base64ToUint8Array(excelContent)],
        { type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" }
      );

      let objectURL = URL.createObjectURL(fileBlob);
      const exportLinkElement = document.createElement('a');
      exportLinkElement.hidden = true;
      exportLinkElement.download = "Sample_Download_" + new Date().toLocaleString() + ".xlsx";
      exportLinkElement.href = objectURL;
      exportLinkElement.text = "downloading...";

      document.body.appendChild(exportLinkElement);
      exportLinkElement.click();

      URL.revokeObjectURL(objectURL);
      exportLinkElement.remove();
    }).catch(e => {
      showAlert();
    });
  }
  return (
    <>
      {/* <Button variant="primary" onClick={toggleUploadModal}>
        {t("Upload Excel")}
      </Button> */}
      <Nav tabs className="justify-content-end">
        {
          components.map(({name,label,componentId},index) =>{
                return (
                  <NavItem key={componentId}>
                    <NavLink
                      className={classnames({ active: activeTab === name })}
                      onClick={() => setActiveTab(name)}
                    >
                      {t(name)}
                    </NavLink>
                  </NavItem>
                )
            })
        }
      </Nav>
      <TabContent activeTab={activeTab} className="whitebg">
        {
          components.map(({name,label,componentId},index) =>{
            return (
              <TabPane tabId={name} key={componentId}>
                <Row>
                  <Col sm="12">
                    {
                      getTabContent(name)  
                    }
                  </Col>
                </Row>
              </TabPane>
            )
          })
        }
      </TabContent>
      <Modal isOpen={uploadToggle} toggle={toggleUploadModal} size="lg">
        <ModalHeader toggle={toggleUploadModal}>
            {t('Upload Data')}
            <Button
                variant="primary"
                onClick={toggleUploadModal}
            >
                <i className=" fa fa-window-close "></i>
            </Button>
        </ModalHeader>
        <ModalBody>
            <Card className="border-0 text-black">
                <CardBody>
                <div className="dropzone">
                <Dropzone onDrop={onDrop}>
                  {({ getRootProps, getInputProps }) => (
                    <section>
                      <div {...getRootProps()}>
                        <input {...getInputProps()} />
                        <p className="dz-message">
                          {t('Drag & Drop or click here')}
                        </p>
                      </div>
                    </section>
                  )}
                </Dropzone>
                </div>
                </CardBody>
            </Card>
        </ModalBody>
        <ModalFooter>
          <div className="text-center">
            <Button color="primary" onClick={() => download()}>
              Download Sample File
            </Button>
          </div>
        </ModalFooter>
      </Modal>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId
  };
};

export default connect(mapStateToProps, null)(GetInvolvedContainerClone);
// export default GetInvolvedContainerClone;

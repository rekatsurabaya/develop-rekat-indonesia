import React, { useState, useEffect } from "react";
import { Form } from "react-bootstrap";
import Dropdown from "./Common/Dropdown";
import Fileupload from "./Common/Fileupload";
import DownloadTemplate from "./Common/DownloadTemplate";
import { useTranslation } from "react-i18next";
import API from "../../../services";
import * as URL from "../../../services/urls";
import { connect, useDispatch, useSelector } from "react-redux";
import Dropdownloader from "./Common/Dropdownloader";
import Select from "react-select";

function Uploadservice({ UUID, languageId, globalFilters }) {
  const [serviceList, setserviceList] = useState([]);
  const [masterSourceList, setMasterSourceList] = useState([]);
  const [sectionList, setSectionList] = useState([]);
  const [selectedMasterSource, setSelectedMasterSource] = useState("");
  const [selectedSection, setSelectedSection] = useState("");
  const [selectedService, setSelectedService] = useState("");
  const [t] = useTranslation();
  const [selectedUploadType, setSelectedUploadType] = useState({
    label: t("Service"),
    value: "service",
  });

  const typeOfupload = [
    { label: t("Service"), value: "service" },
    { label: t("Survey"), value: "survey" },
  ];
  // const setSelectedService = useSelector((state) => state.selectedServiceReducer);

  useEffect(() => {
    getMasterSourceData(setMasterSourceList, UUID);
  }, [selectedUploadType]);

  useEffect(() => {
    let oServiceListRequest = { communityId: UUID, languageId: languageId };
    let oServiceList = API.post(
      selectedUploadType.value == "service"
        ? URL.getServiceByCommunityId
        : URL.getSurveyByCommunityId,
      oServiceListRequest
    );

    Promise.all([oServiceList]).then(([serviceList]) => {
      let services =
        serviceList && serviceList.data ? serviceList.data.data : [];

      let options = [];
      services.forEach((s) => {
        let optionsObj = {
          label: t(s.name),
          value: s.id,
        };
        options = [...options, optionsObj];
      });
      setserviceList(options);
    });
  }, [UUID, selectedUploadType]);

  const getMasterSourceData = (setMasterSourceList) => {
    API.get(URL.masterSource)
      .then((response) => {
        let masterSource =
          response.data && response.data.data ? response.data.data : [];
        let filterServiceMasterSourceList = masterSource.filter(
          (masterSourceList) =>
            masterSourceList.masterSource === selectedUploadType.label
        );
        let options = [];
        filterServiceMasterSourceList.length > 0 &&
          filterServiceMasterSourceList.forEach((s, idx) => {
            let optionsObj = {
              label: t(s.dataSource),
              value: s.masterSourceId,
            };
            options = [...options, optionsObj];
          });
        setMasterSourceList(options);
      })
      .catch((err) => {});
  };
  useEffect(() => {
    if (selectedUploadType.value == "survey" && selectedService) {
      getSectionsBySurveyId(selectedService);
    } else {
      setSectionList([]);
    }
  }, [selectedUploadType, selectedService]);

  const getSectionsBySurveyId = (selectedService) => {
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      surveyId: `${selectedService}`,
      type: "dashboard",
    };
    API.post(URL.getSectionBySurveyId, oRequest)
      .then((response) => {
        let masterSource =
          response.data && response.data.data ? response.data.data : [];
        // let filterServiceMasterSourceList = masterSource.filter(masterSourceList => masterSourceList.masterSource === selectedUploadType.label)
        let options = [];
        const allSections = [];
        masterSource.length > 0 &&
          masterSource.forEach((s, idx) => {
            allSections.push(`${s.id}`);
            let optionsObj = {
              label: t(s.name),
              value: s.id,
            };
            options = [...options, optionsObj];
          });
        let optionsObj2 = {
          label: t("All"),
          value: allSections,
        };
        options = [...options, optionsObj2];
        setSectionList(options);
      })
      .catch((err) => {
        setSectionList([]);
      });
  };
  return (
    <>
      <div className="tempdropdownwrapper">
        <div className="tempdropdownleftdiv">
          <DownloadTemplate
            sourceId={selectedService}
            uploadType={selectedUploadType}
            sectionId={selectedSection}
          />
        </div>
        <div className="tempdropdownrightdiv">
          <Form.Group>
            <div className="dropdownwrapper mr-2">
              <Select
                options={typeOfupload}
                value={
                  selectedUploadType != null
                    ? {
                        label: selectedUploadType.label,
                        value: selectedUploadType.value,
                      }
                    : typeOfupload[0]
                }
                getOptionLabel={(typeOfupload) => typeOfupload.label}
                getOptionValue={(typeOfupload) => typeOfupload.value}
                placeholder={<Dropdownloader />}
                onChange={(e) => setSelectedUploadType(e)}
              />
            </div>
          </Form.Group>
          <Dropdown list={serviceList} setSelectedValue={setSelectedService} />
          {selectedUploadType.value == "survey" ? (
            <Dropdown
              list={sectionList.length > 0 ? sectionList : []}
              setSelectedValue={setSelectedSection}
            />
          ) : (
            <></>
          )}
          <Dropdown
            list={masterSourceList.length > 0 ? masterSourceList : []}
            setSelectedValue={setSelectedMasterSource}
          />
        </div>
      </div>
      <Fileupload
        permittedfileExt={["txt", "xlsx"]}
        serviceId={selectedService}
        sourceId={selectedMasterSource}
        uploadType={selectedUploadType}
        sectionId={selectedSection}
      />
    </>
  );
}

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang ? selectedLang.languageId : 1,
    globalFilters: globalFilters,
  };
};

export default connect(mapStateToProps, null)(Uploadservice);

import React from 'react'
import Dropzone from "react-dropzone";
import { uploadUtils } from './Utils';
import { useTranslation } from 'react-i18next';
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import { successAlert, showErrorMessage, showAlert } from "../../../../components/core/errorhandling";
import { connect } from "react-redux";

function Fileupload({ UUID, languageId, serviceId, sourceId, uploadType, sectionId}) {
const integerSectionId =
  sectionId && sectionId.length > 0
    ? sectionId?.map((i) => Number(i))
    : parseInt(sectionId);
const [t] = useTranslation();
const onDrop = (files) => {
  const formData = new FormData();
  formData.append("file", files[0]);
  formData.append("communityId", UUID);
  formData.append("langaugeId", languageId);
  if (uploadType.value == "survey") {
    formData.append("surveyId", serviceId);
    formData.append("sectionId", integerSectionId);
  } else {
    formData.append("serviceId", serviceId);
  }
  formData.append("dataSourceId", sourceId);
  const config = {
    headers: {
      "content-type": "multipart/form-data",
    },
  };
  API.post(URL.bulkServiceNephawn, formData, config)
    .then(({ data }) => {
      if (data.status == 500) {
        showErrorMessage(t("Please upload your file in the correct format."));
      } else {
        successAlert(data.message, (willDelete) => {});
      }
    })
    .catch((e) => {
      showAlert();
    });
};
  return (
    <>
      <div className="dropzone">
        <Dropzone onDrop={onDrop} >
          {({ getRootProps, getInputProps }) => (
            <section>
              <div {...getRootProps()}>
                <input  {...getInputProps()} />
                <p className="dz-message">
                  {t('Drag & Drop or click here')}
                </p>
              </div>
            </section>
          )}
        </Dropzone>
      </div>
    </>
  )
}

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang ? selectedLang.languageId : 1,
    globalFilters: globalFilters,
  };
};

export default connect(mapStateToProps, null)(Fileupload);

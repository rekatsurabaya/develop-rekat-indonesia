import React, { useState } from "react";
import Dropzone from "react-dropzone";
import * as URL from "../../../services/urls";
import { connect } from "react-redux";
// import { activeNearme } from "../../actions";
import Loader from "../../../components/loaders/PdfLoader";
import _ from "lodash";
import { Trans, useTranslation } from "react-i18next";
import API from "../../../services";
// import FormDataAPI from '../../../services/formdata'
import {
  successAlert,
  showErrorMessage,
  showAlert,
} from "../../../components/core/errorhandling";
import { Button } from "reactstrap";

const UploadNearme = ({ UUID, gotoNeameList, languageId }) => {
  const [loading, setLoading] = useState(false);
  const [t] = useTranslation();

  // useEffect(() => {
  //   download()
  // }, [UUID]);

  const download = () => {
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
    };
    let oFileDownload = API.post(URL.downloadExcel, oRequest);
    Promise.all([oFileDownload])
      .then(([downloadurl]) => {
        let excelContent = downloadurl.data.data.responseObject.fileData;
        const fileBlob = new Blob([base64ToUint8Array(excelContent)], {
          type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        });

        let objectURL = URL.createObjectURL(fileBlob);
        const exportLinkElement = document.createElement("a");
        exportLinkElement.hidden = true;
        exportLinkElement.download =
          "Sample_Download_" + new Date().toLocaleString() + ".xlsx";
        exportLinkElement.href = objectURL;
        exportLinkElement.text = "downloading...";

        document.body.appendChild(exportLinkElement);
        exportLinkElement.click();

        URL.revokeObjectURL(objectURL);
        exportLinkElement.remove();
      })
      .catch((e) => {
        showAlert();
      });
  };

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

  const onDrop = (files) => {
    setLoading(true);
    const dataForm = new FormData();
    dataForm.append("nearmeFile", files[0]);
    dataForm.append("communityId", UUID);
    dataForm.append("langaugeId", languageId);
    API.post(URL.uploadExcel, dataForm, {
      headers: { "Content-Type": "multipart/form-data" },
    })
      .then(({ data }) => {
        if (data.status == 500) {
          showErrorMessage(t("Please upload your file in the correct format."));
        } else {
          successAlert(data.message, (willDelete) => {
            gotoNeameList();
          });
        }
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
        setLoading(false);
      });
  };
  return (
    <>
      <Loader isLoading={loading} />
      <div className="text-center card-footer">
        <Button color="primary" onClick={() => download()}>
          Download Sample File
        </Button>
      </div>
      <div className="dropzone">
        <Dropzone onDrop={onDrop}>
          {({ getRootProps, getInputProps }) => (
            <section>
              <div {...getRootProps()}>
                <input {...getInputProps()} />
                <p className="dz-message">
                  <Trans>Drag & Drop or click here</Trans>
                </p>
              </div>
            </section>
          )}
        </Dropzone>
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
  };
};

export default connect(mapStateToProps, null)(UploadNearme);

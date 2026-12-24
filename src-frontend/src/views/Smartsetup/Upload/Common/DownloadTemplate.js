import React, { useState } from "react";
import { Button } from "reactstrap/lib";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import { useSelector } from "react-redux";
import { showAlert } from "../../../../components/core/errorhandling";

function DownloadTemplate({ sourceId, uploadType, sectionId }) {
  const [loading, setLoading] = useState(true);

  const UUID = useSelector((state) =>
    state.communityData.communityId ? state.communityData.communityId : null
  );
  const languageId = useSelector((state) =>
    state.selectedLang.languageId ? state.selectedLang.languageId : null
  );

  const base64ToUint8Array = (string) => {
    let raw = window.atob(string);

    let rawLength = raw.length;

    let array = new Uint8Array(new ArrayBuffer(rawLength));

    for (var i = 0; i < rawLength; i += 1) {
      array[i] = raw.charCodeAt(i);
    }

    return array;
  };

  const downloadSampleFile = (flag = true) => {
    setLoading(true);
    const integerSectionId =
      sectionId && sectionId.length > 0
        ? sectionId?.map((i) => Number(i))
        : [sectionId];

    let oDownloadExcelRequest =
      uploadType.value == "service"
        ? { communityId: UUID, languageId: languageId, serviceId: sourceId }
        : {
            communityId: UUID,
            languageId: languageId,
            surveyId: sourceId,
            sectionIds: integerSectionId,
          };

    let oDownloadExcel = API.post(
      URL.downloadQuestionExcel,

      oDownloadExcelRequest
    );

    Promise.all([oDownloadExcel])

      .then(([serviceList]) => {
        let communitylinelistExcelContent = serviceList.data;

        const fileBlob = new Blob(
          [base64ToUint8Array(communitylinelistExcelContent)],

          {
            type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
          }
        );

        let name = "";

        if (flag) {
          name = "Sample_" + ".xlsx";
        } else {
          name = "Sample_" + new Date().toLocaleString() + ".xlsx";
        }

        let objectURL = URL.createObjectURL(fileBlob);

        const exportLinkElement = document.createElement("a");

        exportLinkElement.hidden = true;

        exportLinkElement.download = name;

        exportLinkElement.href = objectURL;

        exportLinkElement.text = "downloading...";

        document.body.appendChild(exportLinkElement);

        exportLinkElement.click();

        URL.revokeObjectURL(objectURL);

        exportLinkElement.remove();

        setLoading(false);
      })

      .catch((e) => {
        setLoading(false);

        showAlert();
      });
  };

  return (
    <>
      <div className="text-center">
        <Button
          color="primary"
          className="downloadbutton"
          onClick={downloadSampleFile}
        >
          Download Sample File
        </Button>
      </div>
    </>
  );
}

export default DownloadTemplate;

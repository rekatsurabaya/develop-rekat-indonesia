import React, { useState, useEffect, useRef } from "react";
import lsencryption from "../../services/lsencryption";
import jsPDF from "jspdf";
import * as htmlToImage from "html-to-image";
import API from "../../services";
import * as URL from "../../services/urls";
import {
  successAlert,
  showErrorMessage,
} from "../../components/core/errorhandling";

const onTextFieldChange = (
  setFormValue,
  formValue,
  keyName,
  e,
  qauterlyData
) => {
  let formDataObjectClone = formValue;
  formDataObjectClone[keyName] = e.target.value;
  let formValues = { ...formValue, ...formDataObjectClone };
  // saveFormData(formValues, qauterlyData)
  setFormValue(formValues);
};

const dropDownChange = (
  setFormValue,
  formValue,
  keyName,
  e,
  setSelectedQuater,
  qauterlyData
) => {
  if (qauterlyData.hasOwnProperty(e.value)) {
    setFormValue(qauterlyData[e.value]);
  } else {
    setFormValue({});
  }
  setSelectedQuater(e);
};

const saveFormData = (
  formData,
  qauterlyData,
  UUID,
  selectedQuater,
  currentDataId
) => {
  qauterlyData[selectedQuater.value] = formData;
  let payload;
  payload = {
    communityId: UUID,
    jsonObject: qauterlyData,
  };
  if (currentDataId > 0) {
    payload = {
      id: currentDataId,
      communityId: UUID,
      jsonObject: qauterlyData,
    };
  }
  if (
    qauterlyData[selectedQuater.value].hasOwnProperty("headercountry") &&
    qauterlyData[selectedQuater.value]?.headercountry != "" &&
    qauterlyData[selectedQuater.value].hasOwnProperty("headercountry2") &&
    qauterlyData[selectedQuater.value]?.headercountry2 != ""
  ) {
    API.post(URL.addEvaluationReport, payload).then((response) => {
      successAlert(response.data.message);
    });
  } else {
    showErrorMessage(
      "Some fields are mandatory.",
      "Please check all fields before downloading.",
      () => {
        //setisLoading(false);
      }
    );
  }
};

const retieveFormData = (UUID, setPulledData, setCurrentDataId) => {
  let payload = {
    communityId: UUID,
  };
  API.post(URL.getEvaluationReport, payload).then((response) => {
    setCurrentDataId(response?.data?.data[0]?.id || 0);
    setPulledData(response?.data?.data[0]?.jsonObject || {});
  });
};

const exportPDF = async (qauterlyData, formValue, selectedQuater, flag) => {
  if (
    formValue.hasOwnProperty("headercountry") &&
    formValue?.headercountry != "" &&
    formValue.hasOwnProperty("headercountry2") &&
    formValue?.headercountry2 != ""
  ) {
    const doc = new jsPDF("p", "px", "a4");
    let top = 15;
    const padding = 0;
    const el = document.getElementById("mereport");
    const imgData = await htmlToImage.toJpeg(el, {
      backgroundColor: "#FFFFFF",
      quality: 3,
    });

    const firstwhiteDiv = document.createElement("div");
    firstwhiteDiv.setAttribute("class", "whiteDiv");
    firstwhiteDiv.style.backgroundColor = "#FFFFFF"; // Use white color
    firstwhiteDiv.style.width = "500px"; // Adjust to your desired width
    firstwhiteDiv.style.height = "100px"; // Adjust to your desired height;
    document.body.appendChild(firstwhiteDiv);
    const firstwhiteDataUrl = await htmlToImage.toJpeg(firstwhiteDiv, {
      backgroundColor: "#FFFFFF",
      quality: 3,
    });

    let elHeight = el.offsetHeight;
    let elWidth = el.offsetWidth;
    const pageWidth = doc.internal.pageSize.getWidth();
    if (elWidth > pageWidth) {
      const ratio = pageWidth / elWidth;
      elHeight = elHeight * ratio - padding;
      elWidth = elWidth * ratio - padding;
    }
    const pageHeight = doc.internal.pageSize.getHeight();
    // if (top + elHeight > pageHeight) {
    //   top = 20;
    // }
    // doc.addPage();
    doc.addImage(imgData, "JPEG", padding, top, elWidth, elHeight, `image`);
    doc.addImage(firstwhiteDataUrl, "JPEG", 0, 610, elWidth, 35, `image+3`);
    top += elHeight;
    let heightLeft = elHeight - pageHeight;
    let calCulatedHeight;
    let testHight = 0;
    let repeatedHeight = 0;
    while (heightLeft >= 0) {
      testHight += pageHeight;
      repeatedHeight += 70;
      let maniPulatedHeight = testHight - repeatedHeight; //
      calCulatedHeight = elHeight - testHight;
      const whiteDiv = document.createElement("div");
      whiteDiv.setAttribute("class", "whiteDiv");
      whiteDiv.style.backgroundColor = "#ffffff"; // Use white color
      whiteDiv.style.width = "500px"; // Adjust to your desired width
      whiteDiv.style.height = "200px"; // Adjust to your desired height;
      // let position = heightLeft - elHeight;
      doc.addPage();
      document.body.appendChild(whiteDiv);
      const whiteDataUrl = await htmlToImage.toJpeg(whiteDiv, {
        backgroundColor: "#FFFFFF",
        quality: 3,
      });
      // Add the white space to the PDF using doc.addImage
      doc.addImage(
        imgData,
        "JPEG",
        0,
        -maniPulatedHeight,
        elWidth,
        elHeight,
        `image${""}`
      );
      doc.addImage(
        whiteDataUrl,
        "JPEG",
        0,
        0,
        elWidth,
        20,
        `image${Math.random()}`
      );
      doc.addImage(whiteDataUrl, "JPEG", 0, 610, elWidth, 35, `image+1`); // Adjust the coordinates and size as
      heightLeft -= pageHeight - 100;
    }
    doc.save(`Mereports.pdf`);
    let whiteDivArr = document.querySelectorAll(".whiteDiv");
    whiteDivArr.forEach((item) => {
      item.remove();
    });
    flag(false);
  } else {
    showErrorMessage(
      "Some fields are mandatory.",
      "Please check all fields before downloading.",
      () => {
        //setisLoading(false);
      }
    );
    flag(false);
  }
};

const getResultSectionDefaultValue = (
  formValue,
  setFormValue,
  UUID,
  languageId,
  roleId
) => {
  const totalReports = (obj) => {
    return Object.values(obj).reduce((a, b) => a + b, 0);
  };
  const payload = {
    communityId: UUID,
    languageId: languageId, //languageId,
    locationFilters: {},
    roleId: roleId,
    isDefaultFilters: true,
  };
  API.post(URL.getCumulativeAndMonthWise, payload).then((response) => {
    let {
      numberOfApplicantAndGuestUsers,
      totalCaseRaisedIndicatorWise,
      totalCaseResolvedIndicatorWise,
    } = response.data.data.getPDFDataByCommunityIdData.overviewStats;
    let defaultValueobj = {
      resultSection1: numberOfApplicantAndGuestUsers,
      resultSection2: totalReports(totalCaseRaisedIndicatorWise),
      resultSection4: totalReports(totalCaseResolvedIndicatorWise),
    };

    let formValues = { ...formValue, ...defaultValueobj };
    setFormValue(formValues);
  });
};

const getBrandingDetails = (UUID, setBrandingDetails) => {
  let payload = {
    id: UUID,
  };
  API.post(URL.getCommunityAndBranding, payload).then((response) => {
    setBrandingDetails(response.data.data);
  });
};

export const MeReportUtil = {
  onTextFieldChange: onTextFieldChange,
  saveFormData: saveFormData,
  exportPDF: exportPDF,
  retieveFormData: retieveFormData,
  getResultSectionDefaultValue: getResultSectionDefaultValue,
  dropDownChange: dropDownChange,
  getBrandingDetails: getBrandingDetails,
};

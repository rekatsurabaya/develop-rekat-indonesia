import jsPDF from "jspdf";
import * as htmlToImage from "html-to-image";
import domToPdf from "dom-to-pdf";
import { logError } from "../helper/auth";
import { useSelector } from "react-redux";
import domToImage from "dom-to-image";

// const downloadAsPdfWithFilter = async (flag) => {
//   const topThreeChart = document.getElementById("chartContainer");
//   const ele1 = document.getElementById("headerselectionmaindiv");
//   const ele2 = document.getElementById("resetFilterButton");
//   const ele3 = document.getElementById("countryBanner");
//   const ele4 = document.getElementById("redfooterdivbg");
//   const ele5 = document.querySelector(".cumulativeheader");

//   ele1.classList.add("hide");
//   ele2.classList.add("hide");
//   ele3.classList.remove("hide");
//   ele4.classList.add("hide");
//   ele5.classList.add("cumulative-title");
//   // map.classList.add("hide");

//   var doc = new jsPDF("p", "mm", "a4");

//   var imgWidth = 210;
//   var pageHeight = 320;
//   let input1 = document.getElementById("sectionOneAll");
//   htmlToImage
//     .toPng(input1)
//     .then(function (dataUrl) {
//       var imgHeight = (input1.offsetHeight * imgWidth) / input1.offsetWidth;
//       var heightLeft = imgHeight;
//       let position = 5;
//       doc.addImage(dataUrl, "PNG", 0, position, imgWidth, imgHeight);
//       heightLeft -= pageHeight;
//       while (heightLeft >= 0) {
//         position = heightLeft - imgHeight;
//         doc.addPage();
//         doc.addImage(dataUrl, "PNG", 0, position, imgWidth, imgHeight);
//         heightLeft -= pageHeight;
//       }

//       doc.addPage();
//     })
//     .then(() => {
//       var imgWidth = 210;
//       var pageHeight = 320;

//       let input2 = document.getElementById("sectionTwoAll");
//       htmlToImage
//         .toPng(input2)
//         .then(function (dataUrl) {
//           var imgHeight = (input2.offsetHeight * imgWidth) / input2.offsetWidth;
//           var heightLeft = imgHeight;
//           let position = 5;
//           doc.addImage(dataUrl, "PNG", 0, position, imgWidth, imgHeight - 20);
//           heightLeft -= pageHeight;
//           while (heightLeft >= 0) {
//             position = heightLeft - imgHeight;
//             doc.addPage();
//             doc.addImage(dataUrl, "PNG", 0, position, imgWidth, imgHeight);
//             heightLeft -= pageHeight;
//           }

//           doc.addPage();
//           // doc.save("DownloadPDF.pdf")
//         })
//         .then(() => {
//           var imgWidth = 210;
//           var pageHeight = 320;

//           let input3 = document.getElementById("pdfSectionSeven");
//           htmlToImage
//             .toPng(input3)
//             .then(function (dataUrl) {
//               var imgHeight =
//                 (input3.offsetHeight * imgWidth) / input3.offsetWidth;
//               var heightLeft = imgHeight;
//               let position = 5;
//               doc.addImage(dataUrl, "PNG", 0, position, imgWidth, imgHeight);
//               heightLeft -= pageHeight;
//               while (heightLeft >= 0) {
//                 position = heightLeft - imgHeight;
//                 doc.addPage();
//                 doc.addImage(dataUrl, "PNG", 0, position, imgWidth, imgHeight);
//                 heightLeft -= pageHeight;
//               }

//               doc.addPage();
//               // doc.save("DownloadPDF.pdf")
//             })
//             .then(() => {
//               var imgWidth = 210;
//               var pageHeight = 320;
//               let input4 = document.getElementById("pdfSectionFive");
//               htmlToImage
//                 .toPng(input4)
//                 .then(function (dataUrl) {
//                   var imgHeight =
//                     (input4.offsetHeight * imgWidth) / input4.offsetWidth;
//                   var heightLeft = imgHeight;
//                   let position = 5;
//                   doc.addImage(
//                     dataUrl,
//                     "PNG",
//                     0,
//                     position,
//                     imgWidth,
//                     imgHeight
//                   );
//                   heightLeft -= pageHeight;
//                   while (heightLeft >= 0) {
//                     position = heightLeft - imgHeight;
//                     doc.addPage();
//                     doc.addImage(
//                       dataUrl,
//                       "PNG",
//                       0,
//                       position,
//                       imgWidth,
//                       imgHeight
//                     );
//                     heightLeft -= pageHeight;
//                   }

//                   doc.addPage();
//                 })
//                 .then(() => {
//                   var imgWidth = 210;
//                   var pageHeight = 320;

//                   let input5 = document.getElementById("pdfSectionSix");
//                   htmlToImage.toPng(input5).then(function (dataUrl) {
//                     var imgHeight =
//                       (input5.offsetHeight * imgWidth) / input5.offsetWidth;
//                     var heightLeft = imgHeight;
//                     let position = 5;
//                     doc.addImage(
//                       dataUrl,
//                       "PNG",
//                       0,
//                       position,
//                       imgWidth,
//                       imgHeight
//                     );
//                     heightLeft -= pageHeight;

//                     while (heightLeft >= 0) {
//                       //console.log("function called inside");
//                       position = heightLeft - imgHeight;
//                       doc.addPage();
//                       doc.addImage(
//                         dataUrl,
//                         "PNG",
//                         0,
//                         position,
//                         imgWidth,
//                         imgHeight - 20
//                       );
//                       heightLeft -= pageHeight;
//                     }
//                     let d = new Date();
//                     doc.save(`CLM_Dashboard.pdf`);
//                     ele1.classList.remove("hide");
//                     ele2.classList.remove("hide");
//                     ele3.classList.add("hide");
//                     ele5.classList.remove("cumulative-title");
//                     topThreeChart.classList.add("col-6");
//                     topThreeChart.classList.add("col-xl-6");
//                     flag(false);
//                   });
//                 });
//             });
//         })
//         .catch((err) => {
//           topThreeChart.classList.add("col-6");
//           topThreeChart.classList.add("col-xl-6");
//           const errorObj = {
//             component: "headerUtils",
//             method: "downloadAsPdfWithFilter",
//             error: err,
//           };
//           logError(errorObj);
//         });
//     });
// };

const handleDownloadPdf = (flag) => {
  const indicDivEle = document.querySelectorAll(".indicdiv");
  indicDivEle.forEach((item) => {
    item.classList.add("indicdivmargintop");
  });
  const ele1 = document.getElementById("headerselectionmaindiv");
  const ele2 = document.getElementById("resetFilterButton");
  const ele21 = document.getElementById("applyFilterButton");
  const ele3 = document.getElementById("countryBanner");
  const ele4 = document.getElementById("redfooterdivbg");
  const ele5 = document.querySelector(".cumulativeheader");
  // const ele6 = document.querySelector('.headersection')
  const ele6 = document.querySelector(".showTitlelabel");
  const ele7 = document.querySelector(".showTitlepercent");
  const ele8 = document.querySelector(".disclaimerdiv");

  ele1.classList.add("hide");
  if (typeof ele2 != "undefined" && ele2 != null) {
    ele2.classList.add("hide");
  }

  if (typeof ele21 != "undefined" && ele21 != null) {
    ele21.classList.add("hide");
  }
  ele3.classList.remove("hide");
  ele4.classList.add("hide");
  ele5.classList.add("cumulative-title");
  if (typeof ele6 != "undefined" && ele6 != null) {
    ele6.classList.remove("gendertitle");
  }
  if (typeof ele7 != "undefined" && ele7 != null) {
    ele7.classList.remove("gendertitle");
  }

  if (typeof ele8 != "undefined" && ele8 != null) {
  }

  // ele6.classList.add('.additionalWidth')
  try {
    var element = document.getElementById("nationalpdfmaindiv");
    var options = {
      filename: "CLM_Dashboard.pdf",
      //overrideWidth: 1180, //Use This
    };
    domToPdf(element, options, function (pdf) {
      flag(false);
    });
    ele1.classList.remove("hide");
    if (typeof ele2 != "undefined" && ele2 != null) {
      ele2.classList.remove("hide");
    }

    if (typeof ele21 != "undefined" && ele21 != null) {
      ele21.classList.remove("hide");
    }

    ele3.classList.add("hide");
    ele5.classList.remove("cumulative-title");
    ele6.classList.add("gendertitle");
    ele7.classList.add("gendertitle");
    if (typeof ele8 != "undefined" && ele8 != null) {
      ele8.classList.remove("hide");
    }
    indicDivEle.forEach((item) => {
      item.classList.remove("indicdivmargintop");
    });
  } catch (err) {
    const errorObj = {
      component: "headerUtils",
      method: "handleDownloadPdf",
      error: err,
    };
    logError(errorObj);
  }
};

const exportMultipleChartsToPdf = async (flag) => {
  const ele1 = document.getElementById("headerselectionmaindiv");
  const ele2 = document.getElementById("resetFilterButton");
  const ele21 = document.getElementById("applyFilterButton");
  const ele3 = document.getElementById("countryBanner");
  const ele4 = document.getElementById("redfooterdivbg");
  const ele5 = document.querySelector(".cumulativeheader");
  // const ele6 = document.querySelector('.headersection')
  const ele6 = document.querySelector(".showTitlelabel");
  const ele7 = document.querySelector(".showTitlepercent");
  const ele8 = document.querySelector(".disclaimerdiv");
  const ele9 = document.querySelectorAll(".chartCategory");
  ele9.forEach((item) => {
    item.classList.add("wd-30per");
  });

  // const ele9 = document.querySelector(".chartswitchlink")

  ele1.classList.add("hide");
  if (typeof ele2 != "undefined" && ele2 != null) {
    ele2.classList.add("hide");
  }

  if (typeof ele21 != "undefined" && ele21 != null) {
    ele21.classList.add("hide");
  }
  ele3.classList.remove("hide");
  ele4.classList.add("hide");
  ele5.classList.add("cumulative-title");
  if (typeof ele6 != "undefined" && ele6 != null) {
    ele6.classList.remove("gendertitle");
  }
  if (typeof ele7 != "undefined" && ele7 != null) {
    ele7.classList.remove("gendertitle");
  }

  if (typeof ele8 != "undefined" && ele8 != null) {
    ele8.classList.add("hide");
  }

  const doc = new jsPDF("p", "pt", "a4"); // (1)
  // var doc = new jsPDF("p", "mm", "a4");

  const elements = [
    "sectionOneAll",
    "pdfSectionTwo",
    "pdfSectionThree",
    "pdfSectionFour",
    "pdfSectionFive",
    "pdfSectionSix",
  ];

  await creatPdf({ doc, elements }); // (3-5)

  doc.save(`CLM_Dashboard.pdf`);

  for (let i = 0; i < elements.length; i++) {
    const el = document.getElementById(elements[i]);
    el.style.backgroundColor = "#f3f3f3";
  }

  ele1.classList.remove("hide");
  if (typeof ele2 != "undefined" && ele2 != null) {
    ele2.classList.remove("hide");
  }

  if (typeof ele21 != "undefined" && ele21 != null) {
    ele21.classList.remove("hide");
  }

  ele3.classList.add("hide");
  ele4.classList.remove("hide");
  ele5.classList.remove("cumulative-title");

  if (typeof ele6 != "undefined" && ele6 != null) {
    ele6.classList.add("gendertitle");
  }

  if (typeof ele7 != "undefined" && ele7 != null) {
    ele7.classList.add("gendertitle");
  }

  if (typeof ele8 != "undefined" && ele8 != null) {
    ele8.classList.remove("hide");
  }
  ele9.forEach((item) => {
    item.classList.remove("wd-30per");
  });

  flag(false); // (6)
};

async function creatPdf({ doc, elements }) {
  let top = 15;
  const padding = 0;
  let margin = "20";
  // const urls = localStorage.getItem("stringDataUrl")
  let dataUrlArr = [];

  // const firstEle = document.getElementById("sectionOneAll");
  // let firstPage = await htmlToImage.toJpeg(firstEle, {backgroundColor: '#FFFFFF', quality: 3});

  // dataUrlArr.unshift(firstPage)
  let retArray = [...elements];
  const sectionIds = [
    "sectionOneAll",
    "pdfSectionTwo",
    "pdfSectionThree",
    "pdfSectionFour",
    "pdfSectionFive",
    "pdfSectionSix",
  ];
  for (let i = 0; i < retArray.length; i++) {
    const el = document.getElementById(sectionIds[i]);
    el.style.backgroundColor = "White";
    // el.style.backgroundColor = "White"
    let imgData;
    if (sectionIds[i] == "sectionOneAll") {
      imgData = await htmlToImage.toJpeg(el, {
        backgroundColor: "#FFFFFF",
        quality: 3,
      });
    } else {
      imgData = await domToImage.toJpeg(el, {
        backgroundColor: "#FFFFFF",
        quality: 3,
      });
    }

    // let imgData = retArray[i]
    let elHeight = el.offsetHeight;
    let elWidth = 1159; // hardcoding this value to get perfect preview for screen width 100%
    const pageWidth = doc.internal.pageSize.getWidth();
    if (elWidth > pageWidth) {
      const ratio = pageWidth / elWidth;
      elHeight = elHeight * ratio - padding;
      elWidth = elWidth * ratio - padding;
    }
    const pageHeight = doc.internal.pageSize.getHeight();
    if (i !== 0) {
      // if (top + elHeight > pageHeight)  this condition is commented to keep each section on different page
      doc.addPage();
      top = sectionIds[i] == "pdfSectionSix" ? 3 : 20;
    }
    doc.addImage(imgData, "JPEG", padding, top, elWidth, elHeight, `image${i}`);
    top += elHeight;
    let heightLeft = elHeight - pageHeight;
    let calCulatedHeight;
    let testHight = 0;
    let repeatedHeight = 0;
    if (sectionIds[i] != "pdfSectionSix") {
      while (heightLeft >= 0) {
        testHight += pageHeight;
        repeatedHeight += 70;
        let maniPulatedHeight = testHight - repeatedHeight; //
        calCulatedHeight = elHeight - testHight;
        const whiteDiv = document.createElement("div");
        whiteDiv.style.backgroundColor = "#FFFFFF"; // Use white color
        whiteDiv.style.width = "200px"; // Adjust to your desired width
        whiteDiv.style.height = "100px"; // Adjust to your desired height
        // let position = heightLeft - elHeight;
        doc.addPage();
        document.body.appendChild(whiteDiv);
        const whiteDataUrl = await domToImage.toJpeg(
          whiteDiv,
          "JPEG",
          0,
          40,
          elWidth,
          elHeight,
          `image${i}`
        );
        // Add the white space to the PDF using doc.addImage

        doc.addImage(
          imgData,
          "JPEG",
          0,
          -maniPulatedHeight,
          elWidth,
          elHeight,
          `image${i}`
        );
        doc.addImage(whiteDataUrl, "JPEG", 0, 0, elWidth, 15, `image`); // Adjust the coordinates and size as
        heightLeft -= pageHeight - 100;
        // elHeight = elHeight - pageHeight
      }
    }
  }
}

const downloadSurveyPDF = async (flag) => {
  const doc = new jsPDF("p", "px", "a4"); // (1)
  // var doc = new jsPDF("p", "mm", "a4");
  const ele1 = document.getElementById("headerselectionmaindiv");
  const ele2 = document.getElementById("resetFilterButton");
  const ele21 = document.getElementById("applyFilterButton");
  const ele3 = document.getElementById("countryBanner");
  const ele4 = document.getElementById("reportName");
  const ele5 = document.getElementById("reportId");
  const ele6 = document.querySelectorAll("surveyHeader");
  const surveyHeader = document.getElementById("surveyheading");
  const navTabHeader = document.getElementById("navigationTab");
  const headerText = document.getElementById("surveyheadingText");

  ele1.classList.add("hide");
  if (typeof ele2 != "undefined" && ele2 != null) {
    ele2.classList.add("hide");
  }
  if (typeof ele21 != "undefined" && ele21 != null) {
    ele21.classList.add("hide");
  }
  ele3.classList.remove("hide");
  ele3.style.justifyContent = "center";
  ele4.style.width = "100%";
  ele5.style.width = "100%";
  navTabHeader.classList.add("hide");
  surveyHeader.classList.remove("hide");
  surveyHeader.style.backgroundColor = "#fff";
  headerText.style.width = "100%";

  // ele6.style.padding-right = "15px";

  const elements = JSON.parse(localStorage.getItem("surveyIndicatorKeys"));
  for (let i = 0; i < elements.length; i++) {
    let el = document.getElementById(elements[i]);
    el.style.backgroundColor = "#ffffff";
  }
  let mainEle = document.querySelector(".main");
  let navTab = document.getElementById("navigationTab");
  navTab.style.backgroundColor = "#ffffff";
  mainEle.style.backgroundColor = "#fff";

  const surveyKeys = JSON.parse(localStorage.getItem("sectionNameKeys"));
  for (let i = 0; i < surveyKeys.length; i++) {
    let el = document.getElementById(surveyKeys[i]);
    el.style.marginRight = "15px";
  }

  await creatSurveyPdf({ doc, elements }); // (3-5)

  doc.save(`survey_indicator.pdf`);
  navTab.style = null;
  mainEle.style.backgroundColor = "#f3f3f3";
  ele1.classList.remove("hide");
  for (let i = 0; i < elements.length; i++) {
    let el = document.getElementById(elements[i]);
    el.style = null;
  }

  for (let i = 0; i < surveyKeys.length; i++) {
    let el = document.getElementById(surveyKeys[i]);
    el.style = null;
  }

  if (typeof ele2 != "undefined" && ele2 != null) {
    ele2.classList.remove("hide");
  }

  if (typeof ele21 != "undefined" && ele21 != null) {
    ele21.classList.remove("hide");
  }
  ele3.style = null;
  ele3.classList.add("hide");
  ele4.style = null;
  ele5.style = null;
  navTabHeader.classList.remove("hide");
  surveyHeader.classList.add("hide");

  flag(false);
};

async function creatSurveyPdf({ doc, elements }) {
  let top = 70;
  const margin = 6; // Set your desired margin value here
  let retArray = [...elements];
  for (let i = 0; i < retArray.length; i++) {
    const el = document.getElementById(retArray[i]);
    // ... (existing code)

    let elHeight = el.offsetHeight;
    let elWidth = 1159; // hardcoding this value to get perfect preview for screen width 100%
    const pageWidth = doc.internal.pageSize.getWidth();
    let imgData = await domToImage.toJpeg(el, {
      backgroundColor: "#FFFFFF",
      quality: 3,
    });

    if (elWidth > pageWidth) {
      const ratio = pageWidth / elWidth;
      elHeight = elHeight * ratio - margin;
      elWidth = elWidth * ratio;
    }
    if (i != 0) {
      doc.addPage();
    }

    if (i == 0) {
      // ... (existing code)
      const headerEle = document.getElementById("surveyheading");
      const countryLabel = document.getElementById("countryBanner");
      const headerUrl = await domToImage.toJpeg(
        headerEle,
        "JPEG",
        10,
        40,
        elWidth + 10,
        elHeight + 10,
        `image${i}`
      );
      const countryLabelUrl = await domToImage.toJpeg(
        countryLabel,
        "JPEG",
        10,
        40,
        500,
        elHeight,
        `image${Math.random()}`
      );
      doc.addImage(
        imgData,
        "JPEG",
        margin,
        top + margin,
        elWidth,
        elHeight,
        `image${i}`
      );
      doc.addImage(headerUrl, "JPEG", 0, 50, elWidth, 20, `image`);
      doc.addImage(
        countryLabelUrl,
        "JPEG",
        0,
        10,
        elWidth,
        35,
        `image${Math.random()}`
      );
    } else {
      doc.addImage(
        imgData,
        "JPEG",
        margin,
        top + margin,
        elWidth,
        elHeight,
        `image${i}`
      );
    }
  }
}

export const headerUtils = {
  downloadAsPdfWithFilter: exportMultipleChartsToPdf,
  downloadSurveyPDF: downloadSurveyPDF,
};

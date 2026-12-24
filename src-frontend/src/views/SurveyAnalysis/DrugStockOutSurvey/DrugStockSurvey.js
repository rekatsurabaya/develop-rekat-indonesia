import React, { useEffect, useState } from "react";
import "./DrugStockSurvey.css";
import API from "../../../services";
import * as URL from "../../../services/urls";
import { showAlert } from "../../../components/core/errorhandling";
import { useTranslation } from "react-i18next";
import { DashboardOverviewPageUtils } from "../../Dashboard/Utils/DashboardOverviewPageUtils";
import { useSelector } from "react-redux";
import topLeftIcon from "../SurveyAnalysisMedia/TopLeftIcon.png";
import topRightIcon from "../SurveyAnalysisMedia/TopRightIcon.png";
import { colConfig, thematicPieConfig } from "../ChartConfig";
import SurveyAnalysisLoader from "../SurveyAnalysisLoader";
import SurveyAnalysisChart from "../SurveyAnalysisChart";

function DrugStockSurvey() {
  const UUID = useSelector((state) =>
    state.communityData.communityId ? state.communityData.communityId : null
  );
  const languageId = useSelector((state) =>
    state.selectedLang.languageId ? state.selectedLang.languageId : null
  );
  const [partnerLogo, setPartnerLogo] = useState("");
  const [countryEmblem, setCountryEmblem] = useState("");
  const [name, setName] = useState("");
  const [masterData, setMasterData] = useState({});
  const [loading, setLoading] = useState(false);
  const [complexIdentiFire, setcomplexIdentiFire] = useState({});
  const [typeofTB, setTypeOfTB] = useState({});
  const [typeofTest, setTypeofTest] = useState({});

  const [t] = useTranslation();

  useEffect(() => {
    getFlag();
    loadSurveys();
    // getChartDetails();
  }, []);

  const loadSurveys = () => {
    let oRequest = {
      communityId: UUID,
      languageId: 1,
      type: "dashboard",
    };
    API.post(URL.getSurveyByCommunityId, oRequest).then(({ data }) => {
      // let aSurveys = data.data ? data.data : [];
      let activeSurveys = data.data.map((ele) => {
        if (ele.categoryName == "Drug Stock" && ele.isActive == true) {
          getChartDetails(ele.id);
        }
      });
    });
  };

  const getFlag = () => {
    let oRequest = {
      id: UUID,
      isDefaultFilters: true,
    };
    let flagDetails = DashboardOverviewPageUtils.getApiResponseInLocalStorage(
      URL.getCommunityAndBranding
    )
      ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getCommunityAndBranding
        )
      : API.post(URL.getCommunityAndBranding, oRequest);

    Promise.all([flagDetails])
      .then(([communityDetails]) => {
        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getCommunityAndBranding
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getCommunityAndBranding,
            communityDetails,
            oRequest
          );

        let oData = communityDetails.data.data,
          { communityBranding } = oData;
        if (communityBranding) {
          let aBrandingDetails = communityBranding.brandingDetails;
          setPartnerLogo(aBrandingDetails[3] ? aBrandingDetails[3].icon : "");
          setCountryEmblem(aBrandingDetails[5] ? aBrandingDetails[5].icon : "");
          setName(oData.name);
        }
      })
      .catch(() => {
        showAlert();
      });
  };

  const getChartDetails = (surveyId) => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      surveyId: surveyId,
    };
    let chartDetails = DashboardOverviewPageUtils.getApiResponseInLocalStorage(
      URL.getAvailabilityofTBDrugs
    )
      ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getAvailabilityofTBDrugs
        )
      : API.post(URL.getAvailabilityofTBDrugs, oRequest);

    Promise.all([chartDetails])
      .then(([chartData]) => {
        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getAvailabilityofTBDrugs
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getAvailabilityofTBDrugs,
            chartData,
            oRequest
          );

        let oData = chartData.data.data;
        setMasterData(oData);
        setcomplexIdentiFire(oData.complexIdentifierCounts);
        setTypeOfTB(oData.complexIdentifierCounts["Types of TB"]);
        setTypeofTest(oData.complexIdentifierCounts["Types of Test"]);
        setLoading(false);
      })
      .catch(() => {
        setLoading(false);
        showAlert();
      });
  };

  const getSum = (data) => {
    let totalCount;
    return (totalCount = Object.values(data).reduce(
      (t, value) => t + value,
      0
    ));
  };

  const getDrugShortagePercent = (data) => {
    let percentCount;
    let getSumCount = getSum(data.identifierCount);
    if (getSumCount != 0) {
      percentCount = Math.round(
        (getSum(data.identifierCount) / data.distinctUserCount) * 100
      );
      return isNaN(percentCount) ? "(0%)" : `(${percentCount}%)`;
    } else {
      return "(0%)";
    }
  };

  return (
    <div className="drugeSurveyWrapper">
      <div className="headingSection">
        <div className="countryImg col-2">
          <img src={countryEmblem} alt="countryFlag" className="w-100px" />
        </div>
        <div className="headingText col-8">
          {`${name.toUpperCase()} SURVEY ANALYSIS OF AVAILABILITY OF TUBERCULOSIS DRUGS`}
        </div>
        <div className="partnerImg col-2">
          <img src={partnerLogo} alt="partnerlogo" className="w-150px" />
        </div>
      </div>
      <div className="topIndicator">
        <div className="rightContainer col-6">
          <div className="shortageCount">
            <div className="col-2 peopleIcon">
              <img src={topLeftIcon} />
            </div>
            <div className="col-3 peopleCount">
              <p>{masterData.distinctUserCount}</p>
            </div>
            <div className="col-7 peopleText">
              <p>No of people taking Survey</p>
            </div>
          </div>
          <div></div>
        </div>
        <div className="rightContainer col-6">
          <div className="shortageCount">
            <div className="col-1 peopleIcon">
              <img src={topRightIcon} />
            </div>
            <div className="col-3 peopleCount">
              {masterData && masterData.identifierCount
                ? getSum(masterData.identifierCount)
                : ""}
            </div>
            <div className="col-8 peopleText">
              No of people reporting Drug Shortage
            </div>
          </div>
          <div className="shortagePercent">
            <div className="col-9 percentTab">
              {masterData &&
              masterData.identifierCount &&
              masterData.distinctUserCount
                ? getDrugShortagePercent(masterData)
                : ""}
            </div>
          </div>
        </div>
      </div>

      <div className="disag_section">
        <div className="col-6">
          {!loading ? (
            typeofTB && Object.keys(typeofTB).length > 0 ? (
              <SurveyAnalysisChart
                options={colConfig(
                  typeofTB,
                  "Disaggregation by Type of TB",
                  "column",
                  "80%",
                  "number"
                )}
              />
            ) : (
              <SurveyAnalysisChart
                options={colConfig(
                  [],
                  "Disaggregation by Type of TB",
                  "column",
                  "80%",
                  "number"
                )}
              />
            )
          ) : (
            <SurveyAnalysisLoader />
          )}
        </div>

        <div className="col-6">
          {!loading ? (
            typeofTest && Object.keys(typeofTest).length > 0 ? (
              <SurveyAnalysisChart
                options={colConfig(
                  typeofTest,
                  "Disaggregation of Diagnosis methods",
                  "column",
                  "80%",
                  "number"
                )}
              />
            ) : (
              <SurveyAnalysisChart
                options={colConfig(
                  [],
                  "Disaggregation of Diagnosis methods",
                  "column",
                  "80%",
                  "number"
                )}
              />
            )
          ) : (
            <SurveyAnalysisLoader />
          )}
        </div>
      </div>

      <div className="disag_section">
        <div className="col-6">
          {!loading ? (
            masterData && masterData.provinceCount ? (
              <SurveyAnalysisChart
                options={thematicPieConfig(
                  masterData?.provinceCount,
                  "Top 3 Provinces reporting the Drug Stockout",
                  "pie",
                  "top"
                )}
              />
            ) : (
              <SurveyAnalysisChart
                options={thematicPieConfig(
                  [],
                  "Top 3 Provinces reporting the Drug Stockout",
                  "pie",
                  "top"
                )}
              />
            )
          ) : (
            <SurveyAnalysisLoader />
          )}
        </div>
        <div className="col-6 top_three_chart">
          <div>
            {!loading ? (
              masterData && masterData?.districtCount ? (
                <SurveyAnalysisChart
                  options={colConfig(
                    masterData?.districtCount,
                    "Top 3 districts reporting Drug stockout",
                    "bar",
                    "43%",
                    "percent"
                  )}
                />
              ) : (
                <SurveyAnalysisChart
                  options={colConfig(
                    [],
                    "Top 3 districts reporting Drug stockout",
                    "bar",
                    "43%",
                    "percent"
                  )}
                />
              )
            ) : (
              <SurveyAnalysisLoader />
            )}

            {!loading ? (
              masterData && masterData?.healthFacilityCount ? (
                <SurveyAnalysisChart
                  options={colConfig(
                    masterData?.healthFacilityCount,
                    "Top 3 health Facilities reporting Drug Stockout",
                    "bar",
                    "43%",
                    "percent"
                  )}
                />
              ) : (
                <SurveyAnalysisChart
                  options={colConfig(
                    [],
                    "Top 3 health Facilities reporting Drug Stockout",
                    "bar",
                    "43%",
                    "percent"
                  )}
                />
              )
            ) : (
              <SurveyAnalysisLoader />
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

export default DrugStockSurvey;

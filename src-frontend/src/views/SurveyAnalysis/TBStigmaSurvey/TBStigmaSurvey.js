import React, { useEffect, useState } from "react";
import "./TBStigma.css";
import API from "../../../services";
import * as URL from "../../../services/urls";
import { showAlert } from "../../../components/core/errorhandling";
import { useTranslation } from "react-i18next";
import { DashboardOverviewPageUtils } from "../../Dashboard/Utils/DashboardOverviewPageUtils";
import { useSelector } from "react-redux";
import topLeftIcon from "../SurveyAnalysisMedia/TopLeftIcon.png";
import topRightIcon from "../SurveyAnalysisMedia/TopRightIcon.png";
import { colConfig, PieConfig, thematicPieConfig } from "../ChartConfig";
import SurveyAnalysisLoader from "../SurveyAnalysisLoader";
import SurveyAnalysisChart from "../SurveyAnalysisChart";

function TBStigmaSurvey() {
  const UUID = useSelector((state) =>
    state.communityData.communityId ? state.communityData.communityId : null
  );
  const languageId = useSelector((state) =>
    state.selectedLang.languageId ? state.selectedLang.languageId : null
  );

  useEffect(() => {
    loadSurveys();
    // getChartDetails();
  }, []);

  const [counters, setCounters] = useState(0);
  const [masterData, setMasterData] = useState({});
  const [loading, setLoading] = useState(false);
  const [t] = useTranslation();

  const loadSurveys = () => {
    let oRequest = {
      communityId: UUID,
      languageId: 1,
      type: "dashboard",
    };
    API.post(URL.getSurveyByCommunityId, oRequest).then(({ data }) => {
      // let aSurveys = data.data ? data.data : [];
      let activeSurveys = data.data.map((ele) => {
        if (ele.categoryName == "TB Stigma" && ele.isActive == true) {
          getChartDetails(ele.id);
        }
      });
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
      URL.getNewIndicatorsForStigmaSurvey
    )
      ? DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getNewIndicatorsForStigmaSurvey
        )
      : API.post(URL.getNewIndicatorsForStigmaSurvey, oRequest);

    Promise.all([chartDetails])
      .then(([chartData]) => {
        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getNewIndicatorsForStigmaSurvey
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getNewIndicatorsForStigmaSurvey,
            chartData,
            oRequest
          );

        let oData = chartData.data.data;
        console.log("oData>>>", oData);
        setCounters(oData.distinctUserCount);
        setMasterData(oData.identifierOptionCount);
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

  const getPercent = (count) => {
    let percenTage = Math.round((count / 2) * 100);
    return isNaN(percenTage) ? "0%" : `${percenTage}%`;
  };

  return (
    <div className="drugeSurveyWrapper">
      <div className="headingSection">
        <div className="headingTextTop col-12">
          {t(`Global Surveys - TB Stigma - Survey Analytics`)}
        </div>
        <div className="headingText col-12">{t(`ANALYSIS OF TB STIGMA`)}</div>
      </div>
      <div className="topIndicator">
        <div className="rightContainer col-6">
          <div className="shortageCount">
            <div className="col-2 peopleIcon">
              <img src={topLeftIcon} />
            </div>
            <div className="col-3 peopleCount">
              <p className="counter">{counters}</p>
            </div>
            <div className="col-7 peopleText">
              <p>No of people taking Survey</p>
            </div>
          </div>
          <div></div>
        </div>
        <div className="rightContainer col-6">
          <div className="shortageCount">
            <div className="col-2 peopleIcon">
              <img src={topLeftIcon} />
            </div>
            <div className="col-3 peopleCount">
              <p className="counter">
                {masterData && masterData.No_of_people_feeling_stigmatized
                  ? getSum(masterData.No_of_people_feeling_stigmatized)
                  : ""}
              </p>
            </div>
            <div className="col-7 peopleText">
              No of people feeling stigmatized
            </div>
          </div>
          <div className="shortagePercent">
            <div className="col-9 percentTab">
              ({getPercent(masterData.No_of_people_feeling_stigmatized?.Yes)})
            </div>
          </div>
        </div>
      </div>

      <div className="disag_section">
        <div className="col-4">
          {!loading ? (
            masterData && masterData.Province ? (
              <SurveyAnalysisChart
                options={thematicPieConfig(
                  masterData?.Province,
                  "Top 3 Provinces reporting the TB STIGMA",
                  "pie",
                  "top"
                )}
              />
            ) : (
              <SurveyAnalysisChart
                options={thematicPieConfig(
                  [],
                  "Top 3 Provinces reporting the TB STIGMA",
                  "pie",
                  "top"
                )}
              />
            )
          ) : (
            <SurveyAnalysisLoader />
          )}
        </div>
        <div className="col-4">
          {!loading ? (
            masterData && masterData.District ? (
              <SurveyAnalysisChart
                options={thematicPieConfig(
                  masterData?.District,
                  "Top 3 districts reporting the TB STIGMA",
                  "pie",
                  "top"
                )}
              />
            ) : (
              <SurveyAnalysisChart
                options={thematicPieConfig(
                  [],
                  "Top 3 districts reporting the TB STIGMA",
                  "pie",
                  "top"
                )}
              />
            )
          ) : (
            <SurveyAnalysisLoader />
          )}
        </div>
        <div className="col-4">
          {!loading ? (
            masterData && masterData.Disaggregation_of_KVPs ? (
              <SurveyAnalysisChart
                options={thematicPieConfig(
                  masterData?.Disaggregation_of_KVPs,
                  "Disaggregation of KVP's",
                  "pie",
                  "top"
                )}
              />
            ) : (
              <SurveyAnalysisChart
                options={thematicPieConfig(
                  [],
                  "Disaggregation of KVP's",
                  "pie",
                  "top"
                )}
              />
            )
          ) : (
            <SurveyAnalysisLoader />
          )}
        </div>
      </div>

      <div className="col-12 disag_section">
        <div className="col-6 top_three_chart">
          {!loading ? (
            masterData && masterData?.Top_three_places_felt_stigmatized ? (
              <SurveyAnalysisChart
                className="barChartData"
                options={colConfig(
                  masterData?.Top_three_places_felt_stigmatized,
                  "Top 3 PLACES WHERE USERS FELT STIGMATIZED",
                  "bar",
                  "43%",
                  "percent"
                )}
              />
            ) : (
              <SurveyAnalysisChart
                className="barChartData"
                options={colConfig(
                  [],
                  "Top 3 PLACES WHERE USERS FELT STIGMATIZED",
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

        <div className="col-6 top_three_chart">
          {!loading ? (
            masterData && masterData?.Top_three_situation_user_stigmatized ? (
              <SurveyAnalysisChart
                className="barChartData"
                options={colConfig(
                  masterData?.Top_three_situation_user_stigmatized,
                  "Top 3 SITUATIONS WHILE THE USERS WHERE STIGMATIZED",
                  "bar",
                  "43%",
                  "percent"
                )}
              />
            ) : (
              <SurveyAnalysisChart
                className="barChartData"
                options={colConfig(
                  [],
                  "Top 3 SITUATIONS WHILE THE USERS WHERE STIGMATIZED",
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

      <div className="last_disag_section">
        <div className="col-8">
          {!loading ? (
            masterData && masterData.Top_three_suggestions_combat_Stigma ? (
              <SurveyAnalysisChart
                options={PieConfig(
                  masterData?.Top_three_suggestions_combat_Stigma,
                  "Top 3 suggestions from users to combat Stigma",
                  "pie",
                  "right"
                )}
              />
            ) : (
              <SurveyAnalysisChart
                options={PieConfig(
                  [],
                  "Top 3 suggestions from users to combat Stigma",
                  "pie",
                  "right"
                )}
              />
            )
          ) : (
            <SurveyAnalysisLoader />
          )}
        </div>
      </div>
    </div>
  );
}

export default TBStigmaSurvey;

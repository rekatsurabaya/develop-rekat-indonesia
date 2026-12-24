import React, { useEffect, useState } from "react";
import "./ChildHoodTBSurvey.css";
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
import TreeGraph from "../TreeGraph";

function ChildHoodTBSurvey() {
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
  const [chartData, setChartData] = useState({});
  const [loading, setLoading] = useState(false);
  const [childrenNotPutOnTpt, setChildrenNotPutOnTpt] = useState(0);
  const [childrenOnTpt, setChildrenOnTPT] = useState(0);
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
        if (ele.categoryName == "Childhood TB" && ele.isActive == true) {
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
    let chartDetails = API.post(
      URL.getNewIndicatorsForChildHoodTBSurvey,
      oRequest
    );

    Promise.all([chartDetails])
      .then(([chartData]) => {
        !DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getNewIndicatorsForChildHoodTBSurvey
        ) &&
          DashboardOverviewPageUtils.setApiResponseInLocalStorage(
            URL.getNewIndicatorsForChildHoodTBSurvey,
            chartData,
            oRequest
          );

        let oData = chartData.data.data;
        setMasterData(oData);
        setChartData(oData.identifierOptionCount);
        let childrenCountNotOnTpt =
          oData.identifierResponseCount.childrenNotScreenedForTB -
          oData.identifierResponseCount.childrenNotShowSymptomsTPT -
          oData.identifierResponseCount.positive_children_put_on_Treatment;
        setChildrenNotPutOnTpt(childrenCountNotOnTpt);
        let childrenCountOnTpt =
          oData.identifierResponseCount.childrenNotShowSymptomsTPT +
          oData.identifierResponseCount.negative_children_put_on_TPT;
        setChildrenOnTPT(childrenCountOnTpt);
        setLoading(false);
      })
      .catch(() => {
        setLoading(false);
        showAlert();
      });
  };

  const getSum = (num1, num2) => {
    let totalSum = num1 + num2;
    return isNaN(totalSum) ? 0 : totalSum;
  };

  const getHousHoldCount = (num1, num2, num3) => {
    let totalSum = num1 + num2 + num3;
    return isNaN(totalSum) ? 0 : totalSum;
  };

  const getPercent = (count1, count2) => {
    let percenTage = Math.round((count1 / getSum(count1, count2)) * 100);
    return isNaN(percenTage) ? "0%" : `${percenTage}%`;
  };

  const getHousHoldCountPercent = (count1, count2, count3) => {
    let percenTage = Math.round(
      (count1 / getHousHoldCount(count1, count2, count3)) * 100
    );
    return isNaN(percenTage) ? "0%" : `${percenTage}%`;
  };

  const getMainPercent = (count1, count2, totalChildren) => {
    let percenTage = Math.round((getSum(count1, count2) / totalChildren) * 100);
    return isNaN(percenTage) ? "0%" : `${percenTage}%`;
  };

  return (
    <div className="drugeSurveyWrapper">
      <div className="headingSection">
        <div className="headingTextTop col-12">
          {t(`Global Surveys – Childhood TB – Survey Analytics​`)}
        </div>
        <div className="headingText col-12 mt-20">
          {t(`SURVEY ANALYSIS OF ​`)}
        </div>
        <div className="headingText col-12">{t(`CHILDHOOD TB SURVEY​​`)}</div>
      </div>
      <div className="counterWrap mt-20">
        <div className="topCounter col-6">
          <div className="col-3 peopleIcon">
            <img src={topLeftIcon} />
          </div>
          <div className="col-3 peopleCount">
            <p className="count">
              {masterData.distinctUserCount ? masterData.distinctUserCount : 0}
            </p>
          </div>
          <div className="col-6 peopleText">
            <p>No of people taking survey​</p>
          </div>
        </div>
      </div>

      <div className="counterWrap col-12 mt-20">
        <div className="houseHoldCount col-3">
          <div className="col-3 peopleIcon">
            <img src={topLeftIcon} />
          </div>
          <div className="col-3 peopleCount">
            <p className="count">
              {getSum(
                masterData?.identifierResponseCount?.children_six_to_fifteen,
                masterData?.identifierResponseCount?.children_six_to_fifteen
              )}
            </p>
            {/* <p className="percent">
              {getMainPercent(
                masterData?.identifierResponseCount?.children_six_to_fifteen,
                masterData?.identifierResponseCount?.children_six_to_fifteen,
                masterData.distinctUserCount
              )}
            </p> */}
          </div>
          <div className="col-6 peopleText">
            <p>No of Household contact</p>
          </div>
        </div>

        <div className="col-2 treeGraph">
          <TreeGraph />
        </div>

        <div className="col-7">
          <div className="houseHoldCount col-12">
            <div className="col-3 peopleIcon">
              <img src={topLeftIcon} />
            </div>
            <div className="col-3 peopleCount">
              <p className="count">
                {masterData?.identifierResponseCount?.childrenLessThanFiveYear
                  ? masterData?.identifierResponseCount
                      ?.childrenLessThanFiveYear
                  : 0}
              </p>
              <p className="percent">
                {getHousHoldCountPercent(
                  masterData?.identifierResponseCount?.children_six_to_fifteen,
                  masterData?.identifierResponseCount?.children_six_to_fifteen,
                  masterData?.identifierResponseCount
                    ?.people_live_with_you_currently
                )}
              </p>
            </div>
            <div className="col-6 peopleText">
              <p>No of children aged 0-5 years</p>
            </div>
          </div>

          <div className="houseHoldCount col-12 mt-20">
            <div className="col-3 peopleIcon">
              <img src={topLeftIcon} />
            </div>
            <div className="col-3 peopleCount">
              <p className="count">
                {masterData?.identifierResponseCount?.children_six_to_fifteen
                  ? masterData?.identifierResponseCount?.children_six_to_fifteen
                  : 0}
              </p>
              <p className="percent">
                {getHousHoldCountPercent(
                  masterData?.identifierResponseCount?.childrenLessThanFiveYear,
                  masterData?.identifierResponseCount?.children_six_to_fifteen,
                  masterData?.identifierResponseCount
                    ?.people_live_with_you_currently
                )}
              </p>
            </div>
            <div className="col-6 peopleText">
              <p>No of children aged 6-14​</p>
            </div>
          </div>
        </div>
      </div>

      <div className="mid-counterWrap mt-20">
        <div className="topCounter col-4">
          <div className="col-2 peopleIcon">
            <img src={topLeftIcon} />
          </div>
          <div className="col-4 midPeopleCount">
            <p className="count">
              {masterData?.identifierResponseCount?.childrenNotShowSymptomsTPT
                ? masterData?.identifierResponseCount
                    ?.childrenNotShowSymptomsTPT
                : 0}
            </p>
          </div>
          <div className="col-6 peopleText">
            <p>No of children not screened for TB</p>
          </div>
        </div>

        <div className="topCounter col-4">
          <div className="col-2 peopleIcon">
            <img src={topLeftIcon} />
          </div>
          <div className="col-4 midPeopleCount">
            <p className="count">{childrenNotPutOnTpt}</p>
          </div>
          <div className="col-6 peopleText">
            <p>No of children not put on TPT or on Treatment​​</p>
          </div>
        </div>
      </div>

      <div className="mid-counterWrap mt-20">
        <div className="topCounter col-4">
          <div className="col-2 peopleIcon">
            <img src={topLeftIcon} />
          </div>
          <div className="col-4 midPeopleCount">
            <p className="count">{childrenOnTpt}</p>
          </div>
          <div className="col-6 peopleText">
            <p>No of children on TPT</p>
          </div>
        </div>

        <div className="topCounter col-4">
          <div className="col-2 peopleIcon">
            <img src={topLeftIcon} />
          </div>
          <div className="col-4 midPeopleCount">
            <p className="count">
              {
                masterData?.identifierResponseCount
                  ?.positive_children_put_on_Treatment
              }
            </p>
          </div>
          <div className="col-6 peopleText">
            <p>No of children on Treatment​​</p>
          </div>
        </div>
      </div>

      <div className="counterWrap col-12 mt-20">
        <div className="houseHoldCount col-3">
          <div className="col-3 peopleIcon">
            <img src={topLeftIcon} />
          </div>
          <div className="col-3 peopleCount">
            <p className="count">
              {getSum(
                masterData?.identifierResponseCount?.tb_children,
                masterData?.identifierResponseCount?.negative_children_tb
              )}
            </p>
            {/* <p className="percent">
              {getMainPercent(
                masterData?.identifierResponseCount?.tb_children,
                masterData?.identifierResponseCount?.negative_children_tb,
                masterData.distinctUserCount
              )}
            </p> */}
          </div>
          <div className="col-6 peopleText">
            <p>No of children Tested for TB​</p>
          </div>
        </div>

        <div className="col-2 treeGraph">
          <TreeGraph />
        </div>

        <div className="col-7">
          <div className="houseHoldCount col-12">
            <div className="col-3 peopleIcon">
              <img src={topLeftIcon} />
            </div>
            <div className="col-3 peopleCount">
              <p className="count">
                {masterData?.identifierResponseCount?.tb_children
                  ? masterData?.identifierResponseCount?.tb_children
                  : 0}
              </p>
              <p className="percent">
                {getPercent(
                  masterData?.identifierResponseCount?.tb_children,
                  masterData?.identifierResponseCount?.negative_children_tb
                )}
              </p>
            </div>
            <div className="col-6 peopleText">
              <p>No of children tested Positive for TB​</p>
            </div>
          </div>

          <div className="houseHoldCount col-12 mt-20">
            <div className="col-3 peopleIcon">
              <img src={topLeftIcon} />
            </div>
            <div className="col-3 peopleCount">
              <p className="count">
                {masterData?.identifierResponseCount?.negative_children_tb
                  ? masterData?.identifierResponseCount?.negative_children_tb
                  : 0}
              </p>
              <p className="percent">
                {getPercent(
                  masterData?.identifierResponseCount?.negative_children_tb,
                  masterData?.identifierResponseCount?.tb_children
                )}
              </p>
            </div>
            <div className="col-6 peopleText">
              <p>No of children tested negative for TB​</p>
            </div>
          </div>
        </div>
      </div>

      <div className="disag_section">
        <div className="col-6">
          {!loading ? (
            Object.keys(chartData).length > 0 ? (
              <SurveyAnalysisChart
                options={colConfig(
                  chartData.Why_children_not_on_TPT,
                  "Top 3 reasons children not on TPT",
                  "bar",
                  "43%",
                  "percent"
                )}
              />
            ) : (
              <SurveyAnalysisChart
                options={colConfig(
                  [],
                  "Top 3 reasons children not on TPT",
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
        <div className="col-6">
          {!loading ? (
            Object.keys(chartData).length > 0 ? (
              <SurveyAnalysisChart
                options={colConfig(
                  chartData.reasons_for_children_not_on_treatment,
                  "Top 3 reasons why children were not put on Treatment",
                  "bar",
                  "43%",
                  "percent"
                )}
              />
            ) : (
              <SurveyAnalysisChart
                options={colConfig(
                  [],
                  "Top 3 reasons why children were not put on Treatment",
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
  );
}

export default ChildHoodTBSurvey;

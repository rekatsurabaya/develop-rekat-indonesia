import React, { useEffect, useState } from "react";
import Form from "react-bootstrap/Form";
import Button from "react-bootstrap/Button";
import API from "../../services";
import * as URL from "../../services/urls";
import { showAlert } from "../../components/core/errorhandling";
import moment from "moment";
import Select from "react-select";
import { connect, useSelector } from "react-redux";
import OverlayTrigger from "react-bootstrap/OverlayTrigger";
import Tooltip from "react-bootstrap/Tooltip";

import { setFilterData } from "../../actions";
import { Trans, useTranslation } from "react-i18next";

const SearchFilterBar = ({
  setFilterData,
  UUID,
  languageId,
  loadHandler,
  isOperational,
  activeMembers,
  monthlyActiveMembers,
  roleId,
  averageSessionTime,
}) => {
  const [masterCountryList, setmasterCountryList] = useState([]);
  const [selectedCountry, setselectedCountry] = useState({});
  const [masterProvinceList, setmasterProvinceList] = useState([]);
  const [masterDistrictList, setmasterDistrictList] = useState([]);
  const [datacountryaliasname, setdatacountryaliasname] = useState([]);
  const [showOverAllPercent, setshowOverAllPercent] = useState(0);
  const [showMonthyOverAllPercent, setshowMonthyOverAllPercent] = useState(0);
  const [showStartDate, setshowStartDate] = useState("");
  const [showEndDate, setshowEndDate] = useState("");
  const [graphData, setgraphData] = useState([]);
  const [t] = useTranslation();
  const [isocode, setIsocode] = useState("");
  const [filterAppliedFlag, setfilterAppliedFlag] = useState(false);
  const [loading, setLoading] = useState(true);
  const [selectedDistrict, setselectedDistrict] = useState({
    value: "Select",
    label: t("Please select district"),
    obj: "",
  });
  const [selectedProvince, setselectedProvince] = useState({
    value: "Select",
    label: t("Please select province"),
    obj: "",
  });
  const [fromDate, setfromDate] = useState("");
  const [toDate, settoDate] = useState("");

  const [partnerLogo, setPartnerLogo] = useState("");
  const [bannerImg, setBannerImg] = useState("");
  const [countryEmblem, setCountryEmblem] = useState("");
  const [reportLogo, setReportLogo] = useState("");
  const [isbannerImg, setIsBannerImg] = useState(false);

  const todaysDate = moment(new Date()).format("DD-MMM-YYYY");

  const customStyles = {
    control: (base, state) => ({
      ...base,
      background: "#ffffff",
    }),
    option: (base, state) => ({
      ...base,
      color: state.isSelected ? "#ffffff" : "#1e2022",
      backgroundColor: state.isSelected ? "#2684ff" : "#ffffff",
      padding: ".5rem 3rem .5rem .5rem",
      cursor: "pointer",
      "&:hover": {
        // Overwrittes the different states of border
        background: state.isFocused ? "#000000" : "",
        color: state.isFocused ? "#ffffff" : "",
      },
    }),
    menuList: (provided, state) => {
      return {
        ...provided,
        "& :first-child": {
          color: "#D8D8D8",
        },
      };
    },
  };

  useEffect(() => {
    let oRequestId = {
      id: UUID,
    };
    let oCountryRequest = {
      communityId: UUID,
      levelId: 1,
      roleId: roleId,
      isDefaultFilters: true,
    };
    let ogetMasterCountry = API.post(
      URL.getMasterCountryByCommunityIDandLevelIdandIso,
      oCountryRequest
    );
    let oComDetails = API.post(URL.getCommunityAndBranding, oRequestId);

    Promise.all([ogetMasterCountry, oComDetails])
      .then(([MasterCountry, communityDetails]) => {
        let oData = communityDetails.data.data,
          { communityBranding } = oData;
        if (communityBranding) {
          let aBrandingDetails = communityBranding.brandingDetails;
          setPartnerLogo(aBrandingDetails[3] ? aBrandingDetails[3].icon : "");
          setBannerImg(aBrandingDetails[4] ? aBrandingDetails[4].icon : "");
          setCountryEmblem(aBrandingDetails[5] ? aBrandingDetails[5].icon : "");
          setReportLogo(aBrandingDetails[6] ? aBrandingDetails[6].icon : "");
        }

        if (
          MasterCountry &&
          MasterCountry.data &&
          Array.isArray(MasterCountry.data.data)
        ) {
          let filterAliasname = MasterCountry.data.data.filter((ele) => {
            let lowerCaseAliasName = ele.countryaliasname[0].toLowerCase();
            if (lowerCaseAliasName !== "world") {
              return ele.countryaliasname;
            }
          });
          setdatacountryaliasname(filterAliasname[0].countryaliasname);
          let tempList = [];
          MasterCountry.data.data.forEach((e) => {
            if (e.countryname !== "World") {
              tempList.push({
                value: e.countryid,
                label: e.countryname,
                obj: e,
              });
            }
          });

          setmasterCountryList(tempList);
          setselectedCountry(tempList[0]);
          setIsocode(tempList[0].obj.countryisocode);
        }
      })
      .catch((e) => {
        showAlert();
        setLoading(false);
      });

    // document.querySelector(".main").addEventListener("wheel", myFunction);
  }, [UUID]);

  useEffect(() => {
    if (isocode !== "") {
      document.querySelector(".main").addEventListener("wheel", myFunction);
    }
  }, [isocode]);

  useEffect(() => {
    setgraphData([]);
    if (
      Object.keys(selectedCountry).length > 0 &&
      selectedProvince.value == "Select"
    ) {
      setmasterDistrictList([]);
      let oRequest = {
        communityId: UUID,
        countryId: selectedCountry.value,
        levelId: 2,
        countryname: selectedCountry.obj.countryname,
        roleId: roleId,
        isDefaultFilters: true,
      };
      API.post(URL.getMasterProvinceByCommunityIDandLevelIdandIso, oRequest)
        .then((res) => {
          if (res && res.data && Array.isArray(res.data.data)) {
            let tempList = [];
            res.data.data.forEach((e) => {
              tempList.push({
                value: e.provinceid,
                label: t(e.provincename),
                obj: e,
              });
            });

            setmasterProvinceList(tempList);
            if (tempList.length === 1) {
              setselectedProvince(tempList[0]);
            }
          }
          setLoading(false);
        })
        .catch((e) => {
          setLoading(false);
        });

      let countryData = {};
      if (fromDate == "") {
        settoDate("");
      }
      let startOfMonth = moment(fromDate).format("YYYY-MM-DD");
      let endOfMonth = moment(toDate).format("YYYY-MM-DD");

      // adding condition for if both date date selected or both not selected

      if (
        (fromDate == "" && toDate == "") ||
        (fromDate != "" && toDate != "")
      ) {
        // previous condition toDate == ""
        if (fromDate == "" && toDate == "") {
          countryData = {
            communityId: UUID,
            languageId: languageId,
            roleId: roleId,
            isDefaultFilters: true,
          };
          // previous condition toDate !=""
        } else if (fromDate != "" && toDate != "") {
          countryData = {
            communityId: UUID,
            languageId: languageId,
            dateFilter: {
              from: startOfMonth + "T00:00:00",
              to: endOfMonth + "T00:00:00",
            },
            roleId: roleId,
            isDefaultFilters: false,
          };
        }
      }

      if (Object.keys(countryData).length > 0) {
        let oReqCountryData = API.post(
          URL.getCumulativeAndMonthWise,
          countryData
        );
        setLoading(true);
        Promise.all([oReqCountryData])
          .then(([oCountryDataRes]) => {
            let countryResponse =
              oCountryDataRes && oCountryDataRes.data.data
                ? oCountryDataRes.data.data.getPDFDataByCommunityIdData
                  ? oCountryDataRes.data.data.getPDFDataByCommunityIdData
                  : oCountryDataRes.data.data
                : [];

            setgraphData(countryResponse);
            setLoading(false);
          })
          .catch((error) => {
            setLoading(false);
          });
      }
    }
  }, [selectedCountry, selectedProvince, fromDate, toDate]);

  useEffect(() => {
    setgraphData([]);

    // setselectedDistrict({value: "Select",label: t("Please select district")});
    setmasterDistrictList([]);
    if (
      Object.keys(selectedCountry).length > 0 &&
      Object.keys(selectedProvince).length > 0 &&
      selectedProvince.value !== "Select" &&
      selectedDistrict.value == "Select"
    ) {
      let oRequest = {
        communityId: UUID,
        countryId: selectedCountry.obj.countryid,
        provinceId: selectedProvince.obj.provinceid,
        provincename: selectedProvince.obj.provincename,
        roleId: roleId,
        isDefaultFilters: true,
      };
      API.post(URL.getMasterDistrictCommunitywise, oRequest)
        .then((res) => {
          if (res && res.data && Array.isArray(res.data.data)) {
            let tempList = [];
            res.data.data.forEach((e) => {
              tempList.push({
                value: e.districtid,
                label: t(e.districtname),
                obj: e,
              });
            });
            setmasterDistrictList(tempList);
          }
          setLoading(false);
        })
        .catch((e) => {
          setLoading(false);
          console.log(e);
        });
    }
  }, [selectedProvince]);

  useEffect(() => {
    if (fromDate == "") {
      settoDate("");
    }
    if (
      selectedCountry.value !== "Select" &&
      selectedProvince.value !== "Select" &&
      selectedDistrict.value == "Select" &&
      fromDate == "" &&
      toDate == ""
    ) {
      setgraphData([]);
      let allData = {
        communityId: UUID,
        languageId: 1, //languageId,
        locationFilters: {
          country: selectedCountry.obj.countryaliasname,
          province: selectedProvince.obj.provincealiasname,
        },
        roleId: roleId,
        isDefaultFilters: false,
      };

      if (Object.keys(allData).length > 0) {
        let oReqallDataData = API.post(URL.getCumulativeAndMonthWise, allData);
        setLoading(true); //sss
        Promise.all([oReqallDataData])
          .then(([oReqallDataDataRes]) => {
            let oallDataDataRespose =
              oReqallDataDataRes && oReqallDataDataRes.data.data
                ? oReqallDataDataRes.data.data.getPDFDataByCommunityIdData
                  ? oReqallDataDataRes.data.data.getPDFDataByCommunityIdData
                  : oReqallDataDataRes.data.data
                : [];
            setgraphData(oallDataDataRespose);
            setLoading(false);
          })
          .catch((error) => {
            console.log(error);
            setLoading(false);
          });
      }
    }

    if (
      selectedCountry.value !== "Select" &&
      selectedProvince.value !== "Select" &&
      selectedDistrict.value !== "Select" &&
      fromDate == "" &&
      toDate == ""
    ) {
      setgraphData([]);
      let allData = {
        communityId: UUID,
        languageId: 1, //languageId,
        locationFilters: {
          country: selectedCountry.obj.countryaliasname,
          province: selectedProvince.obj.provincealiasname,
          district: selectedDistrict.obj.districtaliasname,
        },
        roleId: roleId,
        isDefaultFilters: false,
      };

      if (Object.keys(allData).length > 0) {
        let oReqallDataData = API.post(URL.getCumulativeAndMonthWise, allData);
        setLoading(true);
        Promise.all([oReqallDataData])
          .then(([oReqallDataDataRes]) => {
            let oallDataDataRespose =
              oReqallDataDataRes && oReqallDataDataRes.data.data
                ? oReqallDataDataRes.data.data.getPDFDataByCommunityIdData
                  ? oReqallDataDataRes.data.data.getPDFDataByCommunityIdData
                  : oReqallDataDataRes.data.data
                : [];
            setgraphData(oallDataDataRespose);
          })
          .catch((error) => {
            console.log(error);
            setLoading(false);
          });
      }
      setLoading(false);
    }
  }, [selectedProvince, selectedDistrict, fromDate, toDate]);

  useEffect(() => {
    let startOfMonth = moment(fromDate).format("YYYY-MM-DD");
    let endOfMonth = moment(toDate).format("YYYY-MM-DD");

    if (
      Object.keys(selectedCountry).length > 0 &&
      Object.keys(selectedProvince).length > 0 &&
      selectedProvince.value !== "Select" &&
      selectedDistrict.value == "Select" &&
      fromDate !== "" &&
      toDate !== ""
    ) {
      let allData = {};
      allData = {
        communityId: UUID,
        languageId: 1, //languageId,
        locationFilters: {
          country: selectedCountry.obj.countryaliasname,
          province: selectedProvince.obj.provincealiasname,
        },
        dateFilter: {
          from: startOfMonth + "T00:00:00",
          to: endOfMonth + "T00:00:00",
        },
        roleId: roleId,
        isDefaultFilters: false,
      };

      if (Object.keys(allData).length > 0) {
        let oReqallDataData = API.post(URL.getCumulativeAndMonthWise, allData);

        setLoading(true);
        Promise.all([oReqallDataData])
          .then(([oReqallDataDataRes]) => {
            let oallDataDataRespose =
              oReqallDataDataRes && oReqallDataDataRes.data.data
                ? oReqallDataDataRes.data.data.getPDFDataByCommunityIdData
                  ? oReqallDataDataRes.data.data.getPDFDataByCommunityIdData
                  : oReqallDataDataRes.data.data
                : [];
            setgraphData(oallDataDataRespose);
            setLoading(false);
          })
          .catch((error) => {
            console.log(error);
            setLoading(false);
          });
      }
      // setLoading(false);
    }

    if (
      Object.keys(selectedDistrict).length > 0 &&
      selectedProvince.value !== "Select" &&
      selectedDistrict.value !== "Select" &&
      fromDate !== "" &&
      toDate !== ""
    ) {
      setgraphData([]);
      let allData = {};
      allData = {
        communityId: UUID,
        languageId: 1, //languageId,
        locationFilters: {
          country: selectedCountry.obj.countryaliasname,
          province: selectedProvince.obj.provincealiasname,
          district: selectedDistrict.obj.districtaliasname,
        },
        dateFilter: {
          from: startOfMonth + "T00:00:00",
          to: endOfMonth + "T00:00:00",
        },
        roleId: roleId,
        isDefaultFilters: false,
      };

      if (Object.keys(allData).length > 0) {
        let oReqallDataData = API.post(URL.getCumulativeAndMonthWise, allData);
        setLoading(true);
        Promise.all([oReqallDataData])
          .then(([oReqallDataDataRes]) => {
            let oallDataDataRespose =
              oReqallDataDataRes && oReqallDataDataRes.data.data
                ? oReqallDataDataRes.data.data.getPDFDataByCommunityIdData
                  ? oReqallDataDataRes.data.data.getPDFDataByCommunityIdData
                  : oReqallDataDataRes.data.data
                : [];
            setgraphData(oallDataDataRespose);
            setLoading(false);
          })
          .catch((error) => {
            console.log(error);
            setLoading(false);
          });
      }
      // setLoading(false);
    }
  }, [selectedDistrict, fromDate, toDate]);

  useEffect(() => {
    if (Object.keys(graphData).length > 0) {
      const startOfMonth = moment(fromDate)
        .startOf("month")
        .format("YYYY-MM-DD hh:mm");

      const endOfMonth = moment(fromDate)
        .endOf("month")
        .format("YYYY-MM-DD hh:mm");

      setshowOverAllPercent(
        (totalReports(graphData.overviewStats.totalCaseResolvedIndicatorWise) /
          totalReports(graphData.overviewStats.totalCaseRaisedIndicatorWise)) *
          100 >
          0
          ? (totalReports(
              graphData.overviewStats.totalCaseResolvedIndicatorWise
            ) /
              totalReports(
                graphData.overviewStats.totalCaseRaisedIndicatorWise
              )) *
              100
          : //.toFixed(2)
            (totalReports(
              graphData.overviewStats.totalCaseResolvedIndicatorWise
            ) /
              totalReports(
                graphData.overviewStats.totalCaseRaisedIndicatorWise
              )) *
              100
      );

      setshowMonthyOverAllPercent(
        (graphData.overviewStatsForCurrentMonth.totalCaseResolved /
          graphData.overviewStatsForCurrentMonth.totalCaseRaised) *
          100 >
          0
          ? (graphData.overviewStatsForCurrentMonth.totalCaseResolved /
              graphData.overviewStatsForCurrentMonth.totalCaseRaised) *
              100
          : //.toFixed(2)
            (graphData.overviewStatsForCurrentMonth.totalCaseResolved /
              graphData.overviewStatsForCurrentMonth.totalCaseRaised) *
              100
      );

      if (toDate != "") {
        setshowStartDate(moment(fromDate).format("DD-MMM-YYYY"));
        setshowEndDate(moment(toDate).format("DD-MMM-YYYY"));
      }
    }
  }, [graphData, fromDate, toDate]);

  let dateRange = (startDate, endDate) => {
    if (endDate != "") {
      let d1, d2, range;
      d1 = moment(startDate).format("DD.MM.YYYY");
      d2 = moment(endDate).format("DD.MM.YYYY");
      var startDate = moment(d1, "DD.MM.YYYY");
      var endDate = moment(d2, "DD.MM.YYYY");

      range = endDate.diff(startDate, "days");
      return range;
    } else {
      const startOfMonth = moment(new Date())
        .startOf("month")
        .format("DD.MM.YYYY");

      let l1 = moment(startOfMonth, "DD.MM.YYYY");

      let endodMonth = moment(new Date()).format("DD.MM.YYYY");

      let l2 = moment(endodMonth, "DD.MM.YYYY");
      let initialRange = l2.diff(l1, "days");
      return initialRange;
    }
  };

  const renderTooltip = (props) => (
    <Tooltip id="button-tooltip" {...props}>
      {props}
    </Tooltip>
  );

  useEffect(() => {
    if (datacountryaliasname.length > 0) {
      setFilterData([
        selectedProvince,
        datacountryaliasname,
        selectedDistrict,
        fromDate,
        toDate,
      ]);
      // loadHandler([
      //   selectedProvince,
      //   datacountryaliasname,
      //   selectedDistrict,
      //   fromDate,
      //   toDate,
      // ]);
    }
  }, [selectedProvince, selectedCountry, selectedDistrict, fromDate, toDate]);

  const resetFilter = () => {
    setfromDate("");
    settoDate("");
    setFilterData(null);
    if (selectedDistrict.value !== "") {
      setselectedDistrict({
        value: "Select",
        label: t("Please select district"),
        obj: "",
      });
    }

    if (selectedProvince.value !== "") {
      setselectedProvince({
        value: "Select",
        label: t("Please select province"),
        obj: "",
      });
    }
  };

  let myFunction = () => {
    if (window.scrollY > 150) {
      document
        .querySelector(".selectddholder")
        .classList.add("banner-img-sticky");
      setIsBannerImg(true);
    } else {
      document
        .querySelector(".selectddholder")
        .classList.remove("banner-img-sticky");
      setIsBannerImg(false);
      // document
      // .querySelector(".selectddholder").style.backgroundImage = `url(${bannerImg})`;
    }
  };

  const totalRepoerts = (obj) => {
    const sumValues = Object.values(obj).reduce((a, b) => a + b, 0);
    return sumValues;
  };

  const cummulativeNumbers = (objOne, objTwo) => {
    const currentDate = Object.values(objOne).reduce((a, b) => a + b, 0);
    const backDatedDate = Object.values(objTwo).reduce((a, b) => a + b, 0);

    if (currentDate == 0 || backDatedDate == 0) {
      return 0;
    } else {
      let percent = ((currentDate - backDatedDate) / backDatedDate) * 100;

      return Math.round(percent);
    }
  };

  const totalPeopleCommulative = (objOne, objTwo) => {
    const currentDate = objOne;
    const backDatedDate = objTwo;

    if (currentDate == 0 || backDatedDate == 0) {
      return 0;
    } else {
      let percent = ((currentDate - backDatedDate) / backDatedDate) * 100;

      return Math.round(percent);
    }
  };

  const totalReports = (obj) => {
    return Object.values(obj).reduce((a, b) => a + b, 0);
  };

  return (
    <>
      <div className="headerselectionmaindiv ">
        {/* <div className={((fromDate == "" && toDate == ""))||
        ((fromDate != "" && toDate != "")) ? "headerselectiondiv" : "fullheight headerselectiondiv"}>
        </div> */}
        {bannerImg ? (
          <img
            className={
              (fromDate == "" &&
                toDate == "" &&
                Object.keys(graphData).length > 0) ||
              (fromDate != "" &&
                toDate != "" &&
                Object.keys(graphData).length > 0)
                ? "banner-img"
                : "fullheight banner-img"
            }
            src={bannerImg}
          />
        ) : (
          <div className="banner-img"></div>
        )}
        <div
          className={
            (fromDate == "" && toDate == "" && isocode !== "") ||
            (fromDate != "" && toDate != "" && isocode !== "")
              ? isocode
              : "fullheight " + isocode
          }
        ></div>
        <div
          className="row mx-0px selectddholder pt-20px pb-10px"
          style={{
            backgroundImage: isbannerImg ? `url(${bannerImg})` : "",
          }}
        >
          <div className="firstchild">
            <div className="col cummulativeBox">
              <p className="headerdropdowntitle">{t("Country")}</p>

              <Select
                className="selectDropdown selectDropdownCountry"
                name="Country"
                placeholder={t("Country")}
                options={masterCountryList}
                isDisabled={true}
                styles={customStyles}
                // options={[{ value: "Select", label: "Please select country" },
                // ...masterCountryList]}
                value={selectedCountry}
                onChange={(e) => setselectedCountry(e)}
              />
            </div>
            <div className="col cummulativeBox">
              <p className="headerdropdowntitle">{t("Province")}</p>
              <Select
                name="Province"
                className="selectDropdown"
                type="multiple"
                isDisabled={masterProvinceList.length === 1}
                placeholder={t("Province")}
                value={selectedProvince}
                styles={customStyles}
                onChange={(e) => setselectedProvince(e)}
                options={[
                  {
                    value: "Select",
                    label: t("Please select province"),
                    isdisabled: true,
                  },
                  ...masterProvinceList,
                ]}
                isOptionDisabled={(option) => option.isdisabled}
              />
            </div>
            <div className="col cummulativeBox">
              <p className="headerdropdowntitle">{t("District")}</p>
              <Select
                className="selectDropdown"
                name="District"
                placeholder={t("District")}
                value={selectedDistrict}
                onChange={(e) => setselectedDistrict(e)}
                styles={customStyles}
                options={[
                  {
                    value: "Select",
                    label: t("Please select district"),
                    isdisabled: true,
                  },
                  ...masterDistrictList,
                ]}
                isOptionDisabled={(option) => option.isdisabled}
              />
            </div>
            <div className="col cummulativeBox">
              <div className="resetFilterWrapper">
                <p className="headerdropdowntitle">{t("From")}</p>
              </div>
              <Form.Control
                type="date"
                name="fromdate"
                placeholder="MM/DD/YYYY"
                max={moment(new Date()).format("YYYY-MM-DD")}
                value={fromDate}
                onChange={({ target }) => {
                  setfromDate(target.value);
                }}
              />
            </div>
            {fromDate !== "" ? (
              <div className="col cummulativeBox">
                <div className="resetFilterWrapper">
                  <p className="headerdropdowntitle">{t("To")}</p>
                </div>

                <Form.Control
                  className={toDate == "" ? "errorMsginput" : ""}
                  type="date"
                  name="todate"
                  value={toDate}
                  min={fromDate}
                  max={moment(new Date()).format("YYYY-MM-DD")}
                  onChange={({ target }) => {
                    settoDate(target.value);
                  }}
                />
              </div>
            ) : (
              ""
            )}

            {/* {selectedProvince.value !== "Select" ||
            selectedDistrict.value !== "Select" ||
            (fromDate !== "" && toDate !== "") ? (
              <div className="col d-flex align-items-center justify-content-between applyresetContainer">
                <div
                  className="applyFilterContainer"
                  onClick={() => {
                    setLoading(true);
                    setLoading(false);
                  }}
                >
                  <Button className="applyFilterButton">
                    <i className="fas fa-filter"></i>
                    <span>{t("Apply")}</span>
                  </Button>
                </div>

                <div
                  className="resetFilterContainer"
                  onClick={() => resetFilter()}
                >
                  <Button id="resetFilter" className="resetFilterButton">
                    <i className="fas fa-sync-alt"></i>
                    <span>{t("Reset")}</span>
                  </Button>
                </div>
              </div>
            ) : (
              ""
            )} */}
          </div>
        </div>
        <div className="row mx-0px">
          <div className="secondchild col-6 advancefilterleftbtndiv">
            {/* <Button
                outline
                color="light"
                className={
                  filterAppliedFlag
                    ? "filterapplied ml-1 filterBtn dexcelbtn advancedFilter"
                    : "ml-1 filterBtn dexcelbtn advancedFilter"
                }
                onClick={(e) => {
                  toggleModal();
                }}
              >
                <i className={`nav-icon fa fa-solid fa-redo`}></i>
                <Trans>Sync Dashboard</Trans>
              </Button>
              <p className="lastupdatedstatus mb-0">Last updated on: 28 Sept 2023</p>
              <GlobalFIlter
                filterApplied={filterApplied}
                isOpen={filterModal}
                toggleModal={toggleModal}
                hideClearButton={true}
              /> */}
          </div>
          <div className="secondchild col-6 advancefilterrightbtndiv">
            <div className="rightdiv">
              {/* <Button
                outline
                color="light"
                className={
                  filterAppliedFlag
                    ? "filterapplied ml-1 filterBtn dexcelbtn advancedFilter"
                    : "ml-1 filterBtn dexcelbtn advancedFilter"
                }
                onClick={(e) => {
                  toggleModal();
                }}
              >
                <i className={`nav-icon fa fa-plus mr-1`}></i>
                <Trans>Advance Filters</Trans>
              </Button> */}
              <Button
                outline
                color="light"
                className="ml-1 filterBtn dexcelbtn advancedFilter"
                onClick={() => resetFilter()}
              >
                <Trans>Reset</Trans>
              </Button>

              <Button
                outline
                color="light"
                className="ml-1 filterBtn dexcelbtn advancedFilter"
              >
                <Trans>Apply</Trans>
              </Button>
            </div>
          </div>
        </div>
        <div className="row mx-0px selectborderdiv mt-25px"></div>
      </div>
      <div className="row mx-0px statboxholder">
        <div className="col-12">
          <p className="headerdropdowntitle">{t("Cumulative")}</p>
        </div>
        <div className="col-3 col-md-6 col-lg-6 col-xl-3">
          <div className="statboxmaindiv">
            <div className="statboxtopsection">
              <div className="row">
                <div className="col-9">
                  <p className="headerdropdowntitle fw-500">
                    {isOperational
                      ? t("TOTAL DOWNLOADS")
                      : t("TOTAL PEOPLE ENGAGED")}
                  </p>
                </div>
                <div className="col-2 tooltipdivmain">
                  <OverlayTrigger
                    placement="bottom"
                    delay={{ show: 250, hide: 400 }}
                    overlay={renderTooltip(t("TOTAL DOWNLOADS"))}
                  >
                    <i className="fas fa-info-circle"></i>
                  </OverlayTrigger>
                </div>
              </div>
              <div className="row">
                <div className="col-12">
                  <p className="statboxnumbers">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStats.numberOfApplicantAndGuestUsers
                      : "0"}
                  </p>
                  <div className="statbtmicon">
                    <i className="fas fa-users"></i>
                  </div>
                </div>
              </div>
            </div>
            <div className="statboxbottomsection">
              <div className="row">
                <div className="col-12">
                  <p className="statsmonth">
                    {toDate == ""
                      ? todaysDate
                      : showStartDate + " - " + showEndDate}
                    {/* {toDate != "" ? "Selected period" : ""} */}
                  </p>
                </div>
              </div>
              <div className="row">
                <div className="col-4">
                  <p className="statboxnumbers">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStatsForCurrentMonth
                          .numberOfApplicantAndGuestUsers
                      : "0"}
                  </p>
                </div>
                <div className="col-8 statpercentholdermain">
                  <p className="statpercentage">
                    {Object.keys(graphData).length > 0 ? (
                      <span
                        className={
                          totalPeopleCommulative(
                            graphData.overviewStatsForCurrentMonth
                              .numberOfApplicantAndGuestUsers,
                            graphData.overviewStatsForCurrentMonth
                              .numberOfApplicantAndGuestUsersDateWise
                          ) < 0
                            ? "bg-red"
                            : "bg-green"
                        }
                      >
                        {totalPeopleCommulative(
                          graphData.overviewStatsForCurrentMonth
                            .numberOfApplicantAndGuestUsers,
                          graphData.overviewStatsForCurrentMonth
                            .numberOfApplicantAndGuestUsersDateWise
                        ) + "%"}
                      </span>
                    ) : (
                      "0 "
                    )}
                    {t("from last")} {dateRange(fromDate, toDate)} {t("days")}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="col-3 col-md-6 col-lg-6 col-xl-3">
          <div className="statboxmaindiv">
            <div className="statboxtopsection">
              <div className="row">
                <div className="col-9">
                  <p className="headerdropdowntitle fw-500">
                    {isOperational
                      ? t("TOTAL PEOPLE ONBOARDED")
                      : t("TOTAL PEOPLE REGISTERED")}
                  </p>
                </div>
                <div className="col-2 tooltipdivmain">
                  <OverlayTrigger
                    placement="bottom"
                    delay={{ show: 250, hide: 400 }}
                    overlay={renderTooltip(t("TOTAL PEOPLE ONBOARDED"))}
                  >
                    <i className="fas fa-info-circle"></i>
                  </OverlayTrigger>
                </div>
              </div>
              <div className="row">
                <div className="col-12">
                  <p className="statboxnumbers">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStats.numberOfApplicants
                      : "0"}
                  </p>
                  <div className="statbtmicon fileicon">
                    <i className="fas fa-file-alt"></i>
                  </div>
                </div>
              </div>
            </div>
            <div className="statboxbottomsection">
              <div className="row">
                <div className="col-12">
                  <p className="statsmonth">
                    {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                    {toDate != "" ? "" : ""}
                  </p>
                </div>
              </div>
              <div className="row">
                <div className="col-4">
                  <p className="statboxnumbers">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStatsForCurrentMonth
                          .numberOfApplicants
                      : "0"}
                  </p>
                </div>
                <div className="col-8 statpercentholdermain">
                  <p className="statpercentage">
                    {Object.keys(graphData).length > 0 ? (
                      <span
                        className={
                          totalPeopleCommulative(
                            graphData.overviewStatsForCurrentMonth
                              .numberOfApplicants,
                            graphData.overviewStatsForCurrentMonth
                              .numberOfApplicantsDateWise
                          ) < 0
                            ? "bg-red"
                            : "bg-green"
                        }
                      >
                        {totalPeopleCommulative(
                          graphData.overviewStatsForCurrentMonth
                            .numberOfApplicants,
                          graphData.overviewStatsForCurrentMonth
                            .numberOfApplicantsDateWise
                        ) + "%"}
                      </span>
                    ) : (
                      "0 "
                    )}
                    {t("from last")} {dateRange(fromDate, toDate)} {t("days")}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="col-3 col-md-6 col-lg-6 col-xl-3">
          <div className="statboxmaindiv">
            {isOperational ? (
              <div className="statboxtopsection">
                <div className="row">
                  <div className="col-9">
                    <p className="headerdropdowntitle fw-500">
                      {t("ACTIVE PLATFORM USERS")}
                    </p>
                  </div>
                  <div className="col-2 tooltipdivmain">
                    <OverlayTrigger
                      placement="bottom"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip(t("ACTIVE PLATFORM USERS"))}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </div>
                <div className="row">
                  <div className="col-12">
                    <p className="statboxnumbers">
                      {activeMembers ? activeMembers : 0}
                    </p>
                    <div className="statbtmicon flagicon">
                      <i className="fas fa-chart-line"></i>
                    </div>
                  </div>
                </div>
              </div>
            ) : (
              <div className="statboxtopsection">
                <div className="row">
                  <div className="col-9">
                    <p className="headerdropdowntitle fw-500">
                      {t("REPORTED CHALLENGES")}
                    </p>
                  </div>
                  <div className="col-2 tooltipdivmain">
                    <OverlayTrigger
                      placement="bottom"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip(t("REPORTED CHALLENGES"))}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </div>
                <div className="row mt-5px">
                  <div className="col-5 pr-0px border-right-white">
                    <p className="statboxnumbers fs-13px">
                      {t("TOTAL PEOPLE")}
                    </p>
                    <p className="statboxnumbers fs-13px">
                      {graphData?.overviewStats?.numberOfUsersWhoRaiseCase}
                    </p>
                  </div>
                  <div className="col-7 pr-0px">
                    <p className="statboxnumbers fs-13px">
                      {t("TOTAL REPORTS")}
                    </p>
                    <p className="statboxnumbers fs-13px">
                      {graphData?.overviewStats?.totalCaseRaisedIndicatorWise
                        ? totalReports(
                            graphData.overviewStats.totalCaseRaisedIndicatorWise
                          )
                        : "0"}
                    </p>
                    <div className="statbtmicon ticon">
                      <i className="fas fa-exclamation-triangle"></i>
                    </div>
                  </div>
                </div>
              </div>
            )}
            {isOperational ? (
              <div className="statboxbottomsection">
                <div className="row">
                  <div className="col-12">
                    <p className="statsmonth">
                      {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                      {/* {toDate != "" ? "" : ""}{t("Active Users - Last 30 Days")} */}
                    </p>
                  </div>
                </div>
                <div className="row">
                  <div className="col-4 border-right-white">
                    {/* <p className="statsmonth">
                                {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate}
                                </p> */}
                    <p className="statboxnumbers">
                      {/* {monthlyActiveMembers ?monthlyActiveMembers:0} */}
                    </p>
                  </div>
                  {/* <div className="col-8 statpercentholdermain">
                          <p className="statboxnumbers staboxnumnersRight">
                            {monthlyActiveMembers ?monthlyActiveMembers:0}
                          </p>
                        </div> */}
                </div>
              </div>
            ) : (
              <div className="statboxbottomsection">
                <div className="row">
                  <div className="col-12">
                    <p className="statsmonth">
                      {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                      {toDate != "" ? "" : ""}
                    </p>
                  </div>
                </div>
                <div className="row">
                  <div className="col-4 border-right-white">
                    {/* <p className="statsmonth">
                        {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate}
                        </p> */}
                    <p className="statboxnumbers">
                      {Object.keys(graphData).length > 0
                        ? graphData.overviewStatsForCurrentMonth
                            .numberOfUsersWhoRaiseCase
                        : ""}
                    </p>
                  </div>
                  <div className="col-8 statpercentholdermain">
                    <p className="statboxnumbers staboxnumnersRight">
                      {graphData?.overviewStatsForCurrentMonth
                        ?.totalCaseRaisedIndicatorWise
                        ? totalReports(
                            graphData.overviewStatsForCurrentMonth
                              .totalCaseRaisedIndicatorWise
                          )
                        : "NA"}
                    </p>
                  </div>
                </div>
              </div>
            )}
          </div>
        </div>
        <div className="col-3 col-md-6 col-lg-6 col-xl-3">
          <div className="statboxmaindiv">
            {isOperational == true ? (
              <div className="statboxtopsection">
                <div className="row">
                  <div className="col-9">
                    <p className="headerdropdowntitle fw-500">
                      {t("AVG SESSION DURATION")}
                    </p>
                  </div>
                  <div className="col-2 tooltipdivmain">
                    <OverlayTrigger
                      placement="bottom"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip(t("AVG SESSION DURATION"))}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </div>
                <div className="row">
                  <div className="col-12">
                    <p className="statboxnumbers">
                      {averageSessionTime ? averageSessionTime.toFixed(2) : 0}{" "}
                      <span className="minuteLable">
                        {t("DURATION IN MINS")}
                      </span>
                    </p>
                    <div className="statbtmicon flagicon">
                      <i className="fas fa-flag-checkered"></i>
                    </div>
                  </div>
                </div>
              </div>
            ) : (
              <div className="statboxtopsection">
                <div className="row">
                  <div className="col-9">
                    <p className="headerdropdowntitle fw-500">
                      {t("CHALLENGES RESOLVED")}
                    </p>
                  </div>
                  <div className="col-2 tooltipdivmain">
                    <OverlayTrigger
                      placement="bottom"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip(t("CHALLENGES RESOLVED"))}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </div>
                <div className="row">
                  <div className="col-12">
                    <p className="statboxnumbers">
                      {graphData?.overviewStats?.totalCaseResolvedIndicatorWise
                        ? totalReports(
                            graphData.overviewStats
                              .totalCaseResolvedIndicatorWise
                          )
                        : "0"}
                      (
                      {isNaN(showOverAllPercent) == true
                        ? 0
                        : Math.round(showOverAllPercent) > 100
                        ? 100
                        : Math.round(showOverAllPercent)}
                      % )
                    </p>
                    <div className="statbtmicon flagicon">
                      <i className="fas fa-flag-checkered"></i>
                    </div>
                  </div>
                </div>
              </div>
            )}
            <div className="statboxbottomsection">
              <div className="row">
                <div className="col-12">
                  <p className="statsmonth">
                    {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                    {toDate != "" ? "" : ""}
                  </p>
                </div>
              </div>
              <div className="row">
                <div className="col-4">
                  {/* <p className="statboxnumbers">
                  {
                    graphData?.overviewStatsForCurrentMonth?.totalCaseResolvedIndicatorWise ? totalReports(graphData.overviewStatsForCurrentMonth.totalCaseResolvedIndicatorWise) : "0"
                  }
                  </p> */}
                </div>
                <div className="col-8 statpercentholdermain">
                  <p className="statpercentage">
                    {/* <span className="bg-red">NA</span> */}
                    {/* {Object.keys(graphData).length > 0
                                ? <span className={
                                  cummulativeNumbers(graphData.overviewStatsForCurrentMonth.totalCaseResolvedIndicatorWise,graphData.overviewStatsForCurrentMonth.totalCaseResolvedIndicatorDateWise)
                                  < 0 ? "bg-red":"bg-green"

                                }>
                                  {cummulativeNumbers(graphData.overviewStatsForCurrentMonth.totalCaseResolvedIndicatorWise,graphData.overviewStatsForCurrentMonth.totalCaseResolvedIndicatorDateWise)+"%"}</span>
                                : "0 "}
                    {t("from last")} {dateRange(fromDate, toDate)} {t("days")} */}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData, globalFilters, selectedLang }) => {
  return {
    UUID: communityData.communityId,
    languageId: selectedLang.languageId,
    globalFilters: globalFilters,
    roleId: communityData.roleId ? communityData.roleId : "",
  };
};

export default connect(mapStateToProps, { setFilterData })(SearchFilterBar);

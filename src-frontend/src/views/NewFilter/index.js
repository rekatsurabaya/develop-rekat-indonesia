import React, { useEffect, useState } from "react";
import Button from "react-bootstrap/Button";
import Select from "react-select";
import Form from "react-bootstrap/Form";
import { successWarning, showAlert } from "../../components/core/errorhandling";
import API from "../../services";
import * as URL from "../../services/urls";

import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { propTypes } from "react-bootstrap/esm/Image";
let localVar = {};


const NewFilter = ({
    UUID,
    languageId,
    globalFilters,
    languageList,
    roleId,
    downloadPdfReducer,
    getFilterValues
  }) => {
    const [t] = useTranslation();
    const [masterCountryList, setmasterCountryList] = useState([]);
    const [selectedCountry, setselectedCountry] = useState({});
    const [selectedProvince, setselectedProvince] = useState({
    value: "Select",
    label: t("Please select province"),
    obj: "",
    });
    const [selectedDistrict, setselectedDistrict] = useState({
    value: "Select",
    label: t("Please select district"),
    obj: "",
    });
    const [fromDate, setfromDate] = useState("");
    const [toDate, settoDate] = useState("");
    const [loading, setLoading] = useState(true);
    const [masterProvinceList, setmasterProvinceList] = useState([]);
    const [masterDistrictList, setmasterDistrictList] = useState([]);
    const [isoCode, setIsoCode] = useState("");
    const [datacountryaliasname, setdatacountryaliasname] = useState([]);


    useEffect(() => {
      let oRequest = {
          id: UUID,
        },
        oCountryRequest = {
          communityId: UUID,
          levelId: 1,
        },
        oComDetails = API.post(URL.getCommunityAndBranding, oRequest),
        ogetMasterCountry = API.post(
          URL.getMasterCountryByCommunityIDandLevelIdandIso,
          oCountryRequest
        );
      Promise.all([ogetMasterCountry, oComDetails])
        .then(
          ([
            MasterCountry,
            communityDetails,
            /* languageList, */ communityTypeList /* , brandingDetails */,
          ]) => {
            let oData = communityDetails.data.data,
              { latitude, longitude, locationMappedCommunity } = oData;

            localVar = locationMappedCommunity;
            if (
              MasterCountry &&
              MasterCountry.data &&
              Array.isArray(MasterCountry.data.data)
            ) {
              setdatacountryaliasname(
                MasterCountry.data.data[0].countryaliasname
              );
              setIsoCode(MasterCountry.data.data[0].countryisocode);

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
            }
          }
        )
        .catch((e) => {
          showAlert();
          setLoading(false);
        });

      document.querySelector(".main ").addEventListener("wheel", myFunction);
    }, [UUID]);

    let myFunction = () => {
      if (window.scrollY > 150) {
        document.querySelector(".selectddholder").classList.add("sticky");
      } else {
        document.querySelector(".selectddholder").classList.remove("sticky");
      }
    };

    useEffect(() => {
      if (
        Object.keys(selectedCountry).length > 0 &&
        selectedProvince.value == "Select"
      ) {
        setmasterDistrictList([]);

        let oRequest = {
          communityId: UUID,
          countryId: selectedCountry.value,
          levelId: 2,
        };
        // ogetMasterProvince = API.post(
        //   URL.getMasterProvinceByCountryId,
        //   oRequest
        // );

        API.post(URL.getMasterProvinceByCommunityIDandLevelIdandIso, oRequest)
          .then((res) => {
            setLoading(false);
            if (res && res.data && Array.isArray(res.data.data)) {
              let tempList = [];
              res.data.data.forEach((e) => {
                tempList.push({
                  value: e.provinceid,
                  label: e.provincename,
                  obj: e,
                });
              });

              setmasterProvinceList(tempList);
              if (tempList.length === 1) {
                setselectedProvince(tempList[0]);
              }
            }
          })
          .catch((e) => {
            setLoading(false);
          });
      }
    }, [selectedCountry, selectedProvince, fromDate, toDate]);

    useEffect(() => {
      setselectedDistrict({
        value: "Select",
        label: t("Please select district"),
      });

      if (
        Object.keys(selectedCountry).length > 0 &&
        Object.keys(selectedProvince).length > 0 &&
        selectedProvince.value !== "Select" &&
        selectedDistrict.value == "Select"
      ) {
        // setselectedDistrict({ value: "Select", label: "Please select district" });
        let oRequest = {
          communityId: UUID,
          countryId: selectedCountry.obj.countryid,
          provinceId: selectedProvince.obj.provinceid,
        };

        API.post(URL.getMasterDistrictCommunitywise, oRequest)
          .then((res) => {
            setLoading(false);
            if (res && res.data && Array.isArray(res.data.data)) {
              let tempList = [];
              res.data.data.forEach((e) => {
                tempList.push({
                  value: e.districtid,
                  label: e.districtname,
                  obj: e,
                });
              });
              setmasterDistrictList(tempList);
            }
          })
          .catch((e) => {
            setLoading(false);
            console.log(e);
          });
      }
    }, [selectedProvince]);

    useEffect(() => {
      // getFilterValues(selectedCountry,selectedProvince,selectedDistrict, fromDate, toDate)
    }, [selectedProvince, selectedDistrict, fromDate, toDate]);

    const resetFilter = () => {
      setfromDate("");

      // if( selectedDistrict.value !=="" ){
      //     setselectedDistrict({
      //         value: "Select",
      //         label: t("Please select district"),
      //         obj: "",
      //     })
      // }

      if (selectedProvince.value !== "") {
        setselectedProvince({
          value: "Select",
          label: t("Please select province"),
          obj: "",
        });
      }
    };

  return (
    <div className="row mx-0px selectddholder">
      <div className="col-12 downloadBtn">
        <Button className="resetFilter" onClick={resetFilter}>
          <i className="fas fa-sync-alt"></i>
          <span>{t("Reset Filter")}</span>
        </Button>
      </div>

      <div className="col">
        <p className="headerdropdowntitle">{t("Country")}</p>
        {/*<Dropdown>
                <Dropdown.Toggle variant="success" id="dropdown-basic">
                  <div className="mozflag"></div>Mozambique
                </Dropdown.Toggle>

                <Dropdown.Menu>
                  <Dropdown.Item href="#/action-1">
                    <div className="kenflag"></div>Kenya
                  </Dropdown.Item>
                  <Dropdown.Item href="#/action-2">
                    <div className="sudflag"></div>Sudan
                  </Dropdown.Item>
                </Dropdown.Menu>
              </Dropdown> */}
        <Select
          className="selectDropdown selectDropdownCountry"
          name="Country"
          placeholder={t("Country")}
          options={masterCountryList}
          isDisabled={true}
          // options={[{ value: "Select", label: "Please select country" },
          // ...masterCountryList]}
          value={selectedCountry}
          onChange={(e) => setselectedCountry(e)}
        />
      </div>
      <div className="col">
        <p className="headerdropdowntitle">Province</p>
        {/* <Dropdown>
                <Dropdown.Toggle variant="success" id="dropdown-basicsecond">
                  Please select province
                </Dropdown.Toggle>

                <Dropdown.Menu>
                  <Dropdown.Item href="#/action-1">Kenya</Dropdown.Item>
                  <Dropdown.Item href="#/action-2">Sudan</Dropdown.Item>
                </Dropdown.Menu>
              </Dropdown> */}
        <Select
          name="Province"
          className="selectDropdown"
          type="multiple"
          isDisabled={masterProvinceList.length === 1}
          placeholder={t("Province")}
          value={selectedProvince}
          onChange={(e) => setselectedProvince(e)}
          options={[
            { value: "Select", label: t("Please select province") },
            ...masterProvinceList,
          ]}
        />
      </div>
      <div className="col">
        <p className="headerdropdowntitle">{t("District")}</p>
        <Select
          className="selectDropdown"
          name="District"
          placeholder={t("District")}
          value={selectedDistrict}
          onChange={(e) => setselectedDistrict(e)}
          options={[
            { value: "Select", label: t("Please select district") },
            ...masterDistrictList,
          ]}
        />
      </div>

      <div className="col">
        <div className="resetFilterWrapper">
          <p className="headerdropdowntitle">From</p>
        </div>
        <Form.Control
          type="date"
          name="fromdate"
          value={fromDate}
          onChange={({ target }) => {
            setfromDate(target.value);
          }}
        />
      </div>
      {fromDate !== "" ? (
        <div className="col">
          <div className="resetFilterWrapper">
            <p className="headerdropdowntitle">To</p>
          </div>

          {/* <Form.Control type="date" placeholder="name@example.com" /> */}

          <Form.Control
            className={toDate == "" ? "errorMsginput" : ""}
            type="date"
            name="todate"
            value={toDate}
            onChange={({ target }) => {
              settoDate(target.value);
            }}
          />
          {toDate == "" ? (
            <div className="resetFilterWrapper">
              <p className="errorMsg">Please select end date!</p>
            </div>
          ) : (
            ""
          )}
        </div>
      ) : (
        ""
      )}
    </div>
  );
};

const mapStateToProps = ({
  communityData,
  selectedLang,
  globalFilters,
  downloadPdfReducer,
}) => {
  return {
    UUID: communityData.communityId,
    languageId: selectedLang.languageId,
    globalFilters: globalFilters,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    roleId: communityData.roleId ? communityData.roleId : "",
    downloadPdfReducer: downloadPdfReducer,
  };
};
export default connect(mapStateToProps, {})(NewFilter);
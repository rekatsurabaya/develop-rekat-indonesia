import React, { useEffect, useState } from "react";
import {
  Container,
  Row,
  Col,
  Button,
  Table,
  Tab,
  Nav,
  Form,
  InputGroup,
} from "react-bootstrap";
import Select from "react-select";
import DropdownTreeSelect from "react-dropdown-tree-select";
import "react-dropdown-tree-select/dist/styles.css";
import { Card, CardBody } from "reactstrap";
import { useSelector } from "react-redux";
import * as URL from "../../services/urls";
import API from "../../services";
import InputComponent from "../../components/Custom/InputComponent";
import { useTranslation } from "react-i18next";
import PdfLoader from "../../components/loaders/PdfLoader";
import { successWarning } from "../../components/core/errorhandling";
import { masterCountry } from "../../services/CommunitySpecific";

function MasterLocation() {
  const UUID = useSelector((state) =>
    state.communityData.communityId ? state.communityData.communityId : null
  );
  const userName = useSelector((state) =>
    state.communityData.userName ? state.communityData.userName : null
  );
  const roleId = useSelector((state) =>
    state.communityData.roleId ? state.communityData.roleId : ""
  );
  const [loading, setLoading] = useState(false);
  const [masterCountryData, setMasterCountryData] = useState([]);
  const [masterProvinceData, setMasterProvinceData] = useState([]);
  const [masterDistrictData, setMasterDistrictData] = useState([]);

  // ================Country States=======================
  const [masterCountryList, setMasterCountryList] = useState([]);
  const [selectedCountry, setSelectedCountry] = useState("");
  const [countryAliasName, setCountryAliasName] = useState("");
  const [countryIsoCode, setCountryIsoCode] = useState("");
  const [countryIsoCode2, setCountryIsoCode2] = useState("");
  const [countryEditedData, setCountryEditedData] = useState("");
  let countryAliasNameArr = [];
  countryAliasNameArr.push(countryAliasName);

  // ================Province States=======================
  const [masterProvinceList, setMasterProvinceList] = useState([]);
  const [selectedProvince, setSelectedProvince] = useState("");
  const [provinceAliasName, setProvinceAliasName] = useState("");
  const [provinceIsoCode, setProvinceIsoCode] = useState("");
  const [provinceIsoCode2, setProvinceIsoCode2] = useState("");
  const [provinceEditedData, setProvinceEditedData] = useState("");

  let provinceAliasNameArr = [];
  provinceAliasNameArr.push(provinceAliasName);

  // ================District States=======================
  const [masterDistrictList, setMasterDistrictList] = useState([]);
  const [selectedDistrict, setSelectedDistrict] = useState("");
  const [districtAliasName, setDistrictAliasName] = useState("");
  const [districtIsoCode, setDistrictIsoCode] = useState("");
  const [districtIsoCode2, setDistrictIsoCode2] = useState("");
  const [districtEditedData, setDistrictEditedData] = useState("");
  let districtAliasNameArr = [];
  districtAliasNameArr.push(districtAliasName);

  //==================Table Data States========================
  const [countryTableData, setCountryTableData] = useState("");
  const [provinceTableData, setProvinceTableData] = useState("");
  const [districtTableData, setDistrictTableData] = useState("");

  const [t] = useTranslation();

  useEffect(() => {
    getCountryTableData();
    getProvinceTableData();
    getDistrictTableData();
  }, []);

  useEffect(() => {
    // getMasterCountryList();
    getMasterCountryData();
  }, []);

  const getMasterCountryData = () => {
    let oRequest = {
      communityId: UUID,
      levelId: 1,
      roleId: roleId,
      isDefaultFilters: true,
    };

    API.post(URL.getMasterCountryByCommunityIDandLevelIdandIso, oRequest)
      .then(({ data }) => {
        let countryArr = [];

        data &&
          data.data.forEach((item, index) => {
            countryArr = [
              ...countryArr,
              {
                value: item.id,
                label: item.countryname,
                details: item,
                comId: item.communityId,
              },
            ];
          });
        console.log("countryArr>>>", Array.isArray(countryArr));
        setMasterCountryData(countryArr);
      })
      .catch((err) => {
        // handle error
      });
  };

  const getMasterProvinceData = (countryId) => {
    let oRequest = {
      countryid: countryId,
    };

    API.post(URL.getMasterProvinceByCountryId, oRequest)
      .then(({ data }) => {
        data &&
          data.data.forEach((item, index) => {
            let obj = {
              value: item.id,
              label: item.provincename,
              details: item,
            };
            setMasterProvinceData((prevArr) => [...prevArr, obj]);
          });
      })
      .catch((err) => {
        // handle error
      });
  };

  const getMasterDistrictData = (provinceId, countryid) => {
    let oRequest = {
      countryid: countryid,
      provinceid: provinceId,
    };

    API.post(URL.getMasterDistrictByCountryIdAndProvinceId, oRequest)
      .then(({ data }) => {
        data &&
          data.data.forEach((item, index) => {
            let obj = {
              value: item.id,
              label: item.districtname,
              details: item,
            };
            setMasterDistrictData((prevArr) => [...prevArr, obj]);
          });
      })
      .catch((err) => {
        // handle error
      });
  };

  const getMasterCountryList = () => {
    API.get(URL.getMasterCountryList)
      .then(({ data }) => {
        let finalData = data.data;
        let filterIsActive =
          finalData && finalData.filter((item, index) => item.isActive == true);
        filterIsActive &&
          filterIsActive.forEach((item, index) => {
            let obj = {
              value: item.id,
              label: item.countryname,
              details: item,
            };
            setMasterCountryList((prevArr) => [...prevArr, obj]);
          });
      })
      .catch((err) => {
        // handle error
      });
  };

  const getMasterProvinceList = async (e) => {
    let oRequest = {
      countryid: e?.details?.countryid,
    };

    await API.post(URL.getMasterProvinceByCountryId, oRequest)
      .then(({ data }) => {
        let finalData = data.data;
        let filterIsActive =
          finalData && finalData.filter((item, index) => item.isActive == true);
        setMasterProvinceList([]);
        setMasterDistrictList([]);
        // setSelectedProvince("")
        filterIsActive &&
          filterIsActive.forEach((item, index) => {
            let obj = {
              value: item.id,
              label: item.provincename,
              details: item,
            };
            setMasterProvinceList((prevArr) => [...prevArr, obj]);
          });
      })
      .catch((err) => {
        // handle error
      });
  };

  const getMasterDistrictList = (e) => {
    let oRequest = {
      countryid: selectedCountry?.details?.countryid,
      provinceid: e?.details?.provinceid,
    };
    API.post(URL.getMasterDistrictByCountryIdAndProvinceId, oRequest)
      .then(({ data }) => {
        let finalData = data.data;
        setMasterDistrictList([]);
        // setSelectedDistrict("")
        let filterIsActive =
          finalData && finalData.filter((item, index) => item.isActive == true);
        filterIsActive &&
          filterIsActive.forEach((item, index) => {
            let obj = {
              value: item.id,
              label: item.districtname,
              details: item,
            };
            setMasterDistrictList((prevArr) => [...prevArr, obj]);
          });
      })
      .catch((err) => {
        // handle error
      });
  };

  const handleCountryOnChange = (data) => {
    getMasterProvinceData(data?.details?.countryid);
  };

  const handleProvinceChange = (data) => {
    getMasterDistrictData(data?.details?.provinceid, data?.details?.countryid);
  };

  const handleAddMasterCountry = () => {
    console.log("countryAliasNameArr>>>", countryAliasNameArr);
    if (!selectedCountry) {
      successWarning("", t("Please select country."));
      return;
    }
    if (
      countryAliasNameArr[0] == "" ||
      countryIsoCode == "" ||
      countryIsoCode2 == ""
    ) {
      successWarning("", "Please provide all required configurations.");
      return;
    }

    setLoading(true);
    let oRequest = {
      communityId: UUID,
      countryaliasname: countryAliasNameArr[0].split(","),
      countryid: selectedCountry?.details?.countryid,
      countryisocode: countryIsoCode,
      countryisocode2: countryIsoCode2,
      countryname: selectedCountry?.label,
      // id: 0,
      isActive: true,
      levelId: 1,
      userName: userName,
    };

    let editedRequest = {
      communityId: UUID,
      countryaliasname: countryAliasNameArr[0].split(","),
      countryid: selectedCountry?.details?.countryid,
      countryisocode: countryIsoCode,
      countryisocode2: countryIsoCode2,
      countryname: selectedCountry?.label,
      id: selectedCountry?.id,
      isActive: true,
      levelId: 1,
      userName: userName,
    };

    console.log("oRequest>>", selectedCountry);
    API.post(
      URL.addOrUpdateMasterCountry,
      countryEditedData ? editedRequest : oRequest
    )
      .then(({ data }) => {
        if (data.status == 200) {
          getCountryTableData();
          handleClearAllData();
        }
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        // handle error
      });
  };

  const handleAddMasterProvince = () => {
    if (!selectedCountry) {
      successWarning("", t("Please select country."));
      return;
    }
    if (!selectedProvince) {
      successWarning("", t("Please select province."));
      return;
    }
    if (
      provinceAliasNameArr[0] == "" ||
      provinceIsoCode == "" ||
      provinceIsoCode2 == ""
    ) {
      successWarning("", "Please provide all required configurations.");
      return;
    }
    setLoading(true);

    let oRequest = {
      communityId: UUID,
      countryid: selectedCountry?.details?.countryid,
      createdBy: "admin",
      isActive: true,
      lastModifiedBy: "admin",
      levelId: 2,
      provincealiasname: provinceAliasNameArr[0].split(","),
      provinceid: selectedProvince?.details?.provinceid,
      provinceisocode: provinceIsoCode,
      provinceisocode2: provinceIsoCode2,
      provincename: selectedProvince?.label,
      userName: userName,
      countryName: selectedCountry?.details?.countryname,
    };

    let editedRequest = {
      communityId: UUID,
      countryid: selectedCountry?.details?.countryid,
      createdBy: "admin",
      id: selectedProvince?.id,
      isActive: true,
      lastModifiedBy: "admin",
      levelId: 2,
      provincealiasname: provinceAliasNameArr[0].split(","),
      provinceid: selectedProvince?.details?.provinceid,
      provinceisocode: provinceIsoCode,
      provinceisocode2: provinceIsoCode2,
      provincename: selectedProvince?.label,
      userName: userName,
      countryName: selectedCountry?.details?.countryName,
    };

    API.post(
      URL.addOrUpdateMasterProvince,
      provinceEditedData ? editedRequest : oRequest
    )
      .then(({ data }) => {
        if (data.status == 200) {
          getProvinceTableData();
          handleClearAllData();
        }
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        // handle error
      });
  };

  const handleAddMasterDistrict = () => {
    if (!selectedCountry) {
      successWarning("", t("Please select country."));
      return;
    }
    if (!selectedProvince) {
      successWarning("", t("Please select province."));
      return;
    }
    if (!selectedDistrict) {
      successWarning("", t("Please select district."));
      return;
    }
    if (
      districtAliasNameArr[0] == "" ||
      districtIsoCode == "" ||
      districtIsoCode2 == ""
    ) {
      successWarning("", "Please provide all required configurations.");
      return;
    }
    setLoading(true);

    let oRequest = {
      communityId: UUID,
      countryid: selectedCountry?.details?.countryid,
      districtaliasname: districtAliasNameArr[0].split(","),
      districtid: selectedDistrict?.details?.districtid,
      districtisocode: districtIsoCode,
      districtisocode2: districtIsoCode2,
      districtname: selectedDistrict?.label,
      // id: 0,
      isActive: true,
      levelId: 3,
      provinceid: selectedProvince?.details?.provinceid,
      userName: userName,
      countryName: selectedCountry?.details?.countryname,
      provinceName: selectedProvince?.details?.provincename,
    };
    let editedRequest = {
      communityId: UUID,
      countryid: selectedCountry?.details?.countryid,
      districtaliasname: districtAliasNameArr[0].split(","),
      districtid: selectedDistrict?.details?.districtid,
      districtisocode: districtIsoCode,
      districtisocode2: districtIsoCode2,
      districtname: selectedDistrict?.label,
      id: selectedDistrict?.id,
      isActive: true,
      levelId: 3,
      provinceid: selectedProvince?.details?.provinceid,
      userName: userName,
      countryName: selectedCountry?.details?.countryName,
      provinceName: selectedProvince?.details?.provinceName,
    };

    API.post(
      URL.addOrUpdateMasterDistrict,
      districtEditedData ? editedRequest : oRequest
    )
      .then(({ data }) => {
        if (data.status == 200) {
          getDistrictTableData();
          handleClearAllData();
        }
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        // handle error
      });
  };

  const handleOnchangeCountry = (e) => {
    setSelectedCountry(e);
    getMasterProvinceList(e);
  };

  const handleOnchangeProvince = (e) => {
    setSelectedProvince(e);
    getMasterDistrictList(e);
  };

  const handleOnchangeDistrict = (e) => {
    setSelectedDistrict(e);
  };

  const handleClearAllData = () => {
    setSelectedCountry("");
    setCountryAliasName("");
    setCountryIsoCode("");
    setCountryIsoCode2("");

    setSelectedProvince("");
    setProvinceAliasName("");
    setProvinceIsoCode("");
    setProvinceIsoCode2("");

    setSelectedDistrict("");
    setDistrictAliasName("");
    setDistrictIsoCode("");
    setDistrictIsoCode2("");
  };

  const getCountryTableData = () => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      levelId: 1,
    };
    API.post(URL.getMasterCountryByCommunityIDandLevelIdandIso, oRequest)
      .then(({ data }) => {
        setCountryTableData(data.data);
        setLoading(false);
      })
      .catch((err) => {
        // handle error
        setLoading(false);
      });
  };

  const getProvinceTableData = () => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      levelId: 2,
    };
    API.post(URL.getMasterProvinceByCommunityIDandLevelIdandIso, oRequest)
      .then(({ data }) => {
        setProvinceTableData(data.data);
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
        // handle error
      });
  };

  const getDistrictTableData = () => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      levelId: 3,
    };
    API.post(URL.getMasterDistrictCommunitywise, oRequest)
      .then(({ data }) => {
        setDistrictTableData(data.data);
        setLoading(false);
      })
      .catch((err) => {
        // handle error
        setLoading(false);
      });
  };

  const handleEditCountryData = (editedData) => {
    document.getElementById("TopSectDiv").scrollIntoView();
    handleOnchangeCountry({
      label: editedData?.countryname,
      id: editedData?.id,
      details: { ...editedData },
    });
    setCountryEditedData(editedData);
    setCountryIsoCode(editedData?.countryisocode);
    setCountryIsoCode2(editedData?.countryisocode2);
    setCountryAliasName(editedData?.countryaliasname);
  };

  const handleEditProvinceData = (editedData) => {
    document.getElementById("TopSectDiv").scrollIntoView();
    handleOnchangeCountry({
      label: editedData?.countryName,
      id: "",
      details: { ...editedData },
    });
    handleOnchangeProvince({
      label: editedData?.provincename,
      id: editedData?.id,
      details: { ...editedData },
    });
    setProvinceEditedData(editedData);
    setProvinceIsoCode(editedData?.provinceisocode);
    setProvinceIsoCode2(editedData?.provinceisocode2);
    setProvinceAliasName(editedData?.provincealiasname);
  };

  const handleEditDistrictData = (editedData) => {
    document.getElementById("TopSectDiv").scrollIntoView();
    handleOnchangeCountry({
      label: editedData?.countryName,
      id: "",
      details: { ...editedData },
    });
    handleOnchangeProvince({
      label: editedData?.provinceName,
      id: "",
      details: { ...editedData },
    });
    handleOnchangeDistrict({
      label: editedData?.districtname,
      id: editedData?.id,
      details: { ...editedData },
    });
    setDistrictEditedData(editedData);
    setDistrictIsoCode(editedData?.districtisocode);
    setDistrictIsoCode2(editedData?.districtisocode2);
    setDistrictAliasName(editedData?.districtaliasname);
  };

  return (
    <>
      <PdfLoader isLoading={loading} />
      {/* //Main content start */}
      <div className="mapdivholder location-section" id="TopSectDiv">
        <div className="row">
          <div className="col-12 linelisttabsmainholder caseStatisticsMainholder">
            <Card className="border-0 p-0px">
              <CardBody>
                <Tab.Container id="left-tabs-example" defaultActiveKey="second">
                  <Nav variant="pills" className="mt-25px">
                    {/* <Nav.Item onClick={handleClearAllData}>
                      <Nav.Link eventKey="first">All</Nav.Link>
                    </Nav.Item> */}
                    <Nav.Item onClick={handleClearAllData} className="mx-2">
                      <Nav.Link eventKey="second">Countries</Nav.Link>
                    </Nav.Item>
                    <Nav.Item onClick={handleClearAllData} className="mx-2">
                      <Nav.Link eventKey="third">Province</Nav.Link>
                    </Nav.Item>
                    <Nav.Item onClick={handleClearAllData} className="mx-2">
                      <Nav.Link eventKey="fourth">District</Nav.Link>
                    </Nav.Item>
                  </Nav>
                  <Tab.Content className="bg-transparent mt-10px upload-data">
                    {/* <Tab.Pane eventKey="first">
                      <Container className="location-master mt-25px mb-20px">
                        <Row>
                          <Col lg="3" className="dropdown-location">
                            <p>Select Country</p>{" "}                        
                            <Select 
                            options={masterCountryData && masterCountryData}
                            onChange={(e)=>handleCountryOnChange(e)}
                            />
                          </Col>
                          <Col lg="3">
                            <p>Province</p>
                            <Select
                            options={masterProvinceData}
                            onChange={(e)=>handleProvinceChange(e)}
                            />
                          </Col>
                          <Col lg="3">
                            <p>District</p>
                            <Select 
                            options={masterDistrictData}
                            onChange={(e)=>handleProvinceChange(e)}
                            />
                          </Col>
                        </Row>

                        <div className="d-flex justify-content-end align-items-center mt-25px">
                          <Row>
                            <Col lg="6">
                              <Button variant="primary">Save</Button>{" "}
                            </Col>
                            <Col lg="6">
                              <Button variant="primary">Reset</Button>{" "}
                            </Col>
                          </Row>
                        </div>

                        <Row>
                          <Col lg="12">
                            <Table striped bordered hover className="mt-25px">
                              <thead>
                                <tr>
                                  <th>Countries</th>
                                  <th>Provinces</th>
                                  <th>Districts</th>
                                  <th>User Name</th>
                                  <th>DateTime</th>
                                  <th>Actions</th>
                                </tr>
                              </thead>
                              <tbody>
                                <tr>
                                  <td>abcd</td>
                                  <td>Testmain21</td>
                                  <td>Testmain</td>
                                  <td>user123</td>
                                  <td>01/10/2023 08:30</td>
                                  <td>
                                    <i class="fas fa-edit cursor-pointer"></i>
                                  </td>
                                </tr>
                                <tr>
                                  <td>test</td>
                                  <td>Testmain123 </td>
                                  <td>Testmain</td>
                                  <td>admin456 </td>
                                  <td>02/10/2023 10:45 </td>
                                  <td>
                                    <i class="fas fa-edit cursor-pointer"></i>
                                  </td>
                                </tr>
                                <tr>
                                  <td>test12</td>
                                  <td>Testmain098</td>
                                  <td>Testmain</td>
                                  <td>testuser21 </td>
                                  <td>03/10/2023 12:15</td>
                                  <td>
                                    <i class="fas fa-edit cursor-pointer"></i>
                                  </td>
                                </tr>
                                <tr>
                                  <td>test123</td>
                                  <td>Testmain678</td>
                                  <td>Testmain</td>
                                  <td>test21</td>
                                  <td>04/10/2023 14:00</td>
                                  <td>
                                    <i class="fas fa-edit cursor-pointer"></i>
                                  </td>
                                </tr>
                                <tr>
                                  <td>test</td>
                                  <td>Testmain34</td>
                                  <td>Testmain</td>
                                  <td>samir90</td>
                                  <td>05/10/2023 15:30 </td>
                                  <td>
                                    <i class="fas fa-edit cursor-pointer"></i>
                                  </td>
                                </tr>
                              </tbody>
                            </Table>
                          </Col>
                        </Row>
                      </Container>
                    </Tab.Pane> */}

                    <Tab.Pane eventKey="second">
                      <Container className="location-master mt-25px mb-20px">
                        <Row>
                          <Col lg="3">
                            <p>Country</p>{" "}
                            {/* <InputComponent 
                            placeholder={t("Country")}
                            onChange={(e)=>setCountryName(e.target.value)}
                            value={countryName}
                            /> */}
                            {masterCountry.includes(UUID) ? (
                              <Select
                                options={masterCountryData}
                                onChange={(e) => handleOnchangeCountry(e)}
                                value={selectedCountry}
                              />
                            ) : (
                              <Select
                                options={masterCountryData.slice(0, 1)}
                                onChange={(e) => handleOnchangeCountry(e)}
                                value={selectedCountry}
                              />
                            )}
                          </Col>
                          <Col lg="3">
                            <p>Alias</p>{" "}
                            <InputComponent
                              placeholder={t("Alias")}
                              onChange={(e) =>
                                setCountryAliasName(e.target.value)
                              }
                              value={countryAliasName.toString()}
                            />
                          </Col>
                          <Col lg="3">
                            <p>Isocode</p>{" "}
                            <InputComponent
                              placeholder={t("Isocode")}
                              onChange={(e) =>
                                setCountryIsoCode(e.target.value)
                              }
                              value={countryIsoCode}
                            />
                          </Col>
                          <Col lg="3">
                            <p>Isocode2</p>{" "}
                            <InputComponent
                              placeholder={t("Isocode2")}
                              onChange={(e) =>
                                setCountryIsoCode2(e.target.value)
                              }
                              value={countryIsoCode2}
                            />
                          </Col>
                        </Row>

                        <div className="d-flex justify-content-end align-items-center mt-25px">
                          <Row>
                            <Col lg="6">
                              <Button
                                variant="primary"
                                onClick={handleAddMasterCountry}
                              >
                                Save
                              </Button>{" "}
                            </Col>
                            <Col lg="6">
                              <Button
                                variant="primary"
                                onClick={handleClearAllData}
                              >
                                Reset
                              </Button>{" "}
                            </Col>
                          </Row>
                        </div>

                        <Row>
                          <Col lg="12">
                            <Table striped bordered hover className="mt-25px">
                              <thead>
                                <tr>
                                  <th>Countries</th>
                                  <th>Alias name</th>
                                  <th>User Name</th>
                                  <th>Isocode</th>
                                  <th>Isocode2</th>
                                  <th>Actions</th>
                                </tr>
                              </thead>
                              <tbody>
                                {countryTableData &&
                                  countryTableData.map((data, index) => {
                                    return (
                                      <tr key={index}>
                                        <td>{data?.countryname}</td>
                                        <td>
                                          {data.countryaliasname.toString()}
                                        </td>
                                        <td>{data?.userName}</td>
                                        <td>{data?.countryisocode}</td>
                                        <td>{data?.countryisocode2}</td>
                                        <td>
                                          <i
                                            class="fas fa-edit cursor-pointer"
                                            onClick={(e) =>
                                              handleEditCountryData(data)
                                            }
                                          ></i>
                                        </td>
                                      </tr>
                                    );
                                  })}
                              </tbody>
                            </Table>
                          </Col>
                        </Row>
                      </Container>
                    </Tab.Pane>

                    <Tab.Pane eventKey="third">
                      <Container className="location-master mt-25px mb-20px">
                        <Row>
                          <Col lg="3" className="dropdown-location">
                            <p>Select Country</p>{" "}
                            <Select
                              options={masterCountryList && masterCountryList}
                              onChange={(e) => handleOnchangeCountry(e)}
                              value={selectedCountry}
                            />
                          </Col>
                        </Row>
                        <Row className="mt-3">
                          <Col lg="3">
                            <p>Province</p>
                            <Select
                              options={masterProvinceList && masterProvinceList}
                              onChange={(e) => handleOnchangeProvince(e)}
                              value={selectedProvince}
                            />
                          </Col>
                          <Col lg="3">
                            <p>Alias</p>{" "}
                            <InputComponent
                              placeholder={t("Alias")}
                              onChange={(e) =>
                                setProvinceAliasName(e.target.value)
                              }
                              value={provinceAliasName}
                            />
                          </Col>
                          <Col lg="3">
                            <p>Isocode</p>{" "}
                            <InputComponent
                              placeholder={t("Isocode")}
                              onChange={(e) =>
                                setProvinceIsoCode(e.target.value)
                              }
                              value={provinceIsoCode}
                            />
                          </Col>
                          <Col lg="3">
                            <p>Isocode2</p>{" "}
                            <InputComponent
                              placeholder={t("Isocode 2")}
                              onChange={(e) =>
                                setProvinceIsoCode2(e.target.value)
                              }
                              value={provinceIsoCode2}
                            />
                          </Col>
                        </Row>
                        {/* <Row className="mt-3">
                        
                        </Row> */}

                        <div className="d-flex justify-content-end align-items-center mt-25px">
                          <Row>
                            <Col lg="6">
                              <Button
                                variant="primary"
                                onClick={handleAddMasterProvince}
                              >
                                Save
                              </Button>{" "}
                            </Col>
                            <Col lg="6">
                              <Button
                                variant="primary"
                                onClick={handleClearAllData}
                              >
                                Reset
                              </Button>{" "}
                            </Col>
                          </Row>
                        </div>

                        <Row>
                          <Col lg="12">
                            <Table striped bordered hover className="mt-25px">
                              <thead>
                                <tr>
                                  <th>Countries</th>
                                  <th>Provinces</th>
                                  <th>Alias name</th>
                                  <th>User Name</th>
                                  <th>Isocode</th>
                                  <th>Isocode2</th>
                                  <th>Actions</th>
                                </tr>
                              </thead>
                              <tbody>
                                {provinceTableData &&
                                  provinceTableData.map((data, index) => {
                                    return (
                                      <tr key={index}>
                                        <td>
                                          {data.countryName
                                            ? data.countryName
                                            : ""}
                                        </td>
                                        <td>
                                          {data.provincename
                                            ? data.provincename
                                            : ""}
                                        </td>
                                        <td>
                                          {data.provincealiasname
                                            ? data.provincealiasname.toString()
                                            : ""}
                                        </td>
                                        <td>
                                          {data.userName ? data.userName : ""}
                                        </td>
                                        <td>
                                          {data.provinceisocode
                                            ? data.provinceisocode
                                            : ""}
                                        </td>
                                        <td>
                                          {data.provinceisocode2
                                            ? data.provinceisocode2
                                            : ""}
                                        </td>
                                        <td>
                                          <i
                                            class="fas fa-edit cursor-pointer"
                                            onClick={(e) =>
                                              handleEditProvinceData(data)
                                            }
                                          ></i>
                                        </td>
                                      </tr>
                                    );
                                  })}
                              </tbody>
                            </Table>
                          </Col>
                        </Row>
                      </Container>
                    </Tab.Pane>

                    <Tab.Pane eventKey="fourth">
                      <Container className="location-master mt-25px mb-20px">
                        <Row>
                          <Col lg="3" className="dropdown-location">
                            <p>Select Country</p>{" "}
                            <Select
                              options={masterCountryList && masterCountryList}
                              onChange={(e) => handleOnchangeCountry(e)}
                              value={selectedCountry}
                            />
                          </Col>
                          <Col lg="3">
                            <p>Province</p>
                            <Select
                              options={masterProvinceList && masterProvinceList}
                              onChange={(e) => handleOnchangeProvince(e)}
                              value={selectedProvince}
                            />
                          </Col>
                        </Row>
                        {/* <Row className="mt-3">
                        
                        </Row> */}
                        <Row className="mt-3">
                          <Col lg="3">
                            <p>District</p>
                            <Select
                              options={masterDistrictList && masterDistrictList}
                              onChange={(e) => handleOnchangeDistrict(e)}
                              value={selectedDistrict}
                            />
                          </Col>
                          <Col lg="3">
                            <p>Alias</p>{" "}
                            <InputComponent
                              placeholder={t("Alias")}
                              onChange={(e) =>
                                setDistrictAliasName(e.target.value)
                              }
                              value={districtAliasName}
                            />
                          </Col>
                          <Col lg="3">
                            <p>Isocode</p>{" "}
                            <InputComponent
                              placeholder={t("Isocode")}
                              onChange={(e) =>
                                setDistrictIsoCode(e.target.value)
                              }
                              value={districtIsoCode}
                            />
                          </Col>
                          <Col lg="3">
                            <p>Isocode2</p>{" "}
                            <InputComponent
                              placeholder={t("Isocode2")}
                              onChange={(e) =>
                                setDistrictIsoCode2(e.target.value)
                              }
                              value={districtIsoCode2}
                            />
                          </Col>
                        </Row>

                        <div className="d-flex justify-content-end align-items-center mt-25px">
                          <Row>
                            <Col lg="6">
                              <Button
                                variant="primary"
                                onClick={handleAddMasterDistrict}
                              >
                                Save
                              </Button>{" "}
                            </Col>
                            <Col lg="6">
                              <Button
                                variant="primary"
                                onClick={handleClearAllData}
                              >
                                Reset
                              </Button>{" "}
                            </Col>
                          </Row>
                        </div>

                        <Row>
                          <Col lg="12">
                            <Table striped bordered hover className="mt-25px">
                              <thead>
                                <tr>
                                  <th>Countries</th>
                                  <th>Provinces</th>
                                  <th>Districts</th>
                                  <th>Alias name</th>
                                  <th>User Name</th>
                                  <th>Actions</th>
                                </tr>
                              </thead>
                              <tbody>
                                {districtTableData &&
                                  districtTableData.map((data, index) => {
                                    return (
                                      <tr key={index}>
                                        <td>{data?.countryName}</td>
                                        <td>{data?.provinceName}</td>
                                        <td>{data?.districtname}</td>
                                        <td>{data?.districtaliasname}</td>
                                        <td>{data?.userName}</td>
                                        <td>
                                          <i
                                            class="fas fa-edit cursor-pointer"
                                            onClick={(e) =>
                                              handleEditDistrictData(data)
                                            }
                                          ></i>
                                        </td>
                                      </tr>
                                    );
                                  })}
                              </tbody>
                            </Table>
                          </Col>
                        </Row>
                      </Container>
                    </Tab.Pane>
                  </Tab.Content>
                </Tab.Container>
              </CardBody>
            </Card>
          </div>
        </div>
      </div>
    </>
  );
}

export default MasterLocation;

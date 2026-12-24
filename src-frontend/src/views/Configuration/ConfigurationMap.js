import React, { useState, useEffect } from "react";
import { Row, Col, Button, Form } from "react-bootstrap";
import Select from "react-select";
import API from "../../services";
import * as URL from "../../services/urls";
import { useTranslation } from "react-i18next";
import { connect } from "react-redux";
import { reloadPage } from "../../actions";
import Card from "react-bootstrap/Card";
import { showAlert, successWarning } from "../../components/core/errorhandling";
import Loader from "../../components/loaders/loader";
import ToolkitProvider, { Search } from "react-bootstrap-table2-toolkit";
import BootstrapTable from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import { MapContainer, TileLayer, GeoJSON } from "react-leaflet";
import "leaflet-dvf";
import "leaflet-geometryutil";
import { columns, locationMaster, stateMaster } from "./config";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Container,
  ButtonGroup,
} from "reactstrap";
import { logError } from "../../helper/auth";
import Tabs from "react-bootstrap/Tabs";
import Tab from "react-bootstrap/Tab";
import { Trans } from "react-i18next";
import InputComponent from "../../components/Custom/InputComponent";
import CountryModal from "./CountryModal";
import swal from "sweetalert";
import ProvinceModal from "./ProvinceModal";

const { SearchBar } = Search;

const ConfigurationMap = ({ UUID, communityData }) => {
  const [loading, setLoading] = useState(true);
  const [selectLevel, setSelectedLevel] = useState([
    { label: "Country", value: "1" },
    { label: "Province", value: "2" },
  ]);
  const [selectCountry, setSelecteCountry] = useState([]);
  const [selectProvince, setSelecteProvince] = useState([]);
  const [isCountrySelected, setIsCountrySelected] = useState(false);
  const [isProvinceSelected, setIsProvinceSelected] = useState(false);
  const [selectedCountry, setSelectedCountry] = useState(null);
  const [selectedProvince, setSelectedProvince] = useState(null);
  const [setFile, setSelectedFile] = useState(null);
  const [geoJsonPath, setGeoJsonPath] = useState(null);
  const [openMapModal, setopenMapModal] = useState(false);
  const [tableData, settableData] = useState([]);
  const [noDataText, setnoDataText] = useState("Loading");
  const [reload, setReload] = useState(false);
  const [mapDefaultZoom, setMapZoom] = useState(2);
  const [mapDefaultCenter, setMapCenter] = useState([-9.1010475, 124.8822442]);
  const [geojsonFile, setgeojsonFile] = useState(null);
  const [drillDownData, setDrillDownData] = useState([]);
  const [provincemap, setprovincemap] = useState(null);
  const [rangeScalesLow, setrangeScalesLow] = useState(null);
  const [rangeScalesHigh, setrangeScalesHigh] = useState(null);
  const [countryTableData, setCountryTableData] = useState([]);
  const [countryModalOpen, setCountryModalOpen] = useState(false);
  const [locationactionType, setLocationactionType] = useState("Add");
  const [dropDownLevel, setDropDownLevel] = useState("1");
  const [stateTableData, setStateTableData] = useState([]);
  const [selectedCountryData, setSelectedCountryData] = useState({});

  const [provinceModalOpen, setProvinceModalOpen] = useState(false);
  const [selectedProvinceData, setSelectedProvinceData] = useState({});

  const [t] = useTranslation();

  let tempArray = [];
  let txtData = [];
  let tempClist = [];
  let JsonPath = null;

  useEffect(() => {
    getCountryData();
  }, []);

  const getCountryData = () => {
    let oRequest = { communityId: UUID, levelId: 1 };
    API.post(URL.getMasterCountryByCommunityIDandLevelIdandIso, oRequest)
      .then((res) => {
        setLoading(false);
        if (res && res.data && Array.isArray(res.data.data)) {
          let tempList = [];
          res.data.data.forEach((e) => {
            tempList.push({
              value: e.countryid,
              label: e.countryname,
              obj: e,
            });
          });

          setCountryTableData(res.data.data);
          setSelecteCountry(tempList);
        }
      })
      .catch((e) => {
        setLoading(false);
        console.log(e);
      });
  };

  useEffect(() => {
    if (selectedCountry) {
      getProivnceByCountry(selectedCountry);
    }
  }, [selectedCountry]);

  const getProivnceByCountry = (country) => {
    let oRequest = {
      communityId: UUID,
      countryId: country.value,
      levelId: 2,
    };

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

          setStateTableData(res.data.data);
          setSelecteProvince(tempList);
        }
      })
      .catch((e) => {
        setLoading(false);
        console.log(e);
      });
  };

  const handleFileChange = () => {
    setLoading(true);
    const dataForm = new FormData();
    dataForm.append("communityId", UUID);
    dataForm.append("country", selectedCountry.obj.countryisocode);
    dataForm.append(
      "district",
      isProvinceSelected ? selectedProvince.obj.provinceisocode : "null"
    );
    dataForm.append("geojsonfile", setFile);
    API.post(URL.uploadFile, dataForm, {
      headers: { "Content-Type": `multipart/form-data` },
    })
      .then(({ data }) => {
        if (data && data.status === 200) {
          setLoading(false);
          setReload(true);
          successWarning(t(data.message), "");
          setTimeout(() => {
            window.location.reload();
          }, 1000);
        } else {
          showAlert();
        }
      })
      .catch((err) => {
        showAlert();
      });
  };

  useEffect(() => {
    API.post(URL.getUploadDetails, { communityId: UUID })
      .then(({ data }) => {
        setReload(false);
        settableData(data.data);
        setnoDataText(t("No data found"));
        setLoading(false);
      })
      .catch((e) => {});
  }, [UUID]);

  useEffect(() => {
    if (geojsonFile) {
      let province = (
        <>
          <GeoJSON key={1} data={geojsonFile}></GeoJSON>
        </>
      );
      setprovincemap(province);
    }
  }, [geojsonFile]);

  const getJsonFromUrlAsync = (gjsonpath = null, flag = false) => {
    //console.log(gjsonpath);
    return new Promise(async (resolve, reject) => {
      JsonPath = gjsonpath;
      try {
        let url = JsonPath.geojsonpath.split("/");
        //console.log(url);
        if (url.length > 4) {
          //let finalURL = `${URL.baseUrl}/test/shapes/global/${url[7]}`;
          let finalURL = `${URL.baseUrl}`;

          for (var i in url) {
            if (i > 3) {
              finalURL += `/${url[i]}`;
            }
          }

          const response = await fetch(finalURL);
          const responseJson = await response.json();
          let obj = {
            type: "FeatureCollection",
            crs: {
              type: "name",
              properties: { name: "urn:ogc:def:crs:OGC:1.3:CRS84" },
            },
            features: [],
          };
          responseJson.features.forEach((x) => {
            return obj.features.push(x);
          });

          setgeojsonFile(obj);
          resolve(true);
        }
      } catch (error) {
        const errorObj = {
          component: "ConfigurationMap",
          method: "getJsonFromUrlAsync",
          error: error,
        };
        logError(errorObj);
      }
    });
  };

  // Table Section
  const paginationOption = {
    page: 1, // which page you want to show as default
    sizePerPageList: [
      {
        text: "50",
        value: 50,
      },
      {
        text: "100",
        value: 100,
      },
      {
        text: "All",
        value: tableData.length,
      },
    ], // you can change the dropdown list for size per page
    sizePerPage: 20, // which size per page you want to locate as default
    pageStartIndex: 1, // where to start counting the pages
    paginationSize: 3, // the pagination bar size.
    prePageText: t("Prev"), // Previous page button text
    nextPageText: t("Next"), // Next page button text
    firstPageText: t("First"), // First page button text
    lastPageText: t("Last"), // Last page button text
    showTotal: true,
    // sizePerPageOptionRenderer,
  };

  const sizePerPageOptionRenderer = ({ text, page, onSizePerPageChange }) => (
    <li key={text} role="presentation" className="dropdown-item">
      {
        // eslint-disable-next-line
        <a
          href="#"
          tabIndex="-1"
          role="menuitem"
          data-page={page}
          onMouseDown={(e) => {
            e.preventDefault();
            onSizePerPageChange(page);
          }}
        >
          {text}
        </a>
      }
    </li>
  );

  const renderTableColumn = () => {
    let updatedColumns = [];
    updatedColumns = columns.map((col, index) => {
      return col;
    });
    updatedColumns = [
      ...updatedColumns,
      {
        dataField: "geojsonpath",
        text: "View Shape File",
        sort: false,
        formatter: (rowContent, row) => {
          return (
            <div
              className="text-center"
              onClick={() => viewGeoJsonFile(rowContent, row)}
            >
              <i className="fas fa-map-marked-alt"></i>
            </div>
          );
        },
      },
    ];
    return updatedColumns;
  };

  const viewGeoJsonFile = async (rowContent, row) => {
    let updatejson = await getJsonFromUrlAsync(row);
    if (updatejson) handleMapToggleModal();
  };

  const handleMapToggleModal = () => {
    setopenMapModal(!openMapModal);
  };

  const setLevel = (e) => {
    const levelSettings = {
      1: { isCountrySelected: true, isProvinceSelected: false },
      2: { isCountrySelected: true, isProvinceSelected: true },
    };

    const settings = levelSettings[e.value] || {
      isCountrySelected: false,
      isProvinceSelected: false,
    };

    setDropDownLevel(e.value);
    setIsCountrySelected(settings.isCountrySelected);
    setIsProvinceSelected(settings.isProvinceSelected);
  };

  const changeImgHandler = ({ target }) => {
    setSelectedFile(null);
    setSelectedFile(target.files[0]);
  };

  const closeModel = () => {
    setopenMapModal(!openMapModal);
    // window.location.reload();
  };

  //Country functions - Start
  const handleCountryModalToggle = () => {
    setCountryModalOpen(!countryModalOpen);
  };

  const addMasterCountryLocation = () => {
    setLocationactionType("Add");
    setSelectedCountryData({});
    setCountryModalOpen(!countryModalOpen);
  };

  const editCountryDetail = (cell, row, rowIndex, formatExtraData) => {
    setLocationactionType("Edit");
    setSelectedCountryData(row);
    setCountryModalOpen(!countryModalOpen);
  };

  const CountryTablePaginationOption = {
    page: 1, // which page you want to show as default
    sizePerPageList: [
      {
        text: "50",
        value: 50,
      },
      {
        text: "100",
        value: 100,
      },
      {
        text: "All",
        value: countryTableData.length,
      },
    ], // you can change the dropdown list for size per page
    sizePerPage: 5, // which size per page you want to locate as default
    pageStartIndex: 1, // where to start counting the pages
    paginationSize: 3, // the pagination bar size.
    prePageText: t("Prev"), // Previous page button text
    nextPageText: t("Next"), // Next page button text
    firstPageText: t("First"), // First page button text
    lastPageText: t("Last"), // Last page button text
    showTotal: true,
    // sizePerPageOptionRenderer,
  };

  const renderCountryLocationTableColumn = () => {
    let updatedColumns = [];
    updatedColumns = locationMaster.map((col, index) => {
      if (col.dataField === "action") {
        col.text = t("Action");
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <>
                <button
                  className="btn btn-info"
                  onClick={() => {
                    editCountryDetail(cell, row, rowIndex, formatExtraData);
                  }}
                >
                  {t("Edit")}
                </button>
              </>
            );
          },
        };
      }
      return col;
    });

    return updatedColumns;
  };

  const submitCountryData = (p_val) => {
    setLoading(true);
    let oRequest = {
      id: p_val.id ? p_val.id : "",
      countryid: p_val.countryid,
      communityId: UUID,
      countryisocode: p_val.countryisocode,
      countryname: p_val.countryname,
      levelId: 1,
      countryaliasname: p_val.countryaliasname,
      isActive: true,
      countryisocode2: p_val.countryisocode2,
    };

    API.post(URL.addOrUpdateMasterCountry, oRequest)
      .then((res) => {
        setLoading(false);
        setCountryModalOpen(false);
        setSelectedCountryData({});
        getCountryData();

        swal({
          title:
            p_val.id == undefined
              ? "Master Country Added"
              : "Master Country Updated",
          text:
            p_val.id == undefined
              ? "Country added successfully"
              : "Country edited successfully",
          icon: "success",
          button: "OK",
        });
      })
      .catch((e) => {
        setLoading(false);
        console.log(e);
      });
  };
  // Country functions - End

  // Province functions - Start
  const handleProvinceModalToggle = () => {
    setProvinceModalOpen(!provinceModalOpen);
  };

  const addMasterProvinceLocation = () => {
    setProvinceModalOpen(!provinceModalOpen);
    setSelectedProvinceData({});
  };

  const editProvinceDetail = (cell, row, rowIndex, formatExtraData) => {
    setProvinceModalOpen(!provinceModalOpen);
    setSelectedProvinceData(row);
  };

  const ProvinceTablePaginationOption = {
    page: 1, // which page you want to show as default
    sizePerPageList: [
      {
        text: "50",
        value: 50,
      },
      {
        text: "100",
        value: 100,
      },
      {
        text: "All",
        value: stateTableData.length,
      },
    ], // you can change the dropdown list for size per page
    sizePerPage: 5, // which size per page you want to locate as default
    pageStartIndex: 1, // where to start counting the pages
    paginationSize: 3, // the pagination bar size.
    prePageText: t("Prev"), // Previous page button text
    nextPageText: t("Next"), // Next page button text
    firstPageText: t("First"), // First page button text
    lastPageText: t("Last"), // Last page button text
    showTotal: true,
  };

  const renderStateTableColumn = () => {
    let updatedColumns = [];
    updatedColumns = stateMaster.map((col, index) => {
      if (col.dataField === "action") {
        col.text = t("Action");
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <>
                <button
                  className="btn btn-info"
                  onClick={() => {
                    editProvinceDetail(cell, row, rowIndex, formatExtraData);
                  }}
                >
                  {t("Edit")}
                </button>
              </>
            );
          },
        };
      }
      return col;
    });

    return updatedColumns;
  };

  const submitProvinceData = (p_val) => {
    setLoading(true);
    let oRequest = {
      id: p_val.id ? p_val.id : "",
      countryid: selectedCountry.obj["countryid"],
      provinceid: p_val.provinceid,
      communityId: UUID,
      provinceisocode: p_val.provinceisocode,
      provincename: p_val.provincename,
      levelId: 2,
      provincealiasname: p_val.provincealiasname,
      isActive: true,
      //provinceisocode2: p_val.provinceisocode2,
    };

    API.post(URL.addOrUpdateMasterProvince, oRequest)
      .then((res) => {
        setLoading(false);
        setProvinceModalOpen(false);
        setSelectedProvinceData({});
        getProivnceByCountry(selectedCountry);
        swal({
          title:
            p_val.id == undefined
              ? "Master Province Added"
              : "Master Province Updated",
          text:
            p_val.id == undefined
              ? "Country Province successfully"
              : "Country Province successfully",
          icon: "success",
          button: "OK",
        });
      })
      .catch((e) => {
        setLoading(false);
        console.log(e);
      });
  };
  // Province functions - End

  return (
    <>
      <Loader isLoading={loading} />
      <Modal
        fullscreen="xl"
        isOpen={openMapModal}
        toggle={handleMapToggleModal}
      >
        <ModalHeader toggle={handleMapToggleModal}>
          {t("Geojson Shape")}

          <Button
            variant="primary"
            onClick={handleMapToggleModal}
            className="userDetailBtn"
          >
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <Container>
            <MapContainer
              //key={mapcounter}
              key={0}
              style={{
                height: "320px",
                background: "rgba(0, 0, 0, 0.0)",
                zIndex: "10",
              }}
              center={mapDefaultCenter}
              zoom={mapDefaultZoom}
              minZoom={parseInt(mapDefaultZoom) - 5}
              maxZoom={parseInt(mapDefaultZoom) + 5}
              scrollWheelZoom={false}
            >
              {
                // <TileLayer url="https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png" />
                <TileLayer url="https://{s}.tile.openstreetmap.de/{z}/{x}/{y}.png" />
              }
              {geojsonFile && <GeoJSON key={1} data={geojsonFile}></GeoJSON>}
            </MapContainer>
          </Container>
        </ModalBody>
        <ModalFooter>
          <Button type="button" onClick={closeModel}>
            Ok
          </Button>
        </ModalFooter>
      </Modal>

      {countryModalOpen && (
        <CountryModal
          isOpen={countryModalOpen}
          handleCountryModal={handleCountryModalToggle}
          submitCountryData={submitCountryData}
          selectedCountrydata={selectedCountryData}
        />
      )}
      {provinceModalOpen && (
        <ProvinceModal
          isOpen={provinceModalOpen}
          handleProvinceModal={handleProvinceModalToggle}
          submitProvinceData={submitProvinceData}
          selectedProvincedata={selectedProvinceData}
        />
      )}
      <div className="configuremap">
        <Tabs
          defaultActiveKey="configureMap"
          id="uncontrolled-tab-example"
          className="mb-3"
        >
          <Tab eventKey="configureMap" title="Configure Map" className="cfgmap">
            <div className="configfilter-page configmappage">
              <Row className="my-3 ">
                <Col xs={12}>
                  <Card className="configurecard">
                    <Card.Body className="">
                      <Col sm="12" className="mb-4">
                        <p className="headerConfigureMaptitle cumulativeheader">
                          {t("Configure shape file based on location")}
                        </p>
                        <Row className="pb-3 pt-3">
                          <Col xs={3} className="d-flex align-items-center">
                            <h4 className="">{t("Select Level")}</h4>
                          </Col>
                          <Col xs={4}>
                            <Select
                              name="contentType"
                              classNamePrefix={"my-custom-react-select"}
                              isMulti={false}
                              placeholder={t("Please Select Level")}
                              onChange={(e) => setLevel(e)}
                              options={selectLevel}
                            />
                          </Col>
                        </Row>
                        {isCountrySelected && (
                          <Row className="pb-3 pt-3">
                            <Col xs={3} className="d-flex align-items-center">
                              <h4 className="">{t("Select Location")}</h4>
                            </Col>
                            <Col xs={4}>
                              <Select
                                name="contentType"
                                classNamePrefix={"my-custom-react-select"}
                                isMulti={false}
                                placeholder={t("Please Select Location")}
                                onChange={(e) => setSelectedCountry(e)}
                                options={selectCountry}
                              />
                            </Col>
                          </Row>
                        )}
                        {isProvinceSelected && (
                          <Row className="pb-3 pt-3">
                            <Col xs={3} className="d-flex align-items-center">
                              <h4 className="">{t("Select Province")}</h4>
                            </Col>
                            <Col xs={4}>
                              <Select
                                name="contentType"
                                classNamePrefix={"my-custom-react-select"}
                                isMulti={false}
                                placeholder={t("Please Select Province")}
                                onChange={(e) => setSelectedProvince(e)}
                                options={selectProvince}
                              />
                            </Col>
                          </Row>
                        )}
                        <Row className=" pt-1">
                          <Col xs={3} className="pt-3">
                            <h4 className="">{t("Upload Shape File")}</h4>
                          </Col>
                          <Col xs={4} className="pb-1 pt-3">
                            <input
                              type="file"
                              name="logo"
                              className="communityLogo_fileupload form-control-file"
                              accept=".geojson"
                              onChange={(e) => changeImgHandler(e)}
                            />
                            <p id="sizevalidation">
                              {t("*File size should be less than 5Mb")}
                            </p>
                            <Button variant="link">{t("Clear")}</Button>
                          </Col>
                        </Row>
                      </Col>
                      {/* <Row>
                <Col>
                  <DefaultMapView
                    onMove={(e) => setcommunityLocation(e)}
                    location={communityLocation}
                  />
                </Col>
              </Row> */}
                    </Card.Body>
                    <Card.Footer className="bg-transparent text-center border-top-blue">
                      <Button
                        variant="primary"
                        onClick={(e) => handleFileChange()}
                      >
                        Submit
                      </Button>
                    </Card.Footer>
                  </Card>
                </Col>
              </Row>
              <Row>
                <Col xs={12}>
                  <Card className="border-0 m-3">
                    <Card.Body className="table_react_bootstrap responsive_table">
                      <ToolkitProvider
                        keyField="forumid"
                        data={tableData}
                        columns={renderTableColumn()}
                        search
                      >
                        {(props) => (
                          <div>
                            <Row>
                              <Col sm="12" className="text-right">
                                <SearchBar {...props.searchProps} />
                              </Col>
                            </Row>
                            <div className="py-3 text-center"></div>
                            <BootstrapTable
                              {...props.baseProps}
                              bootstrap4
                              noDataIndication={t(noDataText)}
                              pagination={paginationFactory(paginationOption)}
                              striped
                              hover
                              responsive
                              defaultSorted={[
                                {
                                  dataField: "onboarding",
                                  order: "desc",
                                },
                              ]}
                              wrapperClasses="table-responsive"
                              keyField="forumid"
                            />
                          </div>
                        )}
                      </ToolkitProvider>
                    </Card.Body>
                  </Card>
                </Col>
              </Row>
            </div>
          </Tab>
          <Tab eventKey="configureCountry" title="Configure Master Location">
            <div className="configfilter-page configmappage">
              <Row className="my-3">
                <Col xs={5}>
                  <Card className="configmastercard">
                    <Card.Body className="">
                      <Col sm="12" className="mb-4">
                        <p className="headerConfigureMaptitle cumulativeheader">
                          {t("Configure master location")}
                        </p>
                        <Row className="pb-3 pt-3">
                          <Col xs={3} className="d-flex align-items-center">
                            <h4 className="">{t("Select Level")}</h4>
                          </Col>
                          <Col xs={9}>
                            <Select
                              name="contentType"
                              classNamePrefix={"my-custom-react-select"}
                              isMulti={false}
                              placeholder={t("Please Select Level")}
                              onChange={(e) => setLevel(e)}
                              options={selectLevel}
                            />
                          </Col>
                        </Row>
                        {isCountrySelected && (
                          <Row className="pb-3 pt-3">
                            <Col xs={3} className="d-flex align-items-center">
                              <h4 className="">{t("Select Location")}</h4>
                            </Col>
                            <Col xs={9}>
                              <Select
                                name="contentType"
                                classNamePrefix={"my-custom-react-select"}
                                isMulti={false}
                                placeholder={t("Please Select Location")}
                                onChange={(e) => setSelectedCountry(e)}
                                options={selectCountry}
                              />
                            </Col>
                          </Row>
                        )}
                        {dropDownLevel === "2" && isProvinceSelected && (
                          <Row className="pb-3 pt-3">
                            <Col xs={3} className="d-flex align-items-center">
                              <h4 className="">{t("Select Province")}</h4>
                            </Col>
                            <Col xs={4}>
                              <Select
                                name="contentType"
                                classNamePrefix={"my-custom-react-select"}
                                isMulti={false}
                                placeholder={t("Please Select Province")}
                                onChange={(e) => setSelectedProvince(e)}
                                options={selectProvince}
                              />
                            </Col>
                          </Row>
                        )}
                      </Col>
                    </Card.Body>
                  </Card>
                </Col>
                {dropDownLevel === "1" && (
                  <Col xs={7}>
                    <Card className="border-0">
                      <Card.Body className="table_react_bootstrap responsive_table">
                        <ButtonGroup className="float-left">
                          <Button
                            // className="float-right"
                            color="info"
                            onClick={() => addMasterCountryLocation()}
                          >
                            <Trans>Add Country</Trans>
                          </Button>
                        </ButtonGroup>
                        <ToolkitProvider
                          keyField="forumid"
                          data={countryTableData}
                          columns={renderCountryLocationTableColumn()}
                          search
                        >
                          {(props) => (
                            <div>
                              <Row>
                                <Col sm="12" className="text-right">
                                  <SearchBar {...props.searchProps} />
                                </Col>
                              </Row>
                              <div className="py-3 text-center"></div>
                              <BootstrapTable
                                {...props.baseProps}
                                bootstrap4
                                noDataIndication={t(noDataText)}
                                pagination={paginationFactory(
                                  CountryTablePaginationOption
                                )}
                                striped
                                hover
                                responsive
                                defaultSorted={[
                                  {
                                    dataField: "onboarding",
                                    order: "desc",
                                  },
                                ]}
                                wrapperClasses="table-responsive"
                                keyField="forumid"
                              />
                            </div>
                          )}
                        </ToolkitProvider>
                      </Card.Body>
                    </Card>
                  </Col>
                )}
                {dropDownLevel === "2" && (
                  <Col xs={7}>
                    <Card className="border-0">
                      <Card.Body className="table_react_bootstrap responsive_table">
                        <ButtonGroup className="float-left">
                          <Button
                            // className="float-right"
                            color="info"
                            onClick={() => addMasterProvinceLocation()}
                          >
                            <Trans>Add State</Trans>
                          </Button>
                        </ButtonGroup>
                        <ToolkitProvider
                          keyField="forumid"
                          data={stateTableData}
                          columns={renderStateTableColumn()}
                          search
                        >
                          {(props) => (
                            <div>
                              <Row>
                                <Col sm="12" className="text-right">
                                  <SearchBar {...props.searchProps} />
                                </Col>
                              </Row>
                              <div className="py-3 text-center"></div>
                              <BootstrapTable
                                {...props.baseProps}
                                bootstrap4
                                noDataIndication={t(noDataText)}
                                pagination={paginationFactory(
                                  ProvinceTablePaginationOption
                                )}
                                striped
                                hover
                                responsive
                                defaultSorted={[
                                  {
                                    dataField: "onboarding",
                                    order: "desc",
                                  },
                                ]}
                                wrapperClasses="table-responsive"
                                keyField="forumid"
                              />
                            </div>
                          )}
                        </ToolkitProvider>
                      </Card.Body>
                    </Card>
                  </Col>
                )}
              </Row>
            </div>
          </Tab>
        </Tabs>
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData, appState }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    communityData: communityData,
    appState: appState,
  };
};

export default connect(mapStateToProps, { reloadPage })(ConfigurationMap);

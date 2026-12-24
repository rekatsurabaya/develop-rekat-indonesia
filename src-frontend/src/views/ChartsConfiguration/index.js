import React, { useState, useEffect } from "react";
import { Row, Col, Form, Button } from "react-bootstrap";
import Select from "react-select";
import API from "../../services";
import * as URL from "../../services/urls";
import { useTranslation } from "react-i18next";
import { connect } from "react-redux";
import { reloadPage } from "../../actions";
import Card from "react-bootstrap/Card";
import { showAlert, successAlert, successWarning } from "../../components/core/errorhandling";
import { chart } from "highcharts";

const ChartsConfig = ({ UUID, communityData }) => {
    const [loading, setLoading] = useState(true);
    const [communityMaster, setCommunityMaster] = useState([]);
    const [communityType, setCommunityType] = useState(undefined);
    const [pages, setPageMaster] = useState([]);
    const [page, setPage] = useState(undefined);
    const [charts, setChartMaster] = useState([]);
    const [chartVals, setCharts] = useState([]);
    const [chartConfiguration, setChartConfiguration] = useState([]);

    const [t] = useTranslation();

    useEffect(() => {
        let oCommunityList = API.post(URL.getLanguageAndMasterCommunityTypeList),
            oPageList = API.post(URL.getMasterPageList),
            oPageConfigurationRequest = { communityId: UUID },
            oPageConfigurationList = API.post(URL.getConfiguration, oPageConfigurationRequest);
        Promise.all([oCommunityList, oPageList, oPageConfigurationList]).then(([communityList, pageList, oPageConfiguration]) => {
            let aCommType = communityList.data.data.getMasterCommunityTypeList;
            let oPageList = pageList.data.data;
            setCommunityMaster(
                aCommType.map((e) => {
                    let { communityType } = e;
                    return {
                        ...e,
                        value: communityType,
                        label: communityType,
                    };
                })
            );

            setPageMaster(
                oPageList.map((e) => {
                    return {
                        ...e,
                        value: e.id,
                        label: e.pagename,
                    };
                })
            );

            if (oPageConfiguration.status == 200 && oPageConfiguration.data) {
                let pageConfiguration = oPageConfiguration.data.data.pages;
                setChartConfiguration(pageConfiguration)
            }
        }).catch(e => {
            showAlert();
        });
    }, [UUID]);

    const submit = () => {
        const charts = [];
        chartVals.forEach((x) => {
            charts.push({ "chartid": x.chartid, "chartname": x.chartname, "isVisible": true })
        })
        const oRequest = {
            "communityId": UUID,
            "pages": [{
                "pagename": page.label,
                "charts": charts
            }]
        }

        API.post(URL.addConfiguration, oRequest)
            .then((res) => {
                setPage([])
                setCharts([])
                setLoading(false);
                successAlert(`Chart configuration for page ${page.label} done successfully.`, () => {
                });
            })
            .catch((error) => {
                setLoading(false);
            });
    }

    const onSetPage = (e) => {
        const chartMaster = [];
        const selectedCharts = chartConfiguration.filter(x => x.pagename == e.label)
        const charts = pages.filter(x => x.id == e.value)
        charts[0].chart.forEach((c) => {
            chartMaster.push({
                ...c,
                value: c.chartid,
                label: c.chartname,
            })
        });
 
        const aSelectedCharts = [];
        if (selectedCharts.length > 0 && selectedCharts[0].charts) {
            selectedCharts[0].charts.forEach((c) => {
                aSelectedCharts.push({
                    ...c,
                    value: c.chartid,
                    label: c.chartname,
                })
            });

            setCharts(aSelectedCharts)
        } else {
            setCharts([])
        }

        setPage(e)
        setChartMaster(chartMaster)
    }

    return (
        <div className="configfilter-page">
            <Row className="my-3">
                <Col xs={12}>
                    <Card>
                        <Card.Body className="p-0">
                            <Col sm="12" className="mb-4">
                                <Row className="pb-3 pt-3 border-bottom-blue">
                                    <Col xs={3} className="d-flex align-items-center">
                                        <h4 className="color-white">{t("Configure charts")}</h4>
                                    </Col>
                                    {/* <Col xs={4}>
                                        <Select
                                            name="comType"
                                            placeholder={t("Please select community type")}
                                            value={communityType}
                                            onChange={(e) => setCommunityType(e)}
                                            options={communityMaster}
                                        />
                                    </Col> */}
                                </Row>
                                <Row className="pb-3 pt-3 border-bottom-blue">
                                    <Col xs={3} className="d-flex align-items-center">
                                        <h4 className="color-white">{t("Select Page")}</h4>
                                    </Col>
                                    <Col xs={4}>
                                        <Select
                                            name="comType"
                                            placeholder={t("Please select community type")}
                                            value={page}
                                            onChange={(e) => onSetPage(e)}
                                            options={pages}
                                        />
                                    </Col>
                                </Row>
                            </Col>
                            {charts.length > 0 &&
                                <div className="col-lg-7">
                                    <div className="form-group">
                                        <label className="control-label">
                                            {t("Selected charts will be shown on page")}
                                        </label>
                                        <Select
                                            isMulti={true}
                                            name="selectedCharts"
                                            value={chartVals}
                                            onChange={e => setCharts(e)}
                                            options={charts}
                                        />
                                    </div>
                                </div>
                            }
                        </Card.Body>
                        <Card.Footer className="bg-transparent text-center border-top-blue">
                            <Button variant="primary" onClick={(e) => submit()}>
                                Submit
                            </Button>
                        </Card.Footer>
                    </Card>
                </Col>
            </Row>
        </div>
    );
};

const mapStateToProps = ({ communityData, appState }) => {
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        communityData: communityData,
        appState: appState,
    };
};

export default connect(mapStateToProps, { reloadPage })(ChartsConfig);

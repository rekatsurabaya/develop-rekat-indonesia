import React, { useEffect, useState, useRef } from "react";
import OverlayTrigger from "react-bootstrap/OverlayTrigger";
import Tooltip from "react-bootstrap/Tooltip";
import { useTranslation } from "react-i18next";
import Dropdown from "react-bootstrap/Dropdown";
import ChartComponent from "../../../components/highcharts/ChartComponent";
import API from "../../../services";
import * as URL from "../../../services/urls";
import Tree from "react-d3-tree";
import { setResetFilterFunction } from "../../../actions";
import { connect, useDispatch } from "react-redux";
import Form from "react-bootstrap/Form";
import Button from "react-bootstrap/Button";
import { toPng } from "html-to-image";
import Card from "react-bootstrap/Card";
import { DashboardOverviewPageUtils } from "../Utils/DashboardOverviewPageUtils";

const renderTooltip = (props) => (
  <Tooltip id="button-tooltip" {...props}>
    {props}
  </Tooltip>
);

function Treemap({ data, resetFilterReducer, setResetFilterFunction }) {
  const elementRef = useRef(null);
  const dispatch = useDispatch();
  const [t] = useTranslation();
  const [TreeArr, setTreeArr] = useState([]);
  const [pathwayDropdown, setPathwayDropdown] = useState("district");
  const [pathwayMasterData, setPathwayMasterData] = useState([]);
  const [SocialTree, setSocialTree] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const updatedPayload = JSON.stringify(data);
    if (
      DashboardOverviewPageUtils.getApiResponseInLocalStorage(
        URL.getSocialIndicator
      )
    ) {
      const getSocialIndicatorResponse =
        DashboardOverviewPageUtils.getApiResponseInLocalStorage(
          URL.getSocialIndicator
        );
      indicatorCall(getSocialIndicatorResponse, "district");
      setPathwayMasterData(getSocialIndicatorResponse);
    } else {
      if (Object.keys(data).length > 0) {
        let oReqIndicatorData = API.post(URL.getSocialIndicator, data);
        Promise.all([oReqIndicatorData])
          .then(([oReqIndicatorDataRes]) => {
            let indicatorDataResponse;
            if (
              oReqIndicatorDataRes.data.data.hasOwnProperty(
                "getPDFDataByCommunityIdData"
              )
            ) {
              indicatorDataResponse =
                oReqIndicatorDataRes.data.data.getPDFDataByCommunityIdData;
            } else if (
              !oReqIndicatorDataRes.data.data.hasOwnProperty(
                "getPDFDataByCommunityIdData"
              )
            ) {
              indicatorDataResponse = oReqIndicatorDataRes.data.data;
            } else {
              indicatorDataResponse = [];
            }

            if (
              indicatorDataResponse &&
              Object.keys(indicatorDataResponse).length > 0
            ) {
              indicatorCall(indicatorDataResponse, "district");
              setPathwayMasterData(indicatorDataResponse);
              DashboardOverviewPageUtils.setApiResponseInLocalStorage(
                URL.getSocialIndicator,
                indicatorDataResponse,
                data
              );
              // ls.set(updatedPayload,  JSON.stringify(indicatorDataResponse), { ttl: 120 });
              // dispatch(setCashedKeys(updatedPayload));
            }
            setLoading(false);
          })
          .catch((e) => {
            setLoading(false);
            console.log(e);
          });
      }
    }
  }, [data]);

  useEffect(() => {
    if (document.getElementsByClassName("rd3t-tree-container").length > 0) {
      for (
        var i = 0;
        i < document.getElementsByClassName("rd3t-tree-container").length;
        i++
      )
        document
          .getElementsByClassName("rd3t-tree-container")
          [i].addEventListener("click", function (e) {
            e.preventDefault();
            positionTree();
          });
    }

    var trees = document.getElementsByClassName("rd3t-g");
    if (trees.length > 0) {
      TreeArr.map((t, i) => {
        var paths = trees[i].children;
        var data = t.children;
        for (let i = 0; i < paths.length; i++) {
          if (paths[i].tagName == "path") {
            paths[i].setAttribute(
              "style",
              "opacity: 1;stroke-width:" +
                (data[i].size > 20 ? 25 : data[i].size)
            );
          } else if (paths[i].tagName == "g") {
            if (paths[i].innerHTML) {
              var title = paths[i].children[1].children[0];
              if (title.innerHTML) {
                if (!paths[i].className.baseVal.includes("node__branch")) {
                  title.setAttribute("x", "-40");
                  title.setAttribute("text-anchor", "end");
                } else {
                  title.setAttribute("x", "-40");
                  title.setAttribute("y", "50");
                  title.setAttribute("text-anchor", "middle");
                }
              }

              var desc = paths[i].children[1].children[1];
              var descchild = desc.children[0];
              if (descchild.innerHTML.split(":").length > 1) {
                var desctxt = descchild.innerHTML.split(":")[1];
                descchild.innerHTML = desctxt + "%";
                descchild.setAttribute("x", "10");
                descchild.setAttribute("text-anchor", "end");
                descchild.setAttribute("dy", "0.2em");
              }
            }
          }
        }
      });
    }
    positionTree();
  }, [TreeArr]);

  useEffect(() => {
    if (resetFilterReducer) {
      indicatorCall(pathwayMasterData, "district");
      setPathwayDropdown("district");
      setResetFilterFunction(false);
    }
  }, [resetFilterReducer]);

  function sortByKey(array, key) {
    return array.sort(function (a, b) {
      var x = a[key];
      var y = b[key];
      return x > y ? -1 : x < y ? 1 : 0;
    });
  }

  let chartAge = (item) => {
    if (true) {
      const chart8 = {
        chart: {
          type: "pie",
          height: 100,
          width: 100,
          colors: ["#000", "#ddd"],
          options3d: {
            enabled: false,
            alpha: 45,
          },
        },
        title: {
          style: {
            fontSize: "14px",
          },
          text: isNaN(item) == true ? " - " : item + "%",
          align: "center",
          verticalAlign: "middle",
          y: 14,
        },
        subtitle: {
          text: "",
        },
        credits: {
          enabled: false,
        },
        exporting: {
          enabled: false,
        },
        tooltip: {
          enabled: false,
        },
        plotOptions: {
          pie: {
            innerSize: 40,
            depth: 15,
            dataLabels: {
              enabled: false,
            },
          },
        },
        series: [
          {
            name: "Medals",
            colors: ["#36A98A", "#eae8e8"],
            data: [
              ["Germany", item],
              ["Norway", 100 - +item],
            ],
          },
        ],
      };

      return chart8;
    }
  };

  let indicatorCall = (data, type) => {
    setTreeArr([]);
    setSocialTree([]);

    let node;
    if (type == "district") {
      node = data.socialIndicatorsDistrictList;
    } else if (type == "facility") {
      node = data.socialIndicatorsFacilityList;
    }

    var len = 1;
    var indicators = data.socialIndicators;
    var indicatorskeys = Object.keys(data.socialIndicators);
    var indicatorvar = [];
    for (let i = 0; i < indicatorskeys.length; i++) {
      if (Object.keys(indicators[indicatorskeys[i]]).length > 0) {
        len = Object.keys(indicators[indicatorskeys[i]]).length;
        var arr = Object.keys(indicators[indicatorskeys[i]]);
        for (let j = 0; j < arr.length; j++) {
          if (!indicatorvar.includes(arr[j])) {
            indicatorvar.push(arr[j]);
          }
        }
      }
    }
    // indicatorvar.sort(); // commenting this because IN-5459- fromn now sequence of Screening, Testing and Tretment set from backend.
    var indicatorobj = {};
    for (let i = 0; i < indicatorvar.length; i++) {
      indicatorobj[indicatorvar[i]] = 0;
    }

    for (let i = 0; i < indicatorskeys.length; i++) {
      for (let j = 0; j < indicatorvar.length; j++) {
        if (indicatorvar[j] in indicators[indicatorskeys[i]]) {
          indicatorobj[indicatorvar[j]] =
            indicatorobj[indicatorvar[j]] +
            indicators[indicatorskeys[i]][indicatorvar[j]];
        }
      }
    }

    var total = 0;
    indicatorvar.map((i) => {
      total = total + indicatorobj[i];
    });

    var treearr = [];

    for (let i = 0; i < indicatorvar.length; i++) {
      var obj = {
        name: indicatorvar[i],
        size: Math.round((indicatorobj[indicatorvar[i]] / total) * 100),
        attributes: {
          percentage: Math.round((indicatorobj[indicatorvar[i]] / total) * 100),
        },
        children: [],
      };

      var children = [];
      for (let j = 0; j < indicatorskeys.length; j++) {
        if (indicatorvar[i] in indicators[indicatorskeys[j]]) {
          var childobj = {
            name: indicatorskeys[j],
            size: Math.round(
              (indicators[indicatorskeys[j]][indicatorvar[i]] /
                indicatorobj[indicatorvar[i]]) *
                100
            ),
            attributes: {
              percentage: Math.round(
                (indicators[indicatorskeys[j]][indicatorvar[i]] /
                  indicatorobj[indicatorvar[i]]) *
                  100
              ),
            },
            children: [],
          };
          children.push(childobj);
        }
      }
      obj.children = sortByKey(children, "size").slice(0, 3);
      treearr.push(obj);
    }
    setTreeArr(treearr);

    // var socialindicator = data.socialIndicatorsDistrictList;
    var socialindicator = node;
    var socialtree = [];
    for (var i = 0; i < treearr.length; i++) {
      var child = treearr[i].children;
      var obj = {};
      var newarr = [];
      for (var j = 0; j < child.length; j++) {
        var indicator = socialindicator[child[j].name];
        var distobj = {};
        if (treearr[i].name in indicator) {
          var districts = indicator[treearr[i].name].reduce(function (
            acc,
            curr
          ) {
            return acc[curr] ? ++acc[curr] : (acc[curr] = 1), acc;
          },
          {});
          var newarr2 = [];

          var distkey = Object.keys(districts);
          var total = 0;
          distkey.forEach((d) => {
            total = total + districts[d];
          });
          distkey.forEach((d) => {
            var newobj = {};
            newobj.name = d;
            newobj.size = Math.round((districts[d] / total) * 100);
            newarr2.push(newobj);
          });

          distobj[[child[j].name]] = sortByKey(newarr2, "size").slice(0, 3);
        }
        newarr.push(distobj);
      }
      obj[treearr[i].name] = newarr;
      socialtree.push(obj);
    }
    setSocialTree(socialtree);
  };

  function positionTree() {
    // setTimeout(() => {
    var graphs = document.getElementsByClassName("rd3t-g");
    if (graphs.length > 0) {
      for (var i = 0; i < graphs.length; i++) {
        graphs[i].setAttribute("transform", "translate(125,190) scale(1)");
      }
    }
    // }, 1000);
  }

  // creating this array to filter duplicate location with 100% value after applying filter.
  // Need to change in future

  let tempProvinceArr = [];

  const htmlToImageConvert = () => {
    toPng(elementRef.current, { cacheBust: false })
      .then((dataUrl) => {
        const link = document.createElement("a");
        link.download = "TreeMap.png";
        link.href = dataUrl;
        link.click();
      })
      .catch((err) => {
        console.log(err);
      });
  };

  return (
    <>
      <div ref={elementRef} className="row mx-0px px40py20">
        <div className="col-12 pl-0px col-md-12 col-lg-12 col-xl-12 pr-0px">
          <Card className="mb-0 border-0">
            <Card.Header className="mb-0 treeMapHeaderflex">
              <div className="treeMapHeaderWrapper col-10">
                <span
                  className="cardtitle"
                  title={t(
                    `CHALLENGES IMPACTING SCREENING TESTING AND TREATMENT`
                  )}
                >
                  {t(`CHALLENGES IMPACTING SCREENING TESTING AND TREATMENT`)}
                </span>
                <div className="tooltipdivmain">
                  <div>
                    <i
                      class="fa fa-download mr-2 cursor-pointer"
                      onClick={htmlToImageConvert}
                    ></i>
                    <OverlayTrigger
                      placement="bottom"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip(t("Challenges impacting screening, testing, treatment icon"))}>
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </div>
              </div>
              <div className="chaldropdiv col-2">
                <Dropdown>
                  <Dropdown.Toggle variant="success" id="dropdown-map">
                    {pathwayDropdown == "district"
                      ? t("District")
                      : pathwayDropdown == "facility"
                      ? t("Facility")
                      : t("District")}
                  </Dropdown.Toggle>

                  <Dropdown.Menu>
                    <Dropdown.Item
                      onClick={() => {
                        indicatorCall(pathwayMasterData, "district");
                        setPathwayDropdown("district");
                      }}
                    >
                      {t("District")}
                    </Dropdown.Item>
                    <Dropdown.Item
                      onClick={() => {
                        indicatorCall(pathwayMasterData, "facility");
                        setPathwayDropdown("facility");
                      }}
                    >
                      {t("Facility")}
                    </Dropdown.Item>
                  </Dropdown.Menu>
                </Dropdown>
              </div>
            </Card.Header>
          </Card>
        </div>
        <div className="col-6 pl-0px col-md-12 col-lg-12 col-xl-6 pr-0px bgwhite bbltenpx">
          <div className="w-100 greenpathwaydiv">
            <p className=" text-center statsnumberred treemapHeader hide">
              {t("CHALLENGES IMPACTING SCREENING TESTING AND TREATMENT")}
            </p>

            {TreeArr.length > 0 &&
              TreeArr.map((t) => {
                return (
                  <Tree
                    data={t}
                    rootNodeClassName="node__root1"
                    branchNodeClassName="node__branch"
                    leafNodeClassName="node__leaf"
                    initialDepth={1}
                    shouldCollapseNeighborNodes={false}
                    depthFactor={250}
                    zoomable={false}
                    draggable={false}
                    collapsible={false}
                    // onNodeClick={(n,e)=>reRenderNode(n,e)}
                  />
                );
              })}
          </div>
        </div>

        <div className="col-6 pr-0px col-md-12 col-lg-12 col-xl-6 pl-0px bgwhite bbrtenpx">
          <div className="w-100 rightdonutdiv">
            <p className=" text-center statsnumberred color-transparent hide">
              &nbsp;
            </p>
            <div className="greydivbg pl-0px">
              {/* <div className="row mx-0px ">
                    <div className="col-3 headervertcenter">
          <p className="redtitle">DISTRICTS</p>
        </div>
        <div className="col-9 headervertcenter">
          <p className="redtitle">TOP 3 CHALLENGES</p>
        </div>
                  </div> */}
              {pathwayDropdown &&
                SocialTree.length > 0 &&
                SocialTree.map((indicators) => {
                  return (
                    <table className="treemapTable">
                      <div className="mx-0px indicdiv">
                        {/* <div className="col-3 headervertcenter">
        <p className="mb-0 redpercentdiv">
       15%
        </p>
        <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 1</p>
        </div> */}

                        {Object.keys(indicators).length > 0 &&
                          Object.keys(indicators).map((ind) => {
                            return (
                              <>
                                {indicators[ind].length > 0 &&
                                  indicators[ind].map((dist, index) => {
                                    return (
                                      <tr className="treeMapRow">
                                        {Object.keys(dist).length > 0 &&
                                          Object.values(dist)[0].length > 0 &&
                                          Object.values(dist)[0].map((d) => {
                                            if (d.size == 100) {
                                              tempProvinceArr.push(d.name);
                                            }
                                            let target = d.name;
                                            let counter = 0;
                                            for (let arr of tempProvinceArr) {
                                              if (
                                                arr == target &&
                                                d.size == 100
                                              ) {
                                                counter++;
                                              }
                                            }
                                            return counter > 1 ||
                                              d.name == "null" ||
                                              d.name == null ? (
                                              ""
                                            ) : (
                                              <td className=" districtgraph">
                                                <div className="natchartholder circlechart">
                                                  <ChartComponent
                                                    options={chartAge(d.size)}
                                                    className=""
                                                    showBtns={false}
                                                    hideDropdown={true}
                                                  />
                                                </div>
                                                <p className="mb-0 w-100 text-center treeMapTextWrap">
                                                  {d.name}
                                                </p>
                                              </td>
                                            );
                                          })}
                                      </tr>
                                    );
                                  })}
                              </>
                            );
                          })}
                        {/* <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Stigma</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Screening contacts</p>
        </div> */}
                      </div>
                    </table>
                  );
                })}

              {/* <div className="row mx-0px ">
        <div className="col-3 headervertcenter">
        <p className="mb-0 redpercentdiv">
       13%
        </p>
        <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 2</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Drug stock out</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Stigma</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Screening contacts</p>
        </div>
        </div>
        <div className="row mx-0px ">
        <div className="col-3 headervertcenter">
        <p className="mb-0 redpercentdiv">
       12%
        </p>
        <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 3</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Drug stock out</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Stigma</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Screening contacts</p>
        </div>
        </div>
        <div className="row mx-0px ">
        <div className="col-3 headervertcenter">
        <p className="mb-0 redpercentdiv">
       11%
        </p>
        <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 4</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Drug stock out</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Stigma</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Screening contacts</p>
        </div>
        </div>
        <div className="row mx-0px ">
        <div className="col-3 headervertcenter">
        <p className="mb-0 redpercentdiv">
       9%
        </p>
        <p className="mb-0 w-100 darkgreytitlediv">DISTRICT 5</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Drug stock out</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Stigma</p>
        </div>
        <div className="col-3 ">
        <div className="natchartholder circlechart">
      <ChartComponent
                options={chart8}
                className=""
                showBtns={false}
                hideDropdown={true}
              />
      </div>
        <p className="mb-0 w-100 text-center">Screening contacts</p>
        </div>
        </div> */}
            </div>
          </div>
        </div>
      </div>
      <div className="row mx-0px disclaimerdiv">
        <div className="card-body">
          <p className="mb-0">
            {t(`The CLM dashboard data syncs automatically every 24 hours!`)}{" "}
            <i class="fas fa-sync" aria-hidden="true"></i>
            {t(
              `This allows you to analyze the data even with low internet bandwidth. Stay assured that your information is always up-to-date without manual intervention.`
            )}
          </p>
        </div>
      </div>

      <div className="row mx-0px ">
        <div className="col-12 headervertcenter px-0px footerClass">
          <div className="w-100">
            <div className="redfooterdivbg" id="redfooterdivbg">
              <div className="row mx-0px">
                <div className="col-6 footerleftdiv">
                  <p className="mb-0 text-left color-white">
                    {t(
                      "Please refer to the online dashboard for a more comprehensive view of TB community needs and how social barriers might be impacting programmatic outcomes and targets"
                    )}
                  </p>
                </div>
                <div className="col-6 pl-40px">
                  <p className=" text-left color-white">
                    {t(`Need help or have any suggestions?`)}
                  </p>
                  <div className="row contactsection">
                    <div className="col-9">
                      <div className="row">
                        <div className="col-6">
                          <Form.Control type="text" placeholder="Full Name" />
                        </div>
                        <div className="col-6">
                          <Form.Control type="email" placeholder="Email ID" />
                        </div>
                      </div>
                    </div>
                    <div className="col-3"></div>
                  </div>

                  <div className="row contactsection mt-11px">
                    <div className="col-9">
                      <div className="row">
                        <div className="col-12">
                          <Form.Control
                            type="text"
                            placeholder="Your concern or suggestions?"
                          />
                        </div>
                      </div>
                    </div>
                    <div className="col-3">
                      <Button variant="primary" type="submit">
                        {t("Send")}
                      </Button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </>
  );
}

const mapStateToProps = ({
  communityData,
  updateNavbar,
  pageFilterFlag,
  setDownloadPdf,
  resetFilterReducer,
}) => {
  return {
    communityData: communityData,
    updateNavbar: updateNavbar,
    pageFilterFlag: pageFilterFlag,
    downloadData: setDownloadPdf,
    resetFilterReducer: resetFilterReducer,
  };
};
export default connect(mapStateToProps, {
  setResetFilterFunction,
})(Treemap);

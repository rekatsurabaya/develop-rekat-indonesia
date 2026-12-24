import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import { Trans } from "react-i18next";
import _ from "lodash";
import { Card, CardBody, Button, ButtonGroup } from "reactstrap";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import API from "../../../services";
import { columns } from "./chatConfig";
import * as URL from "../../../services/urls";
import Loader from "../../../components/loaders/loader";
import moment from "moment";
import History from "./History";
import ChartComponent from "../../../components/highcharts/ChartComponent";
import { lineConfig } from "../../../components/highcharts/chartconfig";
import { useTranslation } from "react-i18next";

const { SearchBar } = Search;

const MY_USER_ID = "botResponse";

const trendOptions = [
  { name: "7 Days", value: 7 },
  { name: "30 Days", value: 30 },
  { name: "90 Days", value: 90 },
];

const BotConversations = ({ UUID }) => {
  const [loading, setLoading] = useState(false);
  const [noDataText, setnoDataText] = useState("Loading");
  const [tableData, settableData] = useState([]);
  const [checkedUser, setcheckedUser] = useState([]);
  const [isChatWidgetVisible, setChatWidgetVisible] = useState(false);
  const [messages, setMessages] = useState([]);
  const [chatAnalysis, setchatAnalysis] = useState([]);

  const [t] = useTranslation();

  useEffect(() => {
    setLoading(true);
    let oRequest = { communityId: UUID };
    API.post(URL.rasaUserList, oRequest)
      .then((res) => {
        console.log("getUserList>>", res);
        if (res.data.data == null) {
          settableData([]);
        } else {
          let aData = res.data.data,
            aTab = aData.map((e, Ind) => {
              return { ...e, index: Ind };
            });
          settableData(aTab);

          let param = {
            userId: aTab[0].userId,
            communityId: UUID,
          };
          API.post(URL.userChatDetail, param).then((res) => {
            getMessages(res.data);
            setChatWidgetVisible(true);
            setLoading(false);
          });
        }
        setLoading(false);
      })
      .catch((err) => {
        settableData([]);
        setLoading(false);
      });

    API.post(URL.chatAnalysis, oRequest)
      .then((res) => {
        if (res.data.data == null) {
        } else {
          let noOfChatUsers = [];
          let chatXAxis = [];
          res.data.data.forEach(({ userCount, date }) => {
            noOfChatUsers.push(userCount);
            chatXAxis.push(date);
          });

          let chatAnalysisSeriesData = [
            {
              name: "No. of conversations",
              data: noOfChatUsers,
            },
          ];
          let oChatAnalysisChartConf = lineConfig(
            chatAnalysisSeriesData,
            chatXAxis,
            t("Bot Conversations")
          );

          console.log("chatAnalysisData", noOfChatUsers);
          setchatAnalysis(oChatAnalysisChartConf);
        }
      })
      .catch((err) => {
        setLoading(false);
      });
  }, [UUID]);

  const getChatHistory = (cell, row, rowIndex, formatExtraData) => {
    setLoading(true);
    let param = {
      userId: row.userId,
      communityId: UUID,
    };
    API.post(URL.userChatDetail, param).then((res) => {
      setLoading(false);
    });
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
    sizePerPage: 10, // which size per page you want to locate as default
    pageStartIndex: 1, // where to start counting the pages
    paginationSize: 3, // the pagination bar size.
    prePageText: t("Prev"), // Previous page button text
    nextPageText: t("Next"), // Next page button text
    firstPageText: t("First"), // First page button text
    lastPageText: t("Last"), // Last page button text
    showTotal: true,
    sizePerPageOptionRenderer,
  };

  const getMessages = (val) => {
    var tempMessages = [];

    val.data.map((prop, key) => {
      prop.chatResponse.map((v, k) => {
        tempMessages.push({
          id: Math.random(),
          author: Object.keys(v)[1],
          message: v.botResponse,
          timestamp: new Date().getTime(),
        });
        tempMessages.push({
          id: Math.random(),
          author: Object.keys(v)[0],
          message: v.userMessage,
          timestamp: new Date().getTime(),
        });
      });
    });
    setMessages([...messages, ...tempMessages]);
  };

  const renderMessages = () => {
    let i = 0;
    let messageCount = messages.length;
    let tempMessages = [];

    while (i < messageCount) {
      let previous = messages[i - 1];
      let current = messages[i];
      let next = messages[i + 1];
      let isMine = current.author === MY_USER_ID;
      let currentMoment = moment(current.timestamp);
      let prevBySameAuthor = false;
      let nextBySameAuthor = false;
      let startsSequence = true;
      let endsSequence = true;
      let showTimestamp = true;

      if (previous) {
        let previousMoment = moment(previous.timestamp);
        let previousDuration = moment.duration(
          currentMoment.diff(previousMoment)
        );
        prevBySameAuthor = previous.author === current.author;

        if (prevBySameAuthor && previousDuration.as("hours") < 1) {
          startsSequence = false;
        }

        if (previousDuration.as("hours") < 1) {
          showTimestamp = false;
        }
      }

      if (next) {
        let nextMoment = moment(next.timestamp);
        let nextDuration = moment.duration(nextMoment.diff(currentMoment));
        nextBySameAuthor = next.author === current.author;

        if (nextBySameAuthor && nextDuration.as("hours") < 1) {
          endsSequence = false;
        }
      }

      tempMessages.push(
        <History
          key={i}
          isMine={isMine}
          startsSequence={startsSequence}
          endsSequence={endsSequence}
          showTimestamp={showTimestamp}
          data={current}
        />
      );

      // Proceed to the next message.
      i += 1;
    }

    return tempMessages;
  };

  const renderTableColumn = () => {
    /**
     * ADD EDIT BUTTON TO TABLE
     */
    let updatedColumns = [];
    updatedColumns = columns.map((col, index) => {
      if (col.dataField === "userName") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <lable>
                {" "}
                Anonymous user -{" "}
                <button
                  disabled={checkedUser.length > 0}
                  className="btn btn-info"
                  onClick={() =>
                    getChatHistory(cell, row, rowIndex, formatExtraData)
                  }
                >
                  View chat history
                </button>{" "}
                <button
                  disabled={checkedUser.length > 0}
                  className="btn btn-info ml-2"
                  onClick={() => downloadUserChat(row)}
                >
                  Download Chat
                </button>
              </lable>
            );
          },
        };
      }
      return col;
    });
    /**
     *
     */
    return updatedColumns;
  };

  const downloadChat = () => {
    setLoading(true);
    let oRequest = { communityId: UUID };
    API.post(URL.ReportGeneration, oRequest).then((res) => {
      let result = res.data.data.split("/");
      let path = "/" + result[4] + "/" + result[5];
      const link = document.createElement("a");
      link.href = URL.baseUrl + path;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      setLoading(false);
    });
  };

  const downloadUserChat = (row) => {
    setLoading(true);
    let oRequest = { userId: row.userId, communityId: UUID };
    API.post(URL.ReportGeneration, oRequest).then((res) => {
      let result = res.data.data.split("/");
      let path = "/" + result[5] + "/" + result[6];
      console.log("requestrequest", res.data.data, URL.baseUrl + path);
      const link = document.createElement("a");
      link.href = URL.baseUrl + path;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      setLoading(false);
    });
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4">
        <div className="row">
          <div className="col-12 mb-2">
            <ButtonGroup className="float-right">
              <Button color="info" onClick={() => downloadChat()}>
                <Trans>Download</Trans>
              </Button>
            </ButtonGroup>
          </div>
          <div className="col-6">
            <Card>
              <CardBody className="table_react_bootstrap responsive_table">
                <ToolkitProvider
                  keyField="username"
                  data={tableData}
                  columns={renderTableColumn()}
                  search
                >
                  {(props) => (
                    <div>
                      <SearchBar {...props.searchProps} />
                      <BootstrapTable
                        {...props.baseProps}
                        bootstrap4
                        noDataIndication={<Trans>{noDataText}</Trans>}
                        pagination={paginationFactory(paginationOption)}
                        striped
                        hover
                        responsive
                        defaultSorted={defaultSorted}
                        wrapperClasses="table-responsive"
                        keyField="username"
                      />
                    </div>
                  )}
                </ToolkitProvider>
              </CardBody>
            </Card>
          </div>
          {isChatWidgetVisible && (
            <div className="col-6 chatbox">
              <div className="message-list">
                <div className="message-list-container">{renderMessages()}</div>
              </div>
            </div>
          )}
          <div className="col-12 text-right text-white mb-3">
            {trendOptions.map(({ name, value }) => {
              return (
                <div
                  className="form-check form-check-inline"
                  key={`rd_key_${value}`}
                >
                  <input
                    className="form-check-input "
                    type="radio"
                    id={`rd_trend_${value}`}
                    // value={value}
                    // checked={trendPeriod === value}
                    // onChange={() => applyChangePeriod(value)}
                  />
                  <label
                    className="form-check-label"
                    htmlFor={`rd_trend_${value}`}
                  >
                    {t(name)}
                  </label>
                </div>
              );
            })}
          </div>
          <Card className="col-12">
            <CardBody>
              <ChartComponent
                options={chatAnalysis}
                className="h-300 overflow-auto"
              />
            </CardBody>
          </Card>
        </div>
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
  };
};

export default connect(mapStateToProps, null)(BotConversations);

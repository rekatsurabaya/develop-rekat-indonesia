import React, { useEffect, useState } from "react";
import { Button, Card } from "react-bootstrap";
import { Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import { useTranslation } from "react-i18next";
import { connect } from "react-redux";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import moment from "moment";
import API from "../../services";
import { final_config } from "../../services/firebase";
import { columns } from "./Cols";
import Loader from "../../components/loaders/loader";
const { ExportCSVButton } = CSVExport;
const { SearchBar } = Search;
const Datamodal = ({ toggleModal, isOpen, UUID }) => {
  const [t] = useTranslation();
  const dataBaseURL = `${final_config.databaseURL}/${UUID}/exception.json`;
  const [dataTable, setdataTable] = useState([]);
  const [loading, setLoading] = useState(true);
  useEffect(() => {
    API.get(dataBaseURL, { isFirebase: true })
      .then(({ data }) => {
        if (data) {
          let aData = [];
          for (let i in data) {
            let sError =
              typeof data[i].error === "object"
                ? data[i].error?.componentStack
                : data[i].error;
            let oRow = {
              id: `${aData.length}~${data[i].userid ? data[i].userid : 0}`,
              userid: data[i].userid ? data[i].userid : "",
              component: data[i].component,
              error: sError ? sError : "",
              method: data[i].method,
              manufacturer: data[i].manufacturer,
              model: data[i].model,
              platform: data[i].platform,
              serialNumber: data[i].serialNumber,
              version: data[i].version,
              timestamp: data[i].timestamp
                ? moment(data[i].timestamp).format("MMMM Do YYYY, h:mm:ss a")
                : "",
            };
            aData.push(oRow);
          }
          setdataTable(aData);
        }
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
      });
  }, []);
  return (
    <>
      <Loader isLoading={loading} />
      <Modal
        isOpen={isOpen}
        toggle={toggleModal}
        size="lg"
        className="highlightscroll"
      >
        <ModalHeader toggle={toggleModal}>{t("Data")}</ModalHeader>
        <ModalBody>
          <Card>
            <Card.Body
              className="table_react_bootstrap responsive_table"
              style={{ maxHeight: "450px", overflow: "auto" }}
            >
              <ToolkitProvider
                keyField="id"
                data={dataTable}
                columns={columns}
                exportCSV={{
                  fileName: `Analysis.csv`,
                  onlyExportFiltered: true,
                  exportAll: true,
                }}
                search
              >
                {(props) => (
                  <div>
                    <ExportCSVButton {...props.csvProps}>
                      {t("Export CSV!!")}
                    </ExportCSVButton>
                    <SearchBar {...props.searchProps} />
                    <div className="py-3 text-center"></div>
                    <BootstrapTable
                      classes="analysis-table"
                      {...props.baseProps}
                      bootstrap4
                      columns={columns}
                      noDataIndication={t("noDataText")}
                      // pagination={paginationFactory(paginationOption)}
                      striped
                      hover
                      responsive
                      defaultSorted={defaultSorted}
                      // filter={ filterFactory() }
                      wrapperClasses="table-responsive"
                      exportCSV
                    />
                  </div>
                )}
              </ToolkitProvider>
            </Card.Body>
          </Card>
        </ModalBody>
        <ModalFooter>
          <Button variant="primary" onClick={(e) => toggleModal()}>
            {t("Close")}
          </Button>
        </ModalFooter>
      </Modal>
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
  };
};

export default connect(mapStateToProps, null)(Datamodal);

import React from "react";
import {
  successAlert,
  successWarning,
} from "../../../components/core/errorhandling";
import { CustomInput } from "reactstrap";

import API from "../../../services";
import * as URL from "../../../services/urls";

const sizePerPageOptionRenderer = ({ text, page, onSizePerPageChange }) => (
  <li key={text} role="presentation" className="dropdown-item">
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
  </li>
);

const paginationOption = {
  page: 1, // which page you want to show as default
  sizePerPageList: [
    {
      text: "20",
      value: 20,
    },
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
      // value: IndicatorData.length > 0 ? IndicatorData.length : 10,
      value: 10,
    },
  ], // you can change the dropdown list for size per page
  sizePerPage: 10, // which size per page you want to locate as default
  pageStartIndex: 1, // where to start counting the pages
  paginationSize: 3, // the pagination bar size.
  prePageText: "Prev", // Previous page button text
  nextPageText: "Next", // Next page button text
  firstPageText: "First", // First page button text
  lastPageText: "Last", // Last page button text
  showTotal: true,
  sizePerPageOptionRenderer,
};

const renderTableColumn = (
  columns,
  onEditMappingDeatils,
  UUID,
  setSourceListingData
) => {
  /**
   * ADD EDIT BUTTON TO TABLE
   */
  let updatedColumns = [];
  updatedColumns = columns.map((col, index) => {
    if (col.dataField === "action") {
      return {
        ...col,
        formatter: (cell, row, rowIndex, formatExtraData) => {
          return (
            <>
              <button
                className="btn btn-info mr-2"
                onClick={() => editMappingSource(row, onEditMappingDeatils)}
              >
                Edit
              </button>
              <button
                className="btn btn-danger"
                onClick={() =>
                  deleteMasterSource(row.masterSourceId, setSourceListingData)
                }
              >
                Delete
              </button>
            </>
          );
        },
      };
    }

    if (col.dataField === "masterSourceId") {
      return {
        ...col,
        formatter: (cell, row, rowIndex, formatExtraData) => {
          return <div className="hide">{cell}</div>;
        },
      };
    }

    if (col.dataField === "isActive") {
      return {
        ...col,
        formatter: (cell, row, rowIndex, formatExtraData) => {
          return (
            <CustomInput
              key={`exampleCustomSwitch${rowIndex}`}
              type="switch"
              id={`exampleCustomSwitch${rowIndex}`}
              name={`customSwitch${rowIndex}`}
              checked={row.isActive}
              onChange={(e) =>
                changeStatusMasterSourcePayload(
                  row.masterSource,
                  row.dataSource,
                  row.masterSourceId,
                  UUID,
                  row.isActive,
                  setSourceListingData
                )
              }
            />
          );
        },
      };
    }

    return col;
  });
  return updatedColumns;
};

const editMappingSource = (row, onEditMappingDeatils) => {
  onEditMappingDeatils(
    row.masterSource,
    row.dataSource,
    row.masterSourceId,
    true
  );
};

const addMasterSourcePayload = (
  masterSource,
  DataSource,
  UUID,
  updateMasterSourceListing,
  discardEditMode
) => {
  let paylaod = {
    communityId: UUID,
    masterSource: masterSource,
    dataSource: DataSource,
  };
  API.post(URL.masterSource, paylaod)
    .then((response) => {
      getMasterSourceData(updateMasterSourceListing);
      successAlert(response.data.message);
      discardEditMode();
    })
    .catch((err) => {});
};

const updateMasterSourcePayload = (
  masterSource,
  DataSource,
  masterSourceId,
  UUID,
  discardEditMode,
  updateMasterSourceListing
) => {
  let paylaod = {
    masterSourceId: masterSourceId,
    masterSource: masterSource,
    dataSource: DataSource,
    communityId: UUID,
    isActive: true,
  };
  API.put(URL.masterSource, paylaod)
    .then((response) => {
      getMasterSourceData(updateMasterSourceListing);
      successAlert(response.data.message);
      discardEditMode();
    })
    .catch((err) => {});
};

const changeStatusMasterSourcePayload = (
  masterSource,
  DataSource,
  masterSourceId,
  UUID,
  isActive,
  setSourceListingData
) => {
  let paylaod = {
    masterSourceId: masterSourceId,
    masterSource: masterSource,
    dataSource: DataSource,
    communityId: UUID,
    isActive: !isActive,
  };
  API.put(URL.masterSource, paylaod)
    .then((response) => {
      getMasterSourceData(setSourceListingData);
      successAlert(response.data.message);
    })
    .catch((err) => {});
};

const getMasterSourceData = (setMasterSourceList) => {
  API.get(URL.masterSource)
    .then((response) => {
      return setMasterSourceList(response.data.data);
    })
    .catch((err) => {
      return setMasterSourceList([{}]);
    });
};

const deleteMasterSource = (masterSourceId, setSourceListingData) => {
  successWarning("Delete", "Do You want to delete", (willDelete) => {
    if (willDelete) {
      API.delete(URL.masterSource + `/${masterSourceId}`)
        .then((response) => {
          getMasterSourceData(setSourceListingData);
          successAlert(response.message);
        })
        .catch((err) => {});
    }
  });
};

export const SourceMappingUtils = {
  paginationOption: paginationOption,
  renderTableColumn: renderTableColumn,
  addMasterSourcePayload: addMasterSourcePayload,
  updateMasterSourcePayload: updateMasterSourcePayload,
  getMasterSourceData: getMasterSourceData,
};

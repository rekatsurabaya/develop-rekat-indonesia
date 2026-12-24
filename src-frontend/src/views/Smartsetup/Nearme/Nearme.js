import React, { Component, useState, useEffect } from "react";
import { connect } from "react-redux";
import NearmeMap from "./NearmeMap";
import NearmeList from "./NearmeList";
import AddNearme from "./AddNearme";
// import NearmeList from "../../components/nearme/NearmeList";
import UploadNearme from "./UploadNearme";
import classnames from "classnames";
import _ from "lodash";
import { Trans } from "react-i18next";
import Nearmetypes from "./Nearmetypes";
import Nearmeconfig from "./Nearmeconfig";
const Nearme = ({ UUID }) => {
  const [activeTab, setActiveTab] = useState("map");
  // const [activeTab, setActiveTab] = useState("nearme-types");

  const toggle = (p_tab) => {
    setActiveTab(p_tab);
  };

  const formSkip = () => {
    if (activeTab === "map") {
      setActiveTab("nearme-list");
    } else if (activeTab === "nearme-list") {
      setActiveTab("nearme-map");
    } else if (activeTab === "nearme-map") {
      setActiveTab("nearme-bulk");
    } else if (activeTab === "nearme-bulk") {
      setActiveTab("nearme-types");
    } else {
      // props.configTab("finish-tab");
    }
  };

  return (
    <div className="card">
      <div className="card-body">
        <div className="nav nav-tabs nearmeTab" role="tablist">
          <button
            className={`btn btn-custom btn-light ${classnames({
              active: activeTab === "map",
            })}`}
            onClick={() => {
              toggle("map");
            }}
            title="Add Content"
            data-toggle="tab"
            href="#map"
            role="tab"
            aria-controls="map"
          >
            <span
              className="fa fa-home"
              data-toggle="tab"
              href="#map"
              role="tab"
              aria-controls="map"
            ></span>{" "}
            <Trans>Home</Trans>
          </button>
          <button
            className={`btn btn-custom btn-light ${classnames({
              active: activeTab === "nearme-list",
            })}`}
            onClick={() => {
              toggle("nearme-list");
            }}
            title="Add Content"
            data-toggle="tab"
            href="#mapList"
            role="tab"
            aria-controls="mapList"
          >
            <span
              className="fa fa-list"
              data-toggle="tab"
              href="#mapList"
              role="tab"
              aria-controls="mapList"
            ></span>{" "}
            <Trans>List</Trans>
          </button>
          <button
            className={`btn btn-custom btn-light ${classnames({
              active: activeTab === "nearme-map",
            })}`}
            onClick={() => {
              toggle("nearme-map");
            }}
            title="Add Content"
            data-toggle="tab"
            href="#addMap"
            role="tab"
            aria-controls="addMap"
          >
            <span
              className="fa fa-plus"
              data-toggle="tab"
              href="#addMap"
              role="tab"
              aria-controls="addMap"
            ></span>{" "}
            <Trans>Add</Trans>
          </button>
          <button
            className={`btn btn-custom btn-light ${classnames({
              active: activeTab === "nearme-bulk",
            })}`}
            onClick={() => {
              toggle("nearme-bulk");
            }}
            title="Add Content"
            data-toggle="tab"
            href="#nearmeBulk"
            role="tab"
            aria-controls="nearmeBulk"
          >
            <span
              className="fa fa-upload"
              data-toggle="tab"
              href="#nearmeBulk"
              role="tab"
              aria-controls="nearmeBulk"
            ></span>{" "}
            <Trans>Upload</Trans>
          </button>
          {/* Addition of nearmen types */}
          <button
            className={`btn btn-custom btn-light ${classnames({
              active: activeTab === "nearme-types",
            })}`}
            onClick={() => {
              toggle("nearme-types");
            }}
            title="Add Nearme Types"
            data-toggle="tab"
            href="#nearmeTypes"
            role="tab"
            aria-controls="nearmeTypes"
          >
            <span
              className="fa fa-location-arrow"
              data-toggle="tab"
              href="#nearmeTypes"
              role="tab"
              aria-controls="nearmeTypes"
            ></span>{" "}
            <Trans>Nearme Types</Trans>
          </button>

          <button
            className={`btn btn-custom btn-light ${classnames({
              active: activeTab === "nearme-config",
            })}`}
            onClick={() => {
              toggle("nearme-config");
            }}
            title="Add Nearme Config"
            data-toggle="tab"
            href="#nearmeConfig"
            role="tab"
            aria-controls="nearmeConfig"
          >
            <span
              className="fa fa-location-arrow"
              data-toggle="tab"
              href="#nearmeConfig"
              role="tab"
              aria-controls="nearmeConfig"
            ></span>{" "}
            <Trans>Nearme Configuration</Trans>
          </button>
        </div>{" "}
        <div className="clear"></div>
        <div className="tab-content">
          <div
            className={`tab-pane mapDetail ${classnames({
              active: activeTab === "map",
            })}`}
            id="map"
            role="tabpanel"
          >
            {activeTab === "map" && <NearmeMap />}
          </div>
          <div
            className={`tab-pane ${classnames({
              active: activeTab === "nearme-list",
            })}`}
            id="mapList"
            role="tabpanel"
          >
            {activeTab === "nearme-list" && (
              <NearmeList gotoAddNearme={() => toggle("nearme-map")} />
            )}
          </div>
          <div
            className={`tab-pane mapDetail ${classnames({
              active: activeTab === "nearme-map",
            })}`}
            id="addMap"
            role="tabpanel"
          >
            {activeTab === "nearme-map" && (
              <AddNearme gotoNearmeList={() => toggle("nearme-list")} />
            )}
          </div>

          <div
            className={`tab-pane ${classnames({
              active: activeTab === "nearme-bulk",
            })}`}
            id="nearmeBulk"
            role="tabpanel"
          >
            {activeTab === "nearme-bulk" && (
              <UploadNearme
                toggle={toggle}
                gotoNeameList={() => toggle("nearme-list")}
              />
            )}
          </div>
          <div
            className={`tab-pane ${classnames({
              active: activeTab === "nearme-types",
            })}`}
            id="nearmeTypes"
            role="tabpanel"
          >
            {activeTab === "nearme-types" && <Nearmetypes />}
          </div>

          <div
            className={`tab-pane ${classnames({
              active: activeTab === "nearme-config",
            })}`}
            id="nearmeConfig"
            role="tabpanel"
          >
            {activeTab === "nearme-config" && <Nearmeconfig />}
          </div>
        </div>
      </div>
      <div className="text-center card-footer">
        {/*<button type="submit" className="mr-3 btn btn-primary btn-sm"><i className="fa fa-dot-circle-o"></i> Save and Continue </button>*/}
        <button
          type="reset"
          className="btn btn-danger btn-sm"
          onClick={formSkip}
        >
          <i className="fa fa-ban "></i> <Trans>Skip</Trans>
        </button>
      </div>
    </div>
  );
};

export default Nearme;

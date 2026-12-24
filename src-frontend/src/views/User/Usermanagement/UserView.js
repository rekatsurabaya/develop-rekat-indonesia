import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import _ from "lodash";
import { Form, Card, Button } from "react-bootstrap";
import Select from "react-select";
import DropdownTreeSelect from "react-dropdown-tree-select";
import "react-dropdown-tree-select/dist/styles.css";
import { useTranslation } from "react-i18next";

const data = {
  label: "search me",
  value: "searchme",
  children: [
    {
      label: "search me too",
      value: "searchmetoo",
      children: [
        {
          label: "No one can get me",
          value: "anonymous",
        },
      ],
    },
  ],
};
const locdata = {
  label: "search 1me",
  value: "searchme1",
  children: [
    {
      label: "search me too",
      value: "searchmetoo",
      children: [
        {
          label: "No one can get me",
          value: "anonymous",
        },
      ],
    },
  ],
};
const onChange = (currentNode, selectedNodes) => {
  console.log("onChange::", currentNode, selectedNodes);
};
const onAction = (node, action) => {
  console.log("onAction::", action, node);
};
const onNodeToggle = (currentNode) => {
  console.log("onNodeToggle::", currentNode);
};
const UserView = ({ UUID }) => {
  const [t] = useTranslation();

  useEffect(() => {}, []);
  return (
    <>
      <div className="container-fluid my-4">
        <div className="row">
          <div className="col-12">
            <Card>
              <Form>
                <Card.Body>
                  <Form.Group className="row userName mb-3">
                    <Form.Label className="col-2">
                      Nickname/Username :
                    </Form.Label>
                    <Form.Control
                      className="col-4"
                      type="text"
                      placeholder="Please enter your username"
                    />
                  </Form.Group>
                  <Form.Group className="row mb-3">
                    <Form.Label className="col-2">Email :</Form.Label>
                    <Form.Control
                      className="col-4"
                      type="email"
                      placeholder="email@email.com"
                    />
                  </Form.Group>
                  <Form.Group className="row mb-3">
                    <Form.Label className="col-2">Phone Number :</Form.Label>

                    <Form.Control
                      className="col-4"
                      type="number"
                      placeholder="Enter your valid phone number"
                    />
                  </Form.Group>
                  <Form.Group className="row mb-3">
                    <Form.Label className="col-2">Type of user :</Form.Label>
                    <Select
                      className="col-4 px-0"
                      name="contype"
                      //placeholder={t("Please select community type")}
                      options={
                        ([
                          { label: "Responder", value: "Responder" },
                          { label: "Moderator", value: "Moderator" },
                        ],
                        [{ label: "Assisted", value: "Assisted" }])
                      }
                    />
                  </Form.Group>
                  <Form.Group className="row mb-3">
                    <Form.Label className="col-2">
                      Region + Facility :
                    </Form.Label>
                    <div className="col-4 px-0">
                      <DropdownTreeSelect
                        className="regiondropdown"
                        data={data}
                        onChange={onChange}
                        onAction={onAction}
                        onNodeToggle={onNodeToggle}
                      />
                    </div>
                  </Form.Group>
                  <Form.Group className="row mb-3">
                    <Form.Label className="col-2">Location :</Form.Label>
                    <DropdownTreeSelect
                      className="col-4 px-0 locationropdown"
                      data={locdata}
                      onChange={onChange}
                      onAction={onAction}
                      onNodeToggle={onNodeToggle}
                    />
                  </Form.Group>
                  <Form.Group className="row mb-3">
                    <Form.Label className="col-2">On Social Media :</Form.Label>
                    <Form.Check
                      className="col-1"
                      type="radio"
                      label="Yes"
                      aria-label="radio 1"
                    />
                    <Form.Check
                      className="col-1"
                      type="radio"
                      label="No"
                      aria-label="radio 1"
                    />
                    <Select
                      className="col-4"
                      name="contype"
                      //placeholder={t("Please select community type")}
                      options={
                        ([
                          { label: "Facebook", value: "Facebook" },
                          { label: "Whatsapp", value: "Whatsapp" },
                        ],
                        [{ label: "Telegram", value: "Telegram" }])
                      }
                    />
                  </Form.Group>
                  <div>
                    <Button className="mr-4" type="edit">
                      Edit
                    </Button>
                    <Button type="save">Save</Button>
                  </div>
                </Card.Body>
              </Form>
            </Card>
          </div>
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

export default connect(mapStateToProps, null)(UserView);

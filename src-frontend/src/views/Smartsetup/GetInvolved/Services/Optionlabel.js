import React, { useEffect, useState } from "react";
import { Row, Col, Form, Button } from "react-bootstrap";
import { useTranslation } from "react-i18next";
import Select from "react-select";
import { connect } from "react-redux";
import InputComponent from "../../../../components/Custom/InputComponent";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import Loader from "../../../../components/loaders/loader";
const OptionLabel = ({ UUID, toggle }) => {
  const [t] = useTranslation();
  const [term, setterm] = useState("");
  const [key, setKey] = useState("");
  const [selected, setselected] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    API.post(URL.getOptionLabelList, { communityId: UUID })
      .then(({ data }) => {
        let { optionName, id } = data.data ? data.data : {};
        if (optionName) {
          let aMap = optionName.map((e) => {
            return { ...e, label: e.lableName, value: e.lableName };
          });
          setKey(id);
          setselected(aMap);
        }
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
      });
  }, [UUID]);

  const updateOptionLabels = () => {
    setLoading(true);
    let aMap = selected.map((e) => {
        let oTemp = { isActive: true, lableName: e.label };
        if (e.lableId) {
          oTemp.lableId = e.lableId;
        }
        return oTemp;
      }),
      oRequest = {
        communityId: UUID,
        optionName: aMap,
      };
    if (key) {
      oRequest.id = key;
    }
    API.post(URL.addOptionLabelMap, oRequest)
      .then(({ data }) => {
        toggle();
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
      });
  };
  const addLabel = () => {
    // setoptions([...options, { label: term, value: term }]);
    setselected([...selected, { label: term, value: term, isActive: true }]);
    setterm("");
  };
  return (
    <>
      <Loader isLoading={loading} />
      <Row className="text-white">
        <Col sm="12">
          <Form.Group>
            <Form.Label>{t("Option label")}</Form.Label>
            <InputComponent
              type="text"
              value={term}
              onChange={({ target }) => setterm(target.value)}
              placeholder={t("Enter Label")}
            />
            <Button onClick={addLabel} disabled={!term}>
              Add Label
            </Button>
          </Form.Group>
        </Col>
        <Col sm="12">
          <Form.Group>
            <Form.Label>{t("Options")}</Form.Label>
            <Select
              name="labels"
              placeholder={t("Please Select Option Label")}
              options={[]}
              onChange={(e) => setselected(e)}
              value={selected}
              isMulti={true}
              /* styles={{
                            container: (base) => ({
                                ...base,
                                height: "35px",
                                marginTop: "4px",
                            }),
                            }} */
            />
          </Form.Group>
        </Col>
        <Col sm="12" className="text-right">
          <Button onClick={updateOptionLabels} className="my-2">
            {t("Save")}
          </Button>
        </Col>
      </Row>
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
  };
};
export default connect(mapStateToProps, null)(OptionLabel);

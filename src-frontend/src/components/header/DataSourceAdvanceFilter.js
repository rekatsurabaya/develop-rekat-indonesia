import React, { useEffect, useState } from "react";
import { Row, Col } from "react-bootstrap";
import { Cascader } from "antd";
import { useTranslation } from "react-i18next";

import { SourceMappingUtils } from "../../views/Smartsetup/SourceMapping/SourceMappingUtils";
import { globalFilterUtils } from "./globalFiltersUtils";

export const DataSourceAdvanceFilter = ({setSelectedDataSource, selectedDataSource}) => {
    const [dataSources, setFetchedDataSource] = useState([])
    const [dataSourceOptions, setDataSourceOptions] = useState([])
    

    const [t] = useTranslation()

    useEffect(() => {
        SourceMappingUtils.getMasterSourceData(setFetchedDataSource)
    }, [])

    useEffect(() => {
        globalFilterUtils.getDataSourceOptions(setDataSourceOptions, (dataSources || []))
    }, [dataSources])

    const onChangeHandle = (e) => {
        setSelectedDataSource(e)
    }


    return (
        <Row>
            <Col>
                <Cascader
                    style={{ width: "100%" }}
                    options={dataSourceOptions.length > 0 ? dataSourceOptions : []}
                    onChange={(e) => onChangeHandle(e)}
                    multiple
                    maxTagCount="responsive"
                    value={selectedDataSource}
                    placeholder={t("Please Select")}
                    dropdownMenuColumnStyle={{
                        maxWidth: "250px",
                    }}
                />
            </Col>
        </Row>
    )
}
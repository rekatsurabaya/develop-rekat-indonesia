import React, { useState, useEffect } from 'react'
import { Card, Button, Form } from "react-bootstrap";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import ToolkitProvider from "react-bootstrap-table2-toolkit";
import paginationFactory from "react-bootstrap-table2-paginator";
import { SourceMappingUtils } from './SourceMappingUtils';
import { SourceMappingcolumns } from './columnConfig';

export const SourceMappingListing = ({
        onEditMappingDeatils,
        UUID, updatedMasterSourceListing,
        setSourceListingData 
    }) => {

    const [masterSourceList, setMasterSourceList] = useState([])

    useEffect(() => {
        SourceMappingUtils.getMasterSourceData(setMasterSourceList, UUID)
    }, [])
    
    return (
        <Card className="border-0 text-black">
            <Card.Body>

                <ToolkitProvider
                    keyField="id"
                    data={updatedMasterSourceListing.length > 0 ? updatedMasterSourceListing : masterSourceList || []}
                    columns={SourceMappingUtils.renderTableColumn(
                        SourceMappingcolumns,
                        onEditMappingDeatils,
                        UUID,
                        setSourceListingData
                    )}
                >
                    {
                        props => (
                            <div>
                                <BootstrapTable
                                    {...props.baseProps}
                                    striped
                                    hover
                                    responsive
                                    pagination={paginationFactory(
                                        SourceMappingUtils.paginationOption || []
                                    )}
                                    defaultSorted={defaultSorted}
                                />
                            </div>
                        )
                    }
                </ToolkitProvider>
            </Card.Body>
        </Card>
    )
}
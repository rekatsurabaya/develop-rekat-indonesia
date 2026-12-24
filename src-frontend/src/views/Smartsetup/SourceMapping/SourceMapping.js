import React, { useState, useEffect } from 'react'
import { Card, Button, Form } from "react-bootstrap";
import { useTranslation } from "react-i18next";
import { useSelector } from "react-redux";
//import 'react-tagsinput/react-tagsinput.css'


//files imported
import InputComponent from '../../../components/Custom/InputComponent';
import { SourceMappingUtils } from './SourceMappingUtils';
import { SourceMappingListing } from './SourceMappingListing';

export const SourceMapping = () => {
    const [t] = useTranslation();
    const [sourceName, setSourceName] = useState('')
    const[tags, setTags] = useState('')
    const [pageEditMode, setPageEditMode] = useState(false)
    const [masterSourceId, setMasterSourceID] = useState('')
    const [sourceListingData, setSourceListingData] = useState([])
    const UUID = useSelector(state => state.communityData.communityId ? state.communityData.communityId : null)
    
    const handleInputChange = (inputValue, inputField) => {
        inputField == 'masterSource' ? setSourceName(inputValue) : setTags(inputValue)
    }

    const onEditMappingDeatils = (sourceName, tags, masterSourceId, editModeFlag) => {
        setSourceName(sourceName)
        setTags(tags)
        setPageEditMode(editModeFlag)
        setMasterSourceID(masterSourceId)
    }

    const discardEditMode = () => {
        setSourceName('')
        setTags([])
        setPageEditMode(false)
        setMasterSourceID('')
    }

    const updateMasterSourceListing = (data) => {
        setSourceListingData(data)
    }

    return (
        <>
            <Card className="border-0 text-black">
                <Card.Body>
                    <Form.Group>
                        <Form.Label>
                            {t('Master Source')}
                        </Form.Label>
                        <InputComponent
                            onChange={({ target }) => handleInputChange(target.value, 'masterSource')}
                            value={sourceName}
                        />
                    </Form.Group>
                    <Form.Group>
                        <Form.Label>
                            {t('Data Source')}
                        </Form.Label>
                        <InputComponent
                            onChange={({ target }) => handleInputChange(target.value, 'dataSource')}
                            value={tags}
                        />
                    </Form.Group>
                    
                    {
                        pageEditMode 
                        ?
                        <>
                            <Button 
                                className='mr-2' 
                                variant="primary" 
                                onClick={() => discardEditMode()}
                            >
                                    {t('Cancel')}
                            </Button>
                            <Button 
                                disabled={sourceName != '' && tags != '' > 0 ? '' :'disabled'} 
                                variant="primary" 
                                onClick={() =>SourceMappingUtils.updateMasterSourcePayload(
                                    sourceName,
                                    tags,
                                    masterSourceId,
                                    UUID,
                                    discardEditMode,
                                    updateMasterSourceListing
                                )}
                            >
                                {t('Update')}
                            </Button>
                        </>
                        :
                        <Button 
                            disabled={sourceName != '' && tags != '' ? '' :'disabled'}
                            variant="primary"
                            onClick={() => SourceMappingUtils.addMasterSourcePayload(
                                sourceName,
                                tags,
                                UUID,
                                updateMasterSourceListing,
                                discardEditMode
                            )}
                        >
                            {t('Add')}
                        </Button>

                    }
                </Card.Body>
            </Card>
            <SourceMappingListing 
                onEditMappingDeatils={onEditMappingDeatils}
                UUID={UUID}
                updatedMasterSourceListing={sourceListingData}
                setSourceListingData={setSourceListingData}
            />
        </>
    )
}
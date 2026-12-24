import React, { useEffect, useState } from 'react';
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Button, Row, Col, Form, Accordion, Card } from "react-bootstrap";
import {
    Modal,
    ModalHeader,
    ModalBody,
    ModalFooter
} from "reactstrap";
import API from '../../../services';
import * as URL from '../../../services/urls';
import Loader from "../../../components/loaders/loader";
import Select from "react-select";
import { showAlert, successWarning } from "../../../components/core/errorhandling";
import { isArray } from 'lodash';

const AddNearmeCloneServiceModal = ({ UUID, languageId, isOpen, toggleModal, cloneService }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [nearmeCloneData, setserviceCloneData] = useState(null)

    const [countryOptions, setcountryOptions] = useState([]);
    const [country, setcountry] = useState([]);
    const [countryDD, setcountryDD] = useState(false);

    const [provinceOptions, setprovinceOptions] = useState([]);
    const [province, setprovince] = useState([]);
    const [provinceDD, setprovinceDD] = useState(false);

    const [districtOptions, setdistrictOptions] = useState([]);
    const [district, setdistrict] = useState(null);
    const [districtDD, setdistrictDD] = useState(false);

    const [cityOptions, setcityOptions] = useState([]);
    const [city, setcity] = useState(null);
    const [cityDD, setcityDD] = useState(false);

    const [locations, setLocations] = useState();

    const [typesOption, setTypesOption] = useState([]);
    const [types, setTypes] = useState([]);

    const [nearMeList, setNearMeList] = useState([]);

    const [dataStore, setdataStore] = useState([]);

    const [selectAll, setSelectAll] = useState(false);

    useEffect(() => {
        let oRequest = {
            communityId: "7652f0db61973e2840979f589e72976c"
        }

        API.post(URL.getNearmeLocationFilterForCloneByCommunityId, oRequest).then(({ data }) => {
            let aLocation = data.data ? data.data.nearmeLocationFilter : [];
            setLocations(aLocation)
            let aCountries = Object.keys(aLocation);
            let oMap = computeOptions(aCountries)
            setcountryOptions(oMap);
            setLoading(false);
        }).catch(e => {
            console.log(e)
            showAlert();
            setLoading(false);
        })

        let request = {
            "alltypes": true,
            "communityId": "7652f0db61973e2840979f589e72976c",
            "isactive": true
        }

        API.post(URL.getTypesByCommunityId, request).then(({ data }) => {
            setLoading(true);
            if (data.data) {
                let oResponse = [];
                data.data.forEach(d => {
                    oResponse.push({ value: d.type, label: d.label })
                })

                setTypesOption(oResponse)
            }
            setLoading(false);
        }).catch(e => {
            console.log(e)
            showAlert();
            setLoading(false);
        })
    }, [UUID]);

    const computeOptions = (p_optionMap) => {
        let i, aTemp = [];
        for (i in p_optionMap) {
            let oTemp = { value: p_optionMap[i], label: p_optionMap[i] };
            aTemp.push(oTemp);
        }
        return aTemp;
    }

    const setCountrySelected = (e) => {

        setcountryDD(true);
        setcountry(e);

        countryOptions.forEach(f => {
            if (f.value === e.value) {
                let province = Object.keys(locations[f.value]);
                let oProvince = computeOptions(province)
                setprovinceOptions(oProvince)
            }
        })
    }

    const setProvinceSelected = (e) => {

        if (e.length > 0) {
            setprovinceDD(true)
            setprovince(e)
            let districts = [];
            e.forEach(f => {
                let district = Object.keys(locations[country.value][f.value]);
                let oDistrict = computeOptions(district)
                districts.push.apply(districts, oDistrict)

                setdistrictOptions(districts)
            })
        } else {
            setprovinceDD(false)
        }
    }

    const setDistrictSelected = (e) => {
        if (e.length > 0) {
            setdistrictDD(true)
            setdistrict(e)

            let cities = [];
            province.forEach(f => {
                e.forEach(c => {
                    if (locations[country.value][f.value][c.value] != undefined) {
                        let city = locations[country.value][f.value][c.value];
                        let oCity = computeOptions(city)
                        cities.push.apply(cities, oCity)
                        setcityOptions(cities)
                    }
                })
            })
        } else {
            setdistrictDD(false)
        }
    }

    const setCitySelected = (e) => {
        setcity(e)
    }

    const onClear = () => {
        setdataStore([]);
        setcountryDD(false);
        setcountry([]);

        setprovinceDD(false)
        setprovinceOptions([])
        setprovince([])

        setdistrict(null)
        setdistrictDD(false)
        setdistrictOptions([])

        setTypes([])

        setNearMeList([])
    }

    const getData = () => {
        let cities = [];
        if (Array.isArray(city)) {
            city.forEach(c => {
                cities.push(c.value)
            })
        }

        let districts = [];
        if (Array.isArray(district)) {
            district.forEach(d => {
                districts.push(d.value)
            })
        }

        let provinces = [];
        if (Array.isArray(province)) {
            province.forEach(p => {
                provinces.push(p.value)
            })
        }

        let typs = [];
        if (Array.isArray(types)) {
            types.forEach(t => {
                typs.push(t.value)
            })
        }
        //&& provinces != 0 && districts != 0 && cities != 0
        if (typs.length != 0) {
            setLoading(true);
            let oRequest = {
                "cityName": cities.length > 0 ? cities : null,
                "communityId": "7652f0db61973e2840979f589e72976c",
                "countryName": country.value,
                "districtName": districts.length > 0 ? districts : null,
                "stateName": provinces.length > 0 ? provinces : null,
                "types": typs
            };

            API.post(URL.getNearmeForCloneByCommunityId, oRequest).then(({ data }) => {
                setNearMeList(data.data.nearmeList)
                setLoading(false);
            }).catch(e => {
                console.log(e)
                showAlert();
                setLoading(false);
            })
        } else {
            successWarning('Please select filters.', '');
        }
    }

    const handleNearmeCheck = (p_evt, p_id) => {
        p_evt.stopPropagation();
        let { target } = p_evt;
        if (target.checked) {
            let p = nearMeList.find(x => x.id == p_id);
            setdataStore(p)
        } else {
            if (Array.isArray(dataStore)) {
                let nIndex = dataStore.indexOf(p_id);
                dataStore.splice(nIndex, 1);
            } else {
                setdataStore([])
            }
        }
    }

    const handleSelectAll = (p_evt) => {
        p_evt.stopPropagation();
        let { target } = p_evt;
        if (target.checked) {
            setSelectAll(true)
            nearMeList.forEach(e => {
                setdataStore(e)
            })
        } else {
            setSelectAll(false)
            setdataStore([])
        }
    }

    const cloneNearmeData = () => {
        if (dataStore) {
            let dStore = [];
            if (Array.isArray(dataStore)) {
                dStore = dataStore;
            } else {
                dStore.push(dataStore)
            }

            setLoading(true);
            let oRequest = {
                "nearmeList": dStore,
                "targetCommunityId": UUID,
                "targetLanguageId": languageId
            }

            API.post(URL.cloneNearmeDataForMultipleCommunityId, oRequest).then(({ data }) => {
                onClear();
                successWarning(t(data.message), '');

                setLoading(false);
            }).catch(e => {
                console.log(e)
                showAlert();
                setLoading(false);
            })
        } else {
            successWarning('Please select atleast one option to clone.', '');
        }
    }

    const renderAccordion = (p_data) => {
        let sCommunityId = UUID,
            oAccord = p_data.map((e, index) => {
                let { id, name } = e;
                return (
                    <Card key={id}>
                        <Accordion.Toggle
                            as={Card.Header}
                            eventKey={id}
                            data-id={id}
                        >
                            {name}
                            <div className="float-right">
                                <Form.Check
                                    type="checkbox"
                                    id={`checkbox~question~${id}`}
                                    custom
                                    onClick={e => e.stopPropagation()}
                                >
                                    <Form.Check.Input
                                        //checked={dataStore && dataStore[sCommunityId] && dataStore[sCommunityId][p_id] && dataStore[sCommunityId][p_id].indexOf(id) > -1}
                                        type="checkbox" onClick={e => e.stopPropagation()}
                                        onChange={(e) => handleNearmeCheck(e, id)}
                                    />
                                    <Form.Check.Label onClick={e => e.stopPropagation()} >{t('')}</Form.Check.Label>
                                </Form.Check>
                            </div>

                        </Accordion.Toggle>
                        <Accordion.Collapse eventKey={id} data-id={id}>
                            <Card.Body>
                                <div className="my-3">
                                    <p>Type: {e.type}</p>
                                    <p>Code: {e.code}</p>
                                    <p>State: {e.state}</p>
                                    <p>City: {e.city}</p>
                                    <p>District: {e.district}</p>
                                    <p>Address: {e.address}</p>
                                    <p>Postal Code: {e.postalCode}</p>
                                </div>
                            </Card.Body>
                        </Accordion.Collapse>
                    </Card>
                )
            });


        return <Accordion key={0}>{oAccord}</Accordion>;
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
                <ModalHeader toggle={toggleModal}>
                    {t('Clone Nearme Service')}
                </ModalHeader>
                <ModalBody>
                    <Row className="my-2">
                        <Col className="text-white" sm="6">
                            <Form.Group className="ml-3">
                                <Form.Label>
                                    {t('Select Country')}
                                </Form.Label>
                                <Select
                                    isMulti={false}
                                    name="countries"
                                    value={country}
                                    onChange={e => setCountrySelected(e)}
                                    options={countryOptions}
                                />
                            </Form.Group>
                        </Col>
                        {countryDD &&
                            <Col className="text-white" sm="6">
                                <Form.Group className="mr-3">
                                    <Form.Label>
                                        {t('Select Province')}
                                    </Form.Label>
                                    <Select
                                        isMulti={true}
                                        name="provinces"
                                        value={province}
                                        onChange={e => setProvinceSelected(e)}
                                        options={provinceOptions}
                                    />
                                </Form.Group>
                            </Col>
                        }
                    </Row>
                    <Row>
                        {provinceDD &&
                            <Col className="text-white" sm="6">
                                <Form.Group className="ml-3">
                                    <Form.Label>
                                        {t('Select District')}
                                    </Form.Label>
                                    <Select
                                        isMulti={true}
                                        name="districts"
                                        value={district}
                                        onChange={e => setDistrictSelected(e)}
                                        options={districtOptions}
                                    />
                                </Form.Group>
                            </Col>
                        }
                        {districtDD &&
                            <Col className="text-white" sm="6">
                                <Form.Group className="mr-3" >
                                    <Form.Label>
                                        {t('Select City')}
                                    </Form.Label>
                                    <Select
                                        isMulti={true}
                                        name="cities"
                                        value={city}
                                        onChange={e => setCitySelected(e)}
                                        options={cityOptions}
                                    />
                                </Form.Group>
                            </Col>
                        }
                    </Row>
                    <Row className="my-2">
                        <Col className="text-white" sm="6">
                            <Form.Group className="ml-3">
                                <Form.Label>
                                    {t('Select Types')}
                                </Form.Label>
                                <Select
                                    isMulti={true}
                                    name="type"
                                    value={types}
                                    onChange={setTypes}
                                    options={typesOption}
                                />
                            </Form.Group>
                        </Col>
                    </Row>
                    <Row>
                        <Col className="text-right my-2">
                            <Button variant="danger" className="mr-3" onClick={onClear}>{t('Clear')}</Button>

                            <Button variant="primary" className="mr-3" onClick={getData}>{t('Get Data')}</Button>
                        </Col>
                    </Row>
                    <Row>
                        {nearMeList.length > 0 &&
                            <Col sm="10" className="ml-3">
                                <Card key="selectAll">
                                    <Accordion.Toggle
                                        as={Card.Header}
                                        eventKey="selectAll"
                                        data-id="selectAll"
                                    >
                                        Select All
                                    <div className="float-right">
                                            <Form.Check
                                                type="checkbox"
                                                id={`checkbox~question~selectAll`}
                                                custom
                                                onClick={e => e.stopPropagation()}
                                            >
                                                <Form.Check.Input
                                                    //checked={dataStore && dataStore[sCommunityId] && dataStore[sCommunityId][p_id] && dataStore[sCommunityId][p_id].indexOf(id) > -1}
                                                    type="checkbox" onClick={e => e.stopPropagation()}
                                                    onChange={(e) => handleSelectAll(e)}
                                                />
                                                <Form.Check.Label onClick={e => e.stopPropagation()} >{t('')}</Form.Check.Label>
                                            </Form.Check>
                                        </div>

                                    </Accordion.Toggle>
                                </Card>
                            </Col>
                        }
                        <Col sm="10" className="my-3 ml-3">
                            {
                                !selectAll && nearMeList.length > 0 && renderAccordion(nearMeList)
                            }
                        </Col>
                    </Row>
                </ModalBody>
                <ModalFooter>
                    <Button disabled={nearmeCloneData} variant="primary" onClick={cloneNearmeData}>{t('Clone')}</Button>
                </ModalFooter>
            </Modal>
        </>
    )
}

const mapStateToProps = ({ communityData, selectedLang }) => {
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        languageList: communityData.communityLanguageLinking ? communityData.communityLanguageLinking : [],
        languageId: selectedLang.languageId
    };
};
export default connect(mapStateToProps, null)(AddNearmeCloneServiceModal);

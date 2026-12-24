import React,{useState,useEffect} from 'react';
import {useTranslation} from 'react-i18next';
import {connect} from 'react-redux';
import {
    Modal,
    ModalHeader,
    ModalBody,
    ModalFooter,
    CustomInput
} from "reactstrap";
import { Card,Button,Row,Col,Image,Form } from "react-bootstrap";
import ToolkitProvider, { CSVExport, Search } from 'react-bootstrap-table2-toolkit';
import 'react-bootstrap-table-next/dist/react-bootstrap-table2.min.css';
import BootstrapTable, { defaultSorted } from 'react-bootstrap-table-next';
import paginationFactory from 'react-bootstrap-table2-paginator';
import Loader from "../../../components/loaders/loader";
import API from '../../../services';
import * as URL from '../../../services/urls';
import CloudinaryService from "../../../services/cloudinary";
import { showErrorMessage } from "../../../components/core/errorhandling";
import InputComponent from '../../../components/Custom/InputComponent';
const { ExportCSVButton } = CSVExport;
const { SearchBar } = Search;
const Avatars = ({UUID,isOpen,toggleModal}) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [avatarsData,setavatarsData] = useState([])
    const [noDataText,setnoDataText] = useState('Loading');

    const [avatarName,setavatarName] = useState('');
    const [avatarUrl,setavatarUrl] = useState('');
    const [currentAvatar,setcurrentAvatar] = useState(null);

    useEffect(() =>{
        loadAvatars();
    },[UUID]);

    const loadAvatars = () =>{
        let oRequest = {
            communityId:UUID,
            isactive:true
        }
        API.post(URL.getAvatarByCommunityId,oRequest).then(({data}) => {
            let aData = data.data,
                aTableData = [];
            if(aData && Array.isArray(aData)){
                aData.forEach(({id,nameOfAvatar,urlOfImage}) =>{
                    aTableData.push({label:nameOfAvatar,id,urlOfImage});
                });
                setavatarsData(aTableData);
            }else{
                setnoDataText('Avatars not availble');
            }
            setLoading(false);
        }).catch(error => {
            setLoading(false);
        });
    }

    const editLabel = (row) =>{
        setcurrentAvatar(row);
        setavatarUrl(row.urlOfImage);
        setavatarName(row.label);
    }
    const actionsBtns = ( cell,row,rowIndex) =>{
        return (
            <Button size="sm" variant="success" className="m-1" onClick={e => editLabel(row)}>{t('Edit')}</Button>
        )
    }

    const AvatarsImage = (cell,row,rowIndex) =>{
        let {urlOfImage,nameOfAvatar} = row;
        return (
            <div className="col-lg-3 logoThumbnails text-right my-2">
                <Image
                  alt={nameOfAvatar}
                  src={urlOfImage}
                  className="img-responsive noImage"
                  onError={(e) => {
                    e.target.src = require("../../../assets/images/no-image.png");
                  }}
                />
            </div>
        )
    }
    const tabCols = [
        {
            dataField: 'label',
            text: t('Label'),
            sort: true
        },
        {
            dataField: 'image',
            text: t('Image'),
            sort: true,
            formatter: AvatarsImage
        },
        {
            dataField: '',
            text: t('Action'),
            sort: true,
            formatter: actionsBtns
        }
    ]

    const sizePerPageOptionRenderer = ({
        text,
        page,
        onSizePerPageChange
    }) => (
        <li
            key={ text }
            role="presentation"
            className="dropdown-item"
        >
        { // eslint-disable-next-line
            <a href="#" 
                tabIndex="-1"
                role="menuitem"
                data-page={ page }
                onMouseDown={ (e) => {
                    e.preventDefault();
                    onSizePerPageChange(page);
                } }
            >
                { text }
            </a>
        }
        </li>
    );
    
    const paginationOption = {
      page: 1, // which page you want to show as default
      sizePerPageList: [
        {
          text: "5",
          value: 5,
        },
        {
          text: "10",
          value: 10,
        },
        {
          text: "All",
          value: avatarsData.length,
        },
      ], // you can change the dropdown list for size per page
      sizePerPage: 5, // which size per page you want to locate as default
      pageStartIndex: 1, // where to start counting the pages
      paginationSize: 3, // the pagination bar size.
      prePageText: t("Prev"), // Previous page button text
      nextPageText: t("Next"), // Next page button text
      firstPageText: t("First"), // First page button text
      lastPageText: t("Last"), // Last page button text
      showTotal: true,
      sizePerPageOptionRenderer,
    };

    const handleFileChange = ({ target }) => {
        setLoading(true);
        let oRequest = {
          communityid: UUID,
        },
        oFile = target.files[0];
        API.post(URL.getDashboardConfigurationByCommunityId, oRequest).then(({ data }) => {
            let oCommData = data.data;
            if (oFile) {
                let cloundName = oCommData.cloudinaryCloudName,
                    cloundPreset = oCommData.cloudinaryPreset;
        
                const dataForm = new FormData();
                dataForm.append("upload_preset", cloundPreset);
                dataForm.append("file", oFile);
                CloudinaryService.post(`/${cloundName}/upload`, dataForm).then(({ data }) => {
                    setavatarUrl(data.secure_url);
                    setLoading(false);
                }).catch((error) => {
                    setLoading(false);
                });
            } else {
                setLoading(false);
            }
        }).catch((error) => {
            setLoading(false);
        });
    };

    const handleAvatar = () =>{
        setLoading(true);
        let oRequest = {
            communityId: UUID,
            isactive: true,
            nameOfAvatar: avatarName ? avatarName : 'Avatar Name',
            urlOfImage: avatarUrl
        }
        API.post(URL.addAvatarByCommunityId,oRequest).then(({data}) => {
            if(data.data){
                resetAvatars();
                setavatarsData([]);
                setnoDataText('Loading');
                loadAvatars();
            }else{
                showErrorMessage(t('Avatar'),t('Name Already Present'));
                setLoading(false);
            }
        }).catch(error => {
            setLoading(false);
        });
    }

    const editAvatar = () =>{
        setLoading(true);
        let oRequest = {
            communityId: UUID,
            isactive: true,
            id:currentAvatar.id,
            nameOfAvatar: avatarName ? avatarName : 'Avatar Name',
            urlOfImage: avatarUrl
        }
        API.put(URL.updateAvatarByCommunityId,oRequest).then(({data}) => {
            resetAvatars();
            setavatarsData([]);
            setnoDataText('Loading');
            loadAvatars();
        }).catch(error => {
            setLoading(false);
        });
    }

    const resetAvatars = () =>{
        setcurrentAvatar(null);
        setavatarUrl('');
        setavatarName('');
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
                <ModalHeader toggle={toggleModal}>
                    {t('Avatars')}
                </ModalHeader>
                <ModalBody>
                    <Card className="border-0 text-black">
                        <Card.Body>
                            <Row>
                                <Col sm="6">
                                    <Form.Group>
                                        <Form.Label>{t('Avatar Name')}</Form.Label>
                                        <InputComponent
                                            className="form-control"
                                            type="text"
                                            value={avatarName}
                                            placeholder={t("Enter Avatar Name")}
                                            onChange={({target}) => setavatarName(target.value)}
                                        />
                                    </Form.Group>
                                </Col>
                                <Col sm="3">
                                    <Form.Group>
                                        <Form.Label>{t('Avatar Image')}</Form.Label>
                                        <InputComponent
                                            type="file"
                                            name="logo"
                                            className="communityLogo_fileupload form-control-file"
                                            accept=".jpg, .jpeg, .png"
                                            onChange={e => handleFileChange(e)}
                                        />
                                        <Button variant="link" onClick={e => setavatarUrl('')}>{t('Clear')}</Button>
                                    </Form.Group>
                                </Col>
                                <Col sm="3" className="logoThumbnails text-right my-2">
                                    <Image
                                        alt={t('Avatar url')}
                                        src={avatarUrl}
                                        className="img-responsive noImage"
                                        onError={(e) => {
                                            e.target.src = require("../../../assets/images/no-image.png");
                                        }}
                                    />
                                </Col>
                                <Col sm="12" className="text-right my-2">
                                    <Button variant="danger" onClick={resetAvatars}>{t('Cancel')}</Button>
                                    <Button variant="primary" disabled={!(avatarUrl && avatarName)} className="mx-2" onClick={e=>{currentAvatar ? editAvatar()  : handleAvatar()}}>
                                        {currentAvatar ? t('Edit Avatar') : t('Add Avatar')}
                                    </Button>
                                </Col>
                            </Row>
                            <Row>
                                <Col className="table_react_bootstrap responsive_table">
                                    <ToolkitProvider
                                        keyField="id"
                                        data={ avatarsData }
                                        columns={ tabCols }
                                        // exportCSV={ { fileName: `LineList_(${12}).csv`, onlyExportFiltered: true, exportAll: false } }
                                        search
                                        >
                                            {
                                                props => (
                                                    <div>
                                                        {/* <ExportCSVButton { ...props.csvProps }>{t('Export CSV!!')}</ExportCSVButton> */}
                                                        <div className="py-3 text-center"></div>
                                                        <BootstrapTable 
                                                            { ...props.baseProps }
                                                            bootstrap4 
                                                            noDataIndication = { t(noDataText)}
                                                            pagination = { avatarsData.length > 0 ? paginationFactory(paginationOption) : undefined }
                                                            striped 
                                                            hover
                                                            responsive
                                                            defaultSorted={ defaultSorted }
                                                            wrapperClasses="table-responsive"
                                                            keyField="label"
                                                        />
                                                        
                                                    </div>
                                                )
                                            }
                                        </ToolkitProvider>

                                </Col>
                            </Row>
                        </Card.Body>
                    </Card>
                </ModalBody>
                <ModalFooter>
                    <Button variant="danger" onClick={toggleModal}>{t('Close')}</Button>
                </ModalFooter>
            </Modal>
        </>
    )
}


const mapStateToProps = ({communityData}) => {
    return {
        UUID:communityData.communityId ? communityData.communityId : null
    }
}
  
export default connect(mapStateToProps,null)(Avatars);

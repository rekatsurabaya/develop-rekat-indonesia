import React,{useState,useEffect} from 'react';
import {Container,Row,Col,Card,InputGroup,FormControl,Button} from 'react-bootstrap';
import { useHistory } from "react-router-dom";
import API from '../../services';
import * as URL from '../../services/urls';
import Loader from "../../components/loaders/loader";
import {successWarning,successAlert} from '../../components/core/errorhandling'

const FirstTimeLogin = ({data}) => {
    const history = useHistory();
    const passRegex = /^(?=.*\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[@&_!/.$#]).{6,20}$/;
    const [loading,setloading] = useState(false);
    const [oldPassword,setoldPassword] = useState('');
    const [newPassword,setnewPassword] = useState('');
    const [confirmPassword,setconfirmPassword] = useState('');
    const [validNewpass,setvalidNewpass] = useState(false);
    const [validConfirmpass,setvalidConfirmpass] = useState(false);


    const onSubmit = () =>{
        setloading(true);
        let oRequest = {
            communityId:data.communityId,
            newPassword:newPassword,
            oldPassword:oldPassword,
            userName:data.userName
        }
        API.post(URL.resetPassword,oRequest).then(({data}) =>{
            setloading(false);
            let {status,message} = data;
            if(status === 200){
                successAlert('Password has been reset.',()=>{
                    window.location.reload();
                });
            }else{
                successWarning('Warning!!',message,()=>{
                    window.location.reload();
                });
            }
        }).catch(e =>{
            setloading(false);
            successWarning('Warning!!','Something went wrong',()=>{
                window.location.reload();
            });
        })
    }

    const handlePassword = ({target}) =>{
        let {value,name} = target,
            bValidPass = value.match(passRegex);
        if(name === 'oldpass'){
            setoldPassword(value)
        }else if(name === 'newpass'){
            setnewPassword(value);
            setvalidNewpass(!!bValidPass)
        }else if(name === 'confirmpass'){
            setconfirmPassword(value)
            setvalidConfirmpass(bValidPass)
        }
    }

    const validateAllpass = () =>{
        return !(oldPassword && newPassword === confirmPassword && validNewpass && validConfirmpass)
    }

    return (
        <div className="app flex-row align-items-center bgLogin">
            <Loader isLoading={loading} />
            <Container>
                <Row className="justify-content-center">
                    <Col sm="6">
                        <Card className="login-card">
                            <Card.Body>
                                <h4 className="text-white">Reset Password</h4>
                                <InputGroup className="my-2">
                                    <InputGroup.Prepend>
                                        <InputGroup.Text>
                                            <i className="fas fa-fingerprint"></i>
                                        </InputGroup.Text>
                                    </InputGroup.Prepend>
                                    <FormControl 
                                        type="password"
                                        name='oldpass'
                                        placeholder="Enter Old Password"
                                        value={oldPassword}
                                        onChange={handlePassword}
                                    />
                                </InputGroup>
                                <InputGroup className="my-2">
                                    <InputGroup.Prepend>
                                        <InputGroup.Text>
                                            <i className="fas fa-fingerprint"></i>
                                        </InputGroup.Text>
                                    </InputGroup.Prepend>
                                    <FormControl 
                                        type="password"
                                        name='newpass'
                                        placeholder="Enter New Password"
                                        value={newPassword}
                                        onChange={handlePassword}
                                    />
                                </InputGroup>
                                <InputGroup className="my-2">
                                    <InputGroup.Prepend>
                                        <InputGroup.Text>
                                            <i className="fas fa-fingerprint"></i>
                                        </InputGroup.Text>
                                    </InputGroup.Prepend>
                                    <FormControl 
                                        type="password"
                                        name='confirmpass'
                                        placeholder="Confirm New Password"
                                        value={confirmPassword}
                                        onChange={handlePassword}
                                    />
                                </InputGroup>
                               
                                <Button variant="primary" onClick={onSubmit} disabled={validateAllpass()}>Submit</Button>
                                 <em className="error alert text-danger">
                                <div className="mt-2">
                                <h5 className="text-danger">*Your password must be between 8 and 30 characters.</h5>
                                <h5 className="text-danger">Your password must contain at least one uppercase, or capital, letter. (ex: A, B, etc.)</h5>
                                <h5 className="text-danger">Your password must contain at least one lowercase letter.</h5>
                                <h5 className="text-danger">Your password must contain at least one numeric digit. (ex: 0, 1, 2, 3, etc.)</h5>
                                </div>
                                </em>
                            </Card.Body>
                        </Card>
                    </Col>
                </Row>
            </Container>
            <div className="header">
                <div className="container">Lapor TBC</div>
            </div>
            <footer className="footer">
                <p>Powered By</p>
                <img
                    src={require("../../assets/images/durelogowhite.png")}
                    alt="gallary"
                    className="ml-2"
                />
            </footer>
        </div>
    )
}

export default FirstTimeLogin; 

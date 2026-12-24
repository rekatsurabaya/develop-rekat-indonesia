import React from "react";
import { NavLink } from "react-router-dom";
import {useTranslation} from 'react-i18next';
import { Nav, NavItem } from "reactstrap";
import botHelpDesk from "../../assets/images/homeicon/chatbot.png";
import videoTutor from "../../assets/images/homeicon/video-lesson.png";
import guideTutor from "../../assets/images/homeicon/instructions.png";
import pdfTutor from "../../assets/images/homeicon/pdf.png";

const HomeGuideIcon = () => {
  const [t] = useTranslation();

  return (
    <Nav navbar style={stylesNav.iconRow}>
      <NavItem style={stylesNav.liststyle}>
        <NavLink to="" style={stylesNav.linkText} target="_blank">
          <div style={stylesNav.imgBorder}>
            <img src={botHelpDesk} style={stylesNav.imgWidth}/>
          </div>
          <p style={stylesNav.imgText}>{t('Chatbot Help Desk')}</p>
        </NavLink>
      </NavItem>
      <NavItem style={stylesNav.liststyle}>
        <NavLink to="" style={stylesNav.linkText} target="_blank">
          <div style={stylesNav.imgBorder}>
            <img src={videoTutor} style={stylesNav.imgWidth}/>
          </div>
          <p style={stylesNav.imgText}>{t('Video tutorial')}</p>
        </NavLink>
      </NavItem>
      <NavItem style={stylesNav.liststyle}>
        <NavLink to="" style={stylesNav.linkText} target="_blank">
          <div style={stylesNav.imgBorder}>
            <img src={guideTutor} style={stylesNav.imgWidth}/>
          </div>
          <p style={stylesNav.imgText}>{t('Guided tutorial')}</p>
        </NavLink>
      </NavItem>
      <NavItem style={stylesNav.liststyle}>
        <NavLink to="" style={stylesNav.linkText} target="_blank">
          <div style={stylesNav.imgBorder}>
            <img src={pdfTutor} style={stylesNav.imgWidth}/>
          </div>
          <p style={stylesNav.imgText}>{t('PDF tutorial')}</p>
        </NavLink>
      </NavItem>
    </Nav>
  );
};

const stylesNav = {
  iconRow: {
    display: "flex",
    flexDirection: 'row',
    justifyContent: 'end',
  },
  imgWidth: {
    width: '100%'
  },
  liststyle: {
    width: '10%',
    marginRight: '15px',
  },
  imgBorder: {
    padding: '7px',
    border: '2px solid #fff',
  },
  imgText: {
    margin: '3px 0 0 0',
    color: '#fff',
    fontSize: '10px',
    lineHeight: '13px',
    textAlign: 'center',
    textTransform: 'uppercase',
  },
  linkText: {
    textDecoration: 'none',
  }
};

export default HomeGuideIcon;

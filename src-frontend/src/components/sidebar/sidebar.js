import React from "react";
import MenuItem from "./menuitem";

import { NavLink } from "react-router-dom";
import { Trans } from 'react-i18next';

const SideBar = (props) => {
  const aMenuLinks = props.menus.map((prop, key) => {
    if (!prop.redirect) {
      return <MenuItem key={key} routes={prop} />;
    }
    return null;
  });

  return (
    <div className={`sidebar ${props.className}`}>
      <nav className="sidebar-nav">
        <ul className="nav">
          {aMenuLinks}
          <button className="gototopbutton" onClick={() => {
            window.scrollTo({top: 0, left: 0, behavior: 'smooth'});
          }}>
          <i className="fa fa-angle-up nav-icon" aria-hidden="true"></i>
          </button>
          {/* <NavLink key={Math.random()} className="nav-link" to={'/downloadoverviewpage'}> <Trans>Download page</Trans></NavLink>
          <NavLink key={Math.random()} className="nav-link" to={'/downloadoverviewpagesecond'}> <Trans>Download page second</Trans></NavLink> */}
        </ul>
      </nav>
      <div className="mx-2 text-center">V 2.1.3</div>
    </div>
  );
};

export default SideBar;

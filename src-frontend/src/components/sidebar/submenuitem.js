import React,{useState} from 'react';
import { NavLink } from "react-router-dom";
import { Trans } from 'react-i18next';

const SubMenuItem = ({childs,name,icon}) => {
	const [open,setOpen] = useState(false);
	const getRouteConf = () =>{
		let aChildRoutes = [];
		childs = childs || [];
		childs.forEach(({name,label,path,visible,isactive,componentType,childs}) => {
			if(visible && isactive){
				aChildRoutes.push({
					path:path.split(' ').join('').toLowerCase(),
					displayName:label,
					name:name,
					componentType,childs
				})
			}
		});
		return aChildRoutes;
	}

	const aConf = getRouteConf();
	
	const toggleOpen = (e) => {	
		e.preventDefault();
		setOpen(prev => !prev)
	}

	return (
		<>
			<li className={`nav-dropdown ${open ? 'open' : ''}`}>
				<span className='nav-dropdown-toggle nav-link' onClick={toggleOpen} style={styles.navlink}>
					<Trans>{name}</Trans>
				</span>
				<ul className="nav-dropdown-items">
					<li className="nav-item">
						{
							aConf.map(({name,path,displayName,childs,componentType},key) => {
								return  <NavLink key={key} className="nav-link" style={styles.navlink} to={path}> <Trans>{displayName}</Trans></NavLink>
							})
						}
					</li>
				</ul>
			</li>
		</>
	);
}


const styles = {
	navlink:{
		paddingLeft:'50px'
	}
}

export default SubMenuItem;
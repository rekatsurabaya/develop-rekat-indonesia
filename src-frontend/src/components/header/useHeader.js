import logo from '../../assets/images/logo.png';
import { useHistory ,useLocation } from 'react-router-dom';


const useHeader = (communityData) => {
    let sUUid = communityData.communityId, 
        aLanguageList = communityData.communityLanguageLinking,
        aList = aLanguageList.filter(e => e.isDefault),
        oRet = aList[0] == undefined ? aLanguageList[0] : aList[0],
        sLogo = communityData.logo ? communityData.logo : logo,
        sName =  communityData.name ? communityData.name : 'iMonitor NextGn',
        pathName =  useLocation();

    return {
        oRet,
        projectLogo:sLogo,
        projectName:sName,
        languageList:aLanguageList,
        sUUid,
        pathName,
    };
}

export default useHeader 

import moment from "moment";
export const computesectionMins = (response) => {
  if (response) {
    let appModules = []; //{module:"Survey",time:"3",userID:"4123"}
    let appModulesNew = [];
    for (var userModuleObj in response) {
      let appModulePerUser = response[userModuleObj];
      let startModuleNo = 1;
      let moduleLength = Object.keys(appModulePerUser).length;
      let userList = [];
      let noOfUsers = 0;
      if (Object.keys(appModulePerUser).length > 1) {
        let prevModule = {};
        for (var moduleObj in appModulePerUser) {
          if (startModuleNo <= moduleLength && startModuleNo != 1) {
            let startTime = new Date(prevModule.timestamp);
            let endTime = new Date(appModulePerUser[moduleObj].timestamp);
            var differenceInMiliseconds = endTime - startTime;
            var differenceInSeconds = Math.floor(
              differenceInMiliseconds / 1000
            );
            var differenceInMinutes = differenceInSeconds / 60;
            var differenceInHours = differenceInMinutes / 60;
            if (differenceInMinutes > 10) {
              differenceInSeconds = 10 * 60;
            }
            //appModulesNew.push({module:prevModule.module,timeInSeconds:differenceInSeconds,userID:prevModule.userId})
            let subModuleFlag = false;
            let parentModuleName = "";
            let moduleName = prevModule.module;
            if (
              prevModule.hasOwnProperty("submodule") &&
              prevModule.submodule != 0
            ) {
              subModuleFlag = true;
              parentModuleName = prevModule.module;
              moduleName = prevModule.submodule;
            }
            const index = appModules.findIndex(
              (data) => data.module === moduleName
            );
            if (index == -1) {
              userList = [];
              userList.push(userModuleObj);
              appModules.push({
                module: moduleName,
                timeInSeconds: differenceInSeconds,
                noOfusers: 1,
                users: userList,
                subModule: subModuleFlag,
                parentModule: parentModuleName,
              });
            } else {
              if(differenceInSeconds > 0){  
                let updateTime =
                appModules[index]["timeInSeconds"] + differenceInSeconds; // sum of time per module
              appModules[index]["timeInSeconds"] = updateTime;
              if (!appModules[index]["users"].includes(userModuleObj)) {
                appModules[index]["users"].push(userModuleObj);
                userList = appModules[index]["users"];
              }
              appModules[index]["noOfusers"] += 1;
              }
            }
          }
          prevModule = appModulePerUser[moduleObj]; // storing previous module tetails
          startModuleNo++;
        }
      }
    }
    appModules = appModules.map((e) => {
      let m = { ...e },
        { noOfusers, timeInSeconds } = e;
      m.timeInSeconds = Math.round(timeInSeconds);
      return m;
    });
    return appModules;
  } else {
    console.log("err");
  }
};

export const computeUserMins = (p_data) => {
  if (p_data) {
    let oUsers = {};
    for (let u in p_data) {
      let oAppUser = p_data[u],
        nStart = 1,
        nLen = Object.keys(oAppUser).length;
      if (nLen > 1) {
        let prevModule = {};
        for (var moduleObj in oAppUser) {
          if (nStart <= nLen && nStart !== 1) {
            let oMoment = moment(oAppUser[moduleObj].timestamp),
              nMonth = oMoment.month();
            let startTime = new Date(prevModule.timestamp);
            let endTime = new Date(oAppUser[moduleObj].timestamp);
            var differenceInMiliseconds = endTime - startTime;
            var differenceInSeconds = Math.floor(
              differenceInMiliseconds / 1000
            );
            var differenceInMinutes = differenceInSeconds / 60;
            if (differenceInMinutes > 10) {
              differenceInSeconds = 10 * 60;
            }
            if (!oUsers[u]) {
              oUsers[u] = {};
            }
            oUsers[u][nMonth] = (oUsers[u][nMonth] || 0) + differenceInSeconds;
          }
          prevModule = oAppUser[moduleObj];
          nStart++;
        }
      }
    }
    return oUsers;
  } else {
    return null;
  }
};

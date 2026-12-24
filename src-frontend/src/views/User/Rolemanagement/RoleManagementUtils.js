import _ from "lodash";

const transformFilterData = (
  selectedFilterDataObject,
  inboxFilterFlag = false
) => {
  let userRegQuestionOptionData = [];
  let uniqQuestionId = _.groupBy(
    selectedFilterDataObject?.registrationInfoFilter,
    "questionId"
  );

  Object.keys(uniqQuestionId).map((id) => {
    const levelOne = Object.keys(
      _.groupBy(
        uniqQuestionId[id],
        inboxFilterFlag
          ? "additionalParam.dependentquestionid"
          : "leveloneQuestionId"
      )
    );
    if (levelOne.length > 0) {
      let levelTwoObject = {
        questionIds: [id],
        optionMap: Object.keys(
          _.groupBy(
            _.groupBy(
              uniqQuestionId[id],
              inboxFilterFlag
                ? "additionalParam.dependentquestionid"
                : "leveloneQuestionId"
            )[id],
            inboxFilterFlag ? "optionkey" : "optionIndex"
          )
        ),
        dependentUserRegQuestionOptionData: [],
      };

      const levelTwo = Object.keys(
        _.groupBy(
          uniqQuestionId[id],
          inboxFilterFlag
            ? "additionalParam.dependentquestionid"
            : "leveloneQuestionId"
        )
      );

      let dependetLevel = [];
      levelTwo.map((depID, index) => {
        dependetLevel = [
          ...dependetLevel,
          ...Object.keys(
            _.groupBy(
              _.groupBy(
                uniqQuestionId[id],
                inboxFilterFlag
                  ? "additionalParam.dependentquestionid"
                  : "leveloneQuestionId"
              )[depID],
              "dependentLevel"
            )
          ),
        ];
      });

      levelTwo.map((depID, index) => {
        if (depID != id) {
          let temp = {
            questionIds: [depID],
            optionMap: Object.keys(
              _.groupBy(
                _.groupBy(
                  uniqQuestionId[id],
                  inboxFilterFlag
                    ? "additionalParam.dependentquestionid"
                    : "leveloneQuestionId"
                )[depID],
                inboxFilterFlag ? "optionkey" : "optionIndex"
              )
            ),
            dependentUserRegQuestionOptionData: [],
          };
          levelTwoObject.dependentUserRegQuestionOptionData = [
            ...levelTwoObject.dependentUserRegQuestionOptionData,
            temp,
          ];
        }
      });
      userRegQuestionOptionData = [
        ...userRegQuestionOptionData,
        levelTwoObject,
      ];
    } else {
      // let levelOneObject = {
      //   questionIds: [id],
      //   optionMap: Object.keys(
      //     _.groupBy(
      //       _.groupBy(
      //         uniqQuestionId[id],
      //         inboxFilterFlag
      //           ? "additionalParam.dependentquestionid"
      //           : "leveloneQuestionId"
      //       )[l],
      //       inboxFilterFlag ? "optionkey" : "optionIndex"
      //     )
      //   ),
      // };
      // userRegQuestionOptionData = [
      //   ...userRegQuestionOptionData,
      //   levelOneObject,
      // ];
    }
  });
  return userRegQuestionOptionData;
};

export const RoleManagementUtils = {
  transformFilterData: transformFilterData,
};

import React, { useState, useEffect } from "react";
import _ from "lodash";
import {
  Modal,
  ModalHeader,
  ModalBody,
  Button,
  Input,
  ModalFooter,
} from "reactstrap";
import { Tree } from "antd";
import { useTranslation } from "react-i18next";

const MenuSelectionModal = ({
  openModal,
  closeModal,
  componentMenuType,
  selectedComponentMenuList,
  actionType,
  componentSelectedSubmit,
  updateForm,
  ...props
}) => {
  const [t] = useTranslation();
  const [modal, setModal] = useState(false);
  const [editForm, seteditForm] = useState(false);

  const [expandedKeys, setExpandedKeys] = useState(["0-0-0", "0-0-1"]);
  const [checkedKeys, setCheckedKeys] = useState(["0-0-0"]);
  const [selectedKeys, setSelectedKeys] = useState([]);
  const [autoExpandParent, setAutoExpandParent] = useState(true);
  const [componentMenu, setComponentMenu] = useState([]);
  const [
    filteredSelectedComponentMenuList,
    setfilteredSelectedComponentMenuList,
  ] = useState([]);

  useEffect(() => {
    setfilteredSelectedComponentMenuList(selectedComponentMenuList);
    let list = computeComponentMenu(selectedComponentMenuList);
    setComponentMenu(list);
    computeActiveComponent(selectedComponentMenuList);
  }, [selectedComponentMenuList, openModal]);

  useEffect(() => {
    // if (actionType == "edit") {
    //   seteditForm(true);
    // }
  }, [openModal]);

  const computeComponentMenu = (selectedComponentMenuList) => {
    let updateMenuList = [];
    updateMenuList = selectedComponentMenuList.map((e, index) => {
      let { componentId, name, path, childs } = e;
      if (childs && childs.length > 0) {
        return {
          ...e,
          key: `${componentId}${index}${path}`,
          title: name,
          id: componentId,
          children: computeComponentMenu(childs),
        };
      }

      return {
        ...e,
        key: `${componentId}${index}${path}`,
        id: componentId,
        title: name,
      };
    });

    return updateMenuList;
  };

  const computeActiveComponent = (selectedComponentMenuList) => {
    let checkedcomp = [];
    const recurFunc = (selectedComponentMenuList) => {
      selectedComponentMenuList.map((e, index) => {
        let { componentId, name, path, isactive, childs } = e;
        if (childs && childs.length > 0) {
          return recurFunc(childs);
        }
        if (isactive) {
          checkedcomp.push(`${componentId}${index}${path}`);
        }
      });
    };
    recurFunc(selectedComponentMenuList);
    setCheckedKeys(checkedcomp);
  };

  const toggleModal = () => {
    // computeComponentSelection(checkedKeys);
    closeModal(!openModal);
  };

  const cancelModal = () => {
    toggleModal(!openModal);
  };

  const handleSubmit = () => {
    let finalComponent = _.cloneDeep(filteredSelectedComponentMenuList);

    finalComponent.forEach(function iter(a) {
      if (
        a.hasOwnProperty("key") &&
        a.hasOwnProperty("id") &&
        a.hasOwnProperty("title")
      ) {
        delete a.key;
        delete a.id;
        delete a.title;
      }
      if (a.hasOwnProperty("children")) {
        a.childs = _.cloneDeep(a.children);
        delete a.children;
      }
      Array.isArray(a.childs) && a.childs.forEach(iter);
    });
    componentSelectedSubmit(finalComponent);
    toggleModal();
  };

  const computeComponentSelection = (checkedKeys, nodeObj) => {
    let tempComp = _.cloneDeep(componentMenu);
    let selectedNode = _.concat(checkedKeys, nodeObj.halfCheckedKeys);

    tempComp.forEach(function iter(a) {
      if (selectedNode.includes(a.key)) {
        a.isactive = true;
      } else {
        a.isactive = false;
      }
      Array.isArray(a.children) && a.children.forEach(iter);
    });

    setfilteredSelectedComponentMenuList(tempComp);
  };

  const onExpand = (expandedKeys) => {
    console.log("onExpand", expandedKeys); // if not set autoExpandParent to false, if children expanded, parent can not collapse.
    // or, you can remove all expanded children keys.

    setExpandedKeys(expandedKeys);
    setAutoExpandParent(false);
  };

  const onCheck = (checkedKeys, nodeObj) => {
    setCheckedKeys(checkedKeys);
    computeComponentSelection(checkedKeys, nodeObj);
  };

  const onSelect = (selectedKeys, info) => {
    setSelectedKeys(selectedKeys);
  };

  return (
    <Modal
      id="menu-selection-modal"
      isOpen={openModal}
      toggle={toggleModal}
      size="lg"
    >
      <ModalHeader toggle={toggleModal}>
        {componentMenuType == "dashboardSections"
          ? t("Dashboard")
          : t("Mobile")}{" "}
        {t("menu list")}
        <Button variant="primary" onClick={toggleModal}>
          <i className="fa fa-window-close"></i>
        </Button>
      </ModalHeader>
      <ModalBody className="p-3">
        <Tree
          checkable
          onExpand={onExpand}
          expandedKeys={expandedKeys}
          autoExpandParent={autoExpandParent}
          onCheck={(checkedKeys, nodeObj) => onCheck(checkedKeys, nodeObj)}
          checkedKeys={checkedKeys}
          onSelect={(e) => onSelect(e)}
          selectedKeys={selectedKeys}
          treeData={componentMenu}
        />
      </ModalBody>
      <ModalFooter>
        <Button color="primary" size="md" onClick={() => handleSubmit()}>
          {t("Done")}
        </Button>
        <Button color="secondary" size="md" onClick={() => cancelModal()}>
          {t("Cancel")}
        </Button>
      </ModalFooter>
    </Modal>
  );
};

export default MenuSelectionModal;

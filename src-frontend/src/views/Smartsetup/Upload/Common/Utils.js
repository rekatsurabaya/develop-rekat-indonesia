import swal from "sweetalert";

const onFileDropComplete = (files, permittedfileExt) => {
        // console.log(files[0].path);
        let ext = files[0]?.path.split(".");
        // console.log(ext[1], props);
        let checkExt = (permittedfileExt || []).includes(ext[1]);
        checkExt === true ? console.log("File found") : swal({
          title: "Error",
          text: `.${ext[1]} not supported`,
          icon: "error",
          button: "OK",
})
}

export const uploadUtils = {
    onFileDropComplete : onFileDropComplete,
}
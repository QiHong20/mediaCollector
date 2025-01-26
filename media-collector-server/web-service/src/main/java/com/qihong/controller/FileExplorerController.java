package com.qihong.controller;

import com.qihong.model.vo.FileExplorerFileItemVO;
import com.qihong.model.vo.FileExplorerRequestVO;
import com.qihong.model.vo.FileExplorerResponseVO;
import com.qihong.model.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/fileExplorer")
@Slf4j
public class FileExplorerController extends BaseController {


    @GetMapping("root")
    public Result<List<FileExplorerFileItemVO>> root() {
        return success(Arrays.stream(File.listRoots()).map(FileExplorerFileItemVO::from).toList());
    }

    @PostMapping("explorer")
    public Result<FileExplorerResponseVO> explorer(@RequestBody FileExplorerRequestVO fileExplorerRequestVO) {
        File file = new File(fileExplorerRequestVO.getFilePath());
        File[] array = file.listFiles(File::isDirectory);
        List<File> childFile = Arrays.stream(array==null?new File[]{}:array).toList();
        FileExplorerResponseVO fileExplorerResponseVO = new FileExplorerResponseVO();
        fileExplorerResponseVO.setFileList(childFile.stream().map(FileExplorerFileItemVO::from).collect(Collectors.toList()));
        File parentFile = file.getParentFile();
        if (parentFile != null) {
            fileExplorerResponseVO.setParentFilePath(parentFile.getAbsolutePath());
        }

        return success(fileExplorerResponseVO);
    }

}

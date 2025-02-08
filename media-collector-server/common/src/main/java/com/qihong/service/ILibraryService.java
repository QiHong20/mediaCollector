package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Library;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.model.vo.NameCloudReportVO;
import com.qihong.utils.DataDecrypt;
import com.qihong.utils.DataEncrypt;

import java.util.List;

/**
 *
 */
public interface ILibraryService extends IService<Library> {

    void scan(Integer id);

    List<Library> selectByType(LibraryTypeEnum libraryTypeEnum);

//    DataEncrypt getDataEncrypt(Integer libraryId);

//    DataDecrypt getDataDecrypt(Integer libraryId);


    List<NameCloudReportVO> nameCloud(LibraryTypeEnum libraryTypeEnum, String type, List<Integer> libraryIdList);

    String getDataPwd(Integer libraryId);

    Library getByName(String name);
}

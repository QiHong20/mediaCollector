//package com.qihong.common.task;
//
//import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
//import com.qihong.common.Handler;
//import com.qihong.common.task.executor.BaseTask;
//import com.qihong.model.entity.Cartoon;
//import com.qihong.model.entity.CartoonPage;
//import com.qihong.model.enums.CartoonSourceEnum;
//import com.qihong.model.enums.DownloadedEnum;
//import com.qihong.service.ICartoonPageService;
//import com.qihong.service.ICartoonService;
//import com.qihong.utils.FileUtils;
//import com.qihong.utils.JsonUtils;
//import com.qihong.utils.SpringContextUtils;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.collections4.CollectionUtils;
//import org.apache.commons.lang3.ArrayUtils;
//import org.apache.commons.lang3.StringUtils;
//
//import java.io.File;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.List;
//import java.util.Objects;
//
///**
// * 扫描文件任务
// *
// * @author qihong
// */
//@Slf4j
//public class ScanCartoonFileTask<T> extends BaseTask {
//    /**
//     * 路径
//     */
//    private String[] paths;
//
//
//    private Handler handler;
//
//    public ScanCartoonFileTask(String[] paths, Handler<T> handler) {
//        this.paths = paths;
//        this.handler = handler;
//    }
//
//    @Override
//    public String getTaskName() {
//        return "更新数据源";
//    }
//
//    @Override
//    public void task() {
//        log.info("正在扫描文件 path is {}", JsonUtils.toJson(paths));
//
//        //去重
//        for (String path : this.paths) {
//            if (Thread.interrupted()) {
//                return;
//            }
//            checkAndAddFilePath(path);
//        }
//        ICartoonService cartoonService = SpringContextUtils.getBean(ICartoonService.class);
//        List<Cartoon> cartoonList = cartoonService.list(new QueryWrapper<Cartoon>().eq("source", CartoonSourceEnum.LOCAL.getType()));
//        for (Cartoon cartoon : cartoonList) {
//            File file = new File(cartoon.getFilePath());
//            if (!file.exists()) {
//                cartoonService.removeOne(cartoon.getId());
//            }
//        }
//        log.info("当前用户操作队列数量为{}", this.getTaskLength() - 1);
//    }
//
//    private void checkAndAddFilePath(String filePath) {
//
//        File directory = new File(filePath);
//        //获取文件夹下的所有文件
//        File[] fileList = directory.listFiles();
//        if (ArrayUtils.isEmpty(fileList)) {
//            return;
//        }
//        ICartoonService cartoonService = SpringContextUtils.getBean(ICartoonService.class);
//        ICartoonPageService cartoonPageService = SpringContextUtils.getBean(ICartoonPageService.class);
//        List<File> cartoonList = new ArrayList<>();
//        for (File file : fileList) {
//            //如果有图片则表示该文件是部漫画。
//            if (file.isFile() && FileUtils.isImage(file)) {
//                cartoonList.add(file);
//            }
//            if (file.isDirectory()) {
//                this.checkAndAddFilePath(file.getAbsolutePath());
//            }
//        }
//        if (CollectionUtils.isEmpty(cartoonList)) {
//            return;
//        }
//        // 检测是否已经存在
//        Cartoon cartoon = cartoonService.getByFilePath(filePath);
//        if (cartoon == null) {
//            Cartoon newCartoon = new Cartoon();
//            newCartoon.setCreateTime(new Date());
//            newCartoon.setFilePath(filePath);
//            newCartoon.setSource(CartoonSourceEnum.LOCAL.getType());
//            newCartoon.setDownloaded(DownloadedEnum.DONE.getType());
//            newCartoon.setTitle(directory.getName());
//            cartoonService.save(newCartoon);
//
//            handler.handle(newCartoon);
//
////            int sort = 1;
//            //保存
//            for (File cartoonFile : cartoonList) {
//                cartoonPageService.saveLocalPage(newCartoon, cartoonFile);
//            }
//        } else {
//            //查看已有的cartoonPage 和库里的cartoonPage
//            //保留本地有的 删除库里存在本地不存在的
//            List<CartoonPage> cartoonPageList = cartoonPageService.getByCartoonId(cartoon.getId());
//            //保存不存在库里的文件
//            cartoonList.stream().filter(v -> {
//                for (CartoonPage cartoonPage : cartoonPageList) {
//                    if (StringUtils.equals(cartoonPage.getFilePath(), v.getAbsolutePath())) {
//                        return false;
//                    }
//                }
//                return true;
//            }).forEach(v -> {
//                cartoonPageService.saveLocalPage(cartoon, v);
//            });
//
//            //删除本地不存在的数据
//            cartoonPageList.stream()
//                    //获取已经下载的page
//                    .filter(v -> Objects.equals(v.getDownloaded(), DownloadedEnum.DONE.getType()))
//                    //获取不存在本地目录的peage
//                    .filter(v -> !new File(v.getFilePath()).exists())
//                    //删除这些page
//                    .forEach(v -> cartoonPageService.removeById(v.getId()));
//        }
//
//
//    }
//
//}

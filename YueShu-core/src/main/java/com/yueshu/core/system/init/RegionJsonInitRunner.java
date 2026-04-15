package com.yueshu.core.system.init;

import com.alibaba.fastjson2.JSON;
import com.yueshu.core.rustfs.RustFSStorageService;
import com.yueshu.core.system.domain.vo.RegionCascaderNodeVO;
import com.yueshu.core.system.service.SysRegionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RegionJsonInitRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(RegionJsonInitRunner.class);
    private static final int MAX_RETRY = 3;
    private static final long RETRY_SLEEP_MILLIS = 1500L;

    @Autowired
    private RustFSStorageService rustFSStorageService;

    @Autowired
    private SysRegionService sysRegionService;

    @Value("${rustfs.public-assets-dir:public-assets}")
    private String publicAssetsDir;

    @Override
    public void run(ApplicationArguments args) {
        String objectKey = buildRegionObjectKey();
        for (int attempt = 1; attempt <= MAX_RETRY; attempt++) {
            try {
                if (rustFSStorageService.existsObjectStrict(objectKey)) {
                    log.info("RustFS 已存在区域静态文件，跳过初始化: {}", objectKey);
                    return;
                }
                List<RegionCascaderNodeVO> regionTree = sysRegionService.getRegionCascaderTree();
                String regionJson = JSON.toJSONString(regionTree);
                rustFSStorageService.putTextObject(objectKey, regionJson, "application/json; charset=utf-8");
                log.info("RustFS 区域静态文件初始化完成: {}", objectKey);
                return;
            } catch (Exception e) {
                if (attempt >= MAX_RETRY) {
                    log.error("RustFS 区域静态文件初始化失败，重试耗尽: {}", objectKey, e);
                    return;
                }
                log.warn("RustFS 区域静态文件初始化第{}次失败，准备重试: {}", attempt, objectKey, e);
                sleepQuietly(RETRY_SLEEP_MILLIS);
            }
        }
    }

    private String buildRegionObjectKey() {
        String dir = normalizePathSegment(publicAssetsDir);
        if (dir.isEmpty()) {
            return "region.json";
        }
        return dir + "/region.json";
    }

    private String normalizePathSegment(String path) {
        if (path == null) return "";
        String p = path.trim();
        while (p.startsWith("/")) p = p.substring(1);
        while (p.endsWith("/")) p = p.substring(0, p.length() - 1);
        return p;
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

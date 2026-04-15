package com.yueshu.core.system.controller;

import com.yueshu.core.common.Result;
import com.yueshu.core.rustfs.RustFSStorageService;
import com.yueshu.core.system.domain.vo.RegionCascaderNodeVO;
import com.yueshu.core.system.service.SysRegionService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/system/region")
public class SysRegionController {

    @Autowired
    private SysRegionService sysRegionService;

    @Autowired
    private RustFSStorageService rustFSStorageService;

    @Value("${rustfs.public-assets-dir:public-assets}")
    private String publicAssetsDir;

    @GetMapping("/cascader")
    @Operation(summary = "获取省市区级联数据（Redis优先）")
    public Result<List<RegionCascaderNodeVO>> getCascaderTree() {
        return Result.success(sysRegionService.getRegionCascaderTree());
    }

    @GetMapping("/region-json-url")
    @Operation(summary = "获取 RustFS 上 region.json 直链（前端优先 fetch 该 JSON，失败再回退 /cascader）")
    public Result<String> getRegionJsonUrl() {
        String objectKey = buildRegionObjectKey();
        return Result.success(rustFSStorageService.getObjectUrl(objectKey));
    }

    private String buildRegionObjectKey() {
        String dir = normalizePathSegment(publicAssetsDir);
        if (dir.isEmpty()) return "region.json";
        return dir + "/region.json";
    }

    private String normalizePathSegment(String path) {
        if (path == null) return "";
        String p = path.trim();
        while (p.startsWith("/")) p = p.substring(1);
        while (p.endsWith("/")) p = p.substring(0, p.length() - 1);
        return p;
    }
}

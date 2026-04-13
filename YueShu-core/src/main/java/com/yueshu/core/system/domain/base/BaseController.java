package com.yueshu.core.system.domain.base;

import cn.dev33.satoken.annotation.SaCheckEL;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author yuetao
 * T 实体类
 * C 新建dto
 * U 更新dto
 */
@RestController
public abstract class BaseController<T extends BaseDO<T>, C, U> {
    @Autowired
    protected BaseService<T> baseService;

    // 校验权限注解里的前缀 结合SPel表达式
    public abstract String getPermissionPrefix();

    // 校验数据唯一 一般传单个值 传多个值则判断组合唯一
    public abstract List<SFunction<T, ?>> uniqueField();


    @PostMapping("/base-list")
    @SaCheckEL("this.getPermissionPrefix()?.isEmpty() ? true : stp.checkPermission(this.getPermissionPrefix()+':view')")
//    @SaCheckEL("stp.checkPermission(this.getPermissionPrefix()+':view')")
    @Operation(summary = "默认接口分页查询列表")
    public Result<PageResult<T>> queryList(@RequestBody PageQuery<T> query) {
        PageResult<T> tPageResult = baseService.basePageList(query);
        return Result.success(tPageResult);
    }

    @PostMapping("/base-add")
    @SaCheckEL("this.getPermissionPrefix()?.isEmpty() ? true : stp.checkPermission(this.getPermissionPrefix()+':add')")
//    @SaCheckEL("stp.checkPermission(this.getPermissionPrefix()+':add')")
    @Operation(summary = "默认接口新增")
    public Result<Void> create(@Valid @RequestBody C createDTO) {
        baseService.baseSave(createDTO, uniqueField());
        return Result.success();
    }

    @PutMapping("/base-update")
    @SaCheckEL("this.getPermissionPrefix()?.isEmpty() ? true : stp.checkPermission(this.getPermissionPrefix()+':edit')")
//    @SaCheckEL("stp.checkPermission(this.getPermissionPrefix()+':edit')")
    @Operation(summary = "默认接口更新")
    public Result<Void> update(@Valid @RequestBody U updateDTO) {
        baseService.baseUpdate(updateDTO, uniqueField());
        return Result.success();
    }

    @DeleteMapping("/base-delete")
    @SaCheckEL("this.getPermissionPrefix()?.isEmpty() ? true : stp.checkPermission(this.getPermissionPrefix()+':delete')")
//    @SaCheckEL("stp.checkPermission(this.getPermissionPrefix()+':delete')")
    @Operation(summary = "默认接口删除")
    public Result<Void> deleteByIds(@RequestParam List<Long> ids) {
        baseService.baseDeleteByIds(ids);
        return Result.success();
    }
}

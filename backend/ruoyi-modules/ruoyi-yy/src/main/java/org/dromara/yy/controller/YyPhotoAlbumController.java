package org.dromara.yy.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.excel.utils.ExcelUtil;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.web.core.BaseController;
import org.dromara.yy.domain.bo.YyPhotoAlbumBo;
import org.dromara.yy.domain.vo.YyPhotoAlbumVo;
import org.dromara.yy.service.IYyPhotoAlbumService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客片相册
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/yy/photoAlbum")
public class YyPhotoAlbumController extends BaseController {

    private final IYyPhotoAlbumService yyPhotoAlbumService;

    /**
     * 查询客片相册列表
     */
    @SaCheckPermission("yy:photo:list")
    @GetMapping("/list")
    public TableDataInfo<YyPhotoAlbumVo> list(YyPhotoAlbumBo bo, PageQuery pageQuery) {
        return yyPhotoAlbumService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出客片相册列表
     */
    @SaCheckPermission("yy:photo:export")
    @Log(title = "客片相册", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(YyPhotoAlbumBo bo, HttpServletResponse response) {
        List<YyPhotoAlbumVo> list = yyPhotoAlbumService.queryList(bo);
        ExcelUtil.exportExcel(list, "客片相册", YyPhotoAlbumVo.class, response);
    }

    /**
     * 获取客片相册详细信息
     */
    @SaCheckPermission("yy:photo:query")
    @GetMapping("/{id}")
    public R<YyPhotoAlbumVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(yyPhotoAlbumService.queryById(id));
    }

    /**
     * 新增客片相册
     */
    @SaCheckPermission("yy:photo:add")
    @Log(title = "客片相册", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody YyPhotoAlbumBo bo) {
        return toAjax(yyPhotoAlbumService.insertByBo(bo));
    }

    /**
     * 修改客片相册
     */
    @SaCheckPermission("yy:photo:edit")
    @Log(title = "客片相册", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody YyPhotoAlbumBo bo) {
        return toAjax(yyPhotoAlbumService.updateByBo(bo));
    }

    /**
     * 删除客片相册
     */
    @SaCheckPermission("yy:photo:remove")
    @Log(title = "客片相册", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(yyPhotoAlbumService.deleteWithValidByIds(List.of(ids), true));
    }
}

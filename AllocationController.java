package com.clothes.clothes.allocation.controller;

import java.util.List;

import com.clothes.clothes.allocation.service.IAllocationService;
import com.clothes.clothes.donate.domain.Donate;
import com.clothes.clothes.donate.service.IDonateService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.clothes.common.annotation.Log;
import com.clothes.common.core.controller.BaseController;
import com.clothes.common.core.domain.AjaxResult;
import com.clothes.common.enums.BusinessType;

import java.io.InputStream;

import org.springframework.web.multipart.MultipartFile;
import com.clothes.clothes.allocation.domain.Allocation;
import com.clothes.common.utils.poi.ExcelUtil;
import com.clothes.common.core.page.TableDataInfo;

/**
 * 衣物分配Controller
 *
 * @author clothes
 * @date 2025-05-14
 */
@RestController
@RequestMapping("/clothes/allocation")
public class AllocationController extends BaseController {
    @Autowired
    private IAllocationService allocationService;

    @Autowired
    private IDonateService donateService;

    /**
     * 查询衣物分配列表
     */
//    @PreAuthorize("@ss.hasPermi('clothes:allocation:list')")
    @GetMapping("/list")
    public TableDataInfo list(Allocation allocation) {
        startPage();
        List<Allocation> list = allocationService.selectAllocationList(allocation);
        return getDataTable(list);
    }

    /**
     * 导出衣物分配列表
     */
//    @PreAuthorize("@ss.hasPermi('clothes:allocation:export')")
    @Log(title = "衣物分配", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Allocation allocation) {
        List<Allocation> list = allocationService.selectAllocationList(allocation);
        ExcelUtil<Allocation> util = new ExcelUtil<Allocation>(Allocation.class);
        util.exportExcel(response, list, "衣物分配数据");
    }

    /**
     * 下载模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil<Allocation> util = new ExcelUtil<Allocation>(Allocation.class);
        util.importTemplateExcel(response, "衣物分配数据");
    }

    /**
     * 导入数据
     */
    @Log(title = "衣物分配", businessType = BusinessType.IMPORT)
//    @PreAuthorize("@ss.hasPermi('clothes:allocation:import')")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file) throws Exception {
        ExcelUtil<Allocation> util = new ExcelUtil<Allocation>(Allocation.class);
        InputStream inputStream = file.getInputStream();
        List<Allocation> list = util.importExcel(inputStream);
        inputStream.close();
        int count = allocationService.batchInsertAllocation(list);
        return AjaxResult.success("导入成功" + count + "条信息！");
    }

    /**
     * 获取衣物分配详细信息
     */
//    @PreAuthorize("@ss.hasPermi('clothes:allocation:query')")
    @GetMapping(value = "/{allocationId}")
    public AjaxResult getInfo(@PathVariable("allocationId") String allocationId) {
        return success(allocationService.selectAllocationByAllocationId(allocationId));
    }

    /**
     * 新增衣物分配
     */
//    @PreAuthorize("@ss.hasPermi('clothes:allocation:add')")
    @Log(title = "衣物分配", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Allocation allocation) {
        Donate donate = new Donate();
        donate.setDonateId(allocation.getAllocationId());
        donate.setStatus("已分配");
        donateService.updateDonate(donate);
        return toAjax(allocationService.insertAllocation(allocation));
    }

    /**
     * 修改衣物分配
     */
//    @PreAuthorize("@ss.hasPermi('clothes:allocation:edit')")
    @Log(title = "衣物分配", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Allocation allocation) {
        return toAjax(allocationService.updateAllocation(allocation));
    }

    /**
     * 删除衣物分配
     */
//    @PreAuthorize("@ss.hasPermi('clothes:allocation:remove')")
    @Log(title = "衣物分配", businessType = BusinessType.DELETE)
    @DeleteMapping("/{allocationIds}")
    public AjaxResult remove(@PathVariable String[] allocationIds) {
        return toAjax(allocationService.deleteAllocationByAllocationIds(allocationIds));
    }
}

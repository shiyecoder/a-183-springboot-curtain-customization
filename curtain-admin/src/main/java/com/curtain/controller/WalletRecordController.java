package com.curtain.controller;

import com.curtain.common.PageResult;
import com.curtain.common.Result;
import com.curtain.entity.WalletRecord;
import com.curtain.service.WalletRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 钱包流水控制器
 */
@RestController
@RequestMapping("/api/wallet-record")
public class WalletRecordController {

    @Autowired
    private WalletRecordService walletRecordService;

    @GetMapping("")
    public Result<PageResult<WalletRecord>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer changeType,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(walletRecordService.getList(pageNum, pageSize, userId, changeType));
    }
}

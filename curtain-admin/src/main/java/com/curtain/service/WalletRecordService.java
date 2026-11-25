package com.curtain.service;

import com.curtain.common.PageResult;
import com.curtain.entity.WalletRecord;
import com.curtain.mapper.WalletRecordMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 钱包流水服务
 */
@Service
public class WalletRecordService {

    @Autowired
    private WalletRecordMapper walletRecordMapper;

    public PageResult<WalletRecord> getList(int pageNum, int pageSize, Long userId, Integer changeType) {
        PageHelper.startPage(pageNum, pageSize);
        List<WalletRecord> list = walletRecordMapper.selectList(userId, changeType);
        PageInfo<WalletRecord> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    public void addRecord(Long userId, Integer changeType, BigDecimal amount, BigDecimal balanceAfter,
                          String relatedOrderNo, String remark) {
        WalletRecord record = new WalletRecord();
        record.setUserId(userId);
        record.setChangeType(changeType);
        record.setAmount(amount);
        record.setBalanceAfter(balanceAfter);
        record.setRelatedOrderNo(relatedOrderNo);
        record.setRemark(remark);
        walletRecordMapper.insert(record);
    }
}

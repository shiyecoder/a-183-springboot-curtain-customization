package com.curtain.mapper;

import com.curtain.entity.WalletRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 钱包流水Mapper
 */
public interface WalletRecordMapper {

    List<WalletRecord> selectList(@Param("userId") Long userId, @Param("changeType") Integer changeType);

    int insert(WalletRecord record);
}

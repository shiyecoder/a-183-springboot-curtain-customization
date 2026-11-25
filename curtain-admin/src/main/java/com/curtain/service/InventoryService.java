package com.curtain.service;

import com.curtain.common.PageResult;
import com.curtain.entity.Inventory;
import com.curtain.mapper.InventoryMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

/**
 * 库存服务类
 */
@Service
public class InventoryService {

    @Autowired
    private InventoryMapper inventoryMapper;

    /** 分页查询库存列表 */
    public PageResult<Inventory> getList(int pageNum, int pageSize, String itemName, Integer itemType, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Inventory> list = inventoryMapper.selectList(itemName, itemType, status);
        PageInfo<Inventory> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /** 根据ID查询库存 */
    public Inventory getById(Long id) {
        return inventoryMapper.selectById(id);
    }

    /** 新增库存 */
    public void add(Inventory inventory) {
        inventoryMapper.insert(inventory);
    }

    /** 更新库存 */
    public void update(Inventory inventory) {
        inventoryMapper.update(inventory);
    }

    /** 按名称扣减原材料库存 */
    @Transactional
    public void deductMaterialInventory(String itemName, Integer quantity) {
        if (itemName == null || itemName.isEmpty() || quantity == null || quantity <= 0) {
            return;
        }
        Inventory inventory = inventoryMapper.selectByNameAndType(itemName, 1);
        if (inventory == null) {
            return;
        }
        int current = inventory.getQuantity() == null ? 0 : inventory.getQuantity();
        if (current < quantity) {
            throw new RuntimeException("原材料库存不足：" + itemName + " 当前库存" + current + "，需扣减" + quantity);
        }
        inventoryMapper.updateQuantity(inventory.getId(), current - quantity);
    }

    /** 删除库存 */
    public void delete(Long id) {
        inventoryMapper.deleteById(id);
    }

    /** 查询库存预警列表 */
    public List<Map<String, Object>> getWarningList() {
        return inventoryMapper.selectWarningList();
    }
}

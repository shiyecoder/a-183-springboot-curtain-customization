package com.curtain.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 面料材质实体类
 * 对应数据库表 fabric_material
 */
public class FabricMaterial implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 材质ID */
    private Long id;

    /** 材质名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 每米价格 */
    private BigDecimal pricePerMeter;

    /** 颜色 */
    private String color;

    /** 质地 */
    private String texture;

    /** 库存数量(米) */
    private Integer stockQuantity;

    /** 状态(0禁用 1启用) */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    // Getter和Setter方法
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPricePerMeter() { return pricePerMeter; }
    public void setPricePerMeter(BigDecimal pricePerMeter) { this.pricePerMeter = pricePerMeter; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getTexture() { return texture; }
    public void setTexture(String texture) { this.texture = texture; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}

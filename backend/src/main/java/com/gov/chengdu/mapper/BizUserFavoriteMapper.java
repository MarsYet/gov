package com.gov.chengdu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gov.chengdu.entity.BizUserFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface BizUserFavoriteMapper extends BaseMapper<BizUserFavorite> {

    /**
     * 查询用户收藏的事项详情列表（联表查询）
     */
    @Select("SELECT f.id AS id, f.item_id AS itemId, f.create_time AS createTime, " +
            "s.item_name AS itemName, s.item_code AS itemCode, s.description AS description, " +
            "s.category_id AS categoryId, s.category_name AS categoryName, " +
            "s.category_code AS categoryCode, s.processing_time AS processingTime, " +
            "s.required_materials AS requiredMaterials, s.dept_name AS deptName, " +
            "s.office_address AS officeAddress, s.contact_phone AS contactPhone, " +
            "s.office_hours AS officeHours " +
            "FROM biz_user_favorite f " +
            "LEFT JOIN biz_service_item s ON f.item_id = s.id " +
            "WHERE f.user_id = #{userId} " +
            "ORDER BY f.create_time DESC")
    List<Map<String, Object>> selectFavoriteItems(Long userId);
}

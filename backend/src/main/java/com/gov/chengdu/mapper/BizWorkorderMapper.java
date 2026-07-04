package com.gov.chengdu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gov.chengdu.entity.BizWorkorder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface BizWorkorderMapper extends BaseMapper<BizWorkorder> {

    @Select("SELECT d.id, d.dept_name AS name, d.district_name AS districtName, " +
            "COUNT(w.id) AS total, " +
            "SUM(CASE WHEN w.status = '待受理' THEN 1 ELSE 0 END) AS pendingAssign, " +
            "SUM(CASE WHEN w.status IN ('受理中','审批中','待办结') THEN 1 ELSE 0 END) AS processing, " +
            "SUM(CASE WHEN w.status IN ('已办结','已完成') THEN 1 ELSE 0 END) AS completed, " +
            "SUM(CASE WHEN w.status = '已驳回' THEN 1 ELSE 0 END) AS rejected, " +
            "ROUND(AVG(CASE WHEN w.rating IS NOT NULL THEN w.rating END), 2) AS avgRating, " +
            "ROUND(SUM(CASE WHEN w.rating IS NOT NULL AND w.rating >= 4 THEN 1 ELSE 0 END) * 100.0 / NULLIF(COUNT(w.rating), 0), 2) AS satisfactionRate " +
            "FROM sys_dept d LEFT JOIN biz_workorder w ON d.id = w.dept_id AND w.deleted = 0 " +
            "WHERE d.deleted = 0 " +
            "GROUP BY d.id, d.dept_name, d.district_name " +
            "ORDER BY total DESC")
    List<Map<String, Object>> selectDeptStatistics();

    @Select("SELECT d.id, d.district_name AS name, " +
            "COUNT(w.id) AS total, " +
            "SUM(CASE WHEN w.status = '待受理' THEN 1 ELSE 0 END) AS pendingAssign, " +
            "SUM(CASE WHEN w.status IN ('受理中','审批中','待办结') THEN 1 ELSE 0 END) AS processing, " +
            "SUM(CASE WHEN w.status IN ('已办结','已完成') THEN 1 ELSE 0 END) AS completed, " +
            "SUM(CASE WHEN w.status = '已驳回' THEN 1 ELSE 0 END) AS rejected, " +
            "ROUND(AVG(CASE WHEN w.rating IS NOT NULL THEN w.rating END), 2) AS avgRating, " +
            "ROUND(SUM(CASE WHEN w.rating IS NOT NULL AND w.rating >= 4 THEN 1 ELSE 0 END) * 100.0 / NULLIF(COUNT(w.rating), 0), 2) AS satisfactionRate " +
            "FROM sys_district d LEFT JOIN biz_workorder w ON d.id = w.district_id AND w.deleted = 0 " +
            "WHERE d.deleted = 0 " +
            "GROUP BY d.id, d.district_name " +
            "ORDER BY total DESC")
    List<Map<String, Object>> selectDistrictStatistics();
}

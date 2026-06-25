package com.example.gradesystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.gradesystem.entity.Clazz;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ClassMapper extends BaseMapper<Clazz> {
}

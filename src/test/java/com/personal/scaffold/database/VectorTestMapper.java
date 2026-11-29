package com.personal.scaffold.database;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.postgresql.util.PGobject;

import java.util.List;

@Mapper
public interface VectorTestMapper {
    @Insert("INSERT INTO vector_test (id, embedding) VALUES (#{id}, #{embedding,jdbcType=OTHER})")
    void insert(@Param("id") int id, @Param("embedding") PGobject embedding);

    @Select("SELECT embedding::text FROM vector_test WHERE id = #{id}")
    String findEmbedding(@Param("id") int id);

    @Select("SELECT id FROM vector_test ORDER BY embedding <=> #{embedding,jdbcType=OTHER}, id")
    List<Integer> nearest(@Param("embedding") PGobject embedding);
}

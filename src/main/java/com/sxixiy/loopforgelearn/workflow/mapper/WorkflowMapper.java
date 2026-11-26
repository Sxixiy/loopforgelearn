package com.sxixiy.loopforgelearn.workflow.mapper;
import com.sxixiy.loopforgelearn.workflow.model.Workflow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface WorkflowMapper {

    @Insert("""
            INSERT INTO workflows (name, description, status)
            VALUES (#{name}, #{description}, 'DRAFT')
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Workflow workflow);

    @Select("""
            SELECT id, name, description, status
            FROM workflows
            WHERE id = #{id}
            """)
    Workflow findById(Long id);

    @Select("""
        SELECT id, name, description, status
        FROM workflows
        WHERE id = #{id}
        FOR UPDATE
        """)
    Workflow findByIdForUpdate(Long id);
}

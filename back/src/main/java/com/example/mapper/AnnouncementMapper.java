package com.example.mapper;

import com.example.entity.Announcement;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AnnouncementMapper {
    @Select("SELECT * FROM announcement")
    List<Announcement> getAllAnnouncements();

    @Select("SELECT * FROM announcement WHERE id = #{id}")
    Announcement getAnnouncementById(int id);

    @Insert("INSERT INTO announcement (title, content, publishDate) VALUES (#{title}, #{content}, #{publishDate})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int addAnnouncement(Announcement announcement);

    @Update("UPDATE announcement SET title = #{title}, content = #{content}, publishDate = #{publishDate} WHERE id = #{id}")
    int updateAnnouncement(Announcement announcement);

    @Delete("DELETE FROM announcement WHERE id = #{id}")
    int deleteAnnouncement(int id);

    @Select("SELECT * FROM announcement WHERE title LIKE CONCAT('%', #{name}, '%')")
    List<Announcement> searchAnnouncementByName(String name);

}
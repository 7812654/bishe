package com.example.mapper;

import com.example.entity.Venue;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface VenueMapper {
    @Select("SELECT * FROM venue")
    List<Venue> getAllVenues();

    @Insert("INSERT INTO venue (name, province, city, district, address, type, price, peopleNum, commend, facilities, imageUrls, date,teams,id) VALUES (#{name}, #{province}, #{city}, #{district}, #{address}, #{type}, #{price}, #{peopleNum}, #{commend}, #{facilities}, #{imageUrls}, #{date},#{teams},#{id})")
    int addVenue(Venue venue);

    @Update("UPDATE venue SET name=#{name}, province=#{province}, city=#{city}, district=#{district}, address=#{address}, type=#{type}, price=#{price}, peopleNum=#{peopleNum}, commend=#{commend}, facilities=#{facilities}, imageUrls=#{imageUrls} WHERE id=#{id}")
    int updateVenue(Venue venue);

    @Delete("DELETE FROM venue WHERE id=#{id}")
    int deleteVenue(int id);
    @Select("SELECT * FROM venue WHERE name LIKE CONCAT('%', #{name}, '%')")
    List<Venue> searchVenuesByName(String name);
}
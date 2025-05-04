package com.example.mapper;

import com.example.entity.Room;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;



@Mapper
public interface RoomMapper {

@Insert("insert into room(roomId, name, province, city, district, address, type, price, peopleNum, commend, facilities, toiletries, foods, imageUrls, status) values(#{roomId}, #{name}, #{province}, #{city}, #{district}, #{address}, #{type}, #{price}, #{peopleNum}, #{commend}, #{facilities}, #{toiletries}, #{foods},#{imageUrls},#{status})")

int AddRoom(Room room);




}

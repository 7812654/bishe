package com.example.service;

import com.example.entity.Room;
import com.example.mapper.RoomMapper;
import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

@Service
public class MerchantService {
    @Resource
    RoomMapper roomMapper;

    private static final Set<String> generatedRoomIds = new HashSet<>();
    private static final Random random = new Random();

    public int AddRoom( Room room){

       room.setRoomId(generateRoomId());
       room.setStatus("空闲");

        return roomMapper.AddRoom(room);
    }
    private String generateRoomId() {
        String roomId;
        do {
            roomId = String.format("%06d", random.nextInt(1000000));
        } while (generatedRoomIds.contains(roomId));
        generatedRoomIds.add(roomId);
        return roomId;
    }
}

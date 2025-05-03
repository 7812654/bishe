package com.example.mapper;

import com.example.entity.Account;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {

    @Select("select * from db_count where (username = #{text} or email = #{text}) and role = #{role}")
    Account findAccountByNameOrEmailAndRole(String text, String role);


    @Insert("insert into db_count(username, password, email, role) values(#{username}, #{password}, #{email}, #{role})")
    int createAccount(String username, String password, String email, String role);


    @Update("UPDATE db_count SET password = #{password}, username = #{username} WHERE email = #{email}")
    int updateUser(String username, String password, String email);
}

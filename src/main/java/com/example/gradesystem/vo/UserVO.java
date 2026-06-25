package com.example.gradesystem.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserVO {
    private Long id;
    private String username;
    private String realName;
    private String role;
    private String phone;
    private String email;
    private Integer status;
    private Long classId;
    private String className;
    private Long collegeId;
    private String collegeName;
    private Long majorId;
    private String majorName;
    private String token;
}

package com.dorm.common;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dorm.entity.DormBed;
import com.dorm.entity.DormLiveRecord;
import com.dorm.entity.DormRoom;
import com.dorm.entity.Student;
import com.dorm.mapper.DormBedMapper;
import com.dorm.mapper.DormRoomMapper;
import com.dorm.mapper.StudentMapper;
import com.dorm.security.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserService {

    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private DormRoomMapper roomMapper;
    @Autowired
    private DormBedMapper bedMapper;

    public String currentRole() {
        LoginUser user = SecurityUtils.getCurrentUser();
        return user == null ? null : user.getUser().getRoleCode();
    }

    public String currentUsername() {
        return SecurityUtils.currentUsername();
    }

    /**
     * 当前登录学生账号与 student.student_no 关联；非学生账号抛 403。
     */
    public Student currentStudent() {
        String username = currentUsername();
        Student student = studentMapper.selectOne(
                new LambdaQueryWrapper<Student>().eq(Student::getStudentNo, username));
        if (student == null) {
            throw new BusinessException(403, "当前账号未关联学生档案");
        }
        return student;
    }

    /** 回填房间号、床位号，便于前端展示真实编号而非主键 ID。 */
    public void enrichRoomBed(DormLiveRecord record) {
        if (record == null) {
            return;
        }
        if (record.getRoomId() != null) {
            DormRoom room = roomMapper.selectById(record.getRoomId());
            if (room != null) {
                record.setRoomNo(room.getRoomNo());
            }
        }
        if (record.getBedId() != null) {
            DormBed bed = bedMapper.selectById(record.getBedId());
            if (bed != null) {
                record.setBedNo(bed.getBedNo());
            }
        }
    }
}

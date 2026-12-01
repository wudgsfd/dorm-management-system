package com.dorm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dorm.common.BusinessException;
import com.dorm.common.PageQuery;
import com.dorm.common.R;
import com.dorm.common.RoleConst;
import com.dorm.entity.Student;
import com.dorm.entity.SysUser;
import com.dorm.mapper.StudentMapper;
import com.dorm.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    /** 学生账号默认初始密码（开通登录账号时使用） */
    private static final String DEFAULT_PASSWORD = "123456";

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/page")
    public R<Page<Student>> page(PageQuery query) {
        Page<Student> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(Student::getStudentNo, query.getKeyword())
                    .or().like(Student::getName, query.getKeyword())
                    .or().like(Student::getPhone, query.getKeyword()));
        }
        wrapper.orderByDesc(Student::getId);
        return R.ok(studentMapper.selectPage(page, wrapper));
    }

    @GetMapping("/list")
    public R<List<Student>> list() {
        return R.ok(studentMapper.selectList(new LambdaQueryWrapper<Student>().orderByAsc(Student::getStudentNo)));
    }

    @GetMapping("/{id}")
    public R<Student> getById(@PathVariable Long id) {
        return R.ok(studentMapper.selectById(id));
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @Transactional(rollbackFor = Exception.class)
    @PostMapping
    public R<Void> save(@RequestBody Student student) {
        if (!StringUtils.hasText(student.getStudentNo()) || !StringUtils.hasText(student.getName())) {
            throw new BusinessException("学号和姓名不能为空");
        }
        Long exist = studentMapper.selectCount(new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, student.getStudentNo()));
        if (exist != null && exist > 0) {
            throw new BusinessException("学号 " + student.getStudentNo() + " 已存在");
        }
        student.setStatus(StringUtils.hasText(student.getStatus()) ? student.getStatus() : "在读");
        studentMapper.insert(student);

        // 联动创建/修复学生登录账号：账号名 = 学号，角色 STUDENT，默认密码 123456
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, student.getStudentNo()));
        if (user == null) {
            user = new SysUser();
            user.setUsername(student.getStudentNo());
            user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
            user.setRoleCode(RoleConst.STUDENT);
            user.setStatus(1);
        }
        user.setRealName(student.getName());
        user.setPhone(student.getPhone());
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getId() == null) {
            sysUserMapper.insert(user);
        } else {
            sysUserMapper.updateById(user);
        }
        return R.ok();
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @Transactional(rollbackFor = Exception.class)
    @PutMapping
    public R<Void> update(@RequestBody Student student) {
        if (student.getId() == null) {
            throw new BusinessException("缺少学生主键");
        }
        studentMapper.updateById(student);

        // 同步更新对应登录账号的姓名、手机号；账号不存在时补建（不重置已有密码）
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, student.getStudentNo()));
        if (user == null) {
            user = new SysUser();
            user.setUsername(student.getStudentNo());
            user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
            user.setRoleCode(RoleConst.STUDENT);
            user.setStatus(1);
        }
        user.setRealName(student.getName());
        user.setPhone(student.getPhone());
        if (user.getId() == null) {
            sysUserMapper.insert(user);
        } else {
            sysUserMapper.updateById(user);
        }
        return R.ok();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(rollbackFor = Exception.class)
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            return R.ok();
        }
        studentMapper.deleteById(id);
        // 停用对应登录账号，避免已删学生仍能登录
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, student.getStudentNo()));
        if (user != null) {
            user.setStatus(0);
            sysUserMapper.updateById(user);
        }
        return R.ok();
    }
}

//package com.yueshu.core.util;
//
//import com.yueshu.core.system.service.SysDeptService;
//import com.yueshu.core.system.service.SysMenuService;
//import com.yueshu.core.system.service.SysRoleService;
//import com.yueshu.core.system.service.SysUserService;
//import com.yueshu.system.entity.SysDeptDO;
//import com.yueshu.system.entity.SysMenuDO;
//import com.yueshu.system.entity.SysRoleDO;
//import com.yueshu.system.entity.SysUserDO;
//import com.yueshu.system.util.PasswordUtil;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import java.util.Arrays;
//import java.util.List;
//
///**
// * 初始化数据工具类
// */
//@Component
//public class InitDataUtil implements CommandLineRunner {
//
//    @Autowired
//    private SysUserService userService;
//
//    @Autowired
//    private SysRoleService roleService;
//
//    @Autowired
//    private SysMenuService menuService;
//
//    @Autowired
//    private SysDeptService deptService;
//
//    @Override
//    public void run(String... args) throws Exception {
//        // 初始化部门数据
//        initDeptData();
//
//        // 初始化菜单数据
//        initMenuData();
//
//        // 初始化角色数据
//        initRoleData();
//
//        // 初始化用户数据
//        initUserData();
//    }
//
//    /**
//     * 初始化部门数据
//     */
//    private void initDeptData() {
//        // 检查是否已有部门数据
//        if (!deptService.listDepts().isEmpty()) {
//            return;
//        }
//
//        // 创建根部门
//        SysDeptDO rootDept = SysDeptDO.builder()
//                .deptName("总公司")
//                .deptCode("ROOT")
//                .parentId(0L)
//                .orderNum(1)
//                .status(1)
//                .ancestors("0")
//                .build();
//        deptService.addDept(rootDept);
//
//        // 创建子部门
//        SysDeptDO dept1 = SysDeptDO.builder()
//                .deptName("技术部")
//                .deptCode("TECH")
//                .parentId(rootDept.getId())
//                .orderNum(1)
//                .status(1)
//                .ancestors("0," + rootDept.getId())
//                .build();
//        deptService.addDept(dept1);
//
//        SysDeptDO dept2 = SysDeptDO.builder()
//                .deptName("人事部")
//                .deptCode("HR")
//                .parentId(rootDept.getId())
//                .orderNum(2)
//                .status(1)
//                .ancestors("0," + rootDept.getId())
//                .build();
//        deptService.addDept(dept2);
//    }
//
//    /**
//     * 初始化菜单数据
//     */
//    private void initMenuData() {
//        // 检查是否已有菜单数据
//        if (!menuService.getAllMenuTree().isEmpty()) {
//            return;
//        }
//
//        // 系统管理菜单
//        SysMenuDO systemMenu = SysMenuDO.builder()
//                .menuName("系统管理")
//                .menuCode("system")
//                .menuType(SysMenuDO.MenuType.M)
//                .path("/system")
//                .component("Layout")
//                .icon("system")
//                .orderNum(1)
//                .visible(0)
//                .status(0)
//                .parentId(0L)
//                .build();
//        menuService.addMenu(systemMenu);
//
//        // 用户管理菜单
//        SysMenuDO userMenu = SysMenuDO.builder()
//                .menuName("用户管理")
//                .menuCode("system:user")
//                .menuType(SysMenuDO.MenuType.C)
//                .path("user")
//                .component("system/user/index")
//                .icon("user")
//                .orderNum(1)
//                .visible(0)
//                .status(0)
//                .parentId(systemMenu.getId())
//                .perms("system:user:list")
//                .build();
//        menuService.addMenu(userMenu);
//
//        // 角色管理菜单
//        SysMenuDO roleMenu = SysMenuDO.builder()
//                .menuName("角色管理")
//                .menuCode("system:role")
//                .menuType(SysMenuDO.MenuType.C)
//                .path("role")
//                .component("system/role/index")
//                .icon("role")
//                .orderNum(2)
//                .visible(0)
//                .status(0)
//                .parentId(systemMenu.getId())
//                .perms("system:role:list")
//                .build();
//        menuService.addMenu(roleMenu);
//
//        // 菜单管理菜单
//        SysMenuDO menuMenu = SysMenuDO.builder()
//                .menuName("菜单管理")
//                .menuCode("system:menu")
//                .menuType(SysMenuDO.MenuType.C)
//                .path("menu")
//                .component("system/menu/index")
//                .icon("menu")
//                .orderNum(3)
//                .visible(0)
//                .status(0)
//                .parentId(systemMenu.getId())
//                .perms("system:menu:list")
//                .build();
//        menuService.addMenu(menuMenu);
//
//        // 部门管理菜单
//        SysMenuDO deptMenu = SysMenuDO.builder()
//                .menuName("部门管理")
//                .menuCode("system:dept")
//                .menuType(SysMenuDO.MenuType.C)
//                .path("dept")
//                .component("system/dept/index")
//                .icon("dept")
//                .orderNum(4)
//                .visible(0)
//                .status(0)
//                .parentId(systemMenu.getId())
//                .perms("system:dept:list")
//                .build();
//        menuService.addMenu(deptMenu);
//    }
//
//    /**
//     * 初始化角色数据
//     */
//    private void initRoleData() {
//        // 检查是否已有角色数据
//        if (!roleService.listRoles().isEmpty()) {
//            return;
//        }
//
//        // 超级管理员角色
//        SysRoleDO adminRole = SysRoleDO.builder()
//                .roleName("超级管理员")
//                .roleCode("admin")
//                .roleSort(1)
//                .status(1)
//                .dataScope(SysRoleDO.DataScope.ALL.getCode())
//                .build();
//        roleService.addRole(adminRole);
//
//        // 普通用户角色
//        SysRoleDO userRole = SysRoleDO.builder()
//                .roleName("普通用户")
//                .roleCode("user")
//                .roleSort(2)
//                .status(1)
//                .dataScope(SysRoleDO.DataScope.DEPT_AND_CHILD.getCode())
//                .build();
//        roleService.addRole(userRole);
//    }
//
//    /**
//     * 初始化用户数据
//     */
//    private void initUserData() {
//        // 检查是否已有用户数据
//        if (!userService.listUsers(null).getList().isEmpty()) {
//            return;
//        }
//
//        // 创建超级管理员用户
//        SysUserDO adminUser = SysUserDO.builder()
//                .account("admin")
//                .password(PasswordUtil.encrypt("123456"))
//                .realName("超级管理员")
//                .nickName("管理员")
//                .phone("13800138000")
//                .email("admin@example.com")
//                .deptId(1L) // 假设根部门ID为1
//                .lockFlag(0)
//                .build();
//        userService.addUser(adminUser);
//
//        // 为超级管理员分配角色
//        userService.assignRoles(adminUser.getId(), Arrays.asList(1L)); // 假设超级管理员角色ID为1
//    }
//}
package com.alibaba.cloud.ai.dataagent.service.impl;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import com.alibaba.cloud.ai.dataagent.entity.AjaxResult;
import com.alibaba.cloud.ai.dataagent.entity.Dept;
import com.alibaba.cloud.ai.dataagent.entity.User;
import com.alibaba.cloud.ai.dataagent.exception.Service.LoginException;
import com.alibaba.cloud.ai.dataagent.mapper.DeptMapper;
import com.alibaba.cloud.ai.dataagent.service.DeptService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DeptServiceImpl extends ServiceImpl<DeptMapper, Dept> implements DeptService {
    // 抽取常量：部门顶级父ID（统一维护，便于修改）
    private static final Long DEPT_ROOT_PARENT_ID = 0L;

    @Override
    public IPage<Tree<Long>> getDeptPage(Page<Dept> page, String deptName, String status) {
        // 1. 空值校验：分页对象不能为空
        if (page == null) {
            log.warn("查询部门分页时，分页参数page为空");
            return new Page<>();
        }
        try {
            // 2. 分页查询部门扁平数据
            IPage<Dept> deptIPage = this.baseMapper.selectPageWithCondition(page, deptName, status);
            List<Dept> records = deptIPage.getRecords();

            // 3. 空数据处理：无记录时直接返回空分页结果
            if (CollectionUtil.isEmpty(records)) {
                IPage<Tree<Long>> emptyPage = new Page<>(page.getCurrent(), page.getSize());
                emptyPage.setTotal(0);
                return emptyPage;
            }

            List<Tree<Long>> treeList = getTrees(records);

            // 6. 构建树形结构的分页对象（修正泛型类型不匹配问题）
            IPage<Tree<Long>> treeIPage = new Page<>(deptIPage.getCurrent(), deptIPage.getSize());
            treeIPage.setRecords(treeList);
            treeIPage.setTotal(records.size()); // 保留总条数，便于前端分页
            treeIPage.setPages(deptIPage.getPages()); // 保留总页数
            return treeIPage;

        } catch (Exception e) {
            // 7. 异常捕获：记录日志，返回空分页，避免接口报错
            log.error("查询部门分页并转换树形结构失败", e);
            IPage<Tree<Long>> errorPage = new Page<>(page.getCurrent(), page.getSize());
            errorPage.setTotal(0);
            return errorPage;
        }
    }

    private static List<Tree<Long>> getTrees(List<Dept> records) {
        // 4. 配置树形节点字段映射（语义化，适配部门字段）
        TreeNodeConfig treeNodeConfig = new TreeNodeConfig();
        treeNodeConfig.setIdKey("deptId");          // 部门ID字段名（对应Dept的deptId）
        treeNodeConfig.setParentIdKey("parentId");  // 父部门ID字段名（对应Dept的parentId）
        treeNodeConfig.setChildrenKey("children");  // 子节点集合字段名
        treeNodeConfig.setNameKey("deptName");      // 节点名称字段名（可选，简化后续setName）

        // 5. 扁平数据转树形结构（Hutool TreeUtil）
        List<Tree<Long>> treeList = TreeUtil.build(
                records,
                DEPT_ROOT_PARENT_ID,
                treeNodeConfig,
                (dept, treeNode) -> {
                    // 核心字段映射（NameKey配置后，setName可省略，Hutool会自动映射，这里显式写更清晰）
                    treeNode.setId(dept.getDeptId());
                    treeNode.setParentId(dept.getParentId());
                    treeNode.setName(dept.getDeptName());
                    // 扩展字段映射（按需添加）
                    treeNode.putExtra("status", dept.getStatus());
                    treeNode.putExtra("createTime", dept.getCreateTime()); // 示例：添加创建时间
                }
        );
        return treeList;
    }


    @Override
    public int batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }

        // 将Long类型的ID列表转换为逗号分隔的字符串
        String idsStr = ids.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        return this.baseMapper.batchDeleteDepts(idsStr);
    }

    @Override
    public int updateDeptStatus(Long id) {
        return this.baseMapper.updateDeptStatus(id);
    }

    @Override
    public Object createDept(Dept dept) {
        // 设置默认值
        if (dept.getStatus() == null) {
            dept.setStatus("0"); // 默认正常状态
        }
        if (dept.getDelFlag() == null) {
            dept.setDelFlag("0"); // 默认未删除
        }
        dept.setCreateTime(LocalDateTime.now());
        dept.setUpdateTime(LocalDateTime.now());

        boolean result = this.save(dept);
        if (result) {
            return AjaxResult.success("部门创建成功", dept);
        } else {
            return AjaxResult.error("部门创建失败");
        }
    }

    @Override
    public Object updateDept(Dept dept) {
        Dept existingDept = this.getById(dept.getDeptId());
        if (existingDept == null) {
            return AjaxResult.error("部门不存在");
        }

        // 保留创建时间和创建者信息
        dept.setCreateTime(existingDept.getCreateTime());
        dept.setCreateBy(existingDept.getCreateBy());
        dept.setUpdateTime(LocalDateTime.now());

        boolean result = this.updateById(dept);
        if (result) {
            return AjaxResult.success("部门更新成功", dept);
        } else {
            return AjaxResult.error("部门更新失败");
        }
    }

    @Override
    public List<Tree<Long>> getDeptAll() {
        try {
            Object loginIdObj = StpUtil.getSession().getLoginId();
            if (loginIdObj == null) {
                throw new LoginException("用户未登录");
            }

            String loginIdStr = loginIdObj.toString();
            Long loginId = Long.parseLong(loginIdStr);

            SaSession tokenSession = StpUtil.getTokenSession();
            User user = (User) tokenSession.get("ID" + loginId);
            if (user == null) {
                throw new LoginException("用户信息不存在");
            }
            log.info("用户部门：{}", user.getDeptId());
            if (loginId == 1) {
                return getTrees(baseMapper.selectListAll());
            }
            // 获取用户部门
            ArrayList<Dept> deptList = new ArrayList<>();
            Dept currentDept = baseMapper.selectListByDepyIdAll(user.getDeptId());
            if (currentDept == null) {
                return getTrees(deptList); // 返回空列表
            }
            deptList.add(currentDept);
            int maxDepth = 10; // 防止无限循环
            int depth = 0;

            while (currentDept.getParentId() != null && currentDept.getParentId() != 0 && depth < maxDepth) {
                Long parentId = currentDept.getParentId();
                Dept parentDept = baseMapper.selectListByDepyIdAll(parentId.intValue());
                if (parentDept == null) {
                    break; // 找不到父部门时退出
                }
                deptList.add(parentDept);
                currentDept = parentDept;
                depth++;
            }
            return getTrees(deptList);
        } catch (Exception e) {
            log.error("获取部门树失败", e);
            throw new RuntimeException("获取部门信息失败", e);
        }
    }

}

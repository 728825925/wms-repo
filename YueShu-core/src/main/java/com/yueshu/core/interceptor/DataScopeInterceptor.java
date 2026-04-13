package com.yueshu.core.interceptor;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.PluginUtils;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.parser.CCJSqlParserManager;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.select.FromItem;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.springframework.stereotype.Component;

import java.io.StringReader;
import java.sql.SQLException;


@Component
@Slf4j
public class DataScopeInterceptor implements InnerInterceptor {
    @SneakyThrows
    @Override
    public void beforeQuery(Executor executor, MappedStatement ms, Object parameter, RowBounds rowBounds, ResultHandler resultHandler, BoundSql boundSql) throws SQLException {
        String sql = boundSql.getSql();
        // 1. 解析并获取主表名
        String tableName = getMainTableName(sql);
        // 2. 如果表名为空 或 不以 "busi" 开头，直接放行，不修改 SQL
        if (tableName != null && !tableName.toLowerCase().startsWith("busi")) {
            return;
        }
        String dataScopeCondition = StpUtil.isLogin() ? StpUtil.getSession().get("dataScopeCondition").toString(): "1 = 1";
        String filterSql = addFilterCondition(sql, dataScopeCondition);
        //修改sql
        PluginUtils.MPBoundSql mpBs = PluginUtils.mpBoundSql(boundSql);
        mpBs.sql(filterSql);
    }

    public String addFilterCondition(String originalSql, String filterExpr) throws JSQLParserException {
        CCJSqlParserManager parserManager = new CCJSqlParserManager();
        Select select = (Select) parserManager.parse(new StringReader(originalSql));
        PlainSelect plainSelect = select.getPlainSelect();
        Expression existingWhere = plainSelect.getWhere();
        Expression newCondition = CCJSqlParserUtil.parseCondExpression(filterExpr);
        if (existingWhere == null) {
            // 没有 WHERE，直接设置
            plainSelect.setWhere(newCondition);
        } else {
            // 有 WHERE，用 AND 连接
            AndExpression andExpr = new AndExpression(existingWhere, newCondition);
            plainSelect.setWhere(andExpr);
        }
        return plainSelect.toString();
    }

    private String getMainTableName(String sql) {
        try {
            // 使用 MP 提供的工具类解析，兼容性更好
            Select select = (Select) CCJSqlParserUtil.parse(sql);
            PlainSelect plainSelect = select.getPlainSelect();

            if (plainSelect == null) {
                return null;
            }

            FromItem fromItem = plainSelect.getFromItem();

            // 如果是普通表
            if (fromItem instanceof Table) {
                return ((Table) fromItem).getName();
            }

            // 如果是子查询或别名，可根据需求扩展，通常数据权限只针对单表查询
            // 如果有别名，Table.getName() 返回的是真实表名，getAlias() 返回别名
            return null;

        } catch (Exception e) {
            // 解析失败（如非 SELECT 语句，或复杂 SQL），记录日志并放行，避免阻断业务
            log.warn("Failed to parse table name for data scope: {}", e.getMessage());
            return null;
        }
    }

}
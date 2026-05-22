package com.xm.configuration.mybatis;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ParameterUtils;
import com.baomidou.mybatisplus.core.toolkit.PluginUtils;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.toolkit.JdbcUtils;
import lombok.SneakyThrows;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.Select;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.sql.Connection;

public class XMPaginationInnerInterceptor extends PaginationInnerInterceptor {

    @SneakyThrows
    @Override
    public void beforeQuery(Executor executor, MappedStatement ms, Object parameter, RowBounds rowBounds, ResultHandler resultHandler, BoundSql boundSql) {
        //获取分页对象
        IPage<?> page = ParameterUtils.findPage(parameter).orElse(null);

        if (null != page) {
            Connection connection = executor.getTransaction().getConnection();
            String jdbcUrl = connection.getMetaData().getURL();
            DbType dbType = JdbcUtils.getDbType(jdbcUrl);

            //仅针对 SQL Server 且 Page 没传排序的情况
            if (DbType.SQL_SERVER.equals(dbType)) {
                if (page.orders() == null || page.orders().isEmpty()) {
                    processSqlServerOrderBy(boundSql);
                }
            }
        }

        // 3. 必须调用 super 进行最后的 OFFSET/FETCH 拼接
        super.beforeQuery(executor, ms, parameter, rowBounds, resultHandler, boundSql);
    }

    private void processSqlServerOrderBy(BoundSql boundSql) {
        String originalSql = boundSql.getSql();
        // 处理结尾分号
        String cleanSql = originalSql.trim();
        if (cleanSql.endsWith(";")) {
            cleanSql = cleanSql.substring(0, cleanSql.length() - 1);
        }

        try {
            Statement statement = CCJSqlParserUtil.parse(cleanSql);
            if (statement instanceof Select select) {
                if (select.getOrderByElements() == null || select.getOrderByElements().isEmpty()) {
                    // SQL Server 分页必须有 ORDER BY
                    String autoSql = cleanSql + " ORDER BY 1";
                    PluginUtils.mpBoundSql(boundSql).sql(autoSql);
                }
            }
        } catch (Exception e) {
            // 失败则跳过，保证高可用，由数据库层报语法错
            if (logger.isDebugEnabled()) {
                logger.debug("SQL Server 分页补丁解析异常: " + e.getMessage());
            }
        }
    }
}
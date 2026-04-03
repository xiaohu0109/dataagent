/*
 * Copyright 2024-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.alibaba.cloud.ai.dataagent.connector.accessor;

import com.alibaba.cloud.ai.dataagent.connector.ddl.AbstractJdbcDdl;
import com.alibaba.cloud.ai.dataagent.connector.pool.DBConnectionPool;
import com.alibaba.cloud.ai.dataagent.connector.ddl.DdlFactory;
import com.alibaba.cloud.ai.dataagent.connector.SqlExecutor;
import com.alibaba.cloud.ai.dataagent.bo.schema.ColumnInfoBO;
import com.alibaba.cloud.ai.dataagent.bo.schema.DatabaseInfoBO;
import com.alibaba.cloud.ai.dataagent.bo.schema.DbQueryParameter;
import com.alibaba.cloud.ai.dataagent.bo.schema.ForeignKeyInfoBO;
import com.alibaba.cloud.ai.dataagent.bo.schema.ResultSetBO;
import com.alibaba.cloud.ai.dataagent.bo.schema.SchemaInfoBO;
import com.alibaba.cloud.ai.dataagent.bo.schema.TableInfoBO;
import com.alibaba.cloud.ai.dataagent.connector.config.DbConfig;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.util.List;

/**
 * @author yuluo
 * @author <a href="mailto:yuluo08290126@gmail.com">yuluo</a>
 */

/**
 * 抽象访问器类，提供数据库访问的统一入口和方法分发功能
 * 通过方法名称动态调用相应的数据库操作
 */
@Slf4j
@AllArgsConstructor
public abstract class AbstractAccessor implements Accessor {

	private final DdlFactory ddlFactory;

	private final DBConnectionPool dbConnectionPool;

	/**
	 * 通用数据库访问方法，根据方法名称执行相应的数据库操作
	 * @param dbConfig 数据库配置信息
	 * @param method 要执行的方法名称
	 * @param param 查询参数对象
	 * @param <T> 返回值类型
	 * @return 执行结果
	 * @throws Exception 执行异常
	 */
	public <T> T accessDb(DbConfig dbConfig, String method, DbQueryParameter param) throws Exception {

		try (Connection connection = getConnection(dbConfig)) {

			AbstractJdbcDdl ddlExecutor = (AbstractJdbcDdl) ddlFactory.getDdlExecutorByDbConfig(dbConfig);

			// 根据方法名称分发到相应的数据库操作
			switch (method) {
				case "showDatabases":
					return (T) ddlExecutor.showDatabases(connection);
				case "showSchemas":
					return (T) ddlExecutor.showSchemas(connection);
				case "showTables":
					return (T) ddlExecutor.showTables(connection, param.getSchema(), param.getTablePattern());
				case "fetchTables":
					return (T) ddlExecutor.fetchTables(connection, param.getSchema(), param.getTables());
				case "showColumns":
					return (T) ddlExecutor.showColumns(connection, param.getSchema(), param.getTable());
				case "showForeignKeys":
					return (T) ddlExecutor.showForeignKeys(connection, param.getSchema(), param.getTables());
				case "sampleColumn":
					return (T) ddlExecutor.sampleColumn(connection, param.getSchema(), param.getTable(),
							param.getColumn());
				case "scanTable":
					return (T) ddlExecutor.scanTable(connection, param.getSchema(), param.getTable());
				case "executeSqlAndReturnObject":
					return (T) SqlExecutor.executeSqlAndReturnObject(connection, param.getSchema(), param.getSql());
				default:
					throw new UnsupportedOperationException("Unknown method: " + method);
			}
		}
		catch (Exception e) {

			log.error("Error accessing database with method: {}, reason: {}", method, e.getMessage());
			throw e;
		}
	}

	/**
	 * 获取数据库列表
	 *
	 * @param dbConfig 数据库配置信息
	 * @return 数据库信息列表
	 * @throws Exception 执行异常
	 */
	public List<DatabaseInfoBO> showDatabases(DbConfig dbConfig) throws Exception {
		return accessDb(dbConfig, "showDatabases", null);
	}

	/**
	 * 获取模式列表
	 *
	 * @param dbConfig 数据库配置信息
	 * @return 模式信息列表
	 * @throws Exception 执行异常
	 */
	public List<SchemaInfoBO> showSchemas(DbConfig dbConfig) throws Exception {
		return accessDb(dbConfig, "showSchemas", null);
	}

	/**
	 * 获取表列表
	 *
	 * @param dbConfig 数据库配置信息
	 * @param param 查询参数对象
	 * @return 表信息列表
	 * @throws Exception 执行异常
	 */
	public List<TableInfoBO> showTables(DbConfig dbConfig, DbQueryParameter param) throws Exception {
		return accessDb(dbConfig, "showTables", param);
	}

	/**
	 * 获取指定表信息
	 *
	 * @param dbConfig 数据库配置信息
	 * @param param 查询参数对象
	 * @return 表信息列表
	 * @throws Exception 执行异常
	 */
	public List<TableInfoBO> fetchTables(DbConfig dbConfig, DbQueryParameter param) throws Exception {
		return accessDb(dbConfig, "fetchTables", param);
	}

	/**
	 * 获取列信息
	 *
	 * @param dbConfig 数据库配置信息
	 * @param param 查询参数对象
	 * @return 列信息列表
	 * @throws Exception 执行异常
	 */
	public List<ColumnInfoBO> showColumns(DbConfig dbConfig, DbQueryParameter param) throws Exception {
		return accessDb(dbConfig, "showColumns", param);
	}

	/**
	 * 获取外键信息
	 *
	 * @param dbConfig 数据库配置信息
	 * @param param 查询参数对象
	 * @return 外键信息列表
	 * @throws Exception 执行异常
	 */
	public List<ForeignKeyInfoBO> showForeignKeys(DbConfig dbConfig, DbQueryParameter param) throws Exception {
		return accessDb(dbConfig, "showForeignKeys", param);
	}

	/**
	 * 采样列数据
	 *
	 * @param dbConfig 数据库配置信息
	 * @param param 查询参数对象
	 * @return 采样的列数据列表
	 * @throws Exception 执行异常
	 */
	public List<String> sampleColumn(DbConfig dbConfig, DbQueryParameter param) throws Exception {
		return accessDb(dbConfig, "sampleColumn", param);
	}

	/**
	 * 扫描表数据
	 *
	 * @param dbConfig 数据库配置信息
	 * @param param 查询参数对象
	 * @return 结果集对象
	 * @throws Exception 执行异常
	 */
	public ResultSetBO scanTable(DbConfig dbConfig, DbQueryParameter param) throws Exception {
		return accessDb(dbConfig, "scanTable", param);
	}

	/**
	 * 执行SQL并返回结果对象
	 *
	 * @param dbConfig 数据库配置信息
	 * @param param 查询参数对象
	 * @return 结果集对象
	 * @throws Exception 执行异常
	 */
	public ResultSetBO executeSqlAndReturnObject(DbConfig dbConfig, DbQueryParameter param) throws Exception {
		return accessDb(dbConfig, "executeSqlAndReturnObject", param);
	}

	/**
	 * 获取数据库连接
	 *
	 * @param config 数据库配置
	 * @return 数据库连接对象
	 */
	public Connection getConnection(DbConfig config) {
		return this.dbConnectionPool.getConnection(config);
	}

}


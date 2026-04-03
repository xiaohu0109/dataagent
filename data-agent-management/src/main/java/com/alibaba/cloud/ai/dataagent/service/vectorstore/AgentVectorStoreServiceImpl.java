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
package com.alibaba.cloud.ai.dataagent.service.vectorstore;

import com.alibaba.cloud.ai.dataagent.common.constant.Constant;
import com.alibaba.cloud.ai.dataagent.common.constant.DocumentMetadataConstant;
import com.alibaba.cloud.ai.dataagent.config.DataAgentProperties;
import com.alibaba.cloud.ai.dataagent.dto.search.AgentSearchRequest;
import com.alibaba.cloud.ai.dataagent.dto.search.HybridSearchRequest;
import com.alibaba.cloud.ai.dataagent.service.hybrid.retrieval.HybridRetrievalStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.*;

import static com.alibaba.cloud.ai.dataagent.service.vectorstore.DynamicFilterService.buildFilterExpressionString;

@Slf4j
@Service
public class AgentVectorStoreServiceImpl implements AgentVectorStoreService {

	private static final String DEFAULT = "default";

	private final VectorStore vectorStore;

	private final Optional<HybridRetrievalStrategy> hybridRetrievalStrategy;  //提供的空安全容器

	private final DataAgentProperties dataAgentProperties;

	private final DynamicFilterService dynamicFilterService;

	public AgentVectorStoreServiceImpl(VectorStore vectorStore,
			Optional<HybridRetrievalStrategy> hybridRetrievalStrategy, DataAgentProperties dataAgentProperties,
			DynamicFilterService dynamicFilterService) {
		this.vectorStore = vectorStore;
		this.hybridRetrievalStrategy = hybridRetrievalStrategy;
		this.dataAgentProperties = dataAgentProperties;
		this.dynamicFilterService = dynamicFilterService;
		log.info("VectorStore type: {}", vectorStore.getClass().getSimpleName());
	}

		/**
	 * 执行智能体搜索，支持向量搜索和混合搜索
	 * 根据提供的搜索请求，构建动态过滤器，然后执行相似度搜索或混合搜索
	 *
	 * @param searchRequest 搜索请求对象，包含agentId、文档向量类型、查询内容等参数
	 * @return 搜索结果文档列表，按相似度排序
	 */
	@Override
	public List<Document> search(AgentSearchRequest searchRequest) {
		Assert.hasText(searchRequest.getAgentId(), "AgentId cannot be empty");
		Assert.hasText(searchRequest.getDocVectorType(), "DocVectorType cannot be empty");

		Filter.Expression filter = dynamicFilterService.buildDynamicFilter(searchRequest.getAgentId(),
				searchRequest.getDocVectorType());
		// 根据agentId vectorType找不到要 召回 的业务知识或者智能体知识
		if (filter == null) {
			log.warn(
					"Dynamic filter returned null (no valid ids), returning empty result directly.AgentId: {}, VectorType: {}",
					searchRequest.getAgentId(), searchRequest.getDocVectorType());
			return Collections.emptyList();
		}

		HybridSearchRequest hybridRequest = HybridSearchRequest.builder()   //混合检索请求模型（支持向量检索 + 关键词检索）
				.query(searchRequest.getQuery()) // 检索关键词（重写后的查询）
				.topK(searchRequest.getTopK()) // 召回Top N文档（如Top10）
				.similarityThreshold(searchRequest.getSimilarityThreshold()) // 相似度阈值（过滤低匹配度文档）
				.filterExpression(filter) // 核心：传入组合好的过滤条件
				.build();

		// 执行混合搜索或向量搜索
		if (dataAgentProperties.getVectorStore().isEnableHybridSearch() && hybridRetrievalStrategy.isPresent()) {
			return hybridRetrievalStrategy.get().retrieve(hybridRequest);
		}
		log.debug("Hybrid search is not enabled. use vector-search only");
		List<Document> results = vectorStore.similaritySearch(hybridRequest.toVectorSearchRequest());//调用向量库的相似度检索接口
		log.debug("Search completed with vectorType: {}, found {} documents for SearchRequest: {}",
				searchRequest.getDocVectorType(), results.size(), searchRequest);
		return results;

	}


	@Override
	public Boolean deleteDocumentsByVectorType(String agentId, String vectorType) throws Exception {
		Assert.notNull(agentId, "AgentId cannot be null.");
		Assert.notNull(vectorType, "VectorType cannot be null.");

		Map<String, Object> metadata = new HashMap<>(Map.ofEntries(Map.entry(Constant.AGENT_ID, agentId),
				Map.entry(DocumentMetadataConstant.VECTOR_TYPE, vectorType)));

		return this.deleteDocumentsByMetedata(agentId, metadata);
	}

	/**
	 * 给指定智能体添加文档到向量库（含严格参数校验）
	 * @param agentId 智能体唯一标识，不可为null
	 * @param documents 待添加的Spring AI Document文档列表，不可为空
	 */
	@Override
	public void addDocuments(String agentId, List<Document> documents) {
		// 1. 基础参数非空校验：智能体ID不可为null
		Assert.notNull(agentId, "AgentId cannot be null.");
		// 2. 基础参数非空校验：文档列表不可为空
		Assert.notEmpty(documents, "Documents cannot be empty.");

		// 3. 遍历校验每个文档的元数据：确保包含合法的智能体ID
		for (Document document : documents) {
			// 校验文档元数据不可为null
			Assert.notNull(document.getMetadata(), "Document metadata cannot be null.");
			// 校验文档元数据中必须包含agentId关键字段
			Assert.isTrue(document.getMetadata().containsKey(Constant.AGENT_ID),
					"Document metadata must contain agentId.");
			// 校验文档元数据中的agentId与入参agentId一致，避免数据错乱
			Assert.isTrue(document.getMetadata().get(Constant.AGENT_ID).equals(agentId),
					"Document metadata agentId does not match.");
		}

		// 4. 所有校验通过后，将文档批量添加到向量库
		vectorStore.add(documents);
	}

	@Override
	public Boolean deleteDocumentsByMetedata(String agentId, Map<String, Object> metadata) {
		Assert.hasText(agentId, "AgentId cannot be empty.");
		Assert.notNull(metadata, "Metadata cannot be null.");
		// 添加agentId元数据过滤条件, 用于删除指定agentId下的所有数据，因为metadata中用户调用可能忘记添加agentId
		metadata.put(Constant.AGENT_ID, agentId);
		String filterExpression = buildFilterExpressionString(metadata);

		// es的可以直接元数据删除
		if (vectorStore instanceof SimpleVectorStore) {
			// 目前SimpleVectorStore不支持通过元数据删除，使用会抛出UnsupportedOperationException,现在是通过id删除
			batchDelDocumentsWithFilter(filterExpression);
		}
		else {
			vectorStore.delete(filterExpression);
		}

		return true;
	}

	private void batchDelDocumentsWithFilter(String filterExpression) {
		Set<String> seenDocumentIds = new HashSet<>();
		// 分批获取，因为Milvus等向量数据库的topK有限制
		List<Document> batch;
		int newDocumentsCount;
		int totalDeleted = 0;

		do {
			batch = vectorStore.similaritySearch(org.springframework.ai.vectorstore.SearchRequest.builder()
				.query(DEFAULT)// 使用默认的查询字符串，因为有的嵌入模型不支持空字符串
				.filterExpression(filterExpression)
				.similarityThreshold(0.0)// 设置最低相似度阈值以获取元数据匹配的所有文档
				.topK(dataAgentProperties.getVectorStore().getBatchDelTopkLimit())
				.build());

			// 过滤掉已经处理过的文档，只删除未处理的文档
			List<String> idsToDelete = new ArrayList<>();
			newDocumentsCount = 0;

			for (Document doc : batch) {
				if (seenDocumentIds.add(doc.getId())) {
					// 如果add返回true，表示这是一个新的文档ID
					idsToDelete.add(doc.getId());
					newDocumentsCount++;
				}
			}

			// 删除这批新文档
			if (!idsToDelete.isEmpty()) {
				vectorStore.delete(idsToDelete);
				totalDeleted += idsToDelete.size();
			}

		}
		while (newDocumentsCount > 0); // 只有当获取到新文档时才继续循环

		log.info("Deleted {} documents with filter expression: {}", totalDeleted, filterExpression);
	}

	@Override
	public List<Document> getDocumentsForAgent(String agentId, String query, String vectorType) {
		AgentSearchRequest searchRequest = AgentSearchRequest.builder()
			.agentId(agentId)
			.docVectorType(vectorType)
			.query(query)
			.topK(dataAgentProperties.getVectorStore().getTopkLimit())
			.similarityThreshold(dataAgentProperties.getVectorStore().getSimilarityThreshold())
			.build();
		return search(searchRequest);
	}

	@Override
	public List<Document> getDocumentsOnlyByFilter(Filter.Expression filterExpression, Integer topK) {
		Assert.notNull(filterExpression, "filterExpression cannot be null.");
		if (topK == null)
			topK = dataAgentProperties.getVectorStore().getTopkLimit();
		SearchRequest searchRequest = SearchRequest.builder()
			.query(DEFAULT)
			.topK(topK)
			.filterExpression(filterExpression)
			.similarityThreshold(0.0)
			.build();
		return vectorStore.similaritySearch(searchRequest);
	}

	@Override
	public boolean hasDocuments(String agentId) {
		// 类似 MySQL 的 LIMIT 1,只检查是否存在文档
		List<Document> docs = vectorStore.similaritySearch(org.springframework.ai.vectorstore.SearchRequest.builder()
			.query(DEFAULT)// 使用默认的查询字符串，因为有的嵌入模型不支持空字符串
			.filterExpression(buildFilterExpressionString(Map.of(Constant.AGENT_ID, agentId)))
			.topK(1) // 只获取1个文档
			.similarityThreshold(0.0)
			.build());
		return !docs.isEmpty();
	}

}

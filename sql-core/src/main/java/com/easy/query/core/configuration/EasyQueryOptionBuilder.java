package com.easy.query.core.configuration;

import com.easy.query.core.enums.DefaultConditionEnum;
import com.easy.query.core.enums.IncludeLimitModeEnum;
import com.easy.query.core.enums.SQLExecuteStrategyEnum;
import com.easy.query.core.enums.SelectAutoIncludeTableEnum;
import com.easy.query.core.enums.ShardingQueryInTransactionEnum;
import com.easy.query.core.enums.TrackModeEnum;
import com.easy.query.core.enums.sharding.ConnectionModeEnum;

/**
 * create time 2023/5/10 17:00
 * 文件说明
 *
 * @author xuejiaming
 */
public class EasyQueryOptionBuilder {
    public static final int MAX_IN_CLAUSE_SIZE=9999999;

    private boolean deleteThrowError;
    private SQLExecuteStrategyEnum insertStrategy;
    private SQLExecuteStrategyEnum updateStrategy;
    private int maxShardingQueryLimit;
    private int executorMaximumPoolSize;
    private int executorCorePoolSize;
    private ConnectionModeEnum connectionMode;
    private boolean throwIfRouteNotMatch;
    private long shardingExecuteTimeoutMillis;
    private EasyQueryReplicaOption replicaOption;
    private EasyQueryShardingOption shardingOption;
    private String defaultDataSourceName;
    private int defaultDataSourceMergePoolSize;
    private int maxShardingRouteCount;
    private int executorQueueSize;
    /**
     * 分片聚合多个connection获取等待超时时间防止分片datasourcePoolSize过小导致假死
     */
    private long multiConnWaitTimeoutMillis;
    private boolean warningBusy;
    /**
     * 是否打印sql
     */
    private boolean printSql;
    /**
     * 是否打印关联子查询sql
     */
    private boolean printNavSql;
    /**
     * 按时间分表启动定时器
     */
    private boolean startTimeJob;
    /**
     * 关联查询每次分组数量
     */
    private int relationGroupSize;
    /**
     * 启用反向排序的偏移量阈值
     * 小于等于0表示不启用
     */
    private long reverseOffsetThreshold;
    /**
     *
     */
    private boolean warningColumnMiss;
    /**
     * 分片下默认拉取size大小
     */
    private int shardingFetchSize;
    /**
     * 映射结果集是否是严格的如果不严格则会尝试忽略大小写映射默认严格
     */
    private boolean mapToBeanStrict;
    private String defaultSchema;
    /**
     * 小于等于0就是不限制
     */
    private long resultSizeLimit;
    private ShardingQueryInTransactionEnum shardingQueryInTransaction;
    /**
     * 建议19
     */
    private int mssqlMinBigDecimalScale;
    /**
     * 一对多拉取带limit的时候使用哪种模式默认UNION_ALL
     */
    private IncludeLimitModeEnum includeLimitMode;
    private boolean saveComment;
    /**
     * in inClause的参数个数限制
     */
    private int maxInClauseSize;
    private DefaultConditionEnum defaultCondition;
    private SelectAutoIncludeTableEnum selectAutoIncludeTable;
    /**
     * mysql将insert ignore语法转成ON DUPLICATE KEY UPDATE 主键 = 主键
     */
    private  boolean mysqlInsertIgnoreToUpdateKey;
    private TrackModeEnum trackMode;


    public EasyQueryOptionBuilder() {
        this.deleteThrowError = true;
        this.insertStrategy = SQLExecuteStrategyEnum.ONLY_NOT_NULL_COLUMNS;
        this.updateStrategy = SQLExecuteStrategyEnum.ALL_COLUMNS;
        this.connectionMode = ConnectionModeEnum.SYSTEM_AUTO;
        this.maxShardingQueryLimit = 5;
        this.defaultDataSourceMergePoolSize = 0;
        this.executorMaximumPoolSize = 0;
        this.executorCorePoolSize = Math.min(Runtime.getRuntime().availableProcessors(), 4);
        this.throwIfRouteNotMatch = true;
        this.shardingExecuteTimeoutMillis = 60000L;
        this.defaultDataSourceName = "ds0";
        this.maxShardingRouteCount = 128;
        this.executorQueueSize = 1024;
        this.multiConnWaitTimeoutMillis = 5000L;
        this.warningBusy = true;
        this.printSql = true;
        this.printNavSql = true;
        this.startTimeJob = false;
        this.relationGroupSize = 512;
        this.reverseOffsetThreshold = 0;
        this.warningColumnMiss = true;
        this.shardingFetchSize = 1000;
        this.mapToBeanStrict = true;
        this.defaultSchema = null;
        this.resultSizeLimit = -1L;
        this.shardingQueryInTransaction = ShardingQueryInTransactionEnum.SERIALIZABLE;
        this.mssqlMinBigDecimalScale = 0;
        this.includeLimitMode = IncludeLimitModeEnum.PARTITION;
        this.saveComment = false;
        this.maxInClauseSize = MAX_IN_CLAUSE_SIZE;
        this.defaultCondition = DefaultConditionEnum.LIKE;
        this.selectAutoIncludeTable = SelectAutoIncludeTableEnum.THROW;
        this.mysqlInsertIgnoreToUpdateKey = false;
        this.trackMode = TrackModeEnum.ENTITY_ONLY;
    }

    public void setDeleteThrowError(boolean deleteThrowError) {
        this.deleteThrowError = deleteThrowError;
    }

    public void setInsertStrategy(SQLExecuteStrategyEnum insertStrategy) {
        this.insertStrategy = insertStrategy;
    }

    public void setUpdateStrategy(SQLExecuteStrategyEnum updateStrategy) {
        this.updateStrategy = updateStrategy;
    }

    public void setConnectionMode(ConnectionModeEnum connectionMode) {
        this.connectionMode = connectionMode;
    }

    public void setMaxShardingQueryLimit(int maxShardingQueryLimit) {
        this.maxShardingQueryLimit = maxShardingQueryLimit;
    }

    public void setExecutorMaximumPoolSize(int executorMaximumPoolSize) {
        this.executorMaximumPoolSize = executorMaximumPoolSize;
    }

    public void setExecutorCorePoolSize(int executorCorePoolSize) {
        this.executorCorePoolSize = executorCorePoolSize;
    }

    public void setThrowIfRouteNotMatch(boolean throwIfRouteNotMatch) {
        this.throwIfRouteNotMatch = throwIfRouteNotMatch;
    }

    public void setShardingExecuteTimeoutMillis(long shardingExecuteTimeoutMillis) {
        this.shardingExecuteTimeoutMillis = shardingExecuteTimeoutMillis;
    }

    public void setReplicaOption(EasyQueryReplicaOption replicaOption) {
        this.replicaOption = replicaOption;
    }

    public void setDefaultDataSourceName(String defaultDataSourceName) {
        this.defaultDataSourceName = defaultDataSourceName;
    }

    public void setShardingOption(EasyQueryShardingOption shardingOption) {
        this.shardingOption = shardingOption;
    }

    public boolean isUseReplica() {
        return replicaOption != null;
    }

    public void setMaxShardingRouteCount(int maxShardingRouteCount) {
        this.maxShardingRouteCount = maxShardingRouteCount;
    }

    public void setExecutorQueueSize(int executorQueueSize) {
        this.executorQueueSize = executorQueueSize;
    }

    /**
     * 如果当前没有分表操作建议设置为0
     *
     * @param defaultDataSourceMergePoolSize
     */
    public void setDefaultDataSourceMergePoolSize(int defaultDataSourceMergePoolSize) {
        this.defaultDataSourceMergePoolSize = defaultDataSourceMergePoolSize;
    }

    public void setMultiConnWaitTimeoutMillis(long multiConnWaitTimeoutMillis) {
        this.multiConnWaitTimeoutMillis = multiConnWaitTimeoutMillis;
    }

    /**
     * @param warningBusy
     */
    public void setWarningBusy(boolean warningBusy) {
        this.warningBusy = warningBusy;
    }

    public void setPrintSql(boolean printSql) {
        this.printSql = printSql;
    }

    public void setPrintNavSql(boolean printNavSql) {
        this.printNavSql = printNavSql;
    }

    public void setStartTimeJob(boolean startTimeJob) {
        this.startTimeJob = startTimeJob;
    }

    public void setRelationGroupSize(int relationGroupSize) {
        this.relationGroupSize = relationGroupSize;
    }

    public void setReverseOffsetThreshold(long reverseOffsetThreshold) {
        this.reverseOffsetThreshold = reverseOffsetThreshold;
    }

    public void setWarningColumnMiss(boolean warningColumnMiss) {
        this.warningColumnMiss = warningColumnMiss;
    }

    public void setShardingFetchSize(int shardingFetchSize) {
        this.shardingFetchSize = shardingFetchSize;
    }

    public void setMapToBeanStrict(boolean mapToBeanStrict) {
        this.mapToBeanStrict = mapToBeanStrict;
    }

    public void setDefaultSchema(String defaultSchema) {
        this.defaultSchema = defaultSchema;
    }

    public void setResultSizeLimit(long resultSizeLimit) {
        this.resultSizeLimit = resultSizeLimit;
    }

    public void setShardingQueryInTransaction(ShardingQueryInTransactionEnum shardingQueryInTransaction) {
        this.shardingQueryInTransaction = shardingQueryInTransaction;
    }

    public void setMssqlMinBigDecimalScale(int mssqlMinBigDecimalScale) {
        this.mssqlMinBigDecimalScale = mssqlMinBigDecimalScale;
    }

    public IncludeLimitModeEnum getIncludeLimitMode() {
        return includeLimitMode;
    }

    public void setIncludeLimitMode(IncludeLimitModeEnum includeLimitMode) {
        this.includeLimitMode = includeLimitMode;
    }

    public boolean isSaveComment() {
        return saveComment;
    }

    public void setSaveComment(boolean saveComment) {
        this.saveComment = saveComment;
    }

    public void setMaxInClauseSize(int maxInClauseSize) {
        this.maxInClauseSize = maxInClauseSize;
    }

    public int getMaxInClauseSize() {
        return maxInClauseSize;
    }

    public void setDefaultCondition(DefaultConditionEnum defaultCondition) {
        this.defaultCondition = defaultCondition;
    }

    public void setSelectAutoIncludeTable(SelectAutoIncludeTableEnum selectAutoIncludeTable) {
        this.selectAutoIncludeTable = selectAutoIncludeTable;
    }

    public boolean isMysqlInsertIgnoreToUpdateKey() {
        return mysqlInsertIgnoreToUpdateKey;
    }

    public void setMysqlInsertIgnoreToUpdateKey(boolean mysqlInsertIgnoreToUpdateKey) {
        this.mysqlInsertIgnoreToUpdateKey = mysqlInsertIgnoreToUpdateKey;
    }

    public void setTrackMode(TrackModeEnum trackMode) {
        this.trackMode = trackMode;
    }

    public EasyQueryOption build() {
        return new EasyQueryOption(this.deleteThrowError,
                this.insertStrategy,
                this.updateStrategy,
                this.connectionMode,
                this.maxShardingQueryLimit,
                this.executorMaximumPoolSize,
                this.executorCorePoolSize,
                this.throwIfRouteNotMatch,
                this.shardingExecuteTimeoutMillis,
                this.shardingOption,
                this.replicaOption,
                this.defaultDataSourceName,
                this.defaultDataSourceMergePoolSize,
                this.maxShardingRouteCount,
                this.executorQueueSize,
                this.multiConnWaitTimeoutMillis,
                this.warningBusy,
                this.printSql,
                this.startTimeJob,
                this.relationGroupSize,
                this.reverseOffsetThreshold,
                this.warningColumnMiss,
                this.shardingFetchSize,
                this.mapToBeanStrict,
                this.defaultSchema,
                this.resultSizeLimit,
                this.printNavSql,
                this.shardingQueryInTransaction,
                this.mssqlMinBigDecimalScale,
                this.includeLimitMode,
                this.saveComment,
                this.maxInClauseSize,
                this.defaultCondition,
                this.selectAutoIncludeTable,
                this.mysqlInsertIgnoreToUpdateKey,
                this.trackMode);
    }
}

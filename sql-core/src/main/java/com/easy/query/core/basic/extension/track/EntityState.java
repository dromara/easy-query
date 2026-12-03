package com.easy.query.core.basic.extension.track;

import com.easy.query.core.metadata.ColumnMetadata;
import com.easy.query.core.metadata.EntityMetadata;
import com.easy.query.core.metadata.NavigateMetadata;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * 表示追踪作用域内单个实体的状态，统一封装实体快照、导航追踪和字段差异计算。
 * <p>默认提供 {@link EntityOnlyStateImpl} 和 {@link EntityColumnsStateImpl} 两种实现，
 * 分别对应实体级复用和列级快照合并。自定义实现可通过替换 {@link EntityStateFactory} 接入。</p>
 * <p>使用示例：</p>
 * <pre>{@code EntityState state = easyEntityQuery.getTrackEntityStateNotNull(topic);
 * if (state.getEntityValueState("title").isChanged()) {
 *     // title 相对追踪快照已发生变化
 * }}</pre>
 * 注意：状态属于当前 TrackContext，通常与当前线程的追踪生命周期一致；不应在释放追踪后缓存并继续使用，
 * 也不应跨线程共享或自行修改其内部集合。
 */
public interface EntityState {
    /**
     * 获取当前状态对应的实体类型。
     * <p>示例：{@code Class<?> type = state.getEntityClass(); // Topic.class}</p>
     * 注意：返回值以创建状态时的实体元数据为准，不应将其误认为查询结果的其他 DTO 类型。
     *
     * @return 实体 Class 对象
     */
    Class<?> getEntityClass();

    /**
     * 获取当前实体的映射元数据，可用于查找主键、列和导航属性。
     * <p>示例：{@code ColumnMetadata column = state.getEntityMetadata().getColumnNotNull("title");}</p>
     * 注意：元数据由当前运行时共享，调用方不应通过反射修改其内部状态。
     *
     * @return 当前实体的元数据
     */
    EntityMetadata getEntityMetadata();

    /**
     * 获取当前追踪作用域内唯一标识该实体的键。
     * <p>示例：{@code String key = state.getTrackKey(); // 可能为 id:1}</p>
     * 注意：该键可能同时包含主键和分库、分表字段，不应自行拆分后作为持久化键使用。
     *
     * @return 当前实体的追踪键
     */
    String getTrackKey();

    /**
     * 获取建立或刷新追踪快照时的实体副本，主要用于脏检查及生成更新条件。
     * <p>示例：{@code Topic original = (Topic) state.getOriginalValue();}</p>
     * 注意：ENTITY_COLUMNS 模式下，副本中未加载列可能只是对象默认值；使用前应先调用
     * {@link #isColumnLoaded(String)}，并且不应直接修改该副本。
     *
     * @return 原始快照实体
     */
    Object getOriginalValue();

    /**
     * 获取当前追踪作用域共享的实体对象，重复查询命中同一追踪键时返回的也是该对象。
     * <p>示例：</p>
     * <pre>{@code Topic current = (Topic) state.getCurrentValue();
     * current.setTitle("newTitle");}</pre>
     * 注意：ENTITY_COLUMNS 模式只会自动检测已加载列的变化；修改未加载列需要显式更新或调用
     * {@link #markModified(String)}。调用方不应自行替换状态中保存的对象引用。
     *
     * @return 当前被追踪的实体对象
     */
    Object getCurrentValue();

    /**
     * 获取查询过程中附加到当前状态的 include 导航元数据列表。
     * <p>示例：{@code List<NavigateMetadata> includes = state.getIncludes();}</p>
     * 注意：返回值可能为 {@code null}，且是当前状态的内部列表；业务代码应优先使用
     * {@link #addInclude(NavigateMetadata)}，不要直接修改该列表。
     *
     * @return include 导航元数据列表，没有附加时可能为 null
     */
    List<NavigateMetadata> getIncludes();

    /**
     * 追加本次查询包含的 include 导航元数据，已有导航不会被清除，重复导航会被合并。
     * <p>示例：{@code state.setAppendIncludes(Collections.singletonList(ordersNavigate));}</p>
     * 注意：该方法用于结果映射阶段，不是立即执行关联查询；传入 {@code null} 表示本次没有新增 include。
     *
     * @param includes 本次需要追加的 include 列表，可以为 null
     */
    void setAppendIncludes(List<NavigateMetadata> includes);

    /**
     * 向当前状态添加一个 include 导航元数据。
     * <p>示例：{@code boolean added = state.addInclude(ordersNavigate);}</p>
     * 注意：重复添加同一导航时返回 {@code false}；添加操作只影响追踪状态，不会主动加载导航数据。
     *
     * @param navigateMetadata 需要添加的导航元数据
     * @return 添加成功返回 true，已经存在返回 false
     */
    boolean addInclude(NavigateMetadata navigateMetadata);

    /**
     * 记录某个 include 导航在本次追踪结果中关联到的实体追踪键，供后续 save 比较导航变化。
     * <p>示例：{@code state.addTrackKey(ordersNavigate, "id:order-1");}</p>
     * 注意：{@code trackKey} 为 {@code null} 时不会添加实际键；调用方应保证导航元数据属于当前实体模型。
     *
     * @param navigateMetadata 导航元数据
     * @param trackKey         被关联实体的追踪键，可以为 null
     */
    void addTrackKey(NavigateMetadata navigateMetadata, String trackKey);

    /**
     * 获取某个导航已经记录的实体追踪键集合。
     * <p>示例：{@code Set<String> keys = state.getTrackKeys(ordersNavigate);}</p>
     * 注意：没有记录时返回 {@code null}；返回值可能是内部集合，调用方不应直接修改。
     *
     * @param navigateMetadata 导航元数据
     * @return 追踪键集合，没有记录时返回 null
     */
    Set<String> getTrackKeys(NavigateMetadata navigateMetadata);

    /**
     * 获取某个导航的追踪键集合，并在没有记录时返回调用方提供的默认值。
     * <p>示例：{@code Set<String> keys = state.getTrackKeys(ordersNavigate, Collections.emptySet());}</p>
     * 注意：默认值只作为本次返回结果，不会写入当前状态；返回值可能是内部集合，不应直接修改。
     *
     * @param navigateMetadata 导航元数据
     * @param defaultValue     没有记录时使用的默认集合
     * @return 已记录的追踪键集合或 defaultValue
     */
    Set<String> getTrackKeys(NavigateMetadata navigateMetadata, Set<String> defaultValue);

    /**
     * 将一次实体查询实际映射的列合并到当前追踪状态。
     * <p>示例：第一次查询 id、title，第二次查询后补入 stars：</p>
     * <pre>{@code state.mergeQueryColumns(newTopic,
     *     Arrays.asList("id", "title", "stars"));}</pre>
     * 注意：ENTITY_ONLY 实现会忽略该调用；ENTITY_COLUMNS 实现只补入此前未加载的列，保留已加载列的内存值。
     * queryColumns 必须使用实体属性名而非数据库列名，并且不应包含计算别名、DTO 字段或关联附加列。
     * 该方法通常由结果映射器调用，不建议业务代码手工调用。
     *
     * @param queryEntity  本次查询新映射的实体对象
     * @param queryColumns 本次实际映射到实体的属性名集合
     */
    void mergeQueryColumns(Object queryEntity, Collection<String> queryColumns);

    /**
     * 判断指定实体属性是否已经具有可信的数据库快照。
     * <p>示例：{@code boolean loaded = state.isColumnLoaded("stars");}</p>
     * 注意：已加载且值为 {@code null} 也会返回 true。ENTITY_ONLY 实现始终返回 true；
     * ENTITY_COLUMNS 下通过手动 addTracking 加入的完整对象也按全部列已加载处理。
     *
     * @param propertyName 实体属性名，例如 stars，而不是数据库列名
     * @return 已加载返回 true，否则返回 false
     */
    boolean isColumnLoaded(String propertyName);

    /**
     * 将指定属性显式标记为已修改，使列级脏检查即使面对未加载列或相同值也能保留本次更新意图。
     * <p>示例：</p>
     * <pre>{@code topic.setStars(10);
     * state.markModified("stars");}</pre>
     * 注意：该方法主要服务于未加载列的显式修改及 save 内部关系字段写入；ENTITY_ONLY 实现不会因此改变原有脏检查。
     * 参数必须是实体属性名。已加载列的普通修改通常无需调用；标记本身不会立即把该列视为已加载，
     * 后续查询补列或 refresh 会完成相应状态整理。
     *
     * @param propertyName 需要显式标记修改的实体属性名
     */
    void markModified(String propertyName);

    /**
     * 按实体属性名获取该属性在原始快照和当前对象之间的瞬时差异状态。
     * <p>示例：{@code boolean changed = state.getEntityValueState("title").isChanged();}</p>
     * 注意：参数是实体属性名而不是数据库列名；属性不存在时会按元数据规则抛出异常。
     * ENTITY_COLUMNS 下，未加载且未显式修改的属性会返回未变化。
     *
     * @param propertyName 实体属性名
     * @return 属性差异状态
     */
    EntityValueState getEntityValueState(String propertyName);

    /**
     * 按列元数据获取该属性在原始快照和当前对象之间的瞬时差异状态。
     * <p>示例：</p>
     * <pre>{@code ColumnMetadata column = state.getEntityMetadata().getColumnNotNull("title");
     * EntityValueState valueState = state.getEntityValueState(column);}</pre>
     * 注意：列元数据应属于当前实体；返回值只代表调用瞬间，后续再次修改实体时应重新获取，
     * 不要缓存该对象作为最新脏检查结果。
     *
     * @param columnMetadata 当前实体的列元数据
     * @return 属性差异状态
     */
    EntityValueState getEntityValueState(ColumnMetadata columnMetadata);

    /**
     * 使用当前实体重新建立原始快照，使当前已加载列成为后续脏检查的新基线。
     * <p>示例：{@code state.refresh(); // 仅在当前修改已成功保存后调用}</p>
     * 注意：普通实体更新成功后框架会调用该方法，业务代码通常无需手动调用。不能在仅生成 SQL、
     * SQL 执行失败或修改尚未保存时调用，否则会丢失尚未持久化的脏状态。ENTITY_COLUMNS 实现会保留已加载范围，
     * 并将已成功处理的显式修改列纳入快照。
     */
    void refresh();
}

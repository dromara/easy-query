package com.easy.query.test.h2.v2;

import com.easy.query.api.proxy.client.DefaultEasyEntityQuery;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import com.easy.query.core.api.client.EasyQueryClient;
import com.easy.query.core.basic.entity.EntityMappingRule;
import com.easy.query.core.basic.entity.PropertyFirstEntityMappingRule;
import com.easy.query.core.basic.extension.track.EntityColumnsStateImpl;
import com.easy.query.core.basic.extension.track.EntityOnlyStateImpl;
import com.easy.query.core.basic.extension.track.EntityState;
import com.easy.query.core.basic.extension.track.EntityStateFactory;
import com.easy.query.core.basic.extension.track.TrackManager;
import com.easy.query.core.bootstrapper.EasyQueryBootstrapper;
import com.easy.query.core.configuration.EasyQueryOptionBuilder;
import com.easy.query.core.enums.TrackModeEnum;
import com.easy.query.core.metadata.EntityMetadata;
import com.easy.query.core.proxy.sql.Select;
import com.easy.query.h2.config.H2DatabaseConfiguration;
import com.easy.query.test.entity.BlogEntity;
import com.easy.query.test.entity.Topic;
import org.junit.Assert;
import org.junit.Test;

import java.time.LocalDateTime;

public class TrackColumnModeTest extends H2V2BaseTest {

    @Test
    public void defaultTrackMode() {
        Assert.assertEquals(TrackModeEnum.ENTITY_ONLY, new EasyQueryOptionBuilder().build().getTrackMode());
    }

    @Test
    public void entityOnlyKeepsFirstPartialEntity() {
        EasyEntityQuery entityQuery = createEntityQuery(TrackModeEnum.ENTITY_ONLY);
        String id = "track-entity-only";
        prepareTopic(entityQuery, id, "database-title", 7, LocalDateTime.of(2026, 12, 2, 10, 0));
        TrackManager trackManager = entityQuery.getRuntimeContext().getTrackManager();
        try {
            trackManager.begin();
            Topic first = entityQuery.queryable(Topic.class).asTracking()
                    .whereById(id)
                    .select(Topic.class, t -> Select.of(t.id(), t.title()))
                    .firstNotNull("topic not found");
            Assert.assertTrue(entityQuery.getTrackEntityStateNotNull(first) instanceof EntityOnlyStateImpl);
            first.setTitle("memory-title");
            Topic second = entityQuery.queryable(Topic.class).asTracking()
                    .whereById(id)
                    .select(Topic.class, t -> Select.of(t.id(), t.title(), t.stars(), t.createTime()))
                    .firstNotNull("topic not found");
            Assert.assertSame(first, second);
            Assert.assertEquals("memory-title", second.getTitle());
            Assert.assertNull(second.getStars());
            Assert.assertNull(second.getCreateTime());
        } finally {
            trackManager.release();
        }
        Assert.assertFalse(trackManager.currentThreadTracking());
    }

    @Test
    public void entityColumnsMergeOnlyUnloadedColumns() {
        EasyEntityQuery entityQuery = createEntityQuery(TrackModeEnum.ENTITY_COLUMNS);
        String id = "track-entity-columns";
        prepareTopic(entityQuery, id, "database-title", 7, null);
        TrackManager trackManager = entityQuery.getRuntimeContext().getTrackManager();
        try {
            trackManager.begin();
            Topic first = entityQuery.queryable(Topic.class).asTracking()
                    .whereById(id)
                    .select(Topic.class, t -> Select.of(t.id(), t.title()))
                    .firstNotNull("topic not found");
            EntityState entityState = entityQuery.getTrackEntityStateNotNull(first);
            Assert.assertTrue(entityState instanceof EntityColumnsStateImpl);
            Assert.assertTrue(entityState.isColumnLoaded("title"));
            Assert.assertFalse(entityState.isColumnLoaded("stars"));
            first.setTitle("memory-title");

            Topic second = entityQuery.queryable(Topic.class).asTracking()
                    .whereById(id)
                    .select(Topic.class, t -> Select.of(t.id(), t.title(), t.stars(), t.createTime()))
                    .firstNotNull("topic not found");
            Assert.assertSame(first, second);
            Assert.assertEquals("memory-title", second.getTitle());
            Assert.assertEquals(Integer.valueOf(7), second.getStars());
            Assert.assertNull(second.getCreateTime());
            Assert.assertTrue(entityState.isColumnLoaded("stars"));
            Assert.assertTrue(entityState.isColumnLoaded("createTime"));
            Assert.assertTrue(entityState.getEntityValueState("stars").notChanged());
            Assert.assertTrue(entityState.getEntityValueState("createTime").notChanged());
        } finally {
            trackManager.release();
        }
    }

    @Test
    public void loadedColumnsKeepCurrentSnapshot() {
        EasyEntityQuery entityQuery = createEntityQuery(TrackModeEnum.ENTITY_COLUMNS);
        String id = "track-loaded-snapshot";
        prepareTopic(entityQuery, id, "snapshot-title", 7, null);
        TrackManager trackManager = entityQuery.getRuntimeContext().getTrackManager();
        try {
            trackManager.begin();
            Topic first = entityQuery.queryable(Topic.class).asTracking()
                    .whereById(id)
                    .select(Topic.class, t -> Select.of(t.id(), t.title()))
                    .firstNotNull("topic not found");
            entityQuery.updatable(Topic.class)
                    .setColumns(t -> t.title().set("database-new-title"))
                    .whereById(id)
                    .executeRows();
            Topic second = entityQuery.queryable(Topic.class).asTracking()
                    .whereById(id)
                    .select(Topic.class, t -> Select.of(t.id(), t.title(), t.stars()))
                    .firstNotNull("topic not found");
            Assert.assertSame(first, second);
            Assert.assertEquals("snapshot-title", second.getTitle());
            Assert.assertEquals(Integer.valueOf(7), second.getStars());
        } finally {
            trackManager.release();
        }
    }

    @Test
    public void unloadedColumnsDoNotProduceDirtyUpdates() {
        EasyEntityQuery entityQuery = createEntityQuery(TrackModeEnum.ENTITY_COLUMNS);
        String id = "track-dirty-columns";
        LocalDateTime createTime = LocalDateTime.of(2026, 12, 2, 11, 0);
        prepareTopic(entityQuery, id, "database-title", 11, createTime);
        TrackManager trackManager = entityQuery.getRuntimeContext().getTrackManager();
        try {
            trackManager.begin();
            Topic topic = entityQuery.queryable(Topic.class).asTracking()
                    .whereById(id)
                    .select(Topic.class, t -> Select.of(t.id(), t.title()))
                    .firstNotNull("topic not found");
            topic.setTitle("memory-title");
            topic.setStars(999);
            EntityState entityState = entityQuery.getTrackEntityStateNotNull(topic);
            Assert.assertTrue(entityState.getEntityValueState("title").isChanged());
            Assert.assertTrue(entityState.getEntityValueState("stars").notChanged());
            String updateSQL = entityQuery.updatable(topic).toSQL(topic);
            Assert.assertTrue(updateSQL.contains("title"));
            Assert.assertFalse(updateSQL.contains("stars"));

            Topic merged = entityQuery.queryable(Topic.class).asTracking()
                    .whereById(id)
                    .select(Topic.class, t -> Select.of(t.id(), t.title(), t.stars()))
                    .firstNotNull("topic not found");
            Assert.assertSame(topic, merged);
            Assert.assertEquals(Integer.valueOf(11), merged.getStars());
            Assert.assertEquals(1, entityQuery.updatable(merged).executeRows());
        } finally {
            trackManager.release();
        }
        Topic database = entityQuery.queryable(Topic.class).asNoTracking()
                .whereById(id)
                .firstNotNull("topic not found");
        Assert.assertEquals("memory-title", database.getTitle());
        Assert.assertEquals(Integer.valueOf(11), database.getStars());
        Assert.assertEquals(createTime, database.getCreateTime());
    }

    @Test
    public void manualTrackingUsesAllColumns() {
        EasyEntityQuery entityQuery = createEntityQuery(TrackModeEnum.ENTITY_COLUMNS);
        TrackManager trackManager = entityQuery.getRuntimeContext().getTrackManager();
        try {
            trackManager.begin();
            Topic topic = new Topic();
            topic.setId("track-manual");
            topic.setTitle("title");
            Assert.assertTrue(entityQuery.addTracking(topic));
            EntityState entityState = entityQuery.getTrackEntityStateNotNull(topic);
            Assert.assertTrue(entityState.isColumnLoaded("stars"));
            topic.setStars(5);
            Assert.assertTrue(entityState.getEntityValueState("stars").isChanged());
        } finally {
            trackManager.release();
        }
    }

    @Test
    public void explicitlyModifiedColumnSurvivesMergeAndRefresh() {
        EasyEntityQuery entityQuery = createEntityQuery(TrackModeEnum.ENTITY_COLUMNS);
        String id = "track-explicit-column";
        prepareTopic(entityQuery, id, "database-title", 11, null);
        TrackManager trackManager = entityQuery.getRuntimeContext().getTrackManager();
        try {
            trackManager.begin();
            Topic topic = entityQuery.queryable(Topic.class).asTracking()
                    .whereById(id)
                    .select(Topic.class, t -> Select.of(t.id(), t.title()))
                    .firstNotNull("topic not found");
            topic.setStars(99);
            EntityState entityState = entityQuery.getTrackEntityStateNotNull(topic);
            entityState.markModified("stars");
            Topic merged = entityQuery.queryable(Topic.class).asTracking()
                    .whereById(id)
                    .select(Topic.class, t -> Select.of(t.id(), t.title(), t.stars()))
                    .firstNotNull("topic not found");
            Assert.assertSame(topic, merged);
            Assert.assertEquals(Integer.valueOf(99), merged.getStars());
            Assert.assertTrue(entityState.isColumnLoaded("stars"));
            Assert.assertTrue(entityState.getEntityValueState("stars").isChanged());
            Assert.assertEquals(Integer.valueOf(11), ((Topic) entityState.getOriginalValue()).getStars());
            entityState.refresh();
            Assert.assertTrue(entityState.getEntityValueState("stars").notChanged());
            Assert.assertEquals(Integer.valueOf(99), ((Topic) entityState.getOriginalValue()).getStars());
        } finally {
            trackManager.release();
        }
    }

    @Test
    public void loadedColumnNotSelectedAgainRemainsUnchanged() {
        EasyEntityQuery entityQuery = createEntityQuery(TrackModeEnum.ENTITY_COLUMNS);
        String id = "track-repeat-with-fewer-columns";
        prepareBlog(entityQuery, id, "小明", 18, "1");
        TrackManager trackManager = entityQuery.getRuntimeContext().getTrackManager();
        try {
            trackManager.begin();
            BlogEntity first = entityQuery.queryable(BlogEntity.class).asTracking()
                    .whereById(id)
                    .select(BlogEntity.class, t -> Select.of(t.id(), t.title(), t.star()))
                    .firstNotNull("blog not found");
            BlogEntity second = entityQuery.queryable(BlogEntity.class).asTracking()
                    .whereById(id)
                    .select(BlogEntity.class, t -> Select.of(t.id(), t.title()))
                    .firstNotNull("blog not found");
            EntityState entityState = entityQuery.getTrackEntityStateNotNull(first);
            BlogEntity original = (BlogEntity) entityState.getOriginalValue();
            Assert.assertSame(first, second);
            Assert.assertEquals("小明", second.getTitle());
            Assert.assertEquals(Integer.valueOf(18), second.getStar());
            Assert.assertEquals(Integer.valueOf(18), original.getStar());
            Assert.assertTrue(entityState.isColumnLoaded("star"));
            Assert.assertTrue(entityState.getEntityValueState("star").notChanged());
        } finally {
            trackManager.release();
        }
    }

    @Test
    public void currentAndOriginalAfterRepeatedPartialQuery() {
        EasyEntityQuery entityQuery = createEntityQuery(TrackModeEnum.ENTITY_COLUMNS);
        String id = "track-current-and-original";
        prepareBlog(entityQuery, id, "小明", 18, "1");
        TrackManager trackManager = entityQuery.getRuntimeContext().getTrackManager();
        try {
            trackManager.begin();
            BlogEntity first = entityQuery.queryable(BlogEntity.class).asTracking()
                    .whereById(id)
                    .select(BlogEntity.class, t -> Select.of(t.id(), t.title(), t.star(), t.content()))
                    .firstNotNull("blog not found");
            first.setContent("2");
            Assert.assertEquals(1, entityQuery.updatable(BlogEntity.class)
                    .setColumns(t -> t.title().set("小红"))
                    .whereById(id)
                    .executeRows());

            BlogEntity second = entityQuery.queryable(BlogEntity.class).asTracking()
                    .whereById(id)
                    .select(BlogEntity.class, t -> Select.of(t.id(), t.title()))
                    .firstNotNull("blog not found");
            EntityState entityState = entityQuery.getTrackEntityStateNotNull(first);
            BlogEntity original = (BlogEntity) entityState.getOriginalValue();
            Assert.assertSame(first, second);
            Assert.assertNotSame(second, original);
            Assert.assertEquals(id, second.getId());
            Assert.assertEquals(id, original.getId());
            Assert.assertEquals("小明", second.getTitle());
            Assert.assertEquals("小明", original.getTitle());
            Assert.assertEquals(Integer.valueOf(18), second.getStar());
            Assert.assertEquals(Integer.valueOf(18), original.getStar());
            Assert.assertEquals("2", second.getContent());
            Assert.assertEquals("1", original.getContent());
            Assert.assertTrue(entityState.getEntityValueState("title").notChanged());
            Assert.assertTrue(entityState.getEntityValueState("star").notChanged());
            Assert.assertTrue(entityState.getEntityValueState("content").isChanged());
        } finally {
            trackManager.release();
        }
    }

    @Test
    public void customEntityStateFactory() {
        class CustomEntityState extends EntityOnlyStateImpl {
            public CustomEntityState(EntityMetadata entityMetadata, String trackKey, Object originalValue, Object currentValue, boolean queryTracking) {
                super(entityMetadata, trackKey, originalValue, currentValue, queryTracking);
            }
        }
        EasyQueryClient easyQueryClient = EasyQueryBootstrapper.defaultBuilderConfiguration()
                .setDefaultDataSource(dataSource)
                .optionConfigure(op -> op.setDeleteThrowError(false))
                .useDatabaseConfigure(new H2DatabaseConfiguration())
                .replaceService(EntityMappingRule.class, PropertyFirstEntityMappingRule.class)
                .replaceService(EntityStateFactory.class, (entityMetadata, trackKey, originalValue, currentValue, queryTracking) ->
                        new CustomEntityState(entityMetadata, trackKey, originalValue, currentValue, queryTracking))
                .build();
        EasyEntityQuery entityQuery = new DefaultEasyEntityQuery(easyQueryClient);
        String id = "track-custom-state";
        prepareTopic(entityQuery, id, "database-title", 7, null);
        TrackManager trackManager = entityQuery.getRuntimeContext().getTrackManager();
        try {
            trackManager.begin();
            Topic topic = entityQuery.queryable(Topic.class).asTracking()
                    .whereById(id)
                    .select(Topic.class, t -> Select.of(t.id(), t.title()))
                    .firstNotNull("topic not found");
            Assert.assertTrue(entityQuery.getTrackEntityStateNotNull(topic) instanceof CustomEntityState);
        } finally {
            trackManager.release();
        }
    }

    private EasyEntityQuery createEntityQuery(TrackModeEnum trackMode) {
        EasyQueryClient easyQueryClient = EasyQueryBootstrapper.defaultBuilderConfiguration()
                .setDefaultDataSource(dataSource)
                .optionConfigure(op -> {
                    op.setDeleteThrowError(false);
                    op.setTrackMode(trackMode);
                })
                .useDatabaseConfigure(new H2DatabaseConfiguration())
                .replaceService(EntityMappingRule.class, PropertyFirstEntityMappingRule.class)
                .build();
        return new DefaultEasyEntityQuery(easyQueryClient);
    }

    private void prepareTopic(EasyEntityQuery entityQuery, String id, String title, Integer stars, LocalDateTime createTime) {
        entityQuery.deletable(Topic.class).whereById(id).executeRows();
        Topic topic = new Topic();
        topic.setId(id);
        topic.setTitle(title);
        topic.setStars(stars);
        topic.setCreateTime(createTime);
        Assert.assertEquals(1, entityQuery.insertable(topic).executeRows());
    }

    private void prepareBlog(EasyEntityQuery entityQuery, String id, String title, Integer star, String content) {
        entityQuery.deletable(BlogEntity.class).useLogicDelete(false).whereById(id).executeRows();
        BlogEntity blog = new BlogEntity();
        blog.setId(id);
        blog.setTitle(title);
        blog.setStar(star);
        blog.setContent(content);
        blog.setDeleted(false);
        Assert.assertEquals(1, entityQuery.insertable(blog).executeRows());
    }
}

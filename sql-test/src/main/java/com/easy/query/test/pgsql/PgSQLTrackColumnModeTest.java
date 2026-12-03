package com.easy.query.test.pgsql;

import com.easy.query.api.proxy.client.DefaultEasyEntityQuery;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import com.easy.query.core.api.client.EasyQueryClient;
import com.easy.query.core.basic.api.database.CodeFirstCommand;
import com.easy.query.core.basic.api.database.DatabaseCodeFirst;
import com.easy.query.core.basic.extension.listener.JdbcExecuteAfterArg;
import com.easy.query.core.basic.extension.listener.JdbcExecutorListener;
import com.easy.query.core.basic.extension.track.EntityState;
import com.easy.query.core.basic.extension.track.TrackManager;
import com.easy.query.core.bootstrapper.EasyQueryBootstrapper;
import com.easy.query.core.enums.TrackModeEnum;
import com.easy.query.core.logging.LogFactory;
import com.easy.query.core.proxy.sql.Select;
import com.easy.query.core.util.EasySQLUtil;
import com.easy.query.pgsql.config.PgSQLDatabaseConfiguration;
import com.easy.query.test.listener.ListenerContext;
import com.easy.query.test.listener.ListenerContextManager;
import com.easy.query.test.listener.MyJdbcListener;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class PgSQLTrackColumnModeTest {
    private static final List<String> TEST_IDS = Arrays.asList("track-merge", "track-fewer", "track-current", "track-null");
    private static final ListenerContextManager listenerContextManager = new ListenerContextManager();
    private static HikariDataSource dataSource;
    private static EasyEntityQuery entityQuery;

    static {
        LogFactory.useStdOutLogging();
        initDataSource();
        EasyQueryClient easyQueryClient = EasyQueryBootstrapper.defaultBuilderConfiguration()
                .setDefaultDataSource(dataSource)
                .optionConfigure(op -> {
                    op.setDeleteThrowError(false);
                    op.setTrackMode(TrackModeEnum.ENTITY_COLUMNS);
                })
                .useDatabaseConfigure(new PgSQLDatabaseConfiguration())
                .replaceService(JdbcExecutorListener.class, new MyJdbcListener(listenerContextManager))
                .build();
        entityQuery = new DefaultEasyEntityQuery(easyQueryClient);
        initTable();
    }

    @Before
    public void initData() {
        for (String id : TEST_IDS) {
            entityQuery.deletable(PgTrackColumnEntity.class).whereById(id).executeRows();
        }
        entityQuery.insertable(Arrays.asList(
                newEntity("track-merge", "小明", 18, "1"),
                newEntity("track-fewer", "小明", 18, "1"),
                newEntity("track-current", "小明", 18, "1"),
                newEntity("track-null", "小明", null, null)
        )).executeRows();
    }

    @After
    public void clearListener() {
        listenerContextManager.clear();
    }

    @AfterClass
    public static void closeDataSource() {
        if (dataSource != null) {
            dataSource.close();
        }
    }

    @Test
    public void mergeNewColumnAndExecuteDirtyUpdate() {
        TrackManager trackManager = entityQuery.getRuntimeContext().getTrackManager();
        String id = "track-merge";
        ListenerContext listenerContext = startListen();
        try {
            trackManager.begin();
            PgTrackColumnEntity first = entityQuery.queryable(PgTrackColumnEntity.class).asTracking()
                    .whereById(id)
                    .select(PgTrackColumnEntity.class, t -> Select.of(t.id(), t.name()))
                    .firstNotNull("entity not found");
            EntityState entityState = entityQuery.getTrackEntityStateNotNull(first);
            Assert.assertFalse(entityState.isColumnLoaded("age"));
            Assert.assertFalse(entityState.isColumnLoaded("address"));
            first.setName("本地小明");
            first.setAge(99);
            Assert.assertTrue(entityState.getEntityValueState("name").isChanged());
            Assert.assertTrue(entityState.getEntityValueState("age").notChanged());

            PgTrackColumnEntity second = entityQuery.queryable(PgTrackColumnEntity.class).asTracking()
                    .whereById(id)
                    .select(PgTrackColumnEntity.class, t -> Select.of(t.id(), t.name(), t.age()))
                    .firstNotNull("entity not found");
            PgTrackColumnEntity original = (PgTrackColumnEntity) entityState.getOriginalValue();
            Assert.assertSame(first, second);
            Assert.assertEquals("本地小明", second.getName());
            Assert.assertEquals(Integer.valueOf(18), second.getAge());
            Assert.assertNull(second.getAddress());
            Assert.assertEquals("小明", original.getName());
            Assert.assertEquals(Integer.valueOf(18), original.getAge());
            Assert.assertTrue(entityState.isColumnLoaded("age"));
            Assert.assertFalse(entityState.isColumnLoaded("address"));
            Assert.assertTrue(entityState.getEntityValueState("age").notChanged());
            Assert.assertEquals(1, entityQuery.updatable(second).executeRows());
        } finally {
            trackManager.release();
        }
        PgTrackColumnEntity database = entityQuery.queryable(PgTrackColumnEntity.class).asNoTracking()
                .whereById(id)
                .firstNotNull("entity not found");
        Assert.assertEquals("本地小明", database.getName());
        Assert.assertEquals(Integer.valueOf(18), database.getAge());
        Assert.assertEquals("1", database.getAddress());
        assertSQLCount(listenerContext, 4);
        assertSQL(listenerContext, 0, "SELECT t.\"id\",t.\"name\" FROM \"pg_track_column\" t WHERE t.\"id\" = ? LIMIT 1", "track-merge(String)");
        assertSQL(listenerContext, 1, "SELECT t.\"id\",t.\"name\",t.\"age\" FROM \"pg_track_column\" t WHERE t.\"id\" = ? LIMIT 1", "track-merge(String)");
        assertSQL(listenerContext, 2, "UPDATE \"pg_track_column\" SET \"name\" = ? WHERE \"id\" = ?", "本地小明(String),track-merge(String)");
        assertSQL(listenerContext, 3, "SELECT \"id\",\"name\",\"age\",\"address\" FROM \"pg_track_column\" WHERE \"id\" = ? LIMIT 1", "track-merge(String)");
    }

    @Test
    public void loadedColumnNotSelectedAgainKeepsCurrentAndOriginal() {
        TrackManager trackManager = entityQuery.getRuntimeContext().getTrackManager();
        String id = "track-fewer";
        ListenerContext listenerContext = startListen();
        try {
            trackManager.begin();
            PgTrackColumnEntity first = entityQuery.queryable(PgTrackColumnEntity.class).asTracking()
                    .whereById(id)
                    .select(PgTrackColumnEntity.class, t -> Select.of(t.id(), t.name(), t.age()))
                    .firstNotNull("entity not found");
            PgTrackColumnEntity second = entityQuery.queryable(PgTrackColumnEntity.class).asTracking()
                    .whereById(id)
                    .select(PgTrackColumnEntity.class, t -> Select.of(t.id(), t.name()))
                    .firstNotNull("entity not found");
            EntityState entityState = entityQuery.getTrackEntityStateNotNull(first);
            PgTrackColumnEntity original = (PgTrackColumnEntity) entityState.getOriginalValue();
            Assert.assertSame(first, second);
            Assert.assertEquals(Integer.valueOf(18), second.getAge());
            Assert.assertEquals(Integer.valueOf(18), original.getAge());
            Assert.assertTrue(entityState.isColumnLoaded("age"));
            Assert.assertTrue(entityState.getEntityValueState("age").notChanged());
        } finally {
            trackManager.release();
        }
        assertSQLCount(listenerContext, 2);
        assertSQL(listenerContext, 0, "SELECT t.\"id\",t.\"name\",t.\"age\" FROM \"pg_track_column\" t WHERE t.\"id\" = ? LIMIT 1", "track-fewer(String)");
        assertSQL(listenerContext, 1, "SELECT t.\"id\",t.\"name\" FROM \"pg_track_column\" t WHERE t.\"id\" = ? LIMIT 1", "track-fewer(String)");
    }

    @Test
    public void repeatedPartialQueryKeepsSnapshotsAndUpdatesOnlyAddress() {
        TrackManager trackManager = entityQuery.getRuntimeContext().getTrackManager();
        String id = "track-current";
        ListenerContext listenerContext = startListen();
        try {
            trackManager.begin();
            PgTrackColumnEntity first = entityQuery.queryable(PgTrackColumnEntity.class).asTracking()
                    .whereById(id)
                    .select(PgTrackColumnEntity.class, t -> Select.of(t.id(), t.name(), t.age(), t.address()))
                    .firstNotNull("entity not found");
            first.setAddress("2");
            Assert.assertEquals(1, entityQuery.updatable(PgTrackColumnEntity.class)
                    .setColumns(t -> t.name().set("小红"))
                    .whereById(id)
                    .executeRows());

            PgTrackColumnEntity second = entityQuery.queryable(PgTrackColumnEntity.class).asTracking()
                    .whereById(id)
                    .select(PgTrackColumnEntity.class, t -> Select.of(t.id(), t.name()))
                    .firstNotNull("entity not found");
            EntityState entityState = entityQuery.getTrackEntityStateNotNull(first);
            PgTrackColumnEntity original = (PgTrackColumnEntity) entityState.getOriginalValue();
            Assert.assertSame(first, second);
            Assert.assertNotSame(second, original);
            Assert.assertEquals("小明", second.getName());
            Assert.assertEquals("小明", original.getName());
            Assert.assertEquals(Integer.valueOf(18), second.getAge());
            Assert.assertEquals(Integer.valueOf(18), original.getAge());
            Assert.assertEquals("2", second.getAddress());
            Assert.assertEquals("1", original.getAddress());
            Assert.assertTrue(entityState.getEntityValueState("name").notChanged());
            Assert.assertTrue(entityState.getEntityValueState("age").notChanged());
            Assert.assertTrue(entityState.getEntityValueState("address").isChanged());
            Assert.assertEquals(1, entityQuery.updatable(second).executeRows());
        } finally {
            trackManager.release();
        }
        PgTrackColumnEntity database = entityQuery.queryable(PgTrackColumnEntity.class).asNoTracking()
                .whereById(id)
                .firstNotNull("entity not found");
        Assert.assertEquals("小红", database.getName());
        Assert.assertEquals(Integer.valueOf(18), database.getAge());
        Assert.assertEquals("2", database.getAddress());
        assertSQLCount(listenerContext, 5);
        assertSQL(listenerContext, 0, "SELECT t.\"id\",t.\"name\",t.\"age\",t.\"address\" FROM \"pg_track_column\" t WHERE t.\"id\" = ? LIMIT 1", "track-current(String)");
        assertSQL(listenerContext, 1, "UPDATE \"pg_track_column\" SET \"name\" = ? WHERE \"id\" = ?", "小红(String),track-current(String)");
        assertSQL(listenerContext, 2, "SELECT t.\"id\",t.\"name\" FROM \"pg_track_column\" t WHERE t.\"id\" = ? LIMIT 1", "track-current(String)");
        assertSQL(listenerContext, 3, "UPDATE \"pg_track_column\" SET \"address\" = ? WHERE \"id\" = ?", "2(String),track-current(String)");
        assertSQL(listenerContext, 4, "SELECT \"id\",\"name\",\"age\",\"address\" FROM \"pg_track_column\" WHERE \"id\" = ? LIMIT 1", "track-current(String)");
    }

    @Test
    public void databaseNullColumnsBecomeLoadedWithoutDirtyChanges() {
        TrackManager trackManager = entityQuery.getRuntimeContext().getTrackManager();
        String id = "track-null";
        ListenerContext listenerContext = startListen();
        try {
            trackManager.begin();
            PgTrackColumnEntity first = entityQuery.queryable(PgTrackColumnEntity.class).asTracking()
                    .whereById(id)
                    .select(PgTrackColumnEntity.class, t -> Select.of(t.id(), t.name()))
                    .firstNotNull("entity not found");
            EntityState entityState = entityQuery.getTrackEntityStateNotNull(first);
            Assert.assertFalse(entityState.isColumnLoaded("age"));
            Assert.assertFalse(entityState.isColumnLoaded("address"));

            PgTrackColumnEntity second = entityQuery.queryable(PgTrackColumnEntity.class).asTracking()
                    .whereById(id)
                    .select(PgTrackColumnEntity.class, t -> Select.of(t.id(), t.name(), t.age(), t.address()))
                    .firstNotNull("entity not found");
            Assert.assertSame(first, second);
            Assert.assertNull(second.getAge());
            Assert.assertNull(second.getAddress());
            Assert.assertTrue(entityState.isColumnLoaded("age"));
            Assert.assertTrue(entityState.isColumnLoaded("address"));
            Assert.assertTrue(entityState.getEntityValueState("age").notChanged());
            Assert.assertTrue(entityState.getEntityValueState("address").notChanged());
            Assert.assertEquals(0, entityQuery.updatable(second).executeRows());
        } finally {
            trackManager.release();
        }
        assertSQLCount(listenerContext, 2);
        assertSQL(listenerContext, 0, "SELECT t.\"id\",t.\"name\" FROM \"pg_track_column\" t WHERE t.\"id\" = ? LIMIT 1", "track-null(String)");
        assertSQL(listenerContext, 1, "SELECT t.\"id\",t.\"name\",t.\"age\",t.\"address\" FROM \"pg_track_column\" t WHERE t.\"id\" = ? LIMIT 1", "track-null(String)");
    }

    private static ListenerContext startListen() {
        ListenerContext listenerContext = new ListenerContext(true);
        listenerContextManager.startListen(listenerContext);
        return listenerContext;
    }

    private static void assertSQLCount(ListenerContext listenerContext, int expectedCount) {
        Assert.assertEquals(expectedCount, listenerContext.getJdbcExecuteAfterArgs().size());
    }

    private static void assertSQL(ListenerContext listenerContext, int index, String expectedSQL, String expectedParameters) {
        List<JdbcExecuteAfterArg> afterArgs = listenerContext.getJdbcExecuteAfterArgs();
        Assert.assertTrue("missing SQL at index " + index, afterArgs.size() > index);
        JdbcExecuteAfterArg afterArg = afterArgs.get(index);
        Assert.assertEquals(expectedSQL, afterArg.getBeforeArg().getSql());
        Assert.assertEquals(1, afterArg.getBeforeArg().getSqlParameters().size());
        Assert.assertEquals(expectedParameters, EasySQLUtil.sqlParameterToString(afterArg.getBeforeArg().getSqlParameters().get(0)));
    }

    private static void initDataSource() {
        dataSource = new HikariDataSource();
        dataSource.setJdbcUrl("jdbc:postgresql://localhost:54321/easy-query-test");
        dataSource.setUsername("postgres");
        dataSource.setPassword("postgres");
        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setMaximumPoolSize(50);
    }

    private static void initTable() {
        DatabaseCodeFirst databaseCodeFirst = entityQuery.getDatabaseCodeFirst();
        databaseCodeFirst.createDatabaseIfNotExists();
        CodeFirstCommand dropCommand = databaseCodeFirst.dropTableIfExistsCommand(Collections.singletonList(PgTrackColumnEntity.class));
        dropCommand.forEach(command -> command.commit());
        CodeFirstCommand syncCommand = databaseCodeFirst.syncTableCommand(Collections.singletonList(PgTrackColumnEntity.class));
        syncCommand.forEach(command -> command.commit());
    }

    private static PgTrackColumnEntity newEntity(String id, String name, Integer age, String address) {
        PgTrackColumnEntity entity = new PgTrackColumnEntity();
        entity.setId(id);
        entity.setName(name);
        entity.setAge(age);
        entity.setAddress(address);
        return entity;
    }
}

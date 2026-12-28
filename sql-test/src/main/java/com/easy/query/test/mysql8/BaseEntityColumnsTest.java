package com.easy.query.test.mysql8;

import com.bestvike.linq.Linq;
import com.easy.query.api.proxy.client.DefaultEasyEntityQuery;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import com.easy.query.core.api.client.EasyQueryClient;
import com.easy.query.core.basic.api.database.CodeFirstCommand;
import com.easy.query.core.basic.api.database.DatabaseCodeFirst;
import com.easy.query.core.basic.entity.EntityMappingRule;
import com.easy.query.core.basic.entity.PropertyFirstEntityMappingRule;
import com.easy.query.core.basic.extension.listener.JdbcExecutorListener;
import com.easy.query.core.basic.jdbc.executor.EntityExpressionExecutor;
import com.easy.query.core.bootstrapper.EasyQueryBootstrapper;
import com.easy.query.core.configuration.QueryConfiguration;
import com.easy.query.core.enums.IncludeLimitModeEnum;
import com.easy.query.core.enums.TrackModeEnum;
import com.easy.query.core.expression.many2group.DefaultSubQueryExtraPredicateProvider;
import com.easy.query.core.expression.many2group.SubQueryExtraPredicateProvider;
import com.easy.query.core.logging.LogFactory;
import com.easy.query.mysql.config.MySQLDatabaseConfiguration;
import com.easy.query.test.DbContext;
import com.easy.query.test.common.ConfigurationLogicDelete;
import com.easy.query.test.common.M8Interceptor;
import com.easy.query.test.common.MockEntityExpressionExecutor;
import com.easy.query.test.common.MyProtectInterceptor;
import com.easy.query.test.common.MyQueryConfiguration;
import com.easy.query.test.conversion.AddStartValueConverter;
import com.easy.query.test.conversion.StarCodeValueConvert;
import com.easy.query.test.dto.MyConfigLogicDelete;
import com.easy.query.test.entity.SysDept;
import com.easy.query.test.listener.ListenerContextManager;
import com.easy.query.test.listener.MyJdbcListener;
import com.easy.query.test.mysql8.entity.BatchInsert;
import com.easy.query.test.mysql8.entity.Comment;
import com.easy.query.test.mysql8.entity.M8AutoA;
import com.easy.query.test.mysql8.entity.M8AutoB;
import com.easy.query.test.mysql8.entity.M8Child;
import com.easy.query.test.mysql8.entity.M8Comment;
import com.easy.query.test.mysql8.entity.M8Diff;
import com.easy.query.test.mysql8.entity.M8IncludeLimitChild;
import com.easy.query.test.mysql8.entity.M8IncludeLimitTopic;
import com.easy.query.test.mysql8.entity.M8Parent;
import com.easy.query.test.mysql8.entity.M8ParentChild;
import com.easy.query.test.mysql8.entity.M8Role3;
import com.easy.query.test.mysql8.entity.M8User3;
import com.easy.query.test.mysql8.entity.M8UserRole3;
import com.easy.query.test.mysql8.entity.M8UserTest;
import com.easy.query.test.mysql8.entity.OffsetChunkTest;
import com.easy.query.test.mysql8.entity.QueryInterceptor;
import com.easy.query.test.mysql8.entity.TableNoKey;
import com.easy.query.test.mysql8.entity.bank.SysBank;
import com.easy.query.test.mysql8.entity.bank.SysBankCard;
import com.easy.query.test.mysql8.entity.bank.SysUser;
import com.easy.query.test.mysql8.entity.bank.SysUserBook;
import com.easy.query.test.mysql8.entity.condition.MySubTask1;
import com.easy.query.test.mysql8.entity.condition.MySubTask2;
import com.easy.query.test.mysql8.entity.condition.MyTask;
import com.easy.query.test.mysql8.entity.condition.MyTask1Ext;
import com.easy.query.test.mysql8.entity.condition.MyTask2Ext;
import com.easy.query.test.mysql8.entity.many.M8Area;
import com.easy.query.test.mysql8.entity.many.M8AreaBuild;
import com.easy.query.test.mysql8.entity.many.M8AreaBuildLicense;
import com.easy.query.test.mysql8.entity.many.M8City;
import com.easy.query.test.mysql8.entity.many.M8Province;
import com.easy.query.test.mysql8.entity.save.M8SaveA;
import com.easy.query.test.mysql8.entity.save.M8SaveB;
import com.easy.query.test.mysql8.entity.save.M8SaveC;
import com.easy.query.test.mysql8.entity.save.M8SaveD;
import com.easy.query.test.mysql8.entity.save.M8SaveRoot;
import com.easy.query.test.mysql8.entity.save.M8SaveRoot2Many;
import com.easy.query.test.mysql8.entity.save.M8SaveRootMany;
import com.easy.query.test.mysql8.entity.save.M8SaveRootManyOne;
import com.easy.query.test.mysql8.entity.save.M8SaveRootMiddleMany;
import com.easy.query.test.mysql8.entity.save.M8SaveRootOne;
import com.easy.query.test.mysql8.entity.save.M8SaveRootOne2;
import com.easy.query.test.mysql8.entity.save.M8ToMany1;
import com.easy.query.test.mysql8.entity.save.M8ToMany2;
import com.easy.query.test.mysql8.entity.save.M8ToMany3;
import com.easy.query.test.mysql8.entity.save.SaveInterceptor;
import com.zaxxer.hikari.HikariDataSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;

/**
 * create time 2026/12/28 13:22
 * 文件说明
 *
 * @author xuejiaming
 */
public class BaseEntityColumnsTest {
    public static HikariDataSource dataSource;
    public static EasyQueryClient easyQueryClient;
    public static EasyEntityQuery easyEntityQuery;
    public static ListenerContextManager listenerContextManager;
    public static DbContext dbContext;

    static {
//        EasyBeanUtil.FAST_BEAN_FUNCTION = ReflectBean::new;
        LogFactory.useStdOutLogging();
        init();


    }


    public static void init() {
//        initDatasource111();

        initDatasource();
        initEasyQuery();
    }

//    public static void initDatasource111() {
//
//        HikariDataSource dataSource1 = new HikariDataSource();
//        dataSource1.setJdbcUrl("jdbc:mysql://127.0.0.1:3316/easy-query-testxyzasd?serverTimezone=GMT%2B8&characterEncoding=utf-8&useSSL=false&allowMultiQueries=true&rewriteBatchedStatements=true&allowPublicKeyRetrieval=true");
//        dataSource1.setUsername("root");
//        dataSource1.setPassword("root");
//        dataSource1.setDriverClassName("com.mysql.cj.jdbc.Driver");
//        dataSource1.setMaximumPoolSize(20);
//
//        Connection connection = null;
//        try {
//            connection = dataSource1.getConnection();
//        } catch (SQLException e) {
//            throw new RuntimeException(e);
//        }
//        System.out.println(connection);
//
////        postgres://postgres:postgrespw@localhost:55000
//    }

    public static void initDatasource() {

        dataSource = new HikariDataSource();
        dataSource.setJdbcUrl("jdbc:mysql://127.0.0.1:3316/easy-query-test?serverTimezone=GMT%2B8&characterEncoding=utf-8&useSSL=false&allowMultiQueries=true&rewriteBatchedStatements=true&allowPublicKeyRetrieval=true");
        dataSource.setUsername("root");
        dataSource.setPassword("root");
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        dataSource.setMaximumPoolSize(20);

//        postgres://postgres:postgrespw@localhost:55000
    }

    public static void initEasyQuery() {
        listenerContextManager = new ListenerContextManager();
        MyJdbcListener myJdbcListener = new MyJdbcListener(listenerContextManager);
        easyQueryClient = EasyQueryBootstrapper.defaultBuilderConfiguration()
                .setDefaultDataSource(dataSource)
                .optionConfigure(op -> {
                    op.setDeleteThrowError(false);
                    op.setTrackMode(TrackModeEnum.ENTITY_COLUMNS);
                    op.setIncludeLimitMode(IncludeLimitModeEnum.PARTITION);
                    op.setRelationGroupSize(50);
                })
//                .replaceService(Column2MapKeyConversion.class, UpperColumn2MapKeyConversion.class)
                .useDatabaseConfigure(new MySQLDatabaseConfiguration())
//                .replaceService(Dialect.class, DefaultDialect.class)
                .replaceService(JdbcExecutorListener.class, myJdbcListener)
                .replaceService(QueryConfiguration.class, MyQueryConfiguration.class)
//                .replaceService(EntityMappingRule.class, PropertyEntityMappingRule.class)
                .replaceService(EntityMappingRule.class, PropertyFirstEntityMappingRule.class)
                .replaceService(EntityExpressionExecutor.class, MockEntityExpressionExecutor.class)
                .replaceService(SubQueryExtraPredicateProvider.class, DefaultSubQueryExtraPredicateProvider.class)
//                .replaceService(SQLKeyword.class, DefaultSQLKeyword.class)
//                .replaceService(BeanValueCaller.class, ReflectBeanValueCaller.class)
                .build();
        dbContext=new DbContext(easyEntityQuery);
        QueryConfiguration queryConfiguration = easyQueryClient.getRuntimeContext().getQueryConfiguration();
        queryConfiguration.applyRelationPropertyProvider(FindInSetRelationToImplicitProvider.INSTANCE);
        queryConfiguration.applyInterceptor(new M8Interceptor());
        queryConfiguration.applyInterceptor(new QueryInterceptor());
        queryConfiguration.applyInterceptor(new SaveInterceptor());
        queryConfiguration.applyInterceptor(new MyProtectInterceptor());
        queryConfiguration.applyValueConverter(new StarCodeValueConvert());
        queryConfiguration.applyValueConverter(new AddStartValueConverter());
        queryConfiguration.applyLogicDeleteStrategy(new ConfigurationLogicDelete());
        easyEntityQuery = new DefaultEasyEntityQuery(easyQueryClient);
        beforex();
    }

    public static void beforex() {
        DatabaseCodeFirst databaseCodeFirst = easyEntityQuery.getDatabaseCodeFirst();
        databaseCodeFirst.createDatabaseIfNotExists();
//        CodeFirstCommand codeFirstCommand = databaseCodeFirst.syncTableCommand(Arrays.asList(SysUser.class,SysBank.class, SysBankCard.class,  SysUserBook.class, M8Comment.class));
//        codeFirstCommand.commands(s -> s.commit());
        CodeFirstCommand codeFirstCommand2 = databaseCodeFirst.dropTableIfExistsCommand(Arrays.asList(M8Diff.class));
        codeFirstCommand2.forEach(s -> s.commit());

        CodeFirstCommand codeFirstCommand1 = databaseCodeFirst.syncTableCommand(Arrays.asList(M8Diff.class));
        codeFirstCommand1.forEach(s -> {
            System.out.println(s.getSQL());
            s.commit();
        });

    }

}
